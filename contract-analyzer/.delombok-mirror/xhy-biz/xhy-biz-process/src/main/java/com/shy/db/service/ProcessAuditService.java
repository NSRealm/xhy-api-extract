package com.shy.db.service;

import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.db.vo.ProcessAuditResultVo;

import java.util.List;

/**
 * 流程审批流转子域：单条/批量审批、终止、完成、回退、重启及专家组维护。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessAuditService {

    ProcessAuditResultVo audit(ProcessAuditDto auditDto);

    /**
     * 管理员手动终止流程（统一入口，替代 stop / finish）。
     */
    void adminTerminate(ProcessAuditDto dto, Long operatorUserId);

    void batchAudit(ProcessBatchAuditDto processAuditDto);

    void batchFinish(ProcessBatchAuditDto processAuditDto, Long userId);

    void processRollback(Long userId, Long processId);

    void finishExpertSign(FinishExpertSignDto dto);

    void batchAuditCert(List<Long> processIds, Integer auditStatus, String rejectReason, Long userId, Integer shId);
}
