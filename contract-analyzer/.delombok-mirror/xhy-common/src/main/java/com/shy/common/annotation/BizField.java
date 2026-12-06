package com.shy.common.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * @author lxl
 * @Description 标识字段被忽略
 * @createTime 2023年02月23日 19:16:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(value = FIELD)
public @interface BizField {

    BizType value();

    enum BizType {
        REGION, GENDER,BRANCH, JOB, CLASSIFICATION, COMPANY_ID, REGISTRATION_TYPE, STATUS;
    }
}
