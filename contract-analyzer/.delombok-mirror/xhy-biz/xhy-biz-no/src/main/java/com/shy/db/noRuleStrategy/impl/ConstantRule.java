package com.shy.db.noRuleStrategy.impl;

import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.noRuleStrategy.NoRuleStrategy;
import org.springframework.stereotype.Component;

@Component
@NoRuleHandler(type = XhyNoEnum.CONSTANT, noType = NoTypeEnum.COMMON_NO)
public class ConstantRule implements NoRuleStrategy {

    @Override
    public void checkRuleSelf(XhyNoRule noRule) {
        AssertUtils.error(CommonUtil.isBlank(noRule.getDefaultValue()), "固定片段必须要有一个默认值");

        AssertUtils.error(noRule.getDefaultValue() != null && noRule.getLength() != null &&
                noRule.getDefaultValue().length() != noRule.getLength(), "固定片段的长度应与默认值保持一致");

    }

}
