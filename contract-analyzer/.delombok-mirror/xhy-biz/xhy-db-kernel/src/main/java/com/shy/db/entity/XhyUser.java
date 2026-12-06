package com.shy.db.entity;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.FormAnswerTransfer;
import com.shy.common.util.CommonUtil;
import org.springframework.beans.BeanUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Table(name = "`xhy_user`")
public class XhyUser implements Serializable, FormAnswerTransfer {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 单位id
     */
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 用户姓名
     */
    @Column(name = "`username`")
    private String username;
    /**
     * 用户昵称
     */
    @Column(name = "`nickname`")
    private String nickname;
    /**
     * 生日
     */
    @Column(name = "`birthday`")
    private LocalDate birthday;
    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    @Column(name = "`is_lunar_calendar`")
    private Integer isLunarCalendar;
    /**
     * 用户密码
     */
    @Column(name = "`password`")
    @JsonIgnore
    private String password;
    /**
     * 用户所在区域
     */
    @Column(name = "`user_region`")
    private String userRegion;
    /**
     * 英文名
     */
    @Column(name = "`english_name`")
    private String englishName;
    /**
     * 学历
     */
    @Column(name = "`education`")
    private String education;
    @Column(name = "first_letter")
    private String firstLetter;
    /**
     * 用户手机号码
     */
    @Column(name = "`mobile`")
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    /**
     * 手机号码区号
     */
    @Column(name = "`mobile_area_code`")
    private String mobileAreaCode;
    /**
     * 手机号是否可见
     */
    @Column(name = "`mobile_private`")
    private Integer mobilePrivate;
    /**
     * 单位名称
     */
    @Column(name = "`company_name`")
    private String companyName;
    /**
     * 单位职务
     */
    @Column(name = "`company_job`")
    private String companyJob;
    /**
     * 性別 0未知 1男 2女
     */
    @Column(name = "`gender`")
    private String gender;
    @Column(name = "`telephone`")
    private String telephone;
    @Column(name = "`fax`")
    private String fax;
    @Column(name = "`email`")
    private String email;
    @Column(name = "`wx_no`")
    private String wxNo;
    @Column(name = "`qq`")
    private String qq;
    /**
     * 籍贯行政编码
     */
    @Column(name = "`native_code`")
    private String nativeCode;
    /**
     * 政治面貌
     */
    @Column(name = "`politic_group`")
    private String politicGroup;
    /**
     * 用户个人头像
     */
    @Column(name = "`own_avatar`")
    private String ownAvatar;
    /**
     * 个人证件照
     */
    @Column(name = "`id_photo`")
    private String idPhoto;
    /**
     * 专业方向
     */
    @Column(name = "`professional`")
    private String professional;
    /**
     * 具体通讯地址
     */
    @Column(name = "`address`")
    private String address;
    /**
     * 身份证号
     */
    @Column(name = "`id_card`")
    @Desensitization(DesensitizationTypeEnum.ID_CARD)
    private String idCard;
    /**
     * 社会职务
     */
    @Column(name = "`social_duty`")
    private String socialDuty;
    /**
     * 职称
     */
    @Column(name = "`positional_titles`")
    private String positionalTitles;
    /**
     * 从事专业
     */
    @Column(name = "`special_work`")
    private String specialWork;
    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    @Column(name = "`auth_status`")
    private Boolean authStatus;
    /**
     * 是否为服务窗口接待员
     */
    @Column(name = "`reception`")
    private Boolean reception;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Long memberId;
    @Transient
    private Integer userType;
    @Transient
    private String jobName;
    @Transient
    private List<XhyMember> memberInfos = new ArrayList<>(0);
    @Transient
    private List<XhyMemberOffer> offers;
    @Transient
    private Boolean login;
    @Transient
    private String memberNo;
    @Transient
    private Long guId;
    @Transient
    private Integer memberType;
    @Transient
    private String branchName;
    @Transient
    private Integer branchId;
    @Transient
    private String affiliation;
    /**
     * 入会自动发证的时候传递数据用
     */
    @Transient
    private Long memberCertId;
    //是否是秘书 true-是 false-不是
    @Transient
    private Boolean isSecretary = false;
    /**
     * 协会后台管理员等级（来自 xhy_admin.is_admin），非库字段；小程序「我的」等场景序列化使用
     */
    @Transient
    private Integer isAdmin;
    @Transient
    private String nativePlace;
    @Transient
    private Long muId;
    /**
     * 用户的拓展字段信息 3.1.1弃用
     */
    @Transient
    private Map<String, String> extFieldValueMap;
    @Transient
    private List<FormFieldBo> fieldAnswers;
    /**
     * 联系人分类id
     */
    @Transient
    private Integer contactTagId;
    /**
     * 联系人分类id
     */
    @Transient
    private String contactTagName;
    private static final long serialVersionUID = 1L;

