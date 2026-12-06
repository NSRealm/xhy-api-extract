package com.shy.common.dto.bizForm;

/**
 * 从业机构注册时一并提交的仪器设备项
 */
public class PractitionerEquipmentItem {
    private Long id;
    private String equipmentName;
    private String specModel;
    private String equipmentNo;
    private Integer quantity;
    private Integer verificationStatus;
    private String remark;

    public PractitionerEquipmentItem() {
    }

    public Long getId() {
        return this.id;
    }

    public String getEquipmentName() {
        return this.equipmentName;
    }

    public String getSpecModel() {
        return this.specModel;
    }

    public String getEquipmentNo() {
        return this.equipmentNo;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public Integer getVerificationStatus() {
        return this.verificationStatus;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setEquipmentName(final String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public void setSpecModel(final String specModel) {
        this.specModel = specModel;
    }

    public void setEquipmentNo(final String equipmentNo) {
        this.equipmentNo = equipmentNo;
    }

    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    public void setVerificationStatus(final Integer verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerEquipmentItem)) return false;
        final PractitionerEquipmentItem other = (PractitionerEquipmentItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$quantity = this.getQuantity();
        final Object other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !this$quantity.equals(other$quantity)) return false;
        final Object this$verificationStatus = this.getVerificationStatus();
        final Object other$verificationStatus = other.getVerificationStatus();
        if (this$verificationStatus == null ? other$verificationStatus != null : !this$verificationStatus.equals(other$verificationStatus)) return false;
        final Object this$equipmentName = this.getEquipmentName();
        final Object other$equipmentName = other.getEquipmentName();
        if (this$equipmentName == null ? other$equipmentName != null : !this$equipmentName.equals(other$equipmentName)) return false;
        final Object this$specModel = this.getSpecModel();
        final Object other$specModel = other.getSpecModel();
        if (this$specModel == null ? other$specModel != null : !this$specModel.equals(other$specModel)) return false;
        final Object this$equipmentNo = this.getEquipmentNo();
        final Object other$equipmentNo = other.getEquipmentNo();
        if (this$equipmentNo == null ? other$equipmentNo != null : !this$equipmentNo.equals(other$equipmentNo)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerEquipmentItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $quantity = this.getQuantity();
        result = result * PRIME + ($quantity == null ? 43 : $quantity.hashCode());
        final Object $verificationStatus = this.getVerificationStatus();
        result = result * PRIME + ($verificationStatus == null ? 43 : $verificationStatus.hashCode());
        final Object $equipmentName = this.getEquipmentName();
        result = result * PRIME + ($equipmentName == null ? 43 : $equipmentName.hashCode());
        final Object $specModel = this.getSpecModel();
        result = result * PRIME + ($specModel == null ? 43 : $specModel.hashCode());
        final Object $equipmentNo = this.getEquipmentNo();
        result = result * PRIME + ($equipmentNo == null ? 43 : $equipmentNo.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerEquipmentItem(id=" + this.getId() + ", equipmentName=" + this.getEquipmentName() + ", specModel=" + this.getSpecModel() + ", equipmentNo=" + this.getEquipmentNo() + ", quantity=" + this.getQuantity() + ", verificationStatus=" + this.getVerificationStatus() + ", remark=" + this.getRemark() + ")";
    }
}
