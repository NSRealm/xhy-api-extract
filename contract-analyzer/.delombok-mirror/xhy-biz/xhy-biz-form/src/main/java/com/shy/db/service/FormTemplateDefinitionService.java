package com.shy.db.service;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhyFormFieldMapper;
import com.shy.db.entity.XhyFormField;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 模板下载只读取服务端字段定义，按依赖层批量补齐子表单。 */
@Service
public class FormTemplateDefinitionService {
    @Resource
    private FormService formService;
    @Resource
    private XhyFormFieldMapper fieldMapper;

    public List<FormPageBo> getDefinitionPages(Integer shId, Long formId) {
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, (Long) null, false);
        Map<Long, List<XhyFormField>> definitions = new HashMap<>();
        loadFields(shId, Collections.singleton(formId), definitions, 0);
        for (FormPageBo page : pages) {
            for (PageFieldBo row : page.getPageFieldAnswers()) {
                row.setPageId(page.getId());
                row.setFormId(formId);
                row.setShId(shId);
                attachSubForms(row.getFields(), definitions, 0);
            }
        }
        return pages;
    }

    private void loadFields(Integer shId, Set<Long> formIds, Map<Long, List<XhyFormField>> result, int depth) {
        Set<Long> pending = new HashSet<>(formIds);
        pending.removeAll(result.keySet());
        if (pending.isEmpty()) {
            return;
        }
        AssertUtils.error(depth > 16, "子表单层级过深");
        List<XhyFormField> fields = BatchExecutor.batch(pending, ids -> {
            ZPExample example = new ZPExample(XhyFormField.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("formId", ids);
            return fieldMapper.selectByExample(example);
        });
        pending.forEach(id -> result.put(id, new ArrayList<>()));
        fields.forEach(field -> result.get(field.getFormId()).add(field));
        Set<Long> children = fields.stream().map(XhyFormField::getRefForm)
                .filter(id -> id != null && id > 0).collect(Collectors.toSet());
        loadFields(shId, children, result, depth + 1);
    }

    private void attachSubForms(List<FormFieldBo> fields, Map<Long, List<XhyFormField>> definitions, int depth) {
        AssertUtils.error(depth > 16, "子表单存在循环引用");
        for (FormFieldBo field : fields) {
            if (field.getRefForm() == null || field.getRefForm() <= 0) {
                continue;
            }
            List<FormFieldBo> children = definitions.getOrDefault(field.getRefForm(), Collections.emptyList())
                    .stream().map(source -> BeanUtil.copyProperties(source, FormFieldBo.class))
                    .sorted(Comparator.comparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
            attachSubForms(children, definitions, depth + 1);
            Map<Long, List<FormFieldBo>> byPage = children.stream()
                    .collect(Collectors.groupingBy(FormFieldBo::getPageId, LinkedHashMap::new, Collectors.toList()));
            List<PageFieldBo> rows = new ArrayList<>();
            byPage.forEach((pageId, values) -> {
                PageFieldBo row = new PageFieldBo();
                row.setPageId(pageId);
                row.setFormId(field.getRefForm());
                row.setShId(field.getShId());
                row.setIdx(1);
                row.setFields(values);
                rows.add(row);
            });
            field.setSubFieldAnswers(rows);
        }
    }
}
