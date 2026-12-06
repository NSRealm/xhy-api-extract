package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_questionnaire_vote`")
public class ZpQuestionnaireVote implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 投票问卷id
     */
    @Column(name = "`questionnaire_id`")
    private Integer questionnaireId;
    /**
     * 投票人openId
     */
    @Column(name = "`open_id`")
    @JsonIgnore
    private String openId;
    /**
     * 选项ids
     */
    @Column(name = "`option_ids`")
    private String optionIds;
    /**
     * 投票次数
     */
    @Column(name = "`vote_num`")
    private Short voteNum;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public ZpQuestionnaireVote() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 投票问卷id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 投票人openId
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * 选项ids
     */
    public String getOptionIds() {
        return this.optionIds;
    }

    /**
     * 投票次数
     */
    public Short getVoteNum() {
        return this.voteNum;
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

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 投票问卷id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 投票人openId
     */
    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    /**
     * 选项ids
     */
    public void setOptionIds(final String optionIds) {
        this.optionIds = optionIds;
    }

    /**
     * 投票次数
     */
    public void setVoteNum(final Short voteNum) {
        this.voteNum = voteNum;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpQuestionnaireVote)) return false;
        final ZpQuestionnaireVote other = (ZpQuestionnaireVote) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$voteNum = this.getVoteNum();
        final Object other$voteNum = other.getVoteNum();
        if (this$voteNum == null ? other$voteNum != null : !this$voteNum.equals(other$voteNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$optionIds = this.getOptionIds();
        final Object other$optionIds = other.getOptionIds();
        if (this$optionIds == null ? other$optionIds != null : !this$optionIds.equals(other$optionIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpQuestionnaireVote;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $voteNum = this.getVoteNum();
        result = result * PRIME + ($voteNum == null ? 43 : $voteNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $optionIds = this.getOptionIds();
        result = result * PRIME + ($optionIds == null ? 43 : $optionIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpQuestionnaireVote(id=" + this.getId() + ", questionnaireId=" + this.getQuestionnaireId() + ", openId=" + this.getOpenId() + ", optionIds=" + this.getOptionIds() + ", voteNum=" + this.getVoteNum() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
