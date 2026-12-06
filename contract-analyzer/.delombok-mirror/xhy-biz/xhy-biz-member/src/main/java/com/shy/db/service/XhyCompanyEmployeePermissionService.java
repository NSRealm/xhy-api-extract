package com.shy.db.service;

import com.shy.db.entity.XhyCompanyEmployeePermission;

import java.util.List;
import java.util.Map;

public interface XhyCompanyEmployeePermissionService {

    /**
     * 根据type 获取权限配置
     *
     * @param shId 商会id
     * @param type 是否认证
     */
    XhyCompanyEmployeePermission getPermissionConfig(Integer shId, Boolean type);

    /**
     * 获取某个商会的权限列表
     *
     * @param shId 商会id
     */
    List<XhyCompanyEmployeePermission> getCompanyEmployeePermissionList(Integer shId);

    /**
     * 更新某个协会的单位员工权限列表
     *
     * @param shId 商会id
     * @param list 待更新的权限列表
     */
    void updateCompanyEmployeePermissionList(Integer shId, List<XhyCompanyEmployeePermission> list);

    /**
     * 单位员工根据不同的资源id 获取角色code
     *
     * @param userId     用户id
     * @param resourceId 资源id
     * @return null 或者 会员角色 roleCode
     */
    Integer getRoleCodeByResourceId(Long userId, Integer resourceId);

    /**
     * 单位员工根据不同的资源id 获取角色code
     *
     * @param shId       商会id
     * @param companyId  单位id
     * @param authStatus 是否认证
     * @param resourceId 资源id
     */
    Integer getRoleCodeByResourceId(Integer shId, Long companyId, Boolean authStatus, Integer resourceId);

    Map<String, Boolean> getAllResourceMap(Integer shId);

    /**
     * 校验是否继承了该资源的权限
     *
     * @param shId       商会id
     * @param authStatus 是否认证
     * @param resourceId 资源id
     */
    Boolean hasEmployeeResourceAuth(Integer shId, Boolean authStatus, Integer resourceId);

    Boolean hasEmployeeResourceAuth(XhyCompanyEmployeePermission permissionConfig, Integer resourceId);

}
