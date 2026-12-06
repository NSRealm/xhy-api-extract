package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.shy.common.util.MobileCoverUtil;

/**
 * 宴会排座导出实体类
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/27
 */
@ColumnWidth(25)
@ContentRowHeight(14)
public class ActivityBanquetExportData {

    @ExcelIgnore
    private Integer tableNo;
    @ExcelIgnore
    private String tableName;

    @ExcelProperty("组号")
    private Integer sortOrder;

    @ExcelProperty("座位")
    private String groupNo;

    /**
     * 姓名
     */
    @ExcelProperty("姓名")
    private String username;

    /**
     * 活动标签
     */
    @ExcelProperty("活动标签")
    private String activityTag;

    /**
     * 手机号
     */
    @ExcelProperty("手机号")
    private String mobile;

    /**
     * 公司名字
     */
    @ExcelProperty("单位名称")
    private String companyName;

    /**
     * 公司职务
     */
    @ExcelProperty("单位职务")
    private String companyJob;

    @ExcelProperty("实到人数")
    private Integer registrationTrue;

    public String getActivityTag() {
        return activityTag;
    }

    public void setActivityTag(String activityTag) {
        this.activityTag = activityTag;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getGroupNo() {
        return groupNo;
    }

    public void setGroupNo(String groupNo) {
        this.groupNo = groupNo;
    }

    public Integer getTableNo() {
        return tableNo;
    }

    public void setTableNo(Integer tableNo) {
        this.tableNo = tableNo;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = MobileCoverUtil.cover(mobile);
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    public Integer getRegistrationTrue() {
        return registrationTrue;
    }

    public void setRegistrationTrue(Integer registrationTrue) {
        this.registrationTrue = registrationTrue;
    }
}
