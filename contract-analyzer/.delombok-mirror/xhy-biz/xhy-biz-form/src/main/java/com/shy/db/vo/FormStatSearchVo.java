package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;

/**
 * 表单统计响应vo
 * @author ：ZhaoYuhao
 * @date   ：2025/7/3 16:19
 */
public class FormStatSearchVo implements Serializable {
    @Schema(description = "查询的字段id")
    private Long fieldId;
    @Schema(description = "查询关键字，查询区域字段时传区域编码，查询下拉选项时传选项id，其它传查询关键字")
    private String keyword;
    @Schema(description = "是否模糊查询")
    private Boolean canVague = false;
    /**
     * 时间范围查询 需要查询的字段类型为时间选择器
     */
    @Schema(description = "时间范围查询（当前支持yyyy-MM-dd） 开始时间")
    private Date startTime;
    @Schema(description = "时间范围查询 结束时间")
    private Date endTime;

    public Long getFieldId() {
        return this.fieldId;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Boolean getCanVague() {
        return this.canVague;
    }

    /**
     * 时间范围查询 需要查询的字段类型为时间选择器
     */
    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setCanVague(final Boolean canVague) {
        this.canVague = canVague;
    }

    /**
     * 时间范围查询 需要查询的字段类型为时间选择器
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormStatSearchVo)) return false;
        final FormStatSearchVo other = (FormStatSearchVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$canVague = this.getCanVague();
        final Object other$canVague = other.getCanVague();
        if (this$canVague == null ? other$canVague != null : !this$canVague.equals(other$canVague)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormStatSearchVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $canVague = this.getCanVague();
        result = result * PRIME + ($canVague == null ? 43 : $canVague.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormStatSearchVo(fieldId=" + this.getFieldId() + ", keyword=" + this.getKeyword() + ", canVague=" + this.getCanVague() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }

    public FormStatSearchVo() {
    }

    public FormStatSearchVo(final Long fieldId, final String keyword, final Boolean canVague, final Date startTime, final Date endTime) {
        this.fieldId = fieldId;
        this.keyword = keyword;
        this.canVague = canVague;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
