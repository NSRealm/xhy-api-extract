package com.shy.open.thirdPlatform.entity;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import java.time.LocalDate;
import java.util.Date;

/**
 * @author lxl
 * @Description
 * @createTime 2024年07月22日 11:44:00
 */
public class UserBaseInfo {
    private Long id;
    private String ownAvatar;
    private String username;
    private String jobName;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private String companyName;
    private String companyJob;
    private String gender;
    private LocalDate birthday;
    private String nation;
    private String education;
    private String politicGroup;
    @Desensitization(DesensitizationTypeEnum.ID_CARD)
    private String idCard;
    private String socialDuty;
    @Desensitization(DesensitizationTypeEnum.EMAIL)
    private String email;

    public UserBaseInfo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getGender() {
        return this.gender;
    }

    public LocalDate getBirthday() {
        return this.birthday;
    }

    public String getNation() {
        return this.nation;
    }

    public String getEducation() {
        return this.education;
    }

    public String getPoliticGroup() {
        return this.politicGroup;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public String getEmail() {
        return this.email;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setBirthday(final LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setNation(final String nation) {
        this.nation = nation;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserBaseInfo)) return false;
        final UserBaseInfo other = (UserBaseInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$nation = this.getNation();
        final Object other$nation = other.getNation();
        if (this$nation == null ? other$nation != null : !this$nation.equals(other$nation)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserBaseInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $nation = this.getNation();
        result = result * PRIME + ($nation == null ? 43 : $nation.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserBaseInfo(id=" + this.getId() + ", ownAvatar=" + this.getOwnAvatar() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", birthday=" + this.getBirthday() + ", nation=" + this.getNation() + ", education=" + this.getEducation() + ", politicGroup=" + this.getPoliticGroup() + ", idCard=" + this.getIdCard() + ", socialDuty=" + this.getSocialDuty() + ", email=" + this.getEmail() + ")";
    }
}
