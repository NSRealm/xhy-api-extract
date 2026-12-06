package com.shy.db.vo;

import com.shy.common.itfc.DisposeJobName;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/29
 */
public class ReceiptVO implements DisposeJobName {
    private Long memberId;
    private Long userId;
    private String jobName;
    private String username;
    private Integer userType;
    private String companyName;
    private String companyJob;
    private String mobile;
    private String reply;
    private Integer readStatus;
    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    private Integer subStatus;
    private Integer signed;
    private Integer voted;
    private Integer memberType;
    private String memberName;
    private Date createTime;

    public String getSendStatus() {
        if (subStatus == null) {
            return "未知";
        }
        switch (subStatus) {
        case 1: 
        case 2: 
            return "已发送(微信)";
        case 3: 
            return "已发送(短信)";
        case 4: 
            return "已发送(邮件)";
        default: 
            return "发送失败";
        }
    }

    public ReceiptVO() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getUsername() {
        return this.username;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getReply() {
        return this.reply;
    }

    public Integer getReadStatus() {
        return this.readStatus;
    }

    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    public Integer getSubStatus() {
        return this.subStatus;
    }

    public Integer getSigned() {
        return this.signed;
    }

    public Integer getVoted() {
        return this.voted;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setReply(final String reply) {
        this.reply = reply;
    }

    public void setReadStatus(final Integer readStatus) {
        this.readStatus = readStatus;
    }

    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    public void setSubStatus(final Integer subStatus) {
        this.subStatus = subStatus;
    }

    public void setSigned(final Integer signed) {
        this.signed = signed;
    }

    public void setVoted(final Integer voted) {
        this.voted = voted;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ReceiptVO)) return false;
        final ReceiptVO other = (ReceiptVO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$readStatus = this.getReadStatus();
        final Object other$readStatus = other.getReadStatus();
        if (this$readStatus == null ? other$readStatus != null : !this$readStatus.equals(other$readStatus)) return false;
        final Object this$subStatus = this.getSubStatus();
        final Object other$subStatus = other.getSubStatus();
        if (this$subStatus == null ? other$subStatus != null : !this$subStatus.equals(other$subStatus)) return false;
        final Object this$signed = this.getSigned();
        final Object other$signed = other.getSigned();
        if (this$signed == null ? other$signed != null : !this$signed.equals(other$signed)) return false;
        final Object this$voted = this.getVoted();
        final Object other$voted = other.getVoted();
        if (this$voted == null ? other$voted != null : !this$voted.equals(other$voted)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$reply = this.getReply();
        final Object other$reply = other.getReply();
        if (this$reply == null ? other$reply != null : !this$reply.equals(other$reply)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ReceiptVO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $readStatus = this.getReadStatus();
        result = result * PRIME + ($readStatus == null ? 43 : $readStatus.hashCode());
        final Object $subStatus = this.getSubStatus();
        result = result * PRIME + ($subStatus == null ? 43 : $subStatus.hashCode());
        final Object $signed = this.getSigned();
        result = result * PRIME + ($signed == null ? 43 : $signed.hashCode());
        final Object $voted = this.getVoted();
        result = result * PRIME + ($voted == null ? 43 : $voted.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $reply = this.getReply();
        result = result * PRIME + ($reply == null ? 43 : $reply.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ReceiptVO(memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", jobName=" + this.getJobName() + ", username=" + this.getUsername() + ", userType=" + this.getUserType() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", reply=" + this.getReply() + ", readStatus=" + this.getReadStatus() + ", subStatus=" + this.getSubStatus() + ", signed=" + this.getSigned() + ", voted=" + this.getVoted() + ", memberType=" + this.getMemberType() + ", memberName=" + this.getMemberName() + ", createTime=" + this.getCreateTime() + ")";
    }
}
