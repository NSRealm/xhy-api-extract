package com.shy.db.service.impl;

import com.shy.db.dao.XhyAdminRoleMapper;
import com.shy.db.entity.XhyAdminRole;
import com.shy.db.service.AdminRoleQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * {@link AdminRoleQueryService} 实现：只依赖 XhyAdminRoleMapper、不注入任何 Service，
 * 因此不会成为 Bean 环上的一环（xhy Bean 循环依赖治理 #4049 环4）。
 */
@Service
public class AdminRoleQueryServiceImpl implements AdminRoleQueryService {

    @Autowired
    private XhyAdminRoleMapper adminRoleMapper;

    @Override
    public List<XhyAdminRole> getAllAdminRole(Integer shId, Integer adminLevel) {
        ZPExample example = new ZPExample(XhyAdminRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (adminLevel != null) {
            // 携带了管理员等级 那么就是返回小于这个等级的角色
            example.and().andLessThan("roleLevel", adminLevel);
        }
        return adminRoleMapper.selectByExample(example);
    }

    @Override
    public List<XhyAdminRole> getAllAdminRole(Integer shId) {
        ZPExample example = new ZPExample(XhyAdminRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return adminRoleMapper.selectByExample(example);
    }

    @Override
    public List<XhyAdminRole> getAdminRole(List<Integer> shIdList) {
        ZPExample example = new ZPExample(XhyAdminRole.class);
        example.and().andIn("shId", shIdList).andEqualTo("deleted", 0);
        return adminRoleMapper.selectByExample(example);
    }
}
