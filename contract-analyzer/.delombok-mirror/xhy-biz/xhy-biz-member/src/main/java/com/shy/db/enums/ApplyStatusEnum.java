package com.shy.db.enums;

import cn.hutool.core.exceptions.ValidateException;

public enum ApplyStatusEnum {

    WAIT_PAY(0, "等待支付", "toPay"),

    WAIT_CONFIRM_PAY(1, "待确认到账", "toAudit"),

    WAIT_COMMITTEE_AUDIT(5, "等待专委会审核", "toAudit"),

    WAIT_CHECK(10, "等待审核", "toAudit"),

    WAIT_VOTE(20, "等待表决", "toVote"),

    WAIT_UPLOAD(30, "等待上传申请表扫描件", "toUpload"),

    WAIT_RESUBMIT(40, "驳回重填", "toReSubmit"),

    PASS_WAIT_PAY(60, "审核通过待支付", "toPay"),

    PASS_CONFIRM_PAY(61, "审核通过待确认到账", "toAudit"),

    COMPLETE(99, "完成", "complete");

    private final int status;

    private final String desc;

    private final String en;

    ApplyStatusEnum(int status, String desc, String en) {
        this.status = status;
        this.desc = desc;
        this.en = en;
    }

    public static boolean needPay(Integer applyStatus) {
        return applyStatus == ApplyStatusEnum.WAIT_PAY.getStatus() ||
                applyStatus == ApplyStatusEnum.PASS_WAIT_PAY.getStatus();
    }

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public String getEn() {
        return en;
    }

    public static ApplyStatusEnum getByStatus(Integer applyStatus) {
        for (ApplyStatusEnum value : values()) {
            if (value.status == applyStatus) {
                return value;
            }
        }
        throw new ValidateException("申请状态不合法！");
    }
}
