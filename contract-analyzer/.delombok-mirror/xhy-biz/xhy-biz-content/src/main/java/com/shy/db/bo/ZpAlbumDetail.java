package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

public class ZpAlbumDetail {
    private Integer id;
    // 登录租户，管理端由服务端覆盖
    private Integer shId;
    private String thumbImg;
    private String source;
    private Integer photoCount;
    @NotBlank(message = "title不能为空")
    private String title;
    @NotNull(message = "shootingTime不能为空")
    private Date shootingTime;
    private Date publishTime;
    private Integer publishStatus;
    private Integer deleted;
    private Date createTime;
    private Date updateTime;
    private String deletePhotoList;
    @NotBlank(message = "添加的相册不能为空")
    private String addPhotoList;
    private Integer branchId;
    @NotNull(message = "type不能为空")
    private Integer type;
    private Integer tagId;

    public ZpAlbumDetail() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getSource() {
        return this.source;
    }

    public Integer getPhotoCount() {
        return this.photoCount;
    }

    public String getTitle() {
        return this.title;
    }

    public Date getShootingTime() {
        return this.shootingTime;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getDeletePhotoList() {
        return this.deletePhotoList;
    }

    public String getAddPhotoList() {
        return this.addPhotoList;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setSource(final String source) {
        this.source = source;
    }

    public void setPhotoCount(final Integer photoCount) {
        this.photoCount = photoCount;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setShootingTime(final Date shootingTime) {
        this.shootingTime = shootingTime;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeletePhotoList(final String deletePhotoList) {
        this.deletePhotoList = deletePhotoList;
    }

    public void setAddPhotoList(final String addPhotoList) {
        this.addPhotoList = addPhotoList;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpAlbumDetail)) return false;
        final ZpAlbumDetail other = (ZpAlbumDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$photoCount = this.getPhotoCount();
        final Object other$photoCount = other.getPhotoCount();
        if (this$photoCount == null ? other$photoCount != null : !this$photoCount.equals(other$photoCount)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$shootingTime = this.getShootingTime();
        final Object other$shootingTime = other.getShootingTime();
        if (this$shootingTime == null ? other$shootingTime != null : !this$shootingTime.equals(other$shootingTime)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$deletePhotoList = this.getDeletePhotoList();
        final Object other$deletePhotoList = other.getDeletePhotoList();
        if (this$deletePhotoList == null ? other$deletePhotoList != null : !this$deletePhotoList.equals(other$deletePhotoList)) return false;
        final Object this$addPhotoList = this.getAddPhotoList();
        final Object other$addPhotoList = other.getAddPhotoList();
        if (this$addPhotoList == null ? other$addPhotoList != null : !this$addPhotoList.equals(other$addPhotoList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpAlbumDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $photoCount = this.getPhotoCount();
        result = result * PRIME + ($photoCount == null ? 43 : $photoCount.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $shootingTime = this.getShootingTime();
        result = result * PRIME + ($shootingTime == null ? 43 : $shootingTime.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $deletePhotoList = this.getDeletePhotoList();
        result = result * PRIME + ($deletePhotoList == null ? 43 : $deletePhotoList.hashCode());
        final Object $addPhotoList = this.getAddPhotoList();
        result = result * PRIME + ($addPhotoList == null ? 43 : $addPhotoList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpAlbumDetail(id=" + this.getId() + ", shId=" + this.getShId() + ", thumbImg=" + this.getThumbImg() + ", source=" + this.getSource() + ", photoCount=" + this.getPhotoCount() + ", title=" + this.getTitle() + ", shootingTime=" + this.getShootingTime() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deletePhotoList=" + this.getDeletePhotoList() + ", addPhotoList=" + this.getAddPhotoList() + ", branchId=" + this.getBranchId() + ", type=" + this.getType() + ", tagId=" + this.getTagId() + ")";
    }
}
