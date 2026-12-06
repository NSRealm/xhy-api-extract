package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.DateDuration;
import com.shy.common.dto.TenantShIdBody;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 会员搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class MemberSearchBo extends OfferSearchBo implements TenantShIdBody {
    private Integer memberType = 0;
    private Integer jobId;
    private List<Integer> industryIds;
    private List<Integer> searchJob;
    private Boolean hasCert;
    private Boolean needPay;
    private boolean offerList;
    private Integer memberRegionCode;
    private Integer nativeCode;
    private String memberNo;
    private List<Integer> tagIds;
    /**
     * 从业人员类型id（个人会员筛选，对应 xhy_practitioner_type.subject_type=1）
     */
    private Long practitionerTypeId;
    /**
     * 从业机构类型id（单位会员筛选，对应 xhy_practitioner_type.subject_type=2）
     */
    private Long practitionerCompanyTypeId;

    /**
     * 会员列表前端只开放三列可点击排序（会员编号 / 入会时间 / 有效期至）。
     *
     * <p>其余实体列不放出去：列表 SQL 是 6 表 join，create_time、job_name 这类重名列一排序就会
     * ambiguous，未建索引的列还会把"读 20 行即停"退化成 filesort。</p>
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Arrays.asList("memberNo", "joinTime", "expireTime");
    }

    public MemberSearchBo() {
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public List<Integer> getIndustryIds() {
        return this.industryIds;
    }

    public List<Integer> getSearchJob() {
        return this.searchJob;
    }

    public Boolean getHasCert() {
        return this.hasCert;
    }

    public Boolean getNeedPay() {
        return this.needPay;
    }

    public boolean isOfferList() {
        return this.offerList;
    }

    public Integer getMemberRegionCode() {
        return this.memberRegionCode;
    }

    public Integer getNativeCode() {
        return this.nativeCode;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public List<Integer> getTagIds() {
        return this.tagIds;
    }

    /**
     * 从业人员类型id（个人会员筛选，对应 xhy_practitioner_type.subject_type=1）
     */
    public Long getPractitionerTypeId() {
        return this.practitionerTypeId;
    }

    /**
     * 从业机构类型id（单位会员筛选，对应 xhy_practitioner_type.subject_type=2）
     */
    public Long getPractitionerCompanyTypeId() {
        return this.practitionerCompanyTypeId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setIndustryIds(final List<Integer> industryIds) {
        this.industryIds = industryIds;
    }

    public void setSearchJob(final List<Integer> searchJob) {
        this.searchJob = searchJob;
    }

    public void setHasCert(final Boolean hasCert) {
        this.hasCert = hasCert;
    }

    public void setNeedPay(final Boolean needPay) {
        this.needPay = needPay;
    }

    public void setOfferList(final boolean offerList) {
        this.offerList = offerList;
    }

    public void setMemberRegionCode(final Integer memberRegionCode) {
        this.memberRegionCode = memberRegionCode;
    }

    public void setNativeCode(final Integer nativeCode) {
        this.nativeCode = nativeCode;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setTagIds(final List<Integer> tagIds) {
        this.tagIds = tagIds;
    }

    /**
     * 从业人员类型id（个人会员筛选，对应 xhy_practitioner_type.subject_type=1）
     */
    public void setPractitionerTypeId(final Long practitionerTypeId) {
        this.practitionerTypeId = practitionerTypeId;
    }

    /**
     * 从业机构类型id（单位会员筛选，对应 xhy_practitioner_type.subject_type=2）
     */
    public void setPractitionerCompanyTypeId(final Long practitionerCompanyTypeId) {
        this.practitionerCompanyTypeId = practitionerCompanyTypeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSearchBo)) return false;
        final MemberSearchBo other = (MemberSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOfferList() != other.isOfferList()) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$hasCert = this.getHasCert();
        final Object other$hasCert = other.getHasCert();
        if (this$hasCert == null ? other$hasCert != null : !this$hasCert.equals(other$hasCert)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$memberRegionCode = this.getMemberRegionCode();
        final Object other$memberRegionCode = other.getMemberRegionCode();
        if (this$memberRegionCode == null ? other$memberRegionCode != null : !this$memberRegionCode.equals(other$memberRegionCode)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$practitionerTypeId = this.getPractitionerTypeId();
        final Object other$practitionerTypeId = other.getPractitionerTypeId();
        if (this$practitionerTypeId == null ? other$practitionerTypeId != null : !this$practitionerTypeId.equals(other$practitionerTypeId)) return false;
        final Object this$practitionerCompanyTypeId = this.getPractitionerCompanyTypeId();
        final Object other$practitionerCompanyTypeId = other.getPractitionerCompanyTypeId();
        if (this$practitionerCompanyTypeId == null ? other$practitionerCompanyTypeId != null : !this$practitionerCompanyTypeId.equals(other$practitionerCompanyTypeId)) return false;
        final Object this$industryIds = this.getIndustryIds();
        final Object other$industryIds = other.getIndustryIds();
        if (this$industryIds == null ? other$industryIds != null : !this$industryIds.equals(other$industryIds)) return false;
        final Object this$searchJob = this.getSearchJob();
        final Object other$searchJob = other.getSearchJob();
        if (this$searchJob == null ? other$searchJob != null : !this$searchJob.equals(other$searchJob)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$tagIds = this.getTagIds();
        final Object other$tagIds = other.getTagIds();
        if (this$tagIds == null ? other$tagIds != null : !this$tagIds.equals(other$tagIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOfferList() ? 79 : 97);
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $hasCert = this.getHasCert();
        result = result * PRIME + ($hasCert == null ? 43 : $hasCert.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $memberRegionCode = this.getMemberRegionCode();
        result = result * PRIME + ($memberRegionCode == null ? 43 : $memberRegionCode.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $practitionerTypeId = this.getPractitionerTypeId();
        result = result * PRIME + ($practitionerTypeId == null ? 43 : $practitionerTypeId.hashCode());
        final Object $practitionerCompanyTypeId = this.getPractitionerCompanyTypeId();
        result = result * PRIME + ($practitionerCompanyTypeId == null ? 43 : $practitionerCompanyTypeId.hashCode());
        final Object $industryIds = this.getIndustryIds();
        result = result * PRIME + ($industryIds == null ? 43 : $industryIds.hashCode());
        final Object $searchJob = this.getSearchJob();
        result = result * PRIME + ($searchJob == null ? 43 : $searchJob.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $tagIds = this.getTagIds();
        result = result * PRIME + ($tagIds == null ? 43 : $tagIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSearchBo(memberType=" + this.getMemberType() + ", jobId=" + this.getJobId() + ", industryIds=" + this.getIndustryIds() + ", searchJob=" + this.getSearchJob() + ", hasCert=" + this.getHasCert() + ", needPay=" + this.getNeedPay() + ", offerList=" + this.isOfferList() + ", memberRegionCode=" + this.getMemberRegionCode() + ", nativeCode=" + this.getNativeCode() + ", memberNo=" + this.getMemberNo() + ", tagIds=" + this.getTagIds() + ", practitionerTypeId=" + this.getPractitionerTypeId() + ", practitionerCompanyTypeId=" + this.getPractitionerCompanyTypeId() + ")";
    }
}
