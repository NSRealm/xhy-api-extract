package com.shy.db.util;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.db.entity.XhyFormField;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ExcelImportUtil {

    public static void checkHead(Map<Integer, String> headMap, Map<String, XhyFormField> fieldMap, Map<String, Integer> columnFieldMap) {
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            String header = entry.getValue();
            if (!fieldMap.containsKey(header)) {
                throw new ValidateException("表头中含有系统不存在的字段：{}", header);
            }
            XhyFormField field = fieldMap.get(header);
            if (FormFieldTypeEnum.needHyperlink(field.getParamType())) {
                throw new ValidateException("暂不支持上传类型的字段导入：{}", header);
            }
            columnFieldMap.put(entry.getValue(), entry.getKey());
        }
        Set<String> headers = new HashSet<>(headMap.values());
        Set<String> requiredHeaders = fieldMap.values().stream()
                .filter(XhyFormField::getRequired)
                .filter(e -> !FormFieldTypeEnum.needHyperlink(e.getParamType()))
                .map(XhyFormField::getFieldName)
                .collect(Collectors.toSet());
        for (String requiredHeader : requiredHeaders) {
            if (!headers.contains(requiredHeader)) {
                throw new ValidateException("表头中缺少必填的字段：{}", requiredHeader);
            }
        }
    }
}
