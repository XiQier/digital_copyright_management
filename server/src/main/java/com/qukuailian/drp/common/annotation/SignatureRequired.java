package com.qukuailian.drp.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记该接口需要进行数字签名验证（关键操作抗抵赖）
 */
/**
 * 关键操作签名校验标记注解。
 * 当控制器方法标记该注解后，SignatureInterceptor 会在请求进入业务层前执行数字签名校验。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SignatureRequired {
}
