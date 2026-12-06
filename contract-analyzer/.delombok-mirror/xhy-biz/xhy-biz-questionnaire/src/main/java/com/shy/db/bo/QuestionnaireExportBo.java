package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

public class QuestionnaireExportBo {
    /**
     * 问卷调查主题
     */
    @ExcelProperty("问卷调查主题")
    private String title;
    /**
     * 问卷类型
     */
    @ExcelProperty("问卷类型")
    private String type;
    /**
     * 发布时间
     */
    @ExcelProperty("发布时间")
    private Date publishTime;
    /**
     * 开始时间
     */
    @ExcelProperty("开始时间")
    private Date startTime;
    /**
     * 结束时间
     */
    @ExcelProperty("结束时间")
    private Date endTime;

    public QuestionnaireExportBo() {
    }

    /**
     * 问卷调查主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 问卷类型
     */
    public String getType() {
        return this.type;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 问卷调查主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 问卷类型
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireExportBo)) return false;
        final QuestionnaireExportBo other = (QuestionnaireExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireExportBo(title=" + this.getTitle() + ", type=" + this.getType() + ", publishTime=" + this.getPublishTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
