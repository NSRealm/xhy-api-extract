package com.declare.event;

import com.shy.common.process.dto.ProcessBatchAuditDto;
import java.util.List;

/**
 * 申报流程淘汰事件（declare 域内部事件）—— 批量淘汰申报记录后，终止这批记录的流程。
 * <p>
 * 终止流程会同步回调申报服务更新同一批记录，留在本事务内会与前面的行锁互等，
 * 故放到事务提交后异步执行；失败只记日志、交巡检补偿（与原实现语义一致，但不再阻塞请求线程）。
 */
public class DeclareProcessEliminateEvent {
    /**
     * 商会 ID（用于日志）
     */
    private final Integer shId;
    /**
     * 本次淘汰的记录 id（用于日志）
     */
    private final List<Long> recordIds;
    /**
     * 流程批量终止入参
     */
    private final ProcessBatchAuditDto request;
    /**
     * 操作人
     */
    private final Long userId;

    public DeclareProcessEliminateEvent(Integer shId, List<Long> recordIds, ProcessBatchAuditDto request, Long userId) {
        this.shId = shId;
        this.recordIds = recordIds;
        this.request = request;
        this.userId = userId;
    }

    /**
     * 商会 ID（用于日志）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 本次淘汰的记录 id（用于日志）
     */
    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    /**
     * 流程批量终止入参
     */
    public ProcessBatchAuditDto getRequest() {
        return this.request;
    }

    /**
     * 操作人
     */
    public Long getUserId() {
        return this.userId;
    }
}
