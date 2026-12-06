package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Date;

public class AdminBo {
    private Long id;
    private Integer shId;
    private Long userId;
    /**
     * 管理员身份标识 1普通管理员 2高级管理员(销售) 3超级管理员 4 技术支持
     */
    private Integer isAdmin;
    /**
     * 管理分支机构id
     */
    private Integer adminBranch;
    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    private Integer receiveSms;
    /**
     * 是否能使用管理端小程序
     */
    private Boolean canMinaConsole;
    /**
     * 管理区域
     */
    private Integer adminRegion;
    /**
     * 外部访问秘钥
     */
    @JsonIgnore
    private String appKey;
    /**
     * app_key最后一次生成时间
     */
    private Date keyGenTime;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String username;
    private String mobile;

    public AdminBo() {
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

    /**
     * 管理员身份标识 1普通管理员 2高级管理员(销售) 3超级管理员 4 技术支持
     */
    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    /**
     * 管理分支机构id
     */
    public Integer getAdminBranch() {
        return this.adminBranch;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public Integer getReceiveSms() {
        return this.receiveSms;
    }

    /**
     * 是否能使用管理端小程序
     */
    public Boolean getCanMinaConsole() {
        return this.canMinaConsole;
    }

    /**
     * 管理区域
     */
    public Integer getAdminRegion() {
        return this.adminRegion;
    }

    /**
     * 外部访问秘钥
     */
    public String getAppKey() {
        return this.appKey;
    }

    /**
     * app_key最后一次生成时间
     */
    public Date getKeyGenTime() {
        return this.keyGenTime;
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

    public String getMobile() {
        return this.mobile;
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

    /**
     * 管理员身份标识 1普通管理员 2高级管理员(销售) 3超级管理员 4 技术支持
     */
    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    /**
     * 管理分支机构id
     */
    public void setAdminBranch(final Integer adminBranch) {
        this.adminBranch = adminBranch;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public void setReceiveSms(final Integer receiveSms) {
        this.receiveSms = receiveSms;
    }

    /**
     * 是否能使用管理端小程序
     */
    public void setCanMinaConsole(final Boolean canMinaConsole) {
        this.canMinaConsole = canMinaConsole;
    }

    /**
     * 管理区域
     */
    public void setAdminRegion(final Integer adminRegion) {
        this.adminRegion = adminRegion;
    }

    /**
     * 外部访问秘钥
     */
    @JsonIgnore
    public void setAppKey(final String appKey) {
        this.appKey = appKey;
    }

    /**
     * app_key最后一次生成时间
     */
    public void setKeyGenTime(final Date keyGenTime) {
        this.keyGenTime = keyGenTime;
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

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AdminBo)) return false;
        final AdminBo other = (AdminBo) o;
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
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$receiveSms = this.getReceiveSms();
        final Object other$receiveSms = other.getReceiveSms();
        if (this$receiveSms == null ? other$receiveSms != null : !this$receiveSms.equals(other$receiveSms)) return false;
        final Object this$canMinaConsole = this.getCanMinaConsole();
        final Object other$canMinaConsole = other.getCanMinaConsole();
        if (this$canMinaConsole == null ? other$canMinaConsole != null : !this$canMinaConsole.equals(other$canMinaConsole)) return false;
        final Object this$adminRegion = this.getAdminRegion();
        final Object other$adminRegion = other.getAdminRegion();
        if (this$adminRegion == null ? other$adminRegion != null : !this$adminRegion.equals(other$adminRegion)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$appKey = this.getAppKey();
        final Object other$appKey = other.getAppKey();
        if (this$appKey == null ? other$appKey != null : !this$appKey.equals(other$appKey)) return false;
        final Object this$keyGenTime = this.getKeyGenTime();
        final Object other$keyGenTime = other.getKeyGenTime();
        if (this$keyGenTime == null ? other$keyGenTime != null : !this$keyGenTime.equals(other$keyGenTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AdminBo;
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
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $receiveSms = this.getReceiveSms();
        result = result * PRIME + ($receiveSms == null ? 43 : $receiveSms.hashCode());
        final Object $canMinaConsole = this.getCanMinaConsole();
        result = result * PRIME + ($canMinaConsole == null ? 43 : $canMinaConsole.hashCode());
        final Object $adminRegion = this.getAdminRegion();
        result = result * PRIME + ($adminRegion == null ? 43 : $adminRegion.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $appKey = this.getAppKey();
        result = result * PRIME + ($appKey == null ? 43 : $appKey.hashCode());
        final Object $keyGenTime = this.getKeyGenTime();
        result = result * PRIME + ($keyGenTime == null ? 43 : $keyGenTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AdminBo(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", isAdmin=" + this.getIsAdmin() + ", adminBranch=" + this.getAdminBranch() + ", receiveSms=" + this.getReceiveSms() + ", canMinaConsole=" + this.getCanMinaConsole() + ", adminRegion=" + this.getAdminRegion() + ", appKey=" + this.getAppKey() + ", keyGenTime=" + this.getKeyGenTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ")";
    }
}
