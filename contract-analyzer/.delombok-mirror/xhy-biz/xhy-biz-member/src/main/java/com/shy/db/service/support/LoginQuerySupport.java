package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.ZpLoginMapper;
import com.shy.db.entity.ZpLogin;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 登录记录（{@code ZpLogin}）只读查询支撑（member 域，只依赖 {@link ZpLoginMapper}）。
 * <p>
 * 由 {@code LoginServiceImpl#getByUserId} / {@code #getByUserIds}（纯 mapper 查询，无业务分支）
 * 下沉而来，逻辑完全一致；LoginServiceImpl 的两个同名方法改为转发本支撑，不留重复实现。
 * <p>
 * 目的（#4049 环治理）：跨域只读入口 {@code LoginReadSpiImpl} 原先注入聚合门面 LoginService，
 * 把 member 域整张图谱拉进各业务域的创建路径并成环；改走本支撑后只读入口只剩一条 mapper 叶子边。
 * <p>
 * 约束：本类只允许注入 Mapper / 公共工具，不得注入任何业务 Service。
 */
@Component
public class LoginQuerySupport {

    @Autowired
    private ZpLoginMapper loginMapper;

    /**
     * 按用户 id 取登录记录（未删除），与原 LoginService#getByUserId 等价
     */
    public ZpLogin getByUserId(Long userId) {
        if (userId == null || userId == 0) {
            return null;
        }
        ZPExample example = new ZPExample(ZpLogin.class);
        example.or().andEqualTo("userId", userId).andEqualTo("deleted", 0);
        return loginMapper.selectByExampleLimitOne(example);
    }

    /**
     * 按用户 id 集合批量取登录记录（同一 userId 多条时保留先出现的），
     * 与原 LoginService#getByUserIds 等价（该方法原本也未按 shId 过滤，此处保持原查询条件不变）
     */
    public Map<Long, ZpLogin> getByUserIds(Integer shId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return new HashMap<>(0);
        }
        userIds.removeIf(e -> e == null || e == 0);
        // userIds 可能上千，单条 IN 会触发数据库 max_execution_time 中断；按默认批大小分批查询
        List<ZpLogin> logins = BatchExecutor.batch(userIds, batch -> {
            ZPExample example = new ZPExample(ZpLogin.class);
            example.or().andIn("userId", batch);
            return loginMapper.selectByExample(example);
        });

        return logins.stream().collect(Collectors.toMap(ZpLogin::getUserId, e -> e, (a, b) -> a));
    }
}
