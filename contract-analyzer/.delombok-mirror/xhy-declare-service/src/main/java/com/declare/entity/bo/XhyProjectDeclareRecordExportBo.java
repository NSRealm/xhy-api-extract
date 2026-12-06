package com.declare.entity.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * <p>
 * 项目申报记录表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyProjectDeclareRecordExportBo {
    /**
     * 申报人
     */
    @ExcelProperty("申报主体")
    private String declarer;
    /**
     * 项目类型
     */
    @ExcelProperty("申报类型")
    private String projectType;
    /**
     * 提交人
     */
    @ExcelProperty("申报联系人")
    private String contactName;
    /**
     * 联系方式
     */
    @ExcelProperty("联系方式")
    private String contactMobile;
    /**
     * 完成人员
     */
    @ExcelProperty("完成单位")
    private String finishCompany;
    /**
     * 完成人员
     */
    @ExcelProperty("完成人员")
    private String finishUsers;
    /**
     * 评审状态 -2 拒绝申报 -1 驳回 0 待审核 1待评审 2已通过
     */
    @ExcelIgnore
    private Integer status;
    @ExcelIgnore
    private Integer stage;
    @ExcelProperty("申报日期")
    private Date createTime;
    @ExcelProperty("状态")
    private String statusStr;

    /**
     * 评审状态 -2 拒绝申报 -1 驳回 0 待审核 1待评审 2已通过
     */
    public String getStatusStr() {
        switch (status) {
        case 1: 
            return "待评审";
        case -2: 
            return "拒绝申报";
        case -1: 
            return "驳回";
        case 0: 
            return "待审核";
        case 2: 
            return "已通过";
        default: 
            return "";
        }
    }

    public XhyProjectDeclareRecordExportBo() {
    }

    /**
     * 申报人
     */
    public String getDeclarer() {
        return this.declarer;
    }

    /**
     * 项目类型
     */
    public String getProjectType() {
        return this.projectType;
    }

    /**
     * 提交人
     */
    public String getContactName() {
        return this.contactName;
    }

    /**
     * 联系方式
     */
    public String getContactMobile() {
        return this.contactMobile;
    }

    /**
     * 完成人员
     */
    public String getFinishCompany() {
        return this.finishCompany;
    }

    /**
     * 完成人员
     */
    public String getFinishUsers() {
        return this.finishUsers;
    }

    /**
     * 评审状态 -2 拒绝申报 -1 驳回 0 待审核 1待评审 2已通过
     */
    public Integer getStatus() {
        return this.status;
    }

    public Integer getStage() {
        return this.stage;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 申报人
     */
    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    /**
     * 项目类型
     */
    public void setProjectType(final String projectType) {
        this.projectType = projectType;
    }

    /**
     * 提交人
     */
    public void setContactName(final String contactName) {
        this.contactName = contactName;
    }

    /**
     * 联系方式
     */
    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 完成人员
     */
    public void setFinishCompany(final String finishCompany) {
        this.finishCompany = finishCompany;
    }

    /**
     * 完成人员
     */
    public void setFinishUsers(final String finishUsers) {
        this.finishUsers = finishUsers;
    }

    /**
     * 评审状态 -2 拒绝申报 -1 驳回 0 待审核 1待评审 2已通过
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setStage(final Integer stage) {
        this.stage = stage;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setStatusStr(final String statusStr) {
        this.statusStr = statusStr;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareRecordExportBo)) return false;
        final XhyProjectDeclareRecordExportBo other = (XhyProjectDeclareRecordExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$stage = this.getStage();
        final Object other$stage = other.getStage();
        if (this$stage == null ? other$stage != null : !this$stage.equals(other$stage)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$projectType = this.getProjectType();
        final Object other$projectType = other.getProjectType();
        if (this$projectType == null ? other$projectType != null : !this$projectType.equals(other$projectType)) return false;
        final Object this$contactName = this.getContactName();
        final Object other$contactName = other.getContactName();
        if (this$contactName == null ? other$contactName != null : !this$contactName.equals(other$contactName)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$finishCompany = this.getFinishCompany();
        final Object other$finishCompany = other.getFinishCompany();
        if (this$finishCompany == null ? other$finishCompany != null : !this$finishCompany.equals(other$finishCompany)) return false;
        final Object this$finishUsers = this.getFinishUsers();
        final Object other$finishUsers = other.getFinishUsers();
        if (this$finishUsers == null ? other$finishUsers != null : !this$finishUsers.equals(other$finishUsers)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$statusStr = this.getStatusStr();
        final Object other$statusStr = other.getStatusStr();
        if (this$statusStr == null ? other$statusStr != null : !this$statusStr.equals(other$statusStr)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareRecordExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $stage = this.getStage();
        result = result * PRIME + ($stage == null ? 43 : $stage.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $projectType = this.getProjectType();
        result = result * PRIME + ($projectType == null ? 43 : $projectType.hashCode());
        final Object $contactName = this.getContactName();
        result = result * PRIME + ($contactName == null ? 43 : $contactName.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $finishCompany = this.getFinishCompany();
        result = result * PRIME + ($finishCompany == null ? 43 : $finishCompany.hashCode());
        final Object $finishUsers = this.getFinishUsers();
        result = result * PRIME + ($finishUsers == null ? 43 : $finishUsers.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $statusStr = this.getStatusStr();
        result = result * PRIME + ($statusStr == null ? 43 : $statusStr.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareRecordExportBo(declarer=" + this.getDeclarer() + ", projectType=" + this.getProjectType() + ", contactName=" + this.getContactName() + ", contactMobile=" + this.getContactMobile() + ", finishCompany=" + this.getFinishCompany() + ", finishUsers=" + this.getFinishUsers() + ", status=" + this.getStatus() + ", stage=" + this.getStage() + ", createTime=" + this.getCreateTime() + ", statusStr=" + this.getStatusStr() + ")";
    }
}
