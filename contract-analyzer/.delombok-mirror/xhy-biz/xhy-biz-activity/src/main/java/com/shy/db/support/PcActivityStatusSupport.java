package com.shy.db.support;

import com.shy.db.entity.XhyActivity;

import java.util.Date;
import java.util.Objects;

/**
 * 官网活动列表（/pcWeb/activity/list）卡片状态角标的计算。
 * <p>
 * 口径与小程序活动列表一致（mina/utils/activity.js 的 getActivityStatus + activity-item 的文案）：
 * 101 活动未开始 / 201 活动报名中 / 202 活动准备中 / 203 活动进行中 / 204 报名已满 / 301 活动已结束。
 * <p>
 * 「活动已取消(401)」不参与：XhyActivity.activityCancel 是 @Transient，全仓没有 setActivityCancel
 * （只有「我的活动」的 ZpMyActivityList 有同名字段），列表里恒为 null，故不产出 401。
 * <p>
 * 活动时间只填一半属于脏数据（后台校验要求成对填写）：这里按更宽松的口径兜底
 * （只填开始且已过 → 进行中；开始为空 → 准备中），与小程序不完全等价，但不会出现空角标。
 */
public final class PcActivityStatusSupport {

    /**
     * 报名未开始：还没到报名开始时间
     */
    public static final int NOT_START = 101;

    /**
     * 报名中：在报名期内且名额未满
     */
    public static final int SIGN_UP_ONGOING = 201;

    /**
     * 准备中：报名已结束但活动还没开始（含活动时间待定）
     */
    public static final int PREPARE = 202;

    /**
     * 活动进行中
     */
    public static final int ACTIVITY_ONGOING = 203;

    /**
     * 报名已满：报名期内且已报名人数达到报名上限
     */
    public static final int SIGN_UP_FULL = 204;

    /**
     * 活动已结束
     */
    public static final int ACTIVITY_END = 301;

    private PcActivityStatusSupport() {
    }

    /**
     * 按报名/活动时间与报名人数计算状态码。
     *
     * <p>报名起止、报名上限由官网列表 SQL 从 xhy_sign_up_info 直接带进 Transient 字段；
     * 已报名人数由 Service 批量补齐（用于「报名已满」判断）。</p>
     *
     * @param activity 列表项对应的活动
     * @return 状态码；活动为空返回 null（前端据此不渲染角标）
     */
    public static Integer resolve(XhyActivity activity) {
        if (activity == null) {
            return null;
        }
        Date now = new Date();
        Date signUpStart = activity.getRegistrationBeginsTime();
        Date signUpEnd = activity.getRegistrationEndTime();
        Date activityStart = activity.getActivityStartTime();
        Date activityEnd = activity.getActivityEndTime();
        // 考级活动活动时间留空时以报名时间作为活动时间（与小程序 showStatus 里的兜底一致）
        if (Integer.valueOf(2).equals(activity.getActivityType()) && activityStart == null && activityEnd == null) {
            activityStart = signUpStart;
            activityEnd = signUpEnd;
        }

        // 报名未开始：优先于活动状态，和列表 SQL 排序里 stat=10 的口径一致
        if (signUpStart != null && now.before(signUpStart)) {
            return NOT_START;
        }
        // 报名中：报名结束时间还没到；先判名额，满了显示「报名已满」
        if (signUpEnd != null && now.before(signUpEnd)) {
            if (isSignUpFull(activity)) {
                return SIGN_UP_FULL;
            }
            // 考级活动支持「随报随考」（报名时间=活动时间），此时不显示报名中，继续按活动状态判断
            if (!isExamSignUpWithActivity(activity, signUpStart, signUpEnd, activityStart, activityEnd)) {
                return SIGN_UP_ONGOING;
            }
        }
        // 活动时间没填（待定）：按准备中兜底，避免角标空着
        if (activityStart == null) {
            return PREPARE;
        }
        // 活动已开始：没填结束时间按进行中兜底，同样是为了角标不空
        if (!now.before(activityStart)) {
            if (activityEnd == null || now.before(activityEnd)) {
                return ACTIVITY_ONGOING;
            }
            return ACTIVITY_END;
        }
        // 报名已结束、活动还没开始
        return PREPARE;
    }

    /**
     * 报名是否已满：报名上限大于 0 且已报名人数达到上限。
     * 上限为空或 0 表示不限名额，不算满。
     */
    private static boolean isSignUpFull(XhyActivity activity) {
        Integer limit = activity.getRegistrationNum();
        Integer already = activity.getRegistrationAlready();
        return limit != null && limit > 0 && already != null && already >= limit;
    }

    /**
     * 考级活动（activityType=2）随报随考：报名起止与活动起止完全相同时不展示「报名中」。
     * 与小程序 getActivityStatus 的考级特殊分支保持一致。
     */
    private static boolean isExamSignUpWithActivity(XhyActivity activity, Date signUpStart, Date signUpEnd,
                                                    Date activityStart, Date activityEnd) {
        return Integer.valueOf(2).equals(activity.getActivityType())
                && Objects.equals(signUpStart, activityStart)
                && Objects.equals(signUpEnd, activityEnd);
    }
}
