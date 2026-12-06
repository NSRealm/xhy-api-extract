package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.client.DeclareClient;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhySecretariatDeptMapper;
import com.shy.db.dao.XhySecretariatDeptMemberMapper;
import com.shy.db.entity.XhySecretariatDept;
import com.shy.db.entity.XhySecretariatDeptMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.SecretariatDeptService;
import com.shy.db.service.UserService;
import com.shy.db.spi.dept.SecretariatDeptDto;
import com.shy.db.spi.process.ProcessNodeRefReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.SecretariatDeptMemberVo;
import com.shy.db.vo.SecretariatDeptVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 秘书处部门服务实现（禅道 #4063）。
 * <p>
 * 设计要点（详见设计说明书 §4）：
 * <ul>
 *   <li>部门是独立实体，与流程用户组零关联，不做任何投影/同步；</li>
 *   <li>主键用应用层雪花，与 {@code xhy_process_group.id} 同源，保证待办 {@code operate_user IN (...)} 匹配不撞 id；</li>
 *   <li>删除部门前经 {@link ProcessNodeRefReadSpi} 查流程节点引用（admin 不能反向依赖 process，故由 process 出接口）。</li>
 * </ul>
 */
@Service
public class SecretariatDeptServiceImpl implements SecretariatDeptService {

    private static final Logger log = LoggerFactory.getLogger(SecretariatDeptServiceImpl.class);

    @Resource
    private XhySecretariatDeptMapper secretariatDeptMapper;

    @Resource
    private XhySecretariatDeptMemberMapper secretariatDeptMemberMapper;

    /**
     * 用户查询：部门成员只接受系统已有用户，姓名/手机号实时取 xhy_user
     */
    @Resource
    private UserService userService;

    /**
     * 流程节点引用检查（process 域实现）。
     * <p>
     * 用可选注入：正常部署（xhy-api / xhy-super-admin）都同时装了 admin 与 process，一定存在；
     * 万一某个部署单元只装 admin 不装 process，这里要**保守拒绝删除**并打错误日志，绝不能静默放行
     * （放行会留下指向不存在部门的流程节点）。
     */
    @Autowired(required = false)
    private ProcessNodeRefReadSpi processNodeRefReadSpi;

    /**
     * 项目申报引用检查（declare 域，经 Feign 调 declare-service）。
     * <p>
     * 用可选注入：正常部署（xhy-api / xhy-super-admin）都同时装了 admin 与 declare 的 Feign 客户端，一定存在；
     * 万一某个部署单元没有，删除部门时要**保守拒绝**并打错误日志 —— 放行会让申报的 manage_dept_id
     * 指向已删除部门，这些申报对普通管理员直接不可见且无任何提示（与流程引用检查同口径）。
     */
    @Autowired(required = false)
    private DeclareClient declareClient;

    /**
     * 只包本地写库的短事务（deleteDept 用）。
     * <p>
     * 不用方法级 @Transactional：项目申报引用校验是 Feign 调用，必须放在事务外完成 ——
     * 事务内持锁等远端返回，远端若要回查本地未提交数据会「自己等自己」（等锁 + 等超时）。
     */
    @Resource
    private TransactionTemplate transactionTemplate;

    // ===================== console 部门管理页 =====================

