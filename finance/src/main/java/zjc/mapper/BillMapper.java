package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.Bill;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {

    @Select("SELECT * FROM bill WHERE bill_no = #{billNo}")
    Bill selectByBillNo(String billNo);

    @Select("SELECT * FROM bill WHERE consultation_id = #{consultationId} ORDER BY create_time DESC LIMIT 1")
    Bill selectByConsultationId(Long consultationId);
}
