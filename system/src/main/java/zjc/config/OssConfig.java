package zjc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssConfig {
    private String endpoint;        // 地域节点
    private String accessKeyId;     // 访问密钥ID
    private String accessKeySecret; // 访问密钥密码
    private String bucketName;      // 存储空间名
}
