package com.shy.common.util;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import java.util.*;
import java.util.stream.Collectors;

/** 只合并当前填写值，所有字段、页面和子模板定义来自服务端。 */
public final class FormTemplateAnswerUtils {
    private FormTemplateAnswerUtils() { }

    public static List<FormPageBo> mergePages(List<FormPageBo> definitions, List<FormPageBo> submitted) {
        Map<Long, FormPageBo> inputs = new HashMap<>();
        Set<Long> allowed = definitions.stream().map(FormPageBo::getId).collect(Collectors.toSet());
        for (FormPageBo page : safe(submitted)) {
            AssertUtils.error(page == null || !allowed.contains(page.getId())
                    || inputs.put(page.getId(), page) != null, "节点表单页已变更，请刷新");
        }
        List<FormPageBo> result = new ArrayList<>();
        for (FormPageBo definition : definitions) {
            FormPageBo page = BeanUtil.copyProperties(definition, FormPageBo.class);
            FormPageBo input = inputs.get(definition.getId());
            List<PageFieldBo> rows = input == null ? Collections.emptyList() : safe(input.getPageFieldAnswers());
            AssertUtils.error(!Boolean.TRUE.equals(definition.getMultiAble()) && rows.size() > 1, "当前表单页不支持多份填写");
            page.setPageFieldAnswers(mergeRows(definition.getPageFieldAnswers(), rows, 0));
            result.add(page);
        }
        return result;
    }

    private static List<PageFieldBo> mergeRows(List<PageFieldBo> definitions, List<PageFieldBo> submitted, int depth) {
        AssertUtils.error(depth > 16, "子表单层级过深");
        Map<Long, PageFieldBo> pages = safe(definitions).stream()
                .collect(Collectors.toMap(PageFieldBo::getPageId, row -> row, (first, second) -> first));
        List<PageFieldBo> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PageFieldBo input : safe(submitted)) {
            AssertUtils.error(input == null || !pages.containsKey(input.getPageId()), "子表单页不属于当前表单");
            int idx = input.getIdx() == null ? 1 : input.getIdx();
            AssertUtils.error(idx < 1 || !seen.add(input.getPageId() + ":" + idx), "表单填写份数不正确");
            PageFieldBo source = pages.get(input.getPageId());
            PageFieldBo row = BeanUtil.copyProperties(source, PageFieldBo.class);
            row.setIdx(idx);
            row.setFields(mergeFields(source.getFields(), input.getFields(), idx, depth));
            result.add(row);
        }
        // 未填写的页也保留定义，使模板中的空字段沿用原导出规则。
        for (PageFieldBo source : safe(definitions)) {
            if (result.stream().noneMatch(row -> Objects.equals(row.getPageId(), source.getPageId()))) {
                PageFieldBo row = BeanUtil.copyProperties(source, PageFieldBo.class);
                row.setFields(mergeFields(source.getFields(), Collections.emptyList(), 1, depth));
                result.add(row);
            }
        }
        return result;
    }

    private static List<FormFieldBo> mergeFields(List<FormFieldBo> definitions, List<FormFieldBo> submitted,
                                                int idx, int depth) {
        Map<Long, FormFieldBo> inputs = new HashMap<>();
        Set<Long> allowed = safe(definitions).stream().map(FormFieldBo::getId).collect(Collectors.toSet());
        for (FormFieldBo input : safe(submitted)) {
            AssertUtils.error(input == null || !allowed.contains(input.getId())
                    || inputs.put(input.getId(), input) != null, "表单字段不属于当前节点");
        }
        List<FormFieldBo> result = new ArrayList<>();
        for (FormFieldBo source : safe(definitions)) {
            FormFieldBo field = BeanUtil.copyProperties(source, FormFieldBo.class);
            FormFieldBo input = inputs.get(source.getId());
            field.setIdx(idx);
            field.setAnswerItems(input == null ? Collections.emptyList() : input.getAnswerItems());
            if (source.getRefForm() != null && source.getRefForm() > 0) {
                field.setSubFieldAnswers(mergeRows(source.getSubFieldAnswers(),
                        input == null ? Collections.emptyList() : input.getSubFieldAnswers(), depth + 1));
            }
            result.add(field);
        }
        return result;
    }

    private static <T> List<T> safe(List<T> values) {
        return values == null ? Collections.emptyList() : values;
    }
}