    public void setUsername(String username) {
        this.username = username;
        if (CommonUtil.isNotBlank(username)) {
            this.firstLetter = PinyinUtil.getFirstLetter(username, "");
        }
    }

    public Map<String, String> getExtFieldValueMap() {
        return extFieldValueMap == null ? transferToExtValues() : extFieldValueMap;
    }

    public Integer age() {
        if (this.birthday == null || this.birthday.isAfter(LocalDate.now())) {
            return -1;
        }
        return DateUtil.ageOfNow(Convert.toDate(birthday));
    }

    public UserBo toBo() {
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(this, bo);
        return bo;
    }

    public XhyUser() {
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
     * 用户姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 用户昵称
     */
    public String getNickname() {
        return this.nickname;
    }

    /**
     * 生日
     */
    public LocalDate getBirthday() {
        return this.birthday;
    }

    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    public Integer getIsLunarCalendar() {
        return this.isLunarCalendar;
    }

    /**
     * 用户密码
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * 用户所在区域
     */
    public String getUserRegion() {
        return this.userRegion;
    }

    /**
     * 英文名
     */
    public String getEnglishName() {
        return this.englishName;
    }

    /**
     * 学历
     */
    public String getEducation() {
        return this.education;
    }

    public String getFirstLetter() {
        return this.firstLetter;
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
     * 单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位职务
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
     * 政治面貌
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
     * 职称
     */
    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    /**
     * 从事专业
     */
    public String getSpecialWork() {
        return this.specialWork;
    }

    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    public Boolean getAuthStatus() {
        return this.authStatus;
    }

    /**
     * 是否为服务窗口接待员
     */
    public Boolean getReception() {
        return this.reception;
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

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public String getJobName() {
        return this.jobName;
    }

    public List<XhyMember> getMemberInfos() {
        return this.memberInfos;
    }

    public List<XhyMemberOffer> getOffers() {
        return this.offers;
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

    /**
     * 协会后台管理员等级（来自 xhy_admin.is_admin），非库字段；小程序「我的」等场景序列化使用
     */
    public Integer getIsAdmin() {
        return this.isAdmin;
    }

    public String getNativePlace() {
        return this.nativePlace;
    }

    public Long getMuId() {
        return this.muId;
    }

    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * 联系人分类id
     */
    public Integer getContactTagId() {
        return this.contactTagId;
    }

    /**
     * 联系人分类id
     */
    public String getContactTagName() {
        return this.contactTagName;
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
     * 用户昵称
     */
    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    /**
     * 生日
     */
    public void setBirthday(final LocalDate birthday) {
        this.birthday = birthday;
    }

    /**
     * 1-为阴历生日，0-阳历生日，默认是阳历
     */
    public void setIsLunarCalendar(final Integer isLunarCalendar) {
        this.isLunarCalendar = isLunarCalendar;
    }

    /**
     * 用户密码
     */
    @JsonIgnore
    public void setPassword(final String password) {
        this.password = password;
    }

    /**
     * 用户所在区域
     */
    public void setUserRegion(final String userRegion) {
        this.userRegion = userRegion;
    }

    /**
     * 英文名
     */
    public void setEnglishName(final String englishName) {
        this.englishName = englishName;
    }

    /**
     * 学历
     */
    public void setEducation(final String education) {
        this.education = education;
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
     * 单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位职务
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
     * 政治面貌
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
     * 职称
     */
    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    /**
     * 从事专业
     */
    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    /**
     * 单位员工认证状态 0 待认证 1 已认证
     */
    public void setAuthStatus(final Boolean authStatus) {
        this.authStatus = authStatus;
    }

    /**
     * 是否为服务窗口接待员
     */
    public void setReception(final Boolean reception) {
        this.reception = reception;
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

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setMemberInfos(final List<XhyMember> memberInfos) {
        this.memberInfos = memberInfos;
    }

    public void setOffers(final List<XhyMemberOffer> offers) {
        this.offers = offers;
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

    /**
     * 协会后台管理员等级（来自 xhy_admin.is_admin），非库字段；小程序「我的」等场景序列化使用
     */
    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setNativePlace(final String nativePlace) {
        this.nativePlace = nativePlace;
    }

    public void setMuId(final Long muId) {
        this.muId = muId;
    }

    /**
     * 用户的拓展字段信息 3.1.1弃用
     */
    public void setExtFieldValueMap(final Map<String, String> extFieldValueMap) {
        this.extFieldValueMap = extFieldValueMap;
    }

    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * 联系人分类id
     */
    public void setContactTagId(final Integer contactTagId) {
        this.contactTagId = contactTagId;
    }

    /**
     * 联系人分类id
     */
    public void setContactTagName(final String contactTagName) {
        this.contactTagName = contactTagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyUser)) return false;
        final XhyUser other = (XhyUser) o;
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
        final Object this$isLunarCalendar = this.getIsLunarCalendar();
        final Object other$isLunarCalendar = other.getIsLunarCalendar();
        if (this$isLunarCalendar == null ? other$isLunarCalendar != null : !this$isLunarCalendar.equals(other$isLunarCalendar)) return false;
        final Object this$mobilePrivate = this.getMobilePrivate();
        final Object other$mobilePrivate = other.getMobilePrivate();
        if (this$mobilePrivate == null ? other$mobilePrivate != null : !this$mobilePrivate.equals(other$mobilePrivate)) return false;
        final Object this$authStatus = this.getAuthStatus();
        final Object other$authStatus = other.getAuthStatus();
        if (this$authStatus == null ? other$authStatus != null : !this$authStatus.equals(other$authStatus)) return false;
        final Object this$reception = this.getReception();
        final Object other$reception = other.getReception();
        if (this$reception == null ? other$reception != null : !this$reception.equals(other$reception)) return false;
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
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$muId = this.getMuId();
        final Object other$muId = other.getMuId();
        if (this$muId == null ? other$muId != null : !this$muId.equals(other$muId)) return false;
        final Object this$contactTagId = this.getContactTagId();
        final Object other$contactTagId = other.getContactTagId();
        if (this$contactTagId == null ? other$contactTagId != null : !this$contactTagId.equals(other$contactTagId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$nickname = this.getNickname();
        final Object other$nickname = other.getNickname();
        if (this$nickname == null ? other$nickname != null : !this$nickname.equals(other$nickname)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$userRegion = this.getUserRegion();
        final Object other$userRegion = other.getUserRegion();
        if (this$userRegion == null ? other$userRegion != null : !this$userRegion.equals(other$userRegion)) return false;
        final Object this$englishName = this.getEnglishName();
        final Object other$englishName = other.getEnglishName();
        if (this$englishName == null ? other$englishName != null : !this$englishName.equals(other$englishName)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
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
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$memberInfos = this.getMemberInfos();
        final Object other$memberInfos = other.getMemberInfos();
        if (this$memberInfos == null ? other$memberInfos != null : !this$memberInfos.equals(other$memberInfos)) return false;
        final Object this$offers = this.getOffers();
        final Object other$offers = other.getOffers();
        if (this$offers == null ? other$offers != null : !this$offers.equals(other$offers)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$affiliation = this.getAffiliation();
        final Object other$affiliation = other.getAffiliation();
        if (this$affiliation == null ? other$affiliation != null : !this$affiliation.equals(other$affiliation)) return false;
        final Object this$nativePlace = this.getNativePlace();
        final Object other$nativePlace = other.getNativePlace();
        if (this$nativePlace == null ? other$nativePlace != null : !this$nativePlace.equals(other$nativePlace)) return false;
        final Object this$extFieldValueMap = this.getExtFieldValueMap();
        final Object other$extFieldValueMap = other.getExtFieldValueMap();
        if (this$extFieldValueMap == null ? other$extFieldValueMap != null : !this$extFieldValueMap.equals(other$extFieldValueMap)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$contactTagName = this.getContactTagName();
        final Object other$contactTagName = other.getContactTagName();
        if (this$contactTagName == null ? other$contactTagName != null : !this$contactTagName.equals(other$contactTagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyUser;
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
        final Object $isLunarCalendar = this.getIsLunarCalendar();
        result = result * PRIME + ($isLunarCalendar == null ? 43 : $isLunarCalendar.hashCode());
        final Object $mobilePrivate = this.getMobilePrivate();
        result = result * PRIME + ($mobilePrivate == null ? 43 : $mobilePrivate.hashCode());
        final Object $authStatus = this.getAuthStatus();
        result = result * PRIME + ($authStatus == null ? 43 : $authStatus.hashCode());
        final Object $reception = this.getReception();
        result = result * PRIME + ($reception == null ? 43 : $reception.hashCode());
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
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $muId = this.getMuId();
        result = result * PRIME + ($muId == null ? 43 : $muId.hashCode());
        final Object $contactTagId = this.getContactTagId();
        result = result * PRIME + ($contactTagId == null ? 43 : $contactTagId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $nickname = this.getNickname();
        result = result * PRIME + ($nickname == null ? 43 : $nickname.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $userRegion = this.getUserRegion();
        result = result * PRIME + ($userRegion == null ? 43 : $userRegion.hashCode());
        final Object $englishName = this.getEnglishName();
        result = result * PRIME + ($englishName == null ? 43 : $englishName.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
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
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $memberInfos = this.getMemberInfos();
        result = result * PRIME + ($memberInfos == null ? 43 : $memberInfos.hashCode());
        final Object $offers = this.getOffers();
        result = result * PRIME + ($offers == null ? 43 : $offers.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $affiliation = this.getAffiliation();
        result = result * PRIME + ($affiliation == null ? 43 : $affiliation.hashCode());
        final Object $nativePlace = this.getNativePlace();
        result = result * PRIME + ($nativePlace == null ? 43 : $nativePlace.hashCode());
        final Object $extFieldValueMap = this.getExtFieldValueMap();
        result = result * PRIME + ($extFieldValueMap == null ? 43 : $extFieldValueMap.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $contactTagName = this.getContactTagName();
        result = result * PRIME + ($contactTagName == null ? 43 : $contactTagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyUser(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", username=" + this.getUsername() + ", nickname=" + this.getNickname() + ", birthday=" + this.getBirthday() + ", isLunarCalendar=" + this.getIsLunarCalendar() + ", password=" + this.getPassword() + ", userRegion=" + this.getUserRegion() + ", englishName=" + this.getEnglishName() + ", education=" + this.getEducation() + ", firstLetter=" + this.getFirstLetter() + ", mobile=" + this.getMobile() + ", mobileAreaCode=" + this.getMobileAreaCode() + ", mobilePrivate=" + this.getMobilePrivate() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", telephone=" + this.getTelephone() + ", fax=" + this.getFax() + ", email=" + this.getEmail() + ", wxNo=" + this.getWxNo() + ", qq=" + this.getQq() + ", nativeCode=" + this.getNativeCode() + ", politicGroup=" + this.getPoliticGroup() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", professional=" + this.getProfessional() + ", address=" + this.getAddress() + ", idCard=" + this.getIdCard() + ", socialDuty=" + this.getSocialDuty() + ", positionalTitles=" + this.getPositionalTitles() + ", specialWork=" + this.getSpecialWork() + ", authStatus=" + this.getAuthStatus() + ", reception=" + this.getReception() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", memberId=" + this.getMemberId() + ", userType=" + this.getUserType() + ", jobName=" + this.getJobName() + ", memberInfos=" + this.getMemberInfos() + ", offers=" + this.getOffers() + ", login=" + this.getLogin() + ", memberNo=" + this.getMemberNo() + ", guId=" + this.getGuId() + ", memberType=" + this.getMemberType() + ", branchName=" + this.getBranchName() + ", branchId=" + this.getBranchId() + ", affiliation=" + this.getAffiliation() + ", memberCertId=" + this.getMemberCertId() + ", isSecretary=" + this.getIsSecretary() + ", isAdmin=" + this.getIsAdmin() + ", nativePlace=" + this.getNativePlace() + ", muId=" + this.getMuId() + ", extFieldValueMap=" + this.getExtFieldValueMap() + ", fieldAnswers=" + this.getFieldAnswers() + ", contactTagId=" + this.getContactTagId() + ", contactTagName=" + this.getContactTagName() + ")";
    }
}
