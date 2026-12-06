package com.shy.db.vo;

import com.shy.db.entity.XhyAdminRole;
import com.shy.db.entity.XhyRoute;
import java.util.List;

public class AdminRouteVo {
    /**
     * 管理员角色
     */
    private XhyAdminRole adminRole;
    /**
     * 管理员角色的路由
     */
    private List<RoleRoute> roleRoutes;
    /**
     * 路由id 新增或修改管理角色时接收路由 id
     */
    private List<Integer> routes;


    public static class RoleRoute {
        /**
         * 父级路由
         */
        private XhyRoute parentMenu;
        /**
         * 子集路由
         */
        private List<XhyRoute> sonMenu;

        public void setParentMenu(final XhyRoute parentMenu) {
            this.parentMenu = parentMenu;
        }

        public void setSonMenu(final List<XhyRoute> sonMenu) {
            this.sonMenu = sonMenu;
        }

        public XhyRoute getParentMenu() {
            return this.parentMenu;
        }

        public List<XhyRoute> getSonMenu() {
            return this.sonMenu;
        }
    }

    /**
     * 管理员角色
     */
    public void setAdminRole(final XhyAdminRole adminRole) {
        this.adminRole = adminRole;
    }

    /**
     * 管理员角色的路由
     */
    public void setRoleRoutes(final List<RoleRoute> roleRoutes) {
        this.roleRoutes = roleRoutes;
    }

    /**
     * 路由id 新增或修改管理角色时接收路由 id
     */
    public void setRoutes(final List<Integer> routes) {
        this.routes = routes;
    }

    /**
     * 管理员角色
     */
    public XhyAdminRole getAdminRole() {
        return this.adminRole;
    }

    /**
     * 管理员角色的路由
     */
    public List<RoleRoute> getRoleRoutes() {
        return this.roleRoutes;
    }

    /**
     * 路由id 新增或修改管理角色时接收路由 id
     */
    public List<Integer> getRoutes() {
        return this.routes;
    }
}
