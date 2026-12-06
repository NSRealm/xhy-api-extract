package com.shy.db.noRuleStrategy.impl;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.service.XhyNoConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@NoRuleHandler(type = XhyNoEnum.INCREASE_JOB_LEVEL, noType = {NoTypeEnum.MEMBER_NO_COMMON, NoTypeEnum.MEMBER_NO_COMPANY, NoTypeEnum.MEMBER_NO_USER})
public class IncreaseJobLevelRule extends IncreaseRule {

    @Resource
    private XhyNoConfigService xhyNoConfigService;

    @Override
    public void checkRuleSelf(XhyNoRule noRule) {
        AssertUtils.error(!CommonUtil.collectionIsNotNull(noRule.getNoJobLevelConfigList()), "编号标签不能为空！");
    }

    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        // 递增-会员职级
        XhyNoJobLevelConfig theNoJobLevelConfig = xhyNoConfigService.findByJobLevelId(noRule.getShId(), noRule.getId(), noBo.getJobLevelId());
        return getByJobTagConfig(noBo, theNoJobLevelConfig, noRule);
    }

    @Override
    public void updateCurrentValue(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        // 已原子分配的片段：游标在分配时已推进，这里跳过（否则会双倍推进）
        if (noBo.getAllocatedValues() != null && noBo.getAllocatedValues().containsKey(noRule.getId())) {
            return;
        }
        XhyNoJobLevelConfig theNoJobLevelConfig = xhyNoConfigService.findByJobLevelId(noRule.getShId(), noRule.getId(), noBo.getJobLevelId());
        theNoJobLevelConfig.setCurrentValue(noBo.getInc() + theNoJobLevelConfig.getCurrentValue());
        xhyNoConfigService.updateById(theNoJobLevelConfig);
    }
}
