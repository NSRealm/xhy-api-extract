package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.DesensitizationTypeEnum;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/8/1
 * @desc
 */
public class ExaminationResultVo {
    private Long id;
    private Boolean needCorrect;
    /**
     * 批改状态：0 待批改 / 1 已批改 / 2 系统评分（由 needCorrect + correctBy 推导）
     */
    private Integer correctStatus;
    /**
     * 最近一次人工批改人 xhy_user.id
     */
    private Long correctBy;
    /**
     * 最近一次人工批改人姓名
     */
    private String correctByName;
    /**
     * 最近一次人工批改时间
     */
    private Date correctTime;
    /**
     * 该卷是否存在可人工评分的题型
     */
    private Boolean canCorrect;
    private Boolean pass;
    private Date createTime;
    private Date updateTime;
    private Double score;
    private String signPic;
    private Integer examinationType;
    private Long userId;
    private Long signUserId;
    private Long memberId;
    private Long examinationId;
    private Long paperId;
    /**
     * 实际答卷关联试卷的当前名称；历史未记录时为空。
     */
    private String paperTitle;
    private Integer shId;
    private String questionnaireName;
    private String username;
    private String companyName;
    private String companyJob;
    private String jobName;
    private Integer deployAnswer;
    private Integer timeUsed;
    private String timeUsedFormat;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private Integer drawNo;
    /**
     * 是否已过报名有效期（与报名人 expireTime 同步；过期记录不占用考试次数）
     */
    private Boolean expired;
    /**
     * 报名表单答案（fieldId -> 答案项），列表按报名表单字段展示用
     */
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    /**
     * MMS 列表：pending 未考试 / done 已考试
     */
    private String listType;
    /**
     * 列表是否展示「开始考试」
     */
    private Boolean canStart;
    /**
     * 开始考试用的当前有效报名号；历史答卷上的 signUserId 只追溯，不开考。
     */
    private Long startSignUserId;
    /**
     * 是否允许查看成绩详情（成绩已公布且非待批改）
     */
    private Boolean canViewResult;
    /**
     * pendingExam / pendingCorrect / pendingPublish / passed / failed
     */
    private String passStatus;

    public String getTimeUsedFormat() {
        return timeUsed == null ? "未知" : timeUsed / 60 + "分" + timeUsed % 60 + "秒";
    }

    public ExaminationResultVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Boolean getNeedCorrect() {
        return this.needCorrect;
    }

    /**
     * 批改状态：0 待批改 / 1 已批改 / 2 系统评分（由 needCorrect + correctBy 推导）
     */
    public Integer getCorrectStatus() {
        return this.correctStatus;
    }

    /**
     * 最近一次人工批改人 xhy_user.id
     */
    public Long getCorrectBy() {
        return this.correctBy;
    }

    /**
     * 最近一次人工批改人姓名
     */
    public String getCorrectByName() {
        return this.correctByName;
    }

    /**
     * 最近一次人工批改时间
     */
    public Date getCorrectTime() {
        return this.correctTime;
    }

    /**
     * 该卷是否存在可人工评分的题型
     */
    public Boolean getCanCorrect() {
        return this.canCorrect;
    }

