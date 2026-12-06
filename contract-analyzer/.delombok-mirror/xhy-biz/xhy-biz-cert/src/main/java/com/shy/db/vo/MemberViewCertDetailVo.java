package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 会员视图「证书列表」只读详情（Task 4132）。
 * <p>
 * 只读查看用：不回传编辑态数据（formAnswers / processUserBo / certAudit / 学时明细等）。
 */
public class MemberViewCertDetailVo {
    private Long mcId;
    private Integer certId;
    private String certName;
    /**
     * 证书首图（多图取第一张，空为 ""）
     */
    private String certImg;
    /**
     * 详情展示字段：按模板「详情设置」裁剪、按「列表字段」的 needCover 打码后的结果
     */
    private List<MemberViewCertFieldVo> displayFields = new ArrayList<>();

    public MemberViewCertDetailVo() {
    }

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
     * 证书首图（多图取第一张，空为 ""）
     */
    public String getCertImg() {
        return this.certImg;
    }

    /**
     * 详情展示字段：按模板「详情设置」裁剪、按「列表字段」的 needCover 打码后的结果
     */
    public List<MemberViewCertFieldVo> getDisplayFields() {
        return this.displayFields;
    }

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
     * 证书首图（多图取第一张，空为 ""）
     */
    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    /**
     * 详情展示字段：按模板「详情设置」裁剪、按「列表字段」的 needCover 打码后的结果
     */
    public void setDisplayFields(final List<MemberViewCertFieldVo> displayFields) {
        this.displayFields = displayFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberViewCertDetailVo)) return false;
        final MemberViewCertDetailVo other = (MemberViewCertDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        final Object this$displayFields = this.getDisplayFields();
        final Object other$displayFields = other.getDisplayFields();
        if (this$displayFields == null ? other$displayFields != null : !this$displayFields.equals(other$displayFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberViewCertDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        final Object $displayFields = this.getDisplayFields();
        result = result * PRIME + ($displayFields == null ? 43 : $displayFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberViewCertDetailVo(mcId=" + this.getMcId() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certImg=" + this.getCertImg() + ", displayFields=" + this.getDisplayFields() + ")";
    }
}
