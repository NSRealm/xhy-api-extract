package com.shy.db.vo;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ChangeApplyVo {
    private Integer id;
    private Integer shId;
    private Long memberId;
    private String companyName;
    private String attachUrl;
    private Map<String, String> beforeInfo = new HashMap<>();
    private Map<String, String> afterInfo = new HashMap<>();
    /**
     * 申请人的ID
     */
    private Long applyUserId;
    private String applyUserName;
    private String applyMobile;
    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    private Integer changeType;
    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回
     */
    private Integer auditStatus;
    /**
     * 审核备注
     */
    private String auditRemark;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;

    public ChangeApplyVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getAttachUrl() {
        return this.attachUrl;
    }

    public Map<String, String> getBeforeInfo() {
        return this.beforeInfo;
    }

    public Map<String, String> getAfterInfo() {
        return this.afterInfo;
    }

    /**
     * 申请人的ID
     */
    public Long getApplyUserId() {
        return this.applyUserId;
    }

    public String getApplyUserName() {
        return this.applyUserName;
    }

    public String getApplyMobile() {
        return this.applyMobile;
    }

    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    public Integer getChangeType() {
        return this.changeType;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核备注
     */
    public String getAuditRemark() {
        return this.auditRemark;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setAttachUrl(final String attachUrl) {
        this.attachUrl = attachUrl;
    }

    public void setBeforeInfo(final Map<String, String> beforeInfo) {
        this.beforeInfo = beforeInfo;
    }

    public void setAfterInfo(final Map<String, String> afterInfo) {
        this.afterInfo = afterInfo;
    }

    /**
     * 申请人的ID
     */
    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public void setApplyMobile(final String applyMobile) {
        this.applyMobile = applyMobile;
    }

    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    public void setChangeType(final Integer changeType) {
        this.changeType = changeType;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核备注
     */
    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChangeApplyVo)) return false;
        final ChangeApplyVo other = (ChangeApplyVo) o;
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
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$changeType = this.getChangeType();
        final Object other$changeType = other.getChangeType();
        if (this$changeType == null ? other$changeType != null : !this$changeType.equals(other$changeType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$attachUrl = this.getAttachUrl();
        final Object other$attachUrl = other.getAttachUrl();
        if (this$attachUrl == null ? other$attachUrl != null : !this$attachUrl.equals(other$attachUrl)) return false;
        final Object this$beforeInfo = this.getBeforeInfo();
        final Object other$beforeInfo = other.getBeforeInfo();
        if (this$beforeInfo == null ? other$beforeInfo != null : !this$beforeInfo.equals(other$beforeInfo)) return false;
        final Object this$afterInfo = this.getAfterInfo();
        final Object other$afterInfo = other.getAfterInfo();
        if (this$afterInfo == null ? other$afterInfo != null : !this$afterInfo.equals(other$afterInfo)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyMobile = this.getApplyMobile();
        final Object other$applyMobile = other.getApplyMobile();
        if (this$applyMobile == null ? other$applyMobile != null : !this$applyMobile.equals(other$applyMobile)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChangeApplyVo;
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
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $changeType = this.getChangeType();
        result = result * PRIME + ($changeType == null ? 43 : $changeType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $attachUrl = this.getAttachUrl();
        result = result * PRIME + ($attachUrl == null ? 43 : $attachUrl.hashCode());
        final Object $beforeInfo = this.getBeforeInfo();
        result = result * PRIME + ($beforeInfo == null ? 43 : $beforeInfo.hashCode());
        final Object $afterInfo = this.getAfterInfo();
        result = result * PRIME + ($afterInfo == null ? 43 : $afterInfo.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyMobile = this.getApplyMobile();
        result = result * PRIME + ($applyMobile == null ? 43 : $applyMobile.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChangeApplyVo(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", companyName=" + this.getCompanyName() + ", attachUrl=" + this.getAttachUrl() + ", beforeInfo=" + this.getBeforeInfo() + ", afterInfo=" + this.getAfterInfo() + ", applyUserId=" + this.getApplyUserId() + ", applyUserName=" + this.getApplyUserName() + ", applyMobile=" + this.getApplyMobile() + ", changeType=" + this.getChangeType() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
