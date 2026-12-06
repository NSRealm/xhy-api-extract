package com.shy.common.bo;

import cn.hutool.extra.pinyin.PinyinUtil;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserBo {
    private Long id;
    private Integer shId;
    /**
     * 单位id
     */
    private Long companyId;
    /**
     * 用户名称
     */
    private String username;
    /**
     * 用户密码
     */
    private String password;
    /**
     * 英文名
     */
    private String englishName;
    private String firstLetter;
    /**
     * 用户手机号码
     */
    private String mobile;
    /**
     * 手机号码区号
     */
    private String mobileAreaCode;
    /**
     * 手机号是否可见
     */
    private Integer mobilePrivate;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 企业职务
     */
    private String companyJob;
    /**
     * 性別 0未知 1男 2女
     */
    private String gender;
    private String telephone;
    private String fax;
    private String email;
    private String wxNo;
    private String qq;
    /**
     * 籍贯行政编码
     */
    private String nativeCode;
    /**
     * 籍贯行政编码
     */
    private String politicGroup;
    /**
     * 用户个人头像
     */
    private String ownAvatar;
    /**
     * 个人证件照
     */
    private String idPhoto;
    /**
     * 专业方向
     */
    private String professional;
    /**
     * 具体通讯地址
     */
    private String address;
    /**
     * 身份证号
     */
    private String idCard;
    /**
     * 社会职务
     */
    private String socialDuty;
    /**
     * 备注
     */
    private String note;
    private Integer isAdmin;
    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    private Integer receiveSms;
    /**
     * 是否能使用移动管理端小程序
     */
    private Boolean canMinaConsole;
    /**
     * 管理员的分会id
     */
    private Integer adminBranch;
    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    private Boolean authStatus;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String userIds;
    private Long memberId;
    private Integer userType;
    private String jobName;
    private List<MemberBo> memberInfos = new ArrayList<>(0);
    private Boolean login;
    private String memberNo;
    private Long guId;
    private Integer memberType;
    private String branchName;
    private Integer branchId;
    private String affiliation;
    /**
     * 入会自动发证的时候传递数据用
     */
    private Long memberCertId;
    //是否是秘书 true-是 false-不是
    private Boolean isSecretary = false;
    // 现在设置管理员需要传递一个 adminRoleId 数组 分配管理角色 用于设置管理员时添加 用户角色映射关系
    private List<Integer> adminRoleIds;
    private String nativePlace;
    private Long muId;
    /**
     * 项目申报 该用户是否在申报单位中
     */
    private Boolean isInDeclareCompany;
    /**
     * 项目申报 该用户是否在申报人员中
     */
    private Boolean isInDeclareUser;
    private static final long serialVersionUID = 1L;

    public String getFirstLetter() {
        if (StringUtils.isNotBlank(firstLetter)) {
            return firstLetter;
        }
        return StringUtils.isBlank(username) ? "" : PinyinUtil.getFirstLetter(username, "");
    }

    public UserBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 用户名称
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 用户密码
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * 英文名
     */
    public String getEnglishName() {
        return this.englishName;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 手机号码区号
     */
    public String getMobileAreaCode() {
        return this.mobileAreaCode;
    }

    /**
     * 手机号是否可见
     */
    public Integer getMobilePrivate() {
        return this.mobilePrivate;
    }

    /**
     * 企业名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 企业职务
     */
    public String getCompanyJob() {
        return this.companyJob;
    }

    /**
     * 性別 0未知 1男 2女
     */
    public String getGender() {
        return this.gender;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public String getFax() {
        return this.fax;
    }

    public String getEmail() {
        return this.email;
    }

    public String getWxNo() {
        return this.wxNo;
    }

    public String getQq() {
        return this.qq;
    }

    /**
     * 籍贯行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 籍贯行政编码
     */
    public String getPoliticGroup() {
        return this.politicGroup;
    }

    /**
     * 用户个人头像
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    /**
     * 个人证件照
     */
    public String getIdPhoto() {
        return this.idPhoto;
    }

    /**
     * 专业方向
     */
    public String getProfessional() {
        return this.professional;
    }

    /**
     * 具体通讯地址
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 身份证号
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 社会职务
     */
    public String getSocialDuty() {
        return this.socialDuty;
    }

    /**
     * 备注
     */
    public String getNote() {
        return this.note;
    }

    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public Integer getReceiveSms() {
        return this.receiveSms;
    }

    /**
     * 是否能使用移动管理端小程序
     */
    public Boolean getCanMinaConsole() {
        return this.canMinaConsole;
    }

    /**
     * 管理员的分会id
     */
    public Integer getAdminBranch() {
        return this.adminBranch;
    }

    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    public Boolean getAuthStatus() {
        return this.authStatus;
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

    public String getUserIds() {
        return this.userIds;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public String getJobName() {
        return this.jobName;
    }

    public List<MemberBo> getMemberInfos() {
        return this.memberInfos;
    }

    public Boolean getLogin() {
        return this.login;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public Long getGuId() {
        return this.guId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public String getAffiliation() {
        return this.affiliation;
    }

    /**
     * 入会自动发证的时候传递数据用
     */
    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Boolean getIsSecretary() {
        return this.isSecretary;
    }

    public List<Integer> getAdminRoleIds() {
        return this.adminRoleIds;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public Long getMuId() {
        return this.muId;
    }

    /**
     * 项目申报 该用户是否在申报单位中
     */
    public Boolean getIsInDeclareCompany() {
        return this.isInDeclareCompany;
    }

    /**
     * 项目申报 该用户是否在申报人员中
     */
    public Boolean getIsInDeclareUser() {
        return this.isInDeclareUser;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 用户密码
     */
    public void setPassword(final String password) {
        this.password = password;
    }

    /**
     * 英文名
     */
    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    public void setFirstLetter(final String firstLetter) {
        this.firstLetter = firstLetter;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 手机号码区号
     */
    public void setMobileAreaCode(final String mobileAreaCode) {
        this.mobileAreaCode = mobileAreaCode;
    }

    /**
     * 手机号是否可见
     */
    public void setMobilePrivate(final Integer mobilePrivate) {
        this.mobilePrivate = mobilePrivate;
    }

    /**
     * 企业名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 企业职务
     */
    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 性別 0未知 1男 2女
     */
    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public void setFax(final String fax) {
        this.fax = fax;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setWxNo(final String wxNo) {
        this.wxNo = wxNo;
    }

    public void setQq(final String qq) {
        this.qq = qq;
    }

    /**
     * 籍贯行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 籍贯行政编码
     */
    public void setPoliticGroup(final String politicGroup) {
        this.politicGroup = politicGroup;
    }

    /**
     * 用户个人头像
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    /**
     * 个人证件照
     */
    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    /**
     * 专业方向
     */
    public void setProfessional(final String professional) {
        this.professional = professional;
    }

    /**
     * 具体通讯地址
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 身份证号
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 社会职务
     */
    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    /**
     * 备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    /**
     * 是否接收通知 0不接受 1接收入会通知 2 接收缴费通知 3全部接收
     */
    public void setReceiveSms(final Integer receiveSms) {
        this.receiveSms = receiveSms;
    }

    /**
     * 是否能使用移动管理端小程序
     */
    public void setCanMinaConsole(final Boolean canMinaConsole) {
        this.canMinaConsole = canMinaConsole;
    }

    /**
     * 管理员的分会id
     */
    public void setAdminBranch(final Integer adminBranch) {
        this.adminBranch = adminBranch;
    }

    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    public void setAuthStatus(final Boolean authStatus) {
        this.authStatus = authStatus;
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

    public void setUserIds(final String userIds) {
        this.userIds = userIds;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberInfos(final List<MemberBo> memberInfos) {
        this.memberInfos = memberInfos;
    }

    public void setLogin(final Boolean login) {
        this.login = login;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setGuId(final Long guId) {
        this.guId = guId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setAffiliation(final String affiliation) {
        this.affiliation = affiliation;
    }

    /**
     * 入会自动发证的时候传递数据用
     */
    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setIsSecretary(final Boolean isSecretary) {
        this.isSecretary = isSecretary;
    }

    public void setAdminRoleIds(final List<Integer> adminRoleIds) {
        this.adminRoleIds = adminRoleIds;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setMuId(final Long muId) {
        this.muId = muId;
    }

    /**
     * 项目申报 该用户是否在申报单位中
     */
    public void setIsInDeclareCompany(final Boolean isInDeclareCompany) {
        this.isInDeclareCompany = isInDeclareCompany;
    }

    /**
     * 项目申报 该用户是否在申报人员中
     */
    public void setIsInDeclareUser(final Boolean isInDeclareUser) {
        this.isInDeclareUser = isInDeclareUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserBo)) return false;
        final UserBo other = (UserBo) o;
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
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$receiveSms = this.getReceiveSms();
        final Object other$receiveSms = other.getReceiveSms();
        if (this$receiveSms == null ? other$receiveSms != null : !this$receiveSms.equals(other$receiveSms)) return false;
        final Object this$canMinaConsole = this.getCanMinaConsole();
        final Object other$canMinaConsole = other.getCanMinaConsole();
        if (this$canMinaConsole == null ? other$canMinaConsole != null : !this$canMinaConsole.equals(other$canMinaConsole)) return false;
        final Object this$adminBranch = this.getAdminBranch();
        final Object other$adminBranch = other.getAdminBranch();
        if (this$adminBranch == null ? other$adminBranch != null : !this$adminBranch.equals(other$adminBranch)) return false;
        final Object this$authStatus = this.getAuthStatus();
        final Object other$authStatus = other.getAuthStatus();
        if (this$authStatus == null ? other$authStatus != null : !this$authStatus.equals(other$authStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$login = this.getLogin();
        final Object other$login = other.getLogin();
        if (this$login == null ? other$login != null : !this$login.equals(other$login)) return false;
        final Object this$guId = this.getGuId();
        final Object other$guId = other.getGuId();
        if (this$guId == null ? other$guId != null : !this$guId.equals(other$guId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$isSecretary = this.getIsSecretary();
        final Object other$isSecretary = other.getIsSecretary();
        if (this$isSecretary == null ? other$isSecretary != null : !this$isSecretary.equals(other$isSecretary)) return false;
        final Object this$muId = this.getMuId();
        final Object other$muId = other.getMuId();
        if (this$muId == null ? other$muId != null : !this$muId.equals(other$muId)) return false;
        final Object this$isInDeclareCompany = this.getIsInDeclareCompany();
        final Object other$isInDeclareCompany = other.getIsInDeclareCompany();
        if (this$isInDeclareCompany == null ? other$isInDeclareCompany != null : !this$isInDeclareCompany.equals(other$isInDeclareCompany)) return false;
        final Object this$isInDeclareUser = this.getIsInDeclareUser();
        final Object other$isInDeclareUser = other.getIsInDeclareUser();
        if (this$isInDeclareUser == null ? other$isInDeclareUser != null : !this$isInDeclareUser.equals(other$isInDeclareUser)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$firstLetter = this.getFirstLetter();
        final Object other$firstLetter = other.getFirstLetter();
        if (this$firstLetter == null ? other$firstLetter != null : !this$firstLetter.equals(other$firstLetter)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$mobileAreaCode = this.getMobileAreaCode();
        final Object other$mobileAreaCode = other.getMobileAreaCode();
        if (this$mobileAreaCode == null ? other$mobileAreaCode != null : !this$mobileAreaCode.equals(other$mobileAreaCode)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$telephone = this.getTelephone();
        final Object other$telephone = other.getTelephone();
        if (this$telephone == null ? other$telephone != null : !this$telephone.equals(other$telephone)) return false;
        final Object this$fax = this.getFax();
        final Object other$fax = other.getFax();
        if (this$fax == null ? other$fax != null : !this$fax.equals(other$fax)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$wxNo = this.getWxNo();
        final Object other$wxNo = other.getWxNo();
        if (this$wxNo == null ? other$wxNo != null : !this$wxNo.equals(other$wxNo)) return false;
        final Object this$qq = this.getQq();
        final Object other$qq = other.getQq();
        if (this$qq == null ? other$qq != null : !this$qq.equals(other$qq)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$politicGroup = this.getPoliticGroup();
        final Object other$politicGroup = other.getPoliticGroup();
        if (this$politicGroup == null ? other$politicGroup != null : !this$politicGroup.equals(other$politicGroup)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$professional = this.getProfessional();
        final Object other$professional = other.getProfessional();
        if (this$professional == null ? other$professional != null : !this$professional.equals(other$professional)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberInfos = this.getMemberInfos();
        final Object other$memberInfos = other.getMemberInfos();
        if (this$memberInfos == null ? other$memberInfos != null : !this$memberInfos.equals(other$memberInfos)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$affiliation = this.getAffiliation();
        final Object other$affiliation = other.getAffiliation();
        if (this$affiliation == null ? other$affiliation != null : !this$affiliation.equals(other$affiliation)) return false;
        final Object this$adminRoleIds = this.getAdminRoleIds();
        final Object other$adminRoleIds = other.getAdminRoleIds();
        if (this$adminRoleIds == null ? other$adminRoleIds != null : !this$adminRoleIds.equals(other$adminRoleIds)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserBo;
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
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $receiveSms = this.getReceiveSms();
        result = result * PRIME + ($receiveSms == null ? 43 : $receiveSms.hashCode());
        final Object $canMinaConsole = this.getCanMinaConsole();
        result = result * PRIME + ($canMinaConsole == null ? 43 : $canMinaConsole.hashCode());
        final Object $adminBranch = this.getAdminBranch();
        result = result * PRIME + ($adminBranch == null ? 43 : $adminBranch.hashCode());
        final Object $authStatus = this.getAuthStatus();
        result = result * PRIME + ($authStatus == null ? 43 : $authStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $login = this.getLogin();
        result = result * PRIME + ($login == null ? 43 : $login.hashCode());
        final Object $guId = this.getGuId();
        result = result * PRIME + ($guId == null ? 43 : $guId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $isSecretary = this.getIsSecretary();
        result = result * PRIME + ($isSecretary == null ? 43 : $isSecretary.hashCode());
        final Object $muId = this.getMuId();
        result = result * PRIME + ($muId == null ? 43 : $muId.hashCode());
        final Object $isInDeclareCompany = this.getIsInDeclareCompany();
        result = result * PRIME + ($isInDeclareCompany == null ? 43 : $isInDeclareCompany.hashCode());
        final Object $isInDeclareUser = this.getIsInDeclareUser();
        result = result * PRIME + ($isInDeclareUser == null ? 43 : $isInDeclareUser.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $firstLetter = this.getFirstLetter();
        result = result * PRIME + ($firstLetter == null ? 43 : $firstLetter.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $mobileAreaCode = this.getMobileAreaCode();
        result = result * PRIME + ($mobileAreaCode == null ? 43 : $mobileAreaCode.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $telephone = this.getTelephone();
        result = result * PRIME + ($telephone == null ? 43 : $telephone.hashCode());
        final Object $fax = this.getFax();
        result = result * PRIME + ($fax == null ? 43 : $fax.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $wxNo = this.getWxNo();
        result = result * PRIME + ($wxNo == null ? 43 : $wxNo.hashCode());
        final Object $qq = this.getQq();
        result = result * PRIME + ($qq == null ? 43 : $qq.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $politicGroup = this.getPoliticGroup();
        result = result * PRIME + ($politicGroup == null ? 43 : $politicGroup.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $professional = this.getProfessional();
        result = result * PRIME + ($professional == null ? 43 : $professional.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberInfos = this.getMemberInfos();
        result = result * PRIME + ($memberInfos == null ? 43 : $memberInfos.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $affiliation = this.getAffiliation();
        result = result * PRIME + ($affiliation == null ? 43 : $affiliation.hashCode());
        final Object $adminRoleIds = this.getAdminRoleIds();
        result = result * PRIME + ($adminRoleIds == null ? 43 : $adminRoleIds.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserBo(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", username=" + this.getUsername() + ", password=" + this.getPassword() + ", englishName=" + this.getEnglishName() + ", firstLetter=" + this.getFirstLetter() + ", mobile=" + this.getMobile() + ", mobileAreaCode=" + this.getMobileAreaCode() + ", mobilePrivate=" + this.getMobilePrivate() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", wxNo=" + this.getWxNo() + ", qq=" + this.getQq() + ", nativeCode=" + this.getNativeCode() + ", politicGroup=" + this.getPoliticGroup() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", professional=" + this.getProfessional() + ", address=" + this.getAddress() + ", idCard=" + this.getIdCard() + ", socialDuty=" + this.getSocialDuty() + ", note=" + this.getNote() + ", isAdmin=" + this.getIsAdmin() + ", receiveSms=" + this.getReceiveSms() + ", canMinaConsole=" + this.getCanMinaConsole() + ", adminBranch=" + this.getAdminBranch() + ", authStatus=" + this.getAuthStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", userIds=" + this.getUserIds() + ", memberId=" + this.getMemberId() + ", userType=" + this.getUserType() + ", jobName=" + this.getJobName() + ", memberInfos=" + this.getMemberInfos() + ", login=" + this.getLogin() + ", memberNo=" + this.getMemberNo() + ", guId=" + this.getGuId() + ", memberType=" + this.getMemberType() + ", branchName=" + this.getBranchName() + ", branchId=" + this.getBranchId() + ", affiliation=" + this.getAffiliation() + ", memberCertId=" + this.getMemberCertId() + ", isSecretary=" + this.getIsSecretary() + ", adminRoleIds=" + this.getAdminRoleIds() + ", nativePlace=" + this.getNativePlace() + ", muId=" + this.getMuId() + ", isInDeclareCompany=" + this.getIsInDeclareCompany() + ", isInDeclareUser=" + this.getIsInDeclareUser() + ")";
    }
}
