package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_knowledge_race`")
public class XhyKnowledgeRace implements Serializable, TenantShIdBody {
    /**
     * 主键递增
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
     * 知识竞赛名称
     */
    @Column(name = "`title`")
    @NotBlank(message = "竞赛名称不能为空")
    private String title;
    /**
     * 开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 发布的状态
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    /**
     * 参与次数
     */
    @Column(name = "`partake_num`")
    private Integer partakeNum;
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
     * 竞赛介绍
     */
    @Column(name = "`introduction`")
    private String introduction;
    /**
     * 排名规则 0:得分/用时 1:得分/完成时间
     */
    @Column(name = "`rank_rule`")
    private Integer rankRule;
    /**
     * 答题轮数
     */
    @Transient
    private Integer roundCount;
    /**
     * 参赛人数
     */
    @Transient
    private Integer participantCount;
    /**
     * 报名/分享二维码
     */
    @Transient
    private String signUpCode;
    private static final long serialVersionUID = 1L;

    public XhyKnowledgeRace() {
    }

    /**
     * 主键递增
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
     * 知识竞赛名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 参与次数
     */
    public Integer getPartakeNum() {
        return this.partakeNum;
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
     * 竞赛介绍
     */
    public String getIntroduction() {
        return this.introduction;
    }

    /**
     * 排名规则 0:得分/用时 1:得分/完成时间
     */
    public Integer getRankRule() {
        return this.rankRule;
    }

    /**
     * 答题轮数
     */
    public Integer getRoundCount() {
        return this.roundCount;
    }

    /**
     * 参赛人数
     */
    public Integer getParticipantCount() {
        return this.participantCount;
    }

    /**
     * 报名/分享二维码
     */
    public String getSignUpCode() {
        return this.signUpCode;
    }

    /**
     * 主键递增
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
     * 知识竞赛名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 参与次数
     */
    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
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
     * 竞赛介绍
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    /**
     * 排名规则 0:得分/用时 1:得分/完成时间
     */
    public void setRankRule(final Integer rankRule) {
        this.rankRule = rankRule;
    }

    /**
     * 答题轮数
     */
    public void setRoundCount(final Integer roundCount) {
        this.roundCount = roundCount;
    }

    /**
     * 参赛人数
     */
    public void setParticipantCount(final Integer participantCount) {
        this.participantCount = participantCount;
    }

    /**
     * 报名/分享二维码
     */
    public void setSignUpCode(final String signUpCode) {
        this.signUpCode = signUpCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyKnowledgeRace)) return false;
        final XhyKnowledgeRace other = (XhyKnowledgeRace) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$rankRule = this.getRankRule();
        final Object other$rankRule = other.getRankRule();
        if (this$rankRule == null ? other$rankRule != null : !this$rankRule.equals(other$rankRule)) return false;
        final Object this$roundCount = this.getRoundCount();
        final Object other$roundCount = other.getRoundCount();
        if (this$roundCount == null ? other$roundCount != null : !this$roundCount.equals(other$roundCount)) return false;
        final Object this$participantCount = this.getParticipantCount();
        final Object other$participantCount = other.getParticipantCount();
        if (this$participantCount == null ? other$participantCount != null : !this$participantCount.equals(other$participantCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        final Object this$signUpCode = this.getSignUpCode();
        final Object other$signUpCode = other.getSignUpCode();
        if (this$signUpCode == null ? other$signUpCode != null : !this$signUpCode.equals(other$signUpCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyKnowledgeRace;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $rankRule = this.getRankRule();
        result = result * PRIME + ($rankRule == null ? 43 : $rankRule.hashCode());
        final Object $roundCount = this.getRoundCount();
        result = result * PRIME + ($roundCount == null ? 43 : $roundCount.hashCode());
        final Object $participantCount = this.getParticipantCount();
        result = result * PRIME + ($participantCount == null ? 43 : $participantCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        final Object $signUpCode = this.getSignUpCode();
        result = result * PRIME + ($signUpCode == null ? 43 : $signUpCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyKnowledgeRace(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", publishStatus=" + this.getPublishStatus() + ", partakeNum=" + this.getPartakeNum() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", introduction=" + this.getIntroduction() + ", rankRule=" + this.getRankRule() + ", roundCount=" + this.getRoundCount() + ", participantCount=" + this.getParticipantCount() + ", signUpCode=" + this.getSignUpCode() + ")";
    }
}
