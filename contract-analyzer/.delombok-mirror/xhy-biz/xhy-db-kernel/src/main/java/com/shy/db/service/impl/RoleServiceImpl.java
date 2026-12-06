package com.shy.db.service.impl;

import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpRoleMapper;
import com.shy.db.entity.ZpRole;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.service.RoleResourceService;
import com.shy.db.service.RoleService;
import com.shy.db.util.ZPExample;
import cn.hutool.core.exceptions.ValidateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/15
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private ZpRoleMapper roleMapper;
    @Autowired
    private RoleResourceService roleResourceService;

    @Override
    public List<ZpRole> getList(Integer shId) {
        List<ZpRole> roleList = getRolesByShId(shId);
        if (roleList == null || roleList.isEmpty()) {
            List<ZpRole> list = getRolesByShId(0);
            list.forEach(e -> {
                e.setShId(shId);
                e.setRoleCode(e.getRoleCode());
                e.setId(null);
            });
            roleMapper.batchInsertSelective(list);
            return getRolesByShId(shId);
        }
        return roleList;
    }

    @Override
    public void insert(ZpRole role) {
        role.setCreateTime(new Date());
        role.setUpdateTime(new Date());
        role.setRoleCode(2);
        roleMapper.insertSelective(role);
    }

    @Override
    public void logicDeleteById(Integer id) {
        roleMapper.logicDeleteById(id);
    }

    @Override
    public ZpRole getById(Integer id) {
        return roleMapper.selectByPrimaryKey(id);
    }

    @Override
    public int move(Integer id, Integer shId, Integer upDown) {
        ZpRole role = roleMapper.selectByPrimaryKey(id);
        if (role == null) {
            return -1;
        }
        ZpRole role1 = roleMapper.getUpDown(shId, role.getSortOrder(), upDown);
        if (role1 == null) {
            return -1;
        }
        Integer tempSort = role.getSortOrder();
        role.setSortOrder(role1.getSortOrder());
        role1.setSortOrder(tempSort);
        roleMapper.batchUpdateSelective(Arrays.asList(role, role1));
        return 1;
    }

    @Override
    public Integer getMaxSort(Integer shId) {
        return roleMapper.getMaxSort(shId);
    }

    @Override
    public ZpRole getByRoleCode(Integer shId, Integer roleCode) {
        ZpRole record = new ZpRole();
        record.setShId(shId);
        if (roleCode != null) {
            record.setRoleCode(roleCode);
        }
        record.setDeleted(false);
        return roleMapper.selectLimitOne(record, null, null);
    }

    @EventListener(ChamberInitEvent.class)
    public void initRoleResource(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        List<ZpRole> tempRoles = getByShId(0);
        tempRoles.forEach(e -> {
            e.setShId(shId);
            e.setRoleCode(e.getRoleCode());
            e.setId(null);
        });
        roleMapper.batchInsertSelectiveWithReturnId(tempRoles);

        Map<Integer, Integer> map = tempRoles.stream().collect(Collectors.toMap(ZpRole::getRoleCode, ZpRole::getId));
        List<ZpRoleResource> tempList = roleResourceService.getByShId(0);

        for (ZpRoleResource roleResource : tempList) {
            roleResource.setShId(shId);
            roleResource.setId(SequenceUtils.getLongSequence());
            roleResource.setRoleId(map.get(roleResource.getRoleCode()));
        }
        roleResourceService.batchInsert(tempList);
    }

    @Override
    public List<ZpRole> getByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order ");
        return roleMapper.selectByExample(example);
    }

    @Override
    public void batchInsert(List<ZpRole> tempRoles) {
        roleMapper.batchInsertSelectiveWithReturnId(tempRoles);
    }

    @Override
    public void updateRoleCode(int source, int dest) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.or().andEqualTo("roleCode", source);
        ZpRole role = new ZpRole();
        role.setRoleCode(dest);
        role.setSortOrder(dest);
        roleMapper.updateByExampleSelective(role, example);
    }

    @Override
    public List<ZpRole> getByRoleCode(int roleCode) {
        ZpRole record = new ZpRole();
        record.setRoleCode(roleCode);
        record.setDeleted(false);
        return roleMapper.select(record);
    }

    @Override
    public void batchUpdateRoles(List<ZpRole> roles) {
        roleMapper.batchUpdateSelective(roles);
    }

    @Override
    public void batchUpdateRoles(List<ZpRole> roles, Integer shId) {
        if (roles == null || roles.isEmpty() || shId == null) {
            return;
        }
        // 先一次性查出本租户的角色集合，避免在循环里逐条 selectByPrimaryKey
        List<Integer> roleIds = roles.stream()
                .map(ZpRole::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (roleIds.size() != roles.size()) {
            throw new ValidateException("角色不存在或不属于当前协会！");
        }
        ZPExample example = new ZPExample(ZpRole.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", roleIds);
        Set<Integer> existRoleIds = roleMapper.selectByExample(example).stream()
                .map(ZpRole::getId)
                .collect(Collectors.toSet());
        if (existRoleIds.size() != roleIds.size()) {
            throw new ValidateException("角色不存在或不属于当前协会！");
        }
        roles.forEach(role -> role.setShId(shId));
        roleMapper.batchUpdateSelective(roles);
    }

    @Override
    public List<ZpRole> getByRoleCodes(Integer shId, List<Integer> roleCodes) {
        if (shId == null || roleCodes == null || roleCodes.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpRole.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("shId", shId)
                .andIn("roleCode", roleCodes);
        return roleMapper.selectByExample(example);
    }

    @Override
    public List<ZpRole> getByIds(List<Integer> ids) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andIn("id", ids);
        return roleMapper.selectByExample(example);
    }

    private List<ZpRole> getRolesByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("role_code");
        return roleMapper.selectByExample(example);
    }
}
