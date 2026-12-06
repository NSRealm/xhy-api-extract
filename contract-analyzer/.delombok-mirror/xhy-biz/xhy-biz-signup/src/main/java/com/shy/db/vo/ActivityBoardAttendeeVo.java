package com.shy.db.vo;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 活动看板 - 参会人员
 * <p>统计 {@code xhy_sign_up_user} 已报名、签到、签退及会员占比</p>
 *
 * @author xhy
 */
public class ActivityBoardAttendeeVo implements Serializable {
    /**
     * 已报名数
     */
    private Integer signedUpCount = 0;
    /**
     * 已签到数：报名成功（含现场成功）且曾签到（{@code check_status in (1,2)}，含已签退），与参会列表「签到状态=已签到」筛选一致
     */
    private Integer checkedInCount = 0;
    /**
     * 已签退数：报名成功（含现场成功）且 {@code check_status = 2}
     */
    private Integer checkedOutCount = 0;
    /**
     * 未签到：报名成功（含现场成功）且 {@code check_status = 0}，与参会列表「签到状态=未签到」筛选一致（不含 NULL 等非 0）
     */
    private Integer notSignedInCount = 0;
    /**
     * 报名会员分布（会员 / 非会员）
     */
    private List<BoardItemVo> memberList = Collections.emptyList();
    private static final long serialVersionUID = 1L;

    public ActivityBoardAttendeeVo() {
    }

    /**
     * 已报名数
     */
    public Integer getSignedUpCount() {
        return this.signedUpCount;
    }

    /**
     * 已签到数：报名成功（含现场成功）且曾签到（{@code check_status in (1,2)}，含已签退），与参会列表「签到状态=已签到」筛选一致
     */
    public Integer getCheckedInCount() {
        return this.checkedInCount;
    }

    /**
     * 已签退数：报名成功（含现场成功）且 {@code check_status = 2}
     */
    public Integer getCheckedOutCount() {
        return this.checkedOutCount;
    }

    /**
     * 未签到：报名成功（含现场成功）且 {@code check_status = 0}，与参会列表「签到状态=未签到」筛选一致（不含 NULL 等非 0）
     */
    public Integer getNotSignedInCount() {
        return this.notSignedInCount;
    }

    /**
     * 报名会员分布（会员 / 非会员）
     */
    public List<BoardItemVo> getMemberList() {
        return this.memberList;
    }

    /**
     * 已报名数
     */
    public void setSignedUpCount(final Integer signedUpCount) {
        this.signedUpCount = signedUpCount;
    }

    /**
     * 已签到数：报名成功（含现场成功）且曾签到（{@code check_status in (1,2)}，含已签退），与参会列表「签到状态=已签到」筛选一致
     */
    public void setCheckedInCount(final Integer checkedInCount) {
        this.checkedInCount = checkedInCount;
    }

    /**
     * 已签退数：报名成功（含现场成功）且 {@code check_status = 2}
     */
    public void setCheckedOutCount(final Integer checkedOutCount) {
        this.checkedOutCount = checkedOutCount;
    }

    /**
     * 未签到：报名成功（含现场成功）且 {@code check_status = 0}，与参会列表「签到状态=未签到」筛选一致（不含 NULL 等非 0）
     */
    public void setNotSignedInCount(final Integer notSignedInCount) {
        this.notSignedInCount = notSignedInCount;
    }

    /**
     * 报名会员分布（会员 / 非会员）
     */
    public void setMemberList(final List<BoardItemVo> memberList) {
        this.memberList = memberList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBoardAttendeeVo)) return false;
        final ActivityBoardAttendeeVo other = (ActivityBoardAttendeeVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signedUpCount = this.getSignedUpCount();
        final Object other$signedUpCount = other.getSignedUpCount();
        if (this$signedUpCount == null ? other$signedUpCount != null : !this$signedUpCount.equals(other$signedUpCount)) return false;
        final Object this$checkedInCount = this.getCheckedInCount();
        final Object other$checkedInCount = other.getCheckedInCount();
        if (this$checkedInCount == null ? other$checkedInCount != null : !this$checkedInCount.equals(other$checkedInCount)) return false;
        final Object this$checkedOutCount = this.getCheckedOutCount();
        final Object other$checkedOutCount = other.getCheckedOutCount();
        if (this$checkedOutCount == null ? other$checkedOutCount != null : !this$checkedOutCount.equals(other$checkedOutCount)) return false;
        final Object this$notSignedInCount = this.getNotSignedInCount();
        final Object other$notSignedInCount = other.getNotSignedInCount();
        if (this$notSignedInCount == null ? other$notSignedInCount != null : !this$notSignedInCount.equals(other$notSignedInCount)) return false;
        final Object this$memberList = this.getMemberList();
        final Object other$memberList = other.getMemberList();
        if (this$memberList == null ? other$memberList != null : !this$memberList.equals(other$memberList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBoardAttendeeVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signedUpCount = this.getSignedUpCount();
        result = result * PRIME + ($signedUpCount == null ? 43 : $signedUpCount.hashCode());
        final Object $checkedInCount = this.getCheckedInCount();
        result = result * PRIME + ($checkedInCount == null ? 43 : $checkedInCount.hashCode());
        final Object $checkedOutCount = this.getCheckedOutCount();
        result = result * PRIME + ($checkedOutCount == null ? 43 : $checkedOutCount.hashCode());
        final Object $notSignedInCount = this.getNotSignedInCount();
        result = result * PRIME + ($notSignedInCount == null ? 43 : $notSignedInCount.hashCode());
        final Object $memberList = this.getMemberList();
        result = result * PRIME + ($memberList == null ? 43 : $memberList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBoardAttendeeVo(signedUpCount=" + this.getSignedUpCount() + ", checkedInCount=" + this.getCheckedInCount() + ", checkedOutCount=" + this.getCheckedOutCount() + ", notSignedInCount=" + this.getNotSignedInCount() + ", memberList=" + this.getMemberList() + ")";
    }
}
