package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 小程序端变更申请待办状态（角标等轻量查询）
 */
public class ChangeApplyTodoStatusVo {
    @Schema(description = "是否存在停留在缴费节点、尚未支付成功的变更申请")
    private Boolean hasUnpaidNode;

    public ChangeApplyTodoStatusVo() {
    }

    public Boolean getHasUnpaidNode() {
        return this.hasUnpaidNode;
    }

    public void setHasUnpaidNode(final Boolean hasUnpaidNode) {
        this.hasUnpaidNode = hasUnpaidNode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChangeApplyTodoStatusVo)) return false;
        final ChangeApplyTodoStatusVo other = (ChangeApplyTodoStatusVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasUnpaidNode = this.getHasUnpaidNode();
        final Object other$hasUnpaidNode = other.getHasUnpaidNode();
        if (this$hasUnpaidNode == null ? other$hasUnpaidNode != null : !this$hasUnpaidNode.equals(other$hasUnpaidNode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChangeApplyTodoStatusVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasUnpaidNode = this.getHasUnpaidNode();
        result = result * PRIME + ($hasUnpaidNode == null ? 43 : $hasUnpaidNode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChangeApplyTodoStatusVo(hasUnpaidNode=" + this.getHasUnpaidNode() + ")";
    }
}
