package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.annotation.BizField;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 产品库。只存流程属性与两个锚点字段（产品名称、产品编号），
 * 其余产品内容（配图/简介/介绍/联络人/联系方式/申请附件/三个维度/自定义字段）都在表单答案里。
 */
@Table(name = "`xhy_product_lib`")
public class XhyProductLib implements Serializable, ListColumnItem, BizFormDtoToFieldAnswer {

    public interface ListView {
    }

    @JsonView({ListView.class})
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @JsonView({ListView.class})
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    @Column(name = "`sh_id`")
    private Integer shId;
    @JsonView({ListView.class})
    @NotNull(groups = Valid.Create.class, message = "发布单位 can\'t be null!")
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 产品编号，由秘书处手工填写，同协会内唯一
     */
    @JsonView({ListView.class})
    @Column(name = "`product_no`")
    private String productNo;
    /**
     * 产品名称：固化字段，列表/审核/官网标题与搜索都依赖它
     */
    @JsonView({ListView.class})
    @NotBlank(groups = Valid.Create.class, message = "产品名称 can\'t be null!")
    @Column(name = "`product_name`")
    private String productName;
    /**
     * 审核状态：-1驳回 0待审核 1审核通过
     */
    @JsonView({ListView.class})
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 驳回原因（驳回时必填，单位可见）
     */
    @JsonView({ListView.class})
    @Column(name = "`reject_reason`")
    private String rejectReason;
    @Column(name = "`audit_user_id`")
    private Long auditUserId;
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 入库时间：审核通过时写入
     */
    @JsonView({ListView.class})
    @Column(name = "`in_time`")
    private Date inTime;
    @JsonView({ListView.class})
    @Column(name = "`online`")
    private Boolean online;
    @JsonView({ListView.class})
    @Column(name = "`on_top`")
    private Boolean onTop;
    @JsonView({ListView.class})
    @Column(name = "`view_count`")
    private Integer viewCount;
    /**
     * 发布时间：首次上线时写入
     */
    @JsonView({ListView.class})
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 来源 1单位提交 2秘书处新增
     */
    @Column(name = "`source`")
    private Integer source;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 单位名称：不落库，列表/详情 join 单位表实时取，单位改名自动同步
     */
    @JsonView({ListView.class})
    @Transient
    private String companyName;
    /**
     * 单位 logo：官网详情顶部的单位信息卡用（join 单位表实时取）
     */
    @JsonView({ListView.class})
    @Transient
    private String companyLogo;
    /**
     * 三个维度的展示标签（分类/行业/技术领域），由答案解析后回填
     */
    @JsonView({ListView.class})
    @Transient
    private List<String> tagNames;
    /**
     * 当前产品的表单字段答案（fieldId -> 答案项），由 FormService#setListColumnFormAnswers 统一填充，
     * 供列表动态列渲染；与其它列表（会员/专家/从业）同一个 ListColumnItem 契约。
     */
    @JsonView({ListView.class})
    @Transient
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    /**
     * 官网卡片配图：产品配图字段（field_property=productImage）由表单答案回写
     */
    @JsonView({ListView.class})
    @Column(name = "`product_image`")
    private String productImage;
    /**
     * 官网卡片简介：产品简介字段（productBrief）由表单答案回写
     */
    @JsonView({ListView.class})
    @Column(name = "`product_brief`")
    private String productBrief;
    /**
     * 官网详情介绍：产品介绍字段（productDesc）由表单答案回写
     */
    @JsonView({ListView.class})
    @Column(name = "`product_desc`")
    private String productDesc;
    /**
     * 产品分类：存选项 id（@BizField 让回填取 bizValue），官网展示时翻名称
     */
    @BizField(BizField.BizType.CLASSIFICATION)
    @JsonView({ListView.class})
    @Column(name = "`product_category`")
    private String productCategory;
    /**
     * 行业领域：行业领域字段（productIndustryIds）由表单答案回写
     */
    @JsonView({ListView.class})
    @Column(name = "`product_industry_ids`")
    private String productIndustryIds;
    /**
     * 技术领域：技术领域字段（productTechIds）由表单答案回写
     */
    @JsonView({ListView.class})
    @Column(name = "`product_tech_ids`")
    private String productTechIds;
    /**
     * 本次提交的表单答案，供 fillPropertyValues 按 field_property 回填实体字段
     */
    @Transient
    private List<FormFieldBo> formAnswers;

