package com.shy.db.bo.listener;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.FormService;
import com.shy.db.util.ExcelImportUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 用户导入bo
 * @createTime 2023年12月26日 10:33:00
 */
public class CompanyImportListener extends AnalysisEventListener<Map<Integer, String>> {

    private final List<CompanyFormDto> data;

    private final Map<String, Integer> tagMap;

    private final Map<String, XhyFormField> fieldMap;

    private final Map<String, Integer> columnFieldMap;

    public CompanyImportListener(List<CompanyFormDto> list, FormService formService, Integer shId, Map<String, Integer> tagMap) {
        this.data = list;
        this.columnFieldMap = new HashMap<>();
        this.tagMap = tagMap;
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> fieldList = formService.getFields(shId, formConfig.getCompanyForm(), false);
        fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        ExcelImportUtil.checkHead(headMap, fieldMap, columnFieldMap);
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        int row = context.readRowHolder().getRowIndex() + 1;
        CompanyFormDto companyFormDto = new CompanyFormDto();

        List<FormFieldBo> fieldAnswers = new ArrayList<>();
        for (Map.Entry<String, XhyFormField> entry : fieldMap.entrySet()) {
            XhyFormField field = entry.getValue();
            String value = data.get(columnFieldMap.get(entry.getKey()));
            if (field.getRequired() && StringUtils.isBlank(value)) {
                throw new ValidateException("第{}行必填的字段：{}值不能为空！", row, field.getFieldName());
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, formFieldBo);
            formFieldBo.setAnswerItems(formFieldBo.dealAnswer(value, tagMap, true));
            fieldAnswers.add(formFieldBo);
        }
        companyFormDto.setFormAnswers(fieldAnswers);
        companyFormDto.fillPropertyValues();

        this.data.add(companyFormDto);
    }


    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }
}
