package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 信息收集搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
@Schema(description = "信息收集搜索bo")
public class QuestionnaireSearchBo extends BaseSearchBo {
    @NotNull(message = "questionnaireId can\'t be null!")
    @Schema(description = "问卷id")
    private Integer questionnaireId;
    @Schema(description = "姓名或单位名称搜索")
    private String searchVal;
    @Schema(description = "上报起始时间")
    private Date startTime;
    @Schema(description = "上报结束时间")
    private Date endTime;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "查找最新记录时是否根据表单中的指定时间字段筛选，不传则根据记录创建时间筛选")
    private Long fieldId;
    @Schema(description = "按表头导出时的列 fieldId 列表")
    private List<Long> columnIds;

    public QuestionnaireSearchBo() {
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    public String getSearchVal() {
        return this.searchVal;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getFieldId() {
        return this.fieldId;
    }

    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setSearchVal(final String searchVal) {
        this.searchVal = searchVal;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireSearchBo)) return false;
        final QuestionnaireSearchBo other = (QuestionnaireSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$searchVal = this.getSearchVal();
        final Object other$searchVal = other.getSearchVal();
        if (this$searchVal == null ? other$searchVal != null : !this$searchVal.equals(other$searchVal)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $searchVal = this.getSearchVal();
        result = result * PRIME + ($searchVal == null ? 43 : $searchVal.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireSearchBo(questionnaireId=" + this.getQuestionnaireId() + ", searchVal=" + this.getSearchVal() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", userId=" + this.getUserId() + ", fieldId=" + this.getFieldId() + ", columnIds=" + this.getColumnIds() + ")";
    }
}
