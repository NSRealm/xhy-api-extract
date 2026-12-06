package com.shy.wx.aop;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpRoleResource;
import com.shy.common.enums.ResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import com.shy.common.annotation.RoleLimit;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * @author lxl
 * @desc 小程序接口权限检验拦截器
 */
@Aspect
@Component
public class AuthorityInterceptor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthorityInterceptor.class);
    @Autowired
    private LoginService loginService;
    @Autowired
    private RoleResourceService roleResourceService;
    @Autowired
    private UserService userService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;

    @Pointcut("@annotation(com.shy.common.annotation.RoleLimit)")
    public void roleLimit() {
    }

    /**
     * 小程序受保护资源权限控制
     *
     * @param jp
     */
    @Before("roleLimit()")
    public void opLogIntercept(JoinPoint jp) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            HttpServletRequest request = requestAttributes.getRequest();
            String openId = request.getParameter("wx_user_openid");
            String xhId = request.getParameter("xh_id");
            if (StringUtils.isBlank(openId)) {
                openId = "0";
            }
            Integer shId = null;
            if (StringUtils.isNotBlank(xhId)) {
                try {
                    shId = Integer.parseInt(xhId);
                } catch (Exception e) {
                    log.error("=========全局shId转换失败！{}", xhId);
                }
            }
            MethodSignature signature = (MethodSignature) jp.getSignature();
            Method method = signature.getMethod();
            RoleLimit annotation = method.getAnnotation(RoleLimit.class);
            Integer resourceId = annotation.resourceType().getResourceId();
            ZpLogin login = loginService.getByOpenId(shId, openId);
            //需要管理员才能访问的接口
            if (annotation.resourceType() == ResourceEnum.ADMIN) {
                if (login == null || login.getUserId() == 0) {
                    throw new ValidateException("无访问权限");
                }
                if (!adminService.getIsAdminByUserId(login.getUserId())) {
                    throw new ValidateException("无访问权限！");
                }
                return;
            }
            int roleCode;
            if (login == null) {
                roleCode = RoleLevelEnum.VISITOR.getRoleCode();
            } else {
                //userId为0时roleCode为未登录
                if (login.getUserId() == 0) {
                    roleCode = RoleLevelEnum.VISITOR.getRoleCode();
                } else {
//                    if (user.getIsAdmin() > 0) {
//                        roleCode = RoleLevelEnum.CHAIRMAN.getRoleCode();
//                    } else
                    roleCode = memberRoleService.getRoleCode(login.getShId(), login.getMemberId(), login.getUserId());
                    if (roleCode == RoleLevelEnum.GUEST.getRoleCode()) {
                        // 已登录非会员：再查单位员工权限
                        roleCode = companyEmployeePermissionService.getRoleCodeByResourceId(login.getUserId(), resourceId);
                    }
                }
                shId = login.getShId();
            }
            if (annotation.resourceType() == ResourceEnum.MEMBER) {
                if (roleCode > RoleLevelEnum.MEMBER.getRoleCode()) {
                    throw new ValidateException("无访问权限");
                }
                return;
            }
            if (shId == null) {
                throw new NoAuthorityException();
            }
            ZpRoleResource roleResource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
            Boolean hasAuthority = true;
            switch (annotation.operation()) {
            case READ: 
                hasAuthority = roleResource.getCanRead();
                break;
            case WRITE: 
                hasAuthority = roleResource.getCanWrite();
                break;
            case ACCESS: 
                hasAuthority = roleResource.getAccess();
            default: 
                break;
            }
            if (hasAuthority == null || !hasAuthority) {
                throw new NoAuthorityException();
            }
        }
    }
}
