package com.shy.db.dto;

import com.shy.common.dto.IconOtherSet;
import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotNull;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/23
 */
public class HomeIconDto implements TenantShIdBody {
    private Integer id;
    private Integer shId;
    private String typeName;
    private String pagePath;
    private String imageUrl;
    private Boolean online;
    private Integer sortOrder;
    private String iconName;
    private Integer iconType;
    private Integer location;
    private String disclaimer;
    private String iconClass;
    /**
     * 工具栏绑定的主体id
     */
    private Long subjectId;
    @NotNull(message = "otherSet不能为空")
    private IconOtherSet otherSet;

    public HomeIconDto() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public String getPagePath() {
        return this.pagePath;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public Boolean getOnline() {
        return this.online;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public String getIconName() {
        return this.iconName;
    }

    public Integer getIconType() {
        return this.iconType;
    }

    public Integer getLocation() {
        return this.location;
    }

    public String getDisclaimer() {
        return this.disclaimer;
    }

    public String getIconClass() {
        return this.iconClass;
    }

    /**
     * 工具栏绑定的主体id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    public IconOtherSet getOtherSet() {
        return this.otherSet;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    public void setImageUrl(final String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setOnline(final Boolean online) {
        this.online = online;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setIconName(final String iconName) {
        this.iconName = iconName;
    }

    public void setIconType(final Integer iconType) {
        this.iconType = iconType;
    }

    public void setLocation(final Integer location) {
        this.location = location;
    }

    public void setDisclaimer(final String disclaimer) {
        this.disclaimer = disclaimer;
    }

    public void setIconClass(final String iconClass) {
        this.iconClass = iconClass;
    }

    /**
     * 工具栏绑定的主体id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setOtherSet(final IconOtherSet otherSet) {
        this.otherSet = otherSet;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof HomeIconDto)) return false;
        final HomeIconDto other = (HomeIconDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$iconType = this.getIconType();
        final Object other$iconType = other.getIconType();
        if (this$iconType == null ? other$iconType != null : !this$iconType.equals(other$iconType)) return false;
        final Object this$location = this.getLocation();
        final Object other$location = other.getLocation();
        if (this$location == null ? other$location != null : !this$location.equals(other$location)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$imageUrl = this.getImageUrl();
        final Object other$imageUrl = other.getImageUrl();
        if (this$imageUrl == null ? other$imageUrl != null : !this$imageUrl.equals(other$imageUrl)) return false;
        final Object this$iconName = this.getIconName();
        final Object other$iconName = other.getIconName();
        if (this$iconName == null ? other$iconName != null : !this$iconName.equals(other$iconName)) return false;
        final Object this$disclaimer = this.getDisclaimer();
        final Object other$disclaimer = other.getDisclaimer();
        if (this$disclaimer == null ? other$disclaimer != null : !this$disclaimer.equals(other$disclaimer)) return false;
        final Object this$iconClass = this.getIconClass();
        final Object other$iconClass = other.getIconClass();
        if (this$iconClass == null ? other$iconClass != null : !this$iconClass.equals(other$iconClass)) return false;
        final Object this$otherSet = this.getOtherSet();
        final Object other$otherSet = other.getOtherSet();
        if (this$otherSet == null ? other$otherSet != null : !this$otherSet.equals(other$otherSet)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof HomeIconDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $iconType = this.getIconType();
        result = result * PRIME + ($iconType == null ? 43 : $iconType.hashCode());
        final Object $location = this.getLocation();
        result = result * PRIME + ($location == null ? 43 : $location.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $imageUrl = this.getImageUrl();
        result = result * PRIME + ($imageUrl == null ? 43 : $imageUrl.hashCode());
        final Object $iconName = this.getIconName();
        result = result * PRIME + ($iconName == null ? 43 : $iconName.hashCode());
        final Object $disclaimer = this.getDisclaimer();
        result = result * PRIME + ($disclaimer == null ? 43 : $disclaimer.hashCode());
        final Object $iconClass = this.getIconClass();
        result = result * PRIME + ($iconClass == null ? 43 : $iconClass.hashCode());
        final Object $otherSet = this.getOtherSet();
        result = result * PRIME + ($otherSet == null ? 43 : $otherSet.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "HomeIconDto(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", pagePath=" + this.getPagePath() + ", imageUrl=" + this.getImageUrl() + ", online=" + this.getOnline() + ", sortOrder=" + this.getSortOrder() + ", iconName=" + this.getIconName() + ", iconType=" + this.getIconType() + ", location=" + this.getLocation() + ", disclaimer=" + this.getDisclaimer() + ", iconClass=" + this.getIconClass() + ", subjectId=" + this.getSubjectId() + ", otherSet=" + this.getOtherSet() + ")";
    }
}
