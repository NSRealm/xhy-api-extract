package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

public class QuestionnaireUserVo {
    @ExcelIgnore
    private Long Id;
    @ExcelIgnore
    private Integer questionnaireId;
    @ExcelIgnore
    private Long userId;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("单位")
    private String companyName;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("是否启用")
    private Boolean enable;
    @ExcelProperty("备注")
    private String remark;

    public QuestionnaireUserVo() {
    }

    public Long getId() {
        return this.Id;
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    public Long getUserId() {
        return this.userId;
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

    public Boolean getEnable() {
        return this.enable;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setId(final Long Id) {
        this.Id = Id;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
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

    public void setEnable(final Boolean enable) {
        this.enable = enable;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireUserVo)) return false;
        final QuestionnaireUserVo other = (QuestionnaireUserVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$Id = this.getId();
        final Object other$Id = other.getId();
        if (this$Id == null ? other$Id != null : !this$Id.equals(other$Id)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$enable = this.getEnable();
        final Object other$enable = other.getEnable();
        if (this$enable == null ? other$enable != null : !this$enable.equals(other$enable)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireUserVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $Id = this.getId();
        result = result * PRIME + ($Id == null ? 43 : $Id.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $enable = this.getEnable();
        result = result * PRIME + ($enable == null ? 43 : $enable.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireUserVo(Id=" + this.getId() + ", questionnaireId=" + this.getQuestionnaireId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", enable=" + this.getEnable() + ", remark=" + this.getRemark() + ")";
    }
}
