package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_chamber_mms_route`")
public class XhyChamberMmsRoute implements Serializable {
    /**
     * 主键自增
     */
    @Id
    @Column(name = "`id`")
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 父级菜单id，0为顶级菜单
     */
    @Column(name = "`parent_id`")
    private Long parentId;

    /**
     * 自定义的路由名称
     */
    @Column(name = "`name`")
    private String name;

    /**
     * 路由的默认名称
     */
    @Column(name = "`route_name`")
    private String routeName;

    /**
     * 路由的路径
     */
    @Column(name = "`route_path`")
    private String routePath;

    /**
     * xhy_route路由表id
     */
    @Column(name = "`route_id`")
    private Integer routeId;

    /**
     * 菜单绑定的栏目id 目前是会员投稿专用
     */
    @Column(name = "`category_id`")
    private Integer categoryId;

    /**
     * 文章id
     */
    @Column(name = "`article_id`")
    private Integer articleId;

    /**
     * 是否是拓展的路由 0: 默认 1: 拓展
     */
    @Column(name = "`is_extend`")
    private Integer isExtend;

    /**
     * 是否显示该路由的菜单栏
     */
    @Column(name = "`on_show`")
    private Boolean onShow;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键自增
     *
     * @return id - 主键自增
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键自增
     *
     * @param id 主键自增
     */
    public void setId(Long id) {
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
     * 获取父级菜单id，0为顶级菜单
     *
     * @return parent_id - 父级菜单id，0为顶级菜单
     */
    public Long getParentId() {
        return parentId;
    }

    /**
     * 设置父级菜单id，0为顶级菜单
     *
     * @param parentId 父级菜单id，0为顶级菜单
     */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 获取自定义的路由名称
     *
     * @return name - 自定义的路由名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置自定义的路由名称
     *
     * @param name 自定义的路由名称
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getRoutePath() {
        return routePath;
    }

    public void setRoutePath(String routePath) {
        this.routePath = routePath;
    }

    /**
     * 获取xhy_route路由表id
     *
     * @return route_id - xhy_route路由表id
     */
    public Integer getRouteId() {
        return routeId;
    }

    /**
     * 设置xhy_route路由表id
     *
     * @param routeId xhy_route路由表id
     */
    public void setRouteId(Integer routeId) {
        this.routeId = routeId;
    }

    /**
     * 获取菜单绑定的栏目id 目前是会员投稿专用
     *
     * @return category_id - 菜单绑定的栏目id 目前是会员投稿专用
     */
    public Integer getCategoryId() {
        return categoryId;
    }

    /**
     * 设置菜单绑定的栏目id 目前是会员投稿专用
     *
     * @param categoryId 菜单绑定的栏目id 目前是会员投稿专用
     */
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 获取文章id
     *
     * @return article_id - 文章id
     */
    public Integer getArticleId() {
        return articleId;
    }

    /**
     * 设置文章id
     *
     * @param articleId 文章id
     */
    public void setArticleId(Integer articleId) {
        this.articleId = articleId;
    }

    /**
     * 获取是否是拓展的路由 0: 默认 1: 拓展
     *
     * @return is_extend - 是否是拓展的路由 0: 默认 1: 拓展
     */
    public Integer getIsExtend() {
        return isExtend;
    }

    /**
     * 设置是否是拓展的路由 0: 默认 1: 拓展
     *
     * @param isExtend 是否是拓展的路由 0: 默认 1: 拓展
     */
    public void setIsExtend(Integer isExtend) {
        this.isExtend = isExtend;
    }

    /**
     * 获取是否显示该路由的菜单栏
     *
     * @return on_show - 是否显示该路由的菜单栏
     */
    public Boolean getOnShow() {
        return onShow;
    }

    /**
     * 设置是否显示该路由的菜单栏
     *
     * @param onShow 是否显示该路由的菜单栏
     */
    public void setOnShow(Boolean onShow) {
        this.onShow = onShow;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取逻辑删除
     *
     * @return deleted - 逻辑删除
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * 设置逻辑删除
     *
     * @param deleted 逻辑删除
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
        sb.append(", parentId=").append(parentId);
        sb.append(", name=").append(name);
        sb.append(", routeId=").append(routeId);
        sb.append(", categoryId=").append(categoryId);
        sb.append(", articleId=").append(articleId);
        sb.append(", isExtend=").append(isExtend);
        sb.append(", onShow=").append(onShow);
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
        XhyChamberMmsRoute other = (XhyChamberMmsRoute) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getParentId() == null ? other.getParentId() == null : this.getParentId().equals(other.getParentId()))
                && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
                && (this.getRouteId() == null ? other.getRouteId() == null : this.getRouteId().equals(other.getRouteId()))
                && (this.getCategoryId() == null ? other.getCategoryId() == null : this.getCategoryId().equals(other.getCategoryId()))
                && (this.getArticleId() == null ? other.getArticleId() == null : this.getArticleId().equals(other.getArticleId()))
                && (this.getIsExtend() == null ? other.getIsExtend() == null : this.getIsExtend().equals(other.getIsExtend()))
                && (this.getOnShow() == null ? other.getOnShow() == null : this.getOnShow().equals(other.getOnShow()))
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
        result = prime * result + ((getParentId() == null) ? 0 : getParentId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getRouteId() == null) ? 0 : getRouteId().hashCode());
        result = prime * result + ((getCategoryId() == null) ? 0 : getCategoryId().hashCode());
        result = prime * result + ((getArticleId() == null) ? 0 : getArticleId().hashCode());
        result = prime * result + ((getIsExtend() == null) ? 0 : getIsExtend().hashCode());
        result = prime * result + ((getOnShow() == null) ? 0 : getOnShow().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}