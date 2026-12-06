package com.shy.db.service;

import com.shy.db.entity.ZpRole;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
public interface RoleService {

    List<ZpRole> getList(Integer shId);

    void insert(ZpRole role);

    void logicDeleteById(Integer id);

    ZpRole getById(Integer id);

    int move(Integer id, Integer shId, Integer upDown);

    Integer getMaxSort(Integer shId);

    ZpRole getByRoleCode(Integer shId, Integer roleCode);

    List<ZpRole> getByShId(Integer shId);

    void batchInsert(List<ZpRole> tempRoles);

    void updateRoleCode(int source, int dest);

    List<ZpRole> getByRoleCode(int roleCode);

    void batchUpdateRoles(List<ZpRole> roles);

    /**
     * 管理端按当前租户批量更新角色，避免按 id 跨租户修改。
     */
    void batchUpdateRoles(List<ZpRole> roles, Integer shId);

    /**
     * 根据角色码 查询角色
     *
     * @param shId      商会id
     * @param roleCodes 角色码
     */
    List<ZpRole> getByRoleCodes(Integer shId, List<Integer> roleCodes);

    List<ZpRole> getByIds(List<Integer> ids);
}
