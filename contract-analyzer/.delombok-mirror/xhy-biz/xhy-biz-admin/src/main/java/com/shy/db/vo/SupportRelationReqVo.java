package com.shy.db.vo;

import com.shy.db.dto.TechSupportChamberDto;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 技术支持关联请求vo
 * @author ：ZhaoYuhao
 * @date   ：2025/5/28 11:47
 */
@Schema(description = "技术支持关联请求vo")
public class SupportRelationReqVo implements Serializable {
    /**
     * 协会id集合
     */
    @Schema(description = "协会id集合")
    @NotEmpty(message = "协会id不能为空！")
    private List<Integer> shIds;
    /**
     * 主要技术支持
     */
    @Schema(description = "主要技术支持")
    @Valid
    private TechSupportChamberDto primarySupport;
    /**
     * 次要技术支持集合
     */
    @Schema(description = "次要技术支持集合")
    @Valid
    private List<TechSupportChamberDto> subSupportList;

    public SupportRelationReqVo() {
    }

    /**
     * 协会id集合
     */
    public List<Integer> getShIds() {
        return this.shIds;
    }

    /**
     * 主要技术支持
     */
    public TechSupportChamberDto getPrimarySupport() {
        return this.primarySupport;
    }

    /**
     * 次要技术支持集合
     */
    public List<TechSupportChamberDto> getSubSupportList() {
        return this.subSupportList;
    }

    /**
     * 协会id集合
     */
    public void setShIds(final List<Integer> shIds) {
        this.shIds = shIds;
    }

    /**
     * 主要技术支持
     */
    public void setPrimarySupport(final TechSupportChamberDto primarySupport) {
        this.primarySupport = primarySupport;
    }

    /**
     * 次要技术支持集合
     */
    public void setSubSupportList(final List<TechSupportChamberDto> subSupportList) {
        this.subSupportList = subSupportList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SupportRelationReqVo)) return false;
        final SupportRelationReqVo other = (SupportRelationReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shIds = this.getShIds();
        final Object other$shIds = other.getShIds();
        if (this$shIds == null ? other$shIds != null : !this$shIds.equals(other$shIds)) return false;
        final Object this$primarySupport = this.getPrimarySupport();
        final Object other$primarySupport = other.getPrimarySupport();
        if (this$primarySupport == null ? other$primarySupport != null : !this$primarySupport.equals(other$primarySupport)) return false;
        final Object this$subSupportList = this.getSubSupportList();
        final Object other$subSupportList = other.getSubSupportList();
        if (this$subSupportList == null ? other$subSupportList != null : !this$subSupportList.equals(other$subSupportList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SupportRelationReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shIds = this.getShIds();
        result = result * PRIME + ($shIds == null ? 43 : $shIds.hashCode());
        final Object $primarySupport = this.getPrimarySupport();
        result = result * PRIME + ($primarySupport == null ? 43 : $primarySupport.hashCode());
        final Object $subSupportList = this.getSubSupportList();
        result = result * PRIME + ($subSupportList == null ? 43 : $subSupportList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SupportRelationReqVo(shIds=" + this.getShIds() + ", primarySupport=" + this.getPrimarySupport() + ", subSupportList=" + this.getSubSupportList() + ")";
    }
}
