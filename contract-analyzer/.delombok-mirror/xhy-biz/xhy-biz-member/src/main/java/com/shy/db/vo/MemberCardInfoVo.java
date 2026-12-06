package com.shy.db.vo;

import com.shy.common.vo.MemberListItem;
import java.util.Date;
import java.util.List;

public class MemberCardInfoVo {
    private Long userId;
    /**
     * 职务
     */
    private String jobName;
    /**
     * 在任任职信息（含 offerId、offerInfo）
     */
    private List<MemberListItem> offerInfos;
    /**
     * 会员缴费至
     */
    private Date payedTo;
    /**
     * 会员是否欠费
     */
    private Boolean memberArrears;
    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    private Integer memberType;
    private Integer branchId;
    private String branchName;
    private String memberNo;
    private Date joinTime;
    private Date expireTime;
    private String regionCode;
    private String regionCodeShow;
    /**
     * 入会申请id；为空表示会员不是由入会申请审核产生
     */
    private Long memberApplyId;
    /**
     * 入会申请的渠道来源用户id
     */
    private Long shareUser;
    /**
     * 入会申请的渠道来源用户名
     */
    private String shareUsername;

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 在任任职信息（含 offerId、offerInfo）
     */
    public void setOfferInfos(final List<MemberListItem> offerInfos) {
        this.offerInfos = offerInfos;
    }

    /**
     * 会员缴费至
     */
    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    /**
     * 会员是否欠费
     */
    public void setMemberArrears(final Boolean memberArrears) {
        this.memberArrears = memberArrears;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    public void setRegionCodeShow(final String regionCodeShow) {
        this.regionCodeShow = regionCodeShow;
    }

    /**
     * 入会申请id；为空表示会员不是由入会申请审核产生
     */
    public void setMemberApplyId(final Long memberApplyId) {
        this.memberApplyId = memberApplyId;
    }

    /**
     * 入会申请的渠道来源用户id
     */
    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    /**
     * 入会申请的渠道来源用户名
     */
    public void setShareUsername(final String shareUsername) {
        this.shareUsername = shareUsername;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 在任任职信息（含 offerId、offerInfo）
     */
    public List<MemberListItem> getOfferInfos() {
        return this.offerInfos;
    }

    /**
     * 会员缴费至
     */
    public Date getPayedTo() {
        return this.payedTo;
    }

    /**
     * 会员是否欠费
     */
    public Boolean getMemberArrears() {
        return this.memberArrears;
    }

    /**
     * 会员类型 1个人会员 2企业会员 3团体会员
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getRegionCode() {
        return this.regionCode;
    }

    public String getRegionCodeShow() {
        return this.regionCodeShow;
    }

    /**
     * 入会申请id；为空表示会员不是由入会申请审核产生
     */
    public Long getMemberApplyId() {
        return this.memberApplyId;
    }

    /**
     * 入会申请的渠道来源用户id
     */
    public Long getShareUser() {
        return this.shareUser;
    }

    /**
     * 入会申请的渠道来源用户名
     */
    public String getShareUsername() {
        return this.shareUsername;
    }
}
