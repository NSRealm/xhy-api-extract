package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 职业技能认定-考生信息（报名拓展，按批次+报名人员一条）
 */
@Table(name = "`xhy_skill_exam_user`")
public class XhySkillExamUser implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`exam_id`")
    private Long examId;
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 准考证号
     */
    @Column(name = "`admission_no`")
    private String admissionNo;
    /**
     * 考生总分（各卷大题得分汇总）
     */
    @Column(name = "`total_score`")
    private BigDecimal totalScore;
    /**
     * 0未开始 1考评中 2已完成 3已弃考
     */
    @Column(name = "`score_status`")
    private Integer scoreStatus;
    @Column(name = "`finish_time`")
    private Date finishTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    private String idCard;
    /**
     * 成绩列表展示：当前汇总的考卷
     */
    @Transient
    private Long paperId;
    @Transient
    private String paperTitle;
    /**
     * 成绩列表展示：通过状态（接口按考卷及格分现算，不落库）
     * -1未判定 0未通过 1通过
     */
    @Transient
    private Integer passStatus;
    private static final long serialVersionUID = 1L;

    public XhySkillExamUser() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExamId() {
        return this.examId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 准考证号
     */
    public String getAdmissionNo() {
        return this.admissionNo;
    }

    /**
     * 考生总分（各卷大题得分汇总）
     */
    public BigDecimal getTotalScore() {
        return this.totalScore;
    }

    /**
     * 0未开始 1考评中 2已完成 3已弃考
     */
    public Integer getScoreStatus() {
        return this.scoreStatus;
    }

    public Date getFinishTime() {
        return this.finishTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 成绩列表展示：当前汇总的考卷
     */
    public Long getPaperId() {
        return this.paperId;
    }

    public String getPaperTitle() {
        return this.paperTitle;
    }

    /**
     * 成绩列表展示：通过状态（接口按考卷及格分现算，不落库）
     * -1未判定 0未通过 1通过
     */
    public Integer getPassStatus() {
        return this.passStatus;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExamId(final Long examId) {
        this.examId = examId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 准考证号
     */
    public void setAdmissionNo(final String admissionNo) {
        this.admissionNo = admissionNo;
    }

    /**
     * 考生总分（各卷大题得分汇总）
     */
    public void setTotalScore(final BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    /**
     * 0未开始 1考评中 2已完成 3已弃考
     */
    public void setScoreStatus(final Integer scoreStatus) {
        this.scoreStatus = scoreStatus;
    }

    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 成绩列表展示：当前汇总的考卷
     */
    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    public void setPaperTitle(final String paperTitle) {
        this.paperTitle = paperTitle;
    }

    /**
     * 成绩列表展示：通过状态（接口按考卷及格分现算，不落库）
     * -1未判定 0未通过 1通过
     */
    public void setPassStatus(final Integer passStatus) {
        this.passStatus = passStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySkillExamUser)) return false;
        final XhySkillExamUser other = (XhySkillExamUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examId = this.getExamId();
        final Object other$examId = other.getExamId();
        if (this$examId == null ? other$examId != null : !this$examId.equals(other$examId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$scoreStatus = this.getScoreStatus();
        final Object other$scoreStatus = other.getScoreStatus();
        if (this$scoreStatus == null ? other$scoreStatus != null : !this$scoreStatus.equals(other$scoreStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$passStatus = this.getPassStatus();
        final Object other$passStatus = other.getPassStatus();
        if (this$passStatus == null ? other$passStatus != null : !this$passStatus.equals(other$passStatus)) return false;
        final Object this$admissionNo = this.getAdmissionNo();
        final Object other$admissionNo = other.getAdmissionNo();
        if (this$admissionNo == null ? other$admissionNo != null : !this$admissionNo.equals(other$admissionNo)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$paperTitle = this.getPaperTitle();
        final Object other$paperTitle = other.getPaperTitle();
        if (this$paperTitle == null ? other$paperTitle != null : !this$paperTitle.equals(other$paperTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySkillExamUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examId = this.getExamId();
        result = result * PRIME + ($examId == null ? 43 : $examId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $scoreStatus = this.getScoreStatus();
        result = result * PRIME + ($scoreStatus == null ? 43 : $scoreStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $passStatus = this.getPassStatus();
        result = result * PRIME + ($passStatus == null ? 43 : $passStatus.hashCode());
        final Object $admissionNo = this.getAdmissionNo();
        result = result * PRIME + ($admissionNo == null ? 43 : $admissionNo.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $paperTitle = this.getPaperTitle();
        result = result * PRIME + ($paperTitle == null ? 43 : $paperTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySkillExamUser(id=" + this.getId() + ", shId=" + this.getShId() + ", examId=" + this.getExamId() + ", signUserId=" + this.getSignUserId() + ", userId=" + this.getUserId() + ", admissionNo=" + this.getAdmissionNo() + ", totalScore=" + this.getTotalScore() + ", scoreStatus=" + this.getScoreStatus() + ", finishTime=" + this.getFinishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", idCard=" + this.getIdCard() + ", paperId=" + this.getPaperId() + ", paperTitle=" + this.getPaperTitle() + ", passStatus=" + this.getPassStatus() + ")";
    }
}
