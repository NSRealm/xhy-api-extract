package com.shy.db.vo;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 活动看板 - 报名请求
 * <p>返回报名意向、待审核、成功、取消、待支付等计数（请求条数），成功/已取消人数，
 * 以及渠道来源、报名方式两个饼图数据</p>
 *
 * @author xhy
 */
public class ActivityBoardSignUpVo implements Serializable {
    /**
     * 是否开启缴费（供前端判断是否展示"报名缴费" tab）
     */
    private Boolean hasPay = Boolean.FALSE;
    /**
     * 原始请求数：含所有报名请求（包含未完成缴费的放弃请求）
     */
    private Integer originalCount = 0;
    /**
     * 放弃报名数（意向）：与浏览列表 excludeSignedUp 一致——
     * zp_article_interactive 中 type=活动、views&gt;0、user_id&gt;0 的去重用户，
     * 且该活动下无报名请求（经 xhy_sign_up_info.subject_id 关联）
     */
    private Integer abandonCount = 0;
    /**
     * 待审核数
     */
    private Integer auditingCount = 0;
    /**
     * 报名成功数（报名请求条数）
     */
    private Integer successCount = 0;
    /**
     * 报名成功人数：与参会者列表「报名成功」/看板应到一致（{@code registration_status in (1,6)}）
     */
    private Integer successUserCount = 0;
    /**
     * 报名取消数（报名请求条数）
     */
    private Integer cancelCount = 0;
    /**
     * 报名取消人数：与参会者列表「报名状态=报名取消」一致（{@code registration_status=0}），
     * 含多人报名中的部分取消人员；见 {@link com.shy.db.dao.XhySignUpRequestMapper#countBoardSignUpCancelUserCount}
     */
    private Integer cancelUserCount = 0;
    /**
     * 待支付数：已提交报名、费用大于 0，且订单处于待支付或对公待审核（与报名审核列表 auditStatus=-3 口径一致）
     */
    private Integer pendingPayCount = 0;
    /**
     * 渠道来源分布（按报名人计数；分销码取分销单位名，其次分享人，无渠道为「直接报名」）
     */
    private List<BoardItemVo> sourceList = Collections.emptyList();
    /**
     * 报名方式分布（按报名人计数：自报名 / 他人代报名 / 秘书处代报名 / 赠票报名；判据 xhy_sign_up_user.registration_id）
     */
    private List<BoardItemVo> signUpWayList = Collections.emptyList();
    private static final long serialVersionUID = 1L;

    public ActivityBoardSignUpVo() {
    }

    /**
     * 是否开启缴费（供前端判断是否展示"报名缴费" tab）
     */
    public Boolean getHasPay() {
        return this.hasPay;
    }

    /**
     * 原始请求数：含所有报名请求（包含未完成缴费的放弃请求）
     */
    public Integer getOriginalCount() {
        return this.originalCount;
    }

    /**
     * 放弃报名数（意向）：与浏览列表 excludeSignedUp 一致——
     * zp_article_interactive 中 type=活动、views&gt;0、user_id&gt;0 的去重用户，
     * 且该活动下无报名请求（经 xhy_sign_up_info.subject_id 关联）
     */
    public Integer getAbandonCount() {
        return this.abandonCount;
    }

    /**
     * 待审核数
     */
    public Integer getAuditingCount() {
        return this.auditingCount;
    }

    /**
     * 报名成功数（报名请求条数）
     */
    public Integer getSuccessCount() {
        return this.successCount;
    }

    /**
     * 报名成功人数：与参会者列表「报名成功」/看板应到一致（{@code registration_status in (1,6)}）
     */
    public Integer getSuccessUserCount() {
        return this.successUserCount;
    }

    /**
     * 报名取消数（报名请求条数）
     */
    public Integer getCancelCount() {
        return this.cancelCount;
    }

    /**
     * 报名取消人数：与参会者列表「报名状态=报名取消」一致（{@code registration_status=0}），
     * 含多人报名中的部分取消人员；见 {@link com.shy.db.dao.XhySignUpRequestMapper#countBoardSignUpCancelUserCount}
     */
    public Integer getCancelUserCount() {
        return this.cancelUserCount;
    }

