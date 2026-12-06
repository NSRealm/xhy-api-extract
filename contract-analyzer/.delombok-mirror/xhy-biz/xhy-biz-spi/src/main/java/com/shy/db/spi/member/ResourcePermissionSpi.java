package com.shy.db.spi.member;

import java.util.List;

/**
 * 资源权限校验 SPI
 *
 * @author lxl
 * @since 2026-07-22
 */
public interface ResourcePermissionSpi {

    /**
     * 校验用户是否有指定资源的访问权限
     *
     * @param shId       商会 ID
     * @param userId     用户 ID
     * @param resourceId 资源 ID
     * @throws com.shy.common.exception.NoAuthorityException 无权限时抛出
     */
    void checkAccess(Integer shId, Long userId, Integer resourceId);

    /**
     * 校验用户是否有指定资源的写权限
     *
     * @param shId       商会 ID
     * @param userId     用户 ID
     * @param resourceId 资源 ID
     * @throws com.shy.common.exception.NoAuthorityException 无权限时抛出
     */
    void checkWriteAccess(Integer shId, Long userId, Integer resourceId);

    Integer getUserRoleCode(Integer shId, Long userId, Integer resourceId);

    /**
     * 员工按资源配置可继承标签的单位会籍；不按会费有效期过滤。
     * companyId、authStatus 必须来自已校验协会归属的服务端用户信息。
     */
    List<Long> getEmployeeTagMemberIds(Integer shId, Long companyId, Boolean authStatus, Integer resourceId);
}
