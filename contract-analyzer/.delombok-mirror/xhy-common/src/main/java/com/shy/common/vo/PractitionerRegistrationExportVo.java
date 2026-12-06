package com.shy.common.vo;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.util.Date;

/**
 * 执业登记记录导出vo
 * @author ：ZhaoYuhao
 * @date   ：2026/1/15 16:30
 */
public class PractitionerRegistrationExportVo implements Serializable {
    @ExcelProperty("提交时间")
    private Date createTime;
    @ExcelProperty("登记编号")
    private String registrationNo;
    @ExcelProperty("执业岗位")
    private String registrationTypeName;
    @ExcelProperty("从业者")
    private String username;
    @ExcelProperty("身份证")
    private String idCard;
    @ExcelProperty("执业机构")
    private String companyName;
    @ExcelProperty("登记日期")
    private String registrationTime;
    @ExcelProperty("离职日期")
    private Date departTime;
    @ExcelProperty("登记状态")
    private String registrationStatus;
    @ExcelProperty("审核状态")
    private String auditStatus;

    public PractitionerRegistrationExportVo(PractitionerRegistrationVo vo) {
        this.createTime = vo.getCreateTime();
        this.registrationNo = vo.getRegistrationNo();
        this.registrationTypeName = vo.getRegistrationTypeName();
        this.username = vo.getUsername();
        this.idCard = vo.getIdCard();
        this.companyName = vo.getCompanyName();
        this.registrationTime = vo.getRegistrationTime() == null ? "" : DateUtil.format(vo.getRegistrationTime(), DatePattern.NORM_DATE_PATTERN);
        this.departTime = vo.getDepartTime();
        if (vo.getRegistrationStatus() != null) {
            this.registrationStatus = vo.getRegistrationStatus() ? "正常" : "离职状态";
        }
        if (vo.getAuditStatus() != null) {
            switch (vo.getAuditStatus()) {
            case -1: 
                this.auditStatus = "拒绝";
                break;
            case 0: 
                this.auditStatus = "待审核";
                break;
            case 1: 
                this.auditStatus = "通过";
                break;
            }
        }
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getRegistrationNo() {
        return this.registrationNo;
    }

    public String getRegistrationTypeName() {
        return this.registrationTypeName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getRegistrationTime() {
        return this.registrationTime;
    }

    public Date getDepartTime() {
        return this.departTime;
    }

    public String getRegistrationStatus() {
        return this.registrationStatus;
    }

    public String getAuditStatus() {
        return this.auditStatus;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setRegistrationNo(final String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public void setRegistrationTypeName(final String registrationTypeName) {
        this.registrationTypeName = registrationTypeName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setRegistrationTime(final String registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setRegistrationStatus(final String registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setAuditStatus(final String auditStatus) {
        this.auditStatus = auditStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerRegistrationExportVo)) return false;
        final PractitionerRegistrationExportVo other = (PractitionerRegistrationExportVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$registrationNo = this.getRegistrationNo();
        final Object other$registrationNo = other.getRegistrationNo();
        if (this$registrationNo == null ? other$registrationNo != null : !this$registrationNo.equals(other$registrationNo)) return false;
        final Object this$registrationTypeName = this.getRegistrationTypeName();
        final Object other$registrationTypeName = other.getRegistrationTypeName();
        if (this$registrationTypeName == null ? other$registrationTypeName != null : !this$registrationTypeName.equals(other$registrationTypeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerRegistrationExportVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $registrationNo = this.getRegistrationNo();
        result = result * PRIME + ($registrationNo == null ? 43 : $registrationNo.hashCode());
        final Object $registrationTypeName = this.getRegistrationTypeName();
        result = result * PRIME + ($registrationTypeName == null ? 43 : $registrationTypeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerRegistrationExportVo(createTime=" + this.getCreateTime() + ", registrationNo=" + this.getRegistrationNo() + ", registrationTypeName=" + this.getRegistrationTypeName() + ", username=" + this.getUsername() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", registrationTime=" + this.getRegistrationTime() + ", departTime=" + this.getDepartTime() + ", registrationStatus=" + this.getRegistrationStatus() + ", auditStatus=" + this.getAuditStatus() + ")";
    }

    public PractitionerRegistrationExportVo() {
    }
}
