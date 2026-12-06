package com.shy.db.bo.listener;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.db.entity.ZpMemberSession;
import com.shy.db.enums.MemberSessionFixedFields;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liujinhua
 * @date 2022/12/14 09:55:16
 */
public class MemberSessionImportListener extends AnalysisEventListener<Map<Integer, String>> {

    private final Map<Integer, ZpMemberSession> fixedFieldList;
    private final List<Integer> fixedFieldSortNum = new ArrayList<>();
    private Map<Integer, String> headMap = new HashMap<>();
    /**
     * 记录解析到Excel表的行数
     */
    private Integer currentRow = 2;

    public MemberSessionImportListener(Map<Integer, ZpMemberSession> fixedFields) {
        this.fixedFieldList = fixedFields;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        List<String> fixedFieldsName = MemberSessionFixedFields.allAttributes();
        //检查必要列
        List<String> headers = headMap.values().stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        for (String field : fixedFieldsName) {
            if (!headers.contains(field)) {
                throw new ValidateException("缺少必要列：" + field);
            }
        }
        //提取固定字段和拓展字段的列数

        for (Map.Entry<Integer, String> data : headMap.entrySet()) {
            String value = data.getValue();
            if (fixedFieldsName.contains(value)) {
                fixedFieldSortNum.add(data.getKey());
            }
        }
        this.headMap = headMap;
    }

    @Override
    public void invoke(Map<Integer, String> dataMap, AnalysisContext analysisContext) {

        ZpMemberSession memberSession = new ZpMemberSession();

        //分离固定字段和拓展字段
        Map<String, String> fixedFields = dataMap.entrySet().stream().filter(e -> e.getValue() != null && e.getKey() != null)
                .filter(e -> fixedFieldSortNum.contains(e.getKey()))
                .collect(Collectors.toMap(e -> headMap.get(e.getKey()), Map.Entry::getValue));
        //通过反射将固定字段赋值到ZpMemberSession表中
        Field[] fields = ReflectUtil.getFields(memberSession.getClass());
        for (Field field : fields) {
            field.setAccessible(true);
            String attribute = MemberSessionFixedFields.getAttributeByField(field.getName());
            String value = fixedFields.get(attribute);
            if (field.getType().isAssignableFrom(String.class) && StringUtils.isNoneBlank(value)) {
                try {
                    field.set(memberSession, value);
                } catch (IllegalAccessException ignored) {
                }
            }
            if (field.getType().isAssignableFrom(Integer.class) && StringUtils.isNoneBlank(value)) {
                try {
                    field.set(memberSession, Integer.parseInt(value));
                } catch (IllegalAccessException ignored) {
                }
            }
            if (field.getType().isAssignableFrom(Date.class) && StringUtils.isNoneBlank(value)) {
                try {
                    field.set(memberSession, DateUtil.parse(value));
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        fixedFieldList.put(currentRow, memberSession);
        currentRow = currentRow + 1;
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }
}
