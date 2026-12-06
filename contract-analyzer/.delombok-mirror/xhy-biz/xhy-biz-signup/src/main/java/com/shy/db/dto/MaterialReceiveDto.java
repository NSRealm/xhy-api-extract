package com.shy.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;

/**
 * 物料领取dto
 * @author ：ZhaoYuhao
 * @date   ：2025/3/31 17:36
 */
@Schema(description = "物料领取dto")
public class MaterialReceiveDto implements Serializable {
    @Schema(description = "物料领取id")
    private Long id;
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "物料名")
    private String materialName;
    @Schema(description = "物料简述")
    private String materialDesc;
    @Schema(description = "物料领取时间")
    private Date receiveTime;

    public MaterialReceiveDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getMaterialName() {
        return this.materialName;
    }

    public String getMaterialDesc() {
        return this.materialDesc;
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

    public void setMaterialName(final String materialName) {
        this.materialName = materialName;
    }

    public void setMaterialDesc(final String materialDesc) {
        this.materialDesc = materialDesc;
    }

    public void setReceiveTime(final Date receiveTime) {
        this.receiveTime = receiveTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MaterialReceiveDto)) return false;
        final MaterialReceiveDto other = (MaterialReceiveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$materialName = this.getMaterialName();
        final Object other$materialName = other.getMaterialName();
        if (this$materialName == null ? other$materialName != null : !this$materialName.equals(other$materialName)) return false;
        final Object this$materialDesc = this.getMaterialDesc();
        final Object other$materialDesc = other.getMaterialDesc();
        if (this$materialDesc == null ? other$materialDesc != null : !this$materialDesc.equals(other$materialDesc)) return false;
        final Object this$receiveTime = this.getReceiveTime();
        final Object other$receiveTime = other.getReceiveTime();
        if (this$receiveTime == null ? other$receiveTime != null : !this$receiveTime.equals(other$receiveTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MaterialReceiveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $materialName = this.getMaterialName();
        result = result * PRIME + ($materialName == null ? 43 : $materialName.hashCode());
        final Object $materialDesc = this.getMaterialDesc();
        result = result * PRIME + ($materialDesc == null ? 43 : $materialDesc.hashCode());
        final Object $receiveTime = this.getReceiveTime();
        result = result * PRIME + ($receiveTime == null ? 43 : $receiveTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MaterialReceiveDto(id=" + this.getId() + ", shId=" + this.getShId() + ", materialName=" + this.getMaterialName() + ", materialDesc=" + this.getMaterialDesc() + ", receiveTime=" + this.getReceiveTime() + ")";
    }
}
