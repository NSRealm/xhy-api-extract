package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代金券响应vo
 * @author ：ZhaoYuhao
 * @date   ：2025/6/5 15:34
 */
public class VoucherRespVo implements Serializable {
    /**
     * 主键id
     */
    @Schema(description = "主键ID")
    private Long id;
    /**
     * 业务类型：0-活动
     */
    @Schema(description = "业务类型：0-活动", example = "0")
    private Integer type;
    /**
     * 关联的业务id
     */
    @Schema(description = "关联的业务ID", example = "1001")
    private Long subjectId;
    /**
     * 持有代金券的主体对象类型：0-单位，1-个人
     */
    @Schema(description = "持有代金券的主体对象类型：0-单位，1-个人", example = "1")
    private Integer ownerType;
    /**
     * 持有代金券的主体id
     */
    @Schema(description = "持有代金券的主体ID", example = "10001")
    private Long ownerId;
    /**
     * 抵扣金额
     */
    @Schema(description = "抵扣金额")
    private BigDecimal amount;
    /**
     * 有效期开始时间
     */
    @Schema(description = "有效期开始时间")
    private Date validStartTime;
    /**
     * 有效期结束时间
     */
    @Schema(description = "有效期结束时间")
    private Date validEndTime;
    /**
     * 代金券数量
     */
    @Schema(description = "代金券数量", example = "10")
    private Integer quantity;
    /**
     * 已使用数量
     */
    @Schema(description = "已使用数量", example = "2")
    private Integer usedQuantity;
    /**
     * 商会id
     */
    @Schema(description = "商会ID", example = "1")
    private Integer shId;
    /**
     * 是否软删除：0-正常，1-删除
     */
    @Schema(description = "是否软删除：false-正常，true-删除", example = "false")
    private Boolean deleted;
    @Schema(description = "创建时间")
    private Date createTime;
    /**
     * 代金券名称/描述
     */
    @Schema(description = "代金券名称/描述", example = "活动报名优惠券")
    private String voucherName;
    /**
     * 备注
     */
    @Schema(description = "备注", example = "新会员专享优惠")
    private String remark;
    /**
     * 代金券拥有者姓名
     */
    @Schema(description = "代金券拥有者姓名")
    private String ownerName;
    /**
     * 代金券业务名称
     */
    @Schema(description = "代金券业务名称")
    private String subjectName;

