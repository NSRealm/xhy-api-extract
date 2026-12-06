package com.shy.db.entity;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

@Table(name = "`xhy_change_apply`")
public class XhyChangeApply implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 修改前的信息
     */
    @JsonIgnore
    @Column(name = "`before_info`")
    private String beforeInfo;
    /**
     * 修改后的信息
     */
    @JsonIgnore
    @Column(name = "`after_info`")
    private String afterInfo;
    /**
     * 申请人的ID
     */
    @Column(name = "`apply_user_id`")
    private Long applyUserId;
    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    @Column(name = "`change_type`")
    private Integer changeType;
    @Column(name = "`attach_url`")
    private String attachUrl;
    /**
     * 申请表扫描件（会员等级变更，非必填；多文件逗号分隔）
     */
    @Column(name = "`apply_scan_resource`")
    private String applyScanResource;
    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 审核备注
     */
    @Column(name = "`audit_remark`")
    private String auditRemark;
    /**
     * 关联流程id
     */
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 关联支付订单主键：zp_pay_notify.id（仅会员等级变更等产生缴费单时写入；无单为空）
     */
    @Column(name = "`py_id`")
    private Integer pyId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    @Schema(description = "修改前信息 用于前端展示")
    private Object beforeInfoData;
    @Transient
    @Schema(description = "修改后信息 用于前端展示")
    private Object afterInfoData;
    private static final long serialVersionUID = 1L;

    @JsonIgnore
    public Map<String, String> getBeforeInfoMap() {
        Map<String, String> beforeInfoMap = JSONUtil.toBean(this.getBeforeInfo(), new TypeReference<Map<String, String>>() {
        }, true);
        return beforeInfoMap == null ? Collections.emptyMap() : beforeInfoMap;
    }

    @JsonIgnore
    public Map<String, String> getAfterInfoMap() {
        Map<String, String> afterInfoMap = JSONUtil.toBean(this.getAfterInfo(), new TypeReference<Map<String, String>>() {
        }, true);
        return afterInfoMap == null ? Collections.emptyMap() : afterInfoMap;
    }

    public XhyChangeApply() {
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

    /**
     * 修改前的信息
     */
    public String getBeforeInfo() {
        return this.beforeInfo;
    }

    /**
     * 修改后的信息
     */
    public String getAfterInfo() {
        return this.afterInfo;
    }

    /**
     * 申请人的ID
     */
    public Long getApplyUserId() {
        return this.applyUserId;
    }

    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    public Integer getChangeType() {
        return this.changeType;
    }

    public String getAttachUrl() {
        return this.attachUrl;
    }

    /**
     * 申请表扫描件（会员等级变更，非必填；多文件逗号分隔）
     */
    public String getApplyScanResource() {
        return this.applyScanResource;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消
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

    /**
     * 关联流程id
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 关联支付订单主键：zp_pay_notify.id（仅会员等级变更等产生缴费单时写入；无单为空）
     */
    public Integer getPyId() {
        return this.pyId;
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

    public Object getBeforeInfoData() {
        return this.beforeInfoData;
    }

    public Object getAfterInfoData() {
        return this.afterInfoData;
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

    /**
     * 修改前的信息
     */
    @JsonIgnore
    public void setBeforeInfo(final String beforeInfo) {
        this.beforeInfo = beforeInfo;
    }

    /**
     * 修改后的信息
     */
    @JsonIgnore
    public void setAfterInfo(final String afterInfo) {
        this.afterInfo = afterInfo;
    }

    /**
     * 申请人的ID
     */
    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    /**
     * 修改类型：1 变更负责人 2 变更分支机构
     */
    public void setChangeType(final Integer changeType) {
        this.changeType = changeType;
    }

    public void setAttachUrl(final String attachUrl) {
        this.attachUrl = attachUrl;
    }

    /**
     * 申请表扫描件（会员等级变更，非必填；多文件逗号分隔）
     */
    public void setApplyScanResource(final String applyScanResource) {
        this.applyScanResource = applyScanResource;
    }

    /**
     * 审核状态：0 待审核 1 审核通过 -1 驳回 -2 用户主动取消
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

    /**
     * 关联流程id
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 关联支付订单主键：zp_pay_notify.id（仅会员等级变更等产生缴费单时写入；无单为空）
     */
    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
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

    public void setBeforeInfoData(final Object beforeInfoData) {
        this.beforeInfoData = beforeInfoData;
    }

    public void setAfterInfoData(final Object afterInfoData) {
        this.afterInfoData = afterInfoData;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyChangeApply)) return false;
        final XhyChangeApply other = (XhyChangeApply) o;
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
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$beforeInfo = this.getBeforeInfo();
        final Object other$beforeInfo = other.getBeforeInfo();
        if (this$beforeInfo == null ? other$beforeInfo != null : !this$beforeInfo.equals(other$beforeInfo)) return false;
        final Object this$afterInfo = this.getAfterInfo();
        final Object other$afterInfo = other.getAfterInfo();
        if (this$afterInfo == null ? other$afterInfo != null : !this$afterInfo.equals(other$afterInfo)) return false;
        final Object this$attachUrl = this.getAttachUrl();
        final Object other$attachUrl = other.getAttachUrl();
        if (this$attachUrl == null ? other$attachUrl != null : !this$attachUrl.equals(other$attachUrl)) return false;
        final Object this$applyScanResource = this.getApplyScanResource();
        final Object other$applyScanResource = other.getApplyScanResource();
        if (this$applyScanResource == null ? other$applyScanResource != null : !this$applyScanResource.equals(other$applyScanResource)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$beforeInfoData = this.getBeforeInfoData();
        final Object other$beforeInfoData = other.getBeforeInfoData();
        if (this$beforeInfoData == null ? other$beforeInfoData != null : !this$beforeInfoData.equals(other$beforeInfoData)) return false;
        final Object this$afterInfoData = this.getAfterInfoData();
        final Object other$afterInfoData = other.getAfterInfoData();
        if (this$afterInfoData == null ? other$afterInfoData != null : !this$afterInfoData.equals(other$afterInfoData)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyChangeApply;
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
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $beforeInfo = this.getBeforeInfo();
        result = result * PRIME + ($beforeInfo == null ? 43 : $beforeInfo.hashCode());
        final Object $afterInfo = this.getAfterInfo();
        result = result * PRIME + ($afterInfo == null ? 43 : $afterInfo.hashCode());
        final Object $attachUrl = this.getAttachUrl();
        result = result * PRIME + ($attachUrl == null ? 43 : $attachUrl.hashCode());
        final Object $applyScanResource = this.getApplyScanResource();
        result = result * PRIME + ($applyScanResource == null ? 43 : $applyScanResource.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $beforeInfoData = this.getBeforeInfoData();
        result = result * PRIME + ($beforeInfoData == null ? 43 : $beforeInfoData.hashCode());
        final Object $afterInfoData = this.getAfterInfoData();
        result = result * PRIME + ($afterInfoData == null ? 43 : $afterInfoData.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyChangeApply(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", beforeInfo=" + this.getBeforeInfo() + ", afterInfo=" + this.getAfterInfo() + ", applyUserId=" + this.getApplyUserId() + ", changeType=" + this.getChangeType() + ", attachUrl=" + this.getAttachUrl() + ", applyScanResource=" + this.getApplyScanResource() + ", auditStatus=" + this.getAuditStatus() + ", auditRemark=" + this.getAuditRemark() + ", processId=" + this.getProcessId() + ", pyId=" + this.getPyId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", beforeInfoData=" + this.getBeforeInfoData() + ", afterInfoData=" + this.getAfterInfoData() + ")";
    }
}
