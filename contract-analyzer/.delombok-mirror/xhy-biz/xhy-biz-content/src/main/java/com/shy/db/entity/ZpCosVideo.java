package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_cos_video`")
public class ZpCosVideo implements Serializable {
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
    private Long storageSize;

    /**
     * 资源url
     */
    @Column(name = "`url`")
    private String url;

    /**
     * 资源url哈希值
     */
    @Column(name = "`url_hash`")
    private Integer urlHash;

    /**
     * 源文件名
     */
    @Column(name = "`file_name`")
    private String fileName;

    /**
     * 文件内容MD5值
     */
    @Column(name = "`content_md5`")
    private String contentMd5;

    /**
     * 文件最后修改时间
     */
    @Column(name = "`last_modified`")
    private Date lastModified;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`mod_type`")
    private Byte modType;

    /**
     * 引用表名
     */
    @Column(name = "`ref_table`")
    private String refTable;

    /**
     * 引用id
     */
    @Column(name = "`ref_id`")
    private Long refId;

    /**
     * 是否常用 1常用 0不常用
     */
    @Column(name = "`commonly_used`")
    private Boolean commonlyUsed;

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

    /**
     * 外部引用是否已删除
     */
    @Column(name = "`ref_deleted`")
    private Boolean refDeleted;

    /**
     * cos上文件状态：1 正常 2 临时删除 3 永久删除
     */
    @Column(name = "`cos_status`")
    private Byte cosStatus;

    private static final long serialVersionUID = 1L;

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
    public Long getStorageSize() {
        return storageSize;
    }

    /**
     * 设置文件大小 单位：Byte
     *
     * @param storageSize 文件大小 单位：Byte
     */
    public void setStorageSize(Long storageSize) {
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
     * 获取资源url哈希值
     *
     * @return url_hash - 资源url哈希值
     */
    public Integer getUrlHash() {
        return urlHash;
    }

    /**
     * 设置资源url哈希值
     *
     * @param urlHash 资源url哈希值
     */
    public void setUrlHash(Integer urlHash) {
        this.urlHash = urlHash;
    }

    /**
     * 获取源文件名
     *
     * @return file_name - 源文件名
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * 设置源文件名
     *
     * @param fileName 源文件名
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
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
     * 获取文件最后修改时间
     *
     * @return last_modified - 文件最后修改时间
     */
    public Date getLastModified() {
        return lastModified;
    }

    /**
     * 设置文件最后修改时间
     *
     * @param lastModified 文件最后修改时间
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
     * @return mod_type
     */
    public Byte getModType() {
        return modType;
    }

    /**
     * @param modType
     */
    public void setModType(Byte modType) {
        this.modType = modType;
    }

    /**
     * 获取引用表名
     *
     * @return ref_table - 引用表名
     */
    public String getRefTable() {
        return refTable;
    }

    /**
     * 设置引用表名
     *
     * @param refTable 引用表名
     */
    public void setRefTable(String refTable) {
        this.refTable = refTable;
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

    /**
     * 获取是否常用 1常用 0不常用
     *
     * @return commonly_used - 是否常用 1常用 0不常用
     */
    public Boolean getCommonlyUsed() {
        return commonlyUsed;
    }

    /**
     * 设置是否常用 1常用 0不常用
     *
     * @param commonlyUsed 是否常用 1常用 0不常用
     */
    public void setCommonlyUsed(Boolean commonlyUsed) {
        this.commonlyUsed = commonlyUsed;
    }

    /**
     * 获取资源后缀(例：jpg、png)
     *
     * @return suffix - 资源后缀(例：jpg、png)
     */
    public String getSuffix() {
        return suffix;
    }

    /**
     * 设置资源后缀(例：jpg、png)
     *
     * @param suffix 资源后缀(例：jpg、png)
     */
    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    /**
     * 获取资源类型0图片1视频2其它
     *
     * @return resource_type - 资源类型0图片1视频2其它
     */
    public Integer getResourceType() {
        return resourceType;
    }

    /**
     * 设置资源类型0图片1视频2其它
     *
     * @param resourceType 资源类型0图片1视频2其它
     */
    public void setResourceType(Integer resourceType) {
        this.resourceType = resourceType;
    }

    /**
     * 获取加入常用图片的时间
     *
     * @return join_comm_time - 加入常用图片的时间
     */
    public Date getJoinCommTime() {
        return joinCommTime;
    }

    /**
     * 设置加入常用图片的时间
     *
     * @param joinCommTime 加入常用图片的时间
     */
    public void setJoinCommTime(Date joinCommTime) {
        this.joinCommTime = joinCommTime;
    }

    /**
     * 获取常用图片最后使用时间
     *
     * @return last_used_time - 常用图片最后使用时间
     */
    public Date getLastUsedTime() {
        return lastUsedTime;
    }

    /**
     * 设置常用图片最后使用时间
     *
     * @param lastUsedTime 常用图片最后使用时间
     */
    public void setLastUsedTime(Date lastUsedTime) {
        this.lastUsedTime = lastUsedTime;
    }

    /**
     * 获取资源备注(用户自定义的备注)
     *
     * @return remark - 资源备注(用户自定义的备注)
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置资源备注(用户自定义的备注)
     *
     * @param remark 资源备注(用户自定义的备注)
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 获取外部引用是否已删除
     *
     * @return ref_deleted - 外部引用是否已删除
     */
    public Boolean getRefDeleted() {
        return refDeleted;
    }

    /**
     * 设置外部引用是否已删除
     *
     * @param refDeleted 外部引用是否已删除
     */
    public void setRefDeleted(Boolean refDeleted) {
        this.refDeleted = refDeleted;
    }

    /**
     * 获取cos上文件状态：1 正常 2 临时删除 3 永久删除
     *
     * @return cos_status - cos上文件状态：1 正常 2 临时删除 3 永久删除
     */
    public Byte getCosStatus() {
        return cosStatus;
    }

    /**
     * 设置cos上文件状态：1 正常 2 临时删除 3 永久删除
     *
     * @param cosStatus cos上文件状态：1 正常 2 临时删除 3 永久删除
     */
    public void setCosStatus(Byte cosStatus) {
        this.cosStatus = cosStatus;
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
        sb.append(", fileName=").append(fileName);
        sb.append(", contentMd5=").append(contentMd5);
        sb.append(", lastModified=").append(lastModified);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", modType=").append(modType);
        sb.append(", refTable=").append(refTable);
        sb.append(", refId=").append(refId);
        sb.append(", commonlyUsed=").append(commonlyUsed);
        sb.append(", suffix=").append(suffix);
        sb.append(", resourceType=").append(resourceType);
        sb.append(", joinCommTime=").append(joinCommTime);
        sb.append(", lastUsedTime=").append(lastUsedTime);
        sb.append(", remark=").append(remark);
        sb.append(", refDeleted=").append(refDeleted);
        sb.append(", cosStatus=").append(cosStatus);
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
        ZpCosVideo other = (ZpCosVideo) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getStorageSize() == null ? other.getStorageSize() == null : this.getStorageSize().equals(other.getStorageSize()))
                && (this.getUrl() == null ? other.getUrl() == null : this.getUrl().equals(other.getUrl()))
                && (this.getUrlHash() == null ? other.getUrlHash() == null : this.getUrlHash().equals(other.getUrlHash()))
                && (this.getFileName() == null ? other.getFileName() == null : this.getFileName().equals(other.getFileName()))
                && (this.getContentMd5() == null ? other.getContentMd5() == null : this.getContentMd5().equals(other.getContentMd5()))
                && (this.getLastModified() == null ? other.getLastModified() == null : this.getLastModified().equals(other.getLastModified()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getModType() == null ? other.getModType() == null : this.getModType().equals(other.getModType()))
                && (this.getRefTable() == null ? other.getRefTable() == null : this.getRefTable().equals(other.getRefTable()))
                && (this.getRefId() == null ? other.getRefId() == null : this.getRefId().equals(other.getRefId()))
                && (this.getCommonlyUsed() == null ? other.getCommonlyUsed() == null : this.getCommonlyUsed().equals(other.getCommonlyUsed()))
                && (this.getSuffix() == null ? other.getSuffix() == null : this.getSuffix().equals(other.getSuffix()))
                && (this.getResourceType() == null ? other.getResourceType() == null : this.getResourceType().equals(other.getResourceType()))
                && (this.getJoinCommTime() == null ? other.getJoinCommTime() == null : this.getJoinCommTime().equals(other.getJoinCommTime()))
                && (this.getLastUsedTime() == null ? other.getLastUsedTime() == null : this.getLastUsedTime().equals(other.getLastUsedTime()))
                && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
                && (this.getRefDeleted() == null ? other.getRefDeleted() == null : this.getRefDeleted().equals(other.getRefDeleted()))
                && (this.getCosStatus() == null ? other.getCosStatus() == null : this.getCosStatus().equals(other.getCosStatus()));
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
        result = prime * result + ((getFileName() == null) ? 0 : getFileName().hashCode());
        result = prime * result + ((getContentMd5() == null) ? 0 : getContentMd5().hashCode());
        result = prime * result + ((getLastModified() == null) ? 0 : getLastModified().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getModType() == null) ? 0 : getModType().hashCode());
        result = prime * result + ((getRefTable() == null) ? 0 : getRefTable().hashCode());
        result = prime * result + ((getRefId() == null) ? 0 : getRefId().hashCode());
        result = prime * result + ((getCommonlyUsed() == null) ? 0 : getCommonlyUsed().hashCode());
        result = prime * result + ((getSuffix() == null) ? 0 : getSuffix().hashCode());
        result = prime * result + ((getResourceType() == null) ? 0 : getResourceType().hashCode());
        result = prime * result + ((getJoinCommTime() == null) ? 0 : getJoinCommTime().hashCode());
        result = prime * result + ((getLastUsedTime() == null) ? 0 : getLastUsedTime().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getRefDeleted() == null) ? 0 : getRefDeleted().hashCode());
        result = prime * result + ((getCosStatus() == null) ? 0 : getCosStatus().hashCode());
        return result;
    }
}