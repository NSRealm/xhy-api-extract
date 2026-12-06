package com.shy.db.dto;

import java.util.List;

public class MmsRouteDto {
    private Long chamberMmsRouteId;
    private String name;
    private String routeName;
    private String routePath;
    //是否显示路由对应的菜单栏
    private Boolean onShow;
    //1-个人会员 2-单位会员 3-通用
    private Integer type;
    // 0 或者 null: 默认 1: 拓展
    private Integer isExtend;
    /**
     * 菜单绑定的栏目id 目前是会员投稿专用
     */
    private Integer categoryId;
    /**
     * 文章id
     */
    private Integer articleId;
    private List<MmsRouteDto> children;

    public MmsRouteDto() {
    }

    public Long getChamberMmsRouteId() {
        return this.chamberMmsRouteId;
    }

    public String getName() {
        return this.name;
    }

    public String getRouteName() {
        return this.routeName;
    }

    public String getRoutePath() {
        return this.routePath;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getIsExtend() {
        return this.isExtend;
    }

    /**
     * 菜单绑定的栏目id 目前是会员投稿专用
     */
    public Integer getCategoryId() {
        return this.categoryId;
    }

    /**
     * 文章id
     */
    public Integer getArticleId() {
        return this.articleId;
    }

    public List<MmsRouteDto> getChildren() {
        return this.children;
    }

    public void setChamberMmsRouteId(final Long chamberMmsRouteId) {
        this.chamberMmsRouteId = chamberMmsRouteId;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setRouteName(final String routeName) {
        this.routeName = routeName;
    }

    public void setRoutePath(final String routePath) {
        this.routePath = routePath;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setIsExtend(final Integer isExtend) {
        this.isExtend = isExtend;
    }

    /**
     * 菜单绑定的栏目id 目前是会员投稿专用
     */
    public void setCategoryId(final Integer categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 文章id
     */
    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    public void setChildren(final List<MmsRouteDto> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MmsRouteDto)) return false;
        final MmsRouteDto other = (MmsRouteDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$chamberMmsRouteId = this.getChamberMmsRouteId();
        final Object other$chamberMmsRouteId = other.getChamberMmsRouteId();
        if (this$chamberMmsRouteId == null ? other$chamberMmsRouteId != null : !this$chamberMmsRouteId.equals(other$chamberMmsRouteId)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$isExtend = this.getIsExtend();
        final Object other$isExtend = other.getIsExtend();
        if (this$isExtend == null ? other$isExtend != null : !this$isExtend.equals(other$isExtend)) return false;
        final Object this$categoryId = this.getCategoryId();
        final Object other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !this$categoryId.equals(other$categoryId)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$routeName = this.getRouteName();
        final Object other$routeName = other.getRouteName();
        if (this$routeName == null ? other$routeName != null : !this$routeName.equals(other$routeName)) return false;
        final Object this$routePath = this.getRoutePath();
        final Object other$routePath = other.getRoutePath();
        if (this$routePath == null ? other$routePath != null : !this$routePath.equals(other$routePath)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MmsRouteDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $chamberMmsRouteId = this.getChamberMmsRouteId();
        result = result * PRIME + ($chamberMmsRouteId == null ? 43 : $chamberMmsRouteId.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $isExtend = this.getIsExtend();
        result = result * PRIME + ($isExtend == null ? 43 : $isExtend.hashCode());
        final Object $categoryId = this.getCategoryId();
        result = result * PRIME + ($categoryId == null ? 43 : $categoryId.hashCode());
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $routeName = this.getRouteName();
        result = result * PRIME + ($routeName == null ? 43 : $routeName.hashCode());
        final Object $routePath = this.getRoutePath();
        result = result * PRIME + ($routePath == null ? 43 : $routePath.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MmsRouteDto(chamberMmsRouteId=" + this.getChamberMmsRouteId() + ", name=" + this.getName() + ", routeName=" + this.getRouteName() + ", routePath=" + this.getRoutePath() + ", onShow=" + this.getOnShow() + ", type=" + this.getType() + ", isExtend=" + this.getIsExtend() + ", categoryId=" + this.getCategoryId() + ", articleId=" + this.getArticleId() + ", children=" + this.getChildren() + ")";
    }
}
