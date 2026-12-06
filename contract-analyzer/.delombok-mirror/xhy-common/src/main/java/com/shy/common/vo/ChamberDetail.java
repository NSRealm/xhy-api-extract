package com.shy.common.vo;

/**
 * @author lxl
 * @Description
 * @createTime 2024年03月22日 11:42:00
 */
public class ChamberDetail {
    private String minaCopyright;
    private String address;
    private Boolean supportOverseasUser;
    private String wxSkin;
    private Byte iconShape;
    private String name;
    private String shortName;
    private Integer haveBranch;
    private String logo;
    private String defaultArea;
    private String wxacode;
    private String memberApplyTips;
    private Integer chamberType;
    private String commentType;
    private String purpose;

    public ChamberDetail() {
    }

    public String getMinaCopyright() {
        return this.minaCopyright;
    }

    public String getAddress() {
        return this.address;
    }

    public Boolean getSupportOverseasUser() {
        return this.supportOverseasUser;
    }

    public String getWxSkin() {
        return this.wxSkin;
    }

    public Byte getIconShape() {
        return this.iconShape;
    }

    public String getName() {
        return this.name;
    }

    public String getShortName() {
        return this.shortName;
    }

    public Integer getHaveBranch() {
        return this.haveBranch;
    }

    public String getLogo() {
        return this.logo;
    }

    public String getDefaultArea() {
        return this.defaultArea;
    }

    public String getWxacode() {
        return this.wxacode;
    }

    public String getMemberApplyTips() {
        return this.memberApplyTips;
    }

    public Integer getChamberType() {
        return this.chamberType;
    }

    public String getCommentType() {
        return this.commentType;
    }

    public String getPurpose() {
        return this.purpose;
    }

    public void setMinaCopyright(final String minaCopyright) {
        this.minaCopyright = minaCopyright;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setSupportOverseasUser(final Boolean supportOverseasUser) {
        this.supportOverseasUser = supportOverseasUser;
    }

    public void setWxSkin(final String wxSkin) {
        this.wxSkin = wxSkin;
    }

    public void setIconShape(final Byte iconShape) {
        this.iconShape = iconShape;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setShortName(final String shortName) {
        this.shortName = shortName;
    }

    public void setHaveBranch(final Integer haveBranch) {
        this.haveBranch = haveBranch;
    }

    public void setLogo(final String logo) {
        this.logo = logo;
    }

    public void setDefaultArea(final String defaultArea) {
        this.defaultArea = defaultArea;
    }

    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    public void setMemberApplyTips(final String memberApplyTips) {
        this.memberApplyTips = memberApplyTips;
    }

    public void setChamberType(final Integer chamberType) {
        this.chamberType = chamberType;
    }

    public void setCommentType(final String commentType) {
        this.commentType = commentType;
    }

    public void setPurpose(final String purpose) {
        this.purpose = purpose;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberDetail)) return false;
        final ChamberDetail other = (ChamberDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$supportOverseasUser = this.getSupportOverseasUser();
        final Object other$supportOverseasUser = other.getSupportOverseasUser();
        if (this$supportOverseasUser == null ? other$supportOverseasUser != null : !this$supportOverseasUser.equals(other$supportOverseasUser)) return false;
        final Object this$iconShape = this.getIconShape();
        final Object other$iconShape = other.getIconShape();
        if (this$iconShape == null ? other$iconShape != null : !this$iconShape.equals(other$iconShape)) return false;
        final Object this$haveBranch = this.getHaveBranch();
        final Object other$haveBranch = other.getHaveBranch();
        if (this$haveBranch == null ? other$haveBranch != null : !this$haveBranch.equals(other$haveBranch)) return false;
        final Object this$chamberType = this.getChamberType();
        final Object other$chamberType = other.getChamberType();
        if (this$chamberType == null ? other$chamberType != null : !this$chamberType.equals(other$chamberType)) return false;
        final Object this$minaCopyright = this.getMinaCopyright();
        final Object other$minaCopyright = other.getMinaCopyright();
        if (this$minaCopyright == null ? other$minaCopyright != null : !this$minaCopyright.equals(other$minaCopyright)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$wxSkin = this.getWxSkin();
        final Object other$wxSkin = other.getWxSkin();
        if (this$wxSkin == null ? other$wxSkin != null : !this$wxSkin.equals(other$wxSkin)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$shortName = this.getShortName();
        final Object other$shortName = other.getShortName();
        if (this$shortName == null ? other$shortName != null : !this$shortName.equals(other$shortName)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$defaultArea = this.getDefaultArea();
        final Object other$defaultArea = other.getDefaultArea();
        if (this$defaultArea == null ? other$defaultArea != null : !this$defaultArea.equals(other$defaultArea)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$memberApplyTips = this.getMemberApplyTips();
        final Object other$memberApplyTips = other.getMemberApplyTips();
        if (this$memberApplyTips == null ? other$memberApplyTips != null : !this$memberApplyTips.equals(other$memberApplyTips)) return false;
        final Object this$commentType = this.getCommentType();
        final Object other$commentType = other.getCommentType();
        if (this$commentType == null ? other$commentType != null : !this$commentType.equals(other$commentType)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $supportOverseasUser = this.getSupportOverseasUser();
        result = result * PRIME + ($supportOverseasUser == null ? 43 : $supportOverseasUser.hashCode());
        final Object $iconShape = this.getIconShape();
        result = result * PRIME + ($iconShape == null ? 43 : $iconShape.hashCode());
        final Object $haveBranch = this.getHaveBranch();
        result = result * PRIME + ($haveBranch == null ? 43 : $haveBranch.hashCode());
        final Object $chamberType = this.getChamberType();
        result = result * PRIME + ($chamberType == null ? 43 : $chamberType.hashCode());
        final Object $minaCopyright = this.getMinaCopyright();
        result = result * PRIME + ($minaCopyright == null ? 43 : $minaCopyright.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $wxSkin = this.getWxSkin();
        result = result * PRIME + ($wxSkin == null ? 43 : $wxSkin.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $shortName = this.getShortName();
        result = result * PRIME + ($shortName == null ? 43 : $shortName.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $defaultArea = this.getDefaultArea();
        result = result * PRIME + ($defaultArea == null ? 43 : $defaultArea.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $memberApplyTips = this.getMemberApplyTips();
        result = result * PRIME + ($memberApplyTips == null ? 43 : $memberApplyTips.hashCode());
        final Object $commentType = this.getCommentType();
        result = result * PRIME + ($commentType == null ? 43 : $commentType.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberDetail(minaCopyright=" + this.getMinaCopyright() + ", address=" + this.getAddress() + ", supportOverseasUser=" + this.getSupportOverseasUser() + ", wxSkin=" + this.getWxSkin() + ", iconShape=" + this.getIconShape() + ", name=" + this.getName() + ", shortName=" + this.getShortName() + ", haveBranch=" + this.getHaveBranch() + ", logo=" + this.getLogo() + ", defaultArea=" + this.getDefaultArea() + ", wxacode=" + this.getWxacode() + ", memberApplyTips=" + this.getMemberApplyTips() + ", chamberType=" + this.getChamberType() + ", commentType=" + this.getCommentType() + ", purpose=" + this.getPurpose() + ")";
    }
}
