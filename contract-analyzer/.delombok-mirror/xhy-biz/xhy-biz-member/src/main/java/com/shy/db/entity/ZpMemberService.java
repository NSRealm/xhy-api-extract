package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.annotation.SecCheck;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.itfc.HasSort;
import com.shy.common.itfc.ListView;
import com.shy.common.process.ProcessUserGroupBo;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.MemberConsultDto;
import io.swagger.v3.oas.annotations.media.Schema;
import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_member_service`")
public class ZpMemberService implements Serializable, HasSort<Integer>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    @JsonView(ListView.class)
    private Integer id;
    @Column(name = "`sh_id`")
    @JsonView(ListView.class)
    private Integer shId;
    @Column(name = "`content_id`")
    private Long contentId;
    //cos文章链接
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    @Column(name = "`admin_id`")
    @JsonView(ListView.class)
    private Long adminId;
    /**
     * 接待人用户组id
     */
    @Column(name = "`receptionist_group_id`")
    @JsonView(ListView.class)
    private Long receptionistGroupId;
    /**
     * 管理员类型 (1): 显示"接待人"选择框，可选择具体管理员
     * 用户组类型 (2): 显示"接待组"选择框，可选择具体用户组
     * 单位会员类型 (3): 无需选择具体对象，自动设置接待人为"单位会员"
     * 挂载类型 (4): 无需选择具体对象，自动设置接待人为"挂载"
     */
    @Column(name = "`receptionist_type`")
    @JsonView(ListView.class)
    private Integer receptionistType;
    /**
     * 图标
     */
    @Column(name = "`service_logo`")
    @JsonView(ListView.class)
    private String serviceLogo;
    /**
     * 服务窗口小程序码，由服务端按需生成后保存
     */
    @Column(name = "`qr_code`")
    @JsonView(ListView.class)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String qrCode;
    /**
     * 服务类型
     */
    @Column(name = "`service_type`")
    @NotNull(groups = Valid.Create.class, message = "serviceType can\'t be null!")
    @JsonView(ListView.class)
    private Integer serviceType;
    @Column(name = "`form_id`")
    @JsonView(ListView.class)
    private Long formId;
    /**
     * 服务类型
     */
    @Column(name = "`service_title`")
    @NotBlank(groups = Valid.Create.class, message = "serviceTitle can\'t be null!")
    @SecCheck
    @JsonView(ListView.class)
    private String serviceTitle;
    @Column(name = "`service_content`")
    @SecCheck
    @JsonView(ListView.class)
    private String serviceContent;
    /**
     * 服务时间
     */
    @Column(name = "`service_time`")
    @NotBlank(groups = Valid.Create.class, message = "serviceTime can\'t be null!")
    @JsonView(ListView.class)
    private String serviceTime;
    @Column(name = "`submit_time_config`")
    @Schema(description = "咨询提交时间JSON，未配置时不限时；mode为unlimited/daily/weekdays/custom，rules按星期和HH:mm时段配置")
    private String submitTimeConfig;
    @Transient
    private Boolean submitAllowed;
    @Transient
    private String submitTimeText;
    @Transient
    private String submitUnavailableReason;
    /**
     * 接待员
     */
    @Column(name = "`receptionist`")
    @JsonView(ListView.class)
    private String receptionist;
    /**
     * 是否显示接待员 1: 显示 0: 不显示
     */
    @Column(name = "`show_receptionist`")
    private Boolean showReceptionist;
    /**
     * 接待员手机号
     */
    @Column(name = "`mobile`")
    private String mobile;
    /**
     * 上线状态
     */
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    /**
     * 上线状态
     */
    @Column(name = "`show_mobile`")
    private Boolean showMobile;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 提交按钮名称
     */
    @Column(name = "`submit_name`")
    private String submitName;
    /**
     * 是否允许多次提问
     */
    @Column(name = "`allow_multiple`")
    private Boolean allowMultiple;
    /**
     */
    @Transient
    private String content;
    /**
     * 服务名
     */
    @Transient
    @JsonView(ListView.class)
    private String serviceName;
    @Transient
    private List<XhyFormField> questionList;
    @Transient
    private Boolean hasQuestion = false;
    private static final long serialVersionUID = 1L;
    /**
     * 精选咨询问答
     */
    @Transient
    @Schema(description = "精选咨询问答")
    private List<MemberConsultDto> qualityConsults;
    /**
     * 用户组信息
     */
    @Transient
    @Schema(description = "用户组信息")
    private ProcessUserGroupBo userGroupBo;

    public Long getQuestionnaireId() {
        return formId;
    }

    public String articleContent() {
        return ArticleContentUtil.getFullContent(contentUrl, getShId(), getContentId(), ArticleTypeEnum.MEMBER_SERVICE, getUpdateTime());
    }

    public ZpMemberService() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 接待人用户组id
     */
    public Long getReceptionistGroupId() {
        return this.receptionistGroupId;
    }

    /**
     * 管理员类型 (1): 显示"接待人"选择框，可选择具体管理员
     * 用户组类型 (2): 显示"接待组"选择框，可选择具体用户组
     * 单位会员类型 (3): 无需选择具体对象，自动设置接待人为"单位会员"
     * 挂载类型 (4): 无需选择具体对象，自动设置接待人为"挂载"
     */
    public Integer getReceptionistType() {
        return this.receptionistType;
    }

    /**
     * 图标
     */
    public String getServiceLogo() {
        return this.serviceLogo;
    }

    /**
     * 服务窗口小程序码，由服务端按需生成后保存
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 服务类型
     */
    public Integer getServiceType() {
        return this.serviceType;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 服务类型
     */
    public String getServiceTitle() {
        return this.serviceTitle;
    }

    public String getServiceContent() {
        return this.serviceContent;
    }

    /**
     * 服务时间
     */
    public String getServiceTime() {
        return this.serviceTime;
    }

    public String getSubmitTimeConfig() {
        return this.submitTimeConfig;
    }

    public Boolean getSubmitAllowed() {
        return this.submitAllowed;
    }

    public String getSubmitTimeText() {
        return this.submitTimeText;
    }

    public String getSubmitUnavailableReason() {
        return this.submitUnavailableReason;
    }

    /**
     * 接待员
     */
    public String getReceptionist() {
        return this.receptionist;
    }

    /**
     * 是否显示接待员 1: 显示 0: 不显示
     */
    public Boolean getShowReceptionist() {
        return this.showReceptionist;
    }

    /**
     * 接待员手机号
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 上线状态
     */
    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 上线状态
     */
    public Boolean getShowMobile() {
        return this.showMobile;
    }

    /**
     * 排序号
     */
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

    /**
     * 提交按钮名称
     */
    public String getSubmitName() {
        return this.submitName;
    }

    /**
     * 是否允许多次提问
     */
    public Boolean getAllowMultiple() {
        return this.allowMultiple;
    }

    /**
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 服务名
     */
    public String getServiceName() {
        return this.serviceName;
    }

    public List<XhyFormField> getQuestionList() {
        return this.questionList;
    }

    public Boolean getHasQuestion() {
        return this.hasQuestion;
    }

    /**
     * 精选咨询问答
     */
    public List<MemberConsultDto> getQualityConsults() {
        return this.qualityConsults;
    }

    /**
     * 用户组信息
     */
    public ProcessUserGroupBo getUserGroupBo() {
        return this.userGroupBo;
    }

    @JsonView(ListView.class)
    public void setId(final Integer id) {
        this.id = id;
    }

    @JsonView(ListView.class)
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    @JsonView(ListView.class)
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 接待人用户组id
     */
    @JsonView(ListView.class)
    public void setReceptionistGroupId(final Long receptionistGroupId) {
        this.receptionistGroupId = receptionistGroupId;
    }

    /**
     * 管理员类型 (1): 显示"接待人"选择框，可选择具体管理员
     * 用户组类型 (2): 显示"接待组"选择框，可选择具体用户组
     * 单位会员类型 (3): 无需选择具体对象，自动设置接待人为"单位会员"
     * 挂载类型 (4): 无需选择具体对象，自动设置接待人为"挂载"
     */
    @JsonView(ListView.class)
    public void setReceptionistType(final Integer receptionistType) {
        this.receptionistType = receptionistType;
    }

    /**
     * 图标
     */
    @JsonView(ListView.class)
    public void setServiceLogo(final String serviceLogo) {
        this.serviceLogo = serviceLogo;
    }

    /**
     * 服务窗口小程序码，由服务端按需生成后保存
     */
    @JsonView(ListView.class)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 服务类型
     */
    @JsonView(ListView.class)
    public void setServiceType(final Integer serviceType) {
        this.serviceType = serviceType;
    }

    @JsonView(ListView.class)
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 服务类型
     */
    @JsonView(ListView.class)
    public void setServiceTitle(final String serviceTitle) {
        this.serviceTitle = serviceTitle;
    }

    @JsonView(ListView.class)
    public void setServiceContent(final String serviceContent) {
        this.serviceContent = serviceContent;
    }

    /**
     * 服务时间
     */
    @JsonView(ListView.class)
    public void setServiceTime(final String serviceTime) {
        this.serviceTime = serviceTime;
    }

    public void setSubmitTimeConfig(final String submitTimeConfig) {
        this.submitTimeConfig = submitTimeConfig;
    }

    public void setSubmitAllowed(final Boolean submitAllowed) {
        this.submitAllowed = submitAllowed;
    }

    public void setSubmitTimeText(final String submitTimeText) {
        this.submitTimeText = submitTimeText;
    }

    public void setSubmitUnavailableReason(final String submitUnavailableReason) {
        this.submitUnavailableReason = submitUnavailableReason;
    }

    /**
     * 接待员
     */
    @JsonView(ListView.class)
    public void setReceptionist(final String receptionist) {
        this.receptionist = receptionist;
    }

    /**
     * 是否显示接待员 1: 显示 0: 不显示
     */
    public void setShowReceptionist(final Boolean showReceptionist) {
        this.showReceptionist = showReceptionist;
    }

    /**
     * 接待员手机号
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 上线状态
     */
    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 上线状态
     */
    public void setShowMobile(final Boolean showMobile) {
        this.showMobile = showMobile;
    }

    /**
     * 排序号
     */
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

    /**
     * 提交按钮名称
     */
    public void setSubmitName(final String submitName) {
        this.submitName = submitName;
    }

    /**
     * 是否允许多次提问
     */
    public void setAllowMultiple(final Boolean allowMultiple) {
        this.allowMultiple = allowMultiple;
    }

    /**
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 服务名
     */
    @JsonView(ListView.class)
    public void setServiceName(final String serviceName) {
        this.serviceName = serviceName;
    }

    public void setQuestionList(final List<XhyFormField> questionList) {
        this.questionList = questionList;
    }

    public void setHasQuestion(final Boolean hasQuestion) {
        this.hasQuestion = hasQuestion;
    }

    /**
     * 精选咨询问答
     */
    public void setQualityConsults(final List<MemberConsultDto> qualityConsults) {
        this.qualityConsults = qualityConsults;
    }

    /**
     * 用户组信息
     */
    public void setUserGroupBo(final ProcessUserGroupBo userGroupBo) {
        this.userGroupBo = userGroupBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemberService)) return false;
        final ZpMemberService other = (ZpMemberService) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$receptionistGroupId = this.getReceptionistGroupId();
        final Object other$receptionistGroupId = other.getReceptionistGroupId();
        if (this$receptionistGroupId == null ? other$receptionistGroupId != null : !this$receptionistGroupId.equals(other$receptionistGroupId)) return false;
        final Object this$receptionistType = this.getReceptionistType();
        final Object other$receptionistType = other.getReceptionistType();
        if (this$receptionistType == null ? other$receptionistType != null : !this$receptionistType.equals(other$receptionistType)) return false;
        final Object this$serviceType = this.getServiceType();
        final Object other$serviceType = other.getServiceType();
        if (this$serviceType == null ? other$serviceType != null : !this$serviceType.equals(other$serviceType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$submitAllowed = this.getSubmitAllowed();
        final Object other$submitAllowed = other.getSubmitAllowed();
        if (this$submitAllowed == null ? other$submitAllowed != null : !this$submitAllowed.equals(other$submitAllowed)) return false;
        final Object this$showReceptionist = this.getShowReceptionist();
        final Object other$showReceptionist = other.getShowReceptionist();
        if (this$showReceptionist == null ? other$showReceptionist != null : !this$showReceptionist.equals(other$showReceptionist)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$showMobile = this.getShowMobile();
        final Object other$showMobile = other.getShowMobile();
        if (this$showMobile == null ? other$showMobile != null : !this$showMobile.equals(other$showMobile)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$allowMultiple = this.getAllowMultiple();
        final Object other$allowMultiple = other.getAllowMultiple();
        if (this$allowMultiple == null ? other$allowMultiple != null : !this$allowMultiple.equals(other$allowMultiple)) return false;
        final Object this$hasQuestion = this.getHasQuestion();
        final Object other$hasQuestion = other.getHasQuestion();
        if (this$hasQuestion == null ? other$hasQuestion != null : !this$hasQuestion.equals(other$hasQuestion)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$serviceLogo = this.getServiceLogo();
        final Object other$serviceLogo = other.getServiceLogo();
        if (this$serviceLogo == null ? other$serviceLogo != null : !this$serviceLogo.equals(other$serviceLogo)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$serviceTitle = this.getServiceTitle();
        final Object other$serviceTitle = other.getServiceTitle();
        if (this$serviceTitle == null ? other$serviceTitle != null : !this$serviceTitle.equals(other$serviceTitle)) return false;
        final Object this$serviceContent = this.getServiceContent();
        final Object other$serviceContent = other.getServiceContent();
        if (this$serviceContent == null ? other$serviceContent != null : !this$serviceContent.equals(other$serviceContent)) return false;
        final Object this$serviceTime = this.getServiceTime();
        final Object other$serviceTime = other.getServiceTime();
        if (this$serviceTime == null ? other$serviceTime != null : !this$serviceTime.equals(other$serviceTime)) return false;
        final Object this$submitTimeConfig = this.getSubmitTimeConfig();
        final Object other$submitTimeConfig = other.getSubmitTimeConfig();
        if (this$submitTimeConfig == null ? other$submitTimeConfig != null : !this$submitTimeConfig.equals(other$submitTimeConfig)) return false;
        final Object this$submitTimeText = this.getSubmitTimeText();
        final Object other$submitTimeText = other.getSubmitTimeText();
        if (this$submitTimeText == null ? other$submitTimeText != null : !this$submitTimeText.equals(other$submitTimeText)) return false;
        final Object this$submitUnavailableReason = this.getSubmitUnavailableReason();
        final Object other$submitUnavailableReason = other.getSubmitUnavailableReason();
        if (this$submitUnavailableReason == null ? other$submitUnavailableReason != null : !this$submitUnavailableReason.equals(other$submitUnavailableReason)) return false;
        final Object this$receptionist = this.getReceptionist();
        final Object other$receptionist = other.getReceptionist();
        if (this$receptionist == null ? other$receptionist != null : !this$receptionist.equals(other$receptionist)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$submitName = this.getSubmitName();
        final Object other$submitName = other.getSubmitName();
        if (this$submitName == null ? other$submitName != null : !this$submitName.equals(other$submitName)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$serviceName = this.getServiceName();
        final Object other$serviceName = other.getServiceName();
        if (this$serviceName == null ? other$serviceName != null : !this$serviceName.equals(other$serviceName)) return false;
        final Object this$questionList = this.getQuestionList();
        final Object other$questionList = other.getQuestionList();
        if (this$questionList == null ? other$questionList != null : !this$questionList.equals(other$questionList)) return false;
        final Object this$qualityConsults = this.getQualityConsults();
        final Object other$qualityConsults = other.getQualityConsults();
        if (this$qualityConsults == null ? other$qualityConsults != null : !this$qualityConsults.equals(other$qualityConsults)) return false;
        final Object this$userGroupBo = this.getUserGroupBo();
        final Object other$userGroupBo = other.getUserGroupBo();
        if (this$userGroupBo == null ? other$userGroupBo != null : !this$userGroupBo.equals(other$userGroupBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemberService;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $receptionistGroupId = this.getReceptionistGroupId();
        result = result * PRIME + ($receptionistGroupId == null ? 43 : $receptionistGroupId.hashCode());
        final Object $receptionistType = this.getReceptionistType();
        result = result * PRIME + ($receptionistType == null ? 43 : $receptionistType.hashCode());
        final Object $serviceType = this.getServiceType();
        result = result * PRIME + ($serviceType == null ? 43 : $serviceType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $submitAllowed = this.getSubmitAllowed();
        result = result * PRIME + ($submitAllowed == null ? 43 : $submitAllowed.hashCode());
        final Object $showReceptionist = this.getShowReceptionist();
        result = result * PRIME + ($showReceptionist == null ? 43 : $showReceptionist.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $showMobile = this.getShowMobile();
        result = result * PRIME + ($showMobile == null ? 43 : $showMobile.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $allowMultiple = this.getAllowMultiple();
        result = result * PRIME + ($allowMultiple == null ? 43 : $allowMultiple.hashCode());
        final Object $hasQuestion = this.getHasQuestion();
        result = result * PRIME + ($hasQuestion == null ? 43 : $hasQuestion.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $serviceLogo = this.getServiceLogo();
        result = result * PRIME + ($serviceLogo == null ? 43 : $serviceLogo.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $serviceTitle = this.getServiceTitle();
        result = result * PRIME + ($serviceTitle == null ? 43 : $serviceTitle.hashCode());
        final Object $serviceContent = this.getServiceContent();
        result = result * PRIME + ($serviceContent == null ? 43 : $serviceContent.hashCode());
        final Object $serviceTime = this.getServiceTime();
        result = result * PRIME + ($serviceTime == null ? 43 : $serviceTime.hashCode());
        final Object $submitTimeConfig = this.getSubmitTimeConfig();
        result = result * PRIME + ($submitTimeConfig == null ? 43 : $submitTimeConfig.hashCode());
        final Object $submitTimeText = this.getSubmitTimeText();
        result = result * PRIME + ($submitTimeText == null ? 43 : $submitTimeText.hashCode());
        final Object $submitUnavailableReason = this.getSubmitUnavailableReason();
        result = result * PRIME + ($submitUnavailableReason == null ? 43 : $submitUnavailableReason.hashCode());
        final Object $receptionist = this.getReceptionist();
        result = result * PRIME + ($receptionist == null ? 43 : $receptionist.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $submitName = this.getSubmitName();
        result = result * PRIME + ($submitName == null ? 43 : $submitName.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $serviceName = this.getServiceName();
        result = result * PRIME + ($serviceName == null ? 43 : $serviceName.hashCode());
        final Object $questionList = this.getQuestionList();
        result = result * PRIME + ($questionList == null ? 43 : $questionList.hashCode());
        final Object $qualityConsults = this.getQualityConsults();
        result = result * PRIME + ($qualityConsults == null ? 43 : $qualityConsults.hashCode());
        final Object $userGroupBo = this.getUserGroupBo();
        result = result * PRIME + ($userGroupBo == null ? 43 : $userGroupBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemberService(id=" + this.getId() + ", shId=" + this.getShId() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", adminId=" + this.getAdminId() + ", receptionistGroupId=" + this.getReceptionistGroupId() + ", receptionistType=" + this.getReceptionistType() + ", serviceLogo=" + this.getServiceLogo() + ", qrCode=" + this.getQrCode() + ", serviceType=" + this.getServiceType() + ", formId=" + this.getFormId() + ", serviceTitle=" + this.getServiceTitle() + ", serviceContent=" + this.getServiceContent() + ", serviceTime=" + this.getServiceTime() + ", submitTimeConfig=" + this.getSubmitTimeConfig() + ", submitAllowed=" + this.getSubmitAllowed() + ", submitTimeText=" + this.getSubmitTimeText() + ", submitUnavailableReason=" + this.getSubmitUnavailableReason() + ", receptionist=" + this.getReceptionist() + ", showReceptionist=" + this.getShowReceptionist() + ", mobile=" + this.getMobile() + ", publishStatus=" + this.getPublishStatus() + ", showMobile=" + this.getShowMobile() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", submitName=" + this.getSubmitName() + ", allowMultiple=" + this.getAllowMultiple() + ", content=" + this.getContent() + ", serviceName=" + this.getServiceName() + ", questionList=" + this.getQuestionList() + ", hasQuestion=" + this.getHasQuestion() + ", qualityConsults=" + this.getQualityConsults() + ", userGroupBo=" + this.getUserGroupBo() + ")";
    }
}
