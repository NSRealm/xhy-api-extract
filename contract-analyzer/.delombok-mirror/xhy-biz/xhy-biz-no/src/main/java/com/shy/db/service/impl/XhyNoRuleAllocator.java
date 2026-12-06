package com.shy.db.service.impl;

import com.shy.db.dao.XhyCertNoMapper;
import com.shy.db.dao.XhyNoJobLevelConfigMapper;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 编号规则游标的**原子分配器**（独立短事务）。
 * <p>
 * 为什么单独做一个 bean：
 * <ol>
 *     <li>分配必须在**新事务**里提交（{@code REQUIRES_NEW}）—— ① 由数据库行锁保证并发不会分配到同一个值；
 *         ② 外层业务事务回滚时**不回退游标**（沿用原「独立事务回写游标」的既有语义，已发出去的号不回收）；</li>
 *     <li>写在 {@code XhyNoServiceImpl} 内部会出现"同类自调用 → 注解失效"（事务不生效）；</li>
 *     <li>让编号策略类反向调用 {@code XhyNoService} 会形成循环依赖
 *         （{@code XhyNoServiceImpl} → {@code NoRuleFactory} → 策略 bean），Spring Boot 2.7 默认禁止循环引用；</li>
 *     <li>本 bean 只依赖 mapper，无环、可单测。</li>
 * </ol>
 *
 * @author lxl
 * @since 2026-09-15
 */
@Service
public class XhyNoRuleAllocator {

    @Resource
    private XhyCertNoMapper noRuleMapper;
    @Resource
    private XhyNoJobLevelConfigMapper noJobLevelConfigMapper;

