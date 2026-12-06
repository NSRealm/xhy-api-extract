package com.shy.db.service.impl;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpRoleMapper;
import com.shy.db.dao.ZpRoleResourceMapper;
import com.shy.db.entity.ZpRole;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.service.RoleResourceService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
@Service
public class RoleResourceServiceImpl implements RoleResourceService {

    @Autowired
    private ZpRoleResourceMapper roleResourceMapper;
    // 取角色编码改为直查 ZpRoleMapper：原 RoleService.getById 只是一行 roleMapper.selectByPrimaryKey 透传，
    // 直查可断开 RoleService ⇄ RoleResourceService 的循环依赖（xhy Bean 循环依赖治理 #4049 环3）
    @Autowired
    private ZpRoleMapper roleMapper;

    @Override
    public ZpRoleResource getByRoleIdAndResourceId(Integer shId, Integer roleId, Integer resourceId) {
        ZpRoleResource record = new ZpRoleResource();
        record.setDeleted(false);
        record.setShId(shId);
        record.setRoleId(roleId);
        record.setResourceId(resourceId);
        ZpRoleResource roleResource = roleResourceMapper.selectOne(record);
        if (roleResource == null) {
            // 与 RoleService.getById 等价：同为 selectByPrimaryKey，条件完全一致（无 sh_id 过滤）
            ZpRole role = roleMapper.selectByPrimaryKey(roleId);
            ZpRoleResource zpRoleResource = getByRoleIdAndResourceId(0, role.getRoleCode(), resourceId);
            zpRoleResource.setRoleId(roleId);
            zpRoleResource.setShId(shId);
            zpRoleResource.setId(SequenceUtils.getLongSequence());
            roleResourceMapper.insertSelective(zpRoleResource);
            return zpRoleResource;
        }
        return roleResource;
    }

    @Override
    public void updateRoleResource(ZpRoleResource roleResource) {
        roleResourceMapper.updateByPrimaryKeySelective(roleResource);
    }

    @Override
    public List<ZpRoleResource> getByShId(Integer shId) {
        ZpRoleResource record = new ZpRoleResource();
        record.setDeleted(false);
        record.setShId(shId);
        return roleResourceMapper.select(record);
    }

    @Override
    public void batchInsert(List<ZpRoleResource> tempList) {
        roleResourceMapper.batchInsertSelectiveWithoutGeneratedKeys(tempList);
    }

    @Override
    public List<ZpRoleResource> getResourceSettings(Integer shId, Integer resourceId) {
        ZPExample example = new ZPExample(ZpRoleResource.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("resourceId", resourceId);
        example.setOrderByClause("role_code");
        return roleResourceMapper.selectByExample(example);
    }

    @Override
    public void batchUpdate(List<ZpRoleResource> roleResources) {
        roleResourceMapper.batchUpdateSelective(roleResources);
    }

    @Override
    public void updateReadRangeByRoleCode(int roleCode, String readRange) {
        ZPExample example = new ZPExample(ZpRoleResource.class);
        example.or().andEqualTo("roleCode", roleCode);
        ZpRoleResource roleResource = new ZpRoleResource();
        roleResource.setReadRange(readRange);
        roleResourceMapper.updateByExampleSelective(roleResource, example);
    }

    @Override
    public void updateRoleCode(int source, int dest) {
        ZPExample example = new ZPExample(ZpRoleResource.class);
        example.or().andEqualTo("roleCode", source);
        ZpRoleResource roleResource = new ZpRoleResource();
        roleResource.setRoleCode(dest);
        roleResourceMapper.updateByExampleSelective(roleResource, example);
    }

    @Override
    public ZpRoleResource getByRoleCodeAndResourceId(Integer shId, Integer myRoleCode, int resourceId) {
        ZPExample example = new ZPExample(ZpRoleResource.class);
        example.or().andEqualTo("shId", shId).andEqualTo("roleCode", myRoleCode)
                .andEqualTo("resourceId", resourceId).andEqualTo("deleted", 0);
        return roleResourceMapper.selectByExampleLimitOne(example);
    }
}
