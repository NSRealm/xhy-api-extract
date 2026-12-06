package com.shy.db.vo;

import java.io.Serializable;

public class TkSmsTemplateForStatistics implements Serializable {
    private Integer id;
    private String type;
    private String content;
    private String receiver;
    private String overdraft;
    private Integer total;
    private Integer sendStatus;
    private Integer close;

    public TkSmsTemplateForStatistics() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getType() {
        return this.type;
    }

    public String getContent() {
        return this.content;
    }

    public String getReceiver() {
        return this.receiver;
    }

    public String getOverdraft() {
        return this.overdraft;
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getSendStatus() {
        return this.sendStatus;
    }

    public Integer getClose() {
        return this.close;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setReceiver(final String receiver) {
        this.receiver = receiver;
    }

    public void setOverdraft(final String overdraft) {
        this.overdraft = overdraft;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setSendStatus(final Integer sendStatus) {
        this.sendStatus = sendStatus;
    }

    public void setClose(final Integer close) {
        this.close = close;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkSmsTemplateForStatistics)) return false;
        final TkSmsTemplateForStatistics other = (TkSmsTemplateForStatistics) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$sendStatus = this.getSendStatus();
        final Object other$sendStatus = other.getSendStatus();
        if (this$sendStatus == null ? other$sendStatus != null : !this$sendStatus.equals(other$sendStatus)) return false;
        final Object this$close = this.getClose();
        final Object other$close = other.getClose();
        if (this$close == null ? other$close != null : !this$close.equals(other$close)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$receiver = this.getReceiver();
        final Object other$receiver = other.getReceiver();
        if (this$receiver == null ? other$receiver != null : !this$receiver.equals(other$receiver)) return false;
        final Object this$overdraft = this.getOverdraft();
        final Object other$overdraft = other.getOverdraft();
        if (this$overdraft == null ? other$overdraft != null : !this$overdraft.equals(other$overdraft)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkSmsTemplateForStatistics;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $sendStatus = this.getSendStatus();
        result = result * PRIME + ($sendStatus == null ? 43 : $sendStatus.hashCode());
        final Object $close = this.getClose();
        result = result * PRIME + ($close == null ? 43 : $close.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $receiver = this.getReceiver();
        result = result * PRIME + ($receiver == null ? 43 : $receiver.hashCode());
        final Object $overdraft = this.getOverdraft();
        result = result * PRIME + ($overdraft == null ? 43 : $overdraft.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkSmsTemplateForStatistics(id=" + this.getId() + ", type=" + this.getType() + ", content=" + this.getContent() + ", receiver=" + this.getReceiver() + ", overdraft=" + this.getOverdraft() + ", total=" + this.getTotal() + ", sendStatus=" + this.getSendStatus() + ", close=" + this.getClose() + ")";
    }
}
