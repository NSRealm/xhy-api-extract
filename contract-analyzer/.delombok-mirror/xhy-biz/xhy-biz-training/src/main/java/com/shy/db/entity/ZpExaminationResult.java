package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.db.bo.RaceResultVo;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_examination_result`")
public class ZpExaminationResult implements Serializable, RaceResultVo {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 考试id
     */
    @Column(name = "`examination_id`")
    private Long examinationId;
    /**
     * 本次答卷使用的试卷；历史答卷为空时兼容原单卷配置。
     */
    @Column(name = "`paper_id`")
    private Long paperId;
    /**
     * 报名id，因为报名可能配置有效期，报名过期后需要重新报名
     * 同一个userId可能报名多次，每次报名可能限制考试次数，所以需要跟进报名id区分
     */
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "open_id")
    @JsonIgnore
    private String openId;
    @Column(name = "`examination_type`")
    private Integer examinationType;
    /**
     * 考试用时，单位秒
     */
    @Column(name = "`time_used`")
    private Integer timeUsed;
    /**
     * 考试总分
     */
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`pass`")
    private Boolean pass;
    @Column(name = "`need_correct`")
    private Boolean needCorrect;
    /**
     * 最近一次人工批改人（xhy_user.id）；为空表示未人工批改
     */
    @Column(name = "`correct_by`")
    private Long correctBy;
    /**
     * 最近一次人工批改时间
     */
    @Column(name = "`correct_time`")
    private Date correctTime;
    @Column(name = "`commited`")
    private Boolean commited;
    /**
     * 考生确认本次正式考试成绩的签名图片
     */
    @Column(name = "`sign_pic`")
    private String signPic;
    /**
     * 下一场考试id
     */
    @Transient
    private Long nextExaminationId;
    /**
     * 排名
     */
    @Transient
    private Integer rankNum;
    /**
     * 答题准确率
     */
    @Transient
    private BigDecimal precision;
    private static final long serialVersionUID = 1L;

    @Override
    public Long getRaceExaminationId() {
        return examinationId;
    }

    public ZpExaminationResult() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 考试id
     */
    public Long getExaminationId() {
        return this.examinationId;
    }

    /**
     * 本次答卷使用的试卷；历史答卷为空时兼容原单卷配置。
     */
    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * 报名id，因为报名可能配置有效期，报名过期后需要重新报名
     * 同一个userId可能报名多次，每次报名可能限制考试次数，所以需要跟进报名id区分
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public Integer getExaminationType() {
        return this.examinationType;
    }

    /**
     * 考试用时，单位秒
     */
    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    /**
     * 考试总分
     */
    public Double getScore() {
        return this.score;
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

    public Boolean getPass() {
        return this.pass;
    }

    public Boolean getNeedCorrect() {
        return this.needCorrect;
    }

    /**
     * 最近一次人工批改人（xhy_user.id）；为空表示未人工批改
     */
    public Long getCorrectBy() {
        return this.correctBy;
    }

    /**
     * 最近一次人工批改时间
     */
    public Date getCorrectTime() {
        return this.correctTime;
    }

    public Boolean getCommited() {
        return this.commited;
    }

    /**
     * 考生确认本次正式考试成绩的签名图片
     */
    public String getSignPic() {
        return this.signPic;
    }

    /**
     * 下一场考试id
     */
    public Long getNextExaminationId() {
        return this.nextExaminationId;
    }

    /**
     * 排名
     */
    public Integer getRankNum() {
        return this.rankNum;
    }

    /**
     * 答题准确率
     */
    public BigDecimal getPrecision() {
        return this.precision;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 考试id
     */
    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    /**
     * 本次答卷使用的试卷；历史答卷为空时兼容原单卷配置。
     */
    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * 报名id，因为报名可能配置有效期，报名过期后需要重新报名
     * 同一个userId可能报名多次，每次报名可能限制考试次数，所以需要跟进报名id区分
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setExaminationType(final Integer examinationType) {
        this.examinationType = examinationType;
    }

    /**
     * 考试用时，单位秒
     */
    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    /**
     * 考试总分
     */
    public void setScore(final Double score) {
        this.score = score;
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

    public void setPass(final Boolean pass) {
        this.pass = pass;
    }

    public void setNeedCorrect(final Boolean needCorrect) {
        this.needCorrect = needCorrect;
    }

    /**
     * 最近一次人工批改人（xhy_user.id）；为空表示未人工批改
     */
    public void setCorrectBy(final Long correctBy) {
        this.correctBy = correctBy;
    }

    /**
     * 最近一次人工批改时间
     */
    public void setCorrectTime(final Date correctTime) {
        this.correctTime = correctTime;
    }

    public void setCommited(final Boolean commited) {
        this.commited = commited;
    }

    /**
     * 考生确认本次正式考试成绩的签名图片
     */
    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    /**
     * 下一场考试id
     */
    public void setNextExaminationId(final Long nextExaminationId) {
        this.nextExaminationId = nextExaminationId;
    }

    /**
     * 排名
     */
    public void setRankNum(final Integer rankNum) {
        this.rankNum = rankNum;
    }

    /**
     * 答题准确率
     */
    public void setPrecision(final BigDecimal precision) {
        this.precision = precision;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExaminationResult)) return false;
        final ZpExaminationResult other = (ZpExaminationResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$examinationType = this.getExaminationType();
        final Object other$examinationType = other.getExaminationType();
        if (this$examinationType == null ? other$examinationType != null : !this$examinationType.equals(other$examinationType)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$pass = this.getPass();
        final Object other$pass = other.getPass();
        if (this$pass == null ? other$pass != null : !this$pass.equals(other$pass)) return false;
        final Object this$needCorrect = this.getNeedCorrect();
        final Object other$needCorrect = other.getNeedCorrect();
        if (this$needCorrect == null ? other$needCorrect != null : !this$needCorrect.equals(other$needCorrect)) return false;
        final Object this$correctBy = this.getCorrectBy();
        final Object other$correctBy = other.getCorrectBy();
        if (this$correctBy == null ? other$correctBy != null : !this$correctBy.equals(other$correctBy)) return false;
        final Object this$commited = this.getCommited();
        final Object other$commited = other.getCommited();
        if (this$commited == null ? other$commited != null : !this$commited.equals(other$commited)) return false;
        final Object this$nextExaminationId = this.getNextExaminationId();
        final Object other$nextExaminationId = other.getNextExaminationId();
        if (this$nextExaminationId == null ? other$nextExaminationId != null : !this$nextExaminationId.equals(other$nextExaminationId)) return false;
        final Object this$rankNum = this.getRankNum();
        final Object other$rankNum = other.getRankNum();
        if (this$rankNum == null ? other$rankNum != null : !this$rankNum.equals(other$rankNum)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$correctTime = this.getCorrectTime();
        final Object other$correctTime = other.getCorrectTime();
        if (this$correctTime == null ? other$correctTime != null : !this$correctTime.equals(other$correctTime)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$precision = this.getPrecision();
        final Object other$precision = other.getPrecision();
        if (this$precision == null ? other$precision != null : !this$precision.equals(other$precision)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExaminationResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $examinationType = this.getExaminationType();
        result = result * PRIME + ($examinationType == null ? 43 : $examinationType.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $pass = this.getPass();
        result = result * PRIME + ($pass == null ? 43 : $pass.hashCode());
        final Object $needCorrect = this.getNeedCorrect();
        result = result * PRIME + ($needCorrect == null ? 43 : $needCorrect.hashCode());
        final Object $correctBy = this.getCorrectBy();
        result = result * PRIME + ($correctBy == null ? 43 : $correctBy.hashCode());
        final Object $commited = this.getCommited();
        result = result * PRIME + ($commited == null ? 43 : $commited.hashCode());
        final Object $nextExaminationId = this.getNextExaminationId();
        result = result * PRIME + ($nextExaminationId == null ? 43 : $nextExaminationId.hashCode());
        final Object $rankNum = this.getRankNum();
        result = result * PRIME + ($rankNum == null ? 43 : $rankNum.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $correctTime = this.getCorrectTime();
        result = result * PRIME + ($correctTime == null ? 43 : $correctTime.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $precision = this.getPrecision();
        result = result * PRIME + ($precision == null ? 43 : $precision.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExaminationResult(id=" + this.getId() + ", shId=" + this.getShId() + ", examinationId=" + this.getExaminationId() + ", paperId=" + this.getPaperId() + ", signUserId=" + this.getSignUserId() + ", userId=" + this.getUserId() + ", openId=" + this.getOpenId() + ", examinationType=" + this.getExaminationType() + ", timeUsed=" + this.getTimeUsed() + ", score=" + this.getScore() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", pass=" + this.getPass() + ", needCorrect=" + this.getNeedCorrect() + ", correctBy=" + this.getCorrectBy() + ", correctTime=" + this.getCorrectTime() + ", commited=" + this.getCommited() + ", signPic=" + this.getSignPic() + ", nextExaminationId=" + this.getNextExaminationId() + ", rankNum=" + this.getRankNum() + ", precision=" + this.getPrecision() + ")";
    }
}
