package com.shy.db.dto;

import com.shy.common.util.Valid;
import com.shy.db.entity.ZpInvoiceRecord;
import javax.validation.constraints.NotNull;

public class InvoiceSaveDto {
    private ZpInvoiceRecord record;
    @NotNull(groups = Valid.Create.class, message = "notifyId不能为空")
    private Integer notifyId;
    private Boolean noticeReceiver = false;

    public InvoiceSaveDto() {
    }

    public ZpInvoiceRecord getRecord() {
        return this.record;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public Boolean getNoticeReceiver() {
        return this.noticeReceiver;
    }

    public void setRecord(final ZpInvoiceRecord record) {
        this.record = record;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setNoticeReceiver(final Boolean noticeReceiver) {
        this.noticeReceiver = noticeReceiver;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InvoiceSaveDto)) return false;
        final InvoiceSaveDto other = (InvoiceSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$noticeReceiver = this.getNoticeReceiver();
        final Object other$noticeReceiver = other.getNoticeReceiver();
        if (this$noticeReceiver == null ? other$noticeReceiver != null : !this$noticeReceiver.equals(other$noticeReceiver)) return false;
        final Object this$record = this.getRecord();
        final Object other$record = other.getRecord();
        if (this$record == null ? other$record != null : !this$record.equals(other$record)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InvoiceSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $noticeReceiver = this.getNoticeReceiver();
        result = result * PRIME + ($noticeReceiver == null ? 43 : $noticeReceiver.hashCode());
        final Object $record = this.getRecord();
        result = result * PRIME + ($record == null ? 43 : $record.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InvoiceSaveDto(record=" + this.getRecord() + ", notifyId=" + this.getNotifyId() + ", noticeReceiver=" + this.getNoticeReceiver() + ")";
    }
}
