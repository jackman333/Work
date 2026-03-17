package zjc;

import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class StartApplicationTests {

    @Autowired
    private RedissonClient redissonClient;
    @Test
    void contextLoads() {
    }

    @Test
    public void testRedissonConnection() {
        Config config = redissonClient.getConfig();
        // 打印Redis地址
        System.out.println("Redisson连接的Redis地址：" + config.useSingleServer().getAddress());
        // 打印Redis数据库
        System.out.println("Redisson使用的Redis数据库：" + config.useSingleServer().getDatabase());
    }
}
