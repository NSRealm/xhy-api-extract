package com.shy.db.noRuleStrategy.impl;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.service.impl.XhyNoRuleAllocator;
import org.springframework.stereotype.Component;

/**
 * 任职编号 - 递增分段（**按分支机构独立计数**）。
 * <p>
 * 与「递增」的区别只在"计数器落在哪"：本类型的计数器是 {@code xhy_no_job_level_config} 里
 * (规则, 分支机构) 那一行，每个分支机构（含总会 {@code branchId=0}）各自一条序列，互不影响。
 * <p>
 * 号仍由 {@link XhyNoRuleAllocator#allocateBranchNo} 在**独立短事务**里原子分配
 * （触发点在 {@code XhyNoServiceImpl.allocateIncrFragments}：拼号前把分配值放进 {@code noBo.allocatedValues}），
 * 本类只负责拼号 —— 不读写 {@code xhy_no_rule} 游标，也不做"读改写"。
 */
@Component
@NoRuleHandler(type = XhyNoEnum.INCREASE_BRANCH, noType = NoTypeEnum.OFFER_NO)
public class IncreaseBranchRule extends IncreaseRule {

    /**
     * 用分配器取到的分支号拼号。
     * <p>
     * 没有分配值时**直接报错**：本类型不存在"读 {@code xhy_no_rule} 当前值"的兜底口径，
     * 出现即说明调用方绕过了编号生成入口（拼号必须走 {@code XhyNoService.genNo} 的原子分配）。
     */
    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        AssertUtils.error(noBo.getAllocatedValues() == null
                        || !noBo.getAllocatedValues().containsKey(noRule.getId()),
                "按分支机构计数的分段未取到号：请通过任职编号生成入口使用（新增任职 / 详情页生成 / 批量补号）！");
        // 分配值已在 allocatedValues 里，父类直接用绝对值拼号（含长度校验与超长提示）
        return super.genPartNo(noBo, noRule);
    }
}
