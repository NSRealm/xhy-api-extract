package com.shy.db.enums;

/**
 * @author jwb
 * @date 2022/8/6 10:27
 */
public enum JobCodeEnum {
    /**
     * 会长
     */
    PRESIDENT(3, "会长"),
    /**
     * 副会长
     */
    VICE_PRESIDENT(6, "副会长"),
    /**
     * 理事
     */
    DIRECTOR(8, "理事"),
    /**
     * 监事长
     */
    CHIEF_SUPERVISOR(9, "监事长"),
    /**
     * 监事
     */
    SUPERVISOR(11, "监事"),
    /**
     * 秘书长
     */
    SECRETARY_GENERAL(13, "秘书长"),
    /**
     * 秘书
     */
    SECRETARY(16, "秘书"),
    /**
     * 会员
     */
    MEMBER(18, "会员"),
    //专委会 = SC(Special committee)
    /**
     * 主任委员(专委会)
     */
    CHAIRMAN_SC(24, "主任委员(专委会)"),
    /**
     * 副主任委员(专委会)
     */
    VICE_CHAIRMAN_SC(25, "副主任委员(专委会)"),
    /**
     * 委员(专委会)
     */
    COMMITTEE_MEMBER_SC(26, "委员(专委会)"),
    /**
     * 秘书长(专委会)
     */
    SECRETARY_GENERAL_SC(27, "秘书长(专委会)");
    private final int jobCode;
    private final String jobDesc;

    JobCodeEnum(int jobCode, String jobDesc) {
        this.jobCode = jobCode;
        this.jobDesc = jobDesc;
    }

    public int getJobCode() {
        return jobCode;
    }

    public String getJobDesc() {
        return jobDesc;
    }
}
