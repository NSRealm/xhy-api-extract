package com.shy.db.entity;

import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Table(name = "`xhy_classification`")
public class XhyClassification implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = {Valid.Update.class}, message = "id can\'t be null!")
    private Integer id;
    @Column(name = "`parent_id`")
    private Integer parentId;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`type`")
    @NotNull(groups = {Valid.Create.class, Valid.Update.class}, message = "type can\'t be null!")
    private Integer type;
    @Column(name = "`tag_name`")
    @NotBlank(groups = {Valid.Create.class, Valid.Update.class}, message = "tagName can\'t be null!")
    private String tagName;
    /**
     * 标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）
     */
    @Column(name = "`tag_img`")
    private String tagImg;
    /**
     * 底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）
     */
    @Column(name = "`btn_text`")
    private String btnText;
    /**
     * 展开全文自定义文字（迁自 zp_supply_tag，供需专用）
     */
    @Column(name = "`unfold_text`")
    private String unfoldText;
    @Column(name = "`is_show`")
    private Boolean isShow;
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`supply_id`")
    private Integer supplyId;
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 二级子分类数量（一级分类列表回显用，非表字段）
     */
    @Transient
    private Integer childNum;
    /**
     * 二级子分类（树形接口装配用，非表字段）
     */
    @Transient
    private List<XhyClassification> childTags = new ArrayList<>();
    private static final long serialVersionUID = 1L;

    public String getIndustryName() {
        return tagName;
    }

    public String getCategoryName() {
        return tagName;
    }

    public Integer getCategorySn() {
        return id;
    }

    public int compare(XhyClassification classification) {
        if (classification == null) {
            return 1;
        }
        return Collator.getInstance(Locale.CHINA).compare(this.getTagName(), classification.getTagName());
    }

    public XhyClassification() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getParentId() {
        return this.parentId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getType() {
        return this.type;
    }

    public String getTagName() {
        return this.tagName;
    }

    /**
     * 标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）
     */
    public String getTagImg() {
        return this.tagImg;
    }

    /**
     * 底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）
     */
    public String getBtnText() {
        return this.btnText;
    }

    /**
     * 展开全文自定义文字（迁自 zp_supply_tag，供需专用）
     */
    public String getUnfoldText() {
        return this.unfoldText;
    }

    public Boolean getIsShow() {
        return this.isShow;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getSupplyId() {
        return this.supplyId;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 二级子分类数量（一级分类列表回显用，非表字段）
     */
    public Integer getChildNum() {
        return this.childNum;
    }

    /**
     * 二级子分类（树形接口装配用，非表字段）
     */
    public List<XhyClassification> getChildTags() {
        return this.childTags;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 标签图片（迁自 zp_supply_tag，供需/产品/协会等分类专用，其它 type 可为空）
     */
    public void setTagImg(final String tagImg) {
        this.tagImg = tagImg;
    }

    /**
     * 底部按钮文字（迁自 zp_supply_tag，供需专用，最长 20 字符）
     */
    public void setBtnText(final String btnText) {
        this.btnText = btnText;
    }

    /**
     * 展开全文自定义文字（迁自 zp_supply_tag，供需专用）
     */
    public void setUnfoldText(final String unfoldText) {
        this.unfoldText = unfoldText;
    }

    public void setIsShow(final Boolean isShow) {
        this.isShow = isShow;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setSupplyId(final Integer supplyId) {
        this.supplyId = supplyId;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 二级子分类数量（一级分类列表回显用，非表字段）
     */
    public void setChildNum(final Integer childNum) {
        this.childNum = childNum;
    }

    /**
     * 二级子分类（树形接口装配用，非表字段）
     */
    public void setChildTags(final List<XhyClassification> childTags) {
        this.childTags = childTags;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyClassification)) return false;
        final XhyClassification other = (XhyClassification) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$isShow = this.getIsShow();
        final Object other$isShow = other.getIsShow();
        if (this$isShow == null ? other$isShow != null : !this$isShow.equals(other$isShow)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$supplyId = this.getSupplyId();
        final Object other$supplyId = other.getSupplyId();
        if (this$supplyId == null ? other$supplyId != null : !this$supplyId.equals(other$supplyId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$childNum = this.getChildNum();
        final Object other$childNum = other.getChildNum();
        if (this$childNum == null ? other$childNum != null : !this$childNum.equals(other$childNum)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$tagImg = this.getTagImg();
        final Object other$tagImg = other.getTagImg();
        if (this$tagImg == null ? other$tagImg != null : !this$tagImg.equals(other$tagImg)) return false;
        final Object this$btnText = this.getBtnText();
        final Object other$btnText = other.getBtnText();
        if (this$btnText == null ? other$btnText != null : !this$btnText.equals(other$btnText)) return false;
        final Object this$unfoldText = this.getUnfoldText();
        final Object other$unfoldText = other.getUnfoldText();
        if (this$unfoldText == null ? other$unfoldText != null : !this$unfoldText.equals(other$unfoldText)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$childTags = this.getChildTags();
        final Object other$childTags = other.getChildTags();
        if (this$childTags == null ? other$childTags != null : !this$childTags.equals(other$childTags)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyClassification;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $isShow = this.getIsShow();
        result = result * PRIME + ($isShow == null ? 43 : $isShow.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $supplyId = this.getSupplyId();
        result = result * PRIME + ($supplyId == null ? 43 : $supplyId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $childNum = this.getChildNum();
        result = result * PRIME + ($childNum == null ? 43 : $childNum.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $tagImg = this.getTagImg();
        result = result * PRIME + ($tagImg == null ? 43 : $tagImg.hashCode());
        final Object $btnText = this.getBtnText();
        result = result * PRIME + ($btnText == null ? 43 : $btnText.hashCode());
        final Object $unfoldText = this.getUnfoldText();
        result = result * PRIME + ($unfoldText == null ? 43 : $unfoldText.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $childTags = this.getChildTags();
        result = result * PRIME + ($childTags == null ? 43 : $childTags.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyClassification(id=" + this.getId() + ", parentId=" + this.getParentId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", tagName=" + this.getTagName() + ", tagImg=" + this.getTagImg() + ", btnText=" + this.getBtnText() + ", unfoldText=" + this.getUnfoldText() + ", isShow=" + this.getIsShow() + ", formId=" + this.getFormId() + ", sortOrder=" + this.getSortOrder() + ", supplyId=" + this.getSupplyId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", childNum=" + this.getChildNum() + ", childTags=" + this.getChildTags() + ")";
    }
}
