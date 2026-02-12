package zjc.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {
    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private String redisPort;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        // 单机模式配置（集群模式可替换为config.useClusterServers()）
        config.useSingleServer()
                .setAddress("redis://" + redisHost + ":" + redisPort)
                .setDatabase(3)
                // 连接池大小（默认64）
                .setConnectionPoolSize(32)
                // 最小空闲连接数
                .setConnectionMinimumIdleSize(8);

        return Redisson.create(config);
    }
}
