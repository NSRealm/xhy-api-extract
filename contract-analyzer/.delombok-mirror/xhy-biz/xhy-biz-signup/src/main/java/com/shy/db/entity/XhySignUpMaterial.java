package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.Valid;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_sign_up_material`")
public class XhySignUpMaterial implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id不能为空")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId不能为空")
    private Integer shId;
    /**
     * 报名配置id
     */
    @Column(name = "`su_id`")
    @NotNull(groups = Valid.Create.class, message = "suId-报名配置id不能为空")
    private Long suId;
    /**
     * 类型 1物料码 2验票码 3环节码
     */
    @Column(name = "type")
    @NotNull(groups = Valid.Create.class, message = "type不能为空")
    private Integer type;
    /**
     * 验票码绑定的票种id
     */
    @Column(name = "fee_ids")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Long.class)
    private List<Long> feeIds;
    /**
     * 环节码绑定的环节id
     */
    @Column(name = "agenda_ids")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(Long.class)
    private List<Long> agendaIds;
    /**
     * 物料名
     */
    @Column(name = "`material_name`")
    @NotBlank(groups = Valid.Create.class, message = "materialName不能为空")
    private String materialName;
    /**
     * 物料简述
     */
    @Column(name = "`material_desc`")
    private String materialDesc;
    /**
     * 物料码
     */
    @Column(name = "`qr_code`")
    private String qrCode;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Long receiveNum;
    @Transient
    private Long subjectId;
    @Transient
    private Integer subjectType;
    @Transient
    private Date receiveTime;
    private static final long serialVersionUID = 1L;

    public XhySignUpMaterial() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名配置id
     */
    public Long getSuId() {
        return this.suId;
    }

    /**
     * 类型 1物料码 2验票码 3环节码
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 验票码绑定的票种id
     */
    public List<Long> getFeeIds() {
        return this.feeIds;
    }

    /**
     * 环节码绑定的环节id
     */
    public List<Long> getAgendaIds() {
        return this.agendaIds;
    }

    /**
     * 物料名
     */
    public String getMaterialName() {
        return this.materialName;
    }

    /**
     * 物料简述
     */
    public String getMaterialDesc() {
        return this.materialDesc;
    }

    /**
     * 物料码
     */
    public String getQrCode() {
        return this.qrCode;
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

    public Long getReceiveNum() {
        return this.receiveNum;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Date getReceiveTime() {
        return this.receiveTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 报名配置id
     */
    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    /**
     * 类型 1物料码 2验票码 3环节码
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 验票码绑定的票种id
     */
    public void setFeeIds(final List<Long> feeIds) {
        this.feeIds = feeIds;
    }

    /**
     * 环节码绑定的环节id
     */
    public void setAgendaIds(final List<Long> agendaIds) {
        this.agendaIds = agendaIds;
    }

    /**
     * 物料名
     */
    public void setMaterialName(final String materialName) {
        this.materialName = materialName;
    }

    /**
     * 物料简述
     */
    public void setMaterialDesc(final String materialDesc) {
        this.materialDesc = materialDesc;
    }

    /**
     * 物料码
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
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

    public void setReceiveNum(final Long receiveNum) {
        this.receiveNum = receiveNum;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setReceiveTime(final Date receiveTime) {
        this.receiveTime = receiveTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpMaterial)) return false;
        final XhySignUpMaterial other = (XhySignUpMaterial) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$receiveNum = this.getReceiveNum();
        final Object other$receiveNum = other.getReceiveNum();
        if (this$receiveNum == null ? other$receiveNum != null : !this$receiveNum.equals(other$receiveNum)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$feeIds = this.getFeeIds();
        final Object other$feeIds = other.getFeeIds();
        if (this$feeIds == null ? other$feeIds != null : !this$feeIds.equals(other$feeIds)) return false;
        final Object this$agendaIds = this.getAgendaIds();
        final Object other$agendaIds = other.getAgendaIds();
        if (this$agendaIds == null ? other$agendaIds != null : !this$agendaIds.equals(other$agendaIds)) return false;
        final Object this$materialName = this.getMaterialName();
        final Object other$materialName = other.getMaterialName();
        if (this$materialName == null ? other$materialName != null : !this$materialName.equals(other$materialName)) return false;
        final Object this$materialDesc = this.getMaterialDesc();
        final Object other$materialDesc = other.getMaterialDesc();
        if (this$materialDesc == null ? other$materialDesc != null : !this$materialDesc.equals(other$materialDesc)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$receiveTime = this.getReceiveTime();
        final Object other$receiveTime = other.getReceiveTime();
        if (this$receiveTime == null ? other$receiveTime != null : !this$receiveTime.equals(other$receiveTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpMaterial;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $receiveNum = this.getReceiveNum();
        result = result * PRIME + ($receiveNum == null ? 43 : $receiveNum.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $feeIds = this.getFeeIds();
        result = result * PRIME + ($feeIds == null ? 43 : $feeIds.hashCode());
        final Object $agendaIds = this.getAgendaIds();
        result = result * PRIME + ($agendaIds == null ? 43 : $agendaIds.hashCode());
        final Object $materialName = this.getMaterialName();
        result = result * PRIME + ($materialName == null ? 43 : $materialName.hashCode());
        final Object $materialDesc = this.getMaterialDesc();
        result = result * PRIME + ($materialDesc == null ? 43 : $materialDesc.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $receiveTime = this.getReceiveTime();
        result = result * PRIME + ($receiveTime == null ? 43 : $receiveTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpMaterial(id=" + this.getId() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", type=" + this.getType() + ", feeIds=" + this.getFeeIds() + ", agendaIds=" + this.getAgendaIds() + ", materialName=" + this.getMaterialName() + ", materialDesc=" + this.getMaterialDesc() + ", qrCode=" + this.getQrCode() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", receiveNum=" + this.getReceiveNum() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", receiveTime=" + this.getReceiveTime() + ")";
    }
}
