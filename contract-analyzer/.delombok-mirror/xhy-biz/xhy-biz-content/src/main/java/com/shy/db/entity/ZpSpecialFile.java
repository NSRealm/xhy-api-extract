package com.shy.db.entity;

import com.shy.common.itfc.HasSort;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_special_file`")
public class ZpSpecialFile implements Serializable, HasSort<Integer> {
    public static final int PERMISSION_BY_ROLE = 1;
    public static final int PERMISSION_BY_MEMBER_TAG = 2;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会ID
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 文件名称
     */
    @Column(name = "`file_name`")
    private String fileName;
    /**
     * 文件地址
     */
    @Column(name = "`file_url`")
    private String fileUrl;
    /**
     * 文件大小
     */
    @Column(name = "`file_size`")
    private Long fileSize;
    /**
     * 文件类型
     */
    @Column(name = "`file_suffix`")
    private String fileSuffix;
    /**
     * 权限
     */
    @Column(name = "`role_code`")
    private Integer roleCode;
    /**
     * 阅读权限方式：1会员等级，2会员标签；请求缺省时保留原配置。
     */
    @Column(name = "`permission_type`")
    private Integer permissionType;
    @Column(name = "`permission_tag_id`")
    private Integer permissionTagId;
    /**
     * 分类Id
     */
    @Column(name = "`tag_id`")
    private Integer tagId;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 发布状态
     */
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    /**
     * 发布时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    @Column(name = "on_top")
    private Boolean onTop;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 阅读数量
     */
    @Transient
    private Integer viewCount;
    @Transient
    private String permission;
    private static final long serialVersionUID = 1L;

    @Transient
    private String getFileSizeShow() {
        if (fileSize != null && fileSize > 1024) {
            double kbSize = fileSize * 1.0 / 1024;
            if (kbSize > 1024) {
                double mbSize = kbSize / 1024;
                if (mbSize > 1024) {
                    double gbSize = mbSize / 1024;
                    return String.format("%.1f", gbSize) + "GB";
                }
                return String.format("%.1f", mbSize) + "MB";
            }
            return String.format("%.1f", kbSize) + "KB";
        }
        return fileSize == null ? "0" : fileSize.toString();
    }

    public ZpSpecialFile() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 文件名称
     */
    public String getFileName() {
        return this.fileName;
    }

    /**
     * 文件地址
     */
    public String getFileUrl() {
        return this.fileUrl;
    }

    /**
     * 文件大小
     */
    public Long getFileSize() {
        return this.fileSize;
    }

    /**
     * 文件类型
     */
    public String getFileSuffix() {
        return this.fileSuffix;
    }

    /**
     * 权限
     */
    public Integer getRoleCode() {
        return this.roleCode;
    }

    /**
     * 阅读权限方式：1会员等级，2会员标签；请求缺省时保留原配置。
     */
    public Integer getPermissionType() {
        return this.permissionType;
    }

    public Integer getPermissionTagId() {
        return this.permissionTagId;
    }

    /**
     * 分类Id
     */
    public Integer getTagId() {
        return this.tagId;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 发布状态
     */
    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    public Boolean getOnTop() {
        return this.onTop;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 阅读数量
     */
    public Integer getViewCount() {
        return this.viewCount;
    }

    public String getPermission() {
        return this.permission;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 文件名称
     */
    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    /**
     * 文件地址
     */
    public void setFileUrl(final String fileUrl) {
        this.fileUrl = fileUrl;
    }

    /**
     * 文件大小
     */
    public void setFileSize(final Long fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * 文件类型
     */
    public void setFileSuffix(final String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    /**
     * 权限
     */
    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * 阅读权限方式：1会员等级，2会员标签；请求缺省时保留原配置。
     */
    public void setPermissionType(final Integer permissionType) {
        this.permissionType = permissionType;
    }

    public void setPermissionTagId(final Integer permissionTagId) {
        this.permissionTagId = permissionTagId;
    }

    /**
     * 分类Id
     */
    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 发布状态
     */
    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 阅读数量
     */
    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    public void setPermission(final String permission) {
        this.permission = permission;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpSpecialFile)) return false;
        final ZpSpecialFile other = (ZpSpecialFile) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$fileSize = this.getFileSize();
        final Object other$fileSize = other.getFileSize();
        if (this$fileSize == null ? other$fileSize != null : !this$fileSize.equals(other$fileSize)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$permissionType = this.getPermissionType();
        final Object other$permissionType = other.getPermissionType();
        if (this$permissionType == null ? other$permissionType != null : !this$permissionType.equals(other$permissionType)) return false;
        final Object this$permissionTagId = this.getPermissionTagId();
        final Object other$permissionTagId = other.getPermissionTagId();
        if (this$permissionTagId == null ? other$permissionTagId != null : !this$permissionTagId.equals(other$permissionTagId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileUrl = this.getFileUrl();
        final Object other$fileUrl = other.getFileUrl();
        if (this$fileUrl == null ? other$fileUrl != null : !this$fileUrl.equals(other$fileUrl)) return false;
        final Object this$fileSuffix = this.getFileSuffix();
        final Object other$fileSuffix = other.getFileSuffix();
        if (this$fileSuffix == null ? other$fileSuffix != null : !this$fileSuffix.equals(other$fileSuffix)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$permission = this.getPermission();
        final Object other$permission = other.getPermission();
        if (this$permission == null ? other$permission != null : !this$permission.equals(other$permission)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpSpecialFile;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $fileSize = this.getFileSize();
        result = result * PRIME + ($fileSize == null ? 43 : $fileSize.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $permissionType = this.getPermissionType();
        result = result * PRIME + ($permissionType == null ? 43 : $permissionType.hashCode());
        final Object $permissionTagId = this.getPermissionTagId();
        result = result * PRIME + ($permissionTagId == null ? 43 : $permissionTagId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileUrl = this.getFileUrl();
        result = result * PRIME + ($fileUrl == null ? 43 : $fileUrl.hashCode());
        final Object $fileSuffix = this.getFileSuffix();
        result = result * PRIME + ($fileSuffix == null ? 43 : $fileSuffix.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $permission = this.getPermission();
        result = result * PRIME + ($permission == null ? 43 : $permission.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpSpecialFile(id=" + this.getId() + ", shId=" + this.getShId() + ", fileName=" + this.getFileName() + ", fileUrl=" + this.getFileUrl() + ", fileSize=" + this.getFileSize() + ", fileSuffix=" + this.getFileSuffix() + ", roleCode=" + this.getRoleCode() + ", permissionType=" + this.getPermissionType() + ", permissionTagId=" + this.getPermissionTagId() + ", tagId=" + this.getTagId() + ", sortOrder=" + this.getSortOrder() + ", publishStatus=" + this.getPublishStatus() + ", publishTime=" + this.getPublishTime() + ", onTop=" + this.getOnTop() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", viewCount=" + this.getViewCount() + ", permission=" + this.getPermission() + ")";
    }
}
