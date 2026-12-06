package com.shy.db.eleInvoice.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author lxl
 * @date 2022/2/15
 * @desc
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EleInvoiceType {

    EleInvoiceTypeEnum value();

    public enum EleInvoiceTypeEnum{
        PST(1,"金财数科"),NUO_NUO(2,"航天诺诺");
        private int type;
        private String desc;

        EleInvoiceTypeEnum(int type, String desc) {
            this.type = type;
            this.desc = desc;
        }

        public int getType() {
            return type;
        }

        public String getDesc() {
            return desc;
        }
    }
}
