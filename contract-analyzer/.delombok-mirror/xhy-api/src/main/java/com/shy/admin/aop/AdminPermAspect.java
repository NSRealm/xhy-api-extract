package com.shy.admin.aop;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.TokenUtils;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import com.shy.db.service.AdminRoleRouteService;
import com.shy.db.service.XhyAdminRoleService;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.beans.PropertyDescriptor;
import java.util.Arrays;
import java.util.List;

/**
 * 管理端页面权限切面。
 * 1. 平台账号（shId=0）、超级管理员、技术支持全放行，与 /chamber/detail 下发给前端的口径一致；
 * 2. 其余账号请求中的 shId 必须等于登录主体的协会：query 参数不一致则拒绝，请求体里的 shId 缺省时以登录主体补齐、
 *    不一致则拒绝，防止拿本协会的权限去读写其他协会数据；
 * 3. 再校验角色聚合出的按钮权限或页面路由是否满足注解声明。
 * 数据范围（分会、跟进人）和目标对象归属仍由各 Service 负责，本切面不替代。
 */
@Aspect
@Component
public class AdminPermAspect {

    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private AdminService adminService;
    @Autowired
    private XhyAdminRoleService adminRoleService;
    @Autowired
    private AdminRoleRouteService adminRoleRouteService;

    @Before("@annotation(adminPerm)")
    public void check(JoinPoint jp, AdminPerm adminPerm) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)) {
            return;
        }
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        XhyAdmin admin = principal == null ? null : adminService.getByUserId(principal.getUserId());
        if (admin == null) {
            throw new NoAuthorityException();
        }
        if (admin.getShId() == 0 || AdminTypeEnum.isSuper(admin.getIsAdmin())) {
            return;
        }
        Integer shId = principal.getShId();
        if (shId == null || shId <= 0) {
            throw new NoAuthorityException();
        }
        bindShId(request, jp.getArgs(), shId);
        // 页面没有独立按钮码时复用当前分会的角色路由，不能用虚构的按钮码代替编辑权限。
        if (StringUtils.isNotBlank(adminPerm.route()) && adminRoleRouteService
                .getRoutersByUserId(shId, admin.getUserId(), principal.getAdminBranch()).stream()
                .noneMatch(route -> Integer.valueOf(1).equals(route.getRouteType())
                        && adminPerm.route().equals(route.getRouting()))) {
            throw new NoAuthorityException();
        }
        // 未声明路由的历史接口仍强制校验按钮码；同时声明时两类权限均须满足。
        if (adminPerm.value().length > 0 || StringUtils.isBlank(adminPerm.route())) {
            List<String> owned = adminRoleService.getEffectiveButtonPermission(shId, admin, principal.getAdminBranch());
            if (Arrays.stream(adminPerm.value()).noneMatch(owned::contains)) {
                throw new NoAuthorityException();
            }
        }
    }

    private void bindShId(HttpServletRequest request, Object[] args, Integer shId) {
        String param = request.getParameter("shId");
        if (StringUtils.isNotBlank(param) && !String.valueOf(shId).equals(param.trim())) {
            throw new NoAuthorityException();
        }
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            PropertyDescriptor pd = BeanUtils.getPropertyDescriptor(arg.getClass(), "shId");
            if (pd == null || pd.getReadMethod() == null || pd.getWriteMethod() == null
                    || !Integer.class.equals(pd.getPropertyType())) {
                continue;
            }
            BeanWrapper wrapper = new BeanWrapperImpl(arg);
            Object value = wrapper.getPropertyValue("shId");
            if (value == null) {
                wrapper.setPropertyValue("shId", shId);
            } else if (!shId.equals(value)) {
                throw new NoAuthorityException();
            }
        }
    }
}
