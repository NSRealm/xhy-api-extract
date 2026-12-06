package com.shy.db.vo;

import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhySignUpInfo;

/**
 * 活动列表双轨 VO。
 * <p>
 * 供新版小程序（≥5.5.0）、MMS 等列表使用：activity + signUpInfo 分离返回。
 * 由 {@link com.shy.db.service.ActivityService#buildActivityListItemVos} 组装。
 */
public class ActivityListItemVo {
    private XhyActivity activity;
    private XhySignUpInfo signUpInfo;

    public ActivityListItemVo() {
    }

    public XhyActivity getActivity() {
        return this.activity;
    }

    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    public void setActivity(final XhyActivity activity) {
        this.activity = activity;
    }

    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityListItemVo)) return false;
        final ActivityListItemVo other = (ActivityListItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activity = this.getActivity();
        final Object other$activity = other.getActivity();
        if (this$activity == null ? other$activity != null : !this$activity.equals(other$activity)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityListItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activity = this.getActivity();
        result = result * PRIME + ($activity == null ? 43 : $activity.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityListItemVo(activity=" + this.getActivity() + ", signUpInfo=" + this.getSignUpInfo() + ")";
    }
}
