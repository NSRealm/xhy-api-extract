package com.shy.db.dto;

import com.shy.db.entity.XhyUser;
import java.util.List;

/**
 * @author lxl
 * @Description 多人申请入会dto
 * @createTime 2023年04月06日 11:30:00
 */
public class MultiApplyDto {
    private Long userId;
    private Integer memberType;
    private Integer jobId;
    private Integer shId;
    private List<XhyUser> applyUsers;

    public MultiApplyDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<XhyUser> getApplyUsers() {
        return this.applyUsers;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setApplyUsers(final List<XhyUser> applyUsers) {
        this.applyUsers = applyUsers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MultiApplyDto)) return false;
        final MultiApplyDto other = (MultiApplyDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$applyUsers = this.getApplyUsers();
        final Object other$applyUsers = other.getApplyUsers();
        if (this$applyUsers == null ? other$applyUsers != null : !this$applyUsers.equals(other$applyUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MultiApplyDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $applyUsers = this.getApplyUsers();
        result = result * PRIME + ($applyUsers == null ? 43 : $applyUsers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MultiApplyDto(userId=" + this.getUserId() + ", memberType=" + this.getMemberType() + ", jobId=" + this.getJobId() + ", shId=" + this.getShId() + ", applyUsers=" + this.getApplyUsers() + ")";
    }
}
