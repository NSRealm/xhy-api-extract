package com.shy.db.abstracts.notice.annotation;

import com.shy.db.abstracts.notice.enums.NoticeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NoticeHandler {
    
    NoticeEnum type();

}
