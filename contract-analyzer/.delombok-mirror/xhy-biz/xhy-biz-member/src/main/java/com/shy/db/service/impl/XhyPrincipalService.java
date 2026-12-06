package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.dao.XhyAdminMapper;
import com.shy.db.dao.XhyCompanyMapper;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.dao.ZpLoginMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.AdminService;
import com.shy.db.service.UserQueryService;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

/**
 * @author lxl
 * @Description 获取登录主体
 * @createTime 2023年07月19日 12:21:00
 */
@Service
public class XhyPrincipalService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(XhyPrincipalService.class);
    @Resource
    private ZpLoginMapper loginMapper;
    @Resource
    private XhyUserMapper userMapper;
    @Resource
    private AdminService adminService;
    @Resource
    private XhyCompanyMapper companyMapper;

    @DataSource(DataSourceType.WRITE)
    public XhyPrincipal getPrincipal(Long id, PrincipalType principalType) throws UsernameNotFoundException {
        XhyPrincipal principal;
        switch (principalType) {
        case ADMIN: 
            principal = adminService.getPrincipal(id);
            break;
        case USER: 
            principal = userMapper.getById(id);
            break;
        case LOGIN: 
            principal = loginMapper.getById4Principal(id);
            break;
        default: 
            principal = companyMapper.getById(id);
        }
        if (principal == null) {
            throw new AuthenticationCredentialsNotFoundException("用户不存在,id:" + id);
        }
        // 用户主体的 userId 就是查询主键；放到统一判空之后赋值，避免用户不存在时 NPE
        if (PrincipalType.USER == principalType) {
            principal.setUserId(id);
        }
        // 登录主体只用于鉴权与业务路由；口令不随 token 落 Redis
        principal.setPassword(null);
        principal.setPrincipalType(principalType.getType());
        return principal;
    }
}
