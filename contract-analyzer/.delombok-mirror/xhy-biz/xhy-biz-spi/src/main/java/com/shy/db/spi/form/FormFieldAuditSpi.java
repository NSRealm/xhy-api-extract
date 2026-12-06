package com.shy.db.spi.form;

import com.shy.common.dto.SingleFieldAnswer;

/**
 * 表单字段变更审核（实现留装配层 xhy-db）
 */
public interface FormFieldAuditSpi {

    void addFieldAuditRecord(Integer shId, Long formId, SingleFieldAnswer fieldAnswer, Integer processTemplateId, Long userId);

    FormFieldAuditResult audit(Long id, Integer auditStatus, String auditRemark);
}