    /**
     * 待支付数：已提交报名、费用大于 0，且订单处于待支付或对公待审核（与报名审核列表 auditStatus=-3 口径一致）
     */
    public Integer getPendingPayCount() {
        return this.pendingPayCount;
    }

    /**
     * 渠道来源分布（按报名人计数；分销码取分销单位名，其次分享人，无渠道为「直接报名」）
     */
    public List<BoardItemVo> getSourceList() {
        return this.sourceList;
    }

    /**
     * 报名方式分布（按报名人计数：自报名 / 他人代报名 / 秘书处代报名 / 赠票报名；判据 xhy_sign_up_user.registration_id）
     */
    public List<BoardItemVo> getSignUpWayList() {
        return this.signUpWayList;
    }

    /**
     * 是否开启缴费（供前端判断是否展示"报名缴费" tab）
     */
    public void setHasPay(final Boolean hasPay) {
        this.hasPay = hasPay;
    }

    /**
     * 原始请求数：含所有报名请求（包含未完成缴费的放弃请求）
     */
    public void setOriginalCount(final Integer originalCount) {
        this.originalCount = originalCount;
    }

    /**
     * 放弃报名数（意向）：与浏览列表 excludeSignedUp 一致——
     * zp_article_interactive 中 type=活动、views&gt;0、user_id&gt;0 的去重用户，
     * 且该活动下无报名请求（经 xhy_sign_up_info.subject_id 关联）
     */
    public void setAbandonCount(final Integer abandonCount) {
        this.abandonCount = abandonCount;
    }

    /**
     * 待审核数
     */
    public void setAuditingCount(final Integer auditingCount) {
        this.auditingCount = auditingCount;
    }

    /**
     * 报名成功数（报名请求条数）
     */
    public void setSuccessCount(final Integer successCount) {
        this.successCount = successCount;
    }

    /**
     * 报名成功人数：与参会者列表「报名成功」/看板应到一致（{@code registration_status in (1,6)}）
     */
    public void setSuccessUserCount(final Integer successUserCount) {
        this.successUserCount = successUserCount;
    }

    /**
     * 报名取消数（报名请求条数）
     */
    public void setCancelCount(final Integer cancelCount) {
        this.cancelCount = cancelCount;
    }

    /**
     * 报名取消人数：与参会者列表「报名状态=报名取消」一致（{@code registration_status=0}），
     * 含多人报名中的部分取消人员；见 {@link com.shy.db.dao.XhySignUpRequestMapper#countBoardSignUpCancelUserCount}
     */
    public void setCancelUserCount(final Integer cancelUserCount) {
        this.cancelUserCount = cancelUserCount;
    }

    /**
     * 待支付数：已提交报名、费用大于 0，且订单处于待支付或对公待审核（与报名审核列表 auditStatus=-3 口径一致）
     */
    public void setPendingPayCount(final Integer pendingPayCount) {
        this.pendingPayCount = pendingPayCount;
    }

    /**
     * 渠道来源分布（按报名人计数；分销码取分销单位名，其次分享人，无渠道为「直接报名」）
     */
    public void setSourceList(final List<BoardItemVo> sourceList) {
        this.sourceList = sourceList;
    }

