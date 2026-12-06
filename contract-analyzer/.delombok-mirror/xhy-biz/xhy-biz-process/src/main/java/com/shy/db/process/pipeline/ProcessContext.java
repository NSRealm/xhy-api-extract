package com.shy.db.process.pipeline;

import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.event.ProcessApprovedEvent;
import com.shy.common.process.event.ProcessNodeEnteredEvent;
import com.shy.common.process.event.ProcessNodeLeftEvent;
import com.shy.common.process.event.ProcessRejectedEvent;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import java.util.HashMap;
import java.util.Map;

/**
 * Pipeline 流转时的共享上下文，不依赖 ThreadLocal。
 *
 * <p>每次审批请求创建一个实例，在整个 while 循环中传递。
 * 替代 {@code AbstractProcessHandler} 中散布的 ThreadLocal 和递归状态。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class ProcessContext {
    private static final String NEED_PAY_KEY = "memberPay.needPay";
    private static final String TRANSIT_AUDIT_COMPANY_KEY = "companyAudit.transitAuditCompany";
    /**
     * 当前流程实例（随流转更新）
     */
    private XhyProcess process;
    /**
     * 当前节点（随流转更新）
     */
    private XhyProcessNode currentNode;
    /**
     * 审批请求参数（本次 Pipeline 执行内保留，供 finishProcess / 驳回判断等使用）
     */
    private ProcessAuditDto auditDto;
    /**
     * Pipeline 当前阶段：AUDIT（用户审批）或 ENTRY（节点进入）。
     * <p>
     * Engine 在调用 {@code handler.execute(ctx)} 前同步，
     * Handler 用 {@code ctx.phase() == Phase.ENTRY} 替代 {@code auditDto==null} 判断。
     */
    private Phase phase;
    /**
     * 本次操作开始时流程所在的节点 id（并发保护用）。
     *
     * <p>流转落库时以它为条件更新：只有流程仍停在这个节点且仍处于审核中才写入，
     * 避免两个审批人同时提交导致「连跳两级 / 重复日志」。
     * 系统新建流程（start 内首次落库）没有并发对手，可为空，此时退化为按主键更新。
     */
    private Long expectedNodeId;
    /**
     * 跨节点扩展载荷。新增业务态必须用明确 key 写入，避免上下文继续业务字段化。
     */
    private Map<String, Object> payload;

    // ──────────────── 便捷方法 ────────────────
    public Long getProcessId() {
        return process != null ? process.getId() : null;
    }

    public Integer getShId() {
        return process != null ? process.getShId() : null;
    }

    public Long getSubjectId() {
        return process != null ? process.getSubjectId() : null;
    }

    public Long getParentSubjectId() {
        return process != null ? process.getParentSubjectId() : null;
    }

    public Long getApplyUserId() {
        return process != null ? process.getApplyUser() : null;
    }

    public Integer getTemplateId() {
        return process != null ? process.getProcessTemplateId() : null;
    }

    public boolean isApproved() {
        return auditDto != null && auditDto.getAuditStatus() != null && auditDto.getAuditStatus() == 1;
    }

    public boolean isRejected() {
        return auditDto != null && auditDto.getAuditStatus() != null && auditDto.getAuditStatus() == -1;
    }

    public void putPayload(String key, Object value) {
        if (payload == null) {
            payload = new HashMap<>();
        }
        if (value == null) {
            payload.remove(key);
            return;
        }
        payload.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getPayload(String key, Class<T> type) {
        if (payload == null) {
            return null;
        }
        Object value = payload.get(key);
        return type.isInstance(value) ? (T) value : null;
    }

    public boolean isNeedPay() {
        Boolean needPay = getPayload(NEED_PAY_KEY, Boolean.class);
        return Boolean.TRUE.equals(needPay);
    }

    public void setNeedPay(boolean needPay) {
        putPayload(NEED_PAY_KEY, needPay);
    }

    public Long getTransitAuditCompany() {
        return getPayload(TRANSIT_AUDIT_COMPANY_KEY, Long.class);
    }

    public void setTransitAuditCompany(Long transitAuditCompany) {
        putPayload(TRANSIT_AUDIT_COMPANY_KEY, transitAuditCompany);
    }

    public String getRemark() {
        return getAuditDto() != null ? getAuditDto().getAuditRemark() : "";
    }

    // ──────────────── 事件工厂 ────────────────
    /**
     * 节点进入事件（数据全部来自当前上下文 + 目标节点）。
     */
    public ProcessNodeEnteredEvent toNodeEnteredEvent(Object source, XhyProcessNode node) {
        return new ProcessNodeEnteredEvent(source, process.getId(), node.getId(), node.getType(), node.getSendMessage(), process.getSubjectId(), process.getShId(), process.getApplyUser(), process.getOperateUser(), process.getOperateUserType(), node.getFormId());
    }

    /**
     * 节点离开事件（审批相关字段取自 auditDto，nextNode 决定下一节点类型）。
     */
    public ProcessNodeLeftEvent toNodeLeftEvent(Object source, XhyProcessNode node, XhyProcessNode nextNode) {
        return new ProcessNodeLeftEvent(source, process.getId(), node.getId(), node.getType(), process.getSubjectId(), process.getShId(), process.getProcessType(), auditDto != null ? auditDto.getUserId() : null, auditDto != null ? auditDto.getAuditStatus() : null, auditDto != null ? auditDto.getResultTypeId() : null, nextNode != null ? nextNode.getType() : null, auditDto != null ? auditDto.getAuditRemark() : null);
    }

    /**
     * 流程通过事件（sendMessage 取自结束节点配置）。
     */
    public ProcessApprovedEvent toApprovedEvent(Object source, String remark, Boolean sendMessage) {
        return new ProcessApprovedEvent(source, process.getId(), process.getSubjectId(), process.getShId(), process.getProcessType(), remark != null ? remark : "", process.getApplyUser(), sendMessage);
    }

    /**
     * 流程驳回事件（sendMessage 取自结束节点配置）。
     */
    public ProcessRejectedEvent toRejectedEvent(Object source, String remark, Boolean sendMessage) {
        return new ProcessRejectedEvent(source, process.getId(), process.getSubjectId(), process.getShId(), process.getProcessType(), remark != null ? remark : "", process.getApplyUser(), sendMessage);
    }

    private static Map<String, Object> $default$payload() {
        return new HashMap<>();
    }

    ProcessContext(final XhyProcess process, final XhyProcessNode currentNode, final ProcessAuditDto auditDto, final Phase phase, final Long expectedNodeId, final Map<String, Object> payload) {
        this.process = process;
        this.currentNode = currentNode;
        this.auditDto = auditDto;
        this.phase = phase;
        this.expectedNodeId = expectedNodeId;
        this.payload = payload;
    }


    public static class ProcessContextBuilder {
        private XhyProcess process;
        private XhyProcessNode currentNode;
        private ProcessAuditDto auditDto;
        private Phase phase;
        private Long expectedNodeId;
        private boolean payload$set;
        private Map<String, Object> payload$value;

        ProcessContextBuilder() {
        }

        /**
         * 当前流程实例（随流转更新）
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder process(final XhyProcess process) {
            this.process = process;
            return this;
        }

        /**
         * 当前节点（随流转更新）
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder currentNode(final XhyProcessNode currentNode) {
            this.currentNode = currentNode;
            return this;
        }

        /**
         * 审批请求参数（本次 Pipeline 执行内保留，供 finishProcess / 驳回判断等使用）
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder auditDto(final ProcessAuditDto auditDto) {
            this.auditDto = auditDto;
            return this;
        }

        /**
         * Pipeline 当前阶段：AUDIT（用户审批）或 ENTRY（节点进入）。
         * <p>
         * Engine 在调用 {@code handler.execute(ctx)} 前同步，
         * Handler 用 {@code ctx.phase() == Phase.ENTRY} 替代 {@code auditDto==null} 判断。
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder phase(final Phase phase) {
            this.phase = phase;
            return this;
        }

        /**
         * 本次操作开始时流程所在的节点 id（并发保护用）。
         *
         * <p>流转落库时以它为条件更新：只有流程仍停在这个节点且仍处于审核中才写入，
         * 避免两个审批人同时提交导致「连跳两级 / 重复日志」。
         * 系统新建流程（start 内首次落库）没有并发对手，可为空，此时退化为按主键更新。
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder expectedNodeId(final Long expectedNodeId) {
            this.expectedNodeId = expectedNodeId;
            return this;
        }

        /**
         * 跨节点扩展载荷。新增业务态必须用明确 key 写入，避免上下文继续业务字段化。
         * @return {@code this}.
         */
        public ProcessContext.ProcessContextBuilder payload(final Map<String, Object> payload) {
            this.payload$value = payload;
            payload$set = true;
            return this;
        }

        public ProcessContext build() {
            Map<String, Object> payload$value = this.payload$value;
            if (!this.payload$set) payload$value = ProcessContext.$default$payload();
            return new ProcessContext(this.process, this.currentNode, this.auditDto, this.phase, this.expectedNodeId, payload$value);
        }

        @Override
        public String toString() {
            return "ProcessContext.ProcessContextBuilder(process=" + this.process + ", currentNode=" + this.currentNode + ", auditDto=" + this.auditDto + ", phase=" + this.phase + ", expectedNodeId=" + this.expectedNodeId + ", payload$value=" + this.payload$value + ")";
        }
    }

    public static ProcessContext.ProcessContextBuilder builder() {
        return new ProcessContext.ProcessContextBuilder();
    }

    /**
     * 当前流程实例（随流转更新）
     */
    public XhyProcess getProcess() {
        return this.process;
    }

    /**
     * 当前节点（随流转更新）
     */
    public XhyProcessNode getCurrentNode() {
        return this.currentNode;
    }

    /**
     * 审批请求参数（本次 Pipeline 执行内保留，供 finishProcess / 驳回判断等使用）
     */
    public ProcessAuditDto getAuditDto() {
        return this.auditDto;
    }

    /**
     * Pipeline 当前阶段：AUDIT（用户审批）或 ENTRY（节点进入）。
     * <p>
     * Engine 在调用 {@code handler.execute(ctx)} 前同步，
     * Handler 用 {@code ctx.phase() == Phase.ENTRY} 替代 {@code auditDto==null} 判断。
     */
    public Phase getPhase() {
        return this.phase;
    }

    /**
     * 本次操作开始时流程所在的节点 id（并发保护用）。
     *
     * <p>流转落库时以它为条件更新：只有流程仍停在这个节点且仍处于审核中才写入，
     * 避免两个审批人同时提交导致「连跳两级 / 重复日志」。
     * 系统新建流程（start 内首次落库）没有并发对手，可为空，此时退化为按主键更新。
     */
    public Long getExpectedNodeId() {
        return this.expectedNodeId;
    }

    /**
     * 跨节点扩展载荷。新增业务态必须用明确 key 写入，避免上下文继续业务字段化。
     */
    public Map<String, Object> getPayload() {
        return this.payload;
    }

    /**
     * 当前流程实例（随流转更新）
     */
    public void setProcess(final XhyProcess process) {
        this.process = process;
    }

    /**
     * 当前节点（随流转更新）
     */
    public void setCurrentNode(final XhyProcessNode currentNode) {
        this.currentNode = currentNode;
    }

    /**
     * 审批请求参数（本次 Pipeline 执行内保留，供 finishProcess / 驳回判断等使用）
     */
    public void setAuditDto(final ProcessAuditDto auditDto) {
        this.auditDto = auditDto;
    }

    /**
     * Pipeline 当前阶段：AUDIT（用户审批）或 ENTRY（节点进入）。
     * <p>
     * Engine 在调用 {@code handler.execute(ctx)} 前同步，
     * Handler 用 {@code ctx.phase() == Phase.ENTRY} 替代 {@code auditDto==null} 判断。
     */
    public void setPhase(final Phase phase) {
        this.phase = phase;
    }

    /**
     * 本次操作开始时流程所在的节点 id（并发保护用）。
     *
     * <p>流转落库时以它为条件更新：只有流程仍停在这个节点且仍处于审核中才写入，
     * 避免两个审批人同时提交导致「连跳两级 / 重复日志」。
     * 系统新建流程（start 内首次落库）没有并发对手，可为空，此时退化为按主键更新。
     */
    public void setExpectedNodeId(final Long expectedNodeId) {
        this.expectedNodeId = expectedNodeId;
    }

    /**
     * 跨节点扩展载荷。新增业务态必须用明确 key 写入，避免上下文继续业务字段化。
     */
    public void setPayload(final Map<String, Object> payload) {
        this.payload = payload;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessContext)) return false;
        final ProcessContext other = (ProcessContext) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$expectedNodeId = this.getExpectedNodeId();
        final Object other$expectedNodeId = other.getExpectedNodeId();
        if (this$expectedNodeId == null ? other$expectedNodeId != null : !this$expectedNodeId.equals(other$expectedNodeId)) return false;
        final Object this$process = this.getProcess();
        final Object other$process = other.getProcess();
        if (this$process == null ? other$process != null : !this$process.equals(other$process)) return false;
        final Object this$currentNode = this.getCurrentNode();
        final Object other$currentNode = other.getCurrentNode();
        if (this$currentNode == null ? other$currentNode != null : !this$currentNode.equals(other$currentNode)) return false;
        final Object this$auditDto = this.getAuditDto();
        final Object other$auditDto = other.getAuditDto();
        if (this$auditDto == null ? other$auditDto != null : !this$auditDto.equals(other$auditDto)) return false;
        final Object this$phase = this.getPhase();
        final Object other$phase = other.getPhase();
        if (this$phase == null ? other$phase != null : !this$phase.equals(other$phase)) return false;
        final Object this$payload = this.getPayload();
        final Object other$payload = other.getPayload();
        if (this$payload == null ? other$payload != null : !this$payload.equals(other$payload)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessContext;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $expectedNodeId = this.getExpectedNodeId();
        result = result * PRIME + ($expectedNodeId == null ? 43 : $expectedNodeId.hashCode());
        final Object $process = this.getProcess();
        result = result * PRIME + ($process == null ? 43 : $process.hashCode());
        final Object $currentNode = this.getCurrentNode();
        result = result * PRIME + ($currentNode == null ? 43 : $currentNode.hashCode());
        final Object $auditDto = this.getAuditDto();
        result = result * PRIME + ($auditDto == null ? 43 : $auditDto.hashCode());
        final Object $phase = this.getPhase();
        result = result * PRIME + ($phase == null ? 43 : $phase.hashCode());
        final Object $payload = this.getPayload();
        result = result * PRIME + ($payload == null ? 43 : $payload.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessContext(process=" + this.getProcess() + ", currentNode=" + this.getCurrentNode() + ", auditDto=" + this.getAuditDto() + ", phase=" + this.getPhase() + ", expectedNodeId=" + this.getExpectedNodeId() + ", payload=" + this.getPayload() + ")";
    }
}
