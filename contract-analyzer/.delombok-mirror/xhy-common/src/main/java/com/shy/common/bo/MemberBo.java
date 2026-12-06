package com.shy.common.bo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class MemberBo {
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 单位会员对应的companyId，个人会员时为0，个人与会员的映射关系见member_user表
     */
    private Long companyId;
    /**
     * 会员证书id
     */
    private Long mcId;
    /**
     * 有效期至
     */
    private Date expireTime;
    /**
     * 已缴费至
     */
    private Date payedTo;
    /**
     * 加入商会的时间
     */
    private Date joinTime;
    private Integer jobId;
    private Integer job2;
    private Integer job3;
    /**
     * 分支机构id
     */
    private Integer branchId;
    /**
     * 商会职务
     */
    private String jobName;
    /**
     * 会员编号
     */
    private String memberNo;
    /**
     * 会员所在区域代码（初始数据从company表同名字段迁移过来）
     * 为了区分company表中的regionCode，这里使用memberRegionCode
     */
    private String memberRegionCode;
    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    private Integer memberType;
    /**
     * 分配到的管理员user_id,0表示未分配
     */
    private Long adminId;
    /**
     * 展现形式  1个人 2 单位
     */
    private Integer showType;
    /**
     * 是否是入驻商会会员，用于区分，简化查询逻辑
     */
    private Boolean isSettle;
    /**
     * 会员附件
     */
    private String attachment;
    /**
     * 会员附件
     */
    private String memberIntroduction;
    /**
     * 会费标准(自定义)
     */
    private BigDecimal customFee;
    /**
     * 申请职务
     */
    private String applyJobName;
    /**
     * 申请表扫描件
     */
    private String applyScanResource;
    /**
     * 推荐人姓名
     */
    private String referenceName;
    /**
     * 推荐人电话
     */
    private String referenceMobile;
    /**
     * 推荐人单位
     */
    private String referenceCompany;
    /**
     * 排序号，仅前3个会员等级生效
     */
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    /**
     * 逻辑删除
     */
    private Boolean deleted;
    private Long oldMember;
    private Float activeDegree;
    private Float contribution;
    private Integer userType;
    private Long userId;
    private String committees;
    private List<Integer> tagIds;
    private Map<String, String> extFieldValues;

    public MemberBo() {
    }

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
     * 单位会员对应的companyId，个人会员时为0，个人与会员的映射关系见member_user表
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 会员证书id
     */
    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 有效期至
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 已缴费至
     */
    public Date getPayedTo() {
        return this.payedTo;
    }

    /**
     * 加入商会的时间
     */
    public Date getJoinTime() {
        return this.joinTime;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getJob2() {
        return this.job2;
    }

    public Integer getJob3() {
        return this.job3;
    }

    /**
     * 分支机构id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 商会职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 会员编号
     */
    public String getMemberNo() {
        return this.memberNo;
    }

    /**
     * 会员所在区域代码（初始数据从company表同名字段迁移过来）
     * 为了区分company表中的regionCode，这里使用memberRegionCode
     */
    public String getMemberRegionCode() {
        return this.memberRegionCode;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 分配到的管理员user_id,0表示未分配
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 展现形式  1个人 2 单位
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 是否是入驻商会会员，用于区分，简化查询逻辑
     */
    public Boolean getIsSettle() {
        return this.isSettle;
    }

    /**
     * 会员附件
     */
    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 会员附件
     */
    public String getMemberIntroduction() {
        return this.memberIntroduction;
    }

    /**
     * 会费标准(自定义)
     */
    public BigDecimal getCustomFee() {
        return this.customFee;
    }

    /**
     * 申请职务
     */
    public String getApplyJobName() {
        return this.applyJobName;
    }

    /**
     * 申请表扫描件
     */
    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    /**
     * 推荐人姓名
     */
    public String getReferenceName() {
        return this.referenceName;
    }

    /**
     * 推荐人电话
     */
    public String getReferenceMobile() {
        return this.referenceMobile;
    }

    /**
     * 推荐人单位
     */
    public String getReferenceCompany() {
        return this.referenceCompany;
    }

    /**
     * 排序号，仅前3个会员等级生效
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Long getOldMember() {
        return this.oldMember;
    }

    public Float getActiveDegree() {
        return this.activeDegree;
    }

    public Float getContribution() {
        return this.contribution;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getCommittees() {
        return this.committees;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    public Map<String, String> getExtFieldValues() {
        return this.extFieldValues;
    }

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
     * 单位会员对应的companyId，个人会员时为0，个人与会员的映射关系见member_user表
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 会员证书id
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 有效期至
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 已缴费至
     */
    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    /**
     * 加入商会的时间
     */
    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setJob2(final Integer job2) {
        this.job2 = job2;
    }

    public void setJob3(final Integer job3) {
        this.job3 = job3;
    }

    /**
     * 分支机构id
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 商会职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 会员编号
     */
    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    /**
     * 会员所在区域代码（初始数据从company表同名字段迁移过来）
     * 为了区分company表中的regionCode，这里使用memberRegionCode
     */
    public void setMemberRegionCode(final String memberRegionCode) {
        this.memberRegionCode = memberRegionCode;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 分配到的管理员user_id,0表示未分配
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 展现形式  1个人 2 单位
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 是否是入驻商会会员，用于区分，简化查询逻辑
     */
    public void setIsSettle(final Boolean isSettle) {
        this.isSettle = isSettle;
    }

    /**
     * 会员附件
     */
    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 会员附件
     */
    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    /**
     * 会费标准(自定义)
     */
    public void setCustomFee(final BigDecimal customFee) {
        this.customFee = customFee;
    }

    /**
     * 申请职务
     */
    public void setApplyJobName(final String applyJobName) {
        this.applyJobName = applyJobName;
    }

    /**
     * 申请表扫描件
     */
    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    /**
     * 推荐人姓名
     */
    public void setReferenceName(final String referenceName) {
        this.referenceName = referenceName;
    }

    /**
     * 推荐人电话
     */
    public void setReferenceMobile(final String referenceMobile) {
        this.referenceMobile = referenceMobile;
    }

    /**
     * 推荐人单位
     */
    public void setReferenceCompany(final String referenceCompany) {
        this.referenceCompany = referenceCompany;
    }

    /**
     * 排序号，仅前3个会员等级生效
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setOldMember(final Long oldMember) {
        this.oldMember = oldMember;
    }

    public void setActiveDegree(final Float activeDegree) {
        this.activeDegree = activeDegree;
    }

    public void setContribution(final Float contribution) {
        this.contribution = contribution;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCommittees(final String committees) {
        this.committees = committees;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    public void setExtFieldValues(final Map<String, String> extFieldValues) {
        this.extFieldValues = extFieldValues;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberBo)) return false;
        final MemberBo other = (MemberBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$job2 = this.getJob2();
        final Object other$job2 = other.getJob2();
        if (this$job2 == null ? other$job2 != null : !this$job2.equals(other$job2)) return false;
        final Object this$job3 = this.getJob3();
        final Object other$job3 = other.getJob3();
        if (this$job3 == null ? other$job3 != null : !this$job3.equals(other$job3)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$isSettle = this.getIsSettle();
        final Object other$isSettle = other.getIsSettle();
        if (this$isSettle == null ? other$isSettle != null : !this$isSettle.equals(other$isSettle)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$oldMember = this.getOldMember();
        final Object other$oldMember = other.getOldMember();
        if (this$oldMember == null ? other$oldMember != null : !this$oldMember.equals(other$oldMember)) return false;
        final Object this$activeDegree = this.getActiveDegree();
        final Object other$activeDegree = other.getActiveDegree();
        if (this$activeDegree == null ? other$activeDegree != null : !this$activeDegree.equals(other$activeDegree)) return false;
        final Object this$contribution = this.getContribution();
        final Object other$contribution = other.getContribution();
        if (this$contribution == null ? other$contribution != null : !this$contribution.equals(other$contribution)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$memberRegionCode = this.getMemberRegionCode();
        final Object other$memberRegionCode = other.getMemberRegionCode();
        if (this$memberRegionCode == null ? other$memberRegionCode != null : !this$memberRegionCode.equals(other$memberRegionCode)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$customFee = this.getCustomFee();
        final Object other$customFee = other.getCustomFee();
        if (this$customFee == null ? other$customFee != null : !this$customFee.equals(other$customFee)) return false;
        final Object this$applyJobName = this.getApplyJobName();
        final Object other$applyJobName = other.getApplyJobName();
        if (this$applyJobName == null ? other$applyJobName != null : !this$applyJobName.equals(other$applyJobName)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$referenceName = this.getReferenceName();
        final Object other$referenceName = other.getReferenceName();
        if (this$referenceName == null ? other$referenceName != null : !this$referenceName.equals(other$referenceName)) return false;
        final Object this$referenceMobile = this.getReferenceMobile();
        final Object other$referenceMobile = other.getReferenceMobile();
        if (this$referenceMobile == null ? other$referenceMobile != null : !this$referenceMobile.equals(other$referenceMobile)) return false;
        final Object this$referenceCompany = this.getReferenceCompany();
        final Object other$referenceCompany = other.getReferenceCompany();
        if (this$referenceCompany == null ? other$referenceCompany != null : !this$referenceCompany.equals(other$referenceCompany)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$committees = this.getCommittees();
        final Object other$committees = other.getCommittees();
        if (this$committees == null ? other$committees != null : !this$committees.equals(other$committees)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        final Object this$extFieldValues = this.getExtFieldValues();
        final Object other$extFieldValues = other.getExtFieldValues();
        if (this$extFieldValues == null ? other$extFieldValues != null : !this$extFieldValues.equals(other$extFieldValues)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $job2 = this.getJob2();
        result = result * PRIME + ($job2 == null ? 43 : $job2.hashCode());
        final Object $job3 = this.getJob3();
        result = result * PRIME + ($job3 == null ? 43 : $job3.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $isSettle = this.getIsSettle();
        result = result * PRIME + ($isSettle == null ? 43 : $isSettle.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $oldMember = this.getOldMember();
        result = result * PRIME + ($oldMember == null ? 43 : $oldMember.hashCode());
        final Object $activeDegree = this.getActiveDegree();
        result = result * PRIME + ($activeDegree == null ? 43 : $activeDegree.hashCode());
        final Object $contribution = this.getContribution();
        result = result * PRIME + ($contribution == null ? 43 : $contribution.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $memberRegionCode = this.getMemberRegionCode();
        result = result * PRIME + ($memberRegionCode == null ? 43 : $memberRegionCode.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $customFee = this.getCustomFee();
        result = result * PRIME + ($customFee == null ? 43 : $customFee.hashCode());
        final Object $applyJobName = this.getApplyJobName();
        result = result * PRIME + ($applyJobName == null ? 43 : $applyJobName.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $referenceName = this.getReferenceName();
        result = result * PRIME + ($referenceName == null ? 43 : $referenceName.hashCode());
        final Object $referenceMobile = this.getReferenceMobile();
        result = result * PRIME + ($referenceMobile == null ? 43 : $referenceMobile.hashCode());
        final Object $referenceCompany = this.getReferenceCompany();
        result = result * PRIME + ($referenceCompany == null ? 43 : $referenceCompany.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $committees = this.getCommittees();
        result = result * PRIME + ($committees == null ? 43 : $committees.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        final Object $extFieldValues = this.getExtFieldValues();
        result = result * PRIME + ($extFieldValues == null ? 43 : $extFieldValues.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberBo(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", mcId=" + this.getMcId() + ", expireTime=" + this.getExpireTime() + ", payedTo=" + this.getPayedTo() + ", joinTime=" + this.getJoinTime() + ", jobId=" + this.getJobId() + ", job2=" + this.getJob2() + ", job3=" + this.getJob3() + ", branchId=" + this.getBranchId() + ", jobName=" + this.getJobName() + ", memberNo=" + this.getMemberNo() + ", memberRegionCode=" + this.getMemberRegionCode() + ", memberType=" + this.getMemberType() + ", adminId=" + this.getAdminId() + ", showType=" + this.getShowType() + ", isSettle=" + this.getIsSettle() + ", attachment=" + this.getAttachment() + ", memberIntroduction=" + this.getMemberIntroduction() + ", customFee=" + this.getCustomFee() + ", applyJobName=" + this.getApplyJobName() + ", applyScanResource=" + this.getApplyScanResource() + ", referenceName=" + this.getReferenceName() + ", referenceMobile=" + this.getReferenceMobile() + ", referenceCompany=" + this.getReferenceCompany() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", oldMember=" + this.getOldMember() + ", activeDegree=" + this.getActiveDegree() + ", contribution=" + this.getContribution() + ", userType=" + this.getUserType() + ", userId=" + this.getUserId() + ", committees=" + this.getCommittees() + ", tagIds=" + this.getTagIds() + ", extFieldValues=" + this.getExtFieldValues() + ")";
    }
}
