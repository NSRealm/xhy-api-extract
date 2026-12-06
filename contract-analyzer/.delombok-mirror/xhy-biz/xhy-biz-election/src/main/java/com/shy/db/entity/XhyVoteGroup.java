package com.shy.db.entity;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.TenantShIdBody;
import org.springframework.beans.BeanUtils;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_vote_group`")
public class XhyVoteGroup implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`group_name`")
    @NotBlank(message = "groupName不能为空")
    private String groupName;
    @Column(name = "`vote_code`")
    private String voteCode;
    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    @Column(name = "`vote_style`")
    @NotNull(message = "voteStyle不能为空")
    private Integer voteStyle;
    /**
     * 水印文本
     */
    @Column(name = "`watermark_text`")
    private String watermarkText;
    /**
     * 投票起始时间 结束时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 关联的组织架构id 为空则不限制
     */
    @Column(name = "`org_id`")
    private Integer orgId;
    /**
     * 关联的任务id 不关联组织架构则不存在任务
     */
    @Column(name = "`task_id`")
    private Long taskId;
    /**
     * 表决人数数量限制 -1 代表不限制
     */
    @Column(name = "`vote_limit`")
    private Integer voteLimit;
    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；NULL=不限制
     */
    @Column(name = "`pass_limit_min`")
    private Integer passLimitMin;
    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；NULL=不限制
     */
    @Column(name = "`pass_limit_max`")
    private Integer passLimitMax;
    /**
     * 表决时手写签字
     */
    @Column(name = "hand_signed")
    private Boolean handSigned;
    /**
     * 是否禁止弃权（禁选"弃权"选项，仅允许赞成/反对）
     */
    @Column(name = "no_abstain")
    private Boolean noAbstain;
    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    @Column(name = "need_vote_note")
    private Boolean needVoteNote;
    /**
     * 是否外部引用的表决
     */
    @Column(name = "outside")
    private Boolean outside;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public FinalCommentVoteGroupDto toGroupDto() {
        FinalCommentVoteGroupDto dto = new FinalCommentVoteGroupDto();
        BeanUtils.copyProperties(this, dto);
        return dto;
    }

    public XhyVoteGroup() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public String getVoteCode() {
        return this.voteCode;
    }

    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    public Integer getVoteStyle() {
        return this.voteStyle;
    }

    /**
     * 水印文本
     */
    public String getWatermarkText() {
        return this.watermarkText;
    }

    /**
     * 投票起始时间 结束时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 关联的组织架构id 为空则不限制
     */
    public Integer getOrgId() {
        return this.orgId;
    }

    /**
     * 关联的任务id 不关联组织架构则不存在任务
     */
    public Long getTaskId() {
        return this.taskId;
    }

    /**
     * 表决人数数量限制 -1 代表不限制
     */
    public Integer getVoteLimit() {
        return this.voteLimit;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；NULL=不限制
     */
    public Integer getPassLimitMin() {
        return this.passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；NULL=不限制
     */
    public Integer getPassLimitMax() {
        return this.passLimitMax;
    }

    /**
     * 表决时手写签字
     */
    public Boolean getHandSigned() {
        return this.handSigned;
    }

    /**
     * 是否禁止弃权（禁选"弃权"选项，仅允许赞成/反对）
     */
    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 是否外部引用的表决
     */
    public Boolean getOutside() {
        return this.outside;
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

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setVoteCode(final String voteCode) {
        this.voteCode = voteCode;
    }

    /**
     * 表决样式 1 单个表决 2 批量表决
     */
    public void setVoteStyle(final Integer voteStyle) {
        this.voteStyle = voteStyle;
    }

    /**
     * 水印文本
     */
    public void setWatermarkText(final String watermarkText) {
        this.watermarkText = watermarkText;
    }

    /**
     * 投票起始时间 结束时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 关联的组织架构id 为空则不限制
     */
    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    /**
     * 关联的任务id 不关联组织架构则不存在任务
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 表决人数数量限制 -1 代表不限制
     */
    public void setVoteLimit(final Integer voteLimit) {
        this.voteLimit = voteLimit;
    }

    /**
     * 最少赞成数：投票人在本分组累计赞成条数的下限；NULL=不限制
     */
    public void setPassLimitMin(final Integer passLimitMin) {
        this.passLimitMin = passLimitMin;
    }

    /**
     * 最多赞成数：投票人在本分组累计赞成条数的上限；NULL=不限制
     */
    public void setPassLimitMax(final Integer passLimitMax) {
        this.passLimitMax = passLimitMax;
    }

    /**
     * 表决时手写签字
     */
    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    /**
     * 是否禁止弃权（禁选"弃权"选项，仅允许赞成/反对）
     */
    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    /**
     * 是否填写表决意见（开启后选择反对须填写意见）
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 是否外部引用的表决
     */
    public void setOutside(final Boolean outside) {
        this.outside = outside;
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
        if (!(o instanceof XhyVoteGroup)) return false;
        final XhyVoteGroup other = (XhyVoteGroup) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$voteStyle = this.getVoteStyle();
        final Object other$voteStyle = other.getVoteStyle();
        if (this$voteStyle == null ? other$voteStyle != null : !this$voteStyle.equals(other$voteStyle)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$voteLimit = this.getVoteLimit();
        final Object other$voteLimit = other.getVoteLimit();
        if (this$voteLimit == null ? other$voteLimit != null : !this$voteLimit.equals(other$voteLimit)) return false;
        final Object this$passLimitMin = this.getPassLimitMin();
        final Object other$passLimitMin = other.getPassLimitMin();
        if (this$passLimitMin == null ? other$passLimitMin != null : !this$passLimitMin.equals(other$passLimitMin)) return false;
        final Object this$passLimitMax = this.getPassLimitMax();
        final Object other$passLimitMax = other.getPassLimitMax();
        if (this$passLimitMax == null ? other$passLimitMax != null : !this$passLimitMax.equals(other$passLimitMax)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$noAbstain = this.getNoAbstain();
        final Object other$noAbstain = other.getNoAbstain();
        if (this$noAbstain == null ? other$noAbstain != null : !this$noAbstain.equals(other$noAbstain)) return false;
        final Object this$needVoteNote = this.getNeedVoteNote();
        final Object other$needVoteNote = other.getNeedVoteNote();
        if (this$needVoteNote == null ? other$needVoteNote != null : !this$needVoteNote.equals(other$needVoteNote)) return false;
        final Object this$outside = this.getOutside();
        final Object other$outside = other.getOutside();
        if (this$outside == null ? other$outside != null : !this$outside.equals(other$outside)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        final Object this$voteCode = this.getVoteCode();
        final Object other$voteCode = other.getVoteCode();
        if (this$voteCode == null ? other$voteCode != null : !this$voteCode.equals(other$voteCode)) return false;
        final Object this$watermarkText = this.getWatermarkText();
        final Object other$watermarkText = other.getWatermarkText();
        if (this$watermarkText == null ? other$watermarkText != null : !this$watermarkText.equals(other$watermarkText)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyVoteGroup;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $voteStyle = this.getVoteStyle();
        result = result * PRIME + ($voteStyle == null ? 43 : $voteStyle.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $voteLimit = this.getVoteLimit();
        result = result * PRIME + ($voteLimit == null ? 43 : $voteLimit.hashCode());
        final Object $passLimitMin = this.getPassLimitMin();
        result = result * PRIME + ($passLimitMin == null ? 43 : $passLimitMin.hashCode());
        final Object $passLimitMax = this.getPassLimitMax();
        result = result * PRIME + ($passLimitMax == null ? 43 : $passLimitMax.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $outside = this.getOutside();
        result = result * PRIME + ($outside == null ? 43 : $outside.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        final Object $voteCode = this.getVoteCode();
        result = result * PRIME + ($voteCode == null ? 43 : $voteCode.hashCode());
        final Object $watermarkText = this.getWatermarkText();
        result = result * PRIME + ($watermarkText == null ? 43 : $watermarkText.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyVoteGroup(id=" + this.getId() + ", shId=" + this.getShId() + ", groupName=" + this.getGroupName() + ", voteCode=" + this.getVoteCode() + ", voteStyle=" + this.getVoteStyle() + ", watermarkText=" + this.getWatermarkText() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", orgId=" + this.getOrgId() + ", taskId=" + this.getTaskId() + ", voteLimit=" + this.getVoteLimit() + ", passLimitMin=" + this.getPassLimitMin() + ", passLimitMax=" + this.getPassLimitMax() + ", handSigned=" + this.getHandSigned() + ", noAbstain=" + this.getNoAbstain() + ", needVoteNote=" + this.getNeedVoteNote() + ", outside=" + this.getOutside() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
