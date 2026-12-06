package com.shy.db.vo;

import com.shy.common.bo.UserBo;
import java.util.Date;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/29
 */
public class ReceiptSendUserVO {
    private Long memberId;
    private Long offerId;
    private Long userId;
    private String companyName;
    private String jobName;
    private Integer memberType;
    private Integer userType;
    private Date expireTime;
    private List<UserBo> memberUsers;

    public ReceiptSendUserVO() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public List<UserBo> getMemberUsers() {
        return this.memberUsers;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setMemberUsers(final List<UserBo> memberUsers) {
        this.memberUsers = memberUsers;
    }

    @Override
    public String toString() {
        return "ReceiptSendUserVO(memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", userId=" + this.getUserId() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", memberType=" + this.getMemberType() + ", userType=" + this.getUserType() + ", expireTime=" + this.getExpireTime() + ", memberUsers=" + this.getMemberUsers() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptSendUserVO)) return false;
        final ReceiptSendUserVO other = (ReceiptSendUserVO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$memberUsers = this.getMemberUsers();
        final Object other$memberUsers = other.getMemberUsers();
        if (this$memberUsers == null ? other$memberUsers != null : !this$memberUsers.equals(other$memberUsers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptSendUserVO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $memberUsers = this.getMemberUsers();
        result = result * PRIME + ($memberUsers == null ? 43 : $memberUsers.hashCode());
        return result;
    }
}
