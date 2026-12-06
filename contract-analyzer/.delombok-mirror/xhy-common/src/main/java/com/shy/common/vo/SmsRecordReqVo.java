package com.shy.common.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 短信记录请求vo
 * @author ：ZhaoYuhao
 * @date   ：2026/1/20 16:43
 */
public class SmsRecordReqVo implements Serializable {
    /**
     * 协会id
     */
    private Integer shId;
    /**
     * 短信模板id
     */
    private Integer type;
    /**
     * 手机号（模糊匹配）
     */
    private String mobile;
    /**
     * 发送结果：1成功 0失败 -1状态不明
     */
    private Integer result;
    /**
     * 发送开始时间
     */
    private Date startTime;
    /**
     * 发送结束时间
     */
    private Date endTime;
    /**
     * 导出标题
     */
    private String exportTitle;

    public SmsRecordReqVo() {
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 短信模板id
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 手机号（模糊匹配）
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 发送结果：1成功 0失败 -1状态不明
     */
    public Integer getResult() {
        return this.result;
    }

    /**
     * 发送开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 发送结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 导出标题
     */
    public String getExportTitle() {
        return this.exportTitle;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 短信模板id
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 手机号（模糊匹配）
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 发送结果：1成功 0失败 -1状态不明
     */
    public void setResult(final Integer result) {
        this.result = result;
    }

    /**
     * 发送开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 发送结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 导出标题
     */
    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsRecordReqVo)) return false;
        final SmsRecordReqVo other = (SmsRecordReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsRecordReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsRecordReqVo(shId=" + this.getShId() + ", type=" + this.getType() + ", mobile=" + this.getMobile() + ", result=" + this.getResult() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", exportTitle=" + this.getExportTitle() + ")";
    }
}
