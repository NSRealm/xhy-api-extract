package com.shy.db.notice;

/**
 * @author lxl
 * @Description 密信通知结果
 * @createTime 2023年12月13日 09:56:00
 */
public class NoticeResult {
    private Boolean success;
    private Long messageId;

    public NoticeResult() {
    }

    public Boolean getSuccess() {
        return this.success;
    }

    public Long getMessageId() {
        return this.messageId;
    }

    public void setSuccess(final Boolean success) {
        this.success = success;
    }

    public void setMessageId(final Long messageId) {
        this.messageId = messageId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NoticeResult)) return false;
        final NoticeResult other = (NoticeResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$success = this.getSuccess();
        final Object other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !this$success.equals(other$success)) return false;
        final Object this$messageId = this.getMessageId();
        final Object other$messageId = other.getMessageId();
        if (this$messageId == null ? other$messageId != null : !this$messageId.equals(other$messageId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NoticeResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $success = this.getSuccess();
        result = result * PRIME + ($success == null ? 43 : $success.hashCode());
        final Object $messageId = this.getMessageId();
        result = result * PRIME + ($messageId == null ? 43 : $messageId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NoticeResult(success=" + this.getSuccess() + ", messageId=" + this.getMessageId() + ")";
    }
}
