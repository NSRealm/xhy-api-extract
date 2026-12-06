package com.shy.db.spi.dept;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 秘书处部门只读 SPI（禅道 #4063）：由 {@code xhy-biz-admin} 实现，供 {@code xhy-biz-process} 消费。
 * <p>
 * 部门是独立业务实体，流程引擎把它当成一种操作人来源（{@code operate_user_type='dept'}），
 * 通过本 SPI 解析出「部门成员/部门名/用户所在部门」，因此流程域不需要依赖部门实体与部门表。
 * <p>
 * 约定：批量方法必须由调用方在循环外一次调用（禁止按部门逐个调用，避免循环内查库）。
 */
public interface SecretariatDeptReadSpi {

    /**
     * 本协会部门清单（节点操作人下拉用）。
     */
    List<SecretariatDeptDto> listDepts(Integer shId);

    /**
     * 该用户是否属于该部门（审批权限校验，热路径，按索引等值查询，不要为它拉全量成员）。
     */
    boolean isDeptMember(Integer shId, Long deptId, Long userId);

    /**
     * 批量取「部门 → 成员用户id」（and 会签、消息通知、待办展示用）。
     *
     * @param deptIds 部门id集合；为空时调用方应短路，不要传空集合进 SQL
     */
    Map<Long, List<Long>> mapUserIdsByDeptIds(Integer shId, Collection<Long> deptIds);

    /**
     * 批量取「部门 → 部门名」（节点回显、待办「当前处理人」展示用）。
     */
    Map<Long, String> mapDeptNameByIds(Integer shId, Collection<Long> deptIds);

    /**
     * 用户所在的部门id（待办可见范围：与所在用户组id一起拼进 {@code operate_user IN (...)}）。
     * <p>
     * 返回值与 {@code xhy_process_group.id} 同源（都是 Application SequenceUtils 雪花），
     * 因此两类 id 混在同一列表里不会碰撞。
     */
    List<Long> listDeptIdsByUserId(Integer shId, Long userId);
}
