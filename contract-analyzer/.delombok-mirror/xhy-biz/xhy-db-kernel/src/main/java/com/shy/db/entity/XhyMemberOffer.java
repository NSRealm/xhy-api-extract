package com.shy.db.entity;

import com.shy.common.bo.MemberOfferBo;
import org.springframework.beans.BeanUtils;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_member_offer`")
public class XhyMemberOffer implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 任职人员id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 任职职务id
     */
    @Column(name = "`job_id`")
    private Integer jobId;
    /**
     * 分支机构id
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 任职状态 0 离任 1正常 后续状态待定
     */
    @Column(name = "`offer_status`")
    private Integer offerStatus;
    /**
     * 离任原因
     */
    @Column(name = "`depart_reason`")
    private String departReason;
    /**
     * 离任附件
     */
    @Column(name = "`depart_attachment`")
    private String departAttachment;
    /**
     * 任职开始时间
     */
    @Column(name = "`join_time`")
    private Date joinTime;
    /**
     * 任职结束时间
     */
    @Column(name = "`expire_time`")
    private Date expireTime;
    /**
     * 任职关联的会籍
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 任职关联的会籍
     */
    @Column(name = "`mc_id`")
    private Long mcId;
    /**
     * 任职编号（列名与 xhy_member.member_no 一致，便于表单字段/字段池字段/表列命名统一；
     * 与会员编号共用字段池字段 memberNo，靠 record_id 区分：会员为 memberId，任职为 offerId）
     */
    @Column(name = "`member_no`")
    private String memberNo;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String jobName;
    private static final long serialVersionUID = 1L;

    public XhyMember trans2Member() {
        XhyMember member = new XhyMember();
        BeanUtils.copyProperties(this, member);
        member.setOffer(true);
        member.setMemberType(1);
        return member;
    }

    public MemberOfferBo toBo() {
        MemberOfferBo memberOfferBo = new MemberOfferBo();
        BeanUtils.copyProperties(this, memberOfferBo);
        return memberOfferBo;
    }

    public XhyMemberOffer() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 任职人员id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 任职职务id
     */
    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 分支机构id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 任职状态 0 离任 1正常 后续状态待定
     */
    public Integer getOfferStatus() {
        return this.offerStatus;
    }

    /**
     * 离任原因
     */
    public String getDepartReason() {
        return this.departReason;
    }

    /**
     * 离任附件
     */
    public String getDepartAttachment() {
        return this.departAttachment;
    }

    /**
     * 任职开始时间
     */
    public Date getJoinTime() {
        return this.joinTime;
    }

    /**
     * 任职结束时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 任职关联的会籍
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 任职关联的会籍
     */
    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 任职编号（列名与 xhy_member.member_no 一致，便于表单字段/字段池字段/表列命名统一；
     * 与会员编号共用字段池字段 memberNo，靠 record_id 区分：会员为 memberId，任职为 offerId）
     */
    public String getMemberNo() {
        return this.memberNo;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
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

    public String getJobName() {
        return this.jobName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 任职人员id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 任职职务id
     */
    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 分支机构id
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 任职状态 0 离任 1正常 后续状态待定
     */
    public void setOfferStatus(final Integer offerStatus) {
        this.offerStatus = offerStatus;
    }

    /**
     * 离任原因
     */
    public void setDepartReason(final String departReason) {
        this.departReason = departReason;
    }

    /**
     * 离任附件
     */
    public void setDepartAttachment(final String departAttachment) {
        this.departAttachment = departAttachment;
    }

    /**
     * 任职开始时间
     */
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    /**
     * 任职结束时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 任职关联的会籍
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 任职关联的会籍
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 任职编号（列名与 xhy_member.member_no 一致，便于表单字段/字段池字段/表列命名统一；
     * 与会员编号共用字段池字段 memberNo，靠 record_id 区分：会员为 memberId，任职为 offerId）
     */
    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberOffer)) return false;
        final XhyMemberOffer other = (XhyMemberOffer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$offerStatus = this.getOfferStatus();
        final Object other$offerStatus = other.getOfferStatus();
        if (this$offerStatus == null ? other$offerStatus != null : !this$offerStatus.equals(other$offerStatus)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$departReason = this.getDepartReason();
        final Object other$departReason = other.getDepartReason();
        if (this$departReason == null ? other$departReason != null : !this$departReason.equals(other$departReason)) return false;
        final Object this$departAttachment = this.getDepartAttachment();
        final Object other$departAttachment = other.getDepartAttachment();
        if (this$departAttachment == null ? other$departAttachment != null : !this$departAttachment.equals(other$departAttachment)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberOffer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $offerStatus = this.getOfferStatus();
        result = result * PRIME + ($offerStatus == null ? 43 : $offerStatus.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $departReason = this.getDepartReason();
        result = result * PRIME + ($departReason == null ? 43 : $departReason.hashCode());
        final Object $departAttachment = this.getDepartAttachment();
        result = result * PRIME + ($departAttachment == null ? 43 : $departAttachment.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberOffer(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", jobId=" + this.getJobId() + ", branchId=" + this.getBranchId() + ", offerStatus=" + this.getOfferStatus() + ", departReason=" + this.getDepartReason() + ", departAttachment=" + this.getDepartAttachment() + ", joinTime=" + this.getJoinTime() + ", expireTime=" + this.getExpireTime() + ", memberId=" + this.getMemberId() + ", mcId=" + this.getMcId() + ", memberNo=" + this.getMemberNo() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", jobName=" + this.getJobName() + ")";
    }
}
