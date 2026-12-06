package com.shy.db.vo;

import com.shy.db.dto.MultiFeeDto;
import com.shy.db.entity.XhySignUpUser;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 单位待报名池列表项
 */
public class CompanyPrePendingItemVo {
    private Long preId;
    private Long signUserId;
    private Long userId;
    private String username;
    private String mobile;
    /**
     * 0员工预报名 1单位管理员代加
     */
    private Integer source;
    private List<MultiFeeDto> multiFees;
    private BigDecimal totalFee;
    private Date createTime;
    /**
     * 完整报名信息，供编辑回显
     */
    private XhySignUpUser signUpUser;

    public CompanyPrePendingItemVo() {
    }

    public Long getPreId() {
        return this.preId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 0员工预报名 1单位管理员代加
     */
    public Integer getSource() {
        return this.source;
    }

    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 完整报名信息，供编辑回显
     */
    public XhySignUpUser getSignUpUser() {
        return this.signUpUser;
    }

    public void setPreId(final Long preId) {
        this.preId = preId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 0员工预报名 1单位管理员代加
     */
    public void setSource(final Integer source) {
        this.source = source;
    }

    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 完整报名信息，供编辑回显
     */
    public void setSignUpUser(final XhySignUpUser signUpUser) {
        this.signUpUser = signUpUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPrePendingItemVo)) return false;
        final CompanyPrePendingItemVo other = (CompanyPrePendingItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$preId = this.getPreId();
        final Object other$preId = other.getPreId();
        if (this$preId == null ? other$preId != null : !this$preId.equals(other$preId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$signUpUser = this.getSignUpUser();
        final Object other$signUpUser = other.getSignUpUser();
        if (this$signUpUser == null ? other$signUpUser != null : !this$signUpUser.equals(other$signUpUser)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPrePendingItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $preId = this.getPreId();
        result = result * PRIME + ($preId == null ? 43 : $preId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $signUpUser = this.getSignUpUser();
        result = result * PRIME + ($signUpUser == null ? 43 : $signUpUser.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPrePendingItemVo(preId=" + this.getPreId() + ", signUserId=" + this.getSignUserId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", source=" + this.getSource() + ", multiFees=" + this.getMultiFees() + ", totalFee=" + this.getTotalFee() + ", createTime=" + this.getCreateTime() + ", signUpUser=" + this.getSignUpUser() + ")";
    }
}
