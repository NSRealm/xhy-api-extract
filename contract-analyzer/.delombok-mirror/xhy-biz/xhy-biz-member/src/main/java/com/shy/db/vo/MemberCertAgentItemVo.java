package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体证书列表中的一本证书（字段与小程序「我的证书」列表项对齐）。
 * <p>
 * 只带展示所需字段，身份证、表单答案等敏感/大字段不返回。
 */
public class MemberCertAgentItemVo {
    @Schema(description = "会员证书id（zp_member_cert.id），跳证书详情页要带它")
    private Long memberCertId;
    @Schema(description = "所属证书模板类型：1=企业证书（企业资质 tab） 2=人员证书")
    private Integer certType;
    @Schema(description = "证书名称（证书模板名），可能为空，调用方兜底")
    private String certName;
    @Schema(description = "持有人名称（企业证书为单位名）")
    private String username;
    @Schema(description = "证书编号")
    private String certNo;
    @Schema(description = "证书图片地址（多张时取第一张）")
    private String certImg;
    @Schema(description = "颁发时间（yyyy-MM-dd），可能为空")
    private String awardTime;
    @Schema(description = "有效期至（yyyy-MM-dd），可能为空")
    private String expireTime;
    @Schema(description = "有效期状态：1=正常 2=预警（30 天内到期） 3=已过期；无有效期时为 null（与小程序同口径）")
    private Integer state;
    @Schema(description = "流程状态文案：审核中/退回重填；无进行中流程时为空")
    private String auditNode;
    @Schema(description = "审核状态：0=审核中 1=已通过 -1=已退回；与小程序证书详情口径一致")
    private Integer auditStatus;
    @Schema(description = "是否当前会籍的会员证书（证书 id = xhy_member.mc_id）")
    private Boolean memberCert = false;

    public MemberCertAgentItemVo() {
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public String getCertName() {
        return this.certName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public String getCertImg() {
        return this.certImg;
    }

    public String getAwardTime() {
        return this.awardTime;
    }

    public String getExpireTime() {
        return this.expireTime;
    }

    public Integer getState() {
        return this.state;
    }

    public String getAuditNode() {
        return this.auditNode;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Boolean getMemberCert() {
        return this.memberCert;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    public void setAwardTime(final String awardTime) {
        this.awardTime = awardTime;
    }

    public void setExpireTime(final String expireTime) {
        this.expireTime = expireTime;
    }

    public void setState(final Integer state) {
        this.state = state;
    }

    public void setAuditNode(final String auditNode) {
        this.auditNode = auditNode;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setMemberCert(final Boolean memberCert) {
        this.memberCert = memberCert;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertAgentItemVo)) return false;
        final MemberCertAgentItemVo other = (MemberCertAgentItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$state = this.getState();
        final Object other$state = other.getState();
        if (this$state == null ? other$state != null : !this$state.equals(other$state)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$memberCert = this.getMemberCert();
        final Object other$memberCert = other.getMemberCert();
        if (this$memberCert == null ? other$memberCert != null : !this$memberCert.equals(other$memberCert)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        final Object this$awardTime = this.getAwardTime();
        final Object other$awardTime = other.getAwardTime();
        if (this$awardTime == null ? other$awardTime != null : !this$awardTime.equals(other$awardTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$auditNode = this.getAuditNode();
        final Object other$auditNode = other.getAuditNode();
        if (this$auditNode == null ? other$auditNode != null : !this$auditNode.equals(other$auditNode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertAgentItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $state = this.getState();
        result = result * PRIME + ($state == null ? 43 : $state.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $memberCert = this.getMemberCert();
        result = result * PRIME + ($memberCert == null ? 43 : $memberCert.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        final Object $awardTime = this.getAwardTime();
        result = result * PRIME + ($awardTime == null ? 43 : $awardTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $auditNode = this.getAuditNode();
        result = result * PRIME + ($auditNode == null ? 43 : $auditNode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertAgentItemVo(memberCertId=" + this.getMemberCertId() + ", certType=" + this.getCertType() + ", certName=" + this.getCertName() + ", username=" + this.getUsername() + ", certNo=" + this.getCertNo() + ", certImg=" + this.getCertImg() + ", awardTime=" + this.getAwardTime() + ", expireTime=" + this.getExpireTime() + ", state=" + this.getState() + ", auditNode=" + this.getAuditNode() + ", auditStatus=" + this.getAuditStatus() + ", memberCert=" + this.getMemberCert() + ")";
    }
}
