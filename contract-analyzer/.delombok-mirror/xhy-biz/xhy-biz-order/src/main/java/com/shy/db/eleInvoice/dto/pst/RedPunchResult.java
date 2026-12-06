package com.shy.db.eleInvoice.dto.pst;

/**
 * 票税通「一键全额红冲」的结果。
 *
 * 为什么必须区分三态：文档《2.一键全额红冲》的失败返回示例是
 * {@code {"code":400,"success":true,"data":{"req_bill_no":"确认单编号"},"msg":"操作成功"}}，
 * 它表达的是"已受理、转入红字确认单流程"（确认单走完才真正红冲），**不是失败**。
 * 若按失败处理，本地会把状态从"红冲处理中"回滚成"已开票"，而税局侧确认单其实已经在走，
 * 于是出现"票税通后台显示冲红成功、我们这边同步不到状态"的两边不一致。
 */
public class RedPunchResult {

    /**
     * 红冲结果状态
     */
    public enum State {
        /**
         * 红冲直接成功（返回红字发票号码）
         */
        SUCCESS, /**
         * 已受理：转入红字确认单流程，需按确认单号回查最终结果
         */
        ACCEPTED, /**
         * 明确失败（第三方报错/参数错误等）
         */
        FAILED;
    }

    private State state;
    /**
     * 红字发票号码（SUCCESS 时可能有值）
     */
    private String redInvoiceNum;
    /**
     * 红字确认单编号（ACCEPTED 时可能有值，可能为空）
     */
    private String reqBillNo;
    /**
     * 失败原因或平台提示（FAILED / ACCEPTED 的说明文案）
     */
    private String message;

    public static RedPunchResult success(String redInvoiceNum) {
        RedPunchResult result = new RedPunchResult();
        result.setState(State.SUCCESS);
        result.setRedInvoiceNum(redInvoiceNum);
        return result;
    }

    public static RedPunchResult accepted(String reqBillNo, String message) {
        RedPunchResult result = new RedPunchResult();
        result.setState(State.ACCEPTED);
        result.setReqBillNo(reqBillNo);
        result.setMessage(message);
        return result;
    }

    public static RedPunchResult failed(String message) {
        RedPunchResult result = new RedPunchResult();
        result.setState(State.FAILED);
        result.setMessage(message);
        return result;
    }

    public boolean isSuccess() {
        return state == State.SUCCESS;
    }

    public boolean isAccepted() {
        return state == State.ACCEPTED;
    }

    public RedPunchResult() {
    }

    public State getState() {
        return this.state;
    }

    /**
     * 红字发票号码（SUCCESS 时可能有值）
     */
    public String getRedInvoiceNum() {
        return this.redInvoiceNum;
    }

    /**
     * 红字确认单编号（ACCEPTED 时可能有值，可能为空）
     */
    public String getReqBillNo() {
        return this.reqBillNo;
    }

    /**
     * 失败原因或平台提示（FAILED / ACCEPTED 的说明文案）
     */
    public String getMessage() {
        return this.message;
    }

    public void setState(final State state) {
        this.state = state;
    }

    /**
     * 红字发票号码（SUCCESS 时可能有值）
     */
    public void setRedInvoiceNum(final String redInvoiceNum) {
        this.redInvoiceNum = redInvoiceNum;
    }

    /**
     * 红字确认单编号（ACCEPTED 时可能有值，可能为空）
     */
    public void setReqBillNo(final String reqBillNo) {
        this.reqBillNo = reqBillNo;
    }

    /**
     * 失败原因或平台提示（FAILED / ACCEPTED 的说明文案）
     */
    public void setMessage(final String message) {
        this.message = message;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RedPunchResult)) return false;
        final RedPunchResult other = (RedPunchResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$state = this.getState();
        final Object other$state = other.getState();
        if (this$state == null ? other$state != null : !this$state.equals(other$state)) return false;
        final Object this$redInvoiceNum = this.getRedInvoiceNum();
        final Object other$redInvoiceNum = other.getRedInvoiceNum();
        if (this$redInvoiceNum == null ? other$redInvoiceNum != null : !this$redInvoiceNum.equals(other$redInvoiceNum)) return false;
        final Object this$reqBillNo = this.getReqBillNo();
        final Object other$reqBillNo = other.getReqBillNo();
        if (this$reqBillNo == null ? other$reqBillNo != null : !this$reqBillNo.equals(other$reqBillNo)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RedPunchResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $state = this.getState();
        result = result * PRIME + ($state == null ? 43 : $state.hashCode());
        final Object $redInvoiceNum = this.getRedInvoiceNum();
        result = result * PRIME + ($redInvoiceNum == null ? 43 : $redInvoiceNum.hashCode());
        final Object $reqBillNo = this.getReqBillNo();
        result = result * PRIME + ($reqBillNo == null ? 43 : $reqBillNo.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RedPunchResult(state=" + this.getState() + ", redInvoiceNum=" + this.getRedInvoiceNum() + ", reqBillNo=" + this.getReqBillNo() + ", message=" + this.getMessage() + ")";
    }
}
