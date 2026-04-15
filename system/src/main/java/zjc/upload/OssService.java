package zjc.upload;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import zjc.config.OssConfig;
import zjc.exception.BusinessException;

import java.io.IOException;
import java.util.UUID;

/*
* 阿里云 OSS 文件上传服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OssService {

    private final OssConfig ossConfig;

    /**
     * 上传文件到阿里云 OSS
     * @param file 上传的文件
     * @return 文件的访问URL
     */
    public String uploadFile(MultipartFile file) {
        // 1. 创建 OSS 客户端
        OSS ossClient = new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                ossConfig.getAccessKeyId(),
                ossConfig.getAccessKeySecret()
        );

        try {
            // 2. 生成唯一文件名（防止覆盖）
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFileName = UUID.randomUUID().toString().replace("-", "") + suffix;

            // 3. 指定存储目录（按日期分类，可选）
            String objectName = "uploads/" + newFileName;

            // 4. 上传文件到 OSS
            ossClient.putObject(
                    ossConfig.getBucketName(),
                    objectName,
                    file.getInputStream()
            );

            // 5. 生成文件访问URL
            String url = "https://" + ossConfig.getBucketName() + "."
                    + ossConfig.getEndpoint() + "/" + objectName;
            return url;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(500, "文件上传失败，请稍后重试");
        } finally {
            // 6. 关闭客户端
            ossClient.shutdown();
        }
    }
}
