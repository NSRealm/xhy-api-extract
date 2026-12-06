package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import java.util.Date;
import java.util.List;

public class JudgeMemberNoDto implements TenantShIdBody {
    private Integer shId;
    private String memberNo;
    private List<Integer> jobIds;
    private Long memberId;
    private Integer branchId;
    private Integer memberType;
    private Date joinTime;

    public JudgeMemberNoDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public List<Integer> getJobIds() {
        return this.jobIds;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setJobIds(final List<Integer> jobIds) {
        this.jobIds = jobIds;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof JudgeMemberNoDto)) return false;
        final JudgeMemberNoDto other = (JudgeMemberNoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$jobIds = this.getJobIds();
        final Object other$jobIds = other.getJobIds();
        if (this$jobIds == null ? other$jobIds != null : !this$jobIds.equals(other$jobIds)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof JudgeMemberNoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $jobIds = this.getJobIds();
        result = result * PRIME + ($jobIds == null ? 43 : $jobIds.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "JudgeMemberNoDto(shId=" + this.getShId() + ", memberNo=" + this.getMemberNo() + ", jobIds=" + this.getJobIds() + ", memberId=" + this.getMemberId() + ", branchId=" + this.getBranchId() + ", memberType=" + this.getMemberType() + ", joinTime=" + this.getJoinTime() + ")";
    }
}
