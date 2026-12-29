package com.privacy.orderpay.aop;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 代理模式（AOP）：隐私审计注解
 * 记录接口访问结果。敏感字段脱敏由 PrivacyMask 在输出时统一执行。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PrivacyAudit {
    String value() default "";
}
