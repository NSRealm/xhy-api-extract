package com.shy.db.noRuleStrategy.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.NoRuleOptionValue;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleStrategy;
import com.shy.db.service.FormService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Component
public abstract class VariableRule implements NoRuleStrategy {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VariableRule.class);
    public static final String CURRENT_YEAR = "currentYear";
    public static final String CURRENT_MONTH = "currentMonth";
    public static final String CURRENT_DAY = "currentDay";
    @Autowired
    private FormService formService;

    @Override
    public void checkRuleSelf(XhyNoRule certNo) {
        List<FormFieldBo> fields = varFields(certNo.getShId(), certNo.getSubjectId());
        AssertUtils.error(fields.isEmpty(), "您还未配置表单字段");
        AssertUtils.error(certNo.getVariable() == null, "变量片段必须要绑定一个字段");
        List<String> fieldIdList = fields.stream().map(e -> e.getId().toString()).collect(Collectors.toList());
        fieldIdList.add(CURRENT_YEAR);
        fieldIdList.add(CURRENT_MONTH);
        fieldIdList.add(CURRENT_DAY);
        if (!fieldIdList.contains(certNo.getVariable())) {
            throw new ValidateException("变量字段与表单实际有的字段不一致");
        }
    }

    @Override
    public List<FormFieldBo> varFields(Integer shId, Long subjectId) {
        Long formId = this.getFormId(subjectId, shId);
        List<FormFieldBo> fields;
        if (formId == null) {
            fields = this.getFields(shId);
        } else {
            List<XhyFormField> fieldList = formService.getFields(shId, formId, false);
            fields = fieldList.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList());
        }
        fields.removeIf(e -> !e.getParamType().equals(FormFieldTypeEnum.DATE.getCode()) && !e.getParamType().equals(FormFieldTypeEnum.REGION.getCode()) && !e.getParamType().equals(FormFieldTypeEnum.SELECT.getCode()));
        return fields;
    }

    public abstract List<FormFieldBo> getFields(Integer shId);

    public abstract Long getFormId(Long subjectId, Integer shId);

    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        if (StringUtils.isBlank(noRule.getVariable())) {
            return "";
        }
        String answer = getVarAnswer(noBo, noRule.getOptionValues(), noRule.getVariable());
        //没有变量值，跳过编号的生成
        if (CommonUtil.isBlank(answer)) {
            return AssertUtils.throwMsg(noBo.getThrowException(), "当前编号生成规则中的<" + noRule.getFragName() + ">没有找到对应变量的值，请先设置对应变量的值后再生成！");
        }
        return answer;
    }

    private String getVarAnswer(XhyNoGenerateBo noBo, List<NoRuleOptionValue> optionValues, String variable) {
        Map<String, String> dateVariableMap = new HashMap<>();
        dateVariableMap.put(CURRENT_YEAR, DateUtil.format(new Date(), "yyyy"));
        dateVariableMap.put(CURRENT_MONTH, DateUtil.format(new Date(), "MM"));
        dateVariableMap.put(CURRENT_DAY, DateUtil.format(new Date(), "dd"));
        if (dateVariableMap.containsKey(variable)) {
            return dateVariableMap.get(variable);
        }
        List<FormFieldBo> fieldBos = noBo.getFormAnswers();
        if (fieldBos == null) {
            fieldBos = new ArrayList<>(0);
        }
        if (optionValues == null) {
            optionValues = new ArrayList<>(0);
        }
        Map<String, String> ovMap = optionValues.stream().collect(Collectors.toMap(e -> e.getId().toString(), NoRuleOptionValue::getValue));
        FormFieldBo fieldBo = fieldBos.stream().filter(e -> e.getId() != null && variable.equals(e.getId().toString())).findAny().orElse(null);
        if (fieldBo == null) {
            return "";
        }
        String answer = genAnswer(fieldBo, ovMap);
        if (FormFieldTypeEnum.DATE.getCode().equals(fieldBo.getParamType())) {
            answer = fieldBo.finalDateAnswer(answer).replaceAll("-", "").replaceAll("/", "");
        }
        return answer;
    }

    private String genAnswer(FormFieldBo fieldBo, Map<String, String> ovMap) {
        if ((FormFieldTypeEnum.SELECT.getCode().equals(fieldBo.getParamType()) || FormFieldTypeEnum.REGION.getCode().equals(fieldBo.getParamType())) && CollUtil.isNotEmpty(fieldBo.getAnswerItems())) {
            return ovMap.getOrDefault(fieldBo.getAnswerItems().get(0).getBizValue(), "");
        }
        if (StringUtils.isNotBlank(fieldBo.getAnswer())) {
            return fieldBo.getAnswer();
        }
        if (StringUtils.isNotBlank(fieldBo.getDefaultValue())) {
            return fieldBo.getDefaultValue();
        }
        if (StaticFieldPool.AWARD_TIME.getFieldProperty().equals(fieldBo.getFieldProperty()) || StaticFieldPool.JOIN_TIME.getFieldProperty().equals(fieldBo.getFieldProperty())) {
            return DateUtil.format(new Date(), "yyyy/MM/dd");
        }
        return "";
    }
}
