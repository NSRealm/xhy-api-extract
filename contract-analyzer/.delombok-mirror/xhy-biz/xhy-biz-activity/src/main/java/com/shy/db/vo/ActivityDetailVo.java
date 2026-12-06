package com.shy.db.vo;

import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhySignUpInfo;

/**
 * 活动详情双轨 VO。
 * <p>
 * 供 Admin、MMS、PcWeb、开放接口及新版小程序（≥5.5.0）使用。
 * activity 含活动主表及展示用附加数据（票种、举办单位、直播、积分规则等，与旧 detail 一致），
 * 不含报名配置 Transient；signUpInfo 为报名配置真源。
 * <p>
 * 老版 mina（&lt;5.5.0）仍使用 {@link XhyActivity} 扁平形态的接口，
 * 待客户普遍升级后随老接口一并删除。
 */
public class ActivityDetailVo {
    /**
     * 活动信息 + 展示附加数据（不含报名配置 Transient）
     */
    private XhyActivity activity;
    /**
     * 报名配置（真源 xhy_sign_up_info）。
     * <ul>
     *   <li>{@code signUpInfo.id}          → 旧扁平 {@code activity.suId}</li>
     *   <li>{@code signUpInfo.startTime}   → 旧扁平 {@code activity.registrationBeginsTime}</li>
     *   <li>{@code signUpInfo.endTime}     → 旧扁平 {@code activity.registrationEndTime}</li>
     *   <li>{@code signUpInfo.registrationLimit} → 旧扁平 {@code activity.registrationNum}</li>
     *   <li>其余字段（needAudit/canCancel/feeDesc/…）同名在 signUpInfo 下</li>
     * </ul>
     */
    private XhySignUpInfo signUpInfo;
    /**
     * PcWeb/MMS 详情展示用报名小程序码（非持久化）
     */
    private String wxacode;

    public ActivityDetailVo() {
    }

    /**
     * 活动信息 + 展示附加数据（不含报名配置 Transient）
     */
    public XhyActivity getActivity() {
        return this.activity;
    }

    /**
     * 报名配置（真源 xhy_sign_up_info）。
     * <ul>
     *   <li>{@code signUpInfo.id}          → 旧扁平 {@code activity.suId}</li>
     *   <li>{@code signUpInfo.startTime}   → 旧扁平 {@code activity.registrationBeginsTime}</li>
     *   <li>{@code signUpInfo.endTime}     → 旧扁平 {@code activity.registrationEndTime}</li>
     *   <li>{@code signUpInfo.registrationLimit} → 旧扁平 {@code activity.registrationNum}</li>
     *   <li>其余字段（needAudit/canCancel/feeDesc/…）同名在 signUpInfo 下</li>
     * </ul>
     */
    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    /**
     * PcWeb/MMS 详情展示用报名小程序码（非持久化）
     */
    public String getWxacode() {
        return this.wxacode;
    }

    /**
     * 活动信息 + 展示附加数据（不含报名配置 Transient）
     */
    public void setActivity(final XhyActivity activity) {
        this.activity = activity;
    }

    /**
     * 报名配置（真源 xhy_sign_up_info）。
     * <ul>
     *   <li>{@code signUpInfo.id}          → 旧扁平 {@code activity.suId}</li>
     *   <li>{@code signUpInfo.startTime}   → 旧扁平 {@code activity.registrationBeginsTime}</li>
     *   <li>{@code signUpInfo.endTime}     → 旧扁平 {@code activity.registrationEndTime}</li>
     *   <li>{@code signUpInfo.registrationLimit} → 旧扁平 {@code activity.registrationNum}</li>
     *   <li>其余字段（needAudit/canCancel/feeDesc/…）同名在 signUpInfo 下</li>
     * </ul>
     */
    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    /**
     * PcWeb/MMS 详情展示用报名小程序码（非持久化）
     */
    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityDetailVo)) return false;
        final ActivityDetailVo other = (ActivityDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activity = this.getActivity();
        final Object other$activity = other.getActivity();
        if (this$activity == null ? other$activity != null : !this$activity.equals(other$activity)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activity = this.getActivity();
        result = result * PRIME + ($activity == null ? 43 : $activity.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityDetailVo(activity=" + this.getActivity() + ", signUpInfo=" + this.getSignUpInfo() + ", wxacode=" + this.getWxacode() + ")";
    }
}
