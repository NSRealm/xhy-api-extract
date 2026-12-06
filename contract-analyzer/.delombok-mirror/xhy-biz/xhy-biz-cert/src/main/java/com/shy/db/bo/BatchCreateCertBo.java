package com.shy.db.bo;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.GenderEnum;
import com.shy.db.entity.ZpMemberCert;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class BatchCreateCertBo {
    private CompanyLite company;
    private UserLite user;
    private MemberLite memberInfo;
    private Long memberId;
    private Long companyId;
    private Long userId;
    private String userCompany;
    private String expertNo;
    private Long subjectId;
    private Long signUserId;
    private Long mcId;
    private Map<String, List<FormAnswerItem>> extFieldValueMap;

    public MemberLite getMemberInfo() {
        return memberInfo == null ? new MemberLite() : memberInfo;
    }

    public String getUserCompany() {
        return userCompany == null ? getUser().getCompanyName() : userCompany;
    }

    public UserLite getUser() {
        return user == null ? new UserLite() : user;
    }

    public CompanyLite getCompany() {
        return company == null ? new CompanyLite() : company;
    }

    public ZpMemberCert toMemberCert(Integer certId, String certNo, String awardSource, Date awardTime, Integer validPeriod, Boolean isOnlyOne) {
        UserLite userInfo = getUser();
        CompanyLite companyInfo = getCompany();
        MemberLite member = getMemberInfo();
        ZpMemberCert memberCert = new ZpMemberCert();
        memberCert.setCertId(certId);
        memberCert.setShId(userInfo.getShId());
        memberCert.setUserId(userId);
        memberCert.setCertNo(certNo);
        memberCert.setCompanyName(getUserCompany());
        memberCert.setUsername(userInfo.getUsername());
        memberCert.setIdCard(userInfo.getIdCard());
        memberCert.setIdPhoto(userInfo.getIdPhoto());
        memberCert.setGender(GenderEnum.getByGender(userInfo.getGender()));
        memberCert.setPositionalTitles(userInfo.getPositionalTitles());
        memberCert.setAwardTime(awardTime);
        memberCert.setMobile(userInfo.getMobile());
        memberCert.setAwardSource(awardSource);
        memberCert.setAwardStatus(0);
        if (company != null) {
            memberCert.setWorkPlace(companyInfo.getWorkPlace());
            memberCert.setCompanyName(companyInfo.getCompanyName() == null ? memberCert.getCompanyName() : companyInfo.getCompanyName());
        }
        //证书设置了默认时间 取默认时间为有效期
        if (validPeriod != null) {
            memberCert.setExpireTime(DateUtil.offset(DateUtil.beginOfDay(new Date()), DateField.DAY_OF_YEAR, validPeriod));
        }
        if (memberInfo != null) {
            //证书没有设置默认时间 取会员已缴费至时间为有效期
            if (validPeriod == null) {
                memberCert.setExpireTime(member.getPayedTo());
            }
            memberCert.setJobId(member.getJobName());
        }
        //证书是否设置不允许重复 需要走更新逻辑
        if (isOnlyOne != null && isOnlyOne && user != null) {
        }
        memberCert.setCreateTime(new Date());
        memberCert.setUpdateTime(new Date());
        memberCert.setId(getMcId());
        return memberCert;
    }

    public Long getMcId() {
        return mcId == null || mcId == 0 ? null : mcId;
    }


    public static class CompanyLite {
        private Long id;
        private String companyName;
        private String workPlace;

        public CompanyLite() {
        }

        public Long getId() {
            return this.id;
        }

        public String getCompanyName() {
            return this.companyName;
        }

        public String getWorkPlace() {
            return this.workPlace;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setCompanyName(final String companyName) {
            this.companyName = companyName;
        }

        public void setWorkPlace(final String workPlace) {
            this.workPlace = workPlace;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof BatchCreateCertBo.CompanyLite)) return false;
            final BatchCreateCertBo.CompanyLite other = (BatchCreateCertBo.CompanyLite) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$companyName = this.getCompanyName();
            final Object other$companyName = other.getCompanyName();
            if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
            final Object this$workPlace = this.getWorkPlace();
            final Object other$workPlace = other.getWorkPlace();
            if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof BatchCreateCertBo.CompanyLite;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $companyName = this.getCompanyName();
            result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
            final Object $workPlace = this.getWorkPlace();
            result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "BatchCreateCertBo.CompanyLite(id=" + this.getId() + ", companyName=" + this.getCompanyName() + ", workPlace=" + this.getWorkPlace() + ")";
        }
    }


    public static class UserLite {
        private Long id;
        private Integer shId;
        private Long companyId;
        private String username;
        private String mobile;
        private String companyName;
        private String idCard;
        private String idPhoto;
        private String gender;
        private String positionalTitles;

        public UserLite() {
        }

        public Long getId() {
            return this.id;
        }

        public Integer getShId() {
            return this.shId;
        }

        public Long getCompanyId() {
            return this.companyId;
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

        public String getIdCard() {
            return this.idCard;
        }

        public String getIdPhoto() {
            return this.idPhoto;
        }

        public String getGender() {
            return this.gender;
        }

        public String getPositionalTitles() {
            return this.positionalTitles;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setShId(final Integer shId) {
            this.shId = shId;
        }

        public void setCompanyId(final Long companyId) {
            this.companyId = companyId;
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

        public void setIdCard(final String idCard) {
            this.idCard = idCard;
        }

        public void setIdPhoto(final String idPhoto) {
            this.idPhoto = idPhoto;
        }

        public void setGender(final String gender) {
            this.gender = gender;
        }

        public void setPositionalTitles(final String positionalTitles) {
            this.positionalTitles = positionalTitles;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof BatchCreateCertBo.UserLite)) return false;
            final BatchCreateCertBo.UserLite other = (BatchCreateCertBo.UserLite) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$shId = this.getShId();
            final Object other$shId = other.getShId();
            if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
            final Object this$companyId = this.getCompanyId();
            final Object other$companyId = other.getCompanyId();
            if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
            final Object this$username = this.getUsername();
            final Object other$username = other.getUsername();
            if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
            final Object this$mobile = this.getMobile();
            final Object other$mobile = other.getMobile();
            if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
            final Object this$companyName = this.getCompanyName();
            final Object other$companyName = other.getCompanyName();
            if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
            final Object this$idCard = this.getIdCard();
            final Object other$idCard = other.getIdCard();
            if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
            final Object this$idPhoto = this.getIdPhoto();
            final Object other$idPhoto = other.getIdPhoto();
            if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
            final Object this$gender = this.getGender();
            final Object other$gender = other.getGender();
            if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
            final Object this$positionalTitles = this.getPositionalTitles();
            final Object other$positionalTitles = other.getPositionalTitles();
            if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof BatchCreateCertBo.UserLite;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $shId = this.getShId();
            result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
            final Object $companyId = this.getCompanyId();
            result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
            final Object $username = this.getUsername();
            result = result * PRIME + ($username == null ? 43 : $username.hashCode());
            final Object $mobile = this.getMobile();
            result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
            final Object $companyName = this.getCompanyName();
            result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
            final Object $idCard = this.getIdCard();
            result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
            final Object $idPhoto = this.getIdPhoto();
            result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
            final Object $gender = this.getGender();
            result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
            final Object $positionalTitles = this.getPositionalTitles();
            result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "BatchCreateCertBo.UserLite(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", idCard=" + this.getIdCard() + ", idPhoto=" + this.getIdPhoto() + ", gender=" + this.getGender() + ", positionalTitles=" + this.getPositionalTitles() + ")";
        }
    }


    public static class MemberLite {
        private Long id;
        private Integer memberType;
        private Long companyId;
        private String memberNo;
        private Date payedTo;
        private Date joinTime;
        private Date expireTime;
        private String jobName;

        public MemberLite() {
        }

        public Long getId() {
            return this.id;
        }

        public Integer getMemberType() {
            return this.memberType;
        }

        public Long getCompanyId() {
            return this.companyId;
        }

        public String getMemberNo() {
            return this.memberNo;
        }

        public Date getPayedTo() {
            return this.payedTo;
        }

        public Date getJoinTime() {
            return this.joinTime;
        }

        public Date getExpireTime() {
            return this.expireTime;
        }

        public String getJobName() {
            return this.jobName;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setMemberType(final Integer memberType) {
            this.memberType = memberType;
        }

        public void setCompanyId(final Long companyId) {
            this.companyId = companyId;
        }

        public void setMemberNo(final String memberNo) {
            this.memberNo = memberNo;
        }

        public void setPayedTo(final Date payedTo) {
            this.payedTo = payedTo;
        }

        public void setJoinTime(final Date joinTime) {
            this.joinTime = joinTime;
        }

        public void setExpireTime(final Date expireTime) {
            this.expireTime = expireTime;
        }

        public void setJobName(final String jobName) {
            this.jobName = jobName;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof BatchCreateCertBo.MemberLite)) return false;
            final BatchCreateCertBo.MemberLite other = (BatchCreateCertBo.MemberLite) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$memberType = this.getMemberType();
            final Object other$memberType = other.getMemberType();
            if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
            final Object this$companyId = this.getCompanyId();
            final Object other$companyId = other.getCompanyId();
            if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
            final Object this$memberNo = this.getMemberNo();
            final Object other$memberNo = other.getMemberNo();
            if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
            final Object this$payedTo = this.getPayedTo();
            final Object other$payedTo = other.getPayedTo();
            if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
            final Object this$joinTime = this.getJoinTime();
            final Object other$joinTime = other.getJoinTime();
            if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
            final Object this$expireTime = this.getExpireTime();
            final Object other$expireTime = other.getExpireTime();
            if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
            final Object this$jobName = this.getJobName();
            final Object other$jobName = other.getJobName();
            if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof BatchCreateCertBo.MemberLite;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $memberType = this.getMemberType();
            result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
            final Object $companyId = this.getCompanyId();
            result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
            final Object $memberNo = this.getMemberNo();
            result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
            final Object $payedTo = this.getPayedTo();
            result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
            final Object $joinTime = this.getJoinTime();
            result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
            final Object $expireTime = this.getExpireTime();
            result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
            final Object $jobName = this.getJobName();
            result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "BatchCreateCertBo.MemberLite(id=" + this.getId() + ", memberType=" + this.getMemberType() + ", companyId=" + this.getCompanyId() + ", memberNo=" + this.getMemberNo() + ", payedTo=" + this.getPayedTo() + ", joinTime=" + this.getJoinTime() + ", expireTime=" + this.getExpireTime() + ", jobName=" + this.getJobName() + ")";
        }
    }

    public BatchCreateCertBo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getExpertNo() {
        return this.expertNo;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Map<String, List<FormAnswerItem>> getExtFieldValueMap() {
        return this.extFieldValueMap;
    }

    public void setCompany(final CompanyLite company) {
        this.company = company;
    }

    public void setUser(final UserLite user) {
        this.user = user;
    }

    public void setMemberInfo(final MemberLite memberInfo) {
        this.memberInfo = memberInfo;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUserCompany(final String userCompany) {
        this.userCompany = userCompany;
    }

    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setExtFieldValueMap(final Map<String, List<FormAnswerItem>> extFieldValueMap) {
        this.extFieldValueMap = extFieldValueMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchCreateCertBo)) return false;
        final BatchCreateCertBo other = (BatchCreateCertBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$memberInfo = this.getMemberInfo();
        final Object other$memberInfo = other.getMemberInfo();
        if (this$memberInfo == null ? other$memberInfo != null : !this$memberInfo.equals(other$memberInfo)) return false;
        final Object this$userCompany = this.getUserCompany();
        final Object other$userCompany = other.getUserCompany();
        if (this$userCompany == null ? other$userCompany != null : !this$userCompany.equals(other$userCompany)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        final Object this$extFieldValueMap = this.getExtFieldValueMap();
        final Object other$extFieldValueMap = other.getExtFieldValueMap();
        if (this$extFieldValueMap == null ? other$extFieldValueMap != null : !this$extFieldValueMap.equals(other$extFieldValueMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchCreateCertBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $memberInfo = this.getMemberInfo();
        result = result * PRIME + ($memberInfo == null ? 43 : $memberInfo.hashCode());
        final Object $userCompany = this.getUserCompany();
        result = result * PRIME + ($userCompany == null ? 43 : $userCompany.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        final Object $extFieldValueMap = this.getExtFieldValueMap();
        result = result * PRIME + ($extFieldValueMap == null ? 43 : $extFieldValueMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchCreateCertBo(company=" + this.getCompany() + ", user=" + this.getUser() + ", memberInfo=" + this.getMemberInfo() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", userCompany=" + this.getUserCompany() + ", expertNo=" + this.getExpertNo() + ", subjectId=" + this.getSubjectId() + ", signUserId=" + this.getSignUserId() + ", mcId=" + this.getMcId() + ", extFieldValueMap=" + this.getExtFieldValueMap() + ")";
    }
}
