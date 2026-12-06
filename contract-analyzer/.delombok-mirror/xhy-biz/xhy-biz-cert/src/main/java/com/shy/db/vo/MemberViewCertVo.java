package com.shy.db.vo;

import java.util.Date;

/**
 * 会员视图「证书列表」行（Task 4132）。
 * <p>
 * 只下发卡片展示需要的列，不直出 {@code ZpMemberCert} 实体，也不查 id_card / mobile。
 * 日期文案由服务端算好（{@code awardTimeText} / {@code expireTimeText}），前端不再格式化。
 */
public class MemberViewCertVo {
    /**
     * 会员证书 id（全局 Long 序列化为字符串，避免 17 位 id 在 JS 丢精度）
     */
    private Long mcId;
    private Integer certId;
    private String certName;
    /**
     * 证书类型 1单位 2个人
     */
    private Integer certType;
    /**
     * 证书上的姓名快照（无账号、已调离人员会显示快照名）
     */
    private String username;
    private String certNo;
    private Date awardTime;
    private Date expireTime;
    /**
     * 发证日期文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    private String awardTimeText;
    /**
     * 有效期至文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    private String expireTimeText;
    /**
     * 证书首图（多图取第一张，空为 ""）
     */
    private String certImg;
    /**
     * 是否在线；false 时前端在证书名称前标灰「已下线」
     */
    private Boolean online;

    public MemberViewCertVo() {
    }

    /**
     * 会员证书 id（全局 Long 序列化为字符串，避免 17 位 id 在 JS 丢精度）
     */
    public Long getMcId() {
        return this.mcId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getCertName() {
        return this.certName;
    }

    /**
     * 证书类型 1单位 2个人
     */
    public Integer getCertType() {
        return this.certType;
    }

    /**
     * 证书上的姓名快照（无账号、已调离人员会显示快照名）
     */
    public String getUsername() {
        return this.username;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public Date getAwardTime() {
        return this.awardTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 发证日期文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    public String getAwardTimeText() {
        return this.awardTimeText;
    }

    /**
     * 有效期至文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    public String getExpireTimeText() {
        return this.expireTimeText;
    }

    /**
     * 证书首图（多图取第一张，空为 ""）
     */
    public String getCertImg() {
        return this.certImg;
    }

    /**
     * 是否在线；false 时前端在证书名称前标灰「已下线」
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 会员证书 id（全局 Long 序列化为字符串，避免 17 位 id 在 JS 丢精度）
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    /**
     * 证书类型 1单位 2个人
     */
    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    /**
     * 证书上的姓名快照（无账号、已调离人员会显示快照名）
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setAwardTime(final Date awardTime) {
        this.awardTime = awardTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 发证日期文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    public void setAwardTimeText(final String awardTimeText) {
        this.awardTimeText = awardTimeText;
    }

    /**
     * 有效期至文案：yyyy-MM-dd / 永久有效 / 至今 / —
     */
    public void setExpireTimeText(final String expireTimeText) {
        this.expireTimeText = expireTimeText;
    }

    /**
     * 证书首图（多图取第一张，空为 ""）
     */
    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    /**
     * 是否在线；false 时前端在证书名称前标灰「已下线」
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberViewCertVo)) return false;
        final MemberViewCertVo other = (MemberViewCertVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$awardTime = this.getAwardTime();
        final Object other$awardTime = other.getAwardTime();
        if (this$awardTime == null ? other$awardTime != null : !this$awardTime.equals(other$awardTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$awardTimeText = this.getAwardTimeText();
        final Object other$awardTimeText = other.getAwardTimeText();
        if (this$awardTimeText == null ? other$awardTimeText != null : !this$awardTimeText.equals(other$awardTimeText)) return false;
        final Object this$expireTimeText = this.getExpireTimeText();
        final Object other$expireTimeText = other.getExpireTimeText();
        if (this$expireTimeText == null ? other$expireTimeText != null : !this$expireTimeText.equals(other$expireTimeText)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberViewCertVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $awardTime = this.getAwardTime();
        result = result * PRIME + ($awardTime == null ? 43 : $awardTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $awardTimeText = this.getAwardTimeText();
        result = result * PRIME + ($awardTimeText == null ? 43 : $awardTimeText.hashCode());
        final Object $expireTimeText = this.getExpireTimeText();
        result = result * PRIME + ($expireTimeText == null ? 43 : $expireTimeText.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberViewCertVo(mcId=" + this.getMcId() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certType=" + this.getCertType() + ", username=" + this.getUsername() + ", certNo=" + this.getCertNo() + ", awardTime=" + this.getAwardTime() + ", expireTime=" + this.getExpireTime() + ", awardTimeText=" + this.getAwardTimeText() + ", expireTimeText=" + this.getExpireTimeText() + ", certImg=" + this.getCertImg() + ", online=" + this.getOnline() + ")";
    }
}
