package com.shy.db.noRuleStrategy.impl;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.noRuleStrategy.NoRuleStrategy;
import com.shy.db.service.XhyNoConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@NoRuleHandler(type = XhyNoEnum.CONSTANT_TAG, noType = NoTypeEnum.COMMON_NO)
public class ConstantTagRule implements NoRuleStrategy {

    @Resource
    private XhyNoConfigService xhyNoConfigService;

    @Override
    public void checkRuleSelf(XhyNoRule noRule) {
        AssertUtils.error(!CommonUtil.collectionIsNotNull(noRule.getNoJobLevelConfigList()), "编号标签配置不能为空！");
    }

    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        if (noBo.getTagId() == null) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "未设置编号标签");
        }
        // 递增-会员职级
        XhyNoJobLevelConfig theNoJobLevelConfig = xhyNoConfigService.findByTagId(noRule.getShId(), noRule.getId(), noBo.getTagId());
        if (theNoJobLevelConfig == null || CommonUtil.isBlank(theNoJobLevelConfig.getDefaultValue())) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "请检查当前编号生成规则中的<" + noRule.getFragName() + ">，没有设置对应职级的规则或默认值为空！");
        }
        return theNoJobLevelConfig.getDefaultValue();
    }

}
