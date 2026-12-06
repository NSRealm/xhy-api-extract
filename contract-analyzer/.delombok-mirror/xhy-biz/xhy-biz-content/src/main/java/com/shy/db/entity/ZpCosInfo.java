package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_cos_info`")
public class ZpCosInfo implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 文件大小 单位：Byte
     */
    @Column(name = "`storage_size`")
    private Double storageSize;

    /**
     * 资源url
     */
    @Column(name = "`url`")
    private String url;

    @Column(name = "`file_name`")
    private String fileName;

    /**
     * 资源url的MD5值
     */
    @Column(name = "`url_hash`")
    private Integer urlHash;

    /**
     * 文件内容MD5值
     */
    @Column(name = "`content_md5`")
    private String contentMd5;

    @Column(name = "`last_modified`")
    private Date lastModified;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 模块标识 0-文章
     */
    @Column(name = "`mod_type`")
    private Byte modType;

    /**
     * 引用id
     */
    @Column(name = "`ref_id`")
    private Long refId;
    /**
     * 是否常用
     */
    @Column(name = "`commonly_used`")
    private Byte commonlyUsed;
    /**
     * 资源后缀(例：jpg、png)
     */
    @Column(name = "`suffix`")
    private String suffix;
    /**
     * 资源类型0图片1视频2其它
     */
    @Column(name = "`resource_type`")
    private Integer resourceType;
    /**
     * 加入常用图片的时间
     */
    @Column(name = "`join_comm_time`")
    private Date joinCommTime;
    /**
     * 常用图片最后使用时间
     */
    @Column(name = "`last_used_time`")
    private Date lastUsedTime;
    /**
     * 资源备注(用户自定义的备注)
     */
    @Column(name = "`remark`")
    private String remark;

    private static final long serialVersionUID = 1L;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取文件大小 单位：Byte
     *
     * @return storage_size - 文件大小 单位：Byte
     */
    public Double getStorageSize() {
        return storageSize;
    }

    /**
     * 设置文件大小 单位：Byte
     *
     * @param storageSize 文件大小 单位：Byte
     */
    public void setStorageSize(Double storageSize) {
        this.storageSize = storageSize;
    }

    /**
     * 获取资源url
     *
     * @return url - 资源url
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置资源url
     *
     * @param url 资源url
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * 获取资源url的hash值
     *
     * @return url_md5 - 资源url的hash值
     */
    public Integer getUrlHash() {
        return urlHash;
    }

    /**
     * 设置资源url的hash值
     *
     * @param urlHash 资源url的hash值
     */
    public void setUrlHash(Integer urlHash) {
        this.urlHash = urlHash;
    }

    /**
     * 获取文件内容MD5值
     *
     * @return content_md5 - 文件内容MD5值
     */
    public String getContentMd5() {
        return contentMd5;
    }

    /**
     * 设置文件内容MD5值
     *
     * @param contentMd5 文件内容MD5值
     */
    public void setContentMd5(String contentMd5) {
        this.contentMd5 = contentMd5;
    }

    /**
     * @return last_modified
     */
    public Date getLastModified() {
        return lastModified;
    }

    /**
     * @param lastModified
     */
    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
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

    /**
     * 获取模块标识 0-文章
     *
     * @return mod_type - 模块标识 0-文章
     */
    public Byte getModType() {
        return modType;
    }

    /**
     * 设置模块标识 0-文章
     *
     * @param modType 模块标识 0-文章
     */
    public void setModType(Byte modType) {
        this.modType = modType;
    }

    /**
     * 获取引用id
     *
     * @return ref_id - 引用id
     */
    public Long getRefId() {
        return refId;
    }

    /**
     * 设置引用id
     *
     * @param refId 引用id
     */
    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public Byte getCommonlyUsed() {
        return commonlyUsed;
    }

    public void setCommonlyUsed(Byte commonlyUsed) {
        this.commonlyUsed = commonlyUsed;
    }

    public String getSuffix() {
        return suffix;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    public Integer getResourceType() {
        return resourceType;
    }

    public void setResourceType(Integer resourceType) {
        this.resourceType = resourceType;
    }

    public Date getJoinCommTime() {
        return joinCommTime;
    }

    public void setJoinCommTime(Date joinCommTime) {
        this.joinCommTime = joinCommTime;
    }

    public Date getLastUsedTime() {
        return lastUsedTime;
    }

    public void setLastUsedTime(Date lastUsedTime) {
        this.lastUsedTime = lastUsedTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", storageSize=").append(storageSize);
        sb.append(", url=").append(url);
        sb.append(", urlHash=").append(urlHash);
        sb.append(", contentMd5=").append(contentMd5);
        sb.append(", lastModified=").append(lastModified);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", modType=").append(modType);
        sb.append(", refId=").append(refId);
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
        ZpCosInfo other = (ZpCosInfo) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getStorageSize() == null ? other.getStorageSize() == null : this.getStorageSize().equals(other.getStorageSize()))
                && (this.getUrl() == null ? other.getUrl() == null : this.getUrl().equals(other.getUrl()))
                && (this.getUrlHash() == null ? other.getUrlHash() == null : this.getUrlHash().equals(other.getUrlHash()))
                && (this.getContentMd5() == null ? other.getContentMd5() == null : this.getContentMd5().equals(other.getContentMd5()))
                && (this.getLastModified() == null ? other.getLastModified() == null : this.getLastModified().equals(other.getLastModified()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getModType() == null ? other.getModType() == null : this.getModType().equals(other.getModType()))
                && (this.getRefId() == null ? other.getRefId() == null : this.getRefId().equals(other.getRefId()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getStorageSize() == null) ? 0 : getStorageSize().hashCode());
        result = prime * result + ((getUrl() == null) ? 0 : getUrl().hashCode());
        result = prime * result + ((getUrlHash() == null) ? 0 : getUrlHash().hashCode());
        result = prime * result + ((getContentMd5() == null) ? 0 : getContentMd5().hashCode());
        result = prime * result + ((getLastModified() == null) ? 0 : getLastModified().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getModType() == null) ? 0 : getModType().hashCode());
        result = prime * result + ((getRefId() == null) ? 0 : getRefId().hashCode());
        return result;
    }
}