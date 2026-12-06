package com.shy.db.spi.dept;

import com.shy.db.service.SecretariatDeptService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * {@link SecretariatDeptReadSpi} 实现（禅道 #4063）：由 {@code xhy-biz-admin} 提供，供流程域消费。
 * <p>
 * 实现里一律委派给 {@link SecretariatDeptService}（而不是直接调 Mapper）：
 * SPI 实现类不在数据源切面范围内，直接调 Mapper 会落到默认写库；
 * 经 Service 的读前缀方法调用才能正确路由到读库（写流程内层调用因切面短路仍走写库，符合预期）。
 */
@Component
public class SecretariatDeptReadSpiImpl implements SecretariatDeptReadSpi {

    @Resource
    private SecretariatDeptService secretariatDeptService;

    @Override
    public List<SecretariatDeptDto> listDepts(Integer shId) {
        return secretariatDeptService.getDeptList(shId);
    }

    @Override
    public boolean isDeptMember(Integer shId, Long deptId, Long userId) {
        return secretariatDeptService.countDeptMember(shId, deptId, userId) > 0;
    }

    @Override
    public Map<Long, List<Long>> mapUserIdsByDeptIds(Integer shId, Collection<Long> deptIds) {
        return secretariatDeptService.getUserIdMapByDeptIds(shId, deptIds);
    }

    @Override
    public Map<Long, String> mapDeptNameByIds(Integer shId, Collection<Long> deptIds) {
        return secretariatDeptService.getDeptNameMapByIds(shId, deptIds);
    }

    @Override
    public List<Long> listDeptIdsByUserId(Integer shId, Long userId) {
        return secretariatDeptService.getDeptIdsByUserId(shId, userId);
    }
}
