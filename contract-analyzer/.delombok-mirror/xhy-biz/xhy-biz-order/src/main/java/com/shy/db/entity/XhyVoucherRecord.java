package com.shy.db.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_voucher_record`")
@Schema(description = "代金券使用记录实体")
public class XhyVoucherRecord implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    private Long id;
    /**
     * 代金券id
     */
    @Column(name = "`voucher_id`")
    @NotNull(message = "代金券id不能为空！")
    @Schema(description = "代金券ID")
    private Long voucherId;
    /**
     * 使用场景类型：1-活动报名
     */
    @Column(name = "`use_scene_type`")
    @NotNull(message = "使用场景类型不能为空！")
    @Schema(description = "使用场景类型：1-活动报名")
    private Integer useSceneType;
    /**
     * 使用场景关联的业务id（如活动id等）
     */
    @Column(name = "`use_scene_id`")
    @NotNull(message = "使用场景id不能为空！")
    @Schema(description = "使用场景关联的业务ID（如活动ID等）")
    private Long useSceneId;
    /**
     * 报名请求id，关联xhy_sign_up_request表
     */
    @Column(name = "`request_id`")
    @Schema(description = "报名请求ID，关联xhy_sign_up_request表")
    private Long requestId;
    /**
     * 关联xhy_sign_up_user表
     */
    @Column(name = "`sign_up_user_id`")
    @Schema(description = "关联xhy_sign_up_user表")
    private Long signUpUserId;
    /**
     * 操作人用户id（报名人）
     */
    @Column(name = "`operator_user_id`")
    @NotNull(message = "操作人用户id不能为空！")
    @Schema(description = "操作人用户ID（报名人）")
    private Long operatorUserId;
    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    @Column(name = "`beneficiary_user_id`")
    @NotNull(message = "受益人用户id不能为空！")
    @Schema(description = "受益人用户ID（实际使用优惠券的人，可能与操作人不同）")
    private Long beneficiaryUserId;
    /**
     * 实际抵扣金额
     */
    @Column(name = "`deduction_amount`")
    @NotNull(message = "实际抵扣金额不能为空！")
    @Schema(description = "实际抵扣金额")
    private BigDecimal deductionAmount;
    /**
     * 使用数量
     */
    @Column(name = "`use_quantity`")
    @NotNull(message = "使用数量不能为空！")
    @Schema(description = "使用数量")
    private Integer useQuantity;
    /**
     * 核销状态：0-已核销，1-已撤销
     */
    @Column(name = "`use_status`")
    @Schema(description = "核销状态：0-已核销，1-已撤销")
    private Integer useStatus;
    /**
     * 订单ID
     */
    @Column(name = "`pay_notify_id`")
    @Schema(description = "订单ID")
    private Integer payNotifyId;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @Schema(description = "商会ID")
    private Integer shId;
    /**
     * 核销备注
     */
    @Column(name = "`remark`")
    @Schema(description = "核销备注")
    private String remark;
    /**
     * 核销时间
     */
    @Column(name = "`use_time`")
    @Schema(description = "核销时间")
    private Date useTime;
    /**
     * 撤销时间
     */
    @Column(name = "`cancel_time`")
    @Schema(description = "撤销时间")
    private Date cancelTime;
    /**
     * 撤销原因
     */
    @Column(name = "`cancel_reason`")
    @Schema(description = "撤销原因")
    private String cancelReason;
    /**
     * 是否软删除：0-正常，1-删除
     */
    @Column(name = "`deleted`")
    @Schema(description = "是否软删除：false-正常，true-删除")
    private Boolean deleted;
    /**
     * 操作人用户id（报名人）
     */
    @Column(name = "`update_user_id`")
    @Schema(description = "记录操作人用户id")
    private Long updateUserId;
    @Column(name = "`create_time`")
    @Schema(description = "创建时间")
    private Date createTime;
    @Column(name = "`update_time`")
    @Schema(description = "更新时间")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyVoucherRecord() {
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 代金券id
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 使用场景类型：1-活动报名
     */
    public Integer getUseSceneType() {
        return this.useSceneType;
    }

    /**
     * 使用场景关联的业务id（如活动id等）
     */
    public Long getUseSceneId() {
        return this.useSceneId;
    }

    /**
     * 报名请求id，关联xhy_sign_up_request表
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 关联xhy_sign_up_user表
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    /**
     * 操作人用户id（报名人）
     */
    public Long getOperatorUserId() {
        return this.operatorUserId;
    }

    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    public Long getBeneficiaryUserId() {
        return this.beneficiaryUserId;
    }

    /**
     * 实际抵扣金额
     */
    public BigDecimal getDeductionAmount() {
        return this.deductionAmount;
    }

    /**
     * 使用数量
     */
    public Integer getUseQuantity() {
        return this.useQuantity;
    }

    /**
     * 核销状态：0-已核销，1-已撤销
     */
    public Integer getUseStatus() {
        return this.useStatus;
    }

    /**
     * 订单ID
     */
    public Integer getPayNotifyId() {
        return this.payNotifyId;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 核销备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 核销时间
     */
    public Date getUseTime() {
        return this.useTime;
    }

    /**
     * 撤销时间
     */
    public Date getCancelTime() {
        return this.cancelTime;
    }

    /**
     * 撤销原因
     */
    public String getCancelReason() {
        return this.cancelReason;
    }

    /**
     * 是否软删除：0-正常，1-删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 操作人用户id（报名人）
     */
    public Long getUpdateUserId() {
        return this.updateUserId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 代金券id
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 使用场景类型：1-活动报名
     */
    public void setUseSceneType(final Integer useSceneType) {
        this.useSceneType = useSceneType;
    }

    /**
     * 使用场景关联的业务id（如活动id等）
     */
    public void setUseSceneId(final Long useSceneId) {
        this.useSceneId = useSceneId;
    }

    /**
     * 报名请求id，关联xhy_sign_up_request表
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 关联xhy_sign_up_user表
     */
    public void setSignUpUserId(final Long signUpUserId) {
        this.signUpUserId = signUpUserId;
    }

    /**
     * 操作人用户id（报名人）
     */
    public void setOperatorUserId(final Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    /**
     * 受益人用户id（实际使用优惠券的人，可能与操作人不同）
     */
    public void setBeneficiaryUserId(final Long beneficiaryUserId) {
        this.beneficiaryUserId = beneficiaryUserId;
    }

    /**
     * 实际抵扣金额
     */
    public void setDeductionAmount(final BigDecimal deductionAmount) {
        this.deductionAmount = deductionAmount;
    }

    /**
     * 使用数量
     */
    public void setUseQuantity(final Integer useQuantity) {
        this.useQuantity = useQuantity;
    }

    /**
     * 核销状态：0-已核销，1-已撤销
     */
    public void setUseStatus(final Integer useStatus) {
        this.useStatus = useStatus;
    }

    /**
     * 订单ID
     */
    public void setPayNotifyId(final Integer payNotifyId) {
        this.payNotifyId = payNotifyId;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 核销备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 核销时间
     */
    public void setUseTime(final Date useTime) {
        this.useTime = useTime;
    }

    /**
     * 撤销时间
     */
    public void setCancelTime(final Date cancelTime) {
        this.cancelTime = cancelTime;
    }

    /**
     * 撤销原因
     */
    public void setCancelReason(final String cancelReason) {
        this.cancelReason = cancelReason;
    }

    /**
     * 是否软删除：0-正常，1-删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 操作人用户id（报名人）
     */
    public void setUpdateUserId(final Long updateUserId) {
        this.updateUserId = updateUserId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyVoucherRecord)) return false;
        final XhyVoucherRecord other = (XhyVoucherRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$useSceneType = this.getUseSceneType();
        final Object other$useSceneType = other.getUseSceneType();
        if (this$useSceneType == null ? other$useSceneType != null : !this$useSceneType.equals(other$useSceneType)) return false;
        final Object this$useSceneId = this.getUseSceneId();
        final Object other$useSceneId = other.getUseSceneId();
        if (this$useSceneId == null ? other$useSceneId != null : !this$useSceneId.equals(other$useSceneId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$signUpUserId = this.getSignUpUserId();
        final Object other$signUpUserId = other.getSignUpUserId();
        if (this$signUpUserId == null ? other$signUpUserId != null : !this$signUpUserId.equals(other$signUpUserId)) return false;
        final Object this$operatorUserId = this.getOperatorUserId();
        final Object other$operatorUserId = other.getOperatorUserId();
        if (this$operatorUserId == null ? other$operatorUserId != null : !this$operatorUserId.equals(other$operatorUserId)) return false;
        final Object this$beneficiaryUserId = this.getBeneficiaryUserId();
        final Object other$beneficiaryUserId = other.getBeneficiaryUserId();
        if (this$beneficiaryUserId == null ? other$beneficiaryUserId != null : !this$beneficiaryUserId.equals(other$beneficiaryUserId)) return false;
        final Object this$useQuantity = this.getUseQuantity();
        final Object other$useQuantity = other.getUseQuantity();
        if (this$useQuantity == null ? other$useQuantity != null : !this$useQuantity.equals(other$useQuantity)) return false;
        final Object this$useStatus = this.getUseStatus();
        final Object other$useStatus = other.getUseStatus();
        if (this$useStatus == null ? other$useStatus != null : !this$useStatus.equals(other$useStatus)) return false;
        final Object this$payNotifyId = this.getPayNotifyId();
        final Object other$payNotifyId = other.getPayNotifyId();
        if (this$payNotifyId == null ? other$payNotifyId != null : !this$payNotifyId.equals(other$payNotifyId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$updateUserId = this.getUpdateUserId();
        final Object other$updateUserId = other.getUpdateUserId();
        if (this$updateUserId == null ? other$updateUserId != null : !this$updateUserId.equals(other$updateUserId)) return false;
        final Object this$deductionAmount = this.getDeductionAmount();
        final Object other$deductionAmount = other.getDeductionAmount();
        if (this$deductionAmount == null ? other$deductionAmount != null : !this$deductionAmount.equals(other$deductionAmount)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$useTime = this.getUseTime();
        final Object other$useTime = other.getUseTime();
        if (this$useTime == null ? other$useTime != null : !this$useTime.equals(other$useTime)) return false;
        final Object this$cancelTime = this.getCancelTime();
        final Object other$cancelTime = other.getCancelTime();
        if (this$cancelTime == null ? other$cancelTime != null : !this$cancelTime.equals(other$cancelTime)) return false;
        final Object this$cancelReason = this.getCancelReason();
        final Object other$cancelReason = other.getCancelReason();
        if (this$cancelReason == null ? other$cancelReason != null : !this$cancelReason.equals(other$cancelReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyVoucherRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $useSceneType = this.getUseSceneType();
        result = result * PRIME + ($useSceneType == null ? 43 : $useSceneType.hashCode());
        final Object $useSceneId = this.getUseSceneId();
        result = result * PRIME + ($useSceneId == null ? 43 : $useSceneId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $signUpUserId = this.getSignUpUserId();
        result = result * PRIME + ($signUpUserId == null ? 43 : $signUpUserId.hashCode());
        final Object $operatorUserId = this.getOperatorUserId();
        result = result * PRIME + ($operatorUserId == null ? 43 : $operatorUserId.hashCode());
        final Object $beneficiaryUserId = this.getBeneficiaryUserId();
        result = result * PRIME + ($beneficiaryUserId == null ? 43 : $beneficiaryUserId.hashCode());
        final Object $useQuantity = this.getUseQuantity();
        result = result * PRIME + ($useQuantity == null ? 43 : $useQuantity.hashCode());
        final Object $useStatus = this.getUseStatus();
        result = result * PRIME + ($useStatus == null ? 43 : $useStatus.hashCode());
        final Object $payNotifyId = this.getPayNotifyId();
        result = result * PRIME + ($payNotifyId == null ? 43 : $payNotifyId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $updateUserId = this.getUpdateUserId();
        result = result * PRIME + ($updateUserId == null ? 43 : $updateUserId.hashCode());
        final Object $deductionAmount = this.getDeductionAmount();
        result = result * PRIME + ($deductionAmount == null ? 43 : $deductionAmount.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $useTime = this.getUseTime();
        result = result * PRIME + ($useTime == null ? 43 : $useTime.hashCode());
        final Object $cancelTime = this.getCancelTime();
        result = result * PRIME + ($cancelTime == null ? 43 : $cancelTime.hashCode());
        final Object $cancelReason = this.getCancelReason();
        result = result * PRIME + ($cancelReason == null ? 43 : $cancelReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyVoucherRecord(id=" + this.getId() + ", voucherId=" + this.getVoucherId() + ", useSceneType=" + this.getUseSceneType() + ", useSceneId=" + this.getUseSceneId() + ", requestId=" + this.getRequestId() + ", signUpUserId=" + this.getSignUpUserId() + ", operatorUserId=" + this.getOperatorUserId() + ", beneficiaryUserId=" + this.getBeneficiaryUserId() + ", deductionAmount=" + this.getDeductionAmount() + ", useQuantity=" + this.getUseQuantity() + ", useStatus=" + this.getUseStatus() + ", payNotifyId=" + this.getPayNotifyId() + ", shId=" + this.getShId() + ", remark=" + this.getRemark() + ", useTime=" + this.getUseTime() + ", cancelTime=" + this.getCancelTime() + ", cancelReason=" + this.getCancelReason() + ", deleted=" + this.getDeleted() + ", updateUserId=" + this.getUpdateUserId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