    /**
     * 报名方式分布（按报名人计数：自报名 / 他人代报名 / 秘书处代报名 / 赠票报名；判据 xhy_sign_up_user.registration_id）
     */
    public void setSignUpWayList(final List<BoardItemVo> signUpWayList) {
        this.signUpWayList = signUpWayList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBoardSignUpVo)) return false;
        final ActivityBoardSignUpVo other = (ActivityBoardSignUpVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasPay = this.getHasPay();
        final Object other$hasPay = other.getHasPay();
        if (this$hasPay == null ? other$hasPay != null : !this$hasPay.equals(other$hasPay)) return false;
        final Object this$originalCount = this.getOriginalCount();
        final Object other$originalCount = other.getOriginalCount();
        if (this$originalCount == null ? other$originalCount != null : !this$originalCount.equals(other$originalCount)) return false;
        final Object this$abandonCount = this.getAbandonCount();
        final Object other$abandonCount = other.getAbandonCount();
        if (this$abandonCount == null ? other$abandonCount != null : !this$abandonCount.equals(other$abandonCount)) return false;
        final Object this$auditingCount = this.getAuditingCount();
        final Object other$auditingCount = other.getAuditingCount();
        if (this$auditingCount == null ? other$auditingCount != null : !this$auditingCount.equals(other$auditingCount)) return false;
        final Object this$successCount = this.getSuccessCount();
        final Object other$successCount = other.getSuccessCount();
        if (this$successCount == null ? other$successCount != null : !this$successCount.equals(other$successCount)) return false;
        final Object this$successUserCount = this.getSuccessUserCount();
        final Object other$successUserCount = other.getSuccessUserCount();
        if (this$successUserCount == null ? other$successUserCount != null : !this$successUserCount.equals(other$successUserCount)) return false;
        final Object this$cancelCount = this.getCancelCount();
        final Object other$cancelCount = other.getCancelCount();
        if (this$cancelCount == null ? other$cancelCount != null : !this$cancelCount.equals(other$cancelCount)) return false;
        final Object this$cancelUserCount = this.getCancelUserCount();
        final Object other$cancelUserCount = other.getCancelUserCount();
        if (this$cancelUserCount == null ? other$cancelUserCount != null : !this$cancelUserCount.equals(other$cancelUserCount)) return false;
        final Object this$pendingPayCount = this.getPendingPayCount();
        final Object other$pendingPayCount = other.getPendingPayCount();
        if (this$pendingPayCount == null ? other$pendingPayCount != null : !this$pendingPayCount.equals(other$pendingPayCount)) return false;
        final Object this$sourceList = this.getSourceList();
        final Object other$sourceList = other.getSourceList();
        if (this$sourceList == null ? other$sourceList != null : !this$sourceList.equals(other$sourceList)) return false;
        final Object this$signUpWayList = this.getSignUpWayList();
        final Object other$signUpWayList = other.getSignUpWayList();
        if (this$signUpWayList == null ? other$signUpWayList != null : !this$signUpWayList.equals(other$signUpWayList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBoardSignUpVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasPay = this.getHasPay();
        result = result * PRIME + ($hasPay == null ? 43 : $hasPay.hashCode());
        final Object $originalCount = this.getOriginalCount();
        result = result * PRIME + ($originalCount == null ? 43 : $originalCount.hashCode());
        final Object $abandonCount = this.getAbandonCount();
        result = result * PRIME + ($abandonCount == null ? 43 : $abandonCount.hashCode());
        final Object $auditingCount = this.getAuditingCount();
        result = result * PRIME + ($auditingCount == null ? 43 : $auditingCount.hashCode());
        final Object $successCount = this.getSuccessCount();
        result = result * PRIME + ($successCount == null ? 43 : $successCount.hashCode());
        final Object $successUserCount = this.getSuccessUserCount();
        result = result * PRIME + ($successUserCount == null ? 43 : $successUserCount.hashCode());
        final Object $cancelCount = this.getCancelCount();
        result = result * PRIME + ($cancelCount == null ? 43 : $cancelCount.hashCode());
        final Object $cancelUserCount = this.getCancelUserCount();
        result = result * PRIME + ($cancelUserCount == null ? 43 : $cancelUserCount.hashCode());
        final Object $pendingPayCount = this.getPendingPayCount();
        result = result * PRIME + ($pendingPayCount == null ? 43 : $pendingPayCount.hashCode());
        final Object $sourceList = this.getSourceList();
        result = result * PRIME + ($sourceList == null ? 43 : $sourceList.hashCode());
        final Object $signUpWayList = this.getSignUpWayList();
        result = result * PRIME + ($signUpWayList == null ? 43 : $signUpWayList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBoardSignUpVo(hasPay=" + this.getHasPay() + ", originalCount=" + this.getOriginalCount() + ", abandonCount=" + this.getAbandonCount() + ", auditingCount=" + this.getAuditingCount() + ", successCount=" + this.getSuccessCount() + ", successUserCount=" + this.getSuccessUserCount() + ", cancelCount=" + this.getCancelCount() + ", cancelUserCount=" + this.getCancelUserCount() + ", pendingPayCount=" + this.getPendingPayCount() + ", sourceList=" + this.getSourceList() + ", signUpWayList=" + this.getSignUpWayList() + ")";
    }
}
