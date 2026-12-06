package com.shy.superAdmin.xinchacha;

/**
 * 信查查事件订阅类型。
 */
public enum XinChaChaEventType {
    ORDER_REJECTED("ORDER_REJECTED", "订单驳回"), DOMAIN_NAME_RESOLUTION("DOMAIN_NAME_RESOLUTION", "域名解析"), CERT_ISSUED("CERT_ISSUED", "证书签发"), CERT_CANCEL("CERT_CANCEL", "证书撤销");
    private final String code;
    private final String name;

    XinChaChaEventType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static XinChaChaEventType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (XinChaChaEventType type : values()) {
            if (type.code.equalsIgnoreCase(code.trim())) {
                return type;
            }
        }
        return null;
    }

    public String getCode() {
        return this.code;
    }

    public String getName() {
        return this.name;
    }
}
