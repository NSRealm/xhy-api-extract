package com.shy.db.entity;

import com.shy.common.annotation.Desensitization;
import com.shy.common.annotation.SecCheck;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.DisposeJobName;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_supply_demand`")
public class ZpSupplyDemand implements Serializable, DisposeJobName {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id不能为空！")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 用户id
     */
    @Column(name = "`user_id`")
    @NotNull(groups = Valid.Create.class, message = "用户id不能为空！")
    private Long userId;
    /**
     * 用户名称
     */
    @Column(name = "`user_name`")
    private String username;
    /**
     * 联系方式
     */
    @Column(name = "`phone`")
    @NotBlank(groups = Valid.Create.class, message = "联系方式不能为空！")
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String phone;
    /**
     * 职位
     */
    @Column(name = "`job_name`")
    private String jobName;
    /**
     * 供需类型  0 需求  1供应 2 项目
     */
    @Column(name = "`type`")
    @NotNull(groups = Valid.Create.class, message = "供需类型不能为空！")
    private Integer type;
    /**
     * 供需标题
     */
    @Column(name = "`title`")
    @NotNull(groups = Valid.Create.class, message = "供需标题不能为空！")
    @SecCheck
    private String title;
    /**
     * 供需配图
     */
    @Column(name = "`thumb_img`")
    @NotNull(groups = Valid.Create.class, message = "供需配图不能为空！")
    private String thumbImg;
    /**
     * 供需内容
     */
    @Column(name = "`content`")
    @NotNull(groups = Valid.Create.class, message = "供需内容不能为空！")
    @SecCheck
    private String content;
    /**
     * 供需标签
     */
    @Column(name = "`tags`")
    private String tags;
    /**
     * 企业(单位)名称
     */
    @Column(name = "`company_name`")
    private String companyName;
    /**
     * 审核 -1未通过 0未审核 1审核通过
     */
    @Column(name = "`audit`")
    private Byte audit;
    /**
     * 置顶
     */
    @Column(name = "`on_top`")
    private Boolean onTop;
    /**
     * 上线状态 0 下线 1上线
     */
    @Column(name = "`online`")
    private Boolean online;
    /**
     * 供需发布时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 发布时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 供需修改时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除  0未删除  1已删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 创建人
     */
    @Column(name = "`create_user`")
    private String createUser;
    /**
     * 显示的发布人
     */
    @Column(name = "`displayed_publisher`")
    private String displayedPublisher;
    /**
     * 修改人
     */
    @Column(name = "`update_user`")
    private String updateUser;
    @Column(name = "view_count")
    private Integer viewCount;
    @Column(name = "view_display")
    private Integer viewDisplay;
    @Column(name = "message_count")
    private Integer messageCount;
    @Column(name = "tel_count")
    private Integer telCount;
    @Column(name = "callable")
    private Boolean callable;
    @Column(name = "expire_time")
    private Date expireTime;
    /**
     * 供求二维码
     */
    @Column(name = "qr_code")
    private String qrCode;
    /**
     * 咨询模式 1 联系发布人 2 联系秘书处
     */
    @Column(name = "consult_model")
    private Integer consultModel;
    @Transient
    private String tagNames;
    /**
     * 这个供需是否过期  true过期 false没过期
     */
    @Transient
    private Boolean isExpire = false;
    /**
     * 供需分类分类所有id
     */
    @Transient
    private String supplyTagIds;
    /**
     * 供求底部按钮文字
     */
    @Transient
    private String btnText;
    /**
     * 展开全文部分提示语
     */
    @Transient
    private String unfoldText;
    @Transient
    private Integer memberType;
    @Transient
    private Long categorySn;
    @Transient
    private String memberName;

    /**
     * @return userName
     */
    public String getUserName() {
        return username;
    }

    @Override
    public void setMobile(String mobile) {
        this.phone = mobile;
    }

    public ZpSupplyDemand() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 联系方式
     */
    public String getPhone() {
        return this.phone;
    }

    /**
     * 职位
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 供需类型  0 需求  1供应 2 项目
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 供需标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 供需配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 供需内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 供需标签
     */
    public String getTags() {
        return this.tags;
    }

    /**
     * 企业(单位)名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 审核 -1未通过 0未审核 1审核通过
     */
    public Byte getAudit() {
        return this.audit;
    }

    /**
     * 置顶
     */
    public Boolean getOnTop() {
        return this.onTop;
    }

    /**
     * 上线状态 0 下线 1上线
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 供需发布时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 供需修改时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除  0未删除  1已删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 创建人
     */
    public String getCreateUser() {
        return this.createUser;
    }

    /**
     * 显示的发布人
     */
    public String getDisplayedPublisher() {
        return this.displayedPublisher;
    }

    /**
     * 修改人
     */
    public String getUpdateUser() {
        return this.updateUser;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public Integer getViewDisplay() {
        return this.viewDisplay;
    }

    public Integer getMessageCount() {
        return this.messageCount;
    }

    public Integer getTelCount() {
        return this.telCount;
    }

    public Boolean getCallable() {
        return this.callable;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 供求二维码
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 咨询模式 1 联系发布人 2 联系秘书处
     */
    public Integer getConsultModel() {
        return this.consultModel;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    /**
     * 这个供需是否过期  true过期 false没过期
     */
    public Boolean getIsExpire() {
        return this.isExpire;
    }

    /**
     * 供需分类分类所有id
     */
    public String getSupplyTagIds() {
        return this.supplyTagIds;
    }

    /**
     * 供求底部按钮文字
     */
    public String getBtnText() {
        return this.btnText;
    }

    /**
     * 展开全文部分提示语
     */
    public String getUnfoldText() {
        return this.unfoldText;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Long getCategorySn() {
        return this.categorySn;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 用户id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 用户名称
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 联系方式
     */
    public void setPhone(final String phone) {
        this.phone = phone;
    }

    /**
     * 职位
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 供需类型  0 需求  1供应 2 项目
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 供需标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 供需配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 供需内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 供需标签
     */
    public void setTags(final String tags) {
        this.tags = tags;
    }

    /**
     * 企业(单位)名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 审核 -1未通过 0未审核 1审核通过
     */
    public void setAudit(final Byte audit) {
        this.audit = audit;
    }

    /**
     * 置顶
     */
    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    /**
     * 上线状态 0 下线 1上线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 供需发布时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 供需修改时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除  0未删除  1已删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 创建人
     */
    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    /**
     * 显示的发布人
     */
    public void setDisplayedPublisher(final String displayedPublisher) {
        this.displayedPublisher = displayedPublisher;
    }

    /**
     * 修改人
     */
    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    public void setViewDisplay(final Integer viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    public void setMessageCount(final Integer messageCount) {
        this.messageCount = messageCount;
    }

    public void setTelCount(final Integer telCount) {
        this.telCount = telCount;
    }

    public void setCallable(final Boolean callable) {
        this.callable = callable;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 供求二维码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 咨询模式 1 联系发布人 2 联系秘书处
     */
    public void setConsultModel(final Integer consultModel) {
        this.consultModel = consultModel;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    /**
     * 这个供需是否过期  true过期 false没过期
     */
    public void setIsExpire(final Boolean isExpire) {
        this.isExpire = isExpire;
    }

    /**
     * 供需分类分类所有id
     */
    public void setSupplyTagIds(final String supplyTagIds) {
        this.supplyTagIds = supplyTagIds;
    }

    /**
     * 供求底部按钮文字
     */
    public void setBtnText(final String btnText) {
        this.btnText = btnText;
    }

    /**
     * 展开全文部分提示语
     */
    public void setUnfoldText(final String unfoldText) {
        this.unfoldText = unfoldText;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setCategorySn(final Long categorySn) {
        this.categorySn = categorySn;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpSupplyDemand)) return false;
        final ZpSupplyDemand other = (ZpSupplyDemand) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$audit = this.getAudit();
        final Object other$audit = other.getAudit();
        if (this$audit == null ? other$audit != null : !this$audit.equals(other$audit)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$viewDisplay = this.getViewDisplay();
        final Object other$viewDisplay = other.getViewDisplay();
        if (this$viewDisplay == null ? other$viewDisplay != null : !this$viewDisplay.equals(other$viewDisplay)) return false;
        final Object this$messageCount = this.getMessageCount();
        final Object other$messageCount = other.getMessageCount();
        if (this$messageCount == null ? other$messageCount != null : !this$messageCount.equals(other$messageCount)) return false;
        final Object this$telCount = this.getTelCount();
        final Object other$telCount = other.getTelCount();
        if (this$telCount == null ? other$telCount != null : !this$telCount.equals(other$telCount)) return false;
        final Object this$callable = this.getCallable();
        final Object other$callable = other.getCallable();
        if (this$callable == null ? other$callable != null : !this$callable.equals(other$callable)) return false;
        final Object this$consultModel = this.getConsultModel();
        final Object other$consultModel = other.getConsultModel();
        if (this$consultModel == null ? other$consultModel != null : !this$consultModel.equals(other$consultModel)) return false;
        final Object this$isExpire = this.getIsExpire();
        final Object other$isExpire = other.getIsExpire();
        if (this$isExpire == null ? other$isExpire != null : !this$isExpire.equals(other$isExpire)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$username = this.getUserName();
        final Object other$username = other.getUserName();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$phone = this.getPhone();
        final Object other$phone = other.getPhone();
        if (this$phone == null ? other$phone != null : !this$phone.equals(other$phone)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$tags = this.getTags();
        final Object other$tags = other.getTags();
        if (this$tags == null ? other$tags != null : !this$tags.equals(other$tags)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$displayedPublisher = this.getDisplayedPublisher();
        final Object other$displayedPublisher = other.getDisplayedPublisher();
        if (this$displayedPublisher == null ? other$displayedPublisher != null : !this$displayedPublisher.equals(other$displayedPublisher)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        final Object this$supplyTagIds = this.getSupplyTagIds();
        final Object other$supplyTagIds = other.getSupplyTagIds();
        if (this$supplyTagIds == null ? other$supplyTagIds != null : !this$supplyTagIds.equals(other$supplyTagIds)) return false;
        final Object this$btnText = this.getBtnText();
        final Object other$btnText = other.getBtnText();
        if (this$btnText == null ? other$btnText != null : !this$btnText.equals(other$btnText)) return false;
        final Object this$unfoldText = this.getUnfoldText();
        final Object other$unfoldText = other.getUnfoldText();
        if (this$unfoldText == null ? other$unfoldText != null : !this$unfoldText.equals(other$unfoldText)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpSupplyDemand;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $audit = this.getAudit();
        result = result * PRIME + ($audit == null ? 43 : $audit.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $viewDisplay = this.getViewDisplay();
        result = result * PRIME + ($viewDisplay == null ? 43 : $viewDisplay.hashCode());
        final Object $messageCount = this.getMessageCount();
        result = result * PRIME + ($messageCount == null ? 43 : $messageCount.hashCode());
        final Object $telCount = this.getTelCount();
        result = result * PRIME + ($telCount == null ? 43 : $telCount.hashCode());
        final Object $callable = this.getCallable();
        result = result * PRIME + ($callable == null ? 43 : $callable.hashCode());
        final Object $consultModel = this.getConsultModel();
        result = result * PRIME + ($consultModel == null ? 43 : $consultModel.hashCode());
        final Object $isExpire = this.getIsExpire();
        result = result * PRIME + ($isExpire == null ? 43 : $isExpire.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $username = this.getUserName();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $phone = this.getPhone();
        result = result * PRIME + ($phone == null ? 43 : $phone.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $tags = this.getTags();
        result = result * PRIME + ($tags == null ? 43 : $tags.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $displayedPublisher = this.getDisplayedPublisher();
        result = result * PRIME + ($displayedPublisher == null ? 43 : $displayedPublisher.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        final Object $supplyTagIds = this.getSupplyTagIds();
        result = result * PRIME + ($supplyTagIds == null ? 43 : $supplyTagIds.hashCode());
        final Object $btnText = this.getBtnText();
        result = result * PRIME + ($btnText == null ? 43 : $btnText.hashCode());
        final Object $unfoldText = this.getUnfoldText();
        result = result * PRIME + ($unfoldText == null ? 43 : $unfoldText.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpSupplyDemand(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", username=" + this.getUserName() + ", phone=" + this.getPhone() + ", jobName=" + this.getJobName() + ", type=" + this.getType() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", content=" + this.getContent() + ", tags=" + this.getTags() + ", companyName=" + this.getCompanyName() + ", audit=" + this.getAudit() + ", onTop=" + this.getOnTop() + ", online=" + this.getOnline() + ", createTime=" + this.getCreateTime() + ", publishTime=" + this.getPublishTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", createUser=" + this.getCreateUser() + ", displayedPublisher=" + this.getDisplayedPublisher() + ", updateUser=" + this.getUpdateUser() + ", viewCount=" + this.getViewCount() + ", viewDisplay=" + this.getViewDisplay() + ", messageCount=" + this.getMessageCount() + ", telCount=" + this.getTelCount() + ", callable=" + this.getCallable() + ", expireTime=" + this.getExpireTime() + ", qrCode=" + this.getQrCode() + ", consultModel=" + this.getConsultModel() + ", tagNames=" + this.getTagNames() + ", isExpire=" + this.getIsExpire() + ", supplyTagIds=" + this.getSupplyTagIds() + ", btnText=" + this.getBtnText() + ", unfoldText=" + this.getUnfoldText() + ", memberType=" + this.getMemberType() + ", categorySn=" + this.getCategorySn() + ", memberName=" + this.getMemberName() + ")";
    }
}
