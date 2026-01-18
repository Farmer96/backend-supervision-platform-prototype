package io.boot.fast.common.annotation;

import java.lang.annotation.*;

/**
 * 无需授权
 *
 * @author qq
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoAuthRequited {

    /**
     * 是否匿名,即带权限信息不能访问
     */
    boolean anonymous() default false;
}
