package com.shy.common.export.excel.exp;

import com.shy.common.export.excel.itfc.ExportBizProp;

/**
 * 问卷/信息收集/数据上报提交记录导出业务字段
 */
public class QuestionnaireCommitExportBo implements ExportBizProp {
    private Long id;
    private String username;
    private String companyName;
    private String memberName;
    private String jobName;
    private String mobile;
    private String createTime;
    /**
     * 答题时长，与列表一致：X分Y秒
     */
    private String timeUsed;
    private String idCard;

    public QuestionnaireCommitExportBo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    /**
     * 答题时长，与列表一致：X分Y秒
     */
    public String getTimeUsed() {
        return this.timeUsed;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    /**
     * 答题时长，与列表一致：X分Y秒
     */
    public void setTimeUsed(final String timeUsed) {
        this.timeUsed = timeUsed;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireCommitExportBo)) return false;
        final QuestionnaireCommitExportBo other = (QuestionnaireCommitExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireCommitExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireCommitExportBo(id=" + this.getId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", mobile=" + this.getMobile() + ", createTime=" + this.getCreateTime() + ", timeUsed=" + this.getTimeUsed() + ", idCard=" + this.getIdCard() + ")";
    }
}
