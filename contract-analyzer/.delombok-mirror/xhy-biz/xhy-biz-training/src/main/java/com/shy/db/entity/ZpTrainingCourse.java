package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import com.shy.common.util.Valid;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_training_course`")
public class ZpTrainingCourse implements Serializable, HasSort<Long> {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    /**
     * 协会 id：由接口按登录主体写入，不校验也不采信请求体传值（防跨协会建课/改课）
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 课程标题
     */
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 课程配图
     */
    @Column(name = "`thumb_img`")
    @NotBlank(groups = Valid.Create.class, message = "thumbImg can\'t be null!")
    private String thumbImg;
    /**
     * 课程简介
     */
    @Column(name = "`description`")
    private String description;
    /**
     * 考试id
     */
    @Column(name = "`examination_id`")
    private Long examinationId;
    /**
     * 培训分类 id，多个逗号分隔
     */
    @Column(name = "`tag_id`")
    private String tagId;
    /**
     * 是否为培训套餐，套餐内容不在培训列表展示
     */
    @Column(name = "`is_package`")
    private Boolean isPackage;
    /**
     * 发布状态：0下线 1上线 2私密
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    @Column(name = "`need_member`")
    private Boolean needMember;
    /**
     * 在线培训二维码
     */
    @Column(name = "qr_code")
    private String qrCode;
    @Column(name = "`fast_forward_forbidden`")
    private Boolean fastForwardForbidden;
    @Column(name = "`passed_forbidden_view`")
    private Boolean passedForbiddenView;
    @Column(name = "`publish_time`")
    private Date publishTime;
    @Column(name = "`end_time`")
    private Date endTime;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`learned_limit`")
    private Boolean learnedLimit;
    /**
     * 活动是否独立管理 false
     */
    @Column(name = "independent_manage")
    private Boolean independentManage;
    /**
     * 活动创建人
     */
    @Column(name = "create_user_id")
    private Long createUserId;
    /**
     * 活动管理人
     */
    @Column(name = "`admin_user_list`")
    @ColumnType(typeHandler = JsonArrayTypeHandler.class)
    private JSONArray adminUserList;
    /**
     * 考试前需要满足的学时
     */
    @Column(name = "need_class_hours")
    private BigDecimal needClassHours;
    /**
     * 培训类型：1常规培训 2继续教育（发放学时快照为学时的学时类型）
     */
    @Column(name = "`training_type`")
    private Integer trainingType;
    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    @Column(name = "`class_hour_year`")
    private Integer classHourYear;
    /**
     * 内容源课程 id，0=自有内容，>0=引用该课程的章节/课时
     */
    @Column(name = "`content_source_id`")
    private Long contentSourceId;
    /**
     * 证书id
     */
    @Transient
    private Integer certId;
    @Transient
    private Integer payNum;
    @Transient
    private Integer viewCount;
    @Transient
    private Integer registerCount;
    @Transient
    private Boolean payed;
    @Transient
    private Date expireTime;
    @Transient
    private String certName;
    @Transient
    private Boolean examinationPassed;
    @Transient
    private Long tuId;
    @Transient
    private Long examResultId;
    @Transient
    private Float classHours;
    @Transient
    private Float totalHours;
    @Transient
    private BigDecimal fee;
    @Transient
    private BigDecimal noMemberFee;
    @Transient
    private String feeDesc;
    @Transient
    private String feeRemark;
    @Transient
    private XhySignUpInfo signUpInfo;
    @Transient
    private List<XhySignUpFee> feeList;
    @Transient
    private Long suId;
    @Transient
    private Boolean resitEnable;
    /**
     * 内容源课程名称（仅引用课程返回，用于「本课程内容引用自：X」展示）
     */
    @Transient
    private String contentSourceTitle;
    /**
     * 被引用课程数（引用方编辑内容前的「修改会同步到 N 门课程」提示）
     */
    @Transient
    private Integer refCount;
    @Transient
    private Integer pointRuleId;
    @Transient
    private List<XhyTrainingSection> sections;
    /**
     * 创建人名称
     */
    @Transient
    private String createUsername;
    @Transient
    private Integer registrationStatus;
    /**
     * 当前用户的报名时间，来自报名人员记录
     */
    @Transient
    private Date registrationTime;
    /**
     * 当前用户报名记录关联的请求 ID，供我的课程待支付行精准续付
     */
    @Transient
    private Long requestId;
    /**
     * 报名二维码
     */
    @Transient
    private String signUpCode;
    private static final long serialVersionUID = 1L;

    /**
     * 兼容小程序 3.0.8可删
     */
    public Long getQuestionnaireId() {
        return examinationId;
    }

    public ZpTrainingCourse() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会 id：由接口按登录主体写入，不校验也不采信请求体传值（防跨协会建课/改课）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 课程标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 课程配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 课程简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 考试id
     */
    public Long getExaminationId() {
        return this.examinationId;
    }

    /**
     * 培训分类 id，多个逗号分隔
     */
    public String getTagId() {
        return this.tagId;
    }

    /**
     * 是否为培训套餐，套餐内容不在培训列表展示
     */
    public Boolean getIsPackage() {
        return this.isPackage;
    }

    /**
     * 发布状态：0下线 1上线 2私密
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    public Boolean getNeedMember() {
        return this.needMember;
    }

    /**
     * 在线培训二维码
     */
    public String getQrCode() {
        return this.qrCode;
    }

    public Boolean getFastForwardForbidden() {
        return this.fastForwardForbidden;
    }

    public Boolean getPassedForbiddenView() {
        return this.passedForbiddenView;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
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

    public Boolean getLearnedLimit() {
        return this.learnedLimit;
    }

    /**
     * 活动是否独立管理 false
     */
    public Boolean getIndependentManage() {
        return this.independentManage;
    }

    /**
     * 活动创建人
     */
    public Long getCreateUserId() {
        return this.createUserId;
    }

    /**
     * 活动管理人
     */
    public JSONArray getAdminUserList() {
        return this.adminUserList;
    }

    /**
     * 考试前需要满足的学时
     */
    public BigDecimal getNeedClassHours() {
        return this.needClassHours;
    }

    /**
     * 培训类型：1常规培训 2继续教育（发放学时快照为学时的学时类型）
     */
    public Integer getTrainingType() {
        return this.trainingType;
    }

    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    public Integer getClassHourYear() {
        return this.classHourYear;
    }

    /**
     * 内容源课程 id，0=自有内容，>0=引用该课程的章节/课时
     */
    public Long getContentSourceId() {
        return this.contentSourceId;
    }

    /**
     * 证书id
     */
    public Integer getCertId() {
        return this.certId;
    }

    public Integer getPayNum() {
        return this.payNum;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public Boolean getPayed() {
        return this.payed;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public String getCertName() {
        return this.certName;
    }

    public Boolean getExaminationPassed() {
        return this.examinationPassed;
    }

    public Long getTuId() {
        return this.tuId;
    }

    public Long getExamResultId() {
        return this.examResultId;
    }

    public Float getClassHours() {
        return this.classHours;
    }

    public Float getTotalHours() {
        return this.totalHours;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    public BigDecimal getNoMemberFee() {
        return this.noMemberFee;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public String getFeeRemark() {
        return this.feeRemark;
    }

    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    public List<XhySignUpFee> getFeeList() {
        return this.feeList;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Boolean getResitEnable() {
        return this.resitEnable;
    }

    /**
     * 内容源课程名称（仅引用课程返回，用于「本课程内容引用自：X」展示）
     */
    public String getContentSourceTitle() {
        return this.contentSourceTitle;
    }

    /**
     * 被引用课程数（引用方编辑内容前的「修改会同步到 N 门课程」提示）
     */
    public Integer getRefCount() {
        return this.refCount;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    public List<XhyTrainingSection> getSections() {
        return this.sections;
    }

    /**
     * 创建人名称
     */
    public String getCreateUsername() {
        return this.createUsername;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 当前用户的报名时间，来自报名人员记录
     */
    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    /**
     * 当前用户报名记录关联的请求 ID，供我的课程待支付行精准续付
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 报名二维码
     */
    public String getSignUpCode() {
        return this.signUpCode;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 协会 id：由接口按登录主体写入，不校验也不采信请求体传值（防跨协会建课/改课）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 课程标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 课程配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 课程简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 考试id
     */
    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    /**
     * 培训分类 id，多个逗号分隔
     */
    public void setTagId(final String tagId) {
        this.tagId = tagId;
    }

    /**
     * 是否为培训套餐，套餐内容不在培训列表展示
     */
    public void setIsPackage(final Boolean isPackage) {
        this.isPackage = isPackage;
    }

    /**
     * 发布状态：0下线 1上线 2私密
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setNeedMember(final Boolean needMember) {
        this.needMember = needMember;
    }

    /**
     * 在线培训二维码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setFastForwardForbidden(final Boolean fastForwardForbidden) {
        this.fastForwardForbidden = fastForwardForbidden;
    }

    public void setPassedForbiddenView(final Boolean passedForbiddenView) {
        this.passedForbiddenView = passedForbiddenView;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    public void setLearnedLimit(final Boolean learnedLimit) {
        this.learnedLimit = learnedLimit;
    }

    /**
     * 活动是否独立管理 false
     */
    public void setIndependentManage(final Boolean independentManage) {
        this.independentManage = independentManage;
    }

    /**
     * 活动创建人
     */
    public void setCreateUserId(final Long createUserId) {
        this.createUserId = createUserId;
    }

    /**
     * 活动管理人
     */
    public void setAdminUserList(final JSONArray adminUserList) {
        this.adminUserList = adminUserList;
    }

    /**
     * 考试前需要满足的学时
     */
    public void setNeedClassHours(final BigDecimal needClassHours) {
        this.needClassHours = needClassHours;
    }

    /**
     * 培训类型：1常规培训 2继续教育（发放学时快照为学时的学时类型）
     */
    public void setTrainingType(final Integer trainingType) {
        this.trainingType = trainingType;
    }

    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    public void setClassHourYear(final Integer classHourYear) {
        this.classHourYear = classHourYear;
    }

    /**
     * 内容源课程 id，0=自有内容，>0=引用该课程的章节/课时
     */
    public void setContentSourceId(final Long contentSourceId) {
        this.contentSourceId = contentSourceId;
    }

    /**
     * 证书id
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setPayNum(final Integer payNum) {
        this.payNum = payNum;
    }

    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setPayed(final Boolean payed) {
        this.payed = payed;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setExaminationPassed(final Boolean examinationPassed) {
        this.examinationPassed = examinationPassed;
    }

    public void setTuId(final Long tuId) {
        this.tuId = tuId;
    }

    public void setExamResultId(final Long examResultId) {
        this.examResultId = examResultId;
    }

    public void setClassHours(final Float classHours) {
        this.classHours = classHours;
    }

    public void setTotalHours(final Float totalHours) {
        this.totalHours = totalHours;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    public void setNoMemberFee(final BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setFeeRemark(final String feeRemark) {
        this.feeRemark = feeRemark;
    }

    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    public void setFeeList(final List<XhySignUpFee> feeList) {
        this.feeList = feeList;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setResitEnable(final Boolean resitEnable) {
        this.resitEnable = resitEnable;
    }

    /**
     * 内容源课程名称（仅引用课程返回，用于「本课程内容引用自：X」展示）
     */
    public void setContentSourceTitle(final String contentSourceTitle) {
        this.contentSourceTitle = contentSourceTitle;
    }

    /**
     * 被引用课程数（引用方编辑内容前的「修改会同步到 N 门课程」提示）
     */
    public void setRefCount(final Integer refCount) {
        this.refCount = refCount;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    public void setSections(final List<XhyTrainingSection> sections) {
        this.sections = sections;
    }

    /**
     * 创建人名称
     */
    public void setCreateUsername(final String createUsername) {
        this.createUsername = createUsername;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    /**
     * 当前用户的报名时间，来自报名人员记录
     */
    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    /**
     * 当前用户报名记录关联的请求 ID，供我的课程待支付行精准续付
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 报名二维码
     */
    public void setSignUpCode(final String signUpCode) {
        this.signUpCode = signUpCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpTrainingCourse)) return false;
        final ZpTrainingCourse other = (ZpTrainingCourse) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$isPackage = this.getIsPackage();
        final Object other$isPackage = other.getIsPackage();
        if (this$isPackage == null ? other$isPackage != null : !this$isPackage.equals(other$isPackage)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$needMember = this.getNeedMember();
        final Object other$needMember = other.getNeedMember();
        if (this$needMember == null ? other$needMember != null : !this$needMember.equals(other$needMember)) return false;
        final Object this$fastForwardForbidden = this.getFastForwardForbidden();
        final Object other$fastForwardForbidden = other.getFastForwardForbidden();
        if (this$fastForwardForbidden == null ? other$fastForwardForbidden != null : !this$fastForwardForbidden.equals(other$fastForwardForbidden)) return false;
        final Object this$passedForbiddenView = this.getPassedForbiddenView();
        final Object other$passedForbiddenView = other.getPassedForbiddenView();
        if (this$passedForbiddenView == null ? other$passedForbiddenView != null : !this$passedForbiddenView.equals(other$passedForbiddenView)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$learnedLimit = this.getLearnedLimit();
        final Object other$learnedLimit = other.getLearnedLimit();
        if (this$learnedLimit == null ? other$learnedLimit != null : !this$learnedLimit.equals(other$learnedLimit)) return false;
        final Object this$independentManage = this.getIndependentManage();
        final Object other$independentManage = other.getIndependentManage();
        if (this$independentManage == null ? other$independentManage != null : !this$independentManage.equals(other$independentManage)) return false;
        final Object this$createUserId = this.getCreateUserId();
        final Object other$createUserId = other.getCreateUserId();
        if (this$createUserId == null ? other$createUserId != null : !this$createUserId.equals(other$createUserId)) return false;
        final Object this$trainingType = this.getTrainingType();
        final Object other$trainingType = other.getTrainingType();
        if (this$trainingType == null ? other$trainingType != null : !this$trainingType.equals(other$trainingType)) return false;
        final Object this$classHourYear = this.getClassHourYear();
        final Object other$classHourYear = other.getClassHourYear();
        if (this$classHourYear == null ? other$classHourYear != null : !this$classHourYear.equals(other$classHourYear)) return false;
        final Object this$contentSourceId = this.getContentSourceId();
        final Object other$contentSourceId = other.getContentSourceId();
        if (this$contentSourceId == null ? other$contentSourceId != null : !this$contentSourceId.equals(other$contentSourceId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$payNum = this.getPayNum();
        final Object other$payNum = other.getPayNum();
        if (this$payNum == null ? other$payNum != null : !this$payNum.equals(other$payNum)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$payed = this.getPayed();
        final Object other$payed = other.getPayed();
        if (this$payed == null ? other$payed != null : !this$payed.equals(other$payed)) return false;
        final Object this$examinationPassed = this.getExaminationPassed();
        final Object other$examinationPassed = other.getExaminationPassed();
        if (this$examinationPassed == null ? other$examinationPassed != null : !this$examinationPassed.equals(other$examinationPassed)) return false;
        final Object this$tuId = this.getTuId();
        final Object other$tuId = other.getTuId();
        if (this$tuId == null ? other$tuId != null : !this$tuId.equals(other$tuId)) return false;
        final Object this$examResultId = this.getExamResultId();
        final Object other$examResultId = other.getExamResultId();
        if (this$examResultId == null ? other$examResultId != null : !this$examResultId.equals(other$examResultId)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$totalHours = this.getTotalHours();
        final Object other$totalHours = other.getTotalHours();
        if (this$totalHours == null ? other$totalHours != null : !this$totalHours.equals(other$totalHours)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$resitEnable = this.getResitEnable();
        final Object other$resitEnable = other.getResitEnable();
        if (this$resitEnable == null ? other$resitEnable != null : !this$resitEnable.equals(other$resitEnable)) return false;
        final Object this$refCount = this.getRefCount();
        final Object other$refCount = other.getRefCount();
        if (this$refCount == null ? other$refCount != null : !this$refCount.equals(other$refCount)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$adminUserList = this.getAdminUserList();
        final Object other$adminUserList = other.getAdminUserList();
        if (this$adminUserList == null ? other$adminUserList != null : !this$adminUserList.equals(other$adminUserList)) return false;
        final Object this$needClassHours = this.getNeedClassHours();
        final Object other$needClassHours = other.getNeedClassHours();
        if (this$needClassHours == null ? other$needClassHours != null : !this$needClassHours.equals(other$needClassHours)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$noMemberFee = this.getNoMemberFee();
        final Object other$noMemberFee = other.getNoMemberFee();
        if (this$noMemberFee == null ? other$noMemberFee != null : !this$noMemberFee.equals(other$noMemberFee)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$feeRemark = this.getFeeRemark();
        final Object other$feeRemark = other.getFeeRemark();
        if (this$feeRemark == null ? other$feeRemark != null : !this$feeRemark.equals(other$feeRemark)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        final Object this$feeList = this.getFeeList();
        final Object other$feeList = other.getFeeList();
        if (this$feeList == null ? other$feeList != null : !this$feeList.equals(other$feeList)) return false;
        final Object this$contentSourceTitle = this.getContentSourceTitle();
        final Object other$contentSourceTitle = other.getContentSourceTitle();
        if (this$contentSourceTitle == null ? other$contentSourceTitle != null : !this$contentSourceTitle.equals(other$contentSourceTitle)) return false;
        final Object this$sections = this.getSections();
        final Object other$sections = other.getSections();
        if (this$sections == null ? other$sections != null : !this$sections.equals(other$sections)) return false;
        final Object this$createUsername = this.getCreateUsername();
        final Object other$createUsername = other.getCreateUsername();
        if (this$createUsername == null ? other$createUsername != null : !this$createUsername.equals(other$createUsername)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$signUpCode = this.getSignUpCode();
        final Object other$signUpCode = other.getSignUpCode();
        if (this$signUpCode == null ? other$signUpCode != null : !this$signUpCode.equals(other$signUpCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpTrainingCourse;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $isPackage = this.getIsPackage();
        result = result * PRIME + ($isPackage == null ? 43 : $isPackage.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $needMember = this.getNeedMember();
        result = result * PRIME + ($needMember == null ? 43 : $needMember.hashCode());
        final Object $fastForwardForbidden = this.getFastForwardForbidden();
        result = result * PRIME + ($fastForwardForbidden == null ? 43 : $fastForwardForbidden.hashCode());
        final Object $passedForbiddenView = this.getPassedForbiddenView();
        result = result * PRIME + ($passedForbiddenView == null ? 43 : $passedForbiddenView.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $learnedLimit = this.getLearnedLimit();
        result = result * PRIME + ($learnedLimit == null ? 43 : $learnedLimit.hashCode());
        final Object $independentManage = this.getIndependentManage();
        result = result * PRIME + ($independentManage == null ? 43 : $independentManage.hashCode());
        final Object $createUserId = this.getCreateUserId();
        result = result * PRIME + ($createUserId == null ? 43 : $createUserId.hashCode());
        final Object $trainingType = this.getTrainingType();
        result = result * PRIME + ($trainingType == null ? 43 : $trainingType.hashCode());
        final Object $classHourYear = this.getClassHourYear();
        result = result * PRIME + ($classHourYear == null ? 43 : $classHourYear.hashCode());
        final Object $contentSourceId = this.getContentSourceId();
        result = result * PRIME + ($contentSourceId == null ? 43 : $contentSourceId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $payNum = this.getPayNum();
        result = result * PRIME + ($payNum == null ? 43 : $payNum.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $payed = this.getPayed();
        result = result * PRIME + ($payed == null ? 43 : $payed.hashCode());
        final Object $examinationPassed = this.getExaminationPassed();
        result = result * PRIME + ($examinationPassed == null ? 43 : $examinationPassed.hashCode());
        final Object $tuId = this.getTuId();
        result = result * PRIME + ($tuId == null ? 43 : $tuId.hashCode());
        final Object $examResultId = this.getExamResultId();
        result = result * PRIME + ($examResultId == null ? 43 : $examResultId.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $totalHours = this.getTotalHours();
        result = result * PRIME + ($totalHours == null ? 43 : $totalHours.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $resitEnable = this.getResitEnable();
        result = result * PRIME + ($resitEnable == null ? 43 : $resitEnable.hashCode());
        final Object $refCount = this.getRefCount();
        result = result * PRIME + ($refCount == null ? 43 : $refCount.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $adminUserList = this.getAdminUserList();
        result = result * PRIME + ($adminUserList == null ? 43 : $adminUserList.hashCode());
        final Object $needClassHours = this.getNeedClassHours();
        result = result * PRIME + ($needClassHours == null ? 43 : $needClassHours.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $noMemberFee = this.getNoMemberFee();
        result = result * PRIME + ($noMemberFee == null ? 43 : $noMemberFee.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $feeRemark = this.getFeeRemark();
        result = result * PRIME + ($feeRemark == null ? 43 : $feeRemark.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        final Object $feeList = this.getFeeList();
        result = result * PRIME + ($feeList == null ? 43 : $feeList.hashCode());
        final Object $contentSourceTitle = this.getContentSourceTitle();
        result = result * PRIME + ($contentSourceTitle == null ? 43 : $contentSourceTitle.hashCode());
        final Object $sections = this.getSections();
        result = result * PRIME + ($sections == null ? 43 : $sections.hashCode());
        final Object $createUsername = this.getCreateUsername();
        result = result * PRIME + ($createUsername == null ? 43 : $createUsername.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $signUpCode = this.getSignUpCode();
        result = result * PRIME + ($signUpCode == null ? 43 : $signUpCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpTrainingCourse(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", description=" + this.getDescription() + ", examinationId=" + this.getExaminationId() + ", tagId=" + this.getTagId() + ", isPackage=" + this.getIsPackage() + ", publishStatus=" + this.getPublishStatus() + ", needMember=" + this.getNeedMember() + ", qrCode=" + this.getQrCode() + ", fastForwardForbidden=" + this.getFastForwardForbidden() + ", passedForbiddenView=" + this.getPassedForbiddenView() + ", publishTime=" + this.getPublishTime() + ", endTime=" + this.getEndTime() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", learnedLimit=" + this.getLearnedLimit() + ", independentManage=" + this.getIndependentManage() + ", createUserId=" + this.getCreateUserId() + ", adminUserList=" + this.getAdminUserList() + ", needClassHours=" + this.getNeedClassHours() + ", trainingType=" + this.getTrainingType() + ", classHourYear=" + this.getClassHourYear() + ", contentSourceId=" + this.getContentSourceId() + ", certId=" + this.getCertId() + ", payNum=" + this.getPayNum() + ", viewCount=" + this.getViewCount() + ", registerCount=" + this.getRegisterCount() + ", payed=" + this.getPayed() + ", expireTime=" + this.getExpireTime() + ", certName=" + this.getCertName() + ", examinationPassed=" + this.getExaminationPassed() + ", tuId=" + this.getTuId() + ", examResultId=" + this.getExamResultId() + ", classHours=" + this.getClassHours() + ", totalHours=" + this.getTotalHours() + ", fee=" + this.getFee() + ", noMemberFee=" + this.getNoMemberFee() + ", feeDesc=" + this.getFeeDesc() + ", feeRemark=" + this.getFeeRemark() + ", signUpInfo=" + this.getSignUpInfo() + ", feeList=" + this.getFeeList() + ", suId=" + this.getSuId() + ", resitEnable=" + this.getResitEnable() + ", contentSourceTitle=" + this.getContentSourceTitle() + ", refCount=" + this.getRefCount() + ", pointRuleId=" + this.getPointRuleId() + ", sections=" + this.getSections() + ", createUsername=" + this.getCreateUsername() + ", registrationStatus=" + this.getRegistrationStatus() + ", registrationTime=" + this.getRegistrationTime() + ", requestId=" + this.getRequestId() + ", signUpCode=" + this.getSignUpCode() + ")";
    }
}
