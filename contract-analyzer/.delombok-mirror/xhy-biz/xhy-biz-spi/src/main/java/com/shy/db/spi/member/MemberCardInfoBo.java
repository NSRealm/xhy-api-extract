package com.shy.db.spi.member;

/**
 * 会员名片最小信息 BO —— 「我的参与」年度报告等跨域展示场景使用，
 * 由 member 域 MemberReadSpi 实现方从其名片 VO（单位/个人）映射而来。
 */
public class MemberCardInfoBo {

    /** 商会职务 */
    private String jobName;

    /** 会员类型（MemberTypeEnum.getMemberType()） */
    private Integer memberType;

    /** 展示名：单位会员=单位名称，个人会员=用户名 */
    private String memberName;

    /** 头像：单位会员=logo，个人会员=用户头像 */
    private String avatar;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public Integer getMemberType() {
        return memberType;
    }

    public void setMemberType(Integer memberType) {
        this.memberType = memberType;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
