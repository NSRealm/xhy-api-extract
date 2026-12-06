package com.shy.common.bo;

import java.util.Date;

public class ChamberBranchBo {
    private Integer id;
    private Integer shId;
    /**
     * 分会名字
     */
    private String branchName;
    /**
     * 分会名字
     */
    private String branchLogo;
    /**
     * 预留，上下移动
     */
    private Integer sortOrder;
    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会
     */
    private Integer branchType;
    private String branchAddress;
    /**
     * 分会简介
     */
    private String introduction;
    private String branchCert;
    /**
     * 预留字段，1-上线0-下线
     */
    private Integer upline;
    private Integer tagId;
    /**
     * 是否软删除1表示删除
     */
    private Integer deleted;
    private Date createTime;
    private String appPath;
    private Date updateTime;
    private String appId;
    private String tags;
    private String branchClass;
    private Integer type;
    private String president;
    private String presidentUnit;
    /**
     * 商会标签（目前只有入驻商会有）
     */
    private String classificationTags;
    /**
     * 商会标签id（目前只有入驻商会有）
     */
    private String classificationIds;
    private String parentId;
    private String sonId;
    private String tagName;

    public ChamberBranchBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分会名字
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 分会名字
     */
    public String getBranchLogo() {
        return this.branchLogo;
    }

    /**
     * 预留，上下移动
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会
     */
    public Integer getBranchType() {
        return this.branchType;
    }

    public String getBranchAddress() {
        return this.branchAddress;
    }

    /**
     * 分会简介
     */
    public String getIntroduction() {
        return this.introduction;
    }

    public String getBranchCert() {
        return this.branchCert;
    }

    /**
     * 预留字段，1-上线0-下线
     */
    public Integer getUpline() {
        return this.upline;
    }

