package com.shy.db.multiTemplateRule;

import com.shy.db.enums.CertMultiTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MultiTypeRuleHandler {

    CertMultiTypeEnum type();

}
