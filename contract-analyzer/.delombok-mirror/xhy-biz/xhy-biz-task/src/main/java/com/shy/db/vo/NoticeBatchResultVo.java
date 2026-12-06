package com.shy.db.vo;

/**
 * 任务批量通知结果（任务详情「消息通知」按钮与活动表决发起/同步通知共用）。
 */
public class NoticeBatchResultVo {
    /**
     * 实际生成通知的执行人数
     */
    private int success;
    /**
     * 跳过数：执行人不存在、已完成，或解析不到接收人
     */
    private int skip;

    public static NoticeBatchResultVo of(int success, int skip) {
        NoticeBatchResultVo result = new NoticeBatchResultVo();
        result.setSuccess(success);
        result.setSkip(skip);
        return result;
    }

    public NoticeBatchResultVo() {
    }

    /**
     * 实际生成通知的执行人数
     */
    public int getSuccess() {
        return this.success;
    }

    /**
     * 跳过数：执行人不存在、已完成，或解析不到接收人
     */
    public int getSkip() {
        return this.skip;
    }

    /**
     * 实际生成通知的执行人数
     */
    public void setSuccess(final int success) {
        this.success = success;
    }

    /**
     * 跳过数：执行人不存在、已完成，或解析不到接收人
     */
    public void setSkip(final int skip) {
        this.skip = skip;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NoticeBatchResultVo)) return false;
        final NoticeBatchResultVo other = (NoticeBatchResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getSuccess() != other.getSuccess()) return false;
        if (this.getSkip() != other.getSkip()) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NoticeBatchResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getSuccess();
        result = result * PRIME + this.getSkip();
        return result;
    }

    @Override
    public String toString() {
        return "NoticeBatchResultVo(success=" + this.getSuccess() + ", skip=" + this.getSkip() + ")";
    }
}
