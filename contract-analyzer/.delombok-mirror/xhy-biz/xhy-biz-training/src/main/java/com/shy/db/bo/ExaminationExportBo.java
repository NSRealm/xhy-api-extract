package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/23
 */
@ColumnWidth(20)
public class ExaminationExportBo {

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("会员等级")
    private String jobName;

    @ExcelProperty("手机号")
    private String mobile;

    @ExcelProperty("单位名称")
    private String companyName;

    /**
     * 考试总分
     */
    @ExcelProperty("考试得分")
    private Double score;

    /**
     * 考试是否通过
     */
    @ExcelProperty("考试是否通过")
    private String pass;

    @ExcelProperty("考试时间")
    private String examinationTime;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getExaminationTime() {
        return examinationTime;
    }

    public void setExaminationTime(String examinationTime) {
        this.examinationTime = examinationTime;
    }
}
