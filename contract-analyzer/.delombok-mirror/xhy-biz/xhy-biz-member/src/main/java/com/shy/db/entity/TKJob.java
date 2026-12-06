package com.shy.db.entity;

import com.shy.common.bo.MemberFeePriceConfig;
import com.shy.common.itfc.HasSort;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_job`")
public class TKJob implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * shId
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 编号分类
     */
    @Column(name = "`tag_id`")
    private Long tagId;
    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    @Column(name = "`fee_type`")
    private Integer feeType;
    /**
     * 职务类型 1会员等级 2任职
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 适用会员类型位：1个人 2单位 3个人+单位（仅会员等级使用；任职职务固定 3）
     */
    @Column(name = "`member_type`")
    private Integer memberType;
    /**
     * 任职职务所属分支机构类型
     */
    @Column(name = "`branch_type`")
    private Integer branchType;
    /**
     * 多年缴费模式一次缴纳的年数
     */
    @Column(name = "`pay_year`")
    private Integer payYear;
    /**
     * 职务名称
     */
    @Column(name = "`job_name`")
    @NotBlank(message = "jobName can\'t be null!")
    private String jobName;
    /**
     * 对外显示名称；为空时官网名录、名片、证书等对外场合使用 {@link #jobName}
     */
    @Column(name = "`external_display_name`")
    private String externalDisplayName;
    /**
     * 会费
     */
    @Column(name = "`membership_fees`")
    private BigDecimal membershipFees;
    @Column(name = "`member_fee_annual_standard_price`")
    private BigDecimal memberFeeAnnualStandardPrice;
    /**
     * 会费优惠价配置 JSON
     */
    @Column(name = "`member_fee_price_config`")
    private String memberFeePriceConfig;
    @Transient
    private Integer memberFeePricingVersion;
    @Transient
    private List<MemberFeePriceConfig.PriceOption> memberFeePriceOptions;
    /**
     * 缴费积分
     */
    @Column(name = "`pay_integral`")
    private BigDecimal payIntegral;
    /**
     * 职务名称
     */
    @Column(name = "`desc`")
    private String desc;
    @Column(name = "`role_code`")
    @NotNull(message = "roleCode can\'t be null!")
    private Integer roleCode;
    /**
     * 顺序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 是否开放申请：0不开放 1开放（会员等级用；适用哪类会员由 memberType 决定）
     */
    @Column(name = "`can_apply`")
    private Integer canApply;
    /**
     * 该会员等级最多可关注的专委会数：NULL 不限制，0 不允许关注，1-999 为上限（任职职务固定 NULL）。
     * 注意：与 max_committee_offer 的 0 语义不同，那边 0 = 不限制。
     */
    @Column(name = "`max_committee_follow`")
    private Integer maxCommitteeFollow;
    /**
     * 1-禁用，0-没禁用
     */
    @Column(name = "`forbidden`")
    private Integer forbidden;
    @Column(name = "`branch_id`")
    @NotNull(message = "branchId can\'t be null!")
    private Integer branchId;
    @Column(name = "address_book_display")
    private Boolean addressBookDisplay;
    /**
     * 任职职务：最低可申请等级jobId，0=不允许申请，-1=不限制，>0=该等级及以上可申请
     */
    @Column(name = "apply_limit_job_id")
    private Integer applyLimitJobId;
    /**
     * 无需选举：true 申请完成后直接转正，false 须先进入候选人
     */
    @Column(name = "skip_election")
    private Boolean skipElection;
    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    @Transient
    private Integer memberModel;
    @Transient
    private Integer roleId;
    /**
     * 入会申请缴费页：申请人关联会员的已缴费至（yyyy-MM-dd），非表字段
     */
    @Transient
    private String payedTo;
    private static final long serialVersionUID = 1L;

    public Integer getJobId() {
        return id;
    }

    public TKJob() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * shId
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 编号分类
     */
    public Long getTagId() {
        return this.tagId;
    }

    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    public Integer getFeeType() {
        return this.feeType;
    }

    /**
     * 职务类型 1会员等级 2任职
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 适用会员类型位：1个人 2单位 3个人+单位（仅会员等级使用；任职职务固定 3）
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 任职职务所属分支机构类型
     */
    public Integer getBranchType() {
        return this.branchType;
    }

    /**
     * 多年缴费模式一次缴纳的年数
     */
    public Integer getPayYear() {
        return this.payYear;
    }

    /**
     * 职务名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 对外显示名称；为空时官网名录、名片、证书等对外场合使用 {@link #jobName}
     */
    public String getExternalDisplayName() {
        return this.externalDisplayName;
    }

    /**
     * 会费
     */
    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    public BigDecimal getMemberFeeAnnualStandardPrice() {
        return this.memberFeeAnnualStandardPrice;
    }

    /**
     * 会费优惠价配置 JSON
     */
    public String getMemberFeePriceConfig() {
        return this.memberFeePriceConfig;
    }

    public Integer getMemberFeePricingVersion() {
        return this.memberFeePricingVersion;
    }

    public List<MemberFeePriceConfig.PriceOption> getMemberFeePriceOptions() {
        return this.memberFeePriceOptions;
    }

    /**
     * 缴费积分
     */
    public BigDecimal getPayIntegral() {
        return this.payIntegral;
    }

    /**
     * 职务名称
     */
    public String getDesc() {
        return this.desc;
    }

    public Integer getRoleCode() {
        return this.roleCode;
    }

    /**
     * 顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否开放申请：0不开放 1开放（会员等级用；适用哪类会员由 memberType 决定）
     */
    public Integer getCanApply() {
        return this.canApply;
    }

    /**
     * 该会员等级最多可关注的专委会数：NULL 不限制，0 不允许关注，1-999 为上限（任职职务固定 NULL）。
     * 注意：与 max_committee_offer 的 0 语义不同，那边 0 = 不限制。
     */
    public Integer getMaxCommitteeFollow() {
        return this.maxCommitteeFollow;
    }

    /**
     * 1-禁用，0-没禁用
     */
    public Integer getForbidden() {
        return this.forbidden;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Boolean getAddressBookDisplay() {
        return this.addressBookDisplay;
    }

    /**
     * 任职职务：最低可申请等级jobId，0=不允许申请，-1=不限制，>0=该等级及以上可申请
     */
    public Integer getApplyLimitJobId() {
        return this.applyLimitJobId;
    }

    /**
     * 无需选举：true 申请完成后直接转正，false 须先进入候选人
     */
    public Boolean getSkipElection() {
        return this.skipElection;
    }

    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    public Integer getMemberModel() {
        return this.memberModel;
    }

    public Integer getRoleId() {
        return this.roleId;
    }

    /**
     * 入会申请缴费页：申请人关联会员的已缴费至（yyyy-MM-dd），非表字段
     */
    public String getPayedTo() {
        return this.payedTo;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * shId
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 编号分类
     */
    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 职务类型 1会员等级 2任职
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 适用会员类型位：1个人 2单位 3个人+单位（仅会员等级使用；任职职务固定 3）
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 任职职务所属分支机构类型
     */
    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    /**
     * 多年缴费模式一次缴纳的年数
     */
    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    /**
     * 职务名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 对外显示名称；为空时官网名录、名片、证书等对外场合使用 {@link #jobName}
     */
    public void setExternalDisplayName(final String externalDisplayName) {
        this.externalDisplayName = externalDisplayName;
    }

    /**
     * 会费
     */
    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setMemberFeeAnnualStandardPrice(final BigDecimal memberFeeAnnualStandardPrice) {
        this.memberFeeAnnualStandardPrice = memberFeeAnnualStandardPrice;
    }

    /**
     * 会费优惠价配置 JSON
     */
    public void setMemberFeePriceConfig(final String memberFeePriceConfig) {
        this.memberFeePriceConfig = memberFeePriceConfig;
    }

    public void setMemberFeePricingVersion(final Integer memberFeePricingVersion) {
        this.memberFeePricingVersion = memberFeePricingVersion;
    }

    public void setMemberFeePriceOptions(final List<MemberFeePriceConfig.PriceOption> memberFeePriceOptions) {
        this.memberFeePriceOptions = memberFeePriceOptions;
    }

    /**
     * 缴费积分
     */
    public void setPayIntegral(final BigDecimal payIntegral) {
        this.payIntegral = payIntegral;
    }

    /**
     * 职务名称
     */
    public void setDesc(final String desc) {
        this.desc = desc;
    }

    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * 顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否开放申请：0不开放 1开放（会员等级用；适用哪类会员由 memberType 决定）
     */
    public void setCanApply(final Integer canApply) {
        this.canApply = canApply;
    }

    /**
     * 该会员等级最多可关注的专委会数：NULL 不限制，0 不允许关注，1-999 为上限（任职职务固定 NULL）。
     * 注意：与 max_committee_offer 的 0 语义不同，那边 0 = 不限制。
     */
    public void setMaxCommitteeFollow(final Integer maxCommitteeFollow) {
        this.maxCommitteeFollow = maxCommitteeFollow;
    }

    /**
     * 1-禁用，0-没禁用
     */
    public void setForbidden(final Integer forbidden) {
        this.forbidden = forbidden;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setAddressBookDisplay(final Boolean addressBookDisplay) {
        this.addressBookDisplay = addressBookDisplay;
    }

    /**
     * 任职职务：最低可申请等级jobId，0=不允许申请，-1=不限制，>0=该等级及以上可申请
     */
    public void setApplyLimitJobId(final Integer applyLimitJobId) {
        this.applyLimitJobId = applyLimitJobId;
    }

    /**
     * 无需选举：true 申请完成后直接转正，false 须先进入候选人
     */
    public void setSkipElection(final Boolean skipElection) {
        this.skipElection = skipElection;
    }

    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    public void setMemberModel(final Integer memberModel) {
        this.memberModel = memberModel;
    }

    public void setRoleId(final Integer roleId) {
        this.roleId = roleId;
    }

    /**
     * 入会申请缴费页：申请人关联会员的已缴费至（yyyy-MM-dd），非表字段
     */
    public void setPayedTo(final String payedTo) {
        this.payedTo = payedTo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TKJob)) return false;
        final TKJob other = (TKJob) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$memberFeePricingVersion = this.getMemberFeePricingVersion();
        final Object other$memberFeePricingVersion = other.getMemberFeePricingVersion();
        if (this$memberFeePricingVersion == null ? other$memberFeePricingVersion != null : !this$memberFeePricingVersion.equals(other$memberFeePricingVersion)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$canApply = this.getCanApply();
        final Object other$canApply = other.getCanApply();
        if (this$canApply == null ? other$canApply != null : !this$canApply.equals(other$canApply)) return false;
        final Object this$maxCommitteeFollow = this.getMaxCommitteeFollow();
        final Object other$maxCommitteeFollow = other.getMaxCommitteeFollow();
        if (this$maxCommitteeFollow == null ? other$maxCommitteeFollow != null : !this$maxCommitteeFollow.equals(other$maxCommitteeFollow)) return false;
        final Object this$forbidden = this.getForbidden();
        final Object other$forbidden = other.getForbidden();
        if (this$forbidden == null ? other$forbidden != null : !this$forbidden.equals(other$forbidden)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$addressBookDisplay = this.getAddressBookDisplay();
        final Object other$addressBookDisplay = other.getAddressBookDisplay();
        if (this$addressBookDisplay == null ? other$addressBookDisplay != null : !this$addressBookDisplay.equals(other$addressBookDisplay)) return false;
        final Object this$applyLimitJobId = this.getApplyLimitJobId();
        final Object other$applyLimitJobId = other.getApplyLimitJobId();
        if (this$applyLimitJobId == null ? other$applyLimitJobId != null : !this$applyLimitJobId.equals(other$applyLimitJobId)) return false;
        final Object this$skipElection = this.getSkipElection();
        final Object other$skipElection = other.getSkipElection();
        if (this$skipElection == null ? other$skipElection != null : !this$skipElection.equals(other$skipElection)) return false;
        final Object this$memberModel = this.getMemberModel();
        final Object other$memberModel = other.getMemberModel();
        if (this$memberModel == null ? other$memberModel != null : !this$memberModel.equals(other$memberModel)) return false;
        final Object this$roleId = this.getRoleId();
        final Object other$roleId = other.getRoleId();
        if (this$roleId == null ? other$roleId != null : !this$roleId.equals(other$roleId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$externalDisplayName = this.getExternalDisplayName();
        final Object other$externalDisplayName = other.getExternalDisplayName();
        if (this$externalDisplayName == null ? other$externalDisplayName != null : !this$externalDisplayName.equals(other$externalDisplayName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$memberFeeAnnualStandardPrice = this.getMemberFeeAnnualStandardPrice();
        final Object other$memberFeeAnnualStandardPrice = other.getMemberFeeAnnualStandardPrice();
        if (this$memberFeeAnnualStandardPrice == null ? other$memberFeeAnnualStandardPrice != null : !this$memberFeeAnnualStandardPrice.equals(other$memberFeeAnnualStandardPrice)) return false;
        final Object this$memberFeePriceConfig = this.getMemberFeePriceConfig();
        final Object other$memberFeePriceConfig = other.getMemberFeePriceConfig();
        if (this$memberFeePriceConfig == null ? other$memberFeePriceConfig != null : !this$memberFeePriceConfig.equals(other$memberFeePriceConfig)) return false;
        final Object this$memberFeePriceOptions = this.getMemberFeePriceOptions();
        final Object other$memberFeePriceOptions = other.getMemberFeePriceOptions();
        if (this$memberFeePriceOptions == null ? other$memberFeePriceOptions != null : !this$memberFeePriceOptions.equals(other$memberFeePriceOptions)) return false;
        final Object this$payIntegral = this.getPayIntegral();
        final Object other$payIntegral = other.getPayIntegral();
        if (this$payIntegral == null ? other$payIntegral != null : !this$payIntegral.equals(other$payIntegral)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TKJob;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $memberFeePricingVersion = this.getMemberFeePricingVersion();
        result = result * PRIME + ($memberFeePricingVersion == null ? 43 : $memberFeePricingVersion.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $canApply = this.getCanApply();
        result = result * PRIME + ($canApply == null ? 43 : $canApply.hashCode());
        final Object $maxCommitteeFollow = this.getMaxCommitteeFollow();
        result = result * PRIME + ($maxCommitteeFollow == null ? 43 : $maxCommitteeFollow.hashCode());
        final Object $forbidden = this.getForbidden();
        result = result * PRIME + ($forbidden == null ? 43 : $forbidden.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $addressBookDisplay = this.getAddressBookDisplay();
        result = result * PRIME + ($addressBookDisplay == null ? 43 : $addressBookDisplay.hashCode());
        final Object $applyLimitJobId = this.getApplyLimitJobId();
        result = result * PRIME + ($applyLimitJobId == null ? 43 : $applyLimitJobId.hashCode());
        final Object $skipElection = this.getSkipElection();
        result = result * PRIME + ($skipElection == null ? 43 : $skipElection.hashCode());
        final Object $memberModel = this.getMemberModel();
        result = result * PRIME + ($memberModel == null ? 43 : $memberModel.hashCode());
        final Object $roleId = this.getRoleId();
        result = result * PRIME + ($roleId == null ? 43 : $roleId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $externalDisplayName = this.getExternalDisplayName();
        result = result * PRIME + ($externalDisplayName == null ? 43 : $externalDisplayName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $memberFeeAnnualStandardPrice = this.getMemberFeeAnnualStandardPrice();
        result = result * PRIME + ($memberFeeAnnualStandardPrice == null ? 43 : $memberFeeAnnualStandardPrice.hashCode());
        final Object $memberFeePriceConfig = this.getMemberFeePriceConfig();
        result = result * PRIME + ($memberFeePriceConfig == null ? 43 : $memberFeePriceConfig.hashCode());
        final Object $memberFeePriceOptions = this.getMemberFeePriceOptions();
        result = result * PRIME + ($memberFeePriceOptions == null ? 43 : $memberFeePriceOptions.hashCode());
        final Object $payIntegral = this.getPayIntegral();
        result = result * PRIME + ($payIntegral == null ? 43 : $payIntegral.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TKJob(id=" + this.getId() + ", shId=" + this.getShId() + ", tagId=" + this.getTagId() + ", feeType=" + this.getFeeType() + ", type=" + this.getType() + ", memberType=" + this.getMemberType() + ", branchType=" + this.getBranchType() + ", payYear=" + this.getPayYear() + ", jobName=" + this.getJobName() + ", externalDisplayName=" + this.getExternalDisplayName() + ", membershipFees=" + this.getMembershipFees() + ", memberFeeAnnualStandardPrice=" + this.getMemberFeeAnnualStandardPrice() + ", memberFeePriceConfig=" + this.getMemberFeePriceConfig() + ", memberFeePricingVersion=" + this.getMemberFeePricingVersion() + ", memberFeePriceOptions=" + this.getMemberFeePriceOptions() + ", payIntegral=" + this.getPayIntegral() + ", desc=" + this.getDesc() + ", roleCode=" + this.getRoleCode() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", canApply=" + this.getCanApply() + ", maxCommitteeFollow=" + this.getMaxCommitteeFollow() + ", forbidden=" + this.getForbidden() + ", branchId=" + this.getBranchId() + ", addressBookDisplay=" + this.getAddressBookDisplay() + ", applyLimitJobId=" + this.getApplyLimitJobId() + ", skipElection=" + this.getSkipElection() + ", memberModel=" + this.getMemberModel() + ", roleId=" + this.getRoleId() + ", payedTo=" + this.getPayedTo() + ")";
    }
}
