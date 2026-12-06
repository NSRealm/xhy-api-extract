package com.shy.db.process.pipeline.node;

import cn.hutool.core.exceptions.ValidateException;

/**
 * NodeHandler 执行结果。
 *
 * <p>语义：
 * <ul>
 *   <li><b>skip = true</b> — Engine 跳过此节点，继续 while 循环到下一节点（走 passId）</li>
 *   <li><b>wait = true</b> — Engine 停留，保存当前状态，退出循环等待下次审批</li>
 *   <li><b>skip = false && wait = false</b> — 正常流转，使用 nextNodeId 跳转</li>
 * </ul>
 * skip 与 wait 互斥，不可同时为 true。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class NodeResult {
    /**
     * 下一节点 ID（正常流转时使用）
     */
    private Long nextNodeId;
    /**
     * 是否跳过此节点（自动通过），继续流转
     */
    private boolean skip;
    /**
     * 是否停留等待（会签未完成 / 需上传 / 需缴费等）
     */
    private boolean wait;
    /**
     * 跳过原因（写日志用）
     */
    private String skipReason;
    /**
     * 审批结果类型
     */
    private String auditResultType;

    // ──────────────── 工厂方法 ────────────────
    /**
     * 正常流转到指定节点
     */
    public static NodeResult to(Long nextNodeId) {
        return validated(NodeResult.builder().nextNodeId(nextNodeId));
    }

    /**
     * 自动跳过此节点，继续流转到 passId
     */
    public static NodeResult skip(String reason) {
        return validated(NodeResult.builder().skip(true).skipReason(reason));
    }

    /**
     * 停留等待，退出循环
     */
    public static NodeResult waitHere() {
        return validated(NodeResult.builder().wait(true));
    }

    private static NodeResult validated(NodeResult.NodeResultBuilder builder) {
        NodeResult result = builder.build();
        if (result.isSkip() && result.isWait()) {
            throw new ValidateException("NodeResult 非法：skip 与 wait 不能同时为 true");
        }
        return result;
    }

    NodeResult(final Long nextNodeId, final boolean skip, final boolean wait, final String skipReason, final String auditResultType) {
        this.nextNodeId = nextNodeId;
        this.skip = skip;
        this.wait = wait;
        this.skipReason = skipReason;
        this.auditResultType = auditResultType;
    }


    public static class NodeResultBuilder {
        private Long nextNodeId;
        private boolean skip;
        private boolean wait;
        private String skipReason;
        private String auditResultType;

        NodeResultBuilder() {
        }

        /**
         * 下一节点 ID（正常流转时使用）
         * @return {@code this}.
         */
        public NodeResult.NodeResultBuilder nextNodeId(final Long nextNodeId) {
            this.nextNodeId = nextNodeId;
            return this;
        }

        /**
         * 是否跳过此节点（自动通过），继续流转
         * @return {@code this}.
         */
        public NodeResult.NodeResultBuilder skip(final boolean skip) {
            this.skip = skip;
            return this;
        }

        /**
         * 是否停留等待（会签未完成 / 需上传 / 需缴费等）
         * @return {@code this}.
         */
        public NodeResult.NodeResultBuilder wait(final boolean wait) {
            this.wait = wait;
            return this;
        }

        /**
         * 跳过原因（写日志用）
         * @return {@code this}.
         */
        public NodeResult.NodeResultBuilder skipReason(final String skipReason) {
            this.skipReason = skipReason;
            return this;
        }

        /**
         * 审批结果类型
         * @return {@code this}.
         */
        public NodeResult.NodeResultBuilder auditResultType(final String auditResultType) {
            this.auditResultType = auditResultType;
            return this;
        }

        public NodeResult build() {
            return new NodeResult(this.nextNodeId, this.skip, this.wait, this.skipReason, this.auditResultType);
        }

        @Override
        public String toString() {
            return "NodeResult.NodeResultBuilder(nextNodeId=" + this.nextNodeId + ", skip=" + this.skip + ", wait=" + this.wait + ", skipReason=" + this.skipReason + ", auditResultType=" + this.auditResultType + ")";
        }
    }

    public static NodeResult.NodeResultBuilder builder() {
        return new NodeResult.NodeResultBuilder();
    }

    /**
     * 下一节点 ID（正常流转时使用）
     */
    public Long getNextNodeId() {
        return this.nextNodeId;
    }

    /**
     * 是否跳过此节点（自动通过），继续流转
     */
    public boolean isSkip() {
        return this.skip;
    }

    /**
     * 是否停留等待（会签未完成 / 需上传 / 需缴费等）
     */
    public boolean isWait() {
        return this.wait;
    }

    /**
     * 跳过原因（写日志用）
     */
    public String getSkipReason() {
        return this.skipReason;
    }

    /**
     * 审批结果类型
     */
    public String getAuditResultType() {
        return this.auditResultType;
    }

    /**
     * 下一节点 ID（正常流转时使用）
     */
    public void setNextNodeId(final Long nextNodeId) {
        this.nextNodeId = nextNodeId;
    }

    /**
     * 是否跳过此节点（自动通过），继续流转
     */
    public void setSkip(final boolean skip) {
        this.skip = skip;
    }

    /**
     * 是否停留等待（会签未完成 / 需上传 / 需缴费等）
     */
    public void setWait(final boolean wait) {
        this.wait = wait;
    }

    /**
     * 跳过原因（写日志用）
     */
    public void setSkipReason(final String skipReason) {
        this.skipReason = skipReason;
    }

    /**
     * 审批结果类型
     */
    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NodeResult)) return false;
        final NodeResult other = (NodeResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isSkip() != other.isSkip()) return false;
        if (this.isWait() != other.isWait()) return false;
        final Object this$nextNodeId = this.getNextNodeId();
        final Object other$nextNodeId = other.getNextNodeId();
        if (this$nextNodeId == null ? other$nextNodeId != null : !this$nextNodeId.equals(other$nextNodeId)) return false;
        final Object this$skipReason = this.getSkipReason();
        final Object other$skipReason = other.getSkipReason();
        if (this$skipReason == null ? other$skipReason != null : !this$skipReason.equals(other$skipReason)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NodeResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isSkip() ? 79 : 97);
        result = result * PRIME + (this.isWait() ? 79 : 97);
        final Object $nextNodeId = this.getNextNodeId();
        result = result * PRIME + ($nextNodeId == null ? 43 : $nextNodeId.hashCode());
        final Object $skipReason = this.getSkipReason();
        result = result * PRIME + ($skipReason == null ? 43 : $skipReason.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NodeResult(nextNodeId=" + this.getNextNodeId() + ", skip=" + this.isSkip() + ", wait=" + this.isWait() + ", skipReason=" + this.getSkipReason() + ", auditResultType=" + this.getAuditResultType() + ")";
    }
}
