package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import zjc.dto.CreateTestSheetDto;
import zjc.entity.*;
import zjc.exception.BusinessException;
import zjc.mapper.ConsultationMapper;
import zjc.mapper.InspectionCategoryMapper;
import zjc.mapper.InspectionItemDetailMapper;
import zjc.mapper.InspectionPriceMapper;
import zjc.mapper.InspectionTestSheetMapper;
import zjc.service.ConsultationService;
import zjc.service.InspectionTestSheetService;
import org.springframework.stereotype.Service;
import zjc.utils.OrderNoGenerator;
import zjc.vo.CategoryOptionVo;
import zjc.vo.CreateTestSheetVo;
import zjc.vo.PriceItemOptionVo;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
* @author jack'man
* @description 针对表【inspection_test_sheet(检查检验单表)】的数据库操作Service实现
* @createDate 2026-02-15 15:28:50
*/
@Service
public class InspectionTestSheetServiceImpl extends ServiceImpl<InspectionTestSheetMapper, InspectionTestSheet>
    implements InspectionTestSheetService{
    @Autowired
    private InspectionTestSheetMapper sheetMapper;
    @Autowired
    private InspectionItemDetailMapper detailMapper;
    @Autowired
    private InspectionPriceMapper priceMapper;
    @Autowired
    private InspectionCategoryMapper categoryMapper;
    @Autowired
    private ConsultationService consultationService;
    @Autowired
    private ConsultationMapper consultationMapper;


    /*
     * 获取分类
     */
    public List<CategoryOptionVo> getCategoryOptions() {
        List<InspectionCategory> list = categoryMapper.selectActiveList();
        return list.stream().map(c -> {
            CategoryOptionVo opt = new CategoryOptionVo();
            opt.setCategoryCode(c.getCategoryCode());
            opt.setCategoryName(c.getCategoryName());
            return opt;
        }).collect(Collectors.toList());
    }

    /*
     * 获取项目
     */
    public List<PriceItemOptionVo> getItemOptions(String categoryCode) {
        List<InspectionPrice> list = priceMapper.selectByCategory(categoryCode);
        return list.stream().map(p -> {
            PriceItemOptionVo opt = new PriceItemOptionVo();
            opt.setItemCode(p.getItemCode());
            opt.setItemName(p.getItemName());
            opt.setPrice(p.getPrice());
            return opt;
        }).collect(Collectors.toList());
    }
    /*
    开具检验单
     */
    @Transactional
    public CreateTestSheetVo createInspectionSheet(CreateTestSheetDto createTestSheetDto) {
        String sheetNo = generateSheetNo();

        Consultation consultation = consultationMapper.selectByConsultationNo(createTestSheetDto.getConsultationNo());
        if (consultation == null) {
            throw new BusinessException(400, "就诊记录不存在: " + createTestSheetDto.getConsultationNo());
        }

        InspectionTestSheet sheet = new InspectionTestSheet();
        sheet.setSheetNo(sheetNo);
        sheet.setConsultationId(consultation.getId());
        sheet.setPetId(consultation.getPetId());
        sheet.setDoctorId(consultation.getDoctorId());
        sheet.setStatus("PENDING");
        sheet.setTotalAmount(BigDecimal.ZERO);
        sheetMapper.insert(sheet);

        // 3. 处理明细，计算金额，识别分类
        String primaryCategory = null;
        String primaryCategoryName = null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<CreateTestSheetVo.ItemDetails> itemResponses = new ArrayList<>();


        for (CreateTestSheetDto.ItemList itemReq : createTestSheetDto.getItems()) {
            // 3.1 查询价目表
            InspectionPrice price = priceMapper.selectByCode(itemReq.getItemCode());
            if (price == null) {
                throw new BusinessException(400, "检验项目不存在：" + itemReq.getItemCode());
            }

            // 3.2 确定数量
            int quantity = itemReq.getQuantity() != null ? itemReq.getQuantity() : 1;

            // 3.3 计算小计
            BigDecimal subtotal = price.getPrice().multiply(new BigDecimal(quantity));

            // 3.4 插入明细（快照价格）
            InspectionItemDetail detail = new InspectionItemDetail();
            detail.setSheetId(sheet.getId());
            detail.setItemCode(price.getItemCode());
            detail.setItemName(price.getItemName());
            detail.setCategoryCode(price.getCategoryCode());
            detail.setUnitPrice(price.getPrice());
            detail.setQuantity(quantity);
            detail.setSubtotal(subtotal);
            detailMapper.insert(detail);

            // 3.5 累加总金额
            totalAmount = totalAmount.add(subtotal);

            // 3.6 记录第一个项目的分类作为主分类-----便于查询
            if (primaryCategory == null) {
                primaryCategory = price.getCategoryCode();
                primaryCategoryName = price.getCategoryName();
            }

            // 3.7 组装响应
            CreateTestSheetVo.ItemDetails itemResp =new CreateTestSheetVo.ItemDetails();
            itemResp.setItemCode(price.getItemCode());
            itemResp.setItemName(price.getItemName());
            itemResp.setCategoryCode(price.getCategoryCode());
            itemResp.setUnitPrice(price.getPrice());
            itemResp.setQuantity(quantity);
            itemResp.setSubtotal(subtotal);

            itemResponses.add(itemResp);
        }

        // 4. 更新主表（分类和总金额）----可以异步批量更新
        sheet.setPrimaryCategory(primaryCategory);
        sheet.setTotalAmount(totalAmount);
        sheetMapper.updateById(sheet);

        // 5. 组装响应
        CreateTestSheetVo response = new CreateTestSheetVo();
        response.setSheetId(sheet.getId());
        response.setSheetNo(sheetNo);
        response.setPrimaryCategory(primaryCategory);
        response.setPrimaryCategoryName(primaryCategoryName);
        response.setTotalAmount(totalAmount);
        response.setItems(itemResponses);

        return response;
    }

    public CreateTestSheetVo getSheetDetail(String consultationNo) {
        Consultation consultation = consultationMapper.selectByConsultationNo(consultationNo);
        if (consultation == null) {
            throw new BusinessException(400, "就诊记录不存在: " + consultationNo);
        }

        InspectionTestSheet sheet = sheetMapper.selectByConsultationId(consultation.getId());
        if (sheet == null) {
            throw new BusinessException(400, "该就诊记录无检验单");
        }

        LambdaQueryWrapper<InspectionItemDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionItemDetail::getSheetId, sheet.getId());
        List<InspectionItemDetail> details = detailMapper.selectList(wrapper);

        CreateTestSheetVo response = new CreateTestSheetVo();
        response.setSheetId(sheet.getId());
        response.setSheetNo(sheet.getSheetNo());
        response.setPrimaryCategory(sheet.getPrimaryCategory());
        response.setTotalAmount(sheet.getTotalAmount());

        List<CreateTestSheetVo.ItemDetails> items = details.stream().map(d -> {
            CreateTestSheetVo.ItemDetails item = new CreateTestSheetVo.ItemDetails();
            item.setItemCode(d.getItemCode());
            item.setItemName(d.getItemName());
            item.setCategoryCode(d.getCategoryCode());
            item.setUnitPrice(d.getUnitPrice());
            item.setQuantity(d.getQuantity());
            item.setSubtotal(d.getSubtotal());
            return item;
        }).collect(Collectors.toList());

        response.setItems(items);
        return response;
    }
    private String generateSheetNo(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String randomNum = String.format("%03d", new Random().nextInt(999));
        return  "INS" + dateStr + randomNum;
    }
}




