package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_sign_up_fee`")
public class XhySignUpFee implements Serializable, HasSort<Long>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    // 租户 id 由登录上下文写入，不再校验请求体 shId
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`su_id`")
    @NotNull(groups = Valid.Create.class, message = "suId can\'t be null!")
    private Long suId;
    /**
     * 费用类型 -1 补考费用 0报名费用 >0为附加费用
     */
    @Column(name = "`fee_type`")
    private Integer feeType;
    /**
     * 费用名称
     */
    @Column(name = "`fee_name`")
    @NotBlank(groups = Valid.Create.class, message = "feeName can\'t be null!")
    private String feeName;
    /**
     * 费用描述
     */
    @Column(name = "`fee_desc`")
    private String feeDesc;
    /**
     * 会员费用
     */
    @Column(name = "`member_fee`")
    @NotNull(groups = Valid.Create.class, message = "memberFee can\'t be null!")
    private BigDecimal memberFee;
    /**
     * 非会员费用
     */
    @Column(name = "`no_member_fee`")
    @NotNull(groups = Valid.Create.class, message = "noMemberFee can\'t be null!")
    private BigDecimal noMemberFee;
    /**
     * 团购价（仅票种 fee_type=0；价格模式必填）
     */
    @Column(name = "`group_fee`")
    private BigDecimal groupFee;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 是否需要上传身份凭证
     */
    @Column(name = "`need_proof`")
    private Boolean needProof;
    /**
     * 是否需要上传身份凭证
     */
    @Column(name = "`proof_tips`")
    private String proofTips;
    /**
     * 是否上线：0下线，1上线
     */
    @Column(name = "`online`")
    private Boolean online;
    private static final long serialVersionUID = 1L;
    @Transient
    private Long subjectId;
    @Transient
    private Boolean discountEnable;
    @Transient
    private String typeName;
    @Transient
    private Long checkNum;

    public String getTypeName() {
        return typeName != null ? typeName : feeType == 0 ? "报名费" : "补考费";
    }

    public XhySignUpFee() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    /**
     * 费用类型 -1 补考费用 0报名费用 >0为附加费用
     */
    public Integer getFeeType() {
        return this.feeType;
    }

    /**
     * 费用名称
     */
    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 费用描述
     */
    public String getFeeDesc() {
        return this.feeDesc;
    }

    /**
     * 会员费用
     */
    public BigDecimal getMemberFee() {
        return this.memberFee;
    }

    /**
     * 非会员费用
     */
    public BigDecimal getNoMemberFee() {
        return this.noMemberFee;
    }

    /**
     * 团购价（仅票种 fee_type=0；价格模式必填）
     */
    public BigDecimal getGroupFee() {
        return this.groupFee;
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

    /**
     * 是否需要上传身份凭证
     */
    public Boolean getNeedProof() {
        return this.needProof;
    }

    /**
     * 是否需要上传身份凭证
     */
    public String getProofTips() {
        return this.proofTips;
    }

    /**
     * 是否上线：0下线，1上线
     */
    public Boolean getOnline() {
        return this.online;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Boolean getDiscountEnable() {
        return this.discountEnable;
    }

    public Long getCheckNum() {
        return this.checkNum;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 费用类型 -1 补考费用 0报名费用 >0为附加费用
     */
    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 费用名称
     */
    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    /**
     * 费用描述
     */
    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    /**
     * 会员费用
     */
    public void setMemberFee(final BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    /**
     * 非会员费用
     */
    public void setNoMemberFee(final BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    /**
     * 团购价（仅票种 fee_type=0；价格模式必填）
     */
    public void setGroupFee(final BigDecimal groupFee) {
        this.groupFee = groupFee;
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

    /**
     * 是否需要上传身份凭证
     */
    public void setNeedProof(final Boolean needProof) {
        this.needProof = needProof;
    }

    /**
     * 是否需要上传身份凭证
     */
    public void setProofTips(final String proofTips) {
        this.proofTips = proofTips;
    }

    /**
     * 是否上线：0下线，1上线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setDiscountEnable(final Boolean discountEnable) {
        this.discountEnable = discountEnable;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setCheckNum(final Long checkNum) {
        this.checkNum = checkNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpFee)) return false;
        final XhySignUpFee other = (XhySignUpFee) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$needProof = this.getNeedProof();
        final Object other$needProof = other.getNeedProof();
        if (this$needProof == null ? other$needProof != null : !this$needProof.equals(other$needProof)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$discountEnable = this.getDiscountEnable();
        final Object other$discountEnable = other.getDiscountEnable();
        if (this$discountEnable == null ? other$discountEnable != null : !this$discountEnable.equals(other$discountEnable)) return false;
        final Object this$checkNum = this.getCheckNum();
        final Object other$checkNum = other.getCheckNum();
        if (this$checkNum == null ? other$checkNum != null : !this$checkNum.equals(other$checkNum)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$memberFee = this.getMemberFee();
        final Object other$memberFee = other.getMemberFee();
        if (this$memberFee == null ? other$memberFee != null : !this$memberFee.equals(other$memberFee)) return false;
        final Object this$noMemberFee = this.getNoMemberFee();
        final Object other$noMemberFee = other.getNoMemberFee();
        if (this$noMemberFee == null ? other$noMemberFee != null : !this$noMemberFee.equals(other$noMemberFee)) return false;
        final Object this$groupFee = this.getGroupFee();
        final Object other$groupFee = other.getGroupFee();
        if (this$groupFee == null ? other$groupFee != null : !this$groupFee.equals(other$groupFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$proofTips = this.getProofTips();
        final Object other$proofTips = other.getProofTips();
        if (this$proofTips == null ? other$proofTips != null : !this$proofTips.equals(other$proofTips)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpFee;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $needProof = this.getNeedProof();
        result = result * PRIME + ($needProof == null ? 43 : $needProof.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $discountEnable = this.getDiscountEnable();
        result = result * PRIME + ($discountEnable == null ? 43 : $discountEnable.hashCode());
        final Object $checkNum = this.getCheckNum();
        result = result * PRIME + ($checkNum == null ? 43 : $checkNum.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $memberFee = this.getMemberFee();
        result = result * PRIME + ($memberFee == null ? 43 : $memberFee.hashCode());
        final Object $noMemberFee = this.getNoMemberFee();
        result = result * PRIME + ($noMemberFee == null ? 43 : $noMemberFee.hashCode());
        final Object $groupFee = this.getGroupFee();
        result = result * PRIME + ($groupFee == null ? 43 : $groupFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $proofTips = this.getProofTips();
        result = result * PRIME + ($proofTips == null ? 43 : $proofTips.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpFee(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", feeType=" + this.getFeeType() + ", feeName=" + this.getFeeName() + ", feeDesc=" + this.getFeeDesc() + ", memberFee=" + this.getMemberFee() + ", noMemberFee=" + this.getNoMemberFee() + ", groupFee=" + this.getGroupFee() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", needProof=" + this.getNeedProof() + ", proofTips=" + this.getProofTips() + ", online=" + this.getOnline() + ", subjectId=" + this.getSubjectId() + ", discountEnable=" + this.getDiscountEnable() + ", typeName=" + this.getTypeName() + ", checkNum=" + this.getCheckNum() + ")";
    }
}
