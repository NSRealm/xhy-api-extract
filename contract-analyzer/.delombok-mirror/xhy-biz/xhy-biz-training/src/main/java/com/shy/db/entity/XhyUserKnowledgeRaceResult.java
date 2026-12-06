package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.db.bo.RaceResultVo;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_user_knowledge_race_result`")
public class XhyUserKnowledgeRaceResult implements Serializable, RaceResultVo {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 知识竞赛id
     */
    @Column(name = "`race_id`")
    private Long raceId;
    /**
     * 竞赛考试id
     */
    @Column(name = "`race_examination_id`")
    private Long raceExaminationId;
    /**
     * 考试轮次排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 已参与次数
     */
    @Column(name = "`partake_num`")
    private Integer partakeNum;
    /**
     * 用户id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 微信openId
     */
    @Column(name = "`open_id`")
    @JsonIgnore
    private String openId;
    /**
     * 考试得分
     */
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`time_used`")
    private Integer timeUsed;
    /**
     * 考试是否通过
     */
    @Column(name = "`pass`")
    private Boolean pass;
    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 下一场考试id
     */
    @Transient
    private Long nextExaminationId;
    /**
     * 第一轮考试id
     */
    @Transient
    private Long firstExaminationId;
    /**
     * 知识竞赛排名
     */
    @Transient
    private Integer rankNum;
    private static final long serialVersionUID = 1L;

    public XhyUserKnowledgeRaceResult() {
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 知识竞赛id
     */
    public Long getRaceId() {
        return this.raceId;
    }

    /**
     * 竞赛考试id
     */
    public Long getRaceExaminationId() {
        return this.raceExaminationId;
    }

    /**
     * 考试轮次排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 已参与次数
     */
    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 微信openId
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * 考试得分
     */
    public Double getScore() {
        return this.score;
    }

    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    /**
     * 考试是否通过
     */
    public Boolean getPass() {
        return this.pass;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 下一场考试id
     */
    public Long getNextExaminationId() {
        return this.nextExaminationId;
    }

    /**
     * 第一轮考试id
     */
    public Long getFirstExaminationId() {
        return this.firstExaminationId;
    }

    /**
     * 知识竞赛排名
     */
    public Integer getRankNum() {
        return this.rankNum;
    }

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 知识竞赛id
     */
    public void setRaceId(final Long raceId) {
        this.raceId = raceId;
    }

    /**
     * 竞赛考试id
     */
    public void setRaceExaminationId(final Long raceExaminationId) {
        this.raceExaminationId = raceExaminationId;
    }

    /**
     * 考试轮次排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 已参与次数
     */
    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 微信openId
     */
    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    /**
     * 考试得分
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    /**
     * 考试是否通过
     */
    public void setPass(final Boolean pass) {
        this.pass = pass;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 下一场考试id
     */
    public void setNextExaminationId(final Long nextExaminationId) {
        this.nextExaminationId = nextExaminationId;
    }

    /**
     * 第一轮考试id
     */
    public void setFirstExaminationId(final Long firstExaminationId) {
        this.firstExaminationId = firstExaminationId;
    }

    /**
     * 知识竞赛排名
     */
    public void setRankNum(final Integer rankNum) {
        this.rankNum = rankNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyUserKnowledgeRaceResult)) return false;
        final XhyUserKnowledgeRaceResult other = (XhyUserKnowledgeRaceResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$raceId = this.getRaceId();
        final Object other$raceId = other.getRaceId();
        if (this$raceId == null ? other$raceId != null : !this$raceId.equals(other$raceId)) return false;
        final Object this$raceExaminationId = this.getRaceExaminationId();
        final Object other$raceExaminationId = other.getRaceExaminationId();
        if (this$raceExaminationId == null ? other$raceExaminationId != null : !this$raceExaminationId.equals(other$raceExaminationId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$pass = this.getPass();
        final Object other$pass = other.getPass();
        if (this$pass == null ? other$pass != null : !this$pass.equals(other$pass)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$nextExaminationId = this.getNextExaminationId();
        final Object other$nextExaminationId = other.getNextExaminationId();
        if (this$nextExaminationId == null ? other$nextExaminationId != null : !this$nextExaminationId.equals(other$nextExaminationId)) return false;
        final Object this$firstExaminationId = this.getFirstExaminationId();
        final Object other$firstExaminationId = other.getFirstExaminationId();
        if (this$firstExaminationId == null ? other$firstExaminationId != null : !this$firstExaminationId.equals(other$firstExaminationId)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyUserKnowledgeRaceResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $raceId = this.getRaceId();
        result = result * PRIME + ($raceId == null ? 43 : $raceId.hashCode());
        final Object $raceExaminationId = this.getRaceExaminationId();
        result = result * PRIME + ($raceExaminationId == null ? 43 : $raceExaminationId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $pass = this.getPass();
        result = result * PRIME + ($pass == null ? 43 : $pass.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $nextExaminationId = this.getNextExaminationId();
        result = result * PRIME + ($nextExaminationId == null ? 43 : $nextExaminationId.hashCode());
        final Object $firstExaminationId = this.getFirstExaminationId();
        result = result * PRIME + ($firstExaminationId == null ? 43 : $firstExaminationId.hashCode());
        final Object $rankNum = this.getRankNum();
        result = result * PRIME + ($rankNum == null ? 43 : $rankNum.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyUserKnowledgeRaceResult(id=" + this.getId() + ", shId=" + this.getShId() + ", raceId=" + this.getRaceId() + ", raceExaminationId=" + this.getRaceExaminationId() + ", sortOrder=" + this.getSortOrder() + ", partakeNum=" + this.getPartakeNum() + ", userId=" + this.getUserId() + ", openId=" + this.getOpenId() + ", score=" + this.getScore() + ", timeUsed=" + this.getTimeUsed() + ", pass=" + this.getPass() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", nextExaminationId=" + this.getNextExaminationId() + ", firstExaminationId=" + this.getFirstExaminationId() + ", rankNum=" + this.getRankNum() + ")";
    }
}