    @Override
    public List<FormFieldBo> getFormAnswers() {
        return formAnswers;
    }

    public void setFormAnswers(List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 按字段属性回填展示列：
     * 名称/配图/简介/介绍取答案文本；分类取选项 id；行业/技术是多选，父类只取第一条，
     * 这里覆盖为全部选项 id 的逗号拼接。
     */
    @Override
    public void fillPropertyValues() {
        BizFormDtoToFieldAnswer.super.fillPropertyValues();
        this.productIndustryIds = joinBizValues("productIndustryIds");
        this.productTechIds = joinBizValues("productTechIds");
    }

    private String joinBizValues(String fieldProperty) {
        if (formAnswers == null) {
            return null;
        }
        String ids = formAnswers.stream().filter(field -> fieldProperty.equals(field.getFieldProperty())).flatMap(field -> field.getAnswerItems() == null ? Stream.empty() : field.getAnswerItems().stream()).map(FormAnswerItem::getBizValue).filter(value -> value != null && !value.trim().isEmpty()).distinct().collect(Collectors.joining(","));
        return ids.isEmpty() ? null : ids;
    }

    private static final long serialVersionUID = 1L;

    public XhyProductLib() {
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

    /**
     * 产品编号，由秘书处手工填写，同协会内唯一
     */
    public String getProductNo() {
        return this.productNo;
    }

    /**
     * 产品名称：固化字段，列表/审核/官网标题与搜索都依赖它
     */
    public String getProductName() {
        return this.productName;
    }

    /**
     * 审核状态：-1驳回 0待审核 1审核通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 驳回原因（驳回时必填，单位可见）
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    public Long getAuditUserId() {
        return this.auditUserId;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 入库时间：审核通过时写入
     */
    public Date getInTime() {
        return this.inTime;
    }

    public Boolean getOnline() {
        return this.online;
    }

    public Boolean getOnTop() {
        return this.onTop;
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    /**
     * 发布时间：首次上线时写入
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 来源 1单位提交 2秘书处新增
     */
    public Integer getSource() {
        return this.source;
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
     * 单位名称：不落库，列表/详情 join 单位表实时取，单位改名自动同步
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位 logo：官网详情顶部的单位信息卡用（join 单位表实时取）
     */
    public String getCompanyLogo() {
        return this.companyLogo;
    }

    /**
     * 三个维度的展示标签（分类/行业/技术领域），由答案解析后回填
     */
    public List<String> getTagNames() {
        return this.tagNames;
    }

    /**
     * 当前产品的表单字段答案（fieldId -> 答案项），由 FormService#setListColumnFormAnswers 统一填充，
     * 供列表动态列渲染；与其它列表（会员/专家/从业）同一个 ListColumnItem 契约。
     */
    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * 官网卡片配图：产品配图字段（field_property=productImage）由表单答案回写
     */
    public String getProductImage() {
        return this.productImage;
    }

    /**
     * 官网卡片简介：产品简介字段（productBrief）由表单答案回写
     */
    public String getProductBrief() {
        return this.productBrief;
    }

    /**
     * 官网详情介绍：产品介绍字段（productDesc）由表单答案回写
     */
    public String getProductDesc() {
        return this.productDesc;
    }

    /**
     * 产品分类：存选项 id（@BizField 让回填取 bizValue），官网展示时翻名称
     */
    public String getProductCategory() {
        return this.productCategory;
    }

    /**
     * 行业领域：行业领域字段（productIndustryIds）由表单答案回写
     */
    public String getProductIndustryIds() {
        return this.productIndustryIds;
    }

    /**
     * 技术领域：技术领域字段（productTechIds）由表单答案回写
     */
    public String getProductTechIds() {
        return this.productTechIds;
    }

    @JsonView({ListView.class})
    public void setId(final Long id) {
        this.id = id;
    }

    @JsonView({ListView.class})
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @JsonView({ListView.class})
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 产品编号，由秘书处手工填写，同协会内唯一
     */
    @JsonView({ListView.class})
    public void setProductNo(final String productNo) {
        this.productNo = productNo;
    }

    /**
     * 产品名称：固化字段，列表/审核/官网标题与搜索都依赖它
     */
    @JsonView({ListView.class})
    public void setProductName(final String productName) {
        this.productName = productName;
    }

    /**
     * 审核状态：-1驳回 0待审核 1审核通过
     */
    @JsonView({ListView.class})
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 驳回原因（驳回时必填，单位可见）
     */
    @JsonView({ListView.class})
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 入库时间：审核通过时写入
     */
    @JsonView({ListView.class})
    public void setInTime(final Date inTime) {
        this.inTime = inTime;
    }

    @JsonView({ListView.class})
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    @JsonView({ListView.class})
    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    @JsonView({ListView.class})
    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    /**
     * 发布时间：首次上线时写入
     */
    @JsonView({ListView.class})
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 来源 1单位提交 2秘书处新增
     */
    public void setSource(final Integer source) {
        this.source = source;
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
     * 单位名称：不落库，列表/详情 join 单位表实时取，单位改名自动同步
     */
    @JsonView({ListView.class})
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位 logo：官网详情顶部的单位信息卡用（join 单位表实时取）
     */
    @JsonView({ListView.class})
    public void setCompanyLogo(final String companyLogo) {
        this.companyLogo = companyLogo;
    }

    /**
     * 三个维度的展示标签（分类/行业/技术领域），由答案解析后回填
     */
    @JsonView({ListView.class})
    public void setTagNames(final List<String> tagNames) {
        this.tagNames = tagNames;
    }

    /**
     * 当前产品的表单字段答案（fieldId -> 答案项），由 FormService#setListColumnFormAnswers 统一填充，
     * 供列表动态列渲染；与其它列表（会员/专家/从业）同一个 ListColumnItem 契约。
     */
    @JsonView({ListView.class})
    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * 官网卡片配图：产品配图字段（field_property=productImage）由表单答案回写
     */
    @JsonView({ListView.class})
    public void setProductImage(final String productImage) {
        this.productImage = productImage;
    }

    /**
     * 官网卡片简介：产品简介字段（productBrief）由表单答案回写
     */
    @JsonView({ListView.class})
    public void setProductBrief(final String productBrief) {
        this.productBrief = productBrief;
    }

    /**
     * 官网详情介绍：产品介绍字段（productDesc）由表单答案回写
     */
    @JsonView({ListView.class})
    public void setProductDesc(final String productDesc) {
        this.productDesc = productDesc;
    }

    /**
     * 产品分类：存选项 id（@BizField 让回填取 bizValue），官网展示时翻名称
     */
    @JsonView({ListView.class})
    public void setProductCategory(final String productCategory) {
        this.productCategory = productCategory;
    }

    /**
     * 行业领域：行业领域字段（productIndustryIds）由表单答案回写
     */
    @JsonView({ListView.class})
    public void setProductIndustryIds(final String productIndustryIds) {
        this.productIndustryIds = productIndustryIds;
    }

    /**
     * 技术领域：技术领域字段（productTechIds）由表单答案回写
     */
    @JsonView({ListView.class})
    public void setProductTechIds(final String productTechIds) {
        this.productTechIds = productTechIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProductLib)) return false;
        final XhyProductLib other = (XhyProductLib) o;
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
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$productNo = this.getProductNo();
        final Object other$productNo = other.getProductNo();
        if (this$productNo == null ? other$productNo != null : !this$productNo.equals(other$productNo)) return false;
        final Object this$productName = this.getProductName();
        final Object other$productName = other.getProductName();
        if (this$productName == null ? other$productName != null : !this$productName.equals(other$productName)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$inTime = this.getInTime();
        final Object other$inTime = other.getInTime();
        if (this$inTime == null ? other$inTime != null : !this$inTime.equals(other$inTime)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyLogo = this.getCompanyLogo();
        final Object other$companyLogo = other.getCompanyLogo();
        if (this$companyLogo == null ? other$companyLogo != null : !this$companyLogo.equals(other$companyLogo)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$productImage = this.getProductImage();
        final Object other$productImage = other.getProductImage();
        if (this$productImage == null ? other$productImage != null : !this$productImage.equals(other$productImage)) return false;
        final Object this$productBrief = this.getProductBrief();
        final Object other$productBrief = other.getProductBrief();
        if (this$productBrief == null ? other$productBrief != null : !this$productBrief.equals(other$productBrief)) return false;
        final Object this$productDesc = this.getProductDesc();
        final Object other$productDesc = other.getProductDesc();
        if (this$productDesc == null ? other$productDesc != null : !this$productDesc.equals(other$productDesc)) return false;
        final Object this$productCategory = this.getProductCategory();
        final Object other$productCategory = other.getProductCategory();
        if (this$productCategory == null ? other$productCategory != null : !this$productCategory.equals(other$productCategory)) return false;
        final Object this$productIndustryIds = this.getProductIndustryIds();
        final Object other$productIndustryIds = other.getProductIndustryIds();
        if (this$productIndustryIds == null ? other$productIndustryIds != null : !this$productIndustryIds.equals(other$productIndustryIds)) return false;
        final Object this$productTechIds = this.getProductTechIds();
        final Object other$productTechIds = other.getProductTechIds();
        if (this$productTechIds == null ? other$productTechIds != null : !this$productTechIds.equals(other$productTechIds)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProductLib;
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
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $productNo = this.getProductNo();
        result = result * PRIME + ($productNo == null ? 43 : $productNo.hashCode());
        final Object $productName = this.getProductName();
        result = result * PRIME + ($productName == null ? 43 : $productName.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $inTime = this.getInTime();
        result = result * PRIME + ($inTime == null ? 43 : $inTime.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyLogo = this.getCompanyLogo();
        result = result * PRIME + ($companyLogo == null ? 43 : $companyLogo.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $productImage = this.getProductImage();
        result = result * PRIME + ($productImage == null ? 43 : $productImage.hashCode());
        final Object $productBrief = this.getProductBrief();
        result = result * PRIME + ($productBrief == null ? 43 : $productBrief.hashCode());
        final Object $productDesc = this.getProductDesc();
        result = result * PRIME + ($productDesc == null ? 43 : $productDesc.hashCode());
        final Object $productCategory = this.getProductCategory();
        result = result * PRIME + ($productCategory == null ? 43 : $productCategory.hashCode());
        final Object $productIndustryIds = this.getProductIndustryIds();
        result = result * PRIME + ($productIndustryIds == null ? 43 : $productIndustryIds.hashCode());
        final Object $productTechIds = this.getProductTechIds();
        result = result * PRIME + ($productTechIds == null ? 43 : $productTechIds.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProductLib(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", productNo=" + this.getProductNo() + ", productName=" + this.getProductName() + ", auditStatus=" + this.getAuditStatus() + ", rejectReason=" + this.getRejectReason() + ", auditUserId=" + this.getAuditUserId() + ", auditTime=" + this.getAuditTime() + ", inTime=" + this.getInTime() + ", online=" + this.getOnline() + ", onTop=" + this.getOnTop() + ", viewCount=" + this.getViewCount() + ", publishTime=" + this.getPublishTime() + ", source=" + this.getSource() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", companyName=" + this.getCompanyName() + ", companyLogo=" + this.getCompanyLogo() + ", tagNames=" + this.getTagNames() + ", fieldAnswers=" + this.getFieldAnswers() + ", productImage=" + this.getProductImage() + ", productBrief=" + this.getProductBrief() + ", productDesc=" + this.getProductDesc() + ", productCategory=" + this.getProductCategory() + ", productIndustryIds=" + this.getProductIndustryIds() + ", productTechIds=" + this.getProductTechIds() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
