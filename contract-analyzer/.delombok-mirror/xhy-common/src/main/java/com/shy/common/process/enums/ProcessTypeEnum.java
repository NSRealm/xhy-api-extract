package com.shy.common.process.enums;

import cn.hutool.core.exceptions.ValidateException;

public enum ProcessTypeEnum {
    MEMBER_APPLY(0, "入会申请"), PROJECT_APPLY(1, "项目申报"), OA_APPLY(2, "oa流程"), ARTICLE_AUDIT(3, "文章审核"), CERT_AUDIT(4, "证书审核"), EXPERT_APPLY(5, "专家申请"), EXPERT_MODIFY(6, "专家信息修改"), OFFER_APPLY(8, "任职申请"), POINT_APPLY(9, "积分申请"), MEMBER_CHANGE_APPLY(10, "会员变更申请"), PRACTITIONER_REGISTER_APPLY(11, "从业人员注册登记"), PRACTITIONER_DEPART_APPLY(12, "从业人员离职"), PRACTITIONER_CHANGE_COMPANY_APPLY(13, "从业人员变更执业机构"), MEMBER_DEPART_APPLY(15, "退会申请"), /**
     * 公文发文：subject_id = xhy_official_document.id。
     * 与 OA(2) 分开，避免 xhy_oa_template 与公文表抢同一个 subject_id 语义。
     */
    DOCUMENT_APPLY(16, "公文发文");
    private final int type;
    private final String desc;

    ProcessTypeEnum(int type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ProcessTypeEnum getByType(Integer type) {
        if (type == null) {
            throw new ValidateException("流程类型不能为空！");
        }
        for (ProcessTypeEnum value : values()) {
            if (value.type == type) {
                return value;
            }
        }
        throw new ValidateException("流程类型错误！");
    }

    /**
     * 按类型查找，找不到时返回 null，供展示层使用。
     */
    public static ProcessTypeEnum findByType(Integer type) {
        if (type == null) {
            return null;
        }
        for (ProcessTypeEnum value : values()) {
            if (value.type == type) {
                return value;
            }
        }
        return null;
    }

    public static ProcessTypeEnum memberApply(Integer applyType) {
        return applyType == 11 ? MEMBER_APPLY : OFFER_APPLY;
    }

    public int getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }
}
