package com.shy.db.vo;

import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.export.excel.itfc.ExportBizProp;

/**
 * 考试结果列表按列导出的业务列对象。
 * 字段名与成绩列表静态列 prop 一一对应。
 * username/idCard 仅用于导出附件文件名，不参与 propValueMap，避免覆盖报名表单答案。
 */
public class ExamResultExportBo implements ExportBizProp {
    /**
     * 报名记录 id（signUserId），与表单答案 recordId 对齐
     */
    private Long id;
    @ReflectIgnore
    private String username;
    @ReflectIgnore
    private String idCard;
    private String jobName;
    private String createTime;
    private String examinationType;
    private String paperTitle;
    private String score;
    private String signPic;
    private String timeUsed;
    private String pass;
    private String expired;
    private String correctStatus;
    private String correctByName;
    private String correctTime;

    public ExamResultExportBo() {
    }

    /**
     * 报名记录 id（signUserId），与表单答案 recordId 对齐
     */
    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public String getExaminationType() {
        return this.examinationType;
    }

    public String getPaperTitle() {
        return this.paperTitle;
    }

    public String getScore() {
        return this.score;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public String getTimeUsed() {
        return this.timeUsed;
    }

    public String getPass() {
        return this.pass;
    }

    public String getExpired() {
        return this.expired;
    }

    public String getCorrectStatus() {
        return this.correctStatus;
    }

    public String getCorrectByName() {
        return this.correctByName;
    }

    public String getCorrectTime() {
        return this.correctTime;
    }

    /**
     * 报名记录 id（signUserId），与表单答案 recordId 对齐
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    public void setExaminationType(final String examinationType) {
        this.examinationType = examinationType;
    }

    public void setPaperTitle(final String paperTitle) {
        this.paperTitle = paperTitle;
    }

    public void setScore(final String score) {
        this.score = score;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setTimeUsed(final String timeUsed) {
        this.timeUsed = timeUsed;
    }

    public void setPass(final String pass) {
        this.pass = pass;
    }

    public void setExpired(final String expired) {
        this.expired = expired;
    }

    public void setCorrectStatus(final String correctStatus) {
        this.correctStatus = correctStatus;
    }

    public void setCorrectByName(final String correctByName) {
        this.correctByName = correctByName;
    }

    public void setCorrectTime(final String correctTime) {
        this.correctTime = correctTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExamResultExportBo)) return false;
        final ExamResultExportBo other = (ExamResultExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$examinationType = this.getExaminationType();
        final Object other$examinationType = other.getExaminationType();
        if (this$examinationType == null ? other$examinationType != null : !this$examinationType.equals(other$examinationType)) return false;
        final Object this$paperTitle = this.getPaperTitle();
        final Object other$paperTitle = other.getPaperTitle();
        if (this$paperTitle == null ? other$paperTitle != null : !this$paperTitle.equals(other$paperTitle)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$pass = this.getPass();
        final Object other$pass = other.getPass();
        if (this$pass == null ? other$pass != null : !this$pass.equals(other$pass)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$correctStatus = this.getCorrectStatus();
        final Object other$correctStatus = other.getCorrectStatus();
        if (this$correctStatus == null ? other$correctStatus != null : !this$correctStatus.equals(other$correctStatus)) return false;
        final Object this$correctByName = this.getCorrectByName();
        final Object other$correctByName = other.getCorrectByName();
        if (this$correctByName == null ? other$correctByName != null : !this$correctByName.equals(other$correctByName)) return false;
        final Object this$correctTime = this.getCorrectTime();
        final Object other$correctTime = other.getCorrectTime();
        if (this$correctTime == null ? other$correctTime != null : !this$correctTime.equals(other$correctTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExamResultExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $examinationType = this.getExaminationType();
        result = result * PRIME + ($examinationType == null ? 43 : $examinationType.hashCode());
        final Object $paperTitle = this.getPaperTitle();
        result = result * PRIME + ($paperTitle == null ? 43 : $paperTitle.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $pass = this.getPass();
        result = result * PRIME + ($pass == null ? 43 : $pass.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $correctStatus = this.getCorrectStatus();
        result = result * PRIME + ($correctStatus == null ? 43 : $correctStatus.hashCode());
        final Object $correctByName = this.getCorrectByName();
        result = result * PRIME + ($correctByName == null ? 43 : $correctByName.hashCode());
        final Object $correctTime = this.getCorrectTime();
        result = result * PRIME + ($correctTime == null ? 43 : $correctTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExamResultExportBo(id=" + this.getId() + ", username=" + this.getUsername() + ", idCard=" + this.getIdCard() + ", jobName=" + this.getJobName() + ", createTime=" + this.getCreateTime() + ", examinationType=" + this.getExaminationType() + ", paperTitle=" + this.getPaperTitle() + ", score=" + this.getScore() + ", signPic=" + this.getSignPic() + ", timeUsed=" + this.getTimeUsed() + ", pass=" + this.getPass() + ", expired=" + this.getExpired() + ", correctStatus=" + this.getCorrectStatus() + ", correctByName=" + this.getCorrectByName() + ", correctTime=" + this.getCorrectTime() + ")";
    }
}
