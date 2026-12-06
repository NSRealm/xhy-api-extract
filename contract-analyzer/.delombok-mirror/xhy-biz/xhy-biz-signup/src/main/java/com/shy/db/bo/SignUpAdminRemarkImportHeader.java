package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;

public class SignUpAdminRemarkImportHeader {

    @ExcelProperty("手机号码")
    private String mobile;

    @ExcelProperty("管理员备注")
    private String adminNote;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }
}
