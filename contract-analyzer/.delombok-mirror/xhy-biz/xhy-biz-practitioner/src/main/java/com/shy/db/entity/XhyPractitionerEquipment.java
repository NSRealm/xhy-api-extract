package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_practitioner_equipment`")
public class XhyPractitionerEquipment implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 从业机构记录id
     */
    @Column(name = "`practitioner_id`")
    private Long practitionerId;
    /**
     * 仪器设备名称
     */
    @Column(name = "`equipment_name`")
    private String equipmentName;
    /**
     * 规格型号
     */
    @Column(name = "`spec_model`")
    private String specModel;
    /**
     * 仪器设备编号
     */
    @Column(name = "`equipment_no`")
    private String equipmentNo;
    /**
     * 数量
     */
    @Column(name = "`quantity`")
    private Integer quantity;
    /**
     * 检定状态 0待年检 1合格 2不合格
     */
    @Column(name = "`verification_status`")
    private Integer verificationStatus;
    /**
     * 备注
     */
    @Column(name = "`remark`")
    private String remark;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyPractitionerEquipment() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 从业机构记录id
     */
    public Long getPractitionerId() {
        return this.practitionerId;
    }

    /**
     * 仪器设备名称
     */
    public String getEquipmentName() {
        return this.equipmentName;
    }

    /**
     * 规格型号
     */
    public String getSpecModel() {
        return this.specModel;
    }

    /**
     * 仪器设备编号
     */
    public String getEquipmentNo() {
        return this.equipmentNo;
    }

    /**
     * 数量
     */
    public Integer getQuantity() {
        return this.quantity;
    }

    /**
     * 检定状态 0待年检 1合格 2不合格
     */
    public Integer getVerificationStatus() {
        return this.verificationStatus;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 从业机构记录id
     */
    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    /**
     * 仪器设备名称
     */
    public void setEquipmentName(final String equipmentName) {
        this.equipmentName = equipmentName;
    }

    /**
     * 规格型号
     */
    public void setSpecModel(final String specModel) {
        this.specModel = specModel;
    }

    /**
     * 仪器设备编号
     */
    public void setEquipmentNo(final String equipmentNo) {
        this.equipmentNo = equipmentNo;
    }

    /**
     * 数量
     */
    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * 检定状态 0待年检 1合格 2不合格
     */
    public void setVerificationStatus(final Integer verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    /**
     * 备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPractitionerEquipment)) return false;
        final XhyPractitionerEquipment other = (XhyPractitionerEquipment) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$practitionerId = this.getPractitionerId();
        final Object other$practitionerId = other.getPractitionerId();
        if (this$practitionerId == null ? other$practitionerId != null : !this$practitionerId.equals(other$practitionerId)) return false;
        final Object this$quantity = this.getQuantity();
        final Object other$quantity = other.getQuantity();
        if (this$quantity == null ? other$quantity != null : !this$quantity.equals(other$quantity)) return false;
        final Object this$verificationStatus = this.getVerificationStatus();
        final Object other$verificationStatus = other.getVerificationStatus();
        if (this$verificationStatus == null ? other$verificationStatus != null : !this$verificationStatus.equals(other$verificationStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPractitionerEquipment;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $practitionerId = this.getPractitionerId();
        result = result * PRIME + ($practitionerId == null ? 43 : $practitionerId.hashCode());
        final Object $quantity = this.getQuantity();
        result = result * PRIME + ($quantity == null ? 43 : $quantity.hashCode());
        final Object $verificationStatus = this.getVerificationStatus();
        result = result * PRIME + ($verificationStatus == null ? 43 : $verificationStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $equipmentName = this.getEquipmentName();
        result = result * PRIME + ($equipmentName == null ? 43 : $equipmentName.hashCode());
        final Object $specModel = this.getSpecModel();
        result = result * PRIME + ($specModel == null ? 43 : $specModel.hashCode());
        final Object $equipmentNo = this.getEquipmentNo();
        result = result * PRIME + ($equipmentNo == null ? 43 : $equipmentNo.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPractitionerEquipment(id=" + this.getId() + ", shId=" + this.getShId() + ", practitionerId=" + this.getPractitionerId() + ", equipmentName=" + this.getEquipmentName() + ", specModel=" + this.getSpecModel() + ", equipmentNo=" + this.getEquipmentNo() + ", quantity=" + this.getQuantity() + ", verificationStatus=" + this.getVerificationStatus() + ", remark=" + this.getRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
