package com.shy.db.noRuleStrategy;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyNoJobLevelConfig;
import com.shy.db.entity.XhyNoRule;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public interface NoRuleStrategy {

    /**
     * 校验规则片段合法性
     * @param noRule 规则片段
     */
     default void checkRule(XhyNoRule noRule){
         AssertUtils.error(noRule == null || noRule.getType() == null || XhyNoEnum.getByType(noRule.getType()) == null
                 || noRule.getShId() == null || StringUtils.isBlank(noRule.getFragName()), "参数异常");
         AssertUtils.error(noRule.getNoRuleType() == null, "编号规则类型不能为空！");
         XhyNoEnum type = XhyNoEnum.getByType(noRule.getType());
         AssertUtils.error(type == null, "参数错误");
         checkRuleSelf(noRule);
    }

    void checkRuleSelf(XhyNoRule noRule);

    default List<FormFieldBo> varFields(Integer shId, Long subjectId){
        return null;
    }

    /**
     * 生成片段值
     *
     * @param noBo 规则片段
     */
    default String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        return noRule.getDefaultValue();
    }

    /**
     * 修改片段递增值
     * @param noBo 规则片段
     */
    default void updateCurrentValue(XhyNoGenerateBo noBo, XhyNoRule noRule){

    }

}
