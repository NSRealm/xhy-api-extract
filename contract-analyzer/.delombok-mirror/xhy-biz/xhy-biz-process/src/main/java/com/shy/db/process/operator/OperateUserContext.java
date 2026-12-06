package com.shy.db.process.operator;

import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;

/**
 * 操作人解析上下文。
 *
 * <p>4 个调用场景（节点通知 / 审批权限 / 当前审批人展示 / 会签成员）各自手里有什么值就往这里塞什么，
 * 缺失的项由具体解析器按需补查（例如通知路径拿不到流程实例，{@code branchOffer} 就按 nodeId 查节点）；
 * 这样调用方不需要为了统一而多查一遍数据，解析器也只在真的要用时才查。
 */
public class OperateUserContext {
    /**
     * 租户 id
     */
    private Integer shId;
    /**
     * 流程实例 id：批量场景作为结果 map 的 key，日志定位也用它
     */
    private Long processId;
    /**
     * 节点 id：日志定位；通知路径按它补查节点
     */
    private Long nodeId;
    /**
     * 操作人：含义随类型变化（userId / groupId / deptId / companyId / branchId…）
     */
    private Long operateUser;
    /**
     * 操作人类型，取值见 ProcessUserTypeEnum
     */
    private String operateUserType;
    /**
     * 申请人：节点通知事件携带的值（此时没有流程实例可读）
     */
    private Long applyUserId;
    /**
     * 流程实例：权限判定与展示路径有，通知路径没有
     */
    private XhyProcess process;
    /**
     * 当前节点：展示（分支机构任职要显示职务名）与会签路径有
     */
    private XhyProcessNode node;
    /**
     * 审批权限判定时的当前登录人
     */
    private Long auditUserId;

    /**
     * 申请人 id：有流程实例时以实例上的值为准（权限/展示口径），否则用事件携带的值（通知口径）。
     */
    public Long resolveApplyUserId() {
        if (process != null && process.getApplyUser() != null) {
            return process.getApplyUser();
        }
        return applyUserId;
    }

    OperateUserContext(final Integer shId, final Long processId, final Long nodeId, final Long operateUser, final String operateUserType, final Long applyUserId, final XhyProcess process, final XhyProcessNode node, final Long auditUserId) {
        this.shId = shId;
        this.processId = processId;
        this.nodeId = nodeId;
        this.operateUser = operateUser;
        this.operateUserType = operateUserType;
        this.applyUserId = applyUserId;
        this.process = process;
        this.node = node;
        this.auditUserId = auditUserId;
    }


    public static class OperateUserContextBuilder {
        private Integer shId;
        private Long processId;
        private Long nodeId;
        private Long operateUser;
        private String operateUserType;
        private Long applyUserId;
        private XhyProcess process;
        private XhyProcessNode node;
        private Long auditUserId;

        OperateUserContextBuilder() {
        }

        /**
         * 租户 id
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * 流程实例 id：批量场景作为结果 map 的 key，日志定位也用它
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder processId(final Long processId) {
            this.processId = processId;
            return this;
        }

        /**
         * 节点 id：日志定位；通知路径按它补查节点
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder nodeId(final Long nodeId) {
            this.nodeId = nodeId;
            return this;
        }

        /**
         * 操作人：含义随类型变化（userId / groupId / deptId / companyId / branchId…）
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder operateUser(final Long operateUser) {
            this.operateUser = operateUser;
            return this;
        }

        /**
         * 操作人类型，取值见 ProcessUserTypeEnum
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder operateUserType(final String operateUserType) {
            this.operateUserType = operateUserType;
            return this;
        }

        /**
         * 申请人：节点通知事件携带的值（此时没有流程实例可读）
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder applyUserId(final Long applyUserId) {
            this.applyUserId = applyUserId;
            return this;
        }

        /**
         * 流程实例：权限判定与展示路径有，通知路径没有
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder process(final XhyProcess process) {
            this.process = process;
            return this;
        }

        /**
         * 当前节点：展示（分支机构任职要显示职务名）与会签路径有
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder node(final XhyProcessNode node) {
            this.node = node;
            return this;
        }

        /**
         * 审批权限判定时的当前登录人
         * @return {@code this}.
         */
        public OperateUserContext.OperateUserContextBuilder auditUserId(final Long auditUserId) {
            this.auditUserId = auditUserId;
            return this;
        }

