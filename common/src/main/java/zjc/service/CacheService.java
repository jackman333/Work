package zjc.service;

import java.time.Duration;
import java.util.function.Supplier;

public interface CacheService {

    void set(String key, Object value, Duration timeout);

    void set(String key, Object value);

    <T> T get(String key, Class<T> clazz);

    void delete(String key);

    void deleteByPattern(String pattern);

    boolean hasKey(String key);

    <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader, Duration timeout);

    <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader);
}
