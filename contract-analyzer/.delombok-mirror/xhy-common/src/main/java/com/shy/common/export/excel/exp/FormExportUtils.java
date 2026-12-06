package com.shy.common.export.excel.exp;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.write.handler.WriteHandler;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.entity.FormExportResult;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.strategy.RowMergeByGroupHandler;
import com.shy.common.export.excel.strategy.VerticalCellMergeHandler;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class FormExportUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormExportUtils.class);

    public static byte[] writeFormExcel(FormExportResult exportData) {
        if (exportData.getBytes() != null) {
            return exportData.getBytes();
        }
        boolean needAttachments = exportData.isNeedAttachments();
        List<List<Object>> data = exportData.getData();
        Map<String, String> attachments = exportData.getAttachments();
        if (data == null) {
            return new byte[0];
        }
        List<List<String>> heads = allAnswerHead(exportData);
        List<WriteHandler> handlers = new ArrayList<>();
        handlers.add(ExcelUtils.getHyperlinkCellWriteHandler(exportData));
        int headRowCount = heads.stream().mapToInt(List::size).max().orElse(1);
        int[] mergeColumnIndexes = resolveMergeColumnIndexes(heads, exportData.getMergeColumnHeaders());
        List<Object> mergeGroupKeys = exportData.getMergeGroupKeys();
        if (CollUtil.isNotEmpty(mergeGroupKeys) && mergeColumnIndexes.length > 0) {
            if (data.size() != mergeGroupKeys.size()) {
                log.warn("mergeGroupKeys size {} != data size {}, skip cell merge", mergeGroupKeys.size(), data.size());
            } else {
                handlers.add(new RowMergeByGroupHandler(mergeGroupKeys, headRowCount, mergeColumnIndexes));
            }
        }
        if (CollUtil.isNotEmpty(exportData.getVerticalMerges())) {
            handlers.add(new VerticalCellMergeHandler(exportData.getVerticalMerges(), headRowCount));
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "结果导出", heads, null, handlers.toArray(new WriteHandler[0]));
        if (!needAttachments) {
            attachments.clear();
        }
        return bytes;
    }

    /**
     * 按最终表头叶子中文名解析合并列下标，避免业务层猜测列号。
     * 同名时取最后一次出现（订单列在表尾）。调用方传入的名称须与 heads 叶子文案一致。
     */
    private static int[] resolveMergeColumnIndexes(List<List<String>> heads, List<String> mergeColumnHeaders) {
        if (CollUtil.isEmpty(heads) || CollUtil.isEmpty(mergeColumnHeaders)) {
            return new int[0];
        }
        List<String> leafNames = new ArrayList<>(heads.size());
        for (List<String> head : heads) {
            if (CollUtil.isEmpty(head)) {
                leafNames.add("");
            } else {
                leafNames.add(head.get(head.size() - 1));
            }
        }
        // 订单合并列在表尾；同名表头（如「邮箱」）取最后一次出现，避免合到表单字段上
        List<Integer> indexes = new ArrayList<>();
        for (String header : mergeColumnHeaders) {
            if (header == null) {
                continue;
            }
            int idx = leafNames.lastIndexOf(header);
            if (idx >= 0) {
                indexes.add(idx);
            } else {
                log.warn("merge column header not found in excel heads: {}", header);
            }
        }
        return indexes.stream().mapToInt(Integer::intValue).toArray();
    }

    private static List<List<String>> allAnswerHead(FormExportResult exportResult) {
        if (exportResult.getColumnConfigs() != null) {
            return getConfigHeaders(exportResult);
        }
        List<PageFieldBo> pageFiledList = exportResult.getPageFiledList();
        FormFieldBo subFormField = pageFiledList.stream().map(PageFieldBo::getFields).flatMap(Collection::stream).filter(e -> CollUtil.isNotEmpty(e.getSubFormAnswers())).findAny().orElse(null);
        boolean hasSubForm = subFormField != null;
        LinkedList<List<String>> headers = new LinkedList<>();
        String[] customerHeaders = {};
        if (exportResult.isHasScore()) {
            customerHeaders = new String[] {"序号", "提交人姓名", "提交人单位名称", "提交人联系方式", "填写日期", "分数"};
        } else if (exportResult.getNeedCommitInfo()) {
            customerHeaders = new String[] {"序号", "提交人姓名", "提交人单位名称", "提交人联系方式", "填写日期"};
        }
        for (String customerHeader : customerHeaders) {
            List<String> head = new ArrayList<>();
            head.add("提交人信息");
            if (hasSubForm) {
                head.add(customerHeader);
            }
            head.add(customerHeader);
            headers.add(head);
        }
        if (hasSubForm) {
            for (PageFieldBo entry : pageFiledList) {
                List<FormFieldBo> fieldList = entry.getFields();
                for (FormFieldBo field : fieldList) {
                    List<FormFieldBo> subFields = field.getSubFormAnswers();
                    if (CollUtil.isNotEmpty(subFields)) {
                        int copies = copyCount(exportResult.getSubFormCopyCount(), field.getRefForm());
                        for (FormFieldBo subField : subFields) {
                            List<String> head = new ArrayList<>();
                            head.add(entry.getPageName());
                            head.add(field.getFieldName());
                            head.add(subField.getFieldName());
                            addRepeatedHead(headers, head, copies);
                        }
                    } else {
                        List<String> head = new ArrayList<>();
                        head.add(entry.getPageName());
                        head.add(field.getFieldName());
                        head.add(field.getFieldName());
                        addRepeatedHead(headers, head, copyCount(exportResult.getPageCopyCount(), field.getPageId()));
                    }
                }
            }
        } else {
            for (PageFieldBo entry : pageFiledList) {
                List<FormFieldBo> fieldList = entry.getFields();
                for (FormFieldBo field : fieldList) {
                    List<String> head = new ArrayList<>();
                    head.add(entry.getPageName());
                    head.add(field.getFieldName());
                    addRepeatedHead(headers, head, copyCount(exportResult.getPageCopyCount(), field.getPageId()));
                }
            }
        }
        if (exportResult.getCustomerHeaders() != null) {
            for (String customerHeader : exportResult.getCustomerHeaders()) {
                List<String> head = new ArrayList<>();
                head.add("其他信息");
                if (hasSubForm) {
                    head.add(customerHeader);
                }
                head.add(customerHeader);
                headers.add(head);
            }
        }
        return headers;
    }

    private static List<List<String>> getConfigHeaders(FormExportResult result) {
        FormFieldBo subFormField = result.getColumnConfigs().stream().filter(e -> CollUtil.isNotEmpty(e.getSubFormAnswers())).findAny().orElse(null);
        boolean hasSubForm = subFormField != null;
        List<List<String>> headers = new ArrayList<>();
        if (result.isNeedSerialNo()) {
            List<String> serialHead = new ArrayList<>();
            if (hasSubForm) {
                serialHead.add("序号");
            }
            serialHead.add("序号");
            headers.add(serialHead);
        }
        if (hasSubForm) {
            for (FormFieldBo field : result.getColumnConfigs()) {
                List<FormFieldBo> subFields = field.getSubFormAnswers();
                if (CollUtil.isNotEmpty(subFields)) {
                    for (FormFieldBo subField : subFields) {
                        List<String> head = new ArrayList<>();
                        head.add(field.getFieldName());
                        head.add(subField.getFieldName());
                        headers.add(head);
                    }
                } else {
                    List<String> head = new ArrayList<>();
                    head.add(field.getFieldName());
                    head.add(field.getFieldName());
                    headers.add(head);
                }
            }
        } else {
            for (FormFieldBo field : result.getColumnConfigs()) {
                List<String> head = new ArrayList<>();
                head.add(field.getFieldName());
                headers.add(head);
            }
        }
        if (result.getCustomerHeaders() != null) {
            for (String customerHeader : result.getCustomerHeaders()) {
                List<String> head = new ArrayList<>();
                if (hasSubForm) {
                    head.add(customerHeader);
                }
                head.add(customerHeader);
                headers.add(head);
            }
        }
        return headers;
    }

    private static int copyCount(Map<Long, Integer> countMap, Long id) {
        if (countMap == null || id == null) {
            return 1;
        }
        Integer count = countMap.get(id);
        return count == null || count < 1 ? 1 : count;
    }

    /**
     * 相同表头重复写出，相邻相同单元格由 Excel 合并成横跨，不另写份序号
     */
    private static void addRepeatedHead(List<List<String>> headers, List<String> head, int times) {
        int count = Math.max(times, 1);
        for (int i = 0; i < count; i++) {
            headers.add(new ArrayList<>(head));
        }
    }
}
