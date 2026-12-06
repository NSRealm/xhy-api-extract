package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_periodical`")
public class ZpPeriodical implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 标题
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 标题配图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * PDF存放在cos上面的路径
     */
    @Column(name = "`resource_path`")
    private String resourcePath;
    /**
     * 1-已发布
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    /**
     * 发布时间，或上线时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    @Column(name = "`is_top`")
    private Integer isTop;
    /**
     * 小程序码
     */
    @Column(name = "`wx_code`")
    private String wxCode;
    @Column(name = "`pdf_img`")
    private String pdfImg;
    /**
     * 是否预览
     */
    @Column(name = "`has_preview`")
    private Integer hasPreview;
    /**
     * 是否同步到公众号
     */
    @Column(name = "`has_sync`")
    private Integer hasSync;
    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    @Column(name = "`console_flag`")
    private Integer consoleFlag;
    /**
     * 可看的范围
     */
    @Column(name = "`role_code`")
    private Integer roleCode;
    /**
     * 是否严格限定可看
     */
    @Column(name = "`strict_limit`")
    private Integer strictLimit;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`create_user`")
    private String createUser;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`update_user`")
    private String updateUser;
    @Column(name = "tag_id")
    private Integer tagId;
    @Transient
    private String tagName;
    @Transient
    private Integer viewCount;
    @Transient
    private String permission;
    private static final long serialVersionUID = 1L;

    public ZpPeriodical() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 标题配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * PDF存放在cos上面的路径
     */
    public String getResourcePath() {
        return this.resourcePath;
    }

    /**
     * 1-已发布
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    public Integer getIsTop() {
        return this.isTop;
    }

    /**
     * 小程序码
     */
    public String getWxCode() {
        return this.wxCode;
    }

    public String getPdfImg() {
        return this.pdfImg;
    }

    /**
     * 是否预览
     */
    public Integer getHasPreview() {
        return this.hasPreview;
    }

    /**
     * 是否同步到公众号
     */
    public Integer getHasSync() {
        return this.hasSync;
    }

    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    public Integer getConsoleFlag() {
        return this.consoleFlag;
    }

    /**
     * 可看的范围
     */
    public Integer getRoleCode() {
        return this.roleCode;
    }

    /**
     * 是否严格限定可看
     */
    public Integer getStrictLimit() {
        return this.strictLimit;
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

    public String getCreateUser() {
        return this.createUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public String getTagName() {
        return this.tagName;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public String getPermission() {
        return this.permission;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 标题配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * PDF存放在cos上面的路径
     */
    public void setResourcePath(final String resourcePath) {
        this.resourcePath = resourcePath;
    }

    /**
     * 1-已发布
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 发布时间，或上线时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    public void setIsTop(final Integer isTop) {
        this.isTop = isTop;
    }

    /**
     * 小程序码
     */
    public void setWxCode(final String wxCode) {
        this.wxCode = wxCode;
    }

    public void setPdfImg(final String pdfImg) {
        this.pdfImg = pdfImg;
    }

    /**
     * 是否预览
     */
    public void setHasPreview(final Integer hasPreview) {
        this.hasPreview = hasPreview;
    }

    /**
     * 是否同步到公众号
     */
    public void setHasSync(final Integer hasSync) {
        this.hasSync = hasSync;
    }

    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    public void setConsoleFlag(final Integer consoleFlag) {
        this.consoleFlag = consoleFlag;
    }

    /**
     * 可看的范围
     */
    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * 是否严格限定可看
     */
    public void setStrictLimit(final Integer strictLimit) {
        this.strictLimit = strictLimit;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    public void setPermission(final String permission) {
        this.permission = permission;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpPeriodical)) return false;
        final ZpPeriodical other = (ZpPeriodical) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$isTop = this.getIsTop();
        final Object other$isTop = other.getIsTop();
        if (this$isTop == null ? other$isTop != null : !this$isTop.equals(other$isTop)) return false;
        final Object this$hasPreview = this.getHasPreview();
        final Object other$hasPreview = other.getHasPreview();
        if (this$hasPreview == null ? other$hasPreview != null : !this$hasPreview.equals(other$hasPreview)) return false;
        final Object this$hasSync = this.getHasSync();
        final Object other$hasSync = other.getHasSync();
        if (this$hasSync == null ? other$hasSync != null : !this$hasSync.equals(other$hasSync)) return false;
        final Object this$consoleFlag = this.getConsoleFlag();
        final Object other$consoleFlag = other.getConsoleFlag();
        if (this$consoleFlag == null ? other$consoleFlag != null : !this$consoleFlag.equals(other$consoleFlag)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$strictLimit = this.getStrictLimit();
        final Object other$strictLimit = other.getStrictLimit();
        if (this$strictLimit == null ? other$strictLimit != null : !this$strictLimit.equals(other$strictLimit)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$resourcePath = this.getResourcePath();
        final Object other$resourcePath = other.getResourcePath();
        if (this$resourcePath == null ? other$resourcePath != null : !this$resourcePath.equals(other$resourcePath)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$wxCode = this.getWxCode();
        final Object other$wxCode = other.getWxCode();
        if (this$wxCode == null ? other$wxCode != null : !this$wxCode.equals(other$wxCode)) return false;
        final Object this$pdfImg = this.getPdfImg();
        final Object other$pdfImg = other.getPdfImg();
        if (this$pdfImg == null ? other$pdfImg != null : !this$pdfImg.equals(other$pdfImg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$permission = this.getPermission();
        final Object other$permission = other.getPermission();
        if (this$permission == null ? other$permission != null : !this$permission.equals(other$permission)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpPeriodical;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $isTop = this.getIsTop();
        result = result * PRIME + ($isTop == null ? 43 : $isTop.hashCode());
        final Object $hasPreview = this.getHasPreview();
        result = result * PRIME + ($hasPreview == null ? 43 : $hasPreview.hashCode());
        final Object $hasSync = this.getHasSync();
        result = result * PRIME + ($hasSync == null ? 43 : $hasSync.hashCode());
        final Object $consoleFlag = this.getConsoleFlag();
        result = result * PRIME + ($consoleFlag == null ? 43 : $consoleFlag.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $strictLimit = this.getStrictLimit();
        result = result * PRIME + ($strictLimit == null ? 43 : $strictLimit.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $resourcePath = this.getResourcePath();
        result = result * PRIME + ($resourcePath == null ? 43 : $resourcePath.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $wxCode = this.getWxCode();
        result = result * PRIME + ($wxCode == null ? 43 : $wxCode.hashCode());
        final Object $pdfImg = this.getPdfImg();
        result = result * PRIME + ($pdfImg == null ? 43 : $pdfImg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $permission = this.getPermission();
        result = result * PRIME + ($permission == null ? 43 : $permission.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpPeriodical(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", resourcePath=" + this.getResourcePath() + ", publishStatus=" + this.getPublishStatus() + ", publishTime=" + this.getPublishTime() + ", isTop=" + this.getIsTop() + ", wxCode=" + this.getWxCode() + ", pdfImg=" + this.getPdfImg() + ", hasPreview=" + this.getHasPreview() + ", hasSync=" + this.getHasSync() + ", consoleFlag=" + this.getConsoleFlag() + ", roleCode=" + this.getRoleCode() + ", strictLimit=" + this.getStrictLimit() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", createUser=" + this.getCreateUser() + ", updateTime=" + this.getUpdateTime() + ", updateUser=" + this.getUpdateUser() + ", tagId=" + this.getTagId() + ", tagName=" + this.getTagName() + ", viewCount=" + this.getViewCount() + ", permission=" + this.getPermission() + ")";
    }
}
