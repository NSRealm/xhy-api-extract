package com.shy.db.vo;

/**
 * 爱签印章列表项（接口 5）。印章数据**不落本地库**，每次实时查爱签。
 */
public class AsignSealVo {
    private String asignSealId;
    private String sealName;
    /**
     * 印章图片地址（爱签返回带鉴权、7 天失效，所以只能实时取、不能存）
     */
    private String sealImageUrl;
    /**
     * 爱签侧印章状态：0 无效 1 正常 2 审核中 -1 不通过
     */
    private Integer asignSealStatus;
    private String asignSealStatusText;
    /**
     * 被几个发文模板使用：本地模板表计数（删章前据此拦截）
     */
    private Integer usedByTemplateCount;

    public AsignSealVo() {
    }

    public String getAsignSealId() {
        return this.asignSealId;
    }

    public String getSealName() {
        return this.sealName;
    }

    /**
     * 印章图片地址（爱签返回带鉴权、7 天失效，所以只能实时取、不能存）
     */
    public String getSealImageUrl() {
        return this.sealImageUrl;
    }

    /**
     * 爱签侧印章状态：0 无效 1 正常 2 审核中 -1 不通过
     */
    public Integer getAsignSealStatus() {
        return this.asignSealStatus;
    }

    public String getAsignSealStatusText() {
        return this.asignSealStatusText;
    }

    /**
     * 被几个发文模板使用：本地模板表计数（删章前据此拦截）
     */
    public Integer getUsedByTemplateCount() {
        return this.usedByTemplateCount;
    }

    public void setAsignSealId(final String asignSealId) {
        this.asignSealId = asignSealId;
    }

    public void setSealName(final String sealName) {
        this.sealName = sealName;
    }

    /**
     * 印章图片地址（爱签返回带鉴权、7 天失效，所以只能实时取、不能存）
     */
    public void setSealImageUrl(final String sealImageUrl) {
        this.sealImageUrl = sealImageUrl;
    }

    /**
     * 爱签侧印章状态：0 无效 1 正常 2 审核中 -1 不通过
     */
    public void setAsignSealStatus(final Integer asignSealStatus) {
        this.asignSealStatus = asignSealStatus;
    }

    public void setAsignSealStatusText(final String asignSealStatusText) {
        this.asignSealStatusText = asignSealStatusText;
    }

    /**
     * 被几个发文模板使用：本地模板表计数（删章前据此拦截）
     */
    public void setUsedByTemplateCount(final Integer usedByTemplateCount) {
        this.usedByTemplateCount = usedByTemplateCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignSealVo)) return false;
        final AsignSealVo other = (AsignSealVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$asignSealStatus = this.getAsignSealStatus();
        final Object other$asignSealStatus = other.getAsignSealStatus();
        if (this$asignSealStatus == null ? other$asignSealStatus != null : !this$asignSealStatus.equals(other$asignSealStatus)) return false;
        final Object this$usedByTemplateCount = this.getUsedByTemplateCount();
        final Object other$usedByTemplateCount = other.getUsedByTemplateCount();
        if (this$usedByTemplateCount == null ? other$usedByTemplateCount != null : !this$usedByTemplateCount.equals(other$usedByTemplateCount)) return false;
        final Object this$asignSealId = this.getAsignSealId();
        final Object other$asignSealId = other.getAsignSealId();
        if (this$asignSealId == null ? other$asignSealId != null : !this$asignSealId.equals(other$asignSealId)) return false;
        final Object this$sealName = this.getSealName();
        final Object other$sealName = other.getSealName();
        if (this$sealName == null ? other$sealName != null : !this$sealName.equals(other$sealName)) return false;
        final Object this$sealImageUrl = this.getSealImageUrl();
        final Object other$sealImageUrl = other.getSealImageUrl();
        if (this$sealImageUrl == null ? other$sealImageUrl != null : !this$sealImageUrl.equals(other$sealImageUrl)) return false;
        final Object this$asignSealStatusText = this.getAsignSealStatusText();
        final Object other$asignSealStatusText = other.getAsignSealStatusText();
        if (this$asignSealStatusText == null ? other$asignSealStatusText != null : !this$asignSealStatusText.equals(other$asignSealStatusText)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignSealVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $asignSealStatus = this.getAsignSealStatus();
        result = result * PRIME + ($asignSealStatus == null ? 43 : $asignSealStatus.hashCode());
        final Object $usedByTemplateCount = this.getUsedByTemplateCount();
        result = result * PRIME + ($usedByTemplateCount == null ? 43 : $usedByTemplateCount.hashCode());
        final Object $asignSealId = this.getAsignSealId();
        result = result * PRIME + ($asignSealId == null ? 43 : $asignSealId.hashCode());
        final Object $sealName = this.getSealName();
        result = result * PRIME + ($sealName == null ? 43 : $sealName.hashCode());
        final Object $sealImageUrl = this.getSealImageUrl();
        result = result * PRIME + ($sealImageUrl == null ? 43 : $sealImageUrl.hashCode());
        final Object $asignSealStatusText = this.getAsignSealStatusText();
        result = result * PRIME + ($asignSealStatusText == null ? 43 : $asignSealStatusText.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignSealVo(asignSealId=" + this.getAsignSealId() + ", sealName=" + this.getSealName() + ", sealImageUrl=" + this.getSealImageUrl() + ", asignSealStatus=" + this.getAsignSealStatus() + ", asignSealStatusText=" + this.getAsignSealStatusText() + ", usedByTemplateCount=" + this.getUsedByTemplateCount() + ")";
    }
}
