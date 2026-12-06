package com.shy.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

public class WxSendSubDto {
    @NotBlank
    private String appId;
    @NotNull
    private List<WxArticleInfoDto> articleInfoList;
    private String openId;
    @NotNull
    private Integer shId;
    @NotNull
    private Boolean saveMt;
    @NotNull
    private Integer articleType;
    @NotBlank
    private String mpThumb;
    @NotNull
    private Integer preview;
    private Boolean ignoreVideo;
    //7:3的图片坐标
    private String picCrop2351;
    //1:1的图片坐标
    private String picCrop11;
    private Date sendTime;
    private Integer syncId;

    public WxSendSubDto() {
    }

    public String getAppId() {
        return this.appId;
    }

    public List<WxArticleInfoDto> getArticleInfoList() {
        return this.articleInfoList;
    }

    public String getOpenId() {
        return this.openId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Boolean getSaveMt() {
        return this.saveMt;
    }

    public Integer getArticleType() {
        return this.articleType;
    }

    public String getMpThumb() {
        return this.mpThumb;
    }

    public Integer getPreview() {
        return this.preview;
    }

    public Boolean getIgnoreVideo() {
        return this.ignoreVideo;
    }

    public String getPicCrop2351() {
        return this.picCrop2351;
    }

    public String getPicCrop11() {
        return this.picCrop11;
    }

    public Date getSendTime() {
        return this.sendTime;
    }

    public Integer getSyncId() {
        return this.syncId;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setArticleInfoList(final List<WxArticleInfoDto> articleInfoList) {
        this.articleInfoList = articleInfoList;
    }

    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSaveMt(final Boolean saveMt) {
        this.saveMt = saveMt;
    }

    public void setArticleType(final Integer articleType) {
        this.articleType = articleType;
    }

    public void setMpThumb(final String mpThumb) {
        this.mpThumb = mpThumb;
    }

    public void setPreview(final Integer preview) {
        this.preview = preview;
    }

    public void setIgnoreVideo(final Boolean ignoreVideo) {
        this.ignoreVideo = ignoreVideo;
    }

    public void setPicCrop2351(final String picCrop2351) {
        this.picCrop2351 = picCrop2351;
    }

    public void setPicCrop11(final String picCrop11) {
        this.picCrop11 = picCrop11;
    }

    public void setSendTime(final Date sendTime) {
        this.sendTime = sendTime;
    }

    public void setSyncId(final Integer syncId) {
        this.syncId = syncId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxSendSubDto)) return false;
        final WxSendSubDto other = (WxSendSubDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$saveMt = this.getSaveMt();
        final Object other$saveMt = other.getSaveMt();
        if (this$saveMt == null ? other$saveMt != null : !this$saveMt.equals(other$saveMt)) return false;
        final Object this$articleType = this.getArticleType();
        final Object other$articleType = other.getArticleType();
        if (this$articleType == null ? other$articleType != null : !this$articleType.equals(other$articleType)) return false;
        final Object this$preview = this.getPreview();
        final Object other$preview = other.getPreview();
        if (this$preview == null ? other$preview != null : !this$preview.equals(other$preview)) return false;
        final Object this$ignoreVideo = this.getIgnoreVideo();
        final Object other$ignoreVideo = other.getIgnoreVideo();
        if (this$ignoreVideo == null ? other$ignoreVideo != null : !this$ignoreVideo.equals(other$ignoreVideo)) return false;
        final Object this$syncId = this.getSyncId();
        final Object other$syncId = other.getSyncId();
        if (this$syncId == null ? other$syncId != null : !this$syncId.equals(other$syncId)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$articleInfoList = this.getArticleInfoList();
        final Object other$articleInfoList = other.getArticleInfoList();
        if (this$articleInfoList == null ? other$articleInfoList != null : !this$articleInfoList.equals(other$articleInfoList)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$mpThumb = this.getMpThumb();
        final Object other$mpThumb = other.getMpThumb();
        if (this$mpThumb == null ? other$mpThumb != null : !this$mpThumb.equals(other$mpThumb)) return false;
        final Object this$picCrop2351 = this.getPicCrop2351();
        final Object other$picCrop2351 = other.getPicCrop2351();
        if (this$picCrop2351 == null ? other$picCrop2351 != null : !this$picCrop2351.equals(other$picCrop2351)) return false;
        final Object this$picCrop11 = this.getPicCrop11();
        final Object other$picCrop11 = other.getPicCrop11();
        if (this$picCrop11 == null ? other$picCrop11 != null : !this$picCrop11.equals(other$picCrop11)) return false;
        final Object this$sendTime = this.getSendTime();
        final Object other$sendTime = other.getSendTime();
        if (this$sendTime == null ? other$sendTime != null : !this$sendTime.equals(other$sendTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxSendSubDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $saveMt = this.getSaveMt();
        result = result * PRIME + ($saveMt == null ? 43 : $saveMt.hashCode());
        final Object $articleType = this.getArticleType();
        result = result * PRIME + ($articleType == null ? 43 : $articleType.hashCode());
        final Object $preview = this.getPreview();
        result = result * PRIME + ($preview == null ? 43 : $preview.hashCode());
        final Object $ignoreVideo = this.getIgnoreVideo();
        result = result * PRIME + ($ignoreVideo == null ? 43 : $ignoreVideo.hashCode());
        final Object $syncId = this.getSyncId();
        result = result * PRIME + ($syncId == null ? 43 : $syncId.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $articleInfoList = this.getArticleInfoList();
        result = result * PRIME + ($articleInfoList == null ? 43 : $articleInfoList.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $mpThumb = this.getMpThumb();
        result = result * PRIME + ($mpThumb == null ? 43 : $mpThumb.hashCode());
        final Object $picCrop2351 = this.getPicCrop2351();
        result = result * PRIME + ($picCrop2351 == null ? 43 : $picCrop2351.hashCode());
        final Object $picCrop11 = this.getPicCrop11();
        result = result * PRIME + ($picCrop11 == null ? 43 : $picCrop11.hashCode());
        final Object $sendTime = this.getSendTime();
        result = result * PRIME + ($sendTime == null ? 43 : $sendTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxSendSubDto(appId=" + this.getAppId() + ", articleInfoList=" + this.getArticleInfoList() + ", openId=" + this.getOpenId() + ", shId=" + this.getShId() + ", saveMt=" + this.getSaveMt() + ", articleType=" + this.getArticleType() + ", mpThumb=" + this.getMpThumb() + ", preview=" + this.getPreview() + ", ignoreVideo=" + this.getIgnoreVideo() + ", picCrop2351=" + this.getPicCrop2351() + ", picCrop11=" + this.getPicCrop11() + ", sendTime=" + this.getSendTime() + ", syncId=" + this.getSyncId() + ")";
    }
}
