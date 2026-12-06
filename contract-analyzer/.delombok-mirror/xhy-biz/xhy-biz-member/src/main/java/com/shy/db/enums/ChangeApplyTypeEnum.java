package com.shy.db.enums;

/**
 * @author zhaoli
 * @date 2023/12/18
 * @desc
 */
public enum ChangeApplyTypeEnum {
    UNKNOWN(0, "未知申请"), DELEGATE_PERSON(1, "单位会员代表人变更申请"), BRANCH(2, "分支机构变更申请"), JOB(3, "会员等级变更申请"), CONTACT_PERSON(4, "单位会员联络人变更申请"), COMPANY_NAME(5, "单位会员名称变更申请");
    private final Integer type;
    private final String desc;

    ChangeApplyTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ChangeApplyTypeEnum getByType(Integer type) {
        for (ChangeApplyTypeEnum item : ChangeApplyTypeEnum.values()) {
            if (item.getType().equals(type)) {
                return item;
            }
        }
        return UNKNOWN;
    }

    public Integer getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }
}
