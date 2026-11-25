package com.cbec.common;

import java.lang.annotation.*;

/**
 * 操作日志注解：标注在 Controller 写方法上，由 OperationLogAspect 统一落库
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OpLog {

    /** 模块名，如「订单」「报关」 */
    String module();

    /** 操作描述，如「审核通过」 */
    String action();
}
