package zjc.annotation;

import java.lang.annotation.*;
/*
日志注解
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {
    String operation();
}