    public Boolean getPass() {
        return this.pass;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Double getScore() {
        return this.score;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public Integer getExaminationType() {
        return this.examinationType;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * 实际答卷关联试卷的当前名称；历史未记录时为空。
     */
    public String getPaperTitle() {
        return this.paperTitle;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getQuestionnaireName() {
        return this.questionnaireName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getDeployAnswer() {
        return this.deployAnswer;
    }

    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Integer getDrawNo() {
        return this.drawNo;
    }

    /**
     * 是否已过报名有效期（与报名人 expireTime 同步；过期记录不占用考试次数）
     */
    public Boolean getExpired() {
        return this.expired;
    }

    /**
     * 报名表单答案（fieldId -> 答案项），列表按报名表单字段展示用
     */
    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * MMS 列表：pending 未考试 / done 已考试
     */
    public String getListType() {
        return this.listType;
    }

    /**
     * 列表是否展示「开始考试」
     */
    public Boolean getCanStart() {
        return this.canStart;
    }

    /**
     * 开始考试用的当前有效报名号；历史答卷上的 signUserId 只追溯，不开考。
     */
    public Long getStartSignUserId() {
        return this.startSignUserId;
    }

    /**
     * 是否允许查看成绩详情（成绩已公布且非待批改）
     */
    public Boolean getCanViewResult() {
        return this.canViewResult;
    }

    /**
     * pendingExam / pendingCorrect / pendingPublish / passed / failed
     */
    public String getPassStatus() {
        return this.passStatus;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setNeedCorrect(final Boolean needCorrect) {
        this.needCorrect = needCorrect;
    }

    /**
     * 批改状态：0 待批改 / 1 已批改 / 2 系统评分（由 needCorrect + correctBy 推导）
     */
    public void setCorrectStatus(final Integer correctStatus) {
        this.correctStatus = correctStatus;
    }

    /**
     * 最近一次人工批改人 xhy_user.id
     */
    public void setCorrectBy(final Long correctBy) {
        this.correctBy = correctBy;
    }

    /**
     * 最近一次人工批改人姓名
     */
    public void setCorrectByName(final String correctByName) {
        this.correctByName = correctByName;
    }

    /**
     * 最近一次人工批改时间
     */
    public void setCorrectTime(final Date correctTime) {
        this.correctTime = correctTime;
    }

    /**
     * 该卷是否存在可人工评分的题型
     */
    public void setCanCorrect(final Boolean canCorrect) {
        this.canCorrect = canCorrect;
    }

    public void setPass(final Boolean pass) {
        this.pass = pass;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setExaminationType(final Integer examinationType) {
        this.examinationType = examinationType;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * 实际答卷关联试卷的当前名称；历史未记录时为空。
     */
    public void setPaperTitle(final String paperTitle) {
        this.paperTitle = paperTitle;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setQuestionnaireName(final String questionnaireName) {
        this.questionnaireName = questionnaireName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setDeployAnswer(final Integer deployAnswer) {
        this.deployAnswer = deployAnswer;
    }

    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    public void setTimeUsedFormat(final String timeUsedFormat) {
        this.timeUsedFormat = timeUsedFormat;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setDrawNo(final Integer drawNo) {
        this.drawNo = drawNo;
    }

    /**
     * 是否已过报名有效期（与报名人 expireTime 同步；过期记录不占用考试次数）
     */
    public void setExpired(final Boolean expired) {
        this.expired = expired;
    }

    /**
     * 报名表单答案（fieldId -> 答案项），列表按报名表单字段展示用
     */
    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * MMS 列表：pending 未考试 / done 已考试
     */
    public void setListType(final String listType) {
        this.listType = listType;
    }

    /**
     * 列表是否展示「开始考试」
     */
    public void setCanStart(final Boolean canStart) {
        this.canStart = canStart;
    }

    /**
     * 开始考试用的当前有效报名号；历史答卷上的 signUserId 只追溯，不开考。
     */
    public void setStartSignUserId(final Long startSignUserId) {
        this.startSignUserId = startSignUserId;
    }

    /**
     * 是否允许查看成绩详情（成绩已公布且非待批改）
     */
    public void setCanViewResult(final Boolean canViewResult) {
        this.canViewResult = canViewResult;
    }

    /**
     * pendingExam / pendingCorrect / pendingPublish / passed / failed
     */
    public void setPassStatus(final String passStatus) {
        this.passStatus = passStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationResultVo)) return false;
        final ExaminationResultVo other = (ExaminationResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$needCorrect = this.getNeedCorrect();
        final Object other$needCorrect = other.getNeedCorrect();
        if (this$needCorrect == null ? other$needCorrect != null : !this$needCorrect.equals(other$needCorrect)) return false;
        final Object this$correctStatus = this.getCorrectStatus();
        final Object other$correctStatus = other.getCorrectStatus();
        if (this$correctStatus == null ? other$correctStatus != null : !this$correctStatus.equals(other$correctStatus)) return false;
        final Object this$correctBy = this.getCorrectBy();
        final Object other$correctBy = other.getCorrectBy();
        if (this$correctBy == null ? other$correctBy != null : !this$correctBy.equals(other$correctBy)) return false;
        final Object this$canCorrect = this.getCanCorrect();
        final Object other$canCorrect = other.getCanCorrect();
        if (this$canCorrect == null ? other$canCorrect != null : !this$canCorrect.equals(other$canCorrect)) return false;
        final Object this$pass = this.getPass();
        final Object other$pass = other.getPass();
        if (this$pass == null ? other$pass != null : !this$pass.equals(other$pass)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$examinationType = this.getExaminationType();
        final Object other$examinationType = other.getExaminationType();
        if (this$examinationType == null ? other$examinationType != null : !this$examinationType.equals(other$examinationType)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deployAnswer = this.getDeployAnswer();
        final Object other$deployAnswer = other.getDeployAnswer();
        if (this$deployAnswer == null ? other$deployAnswer != null : !this$deployAnswer.equals(other$deployAnswer)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$drawNo = this.getDrawNo();
        final Object other$drawNo = other.getDrawNo();
        if (this$drawNo == null ? other$drawNo != null : !this$drawNo.equals(other$drawNo)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$canStart = this.getCanStart();
        final Object other$canStart = other.getCanStart();
        if (this$canStart == null ? other$canStart != null : !this$canStart.equals(other$canStart)) return false;
        final Object this$startSignUserId = this.getStartSignUserId();
        final Object other$startSignUserId = other.getStartSignUserId();
        if (this$startSignUserId == null ? other$startSignUserId != null : !this$startSignUserId.equals(other$startSignUserId)) return false;
        final Object this$canViewResult = this.getCanViewResult();
        final Object other$canViewResult = other.getCanViewResult();
        if (this$canViewResult == null ? other$canViewResult != null : !this$canViewResult.equals(other$canViewResult)) return false;
        final Object this$correctByName = this.getCorrectByName();
        final Object other$correctByName = other.getCorrectByName();
        if (this$correctByName == null ? other$correctByName != null : !this$correctByName.equals(other$correctByName)) return false;
        final Object this$correctTime = this.getCorrectTime();
        final Object other$correctTime = other.getCorrectTime();
        if (this$correctTime == null ? other$correctTime != null : !this$correctTime.equals(other$correctTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$paperTitle = this.getPaperTitle();
        final Object other$paperTitle = other.getPaperTitle();
        if (this$paperTitle == null ? other$paperTitle != null : !this$paperTitle.equals(other$paperTitle)) return false;
        final Object this$questionnaireName = this.getQuestionnaireName();
        final Object other$questionnaireName = other.getQuestionnaireName();
        if (this$questionnaireName == null ? other$questionnaireName != null : !this$questionnaireName.equals(other$questionnaireName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$timeUsedFormat = this.getTimeUsedFormat();
        final Object other$timeUsedFormat = other.getTimeUsedFormat();
        if (this$timeUsedFormat == null ? other$timeUsedFormat != null : !this$timeUsedFormat.equals(other$timeUsedFormat)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$listType = this.getListType();
        final Object other$listType = other.getListType();
        if (this$listType == null ? other$listType != null : !this$listType.equals(other$listType)) return false;
        final Object this$passStatus = this.getPassStatus();
        final Object other$passStatus = other.getPassStatus();
        if (this$passStatus == null ? other$passStatus != null : !this$passStatus.equals(other$passStatus)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $needCorrect = this.getNeedCorrect();
        result = result * PRIME + ($needCorrect == null ? 43 : $needCorrect.hashCode());
        final Object $correctStatus = this.getCorrectStatus();
        result = result * PRIME + ($correctStatus == null ? 43 : $correctStatus.hashCode());
        final Object $correctBy = this.getCorrectBy();
        result = result * PRIME + ($correctBy == null ? 43 : $correctBy.hashCode());
        final Object $canCorrect = this.getCanCorrect();
        result = result * PRIME + ($canCorrect == null ? 43 : $canCorrect.hashCode());
        final Object $pass = this.getPass();
        result = result * PRIME + ($pass == null ? 43 : $pass.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $examinationType = this.getExaminationType();
        result = result * PRIME + ($examinationType == null ? 43 : $examinationType.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deployAnswer = this.getDeployAnswer();
        result = result * PRIME + ($deployAnswer == null ? 43 : $deployAnswer.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $drawNo = this.getDrawNo();
        result = result * PRIME + ($drawNo == null ? 43 : $drawNo.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $canStart = this.getCanStart();
        result = result * PRIME + ($canStart == null ? 43 : $canStart.hashCode());
        final Object $startSignUserId = this.getStartSignUserId();
        result = result * PRIME + ($startSignUserId == null ? 43 : $startSignUserId.hashCode());
        final Object $canViewResult = this.getCanViewResult();
        result = result * PRIME + ($canViewResult == null ? 43 : $canViewResult.hashCode());
        final Object $correctByName = this.getCorrectByName();
        result = result * PRIME + ($correctByName == null ? 43 : $correctByName.hashCode());
        final Object $correctTime = this.getCorrectTime();
        result = result * PRIME + ($correctTime == null ? 43 : $correctTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $paperTitle = this.getPaperTitle();
        result = result * PRIME + ($paperTitle == null ? 43 : $paperTitle.hashCode());
        final Object $questionnaireName = this.getQuestionnaireName();
        result = result * PRIME + ($questionnaireName == null ? 43 : $questionnaireName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $timeUsedFormat = this.getTimeUsedFormat();
        result = result * PRIME + ($timeUsedFormat == null ? 43 : $timeUsedFormat.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $listType = this.getListType();
        result = result * PRIME + ($listType == null ? 43 : $listType.hashCode());
        final Object $passStatus = this.getPassStatus();
        result = result * PRIME + ($passStatus == null ? 43 : $passStatus.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationResultVo(id=" + this.getId() + ", needCorrect=" + this.getNeedCorrect() + ", correctStatus=" + this.getCorrectStatus() + ", correctBy=" + this.getCorrectBy() + ", correctByName=" + this.getCorrectByName() + ", correctTime=" + this.getCorrectTime() + ", canCorrect=" + this.getCanCorrect() + ", pass=" + this.getPass() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", score=" + this.getScore() + ", signPic=" + this.getSignPic() + ", examinationType=" + this.getExaminationType() + ", userId=" + this.getUserId() + ", signUserId=" + this.getSignUserId() + ", memberId=" + this.getMemberId() + ", examinationId=" + this.getExaminationId() + ", paperId=" + this.getPaperId() + ", paperTitle=" + this.getPaperTitle() + ", shId=" + this.getShId() + ", questionnaireName=" + this.getQuestionnaireName() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ", deployAnswer=" + this.getDeployAnswer() + ", timeUsed=" + this.getTimeUsed() + ", timeUsedFormat=" + this.getTimeUsedFormat() + ", mobile=" + this.getMobile() + ", drawNo=" + this.getDrawNo() + ", expired=" + this.getExpired() + ", fieldAnswers=" + this.getFieldAnswers() + ", listType=" + this.getListType() + ", canStart=" + this.getCanStart() + ", startSignUserId=" + this.getStartSignUserId() + ", canViewResult=" + this.getCanViewResult() + ", passStatus=" + this.getPassStatus() + ")";
    }
}
