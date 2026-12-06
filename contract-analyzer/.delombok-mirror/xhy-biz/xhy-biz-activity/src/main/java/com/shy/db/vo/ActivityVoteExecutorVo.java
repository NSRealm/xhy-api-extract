package com.shy.db.vo;

import java.util.Date;

/**
 * 活动表决任务的执行人列表行（任务详情页「未完成/已完成」两个 tab 用）。
 * <p>与通用 {@code TaskExecutorVo} 的差异：执行主体按"表决票归属"展示——
 * 单位代表展示单位（会员身份=会员等级、执行主体=单位名称），个人会员展示本人（会员身份=本人会员等级）。
 * 会员等级按报名行 {@code member_id} 取，为空时按 {@code company_id} 反查兜底。</p>
 */
public class ActivityVoteExecutorVo {
    /**
     * 任务执行人记录 id（通知/通知记录按它定位）
     */
    private Long id;
    /**
     * 报名行主键（xhy_sign_up_user.id），排查数据/关联其他报名表时用
     */
    private Long signUserId;
    /**
     * 执行主体 id（用户 id）
     */
    private Long subjectId;
    /**
     * 主体类型：活动表决任务统一是 3（用户）
     */
    private Integer subjectType;
    /**
     * 会员身份文案：会员等级名称（`xhy_member.job_name`）；无等级时退回 单位会员 / 个人会员 / 用户
     */
    private String memberIdentity;
    /**
     * 执行主体名称：单位代表=单位名称，个人会员/用户=姓名
     */
    private String memberName;
    /**
     * 执行人（报名人）姓名
     */
    private String personName;
    /**
     * 执行人手机号
     */
    private String personMobile;
    /**
     * 会员类型：1 个人 / 2 单位 / null 无会籍（前端据此决定能否跳会员详情）
     */
    private Integer memberType;
    /**
     * 任务执行状态：0 未完成 / 1 已完成
     */
    private Integer executeStatus;
    /**
     * 同 executeStatus（与通用 VO 字段对齐，前端按它判失效）
     */
    private Integer executeStatusCode;
    /**
     * 完成时间
     */
    private Date finishTime;
    /**
     * 完成人 userId
     */
    private Long executeUser;
    /**
     * 完成人姓名
     */
    private String executorName;

    public ActivityVoteExecutorVo() {
    }

    /**
     * 任务执行人记录 id（通知/通知记录按它定位）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 报名行主键（xhy_sign_up_user.id），排查数据/关联其他报名表时用
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 执行主体 id（用户 id）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 主体类型：活动表决任务统一是 3（用户）
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 会员身份文案：会员等级名称（`xhy_member.job_name`）；无等级时退回 单位会员 / 个人会员 / 用户
     */
    public String getMemberIdentity() {
        return this.memberIdentity;
    }

    /**
     * 执行主体名称：单位代表=单位名称，个人会员/用户=姓名
     */
    public String getMemberName() {
        return this.memberName;
    }

    /**
     * 执行人（报名人）姓名
     */
    public String getPersonName() {
        return this.personName;
    }

    /**
     * 执行人手机号
     */
    public String getPersonMobile() {
        return this.personMobile;
    }

    /**
     * 会员类型：1 个人 / 2 单位 / null 无会籍（前端据此决定能否跳会员详情）
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 任务执行状态：0 未完成 / 1 已完成
     */
    public Integer getExecuteStatus() {
        return this.executeStatus;
    }

    /**
     * 同 executeStatus（与通用 VO 字段对齐，前端按它判失效）
     */
    public Integer getExecuteStatusCode() {
        return this.executeStatusCode;
    }

    /**
     * 完成时间
     */
    public Date getFinishTime() {
        return this.finishTime;
    }

    /**
     * 完成人 userId
     */
    public Long getExecuteUser() {
        return this.executeUser;
    }

    /**
     * 完成人姓名
     */
    public String getExecutorName() {
        return this.executorName;
    }

    /**
     * 任务执行人记录 id（通知/通知记录按它定位）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 报名行主键（xhy_sign_up_user.id），排查数据/关联其他报名表时用
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 执行主体 id（用户 id）
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 主体类型：活动表决任务统一是 3（用户）
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 会员身份文案：会员等级名称（`xhy_member.job_name`）；无等级时退回 单位会员 / 个人会员 / 用户
     */
    public void setMemberIdentity(final String memberIdentity) {
        this.memberIdentity = memberIdentity;
    }

