package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 对公转账快捷审核的逐笔处理结果。
 */
@Schema(description = "对公转账批量审核结果")
public class OfflinePayAuditResultVo {
    @Schema(description = "成功条数，包含已处于目标状态的订单")
    private int successCount;
    @Schema(description = "失败条数")
    private int failCount;
    @Schema(description = "订单 ID 及失败原因")
    private List<String> failMessages;

    public OfflinePayAuditResultVo() {
    }

    public int getSuccessCount() {
        return this.successCount;
    }

    public int getFailCount() {
        return this.failCount;
    }

    public List<String> getFailMessages() {
        return this.failMessages;
    }

    public void setSuccessCount(final int successCount) {
        this.successCount = successCount;
    }

    public void setFailCount(final int failCount) {
        this.failCount = failCount;
    }

    public void setFailMessages(final List<String> failMessages) {
        this.failMessages = failMessages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfflinePayAuditResultVo)) return false;
        final OfflinePayAuditResultVo other = (OfflinePayAuditResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getSuccessCount() != other.getSuccessCount()) return false;
        if (this.getFailCount() != other.getFailCount()) return false;
        final Object this$failMessages = this.getFailMessages();
        final Object other$failMessages = other.getFailMessages();
        if (this$failMessages == null ? other$failMessages != null : !this$failMessages.equals(other$failMessages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfflinePayAuditResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getSuccessCount();
        result = result * PRIME + this.getFailCount();
        final Object $failMessages = this.getFailMessages();
        result = result * PRIME + ($failMessages == null ? 43 : $failMessages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfflinePayAuditResultVo(successCount=" + this.getSuccessCount() + ", failCount=" + this.getFailCount() + ", failMessages=" + this.getFailMessages() + ")";
    }
}
