package com.shy.common.bo;

import java.io.Serializable;

public class MemberOfferBo implements Serializable {
    private Long id;
    private Integer shId;
    private Long userId;
    private Integer jobId;
    private Long memberId;
    private String jobName;

    public MemberOfferBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Long getMemberId() {
        return this.memberId;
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

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferBo)) return false;
        final MemberOfferBo other = (MemberOfferBo) o;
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
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferBo;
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
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferBo(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", jobId=" + this.getJobId() + ", memberId=" + this.getMemberId() + ", jobName=" + this.getJobName() + ")";
    }
}
