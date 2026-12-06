package com.shy.db.service;

import com.shy.db.spi.dept.SecretariatDeptDto;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 秘书处部门服务（禅道 #4063）。
 * <p>
 * 部门是独立业务实体，与流程用户组无关联；它只服务于流程节点操作人
 * （节点落 {@code operate_user_type='dept'} + {@code operate_user_id=部门id}）。
 * <p>
 * 方法命名遵守数据源路由规则：读方法 find/query/select/get/count/load 开头，写方法 add/update/delete/del 开头。
 */
public interface SecretariatDeptService {

    // ===================== console 部门管理页 =====================

    /**
     * 部门列表（分页，带成员数）。
     */
    Map<String, Object> getDeptPage(Integer shId, String keyword, Integer page, Integer size);

    /**
     * 部门成员列表（分页，姓名/手机号实时取 xhy_user）。
     */
    Map<String, Object> getMemberPage(Integer shId, Long deptId, Integer page, Integer size);

    /**
     * 新增部门，返回部门id。
     */
    Long addDept(Integer shId, String deptName);

    /**
     * 部门改名。
     * <p>
     * 改名时会一并同步流程节点上冗余的操作人名快照（经 ProcessNodeRefReadSpi 由流程域执行）：
     * transNode 是按节点逐个读快照的，不能在回显时实时查部门名，否则会变成循环内查库。
     * 因此本方法会写两次库（部门 + 节点），必须带事务。
     */
    void updateDeptName(Integer shId, Long deptId, String deptName);

    /**
     * 删除部门（部门 + 其成员一起软删）。被流程节点或项目申报引用时拒绝删除
     * （引用校验在事务外执行，只有两步本地软删包在短事务里）。
     */
    void deleteDept(Integer shId, Long deptId);

    /**
     * 添加部门成员（只接受系统已有用户；同一部门内同一 userId 不允许重复）。
     */
    Long addMember(Integer shId, Long deptId, Long userId, String deptJob);

    /**
     * 编辑部门成员（只改部门职务）。
     */
    void updateMemberJob(Integer shId, Long memberId, String deptJob);

    /**
     * 移除部门成员（软删成员行）。
     */
    void deleteMember(Integer shId, Long memberId);

    // ===================== 供 SecretariatDeptReadSpi 委派（流程域消费） =====================

    /**
     * 部门清单（节点操作人下拉用）。
     */
    List<SecretariatDeptDto> getDeptList(Integer shId);

    /**
     * 该用户是否属于该部门（审批权限校验；命中索引等值查询，不要为此拉全量成员）。
     *
     * @return 命中条数：0 不属于，&gt;0 属于
     */
    int countDeptMember(Integer shId, Long deptId, Long userId);

    /**
     * 批量取「部门 → 成员用户id」（会签 / 通知 / 展示用；调用方需在循环外一次调用）。
     */
    Map<Long, List<Long>> getUserIdMapByDeptIds(Integer shId, Collection<Long> deptIds);

    /**
     * 批量取「部门 → 部门名」（节点回显 / 待办展示用）。
     */
    Map<Long, String> getDeptNameMapByIds(Integer shId, Collection<Long> deptIds);

    /**
     * 用户所在部门id（待办可见范围）。
     */
    List<Long> getDeptIdsByUserId(Integer shId, Long userId);

    /**
     * 本协会全部未删除部门id（供 declare-service 保存项目申报时校验管理部门归属；顺序同部门下拉：create_time desc, id desc）。
     */
    List<Long> getDeptIds(Integer shId);
}
