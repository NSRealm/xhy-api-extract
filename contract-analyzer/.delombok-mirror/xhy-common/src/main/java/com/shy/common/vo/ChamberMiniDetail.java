package com.shy.common.vo;

/**
 * @author zs
 * @Description 商会基础信息Mini版本，不需要登录验证
 * @createTime 2025-07-16
 */
public class ChamberMiniDetail {
    /**
     * 商会名字
     */
    private String name;
    /**
     * 商会图片/logo
     */
    private String logo;
    /**
     * 公众号的APPID
     */
    private String wxsAppid;
    /**
     * 小程序二维码
     */
    private String wxacode;
    /**
     * 商会类型
     */
    private Integer chamberType;
    /**
     * 商会简称
     */
    private String shortName;
    /**
     * 商会宗旨
     */
    private String purpose;

    public ChamberMiniDetail() {
    }

    /**
     * 商会名字
     */
    public String getName() {
        return this.name;
    }

    /**
     * 商会图片/logo
     */
    public String getLogo() {
        return this.logo;
    }

    /**
     * 公众号的APPID
     */
    public String getWxsAppid() {
        return this.wxsAppid;
    }

    /**
     * 小程序二维码
     */
    public String getWxacode() {
        return this.wxacode;
    }

    /**
     * 商会类型
     */
    public Integer getChamberType() {
        return this.chamberType;
    }

    /**
     * 商会简称
     */
    public String getShortName() {
        return this.shortName;
    }

    /**
     * 商会宗旨
     */
    public String getPurpose() {
        return this.purpose;
    }

    /**
     * 商会名字
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 商会图片/logo
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    /**
     * 公众号的APPID
     */
    public void setWxsAppid(final String wxsAppid) {
        this.wxsAppid = wxsAppid;
    }

    /**
     * 小程序二维码
     */
    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    /**
     * 商会类型
     */
    public void setChamberType(final Integer chamberType) {
        this.chamberType = chamberType;
    }

    /**
     * 商会简称
     */
    public void setShortName(final String shortName) {
        this.shortName = shortName;
    }

    /**
     * 商会宗旨
     */
    public void setPurpose(final String purpose) {
        this.purpose = purpose;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberMiniDetail)) return false;
        final ChamberMiniDetail other = (ChamberMiniDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$chamberType = this.getChamberType();
        final Object other$chamberType = other.getChamberType();
        if (this$chamberType == null ? other$chamberType != null : !this$chamberType.equals(other$chamberType)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$wxsAppid = this.getWxsAppid();
        final Object other$wxsAppid = other.getWxsAppid();
        if (this$wxsAppid == null ? other$wxsAppid != null : !this$wxsAppid.equals(other$wxsAppid)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$shortName = this.getShortName();
        final Object other$shortName = other.getShortName();
        if (this$shortName == null ? other$shortName != null : !this$shortName.equals(other$shortName)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberMiniDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $chamberType = this.getChamberType();
        result = result * PRIME + ($chamberType == null ? 43 : $chamberType.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $wxsAppid = this.getWxsAppid();
        result = result * PRIME + ($wxsAppid == null ? 43 : $wxsAppid.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $shortName = this.getShortName();
        result = result * PRIME + ($shortName == null ? 43 : $shortName.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberMiniDetail(name=" + this.getName() + ", logo=" + this.getLogo() + ", wxsAppid=" + this.getWxsAppid() + ", wxacode=" + this.getWxacode() + ", chamberType=" + this.getChamberType() + ", shortName=" + this.getShortName() + ", purpose=" + this.getPurpose() + ")";
    }
}