        public OperateUserContext build() {
            return new OperateUserContext(this.shId, this.processId, this.nodeId, this.operateUser, this.operateUserType, this.applyUserId, this.process, this.node, this.auditUserId);
        }

        @Override
        public String toString() {
            return "OperateUserContext.OperateUserContextBuilder(shId=" + this.shId + ", processId=" + this.processId + ", nodeId=" + this.nodeId + ", operateUser=" + this.operateUser + ", operateUserType=" + this.operateUserType + ", applyUserId=" + this.applyUserId + ", process=" + this.process + ", node=" + this.node + ", auditUserId=" + this.auditUserId + ")";
        }
    }

    public static OperateUserContext.OperateUserContextBuilder builder() {
        return new OperateUserContext.OperateUserContextBuilder();
    }

    /**
     * 租户 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程实例 id：批量场景作为结果 map 的 key，日志定位也用它
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 节点 id：日志定位；通知路径按它补查节点
     */
    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 操作人：含义随类型变化（userId / groupId / deptId / companyId / branchId…）
     */
    public Long getOperateUser() {
        return this.operateUser;
    }

    /**
     * 操作人类型，取值见 ProcessUserTypeEnum
     */
    public String getOperateUserType() {
        return this.operateUserType;
    }

    /**
     * 申请人：节点通知事件携带的值（此时没有流程实例可读）
     */
    public Long getApplyUserId() {
        return this.applyUserId;
    }

    /**
     * 流程实例：权限判定与展示路径有，通知路径没有
     */
    public XhyProcess getProcess() {
        return this.process;
    }

    /**
     * 当前节点：展示（分支机构任职要显示职务名）与会签路径有
     */
    public XhyProcessNode getNode() {
        return this.node;
    }

    /**
     * 审批权限判定时的当前登录人
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    /**
     * 租户 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程实例 id：批量场景作为结果 map 的 key，日志定位也用它
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 节点 id：日志定位；通知路径按它补查节点
     */
    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 操作人：含义随类型变化（userId / groupId / deptId / companyId / branchId…）
     */
    public void setOperateUser(final Long operateUser) {
        this.operateUser = operateUser;
    }

    /**
     * 操作人类型，取值见 ProcessUserTypeEnum
     */
    public void setOperateUserType(final String operateUserType) {
        this.operateUserType = operateUserType;
    }

    /**
     * 申请人：节点通知事件携带的值（此时没有流程实例可读）
     */
    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    /**
     * 流程实例：权限判定与展示路径有，通知路径没有
     */
    public void setProcess(final XhyProcess process) {
        this.process = process;
    }

    /**
     * 当前节点：展示（分支机构任职要显示职务名）与会签路径有
     */
    public void setNode(final XhyProcessNode node) {
        this.node = node;
    }

    /**
     * 审批权限判定时的当前登录人
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OperateUserContext)) return false;
        final OperateUserContext other = (OperateUserContext) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$operateUser = this.getOperateUser();
        final Object other$operateUser = other.getOperateUser();
        if (this$operateUser == null ? other$operateUser != null : !this$operateUser.equals(other$operateUser)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$operateUserType = this.getOperateUserType();
        final Object other$operateUserType = other.getOperateUserType();
        if (this$operateUserType == null ? other$operateUserType != null : !this$operateUserType.equals(other$operateUserType)) return false;
        final Object this$process = this.getProcess();
        final Object other$process = other.getProcess();
        if (this$process == null ? other$process != null : !this$process.equals(other$process)) return false;
        final Object this$node = this.getNode();
        final Object other$node = other.getNode();
        if (this$node == null ? other$node != null : !this$node.equals(other$node)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OperateUserContext;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $operateUser = this.getOperateUser();
        result = result * PRIME + ($operateUser == null ? 43 : $operateUser.hashCode());
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $operateUserType = this.getOperateUserType();
        result = result * PRIME + ($operateUserType == null ? 43 : $operateUserType.hashCode());
        final Object $process = this.getProcess();
        result = result * PRIME + ($process == null ? 43 : $process.hashCode());
        final Object $node = this.getNode();
        result = result * PRIME + ($node == null ? 43 : $node.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OperateUserContext(shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", nodeId=" + this.getNodeId() + ", operateUser=" + this.getOperateUser() + ", operateUserType=" + this.getOperateUserType() + ", applyUserId=" + this.getApplyUserId() + ", process=" + this.getProcess() + ", node=" + this.getNode() + ", auditUserId=" + this.getAuditUserId() + ")";
    }
}
