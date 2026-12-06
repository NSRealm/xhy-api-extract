package com.shy.db.service;

import com.shy.common.dto.FormFieldAuditDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.entity.XhyFormFieldAudit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 表单字段变更审核
 *
 * @author zhaoli
 * @createTime 2025年03月25日 09:42:00
 */
public interface FieldAuditService {

    HashMap<String, Object> getFormFieldAuditList(FormFieldAuditDto formFieldAuditDto);

    XhyFormFieldAudit audit(Long id, Integer auditStatus, String auditRemark);

    Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    XhyFormFieldAudit getById(Long id);

    void addFieldAuditRecord(Integer shId, Long formId, SingleFieldAnswer fieldAnswer, Integer processTemplateId, Long userId);
}
