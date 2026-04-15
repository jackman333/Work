package zjc.upload;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import zjc.exception.BusinessException;
import zjc.filetype.FileType;
import zjc.mapper.UserMapper;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class UploadFileController {
    private final OssService ossService;
    private final UserMapper userMapper;
    /**
     * 文件上传接口
     * POST /api/file/upload
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        //原始文件名校验
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException(400, "文件名无效，请选择正确的文件");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        /* 根据业务类型验证

         */
        //图片类型
        if ("image".equals(file) && !FileType.ALLOWED_IMAGE_TYPES.contains(suffix)) {
            throw new BusinessException(400, "只支持图片格式: jpg, jpeg, png, gif, webp");
        }
        if ("xray".equals(file) && !FileType.ALLOWED_DOC_TYPES.contains(suffix)) {
            throw new BusinessException(400, "不支持的文件格式，仅支持医学影像格式");
        }
        // 调用上传服务
        String url = ossService.uploadFile(file);
        return Result.success(url);
    }
}
