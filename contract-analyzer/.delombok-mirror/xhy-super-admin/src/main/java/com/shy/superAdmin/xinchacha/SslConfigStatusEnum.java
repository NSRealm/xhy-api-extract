package com.shy.superAdmin.xinchacha;

/**
 * SSL 配置状态，回调后与信查查 eventName 对齐。
 */
public enum SslConfigStatusEnum {
    NOT_CONFIGURED(0, "未配置"), CONFIGURING(1, "配置中"), DOMAIN_RESOLVING(2, "域名解析"), CERT_ISSUED(3, "证书签发"), ORDER_REJECTED(4, "订单驳回"), CERT_CANCELLED(5, "证书撤销"), CONFIGURED(6, "已部署");
    private final int status;
    private final String name;

    SslConfigStatusEnum(int status, String name) {
        this.status = status;
        this.name = name;
    }

    public boolean match(Integer value) {
        return value != null && value == status;
    }

    public static boolean isValid(Integer value) {
        if (value == null) {
            return false;
        }
        for (SslConfigStatusEnum item : values()) {
            if (item.status == value) {
                return true;
            }
        }
        return false;
    }

    public static SslConfigStatusEnum fromEventType(XinChaChaEventType type) {
        if (type == null) {
            return null;
        }
        switch (type) {
        case DOMAIN_NAME_RESOLUTION: 
            return DOMAIN_RESOLVING;
        case CERT_ISSUED: 
            return CERT_ISSUED;
        case ORDER_REJECTED: 
            return ORDER_REJECTED;
        case CERT_CANCEL: 
            return CERT_CANCELLED;
        default: 
            return null;
        }
    }

    /**
     * 是否允许再次一键配置（未配置 / 驳回 / 撤销）
     */
    public static boolean canReconfig(Integer value) {
        return value == null || NOT_CONFIGURED.match(value) || ORDER_REJECTED.match(value) || CERT_CANCELLED.match(value);
    }

    /**
     * 是否允许重新部署（已有信查查订单，且未驳回/撤销）
     */
    public static boolean canRedeploy(Integer value) {
        return CONFIGURING.match(value) || DOMAIN_RESOLVING.match(value) || CERT_ISSUED.match(value) || CONFIGURED.match(value);
    }

    /**
     * 成功路径不允许回退：已部署不被签发/解析覆盖；已签发不被解析覆盖。驳回、撤销始终可写入。
     */
    public static boolean canAdvanceTo(Integer current, SslConfigStatusEnum incoming) {
        if (incoming == null) {
            return false;
        }
        if (incoming == ORDER_REJECTED || incoming == CERT_CANCELLED) {
            return true;
        }
        if (CONFIGURED.match(current)) {
            return false;
        }
        if (CERT_ISSUED.match(current) && incoming == DOMAIN_RESOLVING) {
            return false;
        }
        return true;
    }

    public int getStatus() {
        return this.status;
    }

    public String getName() {
        return this.name;
    }
}
