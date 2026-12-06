package com.shy.db.noRuleStrategy.impl;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;

/**
 * 项目申报编号的变量分段：只开放系统年/月/日，不绑定申报表单字段。
 * <p>
 * 必须覆盖父类 {@code checkRuleSelf}：父类会要求协会已配表单字段，否则配「年」都会失败。
 */
@Component
@NoRuleHandler(type = XhyNoEnum.VARIABLE, noType = NoTypeEnum.PROJECT_DECLARE_NO)
public class VariableDeclareRule extends VariableRule {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VariableDeclareRule.class);

    @Override
    public void checkRuleSelf(XhyNoRule noRule) {
        // 申报编号不绑表单字段，变量只能是内置日期，避免配置页被「未配表单」拦住
        AssertUtils.error(noRule.getVariable() == null, "变量片段必须要绑定一个字段");
        boolean dateVar = CURRENT_YEAR.equals(noRule.getVariable()) || CURRENT_MONTH.equals(noRule.getVariable()) || CURRENT_DAY.equals(noRule.getVariable());
        AssertUtils.error(!dateVar, "项目申报编号变量仅支持年、月、日");
    }

    @Override
    public List<FormFieldBo> varFields(Integer shId, Long subjectId) {
        // 前端用内置年/月/日列表，这里不返回表单字段
        return Collections.emptyList();
    }

    @Override
    public List<FormFieldBo> getFields(Integer shId) {
        return Collections.emptyList();
    }

    @Override
    public Long getFormId(Long subjectId, Integer shId) {
        return null;
    }
}
