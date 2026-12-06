package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

public class ExpertApplyExportBo {
    @ExcelProperty("序号")
    private Integer index;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("专家分类")
    private String tagName;
    @ExcelProperty("修改时间")
    private Date updateTime;
    @ExcelProperty("流程节点")
    private String processNode;
    @ExcelProperty("流程执行人")
    private String processExecutorName;

    public ExpertApplyExportBo() {
    }

    public Integer getIndex() {
        return this.index;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getTagName() {
        return this.tagName;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getProcessNode() {
        return this.processNode;
    }

    public String getProcessExecutorName() {
        return this.processExecutorName;
    }

    public void setIndex(final Integer index) {
        this.index = index;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setProcessNode(final String processNode) {
        this.processNode = processNode;
    }

    public void setProcessExecutorName(final String processExecutorName) {
        this.processExecutorName = processExecutorName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertApplyExportBo)) return false;
        final ExpertApplyExportBo other = (ExpertApplyExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$index = this.getIndex();
        final Object other$index = other.getIndex();
        if (this$index == null ? other$index != null : !this$index.equals(other$index)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$processNode = this.getProcessNode();
        final Object other$processNode = other.getProcessNode();
        if (this$processNode == null ? other$processNode != null : !this$processNode.equals(other$processNode)) return false;
        final Object this$processExecutorName = this.getProcessExecutorName();
        final Object other$processExecutorName = other.getProcessExecutorName();
        if (this$processExecutorName == null ? other$processExecutorName != null : !this$processExecutorName.equals(other$processExecutorName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertApplyExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $index = this.getIndex();
        result = result * PRIME + ($index == null ? 43 : $index.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $processNode = this.getProcessNode();
        result = result * PRIME + ($processNode == null ? 43 : $processNode.hashCode());
        final Object $processExecutorName = this.getProcessExecutorName();
        result = result * PRIME + ($processExecutorName == null ? 43 : $processExecutorName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertApplyExportBo(index=" + this.getIndex() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", tagName=" + this.getTagName() + ", updateTime=" + this.getUpdateTime() + ", processNode=" + this.getProcessNode() + ", processExecutorName=" + this.getProcessExecutorName() + ")";
    }
}
