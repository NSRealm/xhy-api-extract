package com.shy.common.vo;

import cn.hutool.core.util.RandomUtil;
import com.shy.common.entity.FormOption;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class CertPermitLevel implements Serializable {
    private Long id;
    private Long permitId;
    private String level;
    private BigDecimal fee;
    /**
     * 登记值
     */
    private Double value;
    /**
     * 证书等级对应的底板，多个底板用“,”隔开
     */
    private Integer pageId;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String pageName;

    public void fill(FormOption option) {
        this.setId(Long.valueOf(option.getId()));
        this.setPermitId(this.id);
        this.setLevel(option.getT());
        this.setValue(option.getV());
        this.setFee(option.getF());
        this.setPageId(option.getPage());
    }

    public CertPermitLevel() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getPermitId() {
        return this.permitId;
    }

    public String getLevel() {
        return this.level;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    /**
     * 登记值
     */
    public Double getValue() {
        return this.value;
    }

    /**
     * 证书等级对应的底板，多个底板用“,”隔开
     */
    public Integer getPageId() {
        return this.pageId;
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

    public String getPageName() {
        return this.pageName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setPermitId(final Long permitId) {
        this.permitId = permitId;
    }

    public void setLevel(final String level) {
        this.level = level;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    /**
     * 登记值
     */
    public void setValue(final Double value) {
        this.value = value;
    }

    /**
     * 证书等级对应的底板，多个底板用“,”隔开
     */
    public void setPageId(final Integer pageId) {
        this.pageId = pageId;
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

    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermitLevel)) return false;
        final CertPermitLevel other = (CertPermitLevel) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$permitId = this.getPermitId();
        final Object other$permitId = other.getPermitId();
        if (this$permitId == null ? other$permitId != null : !this$permitId.equals(other$permitId)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermitLevel;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $permitId = this.getPermitId();
        result = result * PRIME + ($permitId == null ? 43 : $permitId.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermitLevel(id=" + this.getId() + ", permitId=" + this.getPermitId() + ", level=" + this.getLevel() + ", fee=" + this.getFee() + ", value=" + this.getValue() + ", pageId=" + this.getPageId() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", pageName=" + this.getPageName() + ")";
    }
}
