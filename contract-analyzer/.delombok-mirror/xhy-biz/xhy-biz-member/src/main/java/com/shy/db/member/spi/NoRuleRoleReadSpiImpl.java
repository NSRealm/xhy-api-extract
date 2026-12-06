package com.shy.db.member.spi;

import com.shy.db.entity.ZpRole;
import com.shy.db.service.RoleService;
import com.shy.db.spi.no.NoRuleRoleReadSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NoRuleRoleReadSpiImpl implements NoRuleRoleReadSpi {

    @Resource
    private RoleService roleService;

    @Override
    public List<NoRuleRoleItem> listJobLevelsForNoConfig(Integer shId) {
        List<ZpRole> list = roleService.getList(shId);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .filter(e -> e.getRoleCode() < 4)
                .map(e -> new NoRuleRoleItem(e.getId(), e.getRoleName(), e.getRoleCode()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<Integer, String> getRoleNamesByIds(List<Integer> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return roleService.getByIds(roleIds).stream()
                .collect(Collectors.toMap(ZpRole::getId, ZpRole::getRoleName, (a, b) -> a));
    }
}
