package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_compress_url`")
public class XhyCompressUrl implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 链接所在表名
     */
    @Column(name = "`table_name`")
    private String tableName;

    /**
     * 当前数据所在的ID
     */
    @Column(name = "`table_id`")
    private Long tableId;

    /**
     * 压缩之前的url
     */
    @Column(name = "`source_url`")
    private String sourceUrl;

    /**
     * 压缩之后的url
     */
    @Column(name = "`new_url`")
    private String newUrl;

    /**
     * 文件大小
     */
    @Column(name = "`file_size`")
    private Long fileSize;

    @Column(name = "`job_id`")
    private String jobId;

    /**
     * 压缩状态：0 待压缩  1 压缩中  2 压缩完成  3 已替换
     */
    @Column(name = "`status`")
    private Integer status;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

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

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    /**
     * 获取链接所在表名
     *
     * @return table_name - 链接所在表名
     */
    public String getTableName() {
        return tableName;
    }

    /**
     * 设置链接所在表名
     *
     * @param tableName 链接所在表名
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    /**
     * 获取当前数据所在的ID
     *
     * @return table_id - 当前数据所在的ID
     */
    public Long getTableId() {
        return tableId;
    }

    /**
     * 设置当前数据所在的ID
     *
     * @param tableId 当前数据所在的ID
     */
    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    /**
     * 获取压缩之前的url
     *
     * @return source_url - 压缩之前的url
     */
    public String getSourceUrl() {
        return sourceUrl;
    }

    /**
     * 设置压缩之前的url
     *
     * @param sourceUrl 压缩之前的url
     */
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    /**
     * 获取压缩之后的url
     *
     * @return new_url - 压缩之后的url
     */
    public String getNewUrl() {
        return newUrl;
    }

    /**
     * 设置压缩之后的url
     *
     * @param newUrl 压缩之后的url
     */
    public void setNewUrl(String newUrl) {
        this.newUrl = newUrl;
    }

    /**
     * 获取文件大小
     *
     * @return file_size - 文件大小
     */
    public Long getFileSize() {
        return fileSize;
    }

    /**
     * 设置文件大小
     *
     * @param fileSize 文件大小
     */
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * 获取压缩状态：0 待压缩  1 压缩中  2 压缩完成  3 已替换
     *
     * @return status - 压缩状态：0 待压缩  1 压缩中  2 压缩完成  3 已替换
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置压缩状态：0 待压缩  1 压缩中  2 压缩完成  3 已替换
     *
     * @param status 压缩状态：0 待压缩  1 压缩中  2 压缩完成  3 已替换
     */
    public void setStatus(Integer status) {
        this.status = status;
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
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", tableName=").append(tableName);
        sb.append(", tableId=").append(tableId);
        sb.append(", sourceUrl=").append(sourceUrl);
        sb.append(", newUrl=").append(newUrl);
        sb.append(", fileSize=").append(fileSize);
        sb.append(", status=").append(status);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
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
        XhyCompressUrl other = (XhyCompressUrl) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getTableName() == null ? other.getTableName() == null : this.getTableName().equals(other.getTableName()))
                && (this.getTableId() == null ? other.getTableId() == null : this.getTableId().equals(other.getTableId()))
                && (this.getSourceUrl() == null ? other.getSourceUrl() == null : this.getSourceUrl().equals(other.getSourceUrl()))
                && (this.getNewUrl() == null ? other.getNewUrl() == null : this.getNewUrl().equals(other.getNewUrl()))
                && (this.getFileSize() == null ? other.getFileSize() == null : this.getFileSize().equals(other.getFileSize()))
                && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getTableName() == null) ? 0 : getTableName().hashCode());
        result = prime * result + ((getTableId() == null) ? 0 : getTableId().hashCode());
        result = prime * result + ((getSourceUrl() == null) ? 0 : getSourceUrl().hashCode());
        result = prime * result + ((getNewUrl() == null) ? 0 : getNewUrl().hashCode());
        result = prime * result + ((getFileSize() == null) ? 0 : getFileSize().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}