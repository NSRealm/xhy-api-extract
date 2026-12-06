package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dto.FormImportDto;
import com.shy.db.entity.XhyFormField;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.db.service.FormService;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月19日 11:35:00
 */
public class FormImportListener implements ReadListener<FormImportDto> {

    private final FormService formService;

    private final Set<String> existNames;

    private final List<XhyFormField> questions;

    private final Integer shId;

    private final Long formId;

    private final Long pageId;

    public FormImportListener(FormService formService, Set<String> existNames, Integer shId,
                              Long formId, Long pageId) {
        this.formService = formService;
        this.existNames = existNames;
        this.shId = shId;
        this.formId = formId;
        this.pageId = pageId;
        this.questions = new ArrayList<>();
    }

    @Override
    public void invoke(FormImportDto data, AnalysisContext context) {
        int row = context.readRowHolder().getRowIndex() + 1;
        if (StringUtils.isBlank(data.getName())) {
            throw new ValidateException("第{}行字段名称不能为空！", row);
        }
        if (existNames.contains(data.getName())) {
            throw new ValidateException("第{}行字段名称已存在！", row);
        }
        FormFieldTypeEnum paramEnum = FormFieldTypeEnum.getByDesc(data.getParamType());
        if (paramEnum == null) {
            throw new ValidateException("第{}行字段类型不合法！", row);
        }
        if (FormFieldTypeEnum.hasOption(paramEnum.getCode())) {
            if (StringUtils.isBlank(data.getOptions())) {
                throw new ValidateException("第{}行缺少选项数据！", row);
            }
        }
        XhyFormField formQuestion = new XhyFormField();
        formQuestion.setShId(shId);
        formQuestion.setParamType(paramEnum.getCode());
        formQuestion.setRequired("是".equals(data.getRequired()));
        formQuestion.setFieldName(data.getName());
        formQuestion.setSortOrder(existNames.size() + 1);
        formQuestion.setFormId(formId);
        formQuestion.setPageId(pageId);
        formQuestion.setTipMsg(data.getTipMsg());
        formQuestion.setDeleted(false);
        formQuestion.setId(SequenceUtils.getLongSequence());
        FormParamLimit paramLimit = FormParamLimit.builder()
                .fileNum(data.getFileNum())
                .fileSize(data.getFileSize())
                .allowZip("是".equals(data.getAllowZip()))
                .maxLimitLength(data.getMaxLimitLength())
                .minLimitLength(data.getMinLimitLength())
                .build();

        formQuestion.setFormParamLimit(paramLimit);
        if (FormFieldTypeEnum.hasOption(paramEnum.getCode())) {
            List<FormOption> optionList = Arrays.stream(data.getOptions().split("\n")).map(e -> {
                FormOption option = new FormOption();
                option.setT(e);
                option.setId(RandomUtil.randomInt(0, 99999));
                return option;
            }).collect(Collectors.toList());
            formQuestion.setOption(optionList);
        }
        existNames.add(data.getName());
        questions.add(formQuestion);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (questions.isEmpty()) {
            return;
        }
        Date now = new Date();
        questions.forEach(e -> {
            e.setCreateTime(now);
            e.setUpdateTime(now);
        });
        formService.batchInsertField(questions);
    }
}
