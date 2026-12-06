package com.shy.common.annotation;

import java.lang.annotation.*;

/**
 * @author jwb
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(value = {ElementType.TYPE, ElementType.METHOD})
@Documented
public @interface OpLogAnnotation {

    /**
     */
    OpLogTypeEnum value();

    enum OpLogTypeEnum {
        EDIT_MEMBER_INFO,
        CHANGE_DELEGATE,
        CHANGE_OFFER_USER,
        DELETE_CONTACT,
        ADD_CONTACT,
        EDIT_PERSON_INFO,
        UPDATE_MEMBER_FIELD,
        UPDATE_PRACTITIONER_FIELD,
        UPDATE_SIGN_FIELD,
        EDIT_COMPANY_INFO;
    }

}
