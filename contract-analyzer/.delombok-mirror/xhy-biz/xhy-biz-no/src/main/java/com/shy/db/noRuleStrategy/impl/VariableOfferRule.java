package com.shy.db.noRuleStrategy.impl;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.NoRuleOptionValue;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.NoTypeEnum;
import com.shy.common.enums.XhyNoEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyNoRule;
import com.shy.db.noRuleStrategy.NoRuleHandler;
import com.shy.db.service.FormService;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任职编号 - 变量分段策略
 * <p>
 * 与会员编号的变量策略差异：
 * 1. 变量字段来自任职表单（offer_form），不是会员字段池的页面字段；
 * 2. 任职职务字段 paramType 是 selectMore（多项选择），基类会把它过滤掉、且不做"选项编号"映射，这里补上。
 */
@Component
@NoRuleHandler(type = XhyNoEnum.VARIABLE, noType = NoTypeEnum.OFFER_NO)
public class VariableOfferRule extends VariableRule {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VariableOfferRule.class);
    @Resource
    private FormService formService;

    @Override
    public List<FormFieldBo> getFields(Integer shId) {
        return Collections.emptyList();
    }

    @Override
    public Long getFormId(Long subjectId, Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return formConfig == null ? null : formConfig.getOfferForm();
    }

    /**
     * 变量候选字段：基类给出 date/region/select，这里把 selectMore（任职职务）补回来
     */
    @Override
    public List<FormFieldBo> varFields(Integer shId, Long subjectId) {
        List<FormFieldBo> fields = super.varFields(shId, subjectId);
        Long formId = getFormId(subjectId, shId);
        if (formId == null) {
            return fields;
        }
        Set<Long> existIds = fields.stream().map(FormFieldBo::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<FormFieldBo> selectMoreFields = formService.getFields(shId, formId, false).stream().filter(e -> FormFieldTypeEnum.SELECT_MORE.getCode().equals(e.getParamType())).filter(e -> !existIds.contains(e.getId())).map(XhyFormField::trans2Bo).collect(Collectors.toList());
        fields.addAll(selectMoreFields);
        return fields;
    }

    /**
     * 分段取值：只补"下拉类字段（含多选的任职职务）按选项编号取值"这一段，其余全部交回父类。
     * <p>
     * 变量只有两类：任职表单字段 id（纯数字）与**内置变量**（`currentYear`/`currentMonth`/`currentDay`，非数字）。
     * 内置变量、时间字段、地区字段在父类里已有取值口径（含日期的 {@code yyyyMMdd} 处理），
     * 这里必须先放行给父类，否则年/月/日这类变量会走到"字段查找"分支而被判成字段不存在。
     * <p>
     * 下拉类字段的"取不到值"按原因分别提示，便于在控制台上直接定位：
     * ① 该任职这一项本身没值；② 规则里没给这一项配置编号。
     */
    @Override
    public String genPartNo(XhyNoGenerateBo noBo, XhyNoRule noRule) {
        String variable = noRule.getVariable();
        // 非"表单字段 id"的变量（年/月/日等内置变量）直接走父类
        if (CommonUtil.isBlank(variable) || !CommonUtil.isNumeric(variable)) {
            return super.genPartNo(noBo, noRule);
        }
        FormFieldBo fieldBo = findVariableField(noBo, variable);
        if (fieldBo == null) {
            // 绑的是字段 id 但表单里没有：字段被删/换了表单，提示去重新选字段
            return AssertUtils.throwMsg(noBo.getThrowException(), String.format("任职编号生成失败：任职编号规则里的「%s」绑定的字段已不存在，请到「职务设置-任职编号设置」重新选择变量字段！", CommonUtil.isNotBlank(noRule.getFragName()) ? noRule.getFragName() : "变量分段"));
        }
        if (!isOptionField(fieldBo)) {
            // 时间/地区等字段沿用父类逻辑
            return super.genPartNo(noBo, noRule);
        }
        FormAnswerItem firstAnswer = firstAnswerItem(fieldBo);
        if (firstAnswer == null) {
            return AssertUtils.throwMsg(noBo.getThrowException(), String.format("任职编号生成失败：该任职的「%s」为空，请先完善任职信息后再生成（编号分段：%s）！", fieldDisplayName(fieldBo, noRule), fragmentName(noRule, fieldBo)));
        }
        String code = matchOptionCode(firstAnswer.getBizValue(), noRule.getOptionValues());
        if (CommonUtil.isBlank(code)) {
            return AssertUtils.throwMsg(noBo.getThrowException(), String.format("任职编号生成失败：任职编号规则里的「%s」还没有为%s配置编号，请到「职务设置-任职编号设置」补上后再生成（编号分段：%s）！", fragmentName(noRule, fieldBo), optionLabel(firstAnswer), fieldDisplayName(fieldBo, noRule)));
        }
        return code;
    }

    private boolean isOptionField(FormFieldBo fieldBo) {
        return FormFieldTypeEnum.SELECT.getCode().equals(fieldBo.getParamType()) || FormFieldTypeEnum.SELECT_MORE.getCode().equals(fieldBo.getParamType());
    }

    /**
     * 按变量（字段 id）从编号上下文里取字段答案
     */
    private FormFieldBo findVariableField(XhyNoGenerateBo noBo, String variable) {
        List<FormFieldBo> formAnswers = noBo.getFormAnswers();
        if (CommonUtil.isBlank(variable) || CommonUtil.collectionIsNull(formAnswers)) {
            return null;
        }
        return formAnswers.stream().filter(e -> e.getId() != null && variable.equals(e.getId().toString())).findAny().orElse(null);
    }

    /**
     * 第一个选中项（多选只取第一个：任职记录本身只有一个职务）；没有值返回 null
     */
    private FormAnswerItem firstAnswerItem(FormFieldBo fieldBo) {
        List<FormAnswerItem> answerItems = fieldBo.getAnswerItems();
        if (CommonUtil.collectionIsNull(answerItems)) {
            return null;
        }
        FormAnswerItem firstAnswer = answerItems.get(0);
        if (firstAnswer == null || CommonUtil.isBlank(firstAnswer.getBizValue())) {
            return null;
        }
        return firstAnswer;
    }

    /**
     * 选项 -> 编号：按选中项的 bizValue（分支/职务 id）查规则里配置的编号
     */
    private String matchOptionCode(String bizValue, List<NoRuleOptionValue> optionValues) {
        if (CommonUtil.collectionIsNull(optionValues)) {
            return "";
        }
        Map<String, String> optionValueMap = optionValues.stream().filter(e -> e.getId() != null).collect(Collectors.toMap(e -> e.getId().toString(), NoRuleOptionValue::getValue, (a, b) -> a));
        return optionValueMap.getOrDefault(bizValue, "");
    }

    /**
     * 选项的可读名：取答案里的显示名；拿不到显示名时给一对空括号（具体 id 在报文末尾的"任职定位"里给出）
     */
    private String optionLabel(FormAnswerItem answer) {
        String label = answer.getAnswer();
        if (CommonUtil.isBlank(label) || Objects.equals(label, answer.getBizValue())) {
            return "「」";
        }
        return "「" + label + "」";
    }

    /**
     * 分段名（没填分段名时退回字段名）
     */
    private String fragmentName(XhyNoRule noRule, FormFieldBo fieldBo) {
        if (CommonUtil.isNotBlank(noRule.getFragName())) {
            return noRule.getFragName();
        }
        return CommonUtil.isNotBlank(fieldBo.getFieldName()) ? fieldBo.getFieldName() : "编号分段";
    }

    /**
     * 字段的可读名（没填字段名时退回分段名）
     */
    private String fieldDisplayName(FormFieldBo fieldBo, XhyNoRule noRule) {
        return CommonUtil.isNotBlank(fieldBo.getFieldName()) ? fieldBo.getFieldName() : fragmentName(noRule, fieldBo);
    }
}
