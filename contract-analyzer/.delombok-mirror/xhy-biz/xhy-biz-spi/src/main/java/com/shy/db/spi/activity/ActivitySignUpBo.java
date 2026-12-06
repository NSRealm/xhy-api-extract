package com.shy.db.spi.activity;

/**
 * 活动报名只读 BO——报名模块需要从活动读取的最小字段子集。
 * 用于解除 signup → activity 的编译期循环依赖。
 */
public class ActivitySignUpBo {

    /** 活动 ID */
    private Long id;

    /** 活动类型 */
    private Integer activityType;

    /** 审核状态 */
    private Integer auditStatus;

    /** 组织 ID */
    private Integer orgId;

    /** 分支 ID */
    private Integer branchId;

    /** 是否需要签到码 */
    private Boolean signWithCode;

    /** 是否开启签到（1=需要签到，0=不需要签到） */
    private Integer needSign;

    /** 是否开启签到打卡（打卡码是否必需） */
    private Boolean checkIn;

    /** 活动标题 */
    private String title;

    /** 活动开始时间 */
    private java.util.Date activityStartTime;

    /** 活动结束时间 */
    private java.util.Date activityEndTime;

    /** 「我的参与」主体类型（UserAttendSubjectTypeEnum.getType()，由实现方按 activityType 映射好） */
    private Integer attendSubjectType;

    // ===== getters =====

    public Long getId() {
        return id;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public Integer getOrgId() {
        return orgId;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public Boolean getSignWithCode() {
        return signWithCode;
    }

    public Integer getNeedSign() {
        return needSign;
    }

    public Boolean getCheckIn() {
        return checkIn;
    }

    public String getTitle() {
        return title;
    }

    public java.util.Date getActivityStartTime() {
        return activityStartTime;
    }

    public java.util.Date getActivityEndTime() {
        return activityEndTime;
    }

    public Integer getAttendSubjectType() {
        return attendSubjectType;
    }

    // ===== Builder-style setters =====

    public ActivitySignUpBo id(Long id) {
        this.id = id;
        return this;
    }

    public ActivitySignUpBo activityType(Integer activityType) {
        this.activityType = activityType;
        return this;
    }

    public ActivitySignUpBo auditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
        return this;
    }

    public ActivitySignUpBo orgId(Integer orgId) {
        this.orgId = orgId;
        return this;
    }

    public ActivitySignUpBo branchId(Integer branchId) {
        this.branchId = branchId;
        return this;
    }

    public ActivitySignUpBo signWithCode(Boolean signWithCode) {
        this.signWithCode = signWithCode;
        return this;
    }

    public ActivitySignUpBo needSign(Integer needSign) {
        this.needSign = needSign;
        return this;
    }

    public ActivitySignUpBo checkIn(Boolean checkIn) {
        this.checkIn = checkIn;
        return this;
    }

    public ActivitySignUpBo title(String title) {
        this.title = title;
        return this;
    }

    public ActivitySignUpBo activityStartTime(java.util.Date activityStartTime) {
        this.activityStartTime = activityStartTime;
        return this;
    }

    public ActivitySignUpBo activityEndTime(java.util.Date activityEndTime) {
        this.activityEndTime = activityEndTime;
        return this;
    }

    public ActivitySignUpBo attendSubjectType(Integer attendSubjectType) {
        this.attendSubjectType = attendSubjectType;
        return this;
    }
}