    /**
     * 原子分配：把规则当前值自增 inc，并返回分配到的绝对值（不含前缀/常量片段，仅递增片段本身的值）。
     * <p>
     * 同一事务内先 UPDATE 再 SELECT：MySQL 里本事务已持有该行锁，读到的是自己刚写入的值，安全且无需依赖
     * {@code LAST_INSERT_ID} 之类的方言技巧。
     * <p>
     * {@code inc > 1} 时返回的是区间上界（区间 = {@code [上界-inc+1, 上界]}），批量补号据此一次性申请整段区间、
     * 再在内存里逐条取值：规则行写锁只持有这一条 UPDATE（毫秒级），不会挡住并发的取号。
     *
     * @param ruleId 规则行 id（{@code xhy_no_rule.id}）
     * @param inc    本次递增步长（单号取 1，批量取分片条数）
     * @return 分配到的当前值；规则不存在时返回 null
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Integer allocate(Integer ruleId, int inc) {
        if (ruleId == null) {
            return null;
        }
        noRuleMapper.incrCurrentValue(ruleId, inc);
        XhyNoRule rule = noRuleMapper.selectByPrimaryKey(ruleId);
        return rule == null ? null : rule.getCurrentValue();
    }

    /**
     * 按分支机构的原子分配（任职编号「递增-按分支机构」分段用）：计数器是 {@code xhy_no_job_level_config}
     * 里 (规则, 分支机构) 那一行，与 {@code xhy_no_rule} 游标无关。
     * <p>
     * 与 {@link #allocate} 同样是**独立短事务、自身提交**：{@code inc = 1} 是单号、{@code inc = 片内该分支条数}
     * 是整段区间（返回区间上界），失败不回退游标（跳号）。
     * <p>
     * 该表没有唯一键，所以"行不存在"时先 {@code select ... for update} 拿住索引间隙锁再插入：
     * 并发的首次建行只有一个能成功，从代码层面保证 {@code (no_id, branch_id)} 唯一。
     *
     * @param startValue 该分支计数行的初始值（取规则里该片段的起始值），仅在首次建行时使用
     * @return 分配后的当前值（区间上界）；参数缺失或行读不回来时返回 null
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Integer allocateBranchNo(Integer shId, Integer noId, Integer branchId, Integer startValue, int inc) {
        if (shId == null || noId == null) {
            return null;
        }
        // 分支机构为空按总会（0）处理；总会也是一条独立序列
        int branch = branchId == null ? 0 : branchId;
        int start = startValue == null ? 0 : startValue;
        XhyNoJobLevelConfig config = noJobLevelConfigMapper.lockByBranchId(shId, noId, branch);
        if (config == null) {
            // 首次使用该分支：懒建计数行，当前值放到"起始值 - 1"，这样第一个号就是起始值
            Date now = new Date();
            config = new XhyNoJobLevelConfig();
            config.setShId(shId);
            config.setNoId(noId);
            config.setBranchId(branch);
            config.setJobLevelId(0);
            config.setStartValue(start);
            config.setCurrentValue(start - 1);
            config.setDeleted(false);
            config.setCreateTime(now);
            config.setUpdateTime(now);
            noJobLevelConfigMapper.insertSelective(config);
        }
        // UPDATE 只返回影响行数，分配到的绝对值要在同一事务内读回（本事务已持有该行写锁，读到的是自己刚写入的值）。
        noJobLevelConfigMapper.incrBranchCurrentValue(shId, noId, branch, inc);
        XhyNoJobLevelConfig after = noJobLevelConfigMapper.selectByBranchId(shId, noId, branch);
        return after == null ? null : after.getCurrentValue();
    }

    /**
     * 职级维度的原子分配（会员编号「递增-会员职级」用）：计数器是 {@code xhy_no_job_level_config} 里
     * (规则, 职级) 那一行，与 {@code xhy_no_rule} 游标无关，语义同 {@link #allocateBranchNo}。
     * <p>
     * 维度行由配置规则时写入（{@code XhyNoServiceImpl.updateMemberNoList}），不需要懒建；
     * UPDATE 带 {@code max_value} 上限，超上限时影响 0 行 → 返回 null，让策略原有的
     * "该职级已无可用编号，请重新分配该职务起始值"提示生效（且不消耗号）。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Integer allocateJobLevelNo(Integer shId, Integer noId, Integer jobLevelId, int inc) {
        if (shId == null || noId == null || jobLevelId == null) {
            return null;
        }
        int updated = noJobLevelConfigMapper.incrJobLevelCurrentValue(shId, noId, jobLevelId, inc);
        if (updated <= 0) {
            return null;
        }
        XhyNoJobLevelConfig after = selectByJobLevelId(shId, noId, jobLevelId);
        return after == null ? null : after.getCurrentValue();
    }

    /**
     * 分类维度的原子分配（会员编号「递增-分类」用）：计数器是 (规则, 编号分类) 那一行，其余同
     * {@link #allocateJobLevelNo}。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Integer allocateTagNo(Integer shId, Integer noId, Long tagId, int inc) {
        if (shId == null || noId == null || tagId == null) {
            return null;
        }
        int updated = noJobLevelConfigMapper.incrTagCurrentValue(shId, noId, tagId, inc);
        if (updated <= 0) {
            return null;
        }
        XhyNoJobLevelConfig after = selectByTagId(shId, noId, tagId);
        return after == null ? null : after.getCurrentValue();
    }

    private XhyNoJobLevelConfig selectByJobLevelId(Integer shId, Integer noId, Integer jobLevelId) {
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", noId)
                .andEqualTo("jobLevelId", jobLevelId).andEqualTo("deleted", false);
        return noJobLevelConfigMapper.selectByExampleLimitOne(example);
    }

    private XhyNoJobLevelConfig selectByTagId(Integer shId, Integer noId, Long tagId) {
        ZPExample example = new ZPExample(XhyNoJobLevelConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("noId", noId)
                .andEqualTo("tagId", tagId).andEqualTo("deleted", false);
        return noJobLevelConfigMapper.selectByExampleLimitOne(example);
    }
}