    public Integer getTagId() {
        return this.tagId;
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

    public String getAppPath() {
        return this.appPath;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getTags() {
        return this.tags;
    }

    public String getBranchClass() {
        return this.branchClass;
    }

    public Integer getType() {
        return this.type;
    }

    public String getPresident() {
        return this.president;
    }

    public String getPresidentUnit() {
        return this.presidentUnit;
    }

    /**
     * 商会标签（目前只有入驻商会有）
     */
    public String getClassificationTags() {
        return this.classificationTags;
    }

    /**
     * 商会标签id（目前只有入驻商会有）
     */
    public String getClassificationIds() {
        return this.classificationIds;
    }

    public String getParentId() {
        return this.parentId;
    }

    public String getSonId() {
        return this.sonId;
    }

    public String getTagName() {
        return this.tagName;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分会名字
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 分会名字
     */
    public void setBranchLogo(final String branchLogo) {
        this.branchLogo = branchLogo;
    }

    /**
     * 预留，上下移动
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会
     */
    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    public void setBranchAddress(final String branchAddress) {
        this.branchAddress = branchAddress;
    }

    /**
     * 分会简介
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    public void setBranchCert(final String branchCert) {
        this.branchCert = branchCert;
    }

    /**
     * 预留字段，1-上线0-下线
     */
    public void setUpline(final Integer upline) {
        this.upline = upline;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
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

    public void setAppPath(final String appPath) {
        this.appPath = appPath;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setTags(final String tags) {
        this.tags = tags;
    }

    public void setBranchClass(final String branchClass) {
        this.branchClass = branchClass;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setPresident(final String president) {
        this.president = president;
    }

    public void setPresidentUnit(final String presidentUnit) {
        this.presidentUnit = presidentUnit;
    }

    /**
     * 商会标签（目前只有入驻商会有）
     */
    public void setClassificationTags(final String classificationTags) {
        this.classificationTags = classificationTags;
    }

    /**
     * 商会标签id（目前只有入驻商会有）
     */
    public void setClassificationIds(final String classificationIds) {
        this.classificationIds = classificationIds;
    }

    public void setParentId(final String parentId) {
        this.parentId = parentId;
    }

    public void setSonId(final String sonId) {
        this.sonId = sonId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberBranchBo)) return false;
        final ChamberBranchBo other = (ChamberBranchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$upline = this.getUpline();
        final Object other$upline = other.getUpline();
        if (this$upline == null ? other$upline != null : !this$upline.equals(other$upline)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$branchLogo = this.getBranchLogo();
        final Object other$branchLogo = other.getBranchLogo();
        if (this$branchLogo == null ? other$branchLogo != null : !this$branchLogo.equals(other$branchLogo)) return false;
        final Object this$branchAddress = this.getBranchAddress();
        final Object other$branchAddress = other.getBranchAddress();
        if (this$branchAddress == null ? other$branchAddress != null : !this$branchAddress.equals(other$branchAddress)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        final Object this$branchCert = this.getBranchCert();
        final Object other$branchCert = other.getBranchCert();
        if (this$branchCert == null ? other$branchCert != null : !this$branchCert.equals(other$branchCert)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$appPath = this.getAppPath();
        final Object other$appPath = other.getAppPath();
        if (this$appPath == null ? other$appPath != null : !this$appPath.equals(other$appPath)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$tags = this.getTags();
        final Object other$tags = other.getTags();
        if (this$tags == null ? other$tags != null : !this$tags.equals(other$tags)) return false;
        final Object this$branchClass = this.getBranchClass();
        final Object other$branchClass = other.getBranchClass();
        if (this$branchClass == null ? other$branchClass != null : !this$branchClass.equals(other$branchClass)) return false;
        final Object this$president = this.getPresident();
        final Object other$president = other.getPresident();
        if (this$president == null ? other$president != null : !this$president.equals(other$president)) return false;
        final Object this$presidentUnit = this.getPresidentUnit();
        final Object other$presidentUnit = other.getPresidentUnit();
        if (this$presidentUnit == null ? other$presidentUnit != null : !this$presidentUnit.equals(other$presidentUnit)) return false;
        final Object this$classificationTags = this.getClassificationTags();
        final Object other$classificationTags = other.getClassificationTags();
        if (this$classificationTags == null ? other$classificationTags != null : !this$classificationTags.equals(other$classificationTags)) return false;
        final Object this$classificationIds = this.getClassificationIds();
        final Object other$classificationIds = other.getClassificationIds();
        if (this$classificationIds == null ? other$classificationIds != null : !this$classificationIds.equals(other$classificationIds)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$sonId = this.getSonId();
        final Object other$sonId = other.getSonId();
        if (this$sonId == null ? other$sonId != null : !this$sonId.equals(other$sonId)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberBranchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $upline = this.getUpline();
        result = result * PRIME + ($upline == null ? 43 : $upline.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $branchLogo = this.getBranchLogo();
        result = result * PRIME + ($branchLogo == null ? 43 : $branchLogo.hashCode());
        final Object $branchAddress = this.getBranchAddress();
        result = result * PRIME + ($branchAddress == null ? 43 : $branchAddress.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        final Object $branchCert = this.getBranchCert();
        result = result * PRIME + ($branchCert == null ? 43 : $branchCert.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $appPath = this.getAppPath();
        result = result * PRIME + ($appPath == null ? 43 : $appPath.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $tags = this.getTags();
        result = result * PRIME + ($tags == null ? 43 : $tags.hashCode());
        final Object $branchClass = this.getBranchClass();
        result = result * PRIME + ($branchClass == null ? 43 : $branchClass.hashCode());
        final Object $president = this.getPresident();
        result = result * PRIME + ($president == null ? 43 : $president.hashCode());
        final Object $presidentUnit = this.getPresidentUnit();
        result = result * PRIME + ($presidentUnit == null ? 43 : $presidentUnit.hashCode());
        final Object $classificationTags = this.getClassificationTags();
        result = result * PRIME + ($classificationTags == null ? 43 : $classificationTags.hashCode());
        final Object $classificationIds = this.getClassificationIds();
        result = result * PRIME + ($classificationIds == null ? 43 : $classificationIds.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $sonId = this.getSonId();
        result = result * PRIME + ($sonId == null ? 43 : $sonId.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberBranchBo(id=" + this.getId() + ", shId=" + this.getShId() + ", branchName=" + this.getBranchName() + ", branchLogo=" + this.getBranchLogo() + ", sortOrder=" + this.getSortOrder() + ", branchType=" + this.getBranchType() + ", branchAddress=" + this.getBranchAddress() + ", introduction=" + this.getIntroduction() + ", branchCert=" + this.getBranchCert() + ", upline=" + this.getUpline() + ", tagId=" + this.getTagId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", appPath=" + this.getAppPath() + ", updateTime=" + this.getUpdateTime() + ", appId=" + this.getAppId() + ", tags=" + this.getTags() + ", branchClass=" + this.getBranchClass() + ", type=" + this.getType() + ", president=" + this.getPresident() + ", presidentUnit=" + this.getPresidentUnit() + ", classificationTags=" + this.getClassificationTags() + ", classificationIds=" + this.getClassificationIds() + ", parentId=" + this.getParentId() + ", sonId=" + this.getSonId() + ", tagName=" + this.getTagName() + ")";
    }
}
