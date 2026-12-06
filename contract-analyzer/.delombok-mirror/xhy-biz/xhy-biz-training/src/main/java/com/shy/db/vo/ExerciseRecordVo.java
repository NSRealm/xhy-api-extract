package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

/**
 * @author lxl
 * @Description 刷题记录vo
 * @createTime 2025年07月21日 15:35:00
 */
public class ExerciseRecordVo {
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("手机号码")
    private String mobile;
    @ExcelProperty("开始时间")
    private Date startTime;
    @ExcelProperty("完成时间")
    private Date finishTime;
    @ExcelProperty("答题总数")
    private Integer total;
    @ExcelProperty("正确答题数")
    private Integer correct;
    @ExcelProperty("错误答题数")
    private Integer errors;

    public Integer getErrors() {
        return total - correct;
    }

    public ExerciseRecordVo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getFinishTime() {
        return this.finishTime;
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getCorrect() {
        return this.correct;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setCorrect(final Integer correct) {
        this.correct = correct;
    }

    public void setErrors(final Integer errors) {
        this.errors = errors;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExerciseRecordVo)) return false;
        final ExerciseRecordVo other = (ExerciseRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$correct = this.getCorrect();
        final Object other$correct = other.getCorrect();
        if (this$correct == null ? other$correct != null : !this$correct.equals(other$correct)) return false;
        final Object this$errors = this.getErrors();
        final Object other$errors = other.getErrors();
        if (this$errors == null ? other$errors != null : !this$errors.equals(other$errors)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExerciseRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $correct = this.getCorrect();
        result = result * PRIME + ($correct == null ? 43 : $correct.hashCode());
        final Object $errors = this.getErrors();
        result = result * PRIME + ($errors == null ? 43 : $errors.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExerciseRecordVo(username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", startTime=" + this.getStartTime() + ", finishTime=" + this.getFinishTime() + ", total=" + this.getTotal() + ", correct=" + this.getCorrect() + ", errors=" + this.getErrors() + ")";
    }
}
