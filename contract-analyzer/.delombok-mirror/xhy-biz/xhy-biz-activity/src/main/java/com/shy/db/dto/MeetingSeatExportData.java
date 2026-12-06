package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.shy.common.util.MobileCoverUtil;

/**
 * 会议排座导出实体
 */
@ColumnWidth(25)
@ContentRowHeight(14)
public class MeetingSeatExportData {

    @ExcelProperty("座位")
    private String seatNo;

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("活动标签")
    private String activityTag;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("单位名称")
    private String companyName;

    @ExcelProperty("单位职务")
    private String companyJob;

    public String getSeatNo() {
        return seatNo;
    }

    public void setSeatNo(String seatNo) {
        this.seatNo = seatNo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getActivityTag() {
        return activityTag;
    }

    public void setActivityTag(String activityTag) {
        this.activityTag = activityTag;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = MobileCoverUtil.cover(mobile);
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }
}
