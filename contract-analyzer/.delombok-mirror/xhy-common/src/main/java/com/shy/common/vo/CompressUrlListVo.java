package com.shy.common.vo;

import com.shy.common.util.CommonUtil;
import java.text.DecimalFormat;
import java.util.Date;

/**
 * 压缩列表展示 VO
 *
 * @author zhaoli
 */
public class CompressUrlListVo {
    private Integer id;
    private Integer shId;
    private String tableName;
    private Long tableId;
    private String courseTitle;
    private String title;
    private String sourceUrl;
    private String newUrl;
    private Long fileSize;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    /**
     * 从 sourceUrl 提取文件名
     */
    public String getSourceFileName() {
        if (CommonUtil.isNotBlank(sourceUrl)) {
            return sourceUrl.substring(sourceUrl.lastIndexOf("/") + 1);
        }
        return "";
    }

    /**
     * 从 newUrl 提取文件名
     */
    public String getNewFileName() {
        if (CommonUtil.isNotBlank(newUrl)) {
            return newUrl.substring(newUrl.lastIndexOf("/") + 1);
        }
        return "";
    }

    /**
     * 格式化文件大小展示
     */
    public String getFileSizeShow() {
        DecimalFormat df = new DecimalFormat(".00");
        if (fileSize != null) {
            if (fileSize > 1024) {
                if (fileSize > 1024 * 1024) {
                    if (fileSize > 1024 * 1024 * 1024) {
                        return df.format(fileSize / (1024 * 1024 * 1024.0)) + "GB";
                    } else {
                        return df.format(fileSize / (1024 * 1024.0)) + "MB";
                    }
                } else {
                    return df.format(fileSize / 1024.0) + "KB";
                }
            } else {
                return fileSize + "B";
            }
        }
        return "0B";
    }

    public CompressUrlListVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTableName() {
        return this.tableName;
    }

    public Long getTableId() {
        return this.tableId;
    }

    public String getCourseTitle() {
        return this.courseTitle;
    }

    public String getTitle() {
        return this.title;
    }

    public String getSourceUrl() {
        return this.sourceUrl;
    }

    public String getNewUrl() {
        return this.newUrl;
    }

    public Long getFileSize() {
        return this.fileSize;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setTableId(final Long tableId) {
        this.tableId = tableId;
    }

    public void setCourseTitle(final String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setSourceUrl(final String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public void setNewUrl(final String newUrl) {
        this.newUrl = newUrl;
    }

    public void setFileSize(final Long fileSize) {
        this.fileSize = fileSize;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompressUrlListVo)) return false;
        final CompressUrlListVo other = (CompressUrlListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tableId = this.getTableId();
        final Object other$tableId = other.getTableId();
        if (this$tableId == null ? other$tableId != null : !this$tableId.equals(other$tableId)) return false;
        final Object this$fileSize = this.getFileSize();
        final Object other$fileSize = other.getFileSize();
        if (this$fileSize == null ? other$fileSize != null : !this$fileSize.equals(other$fileSize)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$courseTitle = this.getCourseTitle();
        final Object other$courseTitle = other.getCourseTitle();
        if (this$courseTitle == null ? other$courseTitle != null : !this$courseTitle.equals(other$courseTitle)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$sourceUrl = this.getSourceUrl();
        final Object other$sourceUrl = other.getSourceUrl();
        if (this$sourceUrl == null ? other$sourceUrl != null : !this$sourceUrl.equals(other$sourceUrl)) return false;
        final Object this$newUrl = this.getNewUrl();
        final Object other$newUrl = other.getNewUrl();
        if (this$newUrl == null ? other$newUrl != null : !this$newUrl.equals(other$newUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompressUrlListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tableId = this.getTableId();
        result = result * PRIME + ($tableId == null ? 43 : $tableId.hashCode());
        final Object $fileSize = this.getFileSize();
        result = result * PRIME + ($fileSize == null ? 43 : $fileSize.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $courseTitle = this.getCourseTitle();
        result = result * PRIME + ($courseTitle == null ? 43 : $courseTitle.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $sourceUrl = this.getSourceUrl();
        result = result * PRIME + ($sourceUrl == null ? 43 : $sourceUrl.hashCode());
        final Object $newUrl = this.getNewUrl();
        result = result * PRIME + ($newUrl == null ? 43 : $newUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompressUrlListVo(id=" + this.getId() + ", shId=" + this.getShId() + ", tableName=" + this.getTableName() + ", tableId=" + this.getTableId() + ", courseTitle=" + this.getCourseTitle() + ", title=" + this.getTitle() + ", sourceUrl=" + this.getSourceUrl() + ", newUrl=" + this.getNewUrl() + ", fileSize=" + this.getFileSize() + ", status=" + this.getStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
