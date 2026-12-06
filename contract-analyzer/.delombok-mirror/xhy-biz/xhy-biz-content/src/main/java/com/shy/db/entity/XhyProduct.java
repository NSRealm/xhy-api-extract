package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_product`")
public class XhyProduct implements Serializable, TenantShIdBody {

    public interface ListView {
    }

    @JsonView({ListView.class})
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonView({ListView.class})
    @Column(name = "`sh_id`")
    private Integer shId;
    @JsonView({ListView.class})
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 产品名称
     */
    @JsonView({ListView.class})
    @NotNull(groups = Valid.Create.class, message = "产品名称 can\'t be null!")
    @Column(name = "`product_name`")
    private String productName;
    /**
     * 产品配图
     */
    @JsonView({ListView.class})
    @Column(name = "`product_image`")
    private String productImage;
    /**
     * 是否置顶
     */
    @JsonView({ListView.class})
    @Column(name = "`on_top`")
    private Boolean onTop;
    /**
     * 审核状态：-1未通过 0未审核 1审核通过
     */
    @JsonView({ListView.class})
    @Column(name = "`audit`")
    private Integer audit;
    /**
     * 发布时间
     */
    @JsonView({ListView.class})
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 是否上线
     */
    @JsonView({ListView.class})
    @Column(name = "`online`")
    private Boolean online;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 产品介绍
     */
    @Column(name = "`product_desc`")
    private String productDesc;
    @JsonView({ListView.class})
    @Transient
    private String companyName;
    /**
     * 加入展会的时间
     */
    @Transient
    private Date addTime;
    /**
     * 分类
     */
    @Transient
    private String supplyTagIds;
    /**
     * 用于控制小程序端产品详情页是否能编辑和删除
     */
    @Transient
    private Boolean canEditor = false;
    /**
     * 单位联络人用户id（产品咨询接待人）
     */
    @Transient
    private Long userId;
    /**
     * 单位联络人姓名（产品咨询接待人展示）
     */
    @Transient
    private String contactName;
    /**
     * 实际浏览量
     */
    @JsonView({ListView.class})
    @Transient
    private Integer viewCount;
    /**
     * 秘书处后台设置的浏览量
     */
    @JsonView({ListView.class})
    @Transient
    private Integer viewDisplay;
    private static final long serialVersionUID = 1L;

    public XhyProduct() {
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
     * 产品名称
     */
    public String getProductName() {
        return this.productName;
    }

    /**
     * 产品配图
     */
    public String getProductImage() {
        return this.productImage;
    }

    /**
     * 是否置顶
     */
    public Boolean getOnTop() {
        return this.onTop;
    }

    /**
     * 审核状态：-1未通过 0未审核 1审核通过
     */
    public Integer getAudit() {
        return this.audit;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 是否上线
     */
    public Boolean getOnline() {
        return this.online;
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
     * 产品介绍
     */
    public String getProductDesc() {
        return this.productDesc;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 加入展会的时间
     */
    public Date getAddTime() {
        return this.addTime;
    }

    /**
     * 分类
     */
    public String getSupplyTagIds() {
        return this.supplyTagIds;
    }

    /**
     * 用于控制小程序端产品详情页是否能编辑和删除
     */
    public Boolean getCanEditor() {
        return this.canEditor;
    }

    /**
     * 单位联络人用户id（产品咨询接待人）
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 单位联络人姓名（产品咨询接待人展示）
     */
    public String getContactName() {
        return this.contactName;
    }

    /**
     * 实际浏览量
     */
    public Integer getViewCount() {
        return this.viewCount;
    }

    /**
     * 秘书处后台设置的浏览量
     */
    public Integer getViewDisplay() {
        return this.viewDisplay;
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
     * 产品名称
     */
    @JsonView({ListView.class})
    public void setProductName(final String productName) {
        this.productName = productName;
    }

    /**
     * 产品配图
     */
    @JsonView({ListView.class})
    public void setProductImage(final String productImage) {
        this.productImage = productImage;
    }

    /**
     * 是否置顶
     */
    @JsonView({ListView.class})
    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    /**
     * 审核状态：-1未通过 0未审核 1审核通过
     */
    @JsonView({ListView.class})
    public void setAudit(final Integer audit) {
        this.audit = audit;
    }

    /**
     * 发布时间
     */
    @JsonView({ListView.class})
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 是否上线
     */
    @JsonView({ListView.class})
    public void setOnline(final Boolean online) {
        this.online = online;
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
     * 产品介绍
     */
    public void setProductDesc(final String productDesc) {
        this.productDesc = productDesc;
    }

    @JsonView({ListView.class})
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 加入展会的时间
     */
    public void setAddTime(final Date addTime) {
        this.addTime = addTime;
    }

    /**
     * 分类
     */
    public void setSupplyTagIds(final String supplyTagIds) {
        this.supplyTagIds = supplyTagIds;
    }

    /**
     * 用于控制小程序端产品详情页是否能编辑和删除
     */
    public void setCanEditor(final Boolean canEditor) {
        this.canEditor = canEditor;
    }

    /**
     * 单位联络人用户id（产品咨询接待人）
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 单位联络人姓名（产品咨询接待人展示）
     */
    public void setContactName(final String contactName) {
        this.contactName = contactName;
    }

    /**
     * 实际浏览量
     */
    @JsonView({ListView.class})
    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    /**
     * 秘书处后台设置的浏览量
     */
    @JsonView({ListView.class})
    public void setViewDisplay(final Integer viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProduct)) return false;
        final XhyProduct other = (XhyProduct) o;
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
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        final Object this$audit = this.getAudit();
        final Object other$audit = other.getAudit();
        if (this$audit == null ? other$audit != null : !this$audit.equals(other$audit)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$canEditor = this.getCanEditor();
        final Object other$canEditor = other.getCanEditor();
        if (this$canEditor == null ? other$canEditor != null : !this$canEditor.equals(other$canEditor)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$viewDisplay = this.getViewDisplay();
        final Object other$viewDisplay = other.getViewDisplay();
        if (this$viewDisplay == null ? other$viewDisplay != null : !this$viewDisplay.equals(other$viewDisplay)) return false;
        final Object this$productName = this.getProductName();
        final Object other$productName = other.getProductName();
        if (this$productName == null ? other$productName != null : !this$productName.equals(other$productName)) return false;
        final Object this$productImage = this.getProductImage();
        final Object other$productImage = other.getProductImage();
        if (this$productImage == null ? other$productImage != null : !this$productImage.equals(other$productImage)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$productDesc = this.getProductDesc();
        final Object other$productDesc = other.getProductDesc();
        if (this$productDesc == null ? other$productDesc != null : !this$productDesc.equals(other$productDesc)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$addTime = this.getAddTime();
        final Object other$addTime = other.getAddTime();
        if (this$addTime == null ? other$addTime != null : !this$addTime.equals(other$addTime)) return false;
        final Object this$supplyTagIds = this.getSupplyTagIds();
        final Object other$supplyTagIds = other.getSupplyTagIds();
        if (this$supplyTagIds == null ? other$supplyTagIds != null : !this$supplyTagIds.equals(other$supplyTagIds)) return false;
        final Object this$contactName = this.getContactName();
        final Object other$contactName = other.getContactName();
        if (this$contactName == null ? other$contactName != null : !this$contactName.equals(other$contactName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProduct;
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
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        final Object $audit = this.getAudit();
        result = result * PRIME + ($audit == null ? 43 : $audit.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $canEditor = this.getCanEditor();
        result = result * PRIME + ($canEditor == null ? 43 : $canEditor.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $viewDisplay = this.getViewDisplay();
        result = result * PRIME + ($viewDisplay == null ? 43 : $viewDisplay.hashCode());
        final Object $productName = this.getProductName();
        result = result * PRIME + ($productName == null ? 43 : $productName.hashCode());
        final Object $productImage = this.getProductImage();
        result = result * PRIME + ($productImage == null ? 43 : $productImage.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $productDesc = this.getProductDesc();
        result = result * PRIME + ($productDesc == null ? 43 : $productDesc.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $addTime = this.getAddTime();
        result = result * PRIME + ($addTime == null ? 43 : $addTime.hashCode());
        final Object $supplyTagIds = this.getSupplyTagIds();
        result = result * PRIME + ($supplyTagIds == null ? 43 : $supplyTagIds.hashCode());
        final Object $contactName = this.getContactName();
        result = result * PRIME + ($contactName == null ? 43 : $contactName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProduct(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", productName=" + this.getProductName() + ", productImage=" + this.getProductImage() + ", onTop=" + this.getOnTop() + ", audit=" + this.getAudit() + ", publishTime=" + this.getPublishTime() + ", online=" + this.getOnline() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", productDesc=" + this.getProductDesc() + ", companyName=" + this.getCompanyName() + ", addTime=" + this.getAddTime() + ", supplyTagIds=" + this.getSupplyTagIds() + ", canEditor=" + this.getCanEditor() + ", userId=" + this.getUserId() + ", contactName=" + this.getContactName() + ", viewCount=" + this.getViewCount() + ", viewDisplay=" + this.getViewDisplay() + ")";
    }
}
