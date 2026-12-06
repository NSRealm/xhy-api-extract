package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_login`")
public class ZpLogin implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`wx_open_id`")
    private String wxOpenId;
    /**
     * 微信unionId
     */
    @Column(name = "`union_id`")
    private String unionId;
    /**
     * 会员表id
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 会员表id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 授权手机号
     */
    @Column(name = "`mobile`")
    private String mobile;
    /**
     * 用户最后登录时间
     */
    @Column(name = "`login_time`")
    private Date loginTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String username;
    @Transient
    private String jobName;
    @Transient
    private String companyName;

    public ZpLogin() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getWxOpenId() {
        return this.wxOpenId;
    }

    /**
     * 微信unionId
     */
    public String getUnionId() {
        return this.unionId;
    }

    /**
     * 会员表id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员表id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 授权手机号
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 用户最后登录时间
     */
    public Date getLoginTime() {
        return this.loginTime;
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

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setWxOpenId(final String wxOpenId) {
        this.wxOpenId = wxOpenId;
    }

    /**
     * 微信unionId
     */
    public void setUnionId(final String unionId) {
        this.unionId = unionId;
    }

    /**
     * 会员表id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会员表id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 授权手机号
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 用户最后登录时间
     */
    public void setLoginTime(final Date loginTime) {
        this.loginTime = loginTime;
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

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpLogin)) return false;
        final ZpLogin other = (ZpLogin) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$wxOpenId = this.getWxOpenId();
        final Object other$wxOpenId = other.getWxOpenId();
        if (this$wxOpenId == null ? other$wxOpenId != null : !this$wxOpenId.equals(other$wxOpenId)) return false;
        final Object this$unionId = this.getUnionId();
        final Object other$unionId = other.getUnionId();
        if (this$unionId == null ? other$unionId != null : !this$unionId.equals(other$unionId)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$loginTime = this.getLoginTime();
        final Object other$loginTime = other.getLoginTime();
        if (this$loginTime == null ? other$loginTime != null : !this$loginTime.equals(other$loginTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpLogin;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $wxOpenId = this.getWxOpenId();
        result = result * PRIME + ($wxOpenId == null ? 43 : $wxOpenId.hashCode());
        final Object $unionId = this.getUnionId();
        result = result * PRIME + ($unionId == null ? 43 : $unionId.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $loginTime = this.getLoginTime();
        result = result * PRIME + ($loginTime == null ? 43 : $loginTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpLogin(id=" + this.getId() + ", shId=" + this.getShId() + ", wxOpenId=" + this.getWxOpenId() + ", unionId=" + this.getUnionId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", mobile=" + this.getMobile() + ", loginTime=" + this.getLoginTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ")";
    }
}
