package com.shy.db.entity;

import com.shy.common.itfc.TaskCommitSupport;
import com.shy.common.itfc.DisposeJobName;
import org.hibernate.validator.constraints.Range;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_vote_user`")
public class ZpVoteUser implements Serializable, DisposeJobName, TaskCommitSupport {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull(message = "协会ID不能为空")
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 表决ID
     */
    @NotNull(message = "表决ID不能为空")
    @Column(name = "`vote_id`")
    private Long voteId;
    /**
     * 表决人
     */
    @NotNull(message = "表决人不能为空")
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 表决人会员信息
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 表决人任职信息
     */
    @Column(name = "`offer_id`")
    private Long offerId;
    /**
     * 表决：1 通过 2  反对 3 弃权
     */
    @NotNull(message = "表决状态不能为空")
    @Range(min = 1, max = 3, message = "表决状态无效,请检查提交参数!")
    @Column(name = "`vote_status`")
    private Integer voteStatus;
    /**
     * 表决结果确认：0 未确认 1 已确认
     */
    @Column(name = "`deal_result`")
    private Integer dealResult;
    /**
     * 表决备注
     */
    @Column(name = "`vote_note`")
    private String voteNote;
    @Column(name = "sign_pic")
    private String signPic;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String title;
    @Transient
    private String username;
    @Transient
    private String mobile;
    @Transient
    private String companyName;
    @Transient
    private String jobName;
    @Transient
    private Long executorId;
    @Transient
    private String memberName;
    private static final long serialVersionUID = 1L;

    public ZpVoteUser() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 表决ID
     */
    public Long getVoteId() {
        return this.voteId;
    }

    /**
     * 表决人
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 表决人会员信息
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 表决人任职信息
     */
    public Long getOfferId() {
        return this.offerId;
    }

    /**
     * 表决：1 通过 2  反对 3 弃权
     */
    public Integer getVoteStatus() {
        return this.voteStatus;
    }

    /**
     * 表决结果确认：0 未确认 1 已确认
     */
    public Integer getDealResult() {
        return this.dealResult;
    }

    /**
     * 表决备注
     */
    public String getVoteNote() {
        return this.voteNote;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getTitle() {
        return this.title;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Long getExecutorId() {
        return this.executorId;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 表决ID
     */
    public void setVoteId(final Long voteId) {
        this.voteId = voteId;
    }

    /**
     * 表决人
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 表决人会员信息
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 表决人任职信息
     */
    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    /**
     * 表决：1 通过 2  反对 3 弃权
     */
    public void setVoteStatus(final Integer voteStatus) {
        this.voteStatus = voteStatus;
    }

    /**
     * 表决结果确认：0 未确认 1 已确认
     */
    public void setDealResult(final Integer dealResult) {
        this.dealResult = dealResult;
    }

    /**
     * 表决备注
     */
    public void setVoteNote(final String voteNote) {
        this.voteNote = voteNote;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpVoteUser)) return false;
        final ZpVoteUser other = (ZpVoteUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$voteId = this.getVoteId();
        final Object other$voteId = other.getVoteId();
        if (this$voteId == null ? other$voteId != null : !this$voteId.equals(other$voteId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$voteStatus = this.getVoteStatus();
        final Object other$voteStatus = other.getVoteStatus();
        if (this$voteStatus == null ? other$voteStatus != null : !this$voteStatus.equals(other$voteStatus)) return false;
        final Object this$dealResult = this.getDealResult();
        final Object other$dealResult = other.getDealResult();
        if (this$dealResult == null ? other$dealResult != null : !this$dealResult.equals(other$dealResult)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$voteNote = this.getVoteNote();
        final Object other$voteNote = other.getVoteNote();
        if (this$voteNote == null ? other$voteNote != null : !this$voteNote.equals(other$voteNote)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpVoteUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $voteId = this.getVoteId();
        result = result * PRIME + ($voteId == null ? 43 : $voteId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $voteStatus = this.getVoteStatus();
        result = result * PRIME + ($voteStatus == null ? 43 : $voteStatus.hashCode());
        final Object $dealResult = this.getDealResult();
        result = result * PRIME + ($dealResult == null ? 43 : $dealResult.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $voteNote = this.getVoteNote();
        result = result * PRIME + ($voteNote == null ? 43 : $voteNote.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpVoteUser(id=" + this.getId() + ", shId=" + this.getShId() + ", voteId=" + this.getVoteId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", voteStatus=" + this.getVoteStatus() + ", dealResult=" + this.getDealResult() + ", voteNote=" + this.getVoteNote() + ", signPic=" + this.getSignPic() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", title=" + this.getTitle() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", executorId=" + this.getExecutorId() + ", memberName=" + this.getMemberName() + ")";
    }
}
