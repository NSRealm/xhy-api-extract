package com.shy.db.member.spi;

import com.shy.common.exception.NoAuthorityException;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.RoleResourceService;
import com.shy.db.service.UserPermissionService;
import com.shy.db.service.XhyCompanyEmployeePermissionService;
import com.shy.db.spi.member.ResourcePermissionSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 资源权限校验 SPI 实现
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class ResourcePermissionSpiImpl implements ResourcePermissionSpi {

    @Autowired
    private UserPermissionService userPermissionService;
    @Autowired
    private RoleResourceService roleResourceService;
    @Autowired
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;
    @Autowired
    private MemberQueryService memberQueryService;

    @Override
    public void checkAccess(Integer shId, Long userId, Integer resourceId) {
        Integer roleCode = userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
        ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
        if (resource == null || !resource.getCanRead()) {
            throw new NoAuthorityException();
        }
    }

    @Override
    public void checkWriteAccess(Integer shId, Long userId, Integer resourceId) {
        Integer roleCode = userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
        ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
        if (resource == null || !Boolean.TRUE.equals(resource.getCanWrite())) {
            throw new NoAuthorityException();
        }
    }

    @Override
    public Integer getUserRoleCode(Integer shId, Long userId, Integer resourceId) {
        return userPermissionService.getRoleCodeByResourceId(shId, userId, resourceId);
    }

    @Override
    public List<Long> getEmployeeTagMemberIds(Integer shId, Long companyId, Boolean authStatus, Integer resourceId) {
        if (shId == null || shId <= 0 || companyId == null || companyId <= 0 || resourceId == null) {
            return Collections.emptyList();
        }
        if (!Boolean.TRUE.equals(companyEmployeePermissionService.hasEmployeeResourceAuth(
                shId, Boolean.TRUE.equals(authStatus), resourceId))) {
            return Collections.emptyList();
        }
        // 标签权限独立于等级及会费有效期，不能复用会将过期会员降为访客的等级判断。
        return memberQueryService.getByCompanyId(shId, companyId).stream()
                .filter(e -> Objects.equals(e.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())
                        || Objects.equals(e.getMemberType(), MemberTypeEnum.TEAM.getMemberType()))
                .map(XhyMember::getId).distinct().collect(Collectors.toList());
    }

}
