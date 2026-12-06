package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_chamber_version`")
public class ZpChamberVersion implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 商会名称
     */
    @Column(name = "`sh_name`")
    private String shName;

    @Column(name = "`app_id`")
    private String appId;

    /**
     * 提交版本号
     */
    @Column(name = "`submit_version`")
    private String submitVersion;

    /**
     * 审核版本号
     */
    @Column(name = "`audit_version`")
    private String auditVersion;

    /**
     * 线上版本号
     */
    @Column(name = "`release_version`")
    private String releaseVersion;

    /**
     * 上一个线上版本号
     */
    @Column(name = "`last_release_version`")
    private String lastReleaseVersion;

    /**
     * 提审时间
     */
    @Column(name = "`submit_time`")
    private Date submitTime;

    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;

    @Column(name = "`release_time`")
    private Date releaseTime;

    /**
     * 审核状态,其中-1 审核失败，0 等待代码提交，1 审核中，2 审核通过，等待发布，3审核通过，并且已发布，4 审核已撤回
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;

    /**
     * 审核失败原由
     */
    @Column(name = "`audit_fail_reason`")
    private String auditFailReason;

    /**
     * 管理员备注
     */
    @Column(name = "`admin_note`")
    private String adminNote;

    /**
     * 线上二维码url
     */
    @Column(name = "`qrcode_url`")
    private String qrcodeUrl;

    /**
     * 体验版二维码url
     */
    @Column(name = "`test_qrcode_url`")
    private String testQrcodeUrl;

    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`create_user`")
    private String createUser;

    /**
     * 更改时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`update_user`")
    private String updateUser;

    /**
     * 版本类型: 0-自定义 1-商会 2-协会 3-校友会 4-研究会 5-学会
     */
    @Column(name = "`org_type`")
    private Integer orgType;

    /**
     * 自定义版本类型名称
     */
    @Column(name = "`org_name`")
    private String orgName;

    /**
     * 微信认证同步信息 JSON：syncedAt(ms)、annualReviewEndTime(秒)、basicInfo(微信 getAccountBasicInfo 完整主体) 等
     */
    @Column(name = "`wx_auth_info`")
    private String wxAuthInfo;

    /**
     * 小程序ICP备案信息JSON（来自微信getIcpEntranceInfo接口）
     */
    @Column(name = "`icp_info`")
    private String icpInfo;

    /**
     * 微信等平台异步进度类 ID 的 JSON（如名称审核 audit_id、代码审核 task_id），按 key 查询对应接口状态
     */
    @Column(name = "`wx_progress_refs`")
    private String wxProgressRefs;

    /**
     * 社团类型（来自zp_chamber表，非本表字段）
     */
    @Transient
    private Integer chamberType;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取商会名称
     *
     * @return sh_name - 商会名称
     */
    public String getShName() {
        return shName;
    }

    /**
     * 设置商会名称
     *
     * @param shName 商会名称
     */
    public void setShName(String shName) {
        this.shName = shName;
    }

    /**
     * @return app_id
     */
    public String getAppId() {
        return appId;
    }

    /**
     * @param appId
     */
    public void setAppId(String appId) {
        this.appId = appId;
    }

    /**
     * 获取提交版本号
     *
     * @return submit_version - 提交版本号
     */
    public String getSubmitVersion() {
        return submitVersion;
    }

    /**
     * 设置提交版本号
     *
     * @param submitVersion 提交版本号
     */
    public void setSubmitVersion(String submitVersion) {
        this.submitVersion = submitVersion;
    }

    /**
     * 获取审核版本号
     *
     * @return audit_version - 审核版本号
     */
    public String getAuditVersion() {
        return auditVersion;
    }

    /**
     * 设置审核版本号
     *
     * @param auditVersion 审核版本号
     */
    public void setAuditVersion(String auditVersion) {
        this.auditVersion = auditVersion;
    }

    /**
     * 获取线上版本号
     *
     * @return release_version - 线上版本号
     */
    public String getReleaseVersion() {
        return releaseVersion;
    }

    /**
     * 设置线上版本号
     *
     * @param releaseVersion 线上版本号
     */
    public void setReleaseVersion(String releaseVersion) {
        this.releaseVersion = releaseVersion;
    }

    /**
     * 获取上一个线上版本号
     *
     * @return last_release_version - 上一个线上版本号
     */
    public String getLastReleaseVersion() {
        return lastReleaseVersion;
    }

    /**
     * 设置上一个线上版本号
     *
     * @param lastReleaseVersion 上一个线上版本号
     */
    public void setLastReleaseVersion(String lastReleaseVersion) {
        this.lastReleaseVersion = lastReleaseVersion;
    }

    /**
     * 获取提审时间
     *
     * @return submit_time - 提审时间
     */
    public Date getSubmitTime() {
        return submitTime;
    }

    /**
     * 设置提审时间
     *
     * @param submitTime 提审时间
     */
    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    /**
     * 获取审核时间
     *
     * @return audit_time - 审核时间
     */
    public Date getAuditTime() {
        return auditTime;
    }

    /**
     * 设置审核时间
     *
     * @param auditTime 审核时间
     */
    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * @return release_time
     */
    public Date getReleaseTime() {
        return releaseTime;
    }

    /**
     * @param releaseTime
     */
    public void setReleaseTime(Date releaseTime) {
        this.releaseTime = releaseTime;
    }

    /**
     * 获取审核状态,其中-1 审核失败，0 等待代码提交，1 审核中，2 审核通过，等待发布，3审核通过，并且已发布，4 审核已撤回
     *
     * @return audit_status - 审核状态,其中-1 审核失败，0 等待代码提交，1 审核中，2 审核通过，等待发布，3审核通过，并且已发布，4 审核已撤回
     */
    public Integer getAuditStatus() {
        return auditStatus;
    }

    /**
     * 设置审核状态,其中-1 审核失败，0 等待代码提交，1 审核中，2 审核通过，等待发布，3审核通过，并且已发布，4 审核已撤回
     *
     * @param auditStatus 审核状态,其中-1 审核失败，0 等待代码提交，1 审核中，2 审核通过，等待发布，3审核通过，并且已发布，4 审核已撤回
     */
    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 获取审核失败原由
     *
     * @return audit_fail_reason - 审核失败原由
     */
    public String getAuditFailReason() {
        return auditFailReason;
    }

    /**
     * 设置审核失败原由
     *
     * @param auditFailReason 审核失败原由
     */
    public void setAuditFailReason(String auditFailReason) {
        this.auditFailReason = auditFailReason;
    }

    /**
     * 获取管理员备注
     *
     * @return 管理员备注
     */
    public String getAdminNote() {
        return adminNote;
    }

    /**
     * 设置管理员备注
     *
     * @param adminNote 管理员备注
     */
    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }

    /**
     * 获取线上二维码url
     *
     * @return qrcode_url - 线上二维码url
     */
    public String getQrcodeUrl() {
        return qrcodeUrl;
    }

    /**
     * 设置线上二维码url
     *
     * @param qrcodeUrl 线上二维码url
     */
    public void setQrcodeUrl(String qrcodeUrl) {
        this.qrcodeUrl = qrcodeUrl;
    }

    /**
     * 获取体验版二维码url
     *
     * @return test_qrcode_url - 体验版二维码url
     */
    public String getTestQrcodeUrl() {
        return testQrcodeUrl;
    }

    /**
     * 设置体验版二维码url
     *
     * @param testQrcodeUrl 体验版二维码url
     */
    public void setTestQrcodeUrl(String testQrcodeUrl) {
        this.testQrcodeUrl = testQrcodeUrl;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return create_user
     */
    public String getCreateUser() {
        return createUser;
    }

    /**
     * @param createUser
     */
    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    /**
     * 获取更改时间
     *
     * @return update_time - 更改时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更改时间
     *
     * @param updateTime 更改时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * @return update_user
     */
    public String getUpdateUser() {
        return updateUser;
    }

    /**
     * @param updateUser
     */
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Integer getOrgType() {
        return orgType;
    }

    public void setOrgType(Integer orgType) {
        this.orgType = orgType;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getWxAuthInfo() {
        return wxAuthInfo;
    }

    public void setWxAuthInfo(String wxAuthInfo) {
        this.wxAuthInfo = wxAuthInfo;
    }

    public String getIcpInfo() {
        return icpInfo;
    }

    public void setIcpInfo(String icpInfo) {
        this.icpInfo = icpInfo;
    }

    public String getWxProgressRefs() {
        return wxProgressRefs;
    }

    public void setWxProgressRefs(String wxProgressRefs) {
        this.wxProgressRefs = wxProgressRefs;
    }

    public Integer getChamberType() {
        return chamberType;
    }

    public void setChamberType(Integer chamberType) {
        this.chamberType = chamberType;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", shName=").append(shName);
        sb.append(", appId=").append(appId);
        sb.append(", submitVersion=").append(submitVersion);
        sb.append(", auditVersion=").append(auditVersion);
        sb.append(", releaseVersion=").append(releaseVersion);
        sb.append(", lastReleaseVersion=").append(lastReleaseVersion);
        sb.append(", submitTime=").append(submitTime);
        sb.append(", auditTime=").append(auditTime);
        sb.append(", releaseTime=").append(releaseTime);
        sb.append(", auditStatus=").append(auditStatus);
        sb.append(", auditFailReason=").append(auditFailReason);
        sb.append(", qrcodeUrl=").append(qrcodeUrl);
        sb.append(", testQrcodeUrl=").append(testQrcodeUrl);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
        sb.append(", orgType=").append(orgType);
        sb.append(", orgName=").append(orgName);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpChamberVersion other = (ZpChamberVersion) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getShName() == null ? other.getShName() == null : this.getShName().equals(other.getShName()))
                && (this.getAppId() == null ? other.getAppId() == null : this.getAppId().equals(other.getAppId()))
                && (this.getSubmitVersion() == null ? other.getSubmitVersion() == null : this.getSubmitVersion().equals(other.getSubmitVersion()))
                && (this.getAuditVersion() == null ? other.getAuditVersion() == null : this.getAuditVersion().equals(other.getAuditVersion()))
                && (this.getReleaseVersion() == null ? other.getReleaseVersion() == null : this.getReleaseVersion().equals(other.getReleaseVersion()))
                && (this.getLastReleaseVersion() == null ? other.getLastReleaseVersion() == null : this.getLastReleaseVersion().equals(other.getLastReleaseVersion()))
                && (this.getSubmitTime() == null ? other.getSubmitTime() == null : this.getSubmitTime().equals(other.getSubmitTime()))
                && (this.getAuditTime() == null ? other.getAuditTime() == null : this.getAuditTime().equals(other.getAuditTime()))
                && (this.getReleaseTime() == null ? other.getReleaseTime() == null : this.getReleaseTime().equals(other.getReleaseTime()))
                && (this.getAuditStatus() == null ? other.getAuditStatus() == null : this.getAuditStatus().equals(other.getAuditStatus()))
                && (this.getAuditFailReason() == null ? other.getAuditFailReason() == null : this.getAuditFailReason().equals(other.getAuditFailReason()))
                && (this.getQrcodeUrl() == null ? other.getQrcodeUrl() == null : this.getQrcodeUrl().equals(other.getQrcodeUrl()))
                && (this.getTestQrcodeUrl() == null ? other.getTestQrcodeUrl() == null : this.getTestQrcodeUrl().equals(other.getTestQrcodeUrl()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getShName() == null) ? 0 : getShName().hashCode());
        result = prime * result + ((getAppId() == null) ? 0 : getAppId().hashCode());
        result = prime * result + ((getSubmitVersion() == null) ? 0 : getSubmitVersion().hashCode());
        result = prime * result + ((getAuditVersion() == null) ? 0 : getAuditVersion().hashCode());
        result = prime * result + ((getReleaseVersion() == null) ? 0 : getReleaseVersion().hashCode());
        result = prime * result + ((getLastReleaseVersion() == null) ? 0 : getLastReleaseVersion().hashCode());
        result = prime * result + ((getSubmitTime() == null) ? 0 : getSubmitTime().hashCode());
        result = prime * result + ((getAuditTime() == null) ? 0 : getAuditTime().hashCode());
        result = prime * result + ((getReleaseTime() == null) ? 0 : getReleaseTime().hashCode());
        result = prime * result + ((getAuditStatus() == null) ? 0 : getAuditStatus().hashCode());
        result = prime * result + ((getAuditFailReason() == null) ? 0 : getAuditFailReason().hashCode());
        result = prime * result + ((getQrcodeUrl() == null) ? 0 : getQrcodeUrl().hashCode());
        result = prime * result + ((getTestQrcodeUrl() == null) ? 0 : getTestQrcodeUrl().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        return result;
    }
}