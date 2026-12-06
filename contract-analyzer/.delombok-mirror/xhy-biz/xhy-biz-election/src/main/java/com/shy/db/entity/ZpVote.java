package com.shy.db.entity;

import com.shy.common.dto.FinalCommentVoteItemDto;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import org.springframework.beans.BeanUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_vote`")
public class ZpVote implements Serializable, HasSort<Long>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分类id
     */
    @Column(name = "`group_id`")
    private Long groupId;
    /**
     * 投票标题
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 投票内容
     */
    @Column(name = "`content`")
    private String content;
    /**
     * 投票内容
     */
    @Column(name = "`qr_code`")
    private String qrCode;
    /**
     * 投票结果：投票状态：0 未开始 1 表决中 2 已通过 -1 未通过
     */
    @Column(name = "`status`")
    private Integer status;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 投票状态：0 下线 1 上线
     */
    @Column(name = "`online`")
    private Boolean online;
    /**
     * 是否已经公布： 0 未公布 1 已公布
     */
    @Column(name = "`deploy_status`")
    private Boolean deployStatus;
    /**
     * 上线时间
     */
    @Column(name = "`deploy_time`")
    private Date deployTime;
    /**
     * 通过票增量
     */
    @Column(name = "`pass_ticket_incr`")
    private Integer passTicketIncr;
    /**
     * 反对票增量
     */
    @Column(name = "`reject_ticket_incr`")
    private Integer rejectTicketIncr;
    /**
     * 弃权票增量
     */
    @Column(name = "`drop_ticket_incr`")
    private Integer dropTicketIncr;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 表决人数数量限制 -1 代表不限制 (已迁移至XhyVoteGroup)
     */
    @ApiDeprecated(version = "4.7.0")
    @Column(name = "`vote_limit`")
    private Integer voteLimit;
    /**
     * 表决时手写签字 (已迁移至XhyVoteGroup)
     */
    @ApiDeprecated(version = "4.7.0")
    @Column(name = "hand_signed")
    private Boolean handSigned;
    @Transient
    private Integer voteStatus;
    @Transient
    private Long voteId;
    @Transient
    private Integer dealResult;
    @Transient
    private String voteNote;
    @Transient
    private String classificationName;
    @Transient
    private Date voteTime;
    /**
     * 通过票数
     */
    @Transient
    private Integer passCount;
    /**
     * 反对票数
     */
    @Transient
    private Integer rejectCount;
    /**
     * 弃权票数
     */
    @Transient
    private Integer dropCount;
    /**
     * 是否填写表决意见（来自分组配置，仅用于接口展示）
     */
    @Transient
    private Boolean needVoteNote;
    /**
     * 是否禁止弃权（来自分组配置，仅用于接口展示）
     */
    @Transient
    private Boolean noAbstain;

    public Long getVoteId() {
        return id;
    }

    /**
     * 表决的进行状态 0 未开始 1 表决中 2 已结束
     * @return
     */
    public Integer getProceedStatus() {
        if (status == null) {
            return null;
        }
        if (status == 2 || status == -1) {
            return 2;
        }
        return status;
    }

    public FinalCommentVoteItemDto toItemDto() {
        FinalCommentVoteItemDto dto = new FinalCommentVoteItemDto();
        BeanUtils.copyProperties(this, dto);
        return dto;
    }

    public ZpVote() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分类id
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 投票标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 投票内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 投票内容
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 投票结果：投票状态：0 未开始 1 表决中 2 已通过 -1 未通过
     */
    public Integer getStatus() {
        return this.status;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 投票状态：0 下线 1 上线
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 是否已经公布： 0 未公布 1 已公布
     */
    public Boolean getDeployStatus() {
        return this.deployStatus;
    }

    /**
     * 上线时间
     */
    public Date getDeployTime() {
        return this.deployTime;
    }

    /**
     * 通过票增量
     */
    public Integer getPassTicketIncr() {
        return this.passTicketIncr;
    }

    /**
     * 反对票增量
     */
    public Integer getRejectTicketIncr() {
        return this.rejectTicketIncr;
    }

    /**
     * 弃权票增量
     */
    public Integer getDropTicketIncr() {
        return this.dropTicketIncr;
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

    /**
     * 表决人数数量限制 -1 代表不限制 (已迁移至XhyVoteGroup)
     */
    public Integer getVoteLimit() {
        return this.voteLimit;
    }

    /**
     * 表决时手写签字 (已迁移至XhyVoteGroup)
     */
    public Boolean getHandSigned() {
        return this.handSigned;
    }

    public Integer getVoteStatus() {
        return this.voteStatus;
    }

    public Integer getDealResult() {
        return this.dealResult;
    }

    public String getVoteNote() {
        return this.voteNote;
    }

    public String getClassificationName() {
        return this.classificationName;
    }

    public Date getVoteTime() {
        return this.voteTime;
    }

    /**
     * 通过票数
     */
    public Integer getPassCount() {
        return this.passCount;
    }

    /**
     * 反对票数
     */
    public Integer getRejectCount() {
        return this.rejectCount;
    }

    /**
     * 弃权票数
     */
    public Integer getDropCount() {
        return this.dropCount;
    }

    /**
     * 是否填写表决意见（来自分组配置，仅用于接口展示）
     */
    public Boolean getNeedVoteNote() {
        return this.needVoteNote;
    }

    /**
     * 是否禁止弃权（来自分组配置，仅用于接口展示）
     */
    public Boolean getNoAbstain() {
        return this.noAbstain;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分类id
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 投票标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 投票内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 投票内容
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 投票结果：投票状态：0 未开始 1 表决中 2 已通过 -1 未通过
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 投票状态：0 下线 1 上线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 是否已经公布： 0 未公布 1 已公布
     */
    public void setDeployStatus(final Boolean deployStatus) {
        this.deployStatus = deployStatus;
    }

    /**
     * 上线时间
     */
    public void setDeployTime(final Date deployTime) {
        this.deployTime = deployTime;
    }

    /**
     * 通过票增量
     */
    public void setPassTicketIncr(final Integer passTicketIncr) {
        this.passTicketIncr = passTicketIncr;
    }

    /**
     * 反对票增量
     */
    public void setRejectTicketIncr(final Integer rejectTicketIncr) {
        this.rejectTicketIncr = rejectTicketIncr;
    }

    /**
     * 弃权票增量
     */
    public void setDropTicketIncr(final Integer dropTicketIncr) {
        this.dropTicketIncr = dropTicketIncr;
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

    /**
     * 表决人数数量限制 -1 代表不限制 (已迁移至XhyVoteGroup)
     */
    public void setVoteLimit(final Integer voteLimit) {
        this.voteLimit = voteLimit;
    }

    /**
     * 表决时手写签字 (已迁移至XhyVoteGroup)
     */
    public void setHandSigned(final Boolean handSigned) {
        this.handSigned = handSigned;
    }

    public void setVoteStatus(final Integer voteStatus) {
        this.voteStatus = voteStatus;
    }

    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    public void setDealResult(final Integer dealResult) {
        this.dealResult = dealResult;
    }

    public void setVoteNote(final String voteNote) {
        this.voteNote = voteNote;
    }

    public void setClassificationName(final String classificationName) {
        this.classificationName = classificationName;
    }

    public void setVoteTime(final Date voteTime) {
        this.voteTime = voteTime;
    }

    /**
     * 通过票数
     */
    public void setPassCount(final Integer passCount) {
        this.passCount = passCount;
    }

    /**
     * 反对票数
     */
    public void setRejectCount(final Integer rejectCount) {
        this.rejectCount = rejectCount;
    }

    /**
     * 弃权票数
     */
    public void setDropCount(final Integer dropCount) {
        this.dropCount = dropCount;
    }

    /**
     * 是否填写表决意见（来自分组配置，仅用于接口展示）
     */
    public void setNeedVoteNote(final Boolean needVoteNote) {
        this.needVoteNote = needVoteNote;
    }

    /**
     * 是否禁止弃权（来自分组配置，仅用于接口展示）
     */
    public void setNoAbstain(final Boolean noAbstain) {
        this.noAbstain = noAbstain;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpVote)) return false;
        final ZpVote other = (ZpVote) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$deployStatus = this.getDeployStatus();
        final Object other$deployStatus = other.getDeployStatus();
        if (this$deployStatus == null ? other$deployStatus != null : !this$deployStatus.equals(other$deployStatus)) return false;
        final Object this$passTicketIncr = this.getPassTicketIncr();
        final Object other$passTicketIncr = other.getPassTicketIncr();
        if (this$passTicketIncr == null ? other$passTicketIncr != null : !this$passTicketIncr.equals(other$passTicketIncr)) return false;
        final Object this$rejectTicketIncr = this.getRejectTicketIncr();
        final Object other$rejectTicketIncr = other.getRejectTicketIncr();
        if (this$rejectTicketIncr == null ? other$rejectTicketIncr != null : !this$rejectTicketIncr.equals(other$rejectTicketIncr)) return false;
        final Object this$dropTicketIncr = this.getDropTicketIncr();
        final Object other$dropTicketIncr = other.getDropTicketIncr();
        if (this$dropTicketIncr == null ? other$dropTicketIncr != null : !this$dropTicketIncr.equals(other$dropTicketIncr)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$voteLimit = this.getVoteLimit();
        final Object other$voteLimit = other.getVoteLimit();
        if (this$voteLimit == null ? other$voteLimit != null : !this$voteLimit.equals(other$voteLimit)) return false;
        final Object this$handSigned = this.getHandSigned();
        final Object other$handSigned = other.getHandSigned();
        if (this$handSigned == null ? other$handSigned != null : !this$handSigned.equals(other$handSigned)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$dealResult = this.getDealResult();
        final Object other$dealResult = other.getDealResult();
        if (this$dealResult == null ? other$dealResult != null : !this$dealResult.equals(other$dealResult)) return false;
        final Object this$passCount = this.getPassCount();
        final Object other$passCount = other.getPassCount();
        if (this$passCount == null ? other$passCount != null : !this$passCount.equals(other$passCount)) return false;
        final Object this$rejectCount = this.getRejectCount();
        final Object other$rejectCount = other.getRejectCount();
        if (this$rejectCount == null ? other$rejectCount != null : !this$rejectCount.equals(other$rejectCount)) return false;
        final Object this$dropCount = this.getDropCount();
        final Object other$dropCount = other.getDropCount();
        if (this$dropCount == null ? other$dropCount != null : !this$dropCount.equals(other$dropCount)) return false;
        final Object this$needVoteNote = this.getNeedVoteNote();
        final Object other$needVoteNote = other.getNeedVoteNote();
        if (this$needVoteNote == null ? other$needVoteNote != null : !this$needVoteNote.equals(other$needVoteNote)) return false;
        final Object this$noAbstain = this.getNoAbstain();
        final Object other$noAbstain = other.getNoAbstain();
        if (this$noAbstain == null ? other$noAbstain != null : !this$noAbstain.equals(other$noAbstain)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$deployTime = this.getDeployTime();
        final Object other$deployTime = other.getDeployTime();
        if (this$deployTime == null ? other$deployTime != null : !this$deployTime.equals(other$deployTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$voteNote = this.getVoteNote();
        final Object other$voteNote = other.getVoteNote();
        if (this$voteNote == null ? other$voteNote != null : !this$voteNote.equals(other$voteNote)) return false;
        final Object this$classificationName = this.getClassificationName();
        final Object other$classificationName = other.getClassificationName();
        if (this$classificationName == null ? other$classificationName != null : !this$classificationName.equals(other$classificationName)) return false;
        final Object this$voteTime = this.getVoteTime();
        final Object other$voteTime = other.getVoteTime();
        if (this$voteTime == null ? other$voteTime != null : !this$voteTime.equals(other$voteTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpVote;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $deployStatus = this.getDeployStatus();
        result = result * PRIME + ($deployStatus == null ? 43 : $deployStatus.hashCode());
        final Object $passTicketIncr = this.getPassTicketIncr();
        result = result * PRIME + ($passTicketIncr == null ? 43 : $passTicketIncr.hashCode());
        final Object $rejectTicketIncr = this.getRejectTicketIncr();
        result = result * PRIME + ($rejectTicketIncr == null ? 43 : $rejectTicketIncr.hashCode());
        final Object $dropTicketIncr = this.getDropTicketIncr();
        result = result * PRIME + ($dropTicketIncr == null ? 43 : $dropTicketIncr.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $voteLimit = this.getVoteLimit();
        result = result * PRIME + ($voteLimit == null ? 43 : $voteLimit.hashCode());
        final Object $handSigned = this.getHandSigned();
        result = result * PRIME + ($handSigned == null ? 43 : $handSigned.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $dealResult = this.getDealResult();
        result = result * PRIME + ($dealResult == null ? 43 : $dealResult.hashCode());
        final Object $passCount = this.getPassCount();
        result = result * PRIME + ($passCount == null ? 43 : $passCount.hashCode());
        final Object $rejectCount = this.getRejectCount();
        result = result * PRIME + ($rejectCount == null ? 43 : $rejectCount.hashCode());
        final Object $dropCount = this.getDropCount();
        result = result * PRIME + ($dropCount == null ? 43 : $dropCount.hashCode());
        final Object $needVoteNote = this.getNeedVoteNote();
        result = result * PRIME + ($needVoteNote == null ? 43 : $needVoteNote.hashCode());
        final Object $noAbstain = this.getNoAbstain();
        result = result * PRIME + ($noAbstain == null ? 43 : $noAbstain.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $deployTime = this.getDeployTime();
        result = result * PRIME + ($deployTime == null ? 43 : $deployTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $voteNote = this.getVoteNote();
        result = result * PRIME + ($voteNote == null ? 43 : $voteNote.hashCode());
        final Object $classificationName = this.getClassificationName();
        result = result * PRIME + ($classificationName == null ? 43 : $classificationName.hashCode());
        final Object $voteTime = this.getVoteTime();
        result = result * PRIME + ($voteTime == null ? 43 : $voteTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpVote(id=" + this.getId() + ", shId=" + this.getShId() + ", groupId=" + this.getGroupId() + ", title=" + this.getTitle() + ", content=" + this.getContent() + ", qrCode=" + this.getQrCode() + ", status=" + this.getStatus() + ", sortOrder=" + this.getSortOrder() + ", online=" + this.getOnline() + ", deployStatus=" + this.getDeployStatus() + ", deployTime=" + this.getDeployTime() + ", passTicketIncr=" + this.getPassTicketIncr() + ", rejectTicketIncr=" + this.getRejectTicketIncr() + ", dropTicketIncr=" + this.getDropTicketIncr() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", voteLimit=" + this.getVoteLimit() + ", handSigned=" + this.getHandSigned() + ", voteStatus=" + this.getVoteStatus() + ", voteId=" + this.getVoteId() + ", dealResult=" + this.getDealResult() + ", voteNote=" + this.getVoteNote() + ", classificationName=" + this.getClassificationName() + ", voteTime=" + this.getVoteTime() + ", passCount=" + this.getPassCount() + ", rejectCount=" + this.getRejectCount() + ", dropCount=" + this.getDropCount() + ", needVoteNote=" + this.getNeedVoteNote() + ", noAbstain=" + this.getNoAbstain() + ")";
    }
}
