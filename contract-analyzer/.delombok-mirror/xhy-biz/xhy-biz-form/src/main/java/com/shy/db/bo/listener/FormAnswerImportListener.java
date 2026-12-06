package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.*;
import com.shy.db.service.FormService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.stream.Collectors;

public class FormAnswerImportListener extends AnalysisEventListener<LinkedHashMap<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormAnswerImportListener.class);
    private final FormService formService;
    private final Long formId;
    private final Integer shId;
    private final Map<Integer, XhyFormField> fieldMap;
    private final List<XhyFormAnswer> results;

    public FormAnswerImportListener(Integer shId, Long formId, FormService formService, List<XhyFormAnswer> answers) {
        super();
        this.formService = formService;
        this.formId = formId;
        this.shId = shId;
        results = answers;
        fieldMap = new HashMap<>();
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex != 0) {
            return;
        }
        if (headMap == null || headMap.isEmpty()) {
            throw new ValidateException("解析错误，请确认表头是否在excel文件第一行！");
        }
        List<XhyFormField> fieldList = formService.getFields(shId, formId, false);
        //系统配置的字段
        Map<String, XhyFormField> map = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e));
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            //根据表头获取证书字段
            XhyFormField field = map.get(entry.getValue());
            if (field == null) {
                throw new ValidateException("未找到表头：" + entry.getValue() + ",对应的字段!");
            }
            fieldMap.put(entry.getKey(), field);
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext analysisContext) {
        List<String> values = data.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (values.isEmpty()) {
            return;
        }
        long recordId = SequenceUtils.getLongSequence();
        int rowNum = analysisContext.readRowHolder().getRowIndex() + 1;
        List<FormFieldBo> fieldBos = new ArrayList<>();
        Date now = new Date();
        for (Map.Entry<Integer, XhyFormField> entry : fieldMap.entrySet()) {
            XhyFormField field = entry.getValue();
            String answer = data.get(entry.getKey());
            //图片上传
            if (FormFieldTypeEnum.needHyperlink(field.getParamType())) {
                continue;
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, formFieldBo);
            if (field.getRequired() && StringUtils.isBlank(answer)) {
                throw new ValidateException("第" + rowNum + "行数据" + field.getFieldName() + "不合法，输入不能为空！");
            }
            //选择题类型  处理选项
            if (CommonUtil.isNotBlank(answer)) {
                if (FormFieldTypeEnum.hasOption(field.getParamType())) {
                    List<FormOption> options = field.getOption();
                    if (CollUtil.isEmpty(options)) {
                        throw new ValidateException("请联系秘书处配置-" + field.getFieldName() + "字段的选项值！");
                    }
                    //查找与excel相同值的选项值
                    FormOption option = options.stream().filter(e -> e.getT().equals(answer)).findAny().orElse(null);
                    if (option == null || option.getId() == null) {
                        throw new ValidateException("第" + rowNum + "行数据" + field.getFieldName() + "不合法，可选输入为：" + options.stream().map(FormOption::getT).collect(Collectors.joining(",")));
                    }
                }
                formFieldBo.setAnswerItems(formFieldBo.dealAnswer(answer, null, true));
            }
            fieldBos.add(formFieldBo);
        }
        List<XhyFormAnswer> answerList = fieldBos.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId)).entrySet().stream().map(e -> {
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setFormId(formId);
            formAnswer.setRecordId(recordId);
            formAnswer.setCreateTime(now);
            formAnswer.setId(SequenceUtils.getLongSequence());
            formAnswer.setUpdateTime(now);
            formAnswer.setPageId(e.getKey());
            formAnswer.setShId(shId);
            formAnswer.setAnswers(e.getValue());
            formAnswer.setAnswer(formAnswer.assembleAnswerMap());
            return formAnswer;
        }).collect(Collectors.toList());
        results.addAll(answerList);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!results.isEmpty()) {
            formService.batchInsertAnswerWithDealOptionCounter(shId, formId, results);
        }
    }
}
