package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 小程序简易活动详情（轻量）：免责声明、取消报名须知等少量展示字段。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivitySimpleDetailVo {
    private ActivitySlice activity;


    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ActivitySlice {
        private Integer id;
        private String disclaimer;
        private String cancelNotice;

        public ActivitySlice() {
        }

        public Integer getId() {
            return this.id;
        }

        public String getDisclaimer() {
            return this.disclaimer;
        }

        public String getCancelNotice() {
            return this.cancelNotice;
        }

        public void setId(final Integer id) {
            this.id = id;
        }

        public void setDisclaimer(final String disclaimer) {
            this.disclaimer = disclaimer;
        }

        public void setCancelNotice(final String cancelNotice) {
            this.cancelNotice = cancelNotice;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ActivitySimpleDetailVo.ActivitySlice)) return false;
            final ActivitySimpleDetailVo.ActivitySlice other = (ActivitySimpleDetailVo.ActivitySlice) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$disclaimer = this.getDisclaimer();
            final Object other$disclaimer = other.getDisclaimer();
            if (this$disclaimer == null ? other$disclaimer != null : !this$disclaimer.equals(other$disclaimer)) return false;
            final Object this$cancelNotice = this.getCancelNotice();
            final Object other$cancelNotice = other.getCancelNotice();
            if (this$cancelNotice == null ? other$cancelNotice != null : !this$cancelNotice.equals(other$cancelNotice)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ActivitySimpleDetailVo.ActivitySlice;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $disclaimer = this.getDisclaimer();
            result = result * PRIME + ($disclaimer == null ? 43 : $disclaimer.hashCode());
            final Object $cancelNotice = this.getCancelNotice();
            result = result * PRIME + ($cancelNotice == null ? 43 : $cancelNotice.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ActivitySimpleDetailVo.ActivitySlice(id=" + this.getId() + ", disclaimer=" + this.getDisclaimer() + ", cancelNotice=" + this.getCancelNotice() + ")";
        }
    }

    public static ActivitySimpleDetailVo of(Integer activityId, String disclaimer, String cancelNotice) {
        ActivitySimpleDetailVo vo = new ActivitySimpleDetailVo();
        ActivitySlice slice = new ActivitySlice();
        slice.setId(activityId);
        slice.setDisclaimer(disclaimer);
        slice.setCancelNotice(cancelNotice);
        vo.setActivity(slice);
        return vo;
    }

    public ActivitySimpleDetailVo() {
    }

    public ActivitySlice getActivity() {
        return this.activity;
    }

    public void setActivity(final ActivitySlice activity) {
        this.activity = activity;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivitySimpleDetailVo)) return false;
        final ActivitySimpleDetailVo other = (ActivitySimpleDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$activity = this.getActivity();
        final Object other$activity = other.getActivity();
        if (this$activity == null ? other$activity != null : !this$activity.equals(other$activity)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivitySimpleDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $activity = this.getActivity();
        result = result * PRIME + ($activity == null ? 43 : $activity.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivitySimpleDetailVo(activity=" + this.getActivity() + ")";
    }
}
