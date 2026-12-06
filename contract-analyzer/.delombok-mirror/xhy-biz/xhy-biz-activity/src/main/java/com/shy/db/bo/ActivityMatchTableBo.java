package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import org.hibernate.validator.constraints.Length;

public class ActivityMatchTableBo {
    /**
     * 行号
     */
    @ExcelIgnore
    private Integer rowIndex;
    /**
     * 桌号
     */
    @ExcelProperty("台")
    @Length(max = 8)
    private Integer tableNum;
    /**
     * 先手方手机号
     */
    @ExcelProperty("先手方手机号")
    @Length(max = 16)
    private String redSideMobile;
    /**
     * 先手方编号
     */
    @ExcelProperty("先手方编号")
    @Length(max = 8)
    private Integer redSideUserNo;
    /**
     * 先手方单位
     */
    @ExcelProperty("先手方单位")
    @Length(max = 64)
    private String redSideTeam;
    /**
     * 先手方姓名
     */
    @ExcelProperty("先手方姓名")
    @Length(max = 64)
    private String redSideName;
    /**
     * 先手方积分
     */
    @ExcelProperty("先手方积分")
    @Length(max = 64)
    private Integer redSidePoint;
    /**
     * 成绩
     */
    @ExcelProperty("成绩")
    @Length(max = 64)
    private String result;
    /**
     * 后手方积分
     */
    @ExcelProperty("后手方积分")
    @Length(max = 64)
    private Integer blackSidePoint;
    /**
     * 后手方姓名
     */
    @ExcelProperty("后手方姓名")
    @Length(max = 64)
    private String blackSideName;
    /**
     * 后手方单位
     */
    @ExcelProperty("后手方单位")
    @Length(max = 64)
    private String blackSideTeam;
    /**
     * 后手方编号
     */
    @ExcelProperty("后手方编号")
    @Length(max = 8)
    private Integer blackSideUserNo;
    /**
     * 后手方手机号
     */
    @ExcelProperty("后手方手机号")
    @Length(max = 16)
    private String blackSideMobile;

    /**
     * 行号
     */
    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    /**
     * 桌号
     */
    public void setTableNum(final Integer tableNum) {
        this.tableNum = tableNum;
    }

    /**
     * 先手方手机号
     */
    public void setRedSideMobile(final String redSideMobile) {
        this.redSideMobile = redSideMobile;
    }

    /**
     * 先手方编号
     */
    public void setRedSideUserNo(final Integer redSideUserNo) {
        this.redSideUserNo = redSideUserNo;
    }

    /**
     * 先手方单位
     */
    public void setRedSideTeam(final String redSideTeam) {
        this.redSideTeam = redSideTeam;
    }

    /**
     * 先手方姓名
     */
    public void setRedSideName(final String redSideName) {
        this.redSideName = redSideName;
    }

    /**
     * 先手方积分
     */
    public void setRedSidePoint(final Integer redSidePoint) {
        this.redSidePoint = redSidePoint;
    }

    /**
     * 成绩
     */
    public void setResult(final String result) {
        this.result = result;
    }

    /**
     * 后手方积分
     */
    public void setBlackSidePoint(final Integer blackSidePoint) {
        this.blackSidePoint = blackSidePoint;
    }

    /**
     * 后手方姓名
     */
    public void setBlackSideName(final String blackSideName) {
        this.blackSideName = blackSideName;
    }

    /**
     * 后手方单位
     */
    public void setBlackSideTeam(final String blackSideTeam) {
        this.blackSideTeam = blackSideTeam;
    }

    /**
     * 后手方编号
     */
    public void setBlackSideUserNo(final Integer blackSideUserNo) {
        this.blackSideUserNo = blackSideUserNo;
    }

    /**
     * 后手方手机号
     */
    public void setBlackSideMobile(final String blackSideMobile) {
        this.blackSideMobile = blackSideMobile;
    }

    /**
     * 行号
     */
    public Integer getRowIndex() {
        return this.rowIndex;
    }

    /**
     * 桌号
     */
    public Integer getTableNum() {
        return this.tableNum;
    }

    /**
     * 先手方手机号
     */
    public String getRedSideMobile() {
        return this.redSideMobile;
    }

    /**
     * 先手方编号
     */
    public Integer getRedSideUserNo() {
        return this.redSideUserNo;
    }

    /**
     * 先手方单位
     */
    public String getRedSideTeam() {
        return this.redSideTeam;
    }

    /**
     * 先手方姓名
     */
    public String getRedSideName() {
        return this.redSideName;
    }

    /**
     * 先手方积分
     */
    public Integer getRedSidePoint() {
        return this.redSidePoint;
    }

    /**
     * 成绩
     */
    public String getResult() {
        return this.result;
    }

    /**
     * 后手方积分
     */
    public Integer getBlackSidePoint() {
        return this.blackSidePoint;
    }

    /**
     * 后手方姓名
     */
    public String getBlackSideName() {
        return this.blackSideName;
    }

    /**
     * 后手方单位
     */
    public String getBlackSideTeam() {
        return this.blackSideTeam;
    }

    /**
     * 后手方编号
     */
    public Integer getBlackSideUserNo() {
        return this.blackSideUserNo;
    }

    /**
     * 后手方手机号
     */
    public String getBlackSideMobile() {
        return this.blackSideMobile;
    }
}
