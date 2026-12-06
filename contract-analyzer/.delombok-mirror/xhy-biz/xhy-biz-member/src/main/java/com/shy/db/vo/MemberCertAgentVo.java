package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体会员证书视图：只答**当前登录身份**那张会籍的会员证书（口径与小程序「我的证书」一致）。
 * <p>
 * 两种"看不到证书"的情形要能区分（禅道 bug 8085）：
 * <ul>
 *   <li>{@code hasCert=false} 且 {@code blockedByOweFee=false} → **确实没有**证书；</li>
 *   <li>{@code hasCert=false} 且 {@code blockedByOweFee=true} → **有证书，但欠费（会费到期）被组织配置挡住**，
 *       应引导用户去缴纳会费，而不是说"暂无证书"。</li>
 * </ul>
 */
public class MemberCertAgentVo {
    @Schema(description = "是否有可展示的有效会员证书（欠费被挡住时为 false，见 blockedByOweFee）")
    private Boolean hasCert = false;
    @Schema(description = "有证书但被『欠费不展示证书』挡住（会费未缴清）：true 时应引导用户去缴纳会费，不要说『暂无证书』")
    private Boolean blockedByOweFee = false;
    @Schema(description = "会员证书id（zp_member_cert.id，等于 xhy_member.mc_id）——供卡片跳「证书详情」页传参，页面无此参数会白屏")
    private Long certId;
    @Schema(description = "会员证书名称（证书模板名）；取不到时为空，由调用方兜底文案")
    private String certName;
    @Schema(description = "证书编号")
    private String certNo;
    @Schema(description = "颁发时间（yyyy-MM-dd）")
    private String awardTime;
    @Schema(description = "有效期至（yyyy-MM-dd）")
    private String expireTime;
    @Schema(description = "证书图片地址")
    private String certImg;

    public MemberCertAgentVo() {
    }

    public Boolean getHasCert() {
        return this.hasCert;
    }

    public Boolean getBlockedByOweFee() {
        return this.blockedByOweFee;
    }

    public Long getCertId() {
        return this.certId;
    }

    public String getCertName() {
        return this.certName;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public String getAwardTime() {
        return this.awardTime;
    }

    public String getExpireTime() {
        return this.expireTime;
    }

    public String getCertImg() {
        return this.certImg;
    }

    public void setHasCert(final Boolean hasCert) {
        this.hasCert = hasCert;
    }

    public void setBlockedByOweFee(final Boolean blockedByOweFee) {
        this.blockedByOweFee = blockedByOweFee;
    }

    public void setCertId(final Long certId) {
        this.certId = certId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setAwardTime(final String awardTime) {
        this.awardTime = awardTime;
    }

    public void setExpireTime(final String expireTime) {
        this.expireTime = expireTime;
    }

    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertAgentVo)) return false;
        final MemberCertAgentVo other = (MemberCertAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasCert = this.getHasCert();
        final Object other$hasCert = other.getHasCert();
        if (this$hasCert == null ? other$hasCert != null : !this$hasCert.equals(other$hasCert)) return false;
        final Object this$blockedByOweFee = this.getBlockedByOweFee();
        final Object other$blockedByOweFee = other.getBlockedByOweFee();
        if (this$blockedByOweFee == null ? other$blockedByOweFee != null : !this$blockedByOweFee.equals(other$blockedByOweFee)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$awardTime = this.getAwardTime();
        final Object other$awardTime = other.getAwardTime();
        if (this$awardTime == null ? other$awardTime != null : !this$awardTime.equals(other$awardTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasCert = this.getHasCert();
        result = result * PRIME + ($hasCert == null ? 43 : $hasCert.hashCode());
        final Object $blockedByOweFee = this.getBlockedByOweFee();
        result = result * PRIME + ($blockedByOweFee == null ? 43 : $blockedByOweFee.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $awardTime = this.getAwardTime();
        result = result * PRIME + ($awardTime == null ? 43 : $awardTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertAgentVo(hasCert=" + this.getHasCert() + ", blockedByOweFee=" + this.getBlockedByOweFee() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certNo=" + this.getCertNo() + ", awardTime=" + this.getAwardTime() + ", expireTime=" + this.getExpireTime() + ", certImg=" + this.getCertImg() + ")";
    }
}
