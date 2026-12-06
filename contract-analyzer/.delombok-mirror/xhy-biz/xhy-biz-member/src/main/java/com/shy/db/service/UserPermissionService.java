package com.shy.db.service;

public interface UserPermissionService {

    /**
     * 根据当前用户的userId memberId 和资源 去获取角色 roleCode
     *
     * @param shId       商会id
     * @param userId     用户id
     * @param resourceId 资源id
     */
    Integer getRoleCodeByResourceId(Integer shId, Long userId, Integer resourceId);

}
