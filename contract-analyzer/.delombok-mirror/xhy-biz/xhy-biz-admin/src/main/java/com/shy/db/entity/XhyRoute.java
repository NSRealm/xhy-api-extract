package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_route`")
public class XhyRoute implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 父级菜单id，0为顶级菜单
     */
    @Column(name = "`parent_id`")
    private Integer parentId;
    @Column(name = "`path_name`")
    private String pathName;
    @Column(name = "`routing`")
    private String routing;
    /**
     * 入驻商会是否可用
     */
    @Column(name = "`settle_show`")
    private Boolean settleShow;
    /**
     * 菜单可用级别 0标准版 1高级版 2旗舰版 3插件
     */
    @Column(name = "`menu_level`")
    private Byte menuLevel;
    /**
     * 该路由的类型 1：console路由 2：mms的路由
     */
    @Column(name = "`route_type`")
    private Integer routeType;
    /**
     * mms路由的类型 1：个人会员 2：单位会员 3：通用
     */
    @Column(name = "`mms_route_type`")
    private Integer mmsRouteType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyRoute() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 父级菜单id，0为顶级菜单
     */
    public Integer getParentId() {
        return this.parentId;
    }

    public String getPathName() {
        return this.pathName;
    }

    public String getRouting() {
        return this.routing;
    }

    /**
     * 入驻商会是否可用
     */
    public Boolean getSettleShow() {
        return this.settleShow;
    }

    /**
     * 菜单可用级别 0标准版 1高级版 2旗舰版 3插件
     */
    public Byte getMenuLevel() {
        return this.menuLevel;
    }

    /**
     * 该路由的类型 1：console路由 2：mms的路由
     */
    public Integer getRouteType() {
        return this.routeType;
    }

    /**
     * mms路由的类型 1：个人会员 2：单位会员 3：通用
     */
    public Integer getMmsRouteType() {
        return this.mmsRouteType;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 父级菜单id，0为顶级菜单
     */
    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    public void setPathName(final String pathName) {
        this.pathName = pathName;
    }

    public void setRouting(final String routing) {
        this.routing = routing;
    }

    /**
     * 入驻商会是否可用
     */
    public void setSettleShow(final Boolean settleShow) {
        this.settleShow = settleShow;
    }

    /**
     * 菜单可用级别 0标准版 1高级版 2旗舰版 3插件
     */
    public void setMenuLevel(final Byte menuLevel) {
        this.menuLevel = menuLevel;
    }

    /**
     * 该路由的类型 1：console路由 2：mms的路由
     */
    public void setRouteType(final Integer routeType) {
        this.routeType = routeType;
    }

    /**
     * mms路由的类型 1：个人会员 2：单位会员 3：通用
     */
    public void setMmsRouteType(final Integer mmsRouteType) {
        this.mmsRouteType = mmsRouteType;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyRoute)) return false;
        final XhyRoute other = (XhyRoute) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$settleShow = this.getSettleShow();
        final Object other$settleShow = other.getSettleShow();
        if (this$settleShow == null ? other$settleShow != null : !this$settleShow.equals(other$settleShow)) return false;
        final Object this$menuLevel = this.getMenuLevel();
        final Object other$menuLevel = other.getMenuLevel();
        if (this$menuLevel == null ? other$menuLevel != null : !this$menuLevel.equals(other$menuLevel)) return false;
        final Object this$routeType = this.getRouteType();
        final Object other$routeType = other.getRouteType();
        if (this$routeType == null ? other$routeType != null : !this$routeType.equals(other$routeType)) return false;
        final Object this$mmsRouteType = this.getMmsRouteType();
        final Object other$mmsRouteType = other.getMmsRouteType();
        if (this$mmsRouteType == null ? other$mmsRouteType != null : !this$mmsRouteType.equals(other$mmsRouteType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$pathName = this.getPathName();
        final Object other$pathName = other.getPathName();
        if (this$pathName == null ? other$pathName != null : !this$pathName.equals(other$pathName)) return false;
        final Object this$routing = this.getRouting();
        final Object other$routing = other.getRouting();
        if (this$routing == null ? other$routing != null : !this$routing.equals(other$routing)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyRoute;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $settleShow = this.getSettleShow();
        result = result * PRIME + ($settleShow == null ? 43 : $settleShow.hashCode());
        final Object $menuLevel = this.getMenuLevel();
        result = result * PRIME + ($menuLevel == null ? 43 : $menuLevel.hashCode());
        final Object $routeType = this.getRouteType();
        result = result * PRIME + ($routeType == null ? 43 : $routeType.hashCode());
        final Object $mmsRouteType = this.getMmsRouteType();
        result = result * PRIME + ($mmsRouteType == null ? 43 : $mmsRouteType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $pathName = this.getPathName();
        result = result * PRIME + ($pathName == null ? 43 : $pathName.hashCode());
        final Object $routing = this.getRouting();
        result = result * PRIME + ($routing == null ? 43 : $routing.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyRoute(id=" + this.getId() + ", parentId=" + this.getParentId() + ", pathName=" + this.getPathName() + ", routing=" + this.getRouting() + ", settleShow=" + this.getSettleShow() + ", menuLevel=" + this.getMenuLevel() + ", routeType=" + this.getRouteType() + ", mmsRouteType=" + this.getMmsRouteType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
