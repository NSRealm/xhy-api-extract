package com.shy.db.member.listener;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.DataImportNecessaryColumn;
import com.shy.db.entity.XhyFormField;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/23
 */
public class GuestDataImportListener extends AnalysisEventListener<Map<Integer, String>> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final List<UserFormDto> list;

    private final List<String> headers;

    private final Map<String, XhyFormField> fieldMap;

    public GuestDataImportListener(List<UserFormDto> list, List<String> headers, List<XhyFormField> userFields) {
        this.list = list;
        this.headers = headers;
        fieldMap = userFields.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e));
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        List<String> columns = headMap.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        headers.addAll(columns);
        logger.info("=======解析excel表头：{}", headers);

        if (!headers.contains(DataImportNecessaryColumn.USERNAME.getColumnName()) ||
                !headers.contains(DataImportNecessaryColumn.MOBILE.getColumnName())) {
            throw new ValidateException("excel解析失败，缺少必要列姓名或手机号！");
        }
        columns.stream().filter(e -> !fieldMap.containsKey(e)).findAny().ifPresent(e -> {
            throw new ValidateException("excel解析失败，表头字段：" + e + "不存在系统！");
        });

        super.invokeHeadMap(headMap, context);
    }

    @Override
    public void invoke(Map<Integer, String> guestImportData, AnalysisContext analysisContext) {
        guestImportData.entrySet().removeIf(e -> e.getValue() == null);
        UserFormDto userFormDto = new UserFormDto();
        List<FormFieldBo> fieldBoList = guestImportData.entrySet().stream().map(e -> {
            String fieldName = headers.get(e.getKey());
            XhyFormField formField = fieldMap.get(fieldName);
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(formField, formFieldBo);
            List<FormAnswerItem> answerItems = formFieldBo.dealAnswer(e.getValue(), null, true);
            formFieldBo.setAnswerItems(answerItems);
            return formFieldBo;
        }).collect(Collectors.toList());
        userFormDto.setFormAnswers(fieldBoList);
        userFormDto.fillPropertyValues();
        list.add(userFormDto);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        logger.error("读取excel出错！", rootCause);

        int rowIndex = context.readRowHolder().getRowIndex() + 1;
        throw new ValidateException("excel解析出错，第" + rowIndex + "行：" + exception.getMessage());
    }
}
