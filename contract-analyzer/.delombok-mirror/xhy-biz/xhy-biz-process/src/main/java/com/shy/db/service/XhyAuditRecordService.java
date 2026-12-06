package com.shy.db.service;

import com.shy.db.entity.XhyAuditRecord;

import java.util.List;

public interface XhyAuditRecordService {
    Integer getNoAuditNum(Integer shId, int subjectType);

    XhyAuditRecord getById(Long auditId);

    /**
     * 获取审核记录
     *
     * @param shId        商会id
     * @param subjectType 审核记录的主体类型 1新闻 2证书 3活动
     * @param auditStatus 审核状态
     */
    List<XhyAuditRecord> getAuditRecords(Integer shId, Integer subjectType, Integer auditStatus);

    XhyAuditRecord getLatestAuditRecord(Integer shId, Long subjectId, Integer subjectType);

    List<XhyAuditRecord> getByIds(List<Long> auditIds);
}