    /**
     * 执行主体名称：单位代表=单位名称，个人会员/用户=姓名
     */
    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    /**
     * 执行人（报名人）姓名
     */
    public void setPersonName(final String personName) {
        this.personName = personName;
    }

    /**
     * 执行人手机号
     */
    public void setPersonMobile(final String personMobile) {
        this.personMobile = personMobile;
    }

    /**
     * 会员类型：1 个人 / 2 单位 / null 无会籍（前端据此决定能否跳会员详情）
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 任务执行状态：0 未完成 / 1 已完成
     */
    public void setExecuteStatus(final Integer executeStatus) {
        this.executeStatus = executeStatus;
    }

    /**
     * 同 executeStatus（与通用 VO 字段对齐，前端按它判失效）
     */
    public void setExecuteStatusCode(final Integer executeStatusCode) {
        this.executeStatusCode = executeStatusCode;
    }

    /**
     * 完成时间
     */
    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
    }

    /**
     * 完成人 userId
     */
    public void setExecuteUser(final Long executeUser) {
        this.executeUser = executeUser;
    }

    /**
     * 完成人姓名
     */
    public void setExecutorName(final String executorName) {
        this.executorName = executorName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityVoteExecutorVo)) return false;
        final ActivityVoteExecutorVo other = (ActivityVoteExecutorVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$executeStatus = this.getExecuteStatus();
        final Object other$executeStatus = other.getExecuteStatus();
        if (this$executeStatus == null ? other$executeStatus != null : !this$executeStatus.equals(other$executeStatus)) return false;
        final Object this$executeStatusCode = this.getExecuteStatusCode();
        final Object other$executeStatusCode = other.getExecuteStatusCode();
        if (this$executeStatusCode == null ? other$executeStatusCode != null : !this$executeStatusCode.equals(other$executeStatusCode)) return false;
        final Object this$executeUser = this.getExecuteUser();
        final Object other$executeUser = other.getExecuteUser();
        if (this$executeUser == null ? other$executeUser != null : !this$executeUser.equals(other$executeUser)) return false;
        final Object this$memberIdentity = this.getMemberIdentity();
        final Object other$memberIdentity = other.getMemberIdentity();
        if (this$memberIdentity == null ? other$memberIdentity != null : !this$memberIdentity.equals(other$memberIdentity)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$personName = this.getPersonName();
        final Object other$personName = other.getPersonName();
        if (this$personName == null ? other$personName != null : !this$personName.equals(other$personName)) return false;
        final Object this$personMobile = this.getPersonMobile();
        final Object other$personMobile = other.getPersonMobile();
        if (this$personMobile == null ? other$personMobile != null : !this$personMobile.equals(other$personMobile)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        final Object this$executorName = this.getExecutorName();
        final Object other$executorName = other.getExecutorName();
        if (this$executorName == null ? other$executorName != null : !this$executorName.equals(other$executorName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityVoteExecutorVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $executeStatus = this.getExecuteStatus();
        result = result * PRIME + ($executeStatus == null ? 43 : $executeStatus.hashCode());
        final Object $executeStatusCode = this.getExecuteStatusCode();
        result = result * PRIME + ($executeStatusCode == null ? 43 : $executeStatusCode.hashCode());
        final Object $executeUser = this.getExecuteUser();
        result = result * PRIME + ($executeUser == null ? 43 : $executeUser.hashCode());
        final Object $memberIdentity = this.getMemberIdentity();
        result = result * PRIME + ($memberIdentity == null ? 43 : $memberIdentity.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $personName = this.getPersonName();
        result = result * PRIME + ($personName == null ? 43 : $personName.hashCode());
        final Object $personMobile = this.getPersonMobile();
        result = result * PRIME + ($personMobile == null ? 43 : $personMobile.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        final Object $executorName = this.getExecutorName();
        result = result * PRIME + ($executorName == null ? 43 : $executorName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityVoteExecutorVo(id=" + this.getId() + ", signUserId=" + this.getSignUserId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", memberIdentity=" + this.getMemberIdentity() + ", memberName=" + this.getMemberName() + ", personName=" + this.getPersonName() + ", personMobile=" + this.getPersonMobile() + ", memberType=" + this.getMemberType() + ", executeStatus=" + this.getExecuteStatus() + ", executeStatusCode=" + this.getExecuteStatusCode() + ", finishTime=" + this.getFinishTime() + ", executeUser=" + this.getExecuteUser() + ", executorName=" + this.getExecutorName() + ")";
    }
}
