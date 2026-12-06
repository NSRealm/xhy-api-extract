package com.shy.db.bo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhaoli
 */
public class SignUpRequestInfoBo {
    private Integer shId;
    private Long requestId;
    private BigDecimal totalFee;
    private List<SignUpUserInfoBo> userList;

    public SignUpRequestInfoBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public List<SignUpUserInfoBo> getUserList() {
        return this.userList;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setUserList(final List<SignUpUserInfoBo> userList) {
        this.userList = userList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpRequestInfoBo)) return false;
        final SignUpRequestInfoBo other = (SignUpRequestInfoBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$userList = this.getUserList();
        final Object other$userList = other.getUserList();
        if (this$userList == null ? other$userList != null : !this$userList.equals(other$userList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpRequestInfoBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $userList = this.getUserList();
        result = result * PRIME + ($userList == null ? 43 : $userList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpRequestInfoBo(shId=" + this.getShId() + ", requestId=" + this.getRequestId() + ", totalFee=" + this.getTotalFee() + ", userList=" + this.getUserList() + ")";
    }
}
