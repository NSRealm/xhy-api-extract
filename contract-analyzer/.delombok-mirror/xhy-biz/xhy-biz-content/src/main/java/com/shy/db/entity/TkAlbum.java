package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.annotation.SecCheck;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_album`")
public class TkAlbum implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 相册缩略图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 照片数量
     */
    @Column(name = "`photo_count`")
    private Integer photoCount;
    /**
     * 相册标题
     */
    @Column(name = "`title`")
    @SecCheck
    private String title;
    /**
     * 来源
     */
    @Column(name = "`source`")
    private String source;
    /**
     * 拍摄时间
     */
    @Column(name = "`shooting_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date shootingTime;
    /**
     * 发布时间，或上线时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 发布的状态
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    @Column(name = "`mina_home`")
    private Boolean minaHome;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 分会id，默认总会的
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 发布终端 1-官网 2- 小程序 3-全部
     */
    @Column(name = "`term`")
    private Integer term;
    /**
     * 1-图片,2-视频
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "tag_id")
    private Integer tagId;
    @Transient
    private List<TkAlbumPhoto> Photos;
    @Transient
    private List<TkAlbumPhoto> list;
    // 网站需要做判断
    @Transient
    private String wxacode;
    @Transient
    private String tagName;

    public TkAlbum() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 相册缩略图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 照片数量
     */
    public Integer getPhotoCount() {
        return this.photoCount;
    }

    /**
     * 相册标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 来源
     */
    public String getSource() {
        return this.source;
    }

    /**
     * 拍摄时间
     */
    public Date getShootingTime() {
        return this.shootingTime;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    public Boolean getMinaHome() {
        return this.minaHome;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 分会id，默认总会的
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 发布终端 1-官网 2- 小程序 3-全部
     */
    public Integer getTerm() {
        return this.term;
    }

    /**
     * 1-图片,2-视频
     */
    public Integer getType() {
        return this.type;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public List<TkAlbumPhoto> getPhotos() {
        return this.Photos;
    }

    public List<TkAlbumPhoto> getList() {
        return this.list;
    }

    public String getWxacode() {
        return this.wxacode;
    }

    public String getTagName() {
        return this.tagName;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 相册缩略图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 照片数量
     */
    public void setPhotoCount(final Integer photoCount) {
        this.photoCount = photoCount;
    }

    /**
     * 相册标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 来源
     */
    public void setSource(final String source) {
        this.source = source;
    }

    /**
     * 拍摄时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setShootingTime(final Date shootingTime) {
        this.shootingTime = shootingTime;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setMinaHome(final Boolean minaHome) {
        this.minaHome = minaHome;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 分会id，默认总会的
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 发布终端 1-官网 2- 小程序 3-全部
     */
    public void setTerm(final Integer term) {
        this.term = term;
    }

    /**
     * 1-图片,2-视频
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setPhotos(final List<TkAlbumPhoto> Photos) {
        this.Photos = Photos;
    }

    public void setList(final List<TkAlbumPhoto> list) {
        this.list = list;
    }

    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkAlbum)) return false;
        final TkAlbum other = (TkAlbum) o;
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
        final Object this$minaHome = this.getMinaHome();
        final Object other$minaHome = other.getMinaHome();
        if (this$minaHome == null ? other$minaHome != null : !this$minaHome.equals(other$minaHome)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$term = this.getTerm();
        final Object other$term = other.getTerm();
        if (this$term == null ? other$term != null : !this$term.equals(other$term)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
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
        final Object this$Photos = this.getPhotos();
        final Object other$Photos = other.getPhotos();
        if (this$Photos == null ? other$Photos != null : !this$Photos.equals(other$Photos)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkAlbum;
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
        final Object $minaHome = this.getMinaHome();
        result = result * PRIME + ($minaHome == null ? 43 : $minaHome.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $term = this.getTerm();
        result = result * PRIME + ($term == null ? 43 : $term.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $shootingTime = this.getShootingTime();
        result = result * PRIME + ($shootingTime == null ? 43 : $shootingTime.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $Photos = this.getPhotos();
        result = result * PRIME + ($Photos == null ? 43 : $Photos.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkAlbum(id=" + this.getId() + ", shId=" + this.getShId() + ", thumbImg=" + this.getThumbImg() + ", photoCount=" + this.getPhotoCount() + ", title=" + this.getTitle() + ", source=" + this.getSource() + ", shootingTime=" + this.getShootingTime() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", minaHome=" + this.getMinaHome() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", branchId=" + this.getBranchId() + ", term=" + this.getTerm() + ", type=" + this.getType() + ", tagId=" + this.getTagId() + ", Photos=" + this.getPhotos() + ", list=" + this.getList() + ", wxacode=" + this.getWxacode() + ", tagName=" + this.getTagName() + ")";
    }
}
