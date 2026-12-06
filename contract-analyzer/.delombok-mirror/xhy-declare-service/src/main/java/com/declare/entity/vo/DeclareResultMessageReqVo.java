package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 发送申报记录结果通知请求vo
 * @author ：ZhaoYuhao
 * @date   ：2026/2/24 12:18
 */
public class DeclareResultMessageReqVo implements Serializable {
    @NotNull
    @Schema(description = "申报项目id")
    private Long declareId;
    @NotEmpty
    @Schema(description = "要发送结果通知的申报记录id")
    private List<Long> recordIds;

    public DeclareResultMessageReqVo() {
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareResultMessageReqVo)) return false;
        final DeclareResultMessageReqVo other = (DeclareResultMessageReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareResultMessageReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareResultMessageReqVo(declareId=" + this.getDeclareId() + ", recordIds=" + this.getRecordIds() + ")";
    }
}
