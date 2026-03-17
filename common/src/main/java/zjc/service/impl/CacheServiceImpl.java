package zjc.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import zjc.service.CacheService;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/*
缓存服务实现类
 */
@Slf4j
@Service
public class CacheServiceImpl implements CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    //默认缓存过期时间
    private static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(30);

    //设置缓存数据
    @Override
    public void set(String key, Object value, Duration timeout) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout);
            log.debug("缓存设置: key={}, timeout={}", key, timeout);
        } catch (Exception e) {
            log.error("缓存设置失败: key={}", key, e);
        }
    }
    //提供默认缓存过期时间的缓存设置方法
    @Override
    public void set(String key, Object value) {
        set(key, value, DEFAULT_TIMEOUT);
    }

    //获取缓存数据
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("缓存命中: key={}", key);
                return (T) value;
            }
            log.debug("缓存未命中: key={}", key);
            return null;
        } catch (Exception e) {
            log.error("缓存数据获取失败: key={}", key, e);
            return null;
        }
    }

    //删除缓存数据
    @Override
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
            log.debug("删除缓存数据失败: key={}", key);
        } catch (Exception e) {
            log.error("删除缓存数据失败: key={}", key, e);
        }
    }

    //根据模式删除缓存数据
    @Override
    public void deleteByPattern(String pattern) {
        try {
            Collection<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("根据模式删除失败: pattern={}, count={}", pattern, keys.size());
            }
        } catch (Exception e) {
            log.error("根据模式删除失败: pattern={}", pattern, e);
        }
    }
    //判断缓存是否存在
    @Override
    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("key存在判断失败: key={}", key, e);
            return false;
        }
    }
    //缓存降低思想：获取缓存数据，如果缓存不存在则加载数据并缓存
    @Override
    public <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader, Duration timeout) {
        // 尝试从缓存获取
        T cached = get(key, clazz);
        if (cached != null) {
            return cached;
        }
        //缓存未命中，执行loader加载数据
        T value = loader.get();
        //加载成功后写入缓存
        if (value != null) {
            set(key, value, timeout);
        }
        return value;
    }
    //提供默认缓存过期时间的缓存获取方法
    @Override
    public <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader) {
        return getOrLoad(key, clazz, loader, DEFAULT_TIMEOUT);
    }
}
