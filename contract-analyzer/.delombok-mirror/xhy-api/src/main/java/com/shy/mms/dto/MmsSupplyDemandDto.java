package com.shy.mms.dto;

import com.shy.common.annotation.SecCheck;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

public class MmsSupplyDemandDto {
    private Long id;
    @NotNull(message = "shId不能为空！")
    private Integer shId;
    @NotNull(message = "供需类型不能为空！")
    @Min(value = 0, message = "供需类型不正确！")
    @Max(value = 1, message = "供需类型不正确！")
    private Integer type;
    @NotBlank(message = "供需标题不能为空！")
    @Size(max = 255, message = "供需标题不能超过255个字符！")
    @SecCheck
    private String title;
    @NotBlank(message = "联系方式不能为空！")
    @Size(max = 64, message = "联系方式不能超过64个字符！")
    private String phone;
    @Size(max = 64, message = "展示发布人不能超过64个字符！")
    private String displayedPublisher;
    @Size(max = 255, message = "配图地址不能超过255个字符！")
    private String thumbImg;
    @NotBlank(message = "供需内容不能为空！")
    @SecCheck
    private String content;
    @Size(max = 255, message = "关键词不能超过255个字符！")
    private String tags;
    @Size(max = 255, message = "单位名称不能超过255个字符！")
    private String companyName;
    private String supplyTagIds;
    private String supplyTagNames;
    private Date expireTime;

    public MmsSupplyDemandDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getType() {
        return this.type;
    }

    public String getTitle() {
        return this.title;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getDisplayedPublisher() {
        return this.displayedPublisher;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getContent() {
        return this.content;
    }

    public String getTags() {
        return this.tags;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getSupplyTagIds() {
        return this.supplyTagIds;
    }

    public String getSupplyTagNames() {
        return this.supplyTagNames;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public void setDisplayedPublisher(final String displayedPublisher) {
        this.displayedPublisher = displayedPublisher;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setTags(final String tags) {
        this.tags = tags;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setSupplyTagIds(final String supplyTagIds) {
        this.supplyTagIds = supplyTagIds;
    }

    public void setSupplyTagNames(final String supplyTagNames) {
        this.supplyTagNames = supplyTagNames;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MmsSupplyDemandDto)) return false;
        final MmsSupplyDemandDto other = (MmsSupplyDemandDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$phone = this.getPhone();
        final Object other$phone = other.getPhone();
        if (this$phone == null ? other$phone != null : !this$phone.equals(other$phone)) return false;
        final Object this$displayedPublisher = this.getDisplayedPublisher();
        final Object other$displayedPublisher = other.getDisplayedPublisher();
        if (this$displayedPublisher == null ? other$displayedPublisher != null : !this$displayedPublisher.equals(other$displayedPublisher)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$tags = this.getTags();
        final Object other$tags = other.getTags();
        if (this$tags == null ? other$tags != null : !this$tags.equals(other$tags)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$supplyTagIds = this.getSupplyTagIds();
        final Object other$supplyTagIds = other.getSupplyTagIds();
        if (this$supplyTagIds == null ? other$supplyTagIds != null : !this$supplyTagIds.equals(other$supplyTagIds)) return false;
        final Object this$supplyTagNames = this.getSupplyTagNames();
        final Object other$supplyTagNames = other.getSupplyTagNames();
        if (this$supplyTagNames == null ? other$supplyTagNames != null : !this$supplyTagNames.equals(other$supplyTagNames)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MmsSupplyDemandDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $phone = this.getPhone();
        result = result * PRIME + ($phone == null ? 43 : $phone.hashCode());
        final Object $displayedPublisher = this.getDisplayedPublisher();
        result = result * PRIME + ($displayedPublisher == null ? 43 : $displayedPublisher.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $tags = this.getTags();
        result = result * PRIME + ($tags == null ? 43 : $tags.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $supplyTagIds = this.getSupplyTagIds();
        result = result * PRIME + ($supplyTagIds == null ? 43 : $supplyTagIds.hashCode());
        final Object $supplyTagNames = this.getSupplyTagNames();
        result = result * PRIME + ($supplyTagNames == null ? 43 : $supplyTagNames.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MmsSupplyDemandDto(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", title=" + this.getTitle() + ", phone=" + this.getPhone() + ", displayedPublisher=" + this.getDisplayedPublisher() + ", thumbImg=" + this.getThumbImg() + ", content=" + this.getContent() + ", tags=" + this.getTags() + ", companyName=" + this.getCompanyName() + ", supplyTagIds=" + this.getSupplyTagIds() + ", supplyTagNames=" + this.getSupplyTagNames() + ", expireTime=" + this.getExpireTime() + ")";
    }
}
