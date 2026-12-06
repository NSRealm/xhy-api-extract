package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

/**
 * @author lxl
 * @date 2022/3/24
 * @desc
 */
@ColumnWidth(20)
public class TrainingUserExportBo {

    @ExcelProperty("姓名")
    private String username;

    @ExcelProperty("单位名称")
    private String companyName;

    @ExcelProperty("联系电话")
    private String mobile;

    @ExcelProperty("培训学时")
    private Float classHours;
    ;

    @ExcelProperty("考试是否通过")
    private String examinationPassed;

    @ExcelProperty("是否已颁发证书")
    private String certAward;

    @ExcelProperty("报名时间")
    private String createTime;

    public Float getClassHours() {
        return classHours;
    }

    public void setClassHours(Float classHours) {
        this.classHours = classHours;
    }

    public String getExaminationPassed() {
        return examinationPassed;
    }

    public void setExaminationPassed(String examinationPassed) {
        this.examinationPassed = examinationPassed;
    }

    public String getCertAward() {
        return certAward;
    }

    public void setCertAward(String certAward) {
        this.certAward = certAward;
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
        this.mobile = mobile;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
