package com.shy.db.vo;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.itfc.DisposeJobName;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/7/6
 * @desc
 */
public class QuestionnaireCommitRecordVo implements DisposeJobName, ListColumnItem {
    private Long recordId;
    private String username;
    private String companyName;
    private String memberName;
    private String jobName;
    private String mobile;
    private Date createTime;
    /**
     * 答题用时，单位秒
     */
    private Integer timeUsed;
    /**
     * 答题时长展示，与考试成绩列表一致：X分Y秒
     */
    private String timeUsedFormat;
    private Long userId;
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    private List<PageFieldBo> pageFieldAnswers;

    @Override
    public Long getId() {
        return recordId != null ? Long.valueOf(recordId) : null;
    }

    public String getTimeUsedFormat() {
        return timeUsed == null ? "未知" : timeUsed / 60 + "分" + timeUsed % 60 + "秒";
    }

    public QuestionnaireCommitRecordVo() {
    }

    public Long getRecordId() {
        return this.recordId;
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

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 答题用时，单位秒
     */
    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public List<PageFieldBo> getPageFieldAnswers() {
        return this.pageFieldAnswers;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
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

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 答题用时，单位秒
     */
    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    /**
     * 答题时长展示，与考试成绩列表一致：X分Y秒
     */
    public void setTimeUsedFormat(final String timeUsedFormat) {
        this.timeUsedFormat = timeUsedFormat;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setPageFieldAnswers(final List<PageFieldBo> pageFieldAnswers) {
        this.pageFieldAnswers = pageFieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireCommitRecordVo)) return false;
        final QuestionnaireCommitRecordVo other = (QuestionnaireCommitRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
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
        final Object this$timeUsedFormat = this.getTimeUsedFormat();
        final Object other$timeUsedFormat = other.getTimeUsedFormat();
        if (this$timeUsedFormat == null ? other$timeUsedFormat != null : !this$timeUsedFormat.equals(other$timeUsedFormat)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$pageFieldAnswers = this.getPageFieldAnswers();
        final Object other$pageFieldAnswers = other.getPageFieldAnswers();
        if (this$pageFieldAnswers == null ? other$pageFieldAnswers != null : !this$pageFieldAnswers.equals(other$pageFieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireCommitRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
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
        final Object $timeUsedFormat = this.getTimeUsedFormat();
        result = result * PRIME + ($timeUsedFormat == null ? 43 : $timeUsedFormat.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $pageFieldAnswers = this.getPageFieldAnswers();
        result = result * PRIME + ($pageFieldAnswers == null ? 43 : $pageFieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireCommitRecordVo(recordId=" + this.getRecordId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", mobile=" + this.getMobile() + ", createTime=" + this.getCreateTime() + ", timeUsed=" + this.getTimeUsed() + ", timeUsedFormat=" + this.getTimeUsedFormat() + ", userId=" + this.getUserId() + ", fieldAnswers=" + this.getFieldAnswers() + ", pageFieldAnswers=" + this.getPageFieldAnswers() + ")";
    }
}
