package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_album_photo`")
public class TkAlbumPhoto implements Serializable {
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
     * 相册的主键id
     */
    @Column(name = "`album_id`")
    private Integer albumId;

    /**
     * 照片缩略图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;

    /**
     * 照片的URL
     */
    @Column(name = "`photo`")
    private String photo;

    /**
     * 每张照片的小标题
     */
    @Column(name = "`sub_title`")
    private String subTitle;

    /**
     * 类型,1表示图片，2表示视频
     */
    @Column(name = "`type`")
    private Integer type;

    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`online`")
    private Integer online;

    @Column(name = "`sort_order`")
    private Integer sortOrder;

    @Transient
    private String title;
    @Transient
    private Long userId;

    private static final long serialVersionUID = 1L;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getOnline() {
        return online;
    }

    public void setOnline(Integer online) {
        this.online = online;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取相册的主键id
     *
     * @return album_id - 相册的主键id
     */
    public Integer getAlbumId() {
        return albumId;
    }

    /**
     * 设置相册的主键id
     *
     * @param albumId 相册的主键id
     */
    public void setAlbumId(Integer albumId) {
        this.albumId = albumId;
    }

    /**
     * 获取照片缩略图
     *
     * @return thumb_img - 照片缩略图
     */
    public String getThumbImg() {
        return thumbImg;
    }

    /**
     * 设置照片缩略图
     *
     * @param thumbImg 照片缩略图
     */
    public void setThumbImg(String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 获取照片的URL
     *
     * @return photo - 照片的URL
     */
    public String getPhoto() {
        return photo;
    }

    /**
     * 设置照片的URL
     *
     * @param photo 照片的URL
     */
    public void setPhoto(String photo) {
        this.photo = photo;
    }

    /**
     * 获取每张照片的小标题
     *
     * @return sub_title - 每张照片的小标题
     */
    public String getSubTitle() {
        return subTitle;
    }

    /**
     * 设置每张照片的小标题
     *
     * @param subTitle 每张照片的小标题
     */
    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    /**
     * 获取类型,1表示图片，2表示视频
     *
     * @return type - 类型,1表示图片，2表示视频
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置类型,1表示图片，2表示视频
     *
     * @param type 类型,1表示图片，2表示视频
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", albumId=").append(albumId);
        sb.append(", thumbImg=").append(thumbImg);
        sb.append(", photo=").append(photo);
        sb.append(", subTitle=").append(subTitle);
        sb.append(", type=").append(type);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        TkAlbumPhoto other = (TkAlbumPhoto) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getAlbumId() == null ? other.getAlbumId() == null : this.getAlbumId().equals(other.getAlbumId()))
                && (this.getThumbImg() == null ? other.getThumbImg() == null : this.getThumbImg().equals(other.getThumbImg()))
                && (this.getPhoto() == null ? other.getPhoto() == null : this.getPhoto().equals(other.getPhoto()))
                && (this.getSubTitle() == null ? other.getSubTitle() == null : this.getSubTitle().equals(other.getSubTitle()))
                && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getAlbumId() == null) ? 0 : getAlbumId().hashCode());
        result = prime * result + ((getThumbImg() == null) ? 0 : getThumbImg().hashCode());
        result = prime * result + ((getPhoto() == null) ? 0 : getPhoto().hashCode());
        result = prime * result + ((getSubTitle() == null) ? 0 : getSubTitle().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

}