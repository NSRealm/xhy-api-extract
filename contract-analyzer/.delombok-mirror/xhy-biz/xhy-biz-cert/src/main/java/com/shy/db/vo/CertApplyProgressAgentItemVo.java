package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体「证书申请进度」列表项：一条尚未颁发的证书申请（审核中或已退回）。
 * <p>
 * 只暴露回答进度与跳转所需字段；初审人、表单答案等内部信息不返回。
 */
public class CertApplyProgressAgentItemVo {
    @Schema(description = "会员证书记录 id（zp_member_cert.id，重新提交/查看详情要带）")
    private Long memberCertId;
    @Schema(description = "证书模板 id")
    private Integer certId;
    @Schema(description = "证书名称")
    private String certName;
    @Schema(description = "证书类型：1 企业证书，2 人员证书")
    private Integer certType;
    @Schema(description = "审核状态：0=审核中 -1=已退回")
    private Integer auditStatus;
    @Schema(description = "当前审核节点名称（审核中时有值；无进行中流程时为空）")
    private String auditNode;
    @Schema(description = "退回原因（已退回时有值）")
    private String rejectRemark;
    @Schema(description = "最近一次变更/申请记录 id（重新提交要带）")
    private Long changeId;
    @Schema(description = "申请提交时间（yyyy-MM-dd HH:mm）")
    private String createTime;

    public CertApplyProgressAgentItemVo() {
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getCertName() {
        return this.certName;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditNode() {
        return this.auditNode;
    }

    public String getRejectRemark() {
        return this.rejectRemark;
    }

    public Long getChangeId() {
        return this.changeId;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditNode(final String auditNode) {
        this.auditNode = auditNode;
    }

    public void setRejectRemark(final String rejectRemark) {
        this.rejectRemark = rejectRemark;
    }

    public void setChangeId(final Long changeId) {
        this.changeId = changeId;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertApplyProgressAgentItemVo)) return false;
        final CertApplyProgressAgentItemVo other = (CertApplyProgressAgentItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$changeId = this.getChangeId();
        final Object other$changeId = other.getChangeId();
        if (this$changeId == null ? other$changeId != null : !this$changeId.equals(other$changeId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$auditNode = this.getAuditNode();
        final Object other$auditNode = other.getAuditNode();
        if (this$auditNode == null ? other$auditNode != null : !this$auditNode.equals(other$auditNode)) return false;
        final Object this$rejectRemark = this.getRejectRemark();
        final Object other$rejectRemark = other.getRejectRemark();
        if (this$rejectRemark == null ? other$rejectRemark != null : !this$rejectRemark.equals(other$rejectRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertApplyProgressAgentItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $changeId = this.getChangeId();
        result = result * PRIME + ($changeId == null ? 43 : $changeId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $auditNode = this.getAuditNode();
        result = result * PRIME + ($auditNode == null ? 43 : $auditNode.hashCode());
        final Object $rejectRemark = this.getRejectRemark();
        result = result * PRIME + ($rejectRemark == null ? 43 : $rejectRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertApplyProgressAgentItemVo(memberCertId=" + this.getMemberCertId() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certType=" + this.getCertType() + ", auditStatus=" + this.getAuditStatus() + ", auditNode=" + this.getAuditNode() + ", rejectRemark=" + this.getRejectRemark() + ", changeId=" + this.getChangeId() + ", createTime=" + this.getCreateTime() + ")";
    }
}
