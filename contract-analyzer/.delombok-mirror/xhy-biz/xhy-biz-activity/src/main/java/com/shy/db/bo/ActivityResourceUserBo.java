package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import org.hibernate.validator.constraints.Length;
import org.apache.commons.lang3.StringUtils;

public class ActivityResourceUserBo {
    /**
     * 行号
     */
    @ExcelIgnore
    private Integer rowIndex;
    /**
     * 用户手机号码
     */
    @ExcelProperty("手机号码")
    @Length(max = 64)
    private String mobile;
    /**
     * 姓名
     */
    @ExcelProperty("姓名")
    @Length(max = 64)
    private String username;
    /**
     * 组号，兼容旧模板表头
     */
    @ExcelProperty("序号")
    @Length(max = 10)
    private String tableNo;
    /**
     * 组号，兼容新模板表头
     */
    @ExcelProperty("组号")
    @Length(max = 10)
    private String groupTableNo;
    /**
     * 座位号
     */
    @ExcelProperty("座位号")
    @Length(max = 20)
    private String groupNo;

    public String getTableNo() {
        return StringUtils.isNotBlank(tableNo) ? tableNo : groupTableNo;
    }

    /**
     * 行号
     */
    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    /**
     * 用户手机号码
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 组号，兼容旧模板表头
     */
    public void setTableNo(final String tableNo) {
        this.tableNo = tableNo;
    }

    /**
     * 组号，兼容新模板表头
     */
    public void setGroupTableNo(final String groupTableNo) {
        this.groupTableNo = groupTableNo;
    }

    /**
     * 座位号
     */
    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    /**
     * 行号
     */
    public Integer getRowIndex() {
        return this.rowIndex;
    }

    /**
     * 用户手机号码
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 组号，兼容新模板表头
     */
    public String getGroupTableNo() {
        return this.groupTableNo;
    }

    /**
     * 座位号
     */
    public String getGroupNo() {
        return this.groupNo;
    }
}
