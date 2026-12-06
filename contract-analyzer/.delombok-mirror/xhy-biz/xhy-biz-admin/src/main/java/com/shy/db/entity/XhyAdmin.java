package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import javax.persistence.*;

@Table(name = "`xhy_admin`")
public class XhyAdmin implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 企业微信成员 UserId，用于企微侧边栏识别操作人
     */
    @Column(name = "`wechat_work_id`")
    private String wechatWorkId;
    /**
     * 管理员身份标识 1普通管理员 2高级管理员(销售) 3超级管理员 4 技术支持
     */
    @Column(name = "`is_admin`")
    private Integer isAdmin;
    /**
     * 管理分支机构id
     */
    @Column(name = "`admin_branch`")
    private Integer adminBranch;
    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    @Column(name = "`receive_sms`")
    private Integer receiveSms;
    /**
     * 是否能使用管理端小程序
     */
    @Column(name = "`can_mina_console`")
    private Boolean canMinaConsole;
    /**
     * 允许同时未完成的导出任务数，默认 1；仅 is_admin>=3 的操作人可见、可改
     */
    @Column(name = "`export_task_limit`")
    private Integer exportTaskLimit;
    /**
     * 管理区域
     */
    @Column(name = "`admin_region`")
    private Integer adminRegion;
    /**
     * 外部访问秘钥
     */
    @Column(name = "`app_key`")
    @JsonIgnore
    private String appKey;
    /**
     * app_key最后一次生成时间
     */
    @Column(name = "`key_gen_time`")
    private Date keyGenTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    private String password;
    // 现在设置管理员需要传递一个 adminRoleId 数组 分配管理角色 用于设置管理员时添加 用户角色映射关系
    @Transient
    private List<Integer> adminRoleIds;
    @Transient
    private List<Integer> branchIds;
    @Transient
    private List<com.shy.db.vo.AdminIdentityVo> identityList;

    public XhyAdmin() {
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
     * 企业微信成员 UserId，用于企微侧边栏识别操作人
     */
    public String getWechatWorkId() {
        return this.wechatWorkId;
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
     * 允许同时未完成的导出任务数，默认 1；仅 is_admin>=3 的操作人可见、可改
     */
    public Integer getExportTaskLimit() {
        return this.exportTaskLimit;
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

    public String getPassword() {
        return this.password;
    }

    public List<Integer> getAdminRoleIds() {
        return this.adminRoleIds;
    }

    public List<Integer> getBranchIds() {
        return this.branchIds;
    }

    public List<com.shy.db.vo.AdminIdentityVo> getIdentityList() {
        return this.identityList;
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
     * 企业微信成员 UserId，用于企微侧边栏识别操作人
     */
    public void setWechatWorkId(final String wechatWorkId) {
        this.wechatWorkId = wechatWorkId;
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
     * 允许同时未完成的导出任务数，默认 1；仅 is_admin>=3 的操作人可见、可改
     */
    public void setExportTaskLimit(final Integer exportTaskLimit) {
        this.exportTaskLimit = exportTaskLimit;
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

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setAdminRoleIds(final List<Integer> adminRoleIds) {
        this.adminRoleIds = adminRoleIds;
    }

    public void setBranchIds(final List<Integer> branchIds) {
        this.branchIds = branchIds;
    }

    public void setIdentityList(final List<com.shy.db.vo.AdminIdentityVo> identityList) {
        this.identityList = identityList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyAdmin)) return false;
        final XhyAdmin other = (XhyAdmin) o;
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
        final Object this$exportTaskLimit = this.getExportTaskLimit();
        final Object other$exportTaskLimit = other.getExportTaskLimit();
        if (this$exportTaskLimit == null ? other$exportTaskLimit != null : !this$exportTaskLimit.equals(other$exportTaskLimit)) return false;
        final Object this$adminRegion = this.getAdminRegion();
        final Object other$adminRegion = other.getAdminRegion();
        if (this$adminRegion == null ? other$adminRegion != null : !this$adminRegion.equals(other$adminRegion)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$wechatWorkId = this.getWechatWorkId();
        final Object other$wechatWorkId = other.getWechatWorkId();
        if (this$wechatWorkId == null ? other$wechatWorkId != null : !this$wechatWorkId.equals(other$wechatWorkId)) return false;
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
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$adminRoleIds = this.getAdminRoleIds();
        final Object other$adminRoleIds = other.getAdminRoleIds();
        if (this$adminRoleIds == null ? other$adminRoleIds != null : !this$adminRoleIds.equals(other$adminRoleIds)) return false;
        final Object this$branchIds = this.getBranchIds();
        final Object other$branchIds = other.getBranchIds();
        if (this$branchIds == null ? other$branchIds != null : !this$branchIds.equals(other$branchIds)) return false;
        final Object this$identityList = this.getIdentityList();
        final Object other$identityList = other.getIdentityList();
        if (this$identityList == null ? other$identityList != null : !this$identityList.equals(other$identityList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyAdmin;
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
        final Object $exportTaskLimit = this.getExportTaskLimit();
        result = result * PRIME + ($exportTaskLimit == null ? 43 : $exportTaskLimit.hashCode());
        final Object $adminRegion = this.getAdminRegion();
        result = result * PRIME + ($adminRegion == null ? 43 : $adminRegion.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $wechatWorkId = this.getWechatWorkId();
        result = result * PRIME + ($wechatWorkId == null ? 43 : $wechatWorkId.hashCode());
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
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $adminRoleIds = this.getAdminRoleIds();
        result = result * PRIME + ($adminRoleIds == null ? 43 : $adminRoleIds.hashCode());
        final Object $branchIds = this.getBranchIds();
        result = result * PRIME + ($branchIds == null ? 43 : $branchIds.hashCode());
        final Object $identityList = this.getIdentityList();
        result = result * PRIME + ($identityList == null ? 43 : $identityList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyAdmin(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", wechatWorkId=" + this.getWechatWorkId() + ", isAdmin=" + this.getIsAdmin() + ", adminBranch=" + this.getAdminBranch() + ", receiveSms=" + this.getReceiveSms() + ", canMinaConsole=" + this.getCanMinaConsole() + ", exportTaskLimit=" + this.getExportTaskLimit() + ", adminRegion=" + this.getAdminRegion() + ", appKey=" + this.getAppKey() + ", keyGenTime=" + this.getKeyGenTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", password=" + this.getPassword() + ", adminRoleIds=" + this.getAdminRoleIds() + ", branchIds=" + this.getBranchIds() + ", identityList=" + this.getIdentityList() + ")";
    }
}
