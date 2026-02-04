package zjc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
/*
跨域配置
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        // 1. 创建跨域配置对象
        CorsConfiguration config = new CorsConfiguration();
        // 允许的前端域名：本地开发的常用端口，*表示允许所有（生产环境建议指定具体域名）
        config.addAllowedOriginPattern("*");
        // 允许携带凭证（Cookie/Token）：必须开启，否则前端请求头的Authorization会被屏蔽
        config.setAllowCredentials(true);
        // 允许的请求方法：GET/POST/PUT/DELETE/OPTIONS（OPTIONS是预检请求，必须允许）
        config.addAllowedMethod("*");
        // 允许的请求头：*表示允许所有，包含自定义的Authorization（JWT的token载体）
        config.addAllowedHeader("*");
        // 预检请求的有效期（秒）：3600秒内无需重复发送预检请求
        config.setMaxAge(3600L);

        // 2. 配置跨域规则生效的路径：/**表示所有接口
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        // 3. 创建并返回CORS过滤器
        return new CorsFilter(source);
    }
}
