package com.shy.db.vo;

import com.shy.common.dto.UserIdentityDto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 学员列表行。
 */
public class TrainingStudentListVo {
    private Long userId;
    private String username;
    private String ownAvatar;
    private List<UserIdentityDto> identityList = new ArrayList<>();
    private String mobile;
    private String idCard;
    private String companyName;
    private String companyJob;
    private BigDecimal classHours;
    private Date lastStudyTime;

    public TrainingStudentListVo() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public List<UserIdentityDto> getIdentityList() {
        return this.identityList;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public Date getLastStudyTime() {
        return this.lastStudyTime;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setIdentityList(final List<UserIdentityDto> identityList) {
        this.identityList = identityList;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    public void setLastStudyTime(final Date lastStudyTime) {
        this.lastStudyTime = lastStudyTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingStudentListVo)) return false;
        final TrainingStudentListVo other = (TrainingStudentListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$identityList = this.getIdentityList();
        final Object other$identityList = other.getIdentityList();
        if (this$identityList == null ? other$identityList != null : !this$identityList.equals(other$identityList)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$lastStudyTime = this.getLastStudyTime();
        final Object other$lastStudyTime = other.getLastStudyTime();
        if (this$lastStudyTime == null ? other$lastStudyTime != null : !this$lastStudyTime.equals(other$lastStudyTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingStudentListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $identityList = this.getIdentityList();
        result = result * PRIME + ($identityList == null ? 43 : $identityList.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $lastStudyTime = this.getLastStudyTime();
        result = result * PRIME + ($lastStudyTime == null ? 43 : $lastStudyTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingStudentListVo(userId=" + this.getUserId() + ", username=" + this.getUsername() + ", ownAvatar=" + this.getOwnAvatar() + ", identityList=" + this.getIdentityList() + ", mobile=" + this.getMobile() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", classHours=" + this.getClassHours() + ", lastStudyTime=" + this.getLastStudyTime() + ")";
    }
}
