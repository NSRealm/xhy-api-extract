package com.shy.db.bo;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.dto.ReceiptUserDto;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/31
 */
public class ReceiptSendDto implements TenantShIdBody {
    @NotNull(message = "消息id不能为空")
    private Long id;
    @NotNull
    private Integer type;
    private Integer shId;
    @NotNull
    private List<ReceiptUserDto> receiptUsers;
    /**
     * 发送方式 1消息通知 2纯短信通知 3 纯微信通知
     */
    private Integer sendType;
    private String smsContent;
    /**
     * 导入批次号（Excel 模板消息专用，`uploadMessageTemplate` 出参返回）。
     * <p>
     * 改动前这里是 `userIdMapContent`（{@code userId → 该用户的完整正文}）—— 每人一篇正文直接进请求体，
     * 5000 行即 MB 级，超过 body 限制被截断后服务端算出的 sign 与前端不一致 → 报「验签失败」。
     * 现改为只回传批次号：正文模板取消息已持久化的内容（带 #{列名} 占位符），服务端按名单行逐人渲染
     * （见 `ReceiptMessageServiceImpl#sendToMembers`）。**不保留旧字段的兼容分支**（需求方口径）。
     */
    private String batchId;

    public Integer getSendType() {
        return sendType == null ? 1 : sendType;
    }

    public ReceiptSendDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<ReceiptUserDto> getReceiptUsers() {
        return this.receiptUsers;
    }

    public String getSmsContent() {
        return this.smsContent;
    }

    /**
     * 导入批次号（Excel 模板消息专用，`uploadMessageTemplate` 出参返回）。
     * <p>
     * 改动前这里是 `userIdMapContent`（{@code userId → 该用户的完整正文}）—— 每人一篇正文直接进请求体，
     * 5000 行即 MB 级，超过 body 限制被截断后服务端算出的 sign 与前端不一致 → 报「验签失败」。
     * 现改为只回传批次号：正文模板取消息已持久化的内容（带 #{列名} 占位符），服务端按名单行逐人渲染
     * （见 `ReceiptMessageServiceImpl#sendToMembers`）。**不保留旧字段的兼容分支**（需求方口径）。
     */
    public String getBatchId() {
        return this.batchId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setReceiptUsers(final List<ReceiptUserDto> receiptUsers) {
        this.receiptUsers = receiptUsers;
    }

    /**
     * 发送方式 1消息通知 2纯短信通知 3 纯微信通知
     */
    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    public void setSmsContent(final String smsContent) {
        this.smsContent = smsContent;
    }

    /**
     * 导入批次号（Excel 模板消息专用，`uploadMessageTemplate` 出参返回）。
     * <p>
     * 改动前这里是 `userIdMapContent`（{@code userId → 该用户的完整正文}）—— 每人一篇正文直接进请求体，
     * 5000 行即 MB 级，超过 body 限制被截断后服务端算出的 sign 与前端不一致 → 报「验签失败」。
     * 现改为只回传批次号：正文模板取消息已持久化的内容（带 #{列名} 占位符），服务端按名单行逐人渲染
     * （见 `ReceiptMessageServiceImpl#sendToMembers`）。**不保留旧字段的兼容分支**（需求方口径）。
     */
    public void setBatchId(final String batchId) {
        this.batchId = batchId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptSendDto)) return false;
        final ReceiptSendDto other = (ReceiptSendDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$receiptUsers = this.getReceiptUsers();
        final Object other$receiptUsers = other.getReceiptUsers();
        if (this$receiptUsers == null ? other$receiptUsers != null : !this$receiptUsers.equals(other$receiptUsers)) return false;
        final Object this$smsContent = this.getSmsContent();
        final Object other$smsContent = other.getSmsContent();
        if (this$smsContent == null ? other$smsContent != null : !this$smsContent.equals(other$smsContent)) return false;
        final Object this$batchId = this.getBatchId();
        final Object other$batchId = other.getBatchId();
        if (this$batchId == null ? other$batchId != null : !this$batchId.equals(other$batchId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptSendDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $receiptUsers = this.getReceiptUsers();
        result = result * PRIME + ($receiptUsers == null ? 43 : $receiptUsers.hashCode());
        final Object $smsContent = this.getSmsContent();
        result = result * PRIME + ($smsContent == null ? 43 : $smsContent.hashCode());
        final Object $batchId = this.getBatchId();
        result = result * PRIME + ($batchId == null ? 43 : $batchId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ReceiptSendDto(id=" + this.getId() + ", type=" + this.getType() + ", shId=" + this.getShId() + ", receiptUsers=" + this.getReceiptUsers() + ", sendType=" + this.getSendType() + ", smsContent=" + this.getSmsContent() + ", batchId=" + this.getBatchId() + ")";
    }
}
