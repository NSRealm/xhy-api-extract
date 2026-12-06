package com.shy.db.vo;

import com.shy.common.process.ProcessUserBo;
import com.shy.common.vo.MemberListItem;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 单位员工vo类
 * @createTime 2023年12月28日 15:02:00
 */
public class StaffVo {
    private Long userId;
    private Long memberId;
    private String memberNo;
    private Long applyId;
    private String memberIds;
    private Long companyId;
    private String companyName;
    private String companyJob;
    private String jobName;
    private Integer userType;
    private Integer memberType;
    private String username;
    private String mobile;
    private String email;
    private String politicGroup;
    private Date createTime;
    private Date joinTime;
    private Date payedTo;
    private String payedTos;
    private Boolean authStatus;
    private String note;
    private BigDecimal membershipFee;
    private String membershipFees;
    private Long processId;
    private ProcessUserBo processUserBo;
    private Integer payStatus;
    private List<MemberListItem> offers;

    public StaffVo() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public Long getApplyId() {
        return this.applyId;
    }

    public String getMemberIds() {
        return this.memberIds;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPoliticGroup() {
        return this.politicGroup;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public String getPayedTos() {
        return this.payedTos;
    }

    public Boolean getAuthStatus() {
        return this.authStatus;
    }

    public String getNote() {
        return this.note;
    }

    public BigDecimal getMembershipFee() {
        return this.membershipFee;
    }

    public String getMembershipFees() {
        return this.membershipFees;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public List<MemberListItem> getOffers() {
        return this.offers;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    public void setMemberIds(final String memberIds) {
        this.memberIds = memberIds;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setPayedTos(final String payedTos) {
        this.payedTos = payedTos;
    }

    public void setAuthStatus(final Boolean authStatus) {
        this.authStatus = authStatus;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setMembershipFee(final BigDecimal membershipFee) {
        this.membershipFee = membershipFee;
    }

    public void setMembershipFees(final String membershipFees) {
        this.membershipFees = membershipFees;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setOffers(final List<MemberListItem> offers) {
        this.offers = offers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StaffVo)) return false;
        final StaffVo other = (StaffVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$authStatus = this.getAuthStatus();
        final Object other$authStatus = other.getAuthStatus();
        if (this$authStatus == null ? other$authStatus != null : !this$authStatus.equals(other$authStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$memberIds = this.getMemberIds();
        final Object other$memberIds = other.getMemberIds();
        if (this$memberIds == null ? other$memberIds != null : !this$memberIds.equals(other$memberIds)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$payedTos = this.getPayedTos();
        final Object other$payedTos = other.getPayedTos();
        if (this$payedTos == null ? other$payedTos != null : !this$payedTos.equals(other$payedTos)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$membershipFee = this.getMembershipFee();
        final Object other$membershipFee = other.getMembershipFee();
        if (this$membershipFee == null ? other$membershipFee != null : !this$membershipFee.equals(other$membershipFee)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$offers = this.getOffers();
        final Object other$offers = other.getOffers();
        if (this$offers == null ? other$offers != null : !this$offers.equals(other$offers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StaffVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $authStatus = this.getAuthStatus();
        result = result * PRIME + ($authStatus == null ? 43 : $authStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $memberIds = this.getMemberIds();
        result = result * PRIME + ($memberIds == null ? 43 : $memberIds.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $payedTos = this.getPayedTos();
        result = result * PRIME + ($payedTos == null ? 43 : $payedTos.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $membershipFee = this.getMembershipFee();
        result = result * PRIME + ($membershipFee == null ? 43 : $membershipFee.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $offers = this.getOffers();
        result = result * PRIME + ($offers == null ? 43 : $offers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StaffVo(userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", memberNo=" + this.getMemberNo() + ", applyId=" + this.getApplyId() + ", memberIds=" + this.getMemberIds() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ", userType=" + this.getUserType() + ", memberType=" + this.getMemberType() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", email=" + this.getEmail() + ", politicGroup=" + this.getPoliticGroup() + ", createTime=" + this.getCreateTime() + ", joinTime=" + this.getJoinTime() + ", payedTo=" + this.getPayedTo() + ", payedTos=" + this.getPayedTos() + ", authStatus=" + this.getAuthStatus() + ", note=" + this.getNote() + ", membershipFee=" + this.getMembershipFee() + ", membershipFees=" + this.getMembershipFees() + ", processId=" + this.getProcessId() + ", processUserBo=" + this.getProcessUserBo() + ", payStatus=" + this.getPayStatus() + ", offers=" + this.getOffers() + ")";
    }
}
