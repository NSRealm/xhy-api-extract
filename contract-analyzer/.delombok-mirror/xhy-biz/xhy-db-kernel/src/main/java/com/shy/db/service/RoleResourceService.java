package com.shy.db.service;

import com.shy.db.entity.ZpRoleResource;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
public interface RoleResourceService {

    ZpRoleResource getByRoleIdAndResourceId(Integer shId, Integer roleId, Integer resourceId);

    void updateRoleResource(ZpRoleResource roleResource);

    List<ZpRoleResource> getByShId(Integer shId);

    void batchInsert(List<ZpRoleResource> tempList);

    List<ZpRoleResource> getResourceSettings(Integer shId, Integer resourceId);

    void batchUpdate(List<ZpRoleResource> roleResources);

    void updateReadRangeByRoleCode(int roleCode, String readRange);

    void updateRoleCode(int source, int dest);

    ZpRoleResource getByRoleCodeAndResourceId(Integer shId, Integer myRoleCode, int resourceId);
}