    @Override
    public Map<String, Object> getDeptPage(Integer shId, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        // 成员数由列表 SQL 分组聚合一次带出，避免 Service 里按部门逐个 count
        List<SecretariatDeptVo> list = secretariatDeptMapper.selectDeptList(shId, keyword);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    public Map<String, Object> getMemberPage(Integer shId, Long deptId, Integer page, Integer size) {
        // 先校验部门归属本协会，避免拿别的协会的 deptId 查成员
        getDeptOrThrow(shId, deptId);
        PageHelper.startPage(page, size);
        List<SecretariatDeptMemberVo> list = secretariatDeptMemberMapper.selectMemberList(shId, deptId);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addDept(Integer shId, String deptName) {
        String name = normalizeDeptName(deptName);
        assertDeptNameUnique(shId, name, null);
        XhySecretariatDept dept = new XhySecretariatDept();
        // 雪花主键：必须与 xhy_process_group.id 同源（两类 id 会混进同一个 operate_user IN 列表）
        dept.setId(SequenceUtils.getLongSequence());
        dept.setShId(shId);
        dept.setDeptName(name);
        Date now = new Date();
        dept.setCreateTime(now);
        dept.setUpdateTime(now);
        dept.setDeleted(false);
        secretariatDeptMapper.insertSelective(dept);
        return dept.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeptName(Integer shId, Long deptId, String deptName) {
        XhySecretariatDept exist = getDeptOrThrow(shId, deptId);
        String name = normalizeDeptName(deptName);
        if (!name.equals(exist.getDeptName())) {
            assertDeptNameUnique(shId, name, deptId);
            XhySecretariatDept update = new XhySecretariatDept();
            update.setId(deptId);
            update.setDeptName(name);
            update.setUpdateTime(new Date());
            secretariatDeptMapper.updateByPrimaryKeySelective(update);
        }
        // 同名也照样同步一次节点快照（幂等）：万一上一次同步失败，再保存一次同名即可自愈；
        // 且这一步不能省 —— transNode() 是逐节点读快照的，漏同步会让流程设置页一直显示旧部门名。
        syncNodeOperateUserName(shId, deptId, name);
    }

    /**
     * 同步流程节点上冗余的操作人名快照（部门改名时调用，幂等可重复执行）。
     * <p>
     * 与「删除部门前的引用检查」保持同一策略：SPI 缺失时**报错拒绝执行**，不做静默降级 ——
     * 静默降级会让流程设置页长期显示旧部门名且没有任何提示，问题难以发现。
     */
    private void syncNodeOperateUserName(Integer shId, Long deptId, String deptName) {
        if (processNodeRefReadSpi == null) {
            log.error("ProcessNodeRefReadSpi 未注入，无法同步节点操作人名。shId={}, deptId={}", shId, deptId);
            throw new ValidateException("流程引用校验不可用，暂不能修改部门");
        }
        processNodeRefReadSpi.updateNodeOperateUserName(shId, ProcessUserTypeEnum.DEPT.getType(), deptId, deptName);
    }

    @Override
    public void deleteDept(Integer shId, Long deptId) {
        // 校验全部在事务外执行：其中「项目申报引用」是 Feign 调用，进事务会在持锁状态下等远端返回，
        // 且远端读不到本地未提交数据，是同进程内「自己等自己」的典型死锁场景
        getDeptOrThrow(shId, deptId);
        assertDeptNotReferencedByProcess(shId, deptId);
        assertDeptNotReferencedByDeclare(shId, deptId);
        // 校验通过后，只把「部门软删 + 成员级联软删」两步本地写包进短事务，保证两者原子
        transactionTemplate.executeWithoutResult(status -> {
            Date now = new Date();
            // 1) 软删部门
            XhySecretariatDept deptUpdate = new XhySecretariatDept();
            deptUpdate.setDeleted(true);
            deptUpdate.setUpdateTime(now);
            secretariatDeptMapper.updateByExampleSelective(deptUpdate, buildDeptExampleById(shId, deptId));
            // 2) 级联软删该部门全部成员：一条 update，不循环
            XhySecretariatDeptMember memberUpdate = new XhySecretariatDeptMember();
            memberUpdate.setDeleted(true);
            memberUpdate.setUpdateTime(now);
            secretariatDeptMemberMapper.updateByExampleSelective(memberUpdate, buildMemberExampleByDept(shId, deptId));
        });
    }

    @Override
    public Long addMember(Integer shId, Long deptId, Long userId, String deptJob) {
        getDeptOrThrow(shId, deptId);
        // 成员必须是本协会的已有用户：本期不做建档（搜不到即无法添加）
        getUserOrThrow(shId, userId);
        if (countDeptMember(shId, deptId, userId) > 0) {
            throw new ValidateException("该成员已在部门中");
        }
        XhySecretariatDeptMember member = new XhySecretariatDeptMember();
        member.setShId(shId);
        member.setDeptId(deptId);
        member.setUserId(userId);
        member.setDeptJob(normalizeDeptJob(deptJob));
        Date now = new Date();
        member.setCreateTime(now);
        member.setUpdateTime(now);
        member.setDeleted(false);
        secretariatDeptMemberMapper.insertSelective(member);
        return member.getId();
    }

    @Override
    public void updateMemberJob(Integer shId, Long memberId, String deptJob) {
        XhySecretariatDeptMember exist = getMemberOrThrow(shId, memberId);
        XhySecretariatDeptMember update = new XhySecretariatDeptMember();
        update.setId(exist.getId());
        update.setDeptJob(normalizeDeptJob(deptJob));
        update.setUpdateTime(new Date());
        secretariatDeptMemberMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void deleteMember(Integer shId, Long memberId) {
        XhySecretariatDeptMember exist = getMemberOrThrow(shId, memberId);
        XhySecretariatDeptMember update = new XhySecretariatDeptMember();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        secretariatDeptMemberMapper.updateByExampleSelective(update,
                buildMemberExampleById(shId, exist.getId()));
    }

    // ===================== 供 SecretariatDeptReadSpi 委派（流程域消费） =====================

    @Override
    public List<SecretariatDeptDto> getDeptList(Integer shId) {
        // 协会 id 无效时直接返回空，不拼查询：ZPExample 打开 notNull 校验，shId 为 null 时条件会抛 MapperException（500）
        if (shId == null || shId <= 0) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhySecretariatDept.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause("create_time desc, id desc");
        return secretariatDeptMapper.selectByExample(example).stream().map(e -> {
            SecretariatDeptDto dto = new SecretariatDeptDto();
            dto.setId(e.getId());
            dto.setDeptName(e.getDeptName());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public int countDeptMember(Integer shId, Long deptId, Long userId) {
        if (deptId == null || userId == null) {
            return 0;
        }
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deptId", deptId)
                .andEqualTo("userId", userId).andEqualTo("deleted", false);
        return secretariatDeptMemberMapper.selectCountByExample(example);
    }

    @Override
    public Map<Long, List<Long>> getUserIdMapByDeptIds(Integer shId, Collection<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        // 秘书处部门数量级为个位数~几十，单次 IN 不会触达 range_optimizer 上限，无需 BatchExecutor 分批
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("deptId", deptIds);
        List<XhySecretariatDeptMember> members = secretariatDeptMemberMapper.selectByExample(example);
        return members.stream().filter(e -> e.getUserId() != null)
                .collect(Collectors.groupingBy(XhySecretariatDeptMember::getDeptId,
                        Collectors.mapping(XhySecretariatDeptMember::getUserId, Collectors.toList())));
    }

    @Override
    public Map<Long, String> getDeptNameMapByIds(Integer shId, Collection<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhySecretariatDept.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("id", deptIds);
        return secretariatDeptMapper.selectByExample(example).stream()
                .filter(e -> e.getId() != null)
                .collect(Collectors.toMap(XhySecretariatDept::getId, XhySecretariatDept::getDeptName, (a, b) -> a));
    }

    @Override
    public List<Long> getDeptIdsByUserId(Integer shId, Long userId) {
        // 协会/用户 id 无效时直接返回空：无部门可归属，且 ZPExample 的 notNull 校验不接受 null 条件
        if (shId == null || shId <= 0 || userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", false);
        return secretariatDeptMemberMapper.selectByExample(example).stream()
                .map(XhySecretariatDeptMember::getDeptId).filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getDeptIds(Integer shId) {
        // 复用部门下拉的现成查询（已带 sh_id + deleted 条件、已排 create_time desc, id desc），
        // 只为取 id 再写一条 SQL 没有收益，且容易与下拉顺序不一致
        return getDeptList(shId).stream()
                .map(SecretariatDeptDto::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ===================== 私有辅助 =====================

    /**
     * 取部门并校验存在 + 属于本协会（所有按 deptId 的操作入口都先过这里，防跨协会越权）。
     */
    private XhySecretariatDept getDeptOrThrow(Integer shId, Long deptId) {
        if (deptId == null) {
            throw new ValidateException("部门不存在或已删除");
        }
        ZPExample example = new ZPExample(XhySecretariatDept.class);
        example.and().andEqualTo("shId", shId).andEqualTo("id", deptId).andEqualTo("deleted", false);
        XhySecretariatDept dept = secretariatDeptMapper.selectByExampleLimitOne(example);
        if (dept == null) {
            throw new ValidateException("部门不存在或已删除");
        }
        return dept;
    }

    /**
     * 取成员行并校验属于本协会（编辑/移除部门成员用）。
     */
    private XhySecretariatDeptMember getMemberOrThrow(Integer shId, Long memberId) {
        if (memberId == null) {
            throw new ValidateException("部门成员不存在或已移除");
        }
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("id", memberId).andEqualTo("deleted", false);
        XhySecretariatDeptMember member = secretariatDeptMemberMapper.selectByExampleLimitOne(example);
        if (member == null) {
            throw new ValidateException("部门成员不存在或已移除");
        }
        return member;
    }

    /**
     * 取用户并校验存在 + 属于本协会（成员只能从系统已有用户中选，禁止跨协会挂人）。
     */
    private XhyUser getUserOrThrow(Integer shId, Long userId) {
        Map<Long, XhyUser> userMap = userService.getByIds(Collections.singletonList(userId));
        XhyUser user = userMap == null ? null : userMap.get(userId);
        if (user == null || Boolean.TRUE.equals(user.getDeleted()) || !Objects.equals(shId, user.getShId())) {
            throw new ValidateException("该用户不存在或不属于本协会");
        }
        return user;
    }

    /**
     * 部门名称规范化：去掉首尾空格后不能为空（DTO 已校验必填，这里兜住"全空格"与直接调用 Service 的场景）。
     */
    private String normalizeDeptName(String deptName) {
        String name = deptName == null ? "" : deptName.trim();
        if (name.isEmpty()) {
            throw new ValidateException("部门名称不能为空");
        }
        if (name.length() > 50) {
            throw new ValidateException("部门名称不能超过50个字符");
        }
        return name;
    }

    private String normalizeDeptJob(String deptJob) {
        String job = deptJob == null ? "" : deptJob.trim();
        if (job.isEmpty()) {
            throw new ValidateException("部门职务不能为空");
        }
        if (job.length() > 50) {
            throw new ValidateException("部门职务不能超过50个字符");
        }
        return job;
    }

    /**
     * 部门名唯一性：只在本协会的部门之间校验（与用户组名无关，允许同名）。
     *
     * @param excludeId 改名时排除自身
     */
    private void assertDeptNameUnique(Integer shId, String deptName, Long excludeId) {
        ZPExample example = new ZPExample(XhySecretariatDept.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId)
                .andEqualTo("deptName", deptName).andEqualTo("deleted", false);
        if (excludeId != null) {
            criteria.andNotEqualTo("id", excludeId);
        }
        if (secretariatDeptMapper.selectCountByExample(example) > 0) {
            throw new ValidateException("部门名称已存在！");
        }
    }

    /**
     * 删除部门前的流程引用检查：被流程节点选为操作人时不允许删除。
     */
    private void assertDeptNotReferencedByProcess(Integer shId, Long deptId) {
        if (processNodeRefReadSpi == null) {
            // 见字段注释：宁可拒绝删除，也不能放行后留下指向不存在部门的节点
            log.error("ProcessNodeRefReadSpi 未注入，无法校验部门引用，已拒绝删除。shId={}, deptId={}", shId, deptId);
            throw new ValidateException("流程引用校验不可用，暂不能删除部门");
        }
        boolean referenced = processNodeRefReadSpi.existsNodeUsingOperateUser(
                shId, ProcessUserTypeEnum.DEPT.getType(), deptId);
        if (referenced) {
            throw new ValidateException("部门已被流程节点使用，不能删除");
        }
    }

    /**
     * 删除部门前的项目申报引用检查：申报的「管理部门」仍占用该部门时不允许删除。
     * <p>
     * 校验服务不可用（Feign 客户端未注入或调用异常）时**保守拒绝删除**，与流程引用检查同口径：
     * 放行会让申报的 manage_dept_id 指向已删除部门，这些申报对普通管理员直接不可见且无任何提示。
     */
    private void assertDeptNotReferencedByDeclare(Integer shId, Long deptId) {
        if (declareClient == null) {
            // 见字段注释：宁可拒绝删除，也不能放行后留下一批指向不存在部门的申报
            log.error("DeclareClient 未注入，无法校验项目申报引用，已拒绝删除部门。shId={}, deptId={}", shId, deptId);
            throw new ValidateException("项目申报引用校验不可用，暂不能删除部门");
        }
        Long count;
        try {
            count = declareClient.countDeclareByManageDept(shId, deptId);
        } catch (Exception e) {
            // 跨服务调用失败同样拒绝删除：不能把「查不到」当成「没被引用」，静默放行会产生脏数据
            log.error("项目申报引用校验失败，已拒绝删除部门。shId={}, deptId={}", shId, deptId, e);
            throw new ValidateException("项目申报引用校验失败，暂不能删除部门");
        }
        if (count == null) {
            // 服务端 count 恒有值（无引用返回 0），能解出 null 只可能是响应体异常（空体/异常体）。
            // 这种「查不到」绝不能当成「没被引用」放行：部门被软删后，绑定它的申报会对普通管理员不可见，
            // 且编辑页下拉取不到已删部门、会裸露 19 位雪花 id
            log.error("项目申报引用计数返回为空，已拒绝删除部门。shId={}, deptId={}", shId, deptId);
            throw new ValidateException("项目申报引用校验失败，暂不能删除部门");
        }
        if (count > 0) {
            // 告知被引用条数，并指引先调整这些申报的管理部门
            throw new ValidateException("该部门已被 " + count + " 个项目申报使用，请先调整这些申报的管理部门后再删除");
        }
    }

    private ZPExample buildDeptExampleById(Integer shId, Long deptId) {
        ZPExample example = new ZPExample(XhySecretariatDept.class);
        example.and().andEqualTo("shId", shId).andEqualTo("id", deptId).andEqualTo("deleted", false);
        return example;
    }

    private ZPExample buildMemberExampleById(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("id", memberId).andEqualTo("deleted", false);
        return example;
    }

    private ZPExample buildMemberExampleByDept(Integer shId, Long deptId) {
        ZPExample example = new ZPExample(XhySecretariatDeptMember.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deptId", deptId).andEqualTo("deleted", false);
        return example;
    }
}