    public VoucherRespVo() {
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 业务类型：0-活动
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 关联的业务id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 持有代金券的主体对象类型：0-单位，1-个人
     */
    public Integer getOwnerType() {
        return this.ownerType;
    }

    /**
     * 持有代金券的主体id
     */
    public Long getOwnerId() {
        return this.ownerId;
    }

    /**
     * 抵扣金额
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * 有效期开始时间
     */
    public Date getValidStartTime() {
        return this.validStartTime;
    }

    /**
     * 有效期结束时间
     */
    public Date getValidEndTime() {
        return this.validEndTime;
    }

    /**
     * 代金券数量
     */
    public Integer getQuantity() {
        return this.quantity;
    }

    /**
     * 已使用数量
     */
    public Integer getUsedQuantity() {
        return this.usedQuantity;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 是否软删除：0-正常，1-删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 代金券名称/描述
     */
    public String getVoucherName() {
        return this.voucherName;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 代金券拥有者姓名
     */
    public String getOwnerName() {
        return this.ownerName;
    }

    /**
     * 代金券业务名称
     */
    public String getSubjectName() {
        return this.subjectName;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 业务类型：0-活动
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 关联的业务id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 持有代金券的主体对象类型：0-单位，1-个人
     */
    public void setOwnerType(final Integer ownerType) {
        this.ownerType = ownerType;
    }

    /**
     * 持有代金券的主体id
     */
    public void setOwnerId(final Long ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * 抵扣金额
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 有效期开始时间
     */
    public void setValidStartTime(final Date validStartTime) {
        this.validStartTime = validStartTime;
    }

    /**
     * 有效期结束时间
     */
    public void setValidEndTime(final Date validEndTime) {
        this.validEndTime = validEndTime;
    }

    /**
     * 代金券数量
     */
    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * 已使用数量
     */
    public void setUsedQuantity(final Integer usedQuantity) {
        this.usedQuantity = usedQuantity;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 是否软删除：0-正常，1-删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 代金券名称/描述
     */
    public void setVoucherName(final String voucherName) {
        this.voucherName = voucherName;
    }

    /**
     * 备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 代金券拥有者姓名
     */
    public void setOwnerName(final String ownerName) {
        this.ownerName = ownerName;
    }

    /**
     * 代金券业务名称
     */
    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherRespVo)) return false;
        final VoucherRespVo other = (VoucherRespVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$ownerType = this.getOwnerType();
        final Object other$ownerType = other.getOwnerType();
        if (this$ownerType == null ? other$ownerType != null : !this$ownerType.equals(other$ownerType)) return false;
        final Object this$ownerId = this.getOwnerId();
        final Object other$ownerId = other.getOwnerId();
        if (this$ownerId == null ? other$ownerId != null : !this$ownerId.equals(other$ownerId)) return false;
        final Object this$quantity = this.getQuantity();
        final Object other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !this$quantity.equals(other$quantity)) return false;
        final Object this$usedQuantity = this.getUsedQuantity();
        final Object other$usedQuantity = other.getUsedQuantity();
        if (this$usedQuantity == null ? other$usedQuantity != null : !this$usedQuantity.equals(other$usedQuantity)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$validStartTime = this.getValidStartTime();
        final Object other$validStartTime = other.getValidStartTime();
        if (this$validStartTime == null ? other$validStartTime != null : !this$validStartTime.equals(other$validStartTime)) return false;
        final Object this$validEndTime = this.getValidEndTime();
        final Object other$validEndTime = other.getValidEndTime();
        if (this$validEndTime == null ? other$validEndTime != null : !this$validEndTime.equals(other$validEndTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$voucherName = this.getVoucherName();
        final Object other$voucherName = other.getVoucherName();
        if (this$voucherName == null ? other$voucherName != null : !this$voucherName.equals(other$voucherName)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$ownerName = this.getOwnerName();
        final Object other$ownerName = other.getOwnerName();
        if (this$ownerName == null ? other$ownerName != null : !this$ownerName.equals(other$ownerName)) return false;
        final Object this$subjectName = this.getSubjectName();
        final Object other$subjectName = other.getSubjectName();
        if (this$subjectName == null ? other$subjectName != null : !this$subjectName.equals(other$subjectName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $ownerType = this.getOwnerType();
        result = result * PRIME + ($ownerType == null ? 43 : $ownerType.hashCode());
        final Object $ownerId = this.getOwnerId();
        result = result * PRIME + ($ownerId == null ? 43 : $ownerId.hashCode());
        final Object $quantity = this.getQuantity();
        result = result * PRIME + ($quantity == null ? 43 : $quantity.hashCode());
        final Object $usedQuantity = this.getUsedQuantity();
        result = result * PRIME + ($usedQuantity == null ? 43 : $usedQuantity.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $validStartTime = this.getValidStartTime();
        result = result * PRIME + ($validStartTime == null ? 43 : $validStartTime.hashCode());
        final Object $validEndTime = this.getValidEndTime();
        result = result * PRIME + ($validEndTime == null ? 43 : $validEndTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $voucherName = this.getVoucherName();
        result = result * PRIME + ($voucherName == null ? 43 : $voucherName.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $ownerName = this.getOwnerName();
        result = result * PRIME + ($ownerName == null ? 43 : $ownerName.hashCode());
        final Object $subjectName = this.getSubjectName();
        result = result * PRIME + ($subjectName == null ? 43 : $subjectName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherRespVo(id=" + this.getId() + ", type=" + this.getType() + ", subjectId=" + this.getSubjectId() + ", ownerType=" + this.getOwnerType() + ", ownerId=" + this.getOwnerId() + ", amount=" + this.getAmount() + ", validStartTime=" + this.getValidStartTime() + ", validEndTime=" + this.getValidEndTime() + ", quantity=" + this.getQuantity() + ", usedQuantity=" + this.getUsedQuantity() + ", shId=" + this.getShId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", voucherName=" + this.getVoucherName() + ", remark=" + this.getRemark() + ", ownerName=" + this.getOwnerName() + ", subjectName=" + this.getSubjectName() + ")";
    }
}
