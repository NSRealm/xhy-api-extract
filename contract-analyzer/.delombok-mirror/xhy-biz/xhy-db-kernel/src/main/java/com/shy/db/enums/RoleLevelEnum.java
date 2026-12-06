package com.shy.db.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/10
 */
public enum RoleLevelEnum {

    /**
     * 手机号登录  访客
     */
    VISITOR(5, "所有人"),
    /**
     * 非会员用户
     */
    GUEST(4, "非会员用户"),
    /**
     * 会员
     */
    MEMBER(3, "会员及以上"),
    /**
     * 理事
     */
    COUNCIL(2, "理事及以上"),
    /**
     * 副会长
     */
    VERB_CHAIRMAN(1, "副会长及以上"),
    /**
     * 会长
     */
    CHAIRMAN(-1, "会长级");


    private final Integer roleCode;

    private final String desc;

    RoleLevelEnum(Integer roleCode, String desc) {
        this.roleCode = roleCode;
        this.desc = desc;
    }

    public Integer getRoleCode() {
        return roleCode;
    }

    public String getDesc() {
        return desc;
    }

    public static RoleLevelEnum getByRoleCode(Integer roleCode) {
        for (RoleLevelEnum value : RoleLevelEnum.values()) {
            if (value.getRoleCode().equals(roleCode)) {
                return value;
            }
        }
        return RoleLevelEnum.MEMBER;
    }

}
