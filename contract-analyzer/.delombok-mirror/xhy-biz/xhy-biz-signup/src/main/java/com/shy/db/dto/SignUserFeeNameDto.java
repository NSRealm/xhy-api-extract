package com.shy.db.dto;

import java.math.BigDecimal;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月01日 10:47:00
 */
public class SignUserFeeNameDto {
    private Long signUserId;
    private String feeNames;
    private String proofUrl;
    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学时（非表字段，列表聚合）
     */
    private BigDecimal packageClassHours;
    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学分（非表字段，列表聚合）
     */
    private BigDecimal packageStudyCredit;
    /**
     * 继续教育培训套餐等：关联 xhy_training_package_course + zp_training_course 的课程名称（逗号分隔，列表聚合）
     */
    private String packageCourses;

    public String getFeeNames() {
        return feeNames == null ? "" : feeNames;
    }

    public String feeNamesWithCost(BigDecimal cost) {
        if (feeNames == null) {
            return "";
        }
        String costStr;
        if (cost != null && cost.stripTrailingZeros().scale() <= 0) {
            // 如果小数部分都为0，则显示为整数
            costStr = cost.toBigInteger().toString();
        } else {
            costStr = cost != null ? cost.toString() : "0";
        }
        return feeNames + "(" + costStr + "元)";
    }

    public String getProofUrl() {
        return proofUrl == null ? "" : proofUrl;
    }

    public SignUserFeeNameDto() {
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学时（非表字段，列表聚合）
     */
    public BigDecimal getPackageClassHours() {
        return this.packageClassHours;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学分（非表字段，列表聚合）
     */
    public BigDecimal getPackageStudyCredit() {
        return this.packageStudyCredit;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package_course + zp_training_course 的课程名称（逗号分隔，列表聚合）
     */
    public String getPackageCourses() {
        return this.packageCourses;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学时（非表字段，列表聚合）
     */
    public void setPackageClassHours(final BigDecimal packageClassHours) {
        this.packageClassHours = packageClassHours;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package 的学分（非表字段，列表聚合）
     */
    public void setPackageStudyCredit(final BigDecimal packageStudyCredit) {
        this.packageStudyCredit = packageStudyCredit;
    }

    /**
     * 继续教育培训套餐等：关联 xhy_training_package_course + zp_training_course 的课程名称（逗号分隔，列表聚合）
     */
    public void setPackageCourses(final String packageCourses) {
        this.packageCourses = packageCourses;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUserFeeNameDto)) return false;
        final SignUserFeeNameDto other = (SignUserFeeNameDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$packageClassHours = this.getPackageClassHours();
        final Object other$packageClassHours = other.getPackageClassHours();
        if (this$packageClassHours == null ? other$packageClassHours != null : !this$packageClassHours.equals(other$packageClassHours)) return false;
        final Object this$packageStudyCredit = this.getPackageStudyCredit();
        final Object other$packageStudyCredit = other.getPackageStudyCredit();
        if (this$packageStudyCredit == null ? other$packageStudyCredit != null : !this$packageStudyCredit.equals(other$packageStudyCredit)) return false;
        final Object this$packageCourses = this.getPackageCourses();
        final Object other$packageCourses = other.getPackageCourses();
        if (this$packageCourses == null ? other$packageCourses != null : !this$packageCourses.equals(other$packageCourses)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUserFeeNameDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $packageClassHours = this.getPackageClassHours();
        result = result * PRIME + ($packageClassHours == null ? 43 : $packageClassHours.hashCode());
        final Object $packageStudyCredit = this.getPackageStudyCredit();
        result = result * PRIME + ($packageStudyCredit == null ? 43 : $packageStudyCredit.hashCode());
        final Object $packageCourses = this.getPackageCourses();
        result = result * PRIME + ($packageCourses == null ? 43 : $packageCourses.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUserFeeNameDto(signUserId=" + this.getSignUserId() + ", feeNames=" + this.getFeeNames() + ", proofUrl=" + this.getProofUrl() + ", packageClassHours=" + this.getPackageClassHours() + ", packageStudyCredit=" + this.getPackageStudyCredit() + ", packageCourses=" + this.getPackageCourses() + ")";
    }
}
