package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhyFormAnswerMapper;
import com.shy.db.dao.XhyFormFieldMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 按记录批量读取指定文件字段，避免流程文档逐日志加载整份答案。 */
@Service
public class FormFileAnswerService {
    @Resource
    private XhyFormAnswerMapper answerMapper;
    @Resource
    private XhyFormFieldMapper fieldMapper;

    public Map<Long, List<FormPageBo>> getFilePages(Integer shId, Map<Long, Long> recordForms, String property) {
        if (recordForms.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyFormField> fields = BatchExecutor.batch(new HashSet<>(recordForms.values()), ids -> {
            ZPExample example = new ZPExample(XhyFormField.class);
            example.and().andEqualTo("shId", shId).andIn("formId", ids).andEqualTo("fieldProperty", property);
            return fieldMapper.selectByExample(example);
        });
        Map<Long, List<XhyFormField>> fieldsByForm = fields.stream()
                .collect(Collectors.groupingBy(XhyFormField::getFormId));
        List<XhyFormAnswer> answers = BatchExecutor.batch(recordForms.keySet(), ids -> {
            ZPExample example = new ZPExample(XhyFormAnswer.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("recordId", ids)
                    .andIn("formId", new HashSet<>(recordForms.values()));
            return answerMapper.selectByExample(example);
        });
        Map<Long, List<FormPageBo>> result = new HashMap<>();
        for (XhyFormAnswer answer : answers) {
            if (!Objects.equals(recordForms.get(answer.getRecordId()), answer.getFormId())) {
                continue;
            }
            answer.trans2Answers(fieldsByForm.getOrDefault(answer.getFormId(), Collections.emptyList()));
            List<FormFieldBo> visible = answer.getAnswers().stream()
                    .filter(field -> Objects.equals(field.getOnShow(), 1)).collect(Collectors.toList());
            PageFieldBo row = answer.toPageFieldAnswerBo();
            row.setFields(visible);
            FormPageBo page = new FormPageBo();
            page.setId(answer.getPageId());
            page.setFormId(answer.getFormId());
            page.setPageFieldAnswers(Collections.singletonList(row));
            result.computeIfAbsent(answer.getRecordId(), key -> new ArrayList<>()).add(page);
        }
        return result;
    }
}
