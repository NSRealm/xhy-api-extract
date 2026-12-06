package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;

/**
 * 考评员导入行（Excel 模板：姓名、手机号）
 */
public class SkillExamExaminerImportRow implements Serializable {
    @ExcelProperty("姓名")
    private String username;
    /**
     * 匹配系统用户的唯一键
     */
    @ExcelProperty("手机号")
    private String mobile;
    private static final long serialVersionUID = 1L;

    public SkillExamExaminerImportRow() {
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 匹配系统用户的唯一键
     */
    public String getMobile() {
        return this.mobile;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 匹配系统用户的唯一键
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SkillExamExaminerImportRow)) return false;
        final SkillExamExaminerImportRow other = (SkillExamExaminerImportRow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SkillExamExaminerImportRow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SkillExamExaminerImportRow(username=" + this.getUsername() + ", mobile=" + this.getMobile() + ")";
    }
}
