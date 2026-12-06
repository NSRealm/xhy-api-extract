package com.shy.common.dto.export;

import com.shy.common.bo.ExportTaskBo;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 导出申报表dto
 * @author ：ZhaoYuhao
 * @date   ：2025/12/8 17:27
 */
public class DeclareApplyExportDto extends ExportDto implements Serializable {
    @NotNull(message = "协会id不能为空！")
    @Schema(description = "协会id")
    private Integer shId;
    @NotNull(message = "申报id不能为空！")
    @Schema(description = "申报id")
    private Long declareId;
    @NotEmpty(message = "申报记录id不能为空！")
    @Schema(description = "申报记录id集合")
    private List<Long> recordIds;
    @NotNull(message = "导出模板id不能为空！")
    @Schema(description = "导出模板id")
    private Long templateId;
    /**
     * 任务id
     */
    @Hidden
    private Long taskId;

    public DeclareApplyExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getDeclareId() {
        return this.declareId;
    }

    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 任务id
     */
    public Long getTaskId() {
        return this.taskId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 任务id
     */
    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareApplyExportDto)) return false;
        final DeclareApplyExportDto other = (DeclareApplyExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareApplyExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareApplyExportDto(shId=" + this.getShId() + ", declareId=" + this.getDeclareId() + ", recordIds=" + this.getRecordIds() + ", templateId=" + this.getTemplateId() + ", taskId=" + this.getTaskId() + ")";
    }
}
