package com.shy.db.bo;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 发送消息中利用 Excel 消息模板时的解析监听器：解析为 List&lt;List&lt;String&gt;&gt;，第一行为表头。
 */
public class MessageImportExcelTemplate extends AnalysisEventListener<LinkedHashMap<Integer, String>> {

    private final List<List<String>> readData;

    public MessageImportExcelTemplate(List<List<String>> readData) {
        this.readData = readData;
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

        if (readData.isEmpty()) {
            readData.add(new ArrayList<>());
        }

        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            readData.get(0).add(entry.getValue());
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext context) {
        if (readData.isEmpty()) {
            throw new ValidateException("未检测到表头信息!");
        }

        // data 的 key 是列号(0-based)，且 EasyExcel 会省略空单元格；直接取 values() 会丢列位。
        // 按表头长度逐列还原，缺列补空串，保证每行与动态表头对齐，下游(MessageExcelTemplateVo)才能按固定下标安全取列。
        int headerSize = readData.get(0).size();
        List<String> values = new ArrayList<>(headerSize);
        for (int i = 0; i < headerSize; i++) {
            values.add(data.getOrDefault(Integer.valueOf(i), ""));
        }
        readData.add(values);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }
}
