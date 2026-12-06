package com.shy.db.noRuleStrategy.impl;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.noRuleStrategy.NoRuleStrategy;
import org.springframework.stereotype.Component;

@Component
@NoRuleHandler(type = XhyNoEnum.INCREASE, noType = NoTypeEnum.COMMON_NO)
public class IncreaseRule implements NoRuleStrategy {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IncreaseRule.class);

    @Override
    public void checkRuleSelf(XhyNoRule noRule) {
        AssertUtils.error(noRule.getStartValue() == null, "递增片段必须要有一个起始值");
        int startValueLen = String.valueOf(noRule.getStartValue()).length();
        Integer length = noRule.getLength();
        AssertUtils.error(length == null || length < startValueLen, "递增片段的长度不能为空且需大于等于初始值");
    }

    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        // 原子分配路径（会员编号等）：直接用分配到的绝对值 —— 游标已在分配时推进，不能再叠加 inc
        Integer allocated = noBo.getAllocatedValues() == null ? null : noBo.getAllocatedValues().get(noRule.getId());
        log.info("======编号自增规则：{}，当前值：{}，已分配值：{}，步长：{}", noRule.getFragName(), noRule.getCurrentValue(), allocated, noBo.getInc());
        // 未走原子分配时：当前值加上增量
        int partNo = allocated != null ? allocated : noRule.getCurrentValue() + noBo.getInc();
        if (String.valueOf(partNo).length() > noRule.getLength()) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "当前编号生成规则中的<" + noRule.getFragName() + ">长度已超过限制，请前往扩容再进行后续操作！");
        }
        return String.format("%0" + noRule.getLength() + "d", partNo);
    }

    protected String getByJobTagConfig(XhyNoGenerateBo noBo, XhyNoJobLevelConfig theNoJobLevelConfig, XhyNoRule noRule) {
        if (theNoJobLevelConfig == null || theNoJobLevelConfig.getStartValue() == null) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "请检查当前编号生成规则中的<" + noRule.getFragName() + ">，没有设置对应职级的规则或起始值为空！");
        }
        // 增加职级的递增部分：原子分配路径直接用分配到的绝对值（游标已在分配时推进，不能再叠加 inc）；
        // 未原子分配时（老路径）仍是"配置行的当前值 + inc"
        Integer allocated = noBo.getAllocatedValues() == null ? null : noBo.getAllocatedValues().get(noRule.getId());
        int partNo = allocated != null ? allocated : theNoJobLevelConfig.getCurrentValue() + noBo.getInc();
        if (partNo > theNoJobLevelConfig.getMaxValue()) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "您设置的级别最高的职务在当前编号生成规则中的<" + noRule.getFragName() + ">已没有可用的编号，请重新分配该职务起始值！");
        }
        if (noRule.getLength() != null && String.valueOf(partNo).length() > noRule.getLength()) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "当前编号生成规则中的<" + noRule.getFragName() + ">长度已超过限制，请前往扩容再进行后续操作！");
        }
        return String.format("%0" + noRule.getLength() + "d", partNo);
    }

    @Override
    public void updateCurrentValue(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        // 已原子分配的片段：游标在分配时已推进，这里跳过（否则会双倍推进）
        if (noBo.getAllocatedValues() != null && noBo.getAllocatedValues().containsKey(noRule.getId())) {
            return;
        }
        noRule.setCurrentValue(noRule.getCurrentValue() + noBo.getInc());
    }
}
