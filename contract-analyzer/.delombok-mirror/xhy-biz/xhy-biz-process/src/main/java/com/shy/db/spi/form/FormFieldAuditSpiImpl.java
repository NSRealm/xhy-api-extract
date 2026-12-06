package com.shy.db.spi.form;

import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.entity.XhyFormFieldAudit;
import com.shy.db.service.FieldAuditService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class FormFieldAuditSpiImpl implements FormFieldAuditSpi {

    @Resource
    private FieldAuditService fieldAuditService;

    @Override
    public void addFieldAuditRecord(Integer shId, Long formId, SingleFieldAnswer fieldAnswer, Integer processTemplateId, Long userId) {
        fieldAuditService.addFieldAuditRecord(shId, formId, fieldAnswer, processTemplateId, userId);
    }

    @Override
    public FormFieldAuditResult audit(Long id, Integer auditStatus, String auditRemark) {
        FormFieldAuditResult result = new FormFieldAuditResult();
        result.setApproved(auditStatus != null && auditStatus == 1);
        if (!result.isApproved()) {
            return result;
        }
        XhyFormFieldAudit fieldAudit = fieldAuditService.audit(id, auditStatus, auditRemark);
        result.setRecordId(fieldAudit.getRecordId());
        result.setFieldId(fieldAudit.getFieldId());
        result.setAnswerId(fieldAudit.getAnswerId());
        result.setNewAnswerJson(fieldAudit.getNewAnswer());
        return result;
    }
}
