package com.shy.db.bo;

import com.shy.db.enums.SignBatchBlockReasonEnum;
import java.io.Serializable;

/**
 * 现场多人报名：按报名单整单代签的结果。
 * <p>
 * 为什么不是一个布尔或一个数字：代签经常一个人都签不上（待支付、对公待复核、现场缴费、需审核、
 * 活动要求本人签名/定位等），前端必须知道「为什么没签上」并把话说出去，否则用户会以为签好了（静默漏签）。
 */
public class SignBatchResultBo implements Serializable {
    /**
     * 本单当前已签到人数（多人报名单含本次代签及到账监听抢先签完的人数；本人报名单固定 0，由详情页自己签）
     */
    private Integer signed;
    /**
     * 执行后仍未签到的报名人数（多人报名单按整单口径，含提交人本人；本人报名单固定 0，本人由详情页自己签）
     */
    private Integer notSigned;
    /**
     * 没签上的原因，取值见 {@link SignBatchBlockReasonEnum}（下发的是枚举 key）
     */
    private String blockReason;
    /**
     * 提交人本人这一行当前是否已签到（含已签退）。
     * <p>
     * 前端据此决定回详情页要不要再自动签到本人：true 时跳过（已签，避免重复写记录/「请勿重复签到」），
     * false 时仍走 autoSign（本人报名单、签名/定位/入场码活动、待支付、待审核等）。提交人不在名单里为 false。
     */
    private Boolean selfChecked;

    /**
     * 本单当前已签到人数（多人报名单含本次代签及到账监听抢先签完的人数；本人报名单固定 0，由详情页自己签）
     */
    public Integer getSigned() {
        return this.signed;
    }

    /**
     * 执行后仍未签到的报名人数（多人报名单按整单口径，含提交人本人；本人报名单固定 0，本人由详情页自己签）
     */
    public Integer getNotSigned() {
        return this.notSigned;
    }

    /**
     * 没签上的原因，取值见 {@link SignBatchBlockReasonEnum}（下发的是枚举 key）
     */
    public String getBlockReason() {
        return this.blockReason;
    }

    /**
     * 提交人本人这一行当前是否已签到（含已签退）。
     * <p>
     * 前端据此决定回详情页要不要再自动签到本人：true 时跳过（已签，避免重复写记录/「请勿重复签到」），
     * false 时仍走 autoSign（本人报名单、签名/定位/入场码活动、待支付、待审核等）。提交人不在名单里为 false。
     */
    public Boolean getSelfChecked() {
        return this.selfChecked;
    }

    /**
     * 本单当前已签到人数（多人报名单含本次代签及到账监听抢先签完的人数；本人报名单固定 0，由详情页自己签）
     */
    public void setSigned(final Integer signed) {
        this.signed = signed;
    }

    /**
     * 执行后仍未签到的报名人数（多人报名单按整单口径，含提交人本人；本人报名单固定 0，本人由详情页自己签）
     */
    public void setNotSigned(final Integer notSigned) {
        this.notSigned = notSigned;
    }

    /**
     * 没签上的原因，取值见 {@link SignBatchBlockReasonEnum}（下发的是枚举 key）
     */
    public void setBlockReason(final String blockReason) {
        this.blockReason = blockReason;
    }

    /**
     * 提交人本人这一行当前是否已签到（含已签退）。
     * <p>
     * 前端据此决定回详情页要不要再自动签到本人：true 时跳过（已签，避免重复写记录/「请勿重复签到」），
     * false 时仍走 autoSign（本人报名单、签名/定位/入场码活动、待支付、待审核等）。提交人不在名单里为 false。
     */
    public void setSelfChecked(final Boolean selfChecked) {
        this.selfChecked = selfChecked;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignBatchResultBo)) return false;
        final SignBatchResultBo other = (SignBatchResultBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signed = this.getSigned();
        final Object other$signed = other.getSigned();
        if (this$signed == null ? other$signed != null : !this$signed.equals(other$signed)) return false;
        final Object this$notSigned = this.getNotSigned();
        final Object other$notSigned = other.getNotSigned();
        if (this$notSigned == null ? other$notSigned != null : !this$notSigned.equals(other$notSigned)) return false;
        final Object this$selfChecked = this.getSelfChecked();
        final Object other$selfChecked = other.getSelfChecked();
        if (this$selfChecked == null ? other$selfChecked != null : !this$selfChecked.equals(other$selfChecked)) return false;
        final Object this$blockReason = this.getBlockReason();
        final Object other$blockReason = other.getBlockReason();
        if (this$blockReason == null ? other$blockReason != null : !this$blockReason.equals(other$blockReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignBatchResultBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signed = this.getSigned();
        result = result * PRIME + ($signed == null ? 43 : $signed.hashCode());
        final Object $notSigned = this.getNotSigned();
        result = result * PRIME + ($notSigned == null ? 43 : $notSigned.hashCode());
        final Object $selfChecked = this.getSelfChecked();
        result = result * PRIME + ($selfChecked == null ? 43 : $selfChecked.hashCode());
        final Object $blockReason = this.getBlockReason();
        result = result * PRIME + ($blockReason == null ? 43 : $blockReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignBatchResultBo(signed=" + this.getSigned() + ", notSigned=" + this.getNotSigned() + ", blockReason=" + this.getBlockReason() + ", selfChecked=" + this.getSelfChecked() + ")";
    }

    public SignBatchResultBo() {
    }

    public SignBatchResultBo(final Integer signed, final Integer notSigned, final String blockReason, final Boolean selfChecked) {
        this.signed = signed;
        this.notSigned = notSigned;
        this.blockReason = blockReason;
        this.selfChecked = selfChecked;
    }
}
