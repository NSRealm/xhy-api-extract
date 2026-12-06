package com.shy.db.noRuleStrategy;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NoRuleHandler {

    XhyNoEnum type();

    NoTypeEnum[] noType();

}
