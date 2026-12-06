package com.shy.db.bo;

import cn.hutool.core.util.ReflectUtil;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.shy.common.itfc.DisposeJobName;
import com.shy.db.spi.activity.TagInfoInclude;
import com.shy.db.util.UserSortUtils;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;

@ColumnWidth(25)
public class ZpActivityUserListForReport implements Comparable<ZpActivityUserListForReport>, TagInfoInclude, DisposeJobName {
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private Long groupId;
    @ExcelIgnore
    private Integer registrationStatus;
    @ExcelIgnore
    private Integer userType;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("活动标签")
    private String tagName;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("单位职务")
    private String companyJobName;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("报名提交人")
    private String committer;
    @ExcelIgnore
    private String branchIds;
    @ExcelIgnore
    private Integer registrationTrue;
    @ExcelIgnore
    private Integer checkStatus;
    @ExcelIgnore
    private BigDecimal totalValue;
    @ExcelIgnore
    private Integer activityId;
    @ExcelProperty("是否已签到")
    private String isCheck;
    @ExcelProperty("管理员备注")
    private String adminNote;
    @ExcelProperty("报名缴费")
    private BigDecimal cost;
    @ExcelIgnore
    private Long feeId;
    @ExcelIgnore
    private Integer drawNo;
    @ExcelIgnore
    private String certLevel;
    @ExcelIgnore
    private Integer sortOrder;
    @ExcelIgnore
    private Long actUserId;
    @ExcelIgnore
    private Date registrationTime;
    @ExcelIgnore
    private Date checkTime;
    @ExcelIgnore
    private Date checkOutTime;
    @ExcelProperty("签到图片")
    public String signPic;
    @ExcelIgnore
    private String memberName;

    @Override
    public int compareTo(ZpActivityUserListForReport other) {
        return UserSortUtils.userSort(this.getSortOrder(), other.getSortOrder());
    }

    public String getFieldValue(String fieldName) throws IllegalAccessException {
        Field[] fields = ReflectUtil.getFields(this.getClass());
        for (Field field : fields) {
            if (field.getName().equals(fieldName)) {
                field.setAccessible(true);
                return field.get(this) == null ? "" : field.get(this).toString();
            }
        }
        return "";
    }

    @Override
    public Long selfSignUserId() {
        return this.getActUserId();
    }

    @Override
    public void putTagName(String tagName) {
        this.setTagName(tagName);
    }

    public ZpActivityUserListForReport() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getGroupId() {
        return this.groupId;
    }

    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public String getUsername() {
        return this.username;
    }

    public String getTagName() {
        return this.tagName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJobName() {
        return this.companyJobName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCommitter() {
        return this.committer;
    }

    public String getBranchIds() {
        return this.branchIds;
    }

    public Integer getRegistrationTrue() {
        return this.registrationTrue;
    }

    public Integer getCheckStatus() {
        return this.checkStatus;
    }

    public BigDecimal getTotalValue() {
        return this.totalValue;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public String getIsCheck() {
        return this.isCheck;
    }

    public String getAdminNote() {
        return this.adminNote;
    }

    public BigDecimal getCost() {
        return this.cost;
    }

    public Long getFeeId() {
        return this.feeId;
    }

    public Integer getDrawNo() {
        return this.drawNo;
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Long getActUserId() {
        return this.actUserId;
    }

    public Date getRegistrationTime() {
        return this.registrationTime;
    }

    public Date getCheckTime() {
        return this.checkTime;
    }

    public Date getCheckOutTime() {
        return this.checkOutTime;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setUserType(final Integer userType) {
        this.userType = userType;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJobName(final String companyJobName) {
        this.companyJobName = companyJobName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCommitter(final String committer) {
        this.committer = committer;
    }

    public void setBranchIds(final String branchIds) {
        this.branchIds = branchIds;
    }

    public void setRegistrationTrue(final Integer registrationTrue) {
        this.registrationTrue = registrationTrue;
    }

    public void setCheckStatus(final Integer checkStatus) {
        this.checkStatus = checkStatus;
    }

    public void setTotalValue(final BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setIsCheck(final String isCheck) {
        this.isCheck = isCheck;
    }

    public void setAdminNote(final String adminNote) {
        this.adminNote = adminNote;
    }

    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setDrawNo(final Integer drawNo) {
        this.drawNo = drawNo;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setActUserId(final Long actUserId) {
        this.actUserId = actUserId;
    }

    public void setRegistrationTime(final Date registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCheckTime(final Date checkTime) {
        this.checkTime = checkTime;
    }

    public void setCheckOutTime(final Date checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpActivityUserListForReport)) return false;
        final ZpActivityUserListForReport other = (ZpActivityUserListForReport) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$userType = this.getUserType();
        final Object other$userType = other.getUserType();
        if (this$userType == null ? other$userType != null : !this$userType.equals(other$userType)) return false;
        final Object this$registrationTrue = this.getRegistrationTrue();
        final Object other$registrationTrue = other.getRegistrationTrue();
        if (this$registrationTrue == null ? other$registrationTrue != null : !this$registrationTrue.equals(other$registrationTrue)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$drawNo = this.getDrawNo();
        final Object other$drawNo = other.getDrawNo();
        if (this$drawNo == null ? other$drawNo != null : !this$drawNo.equals(other$drawNo)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$actUserId = this.getActUserId();
        final Object other$actUserId = other.getActUserId();
        if (this$actUserId == null ? other$actUserId != null : !this$actUserId.equals(other$actUserId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJobName = this.getCompanyJobName();
        final Object other$companyJobName = other.getCompanyJobName();
        if (this$companyJobName == null ? other$companyJobName != null : !this$companyJobName.equals(other$companyJobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$committer = this.getCommitter();
        final Object other$committer = other.getCommitter();
        if (this$committer == null ? other$committer != null : !this$committer.equals(other$committer)) return false;
        final Object this$branchIds = this.getBranchIds();
        final Object other$branchIds = other.getBranchIds();
        if (this$branchIds == null ? other$branchIds != null : !this$branchIds.equals(other$branchIds)) return false;
        final Object this$totalValue = this.getTotalValue();
        final Object other$totalValue = other.getTotalValue();
        if (this$totalValue == null ? other$totalValue != null : !this$totalValue.equals(other$totalValue)) return false;
        final Object this$isCheck = this.getIsCheck();
        final Object other$isCheck = other.getIsCheck();
        if (this$isCheck == null ? other$isCheck != null : !this$isCheck.equals(other$isCheck)) return false;
        final Object this$adminNote = this.getAdminNote();
        final Object other$adminNote = other.getAdminNote();
        if (this$adminNote == null ? other$adminNote != null : !this$adminNote.equals(other$adminNote)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$checkOutTime = this.getCheckOutTime();
        final Object other$checkOutTime = other.getCheckOutTime();
        if (this$checkOutTime == null ? other$checkOutTime != null : !this$checkOutTime.equals(other$checkOutTime)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpActivityUserListForReport;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $userType = this.getUserType();
        result = result * PRIME + ($userType == null ? 43 : $userType.hashCode());
        final Object $registrationTrue = this.getRegistrationTrue();
        result = result * PRIME + ($registrationTrue == null ? 43 : $registrationTrue.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $drawNo = this.getDrawNo();
        result = result * PRIME + ($drawNo == null ? 43 : $drawNo.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $actUserId = this.getActUserId();
        result = result * PRIME + ($actUserId == null ? 43 : $actUserId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJobName = this.getCompanyJobName();
        result = result * PRIME + ($companyJobName == null ? 43 : $companyJobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $committer = this.getCommitter();
        result = result * PRIME + ($committer == null ? 43 : $committer.hashCode());
        final Object $branchIds = this.getBranchIds();
        result = result * PRIME + ($branchIds == null ? 43 : $branchIds.hashCode());
        final Object $totalValue = this.getTotalValue();
        result = result * PRIME + ($totalValue == null ? 43 : $totalValue.hashCode());
        final Object $isCheck = this.getIsCheck();
        result = result * PRIME + ($isCheck == null ? 43 : $isCheck.hashCode());
        final Object $adminNote = this.getAdminNote();
        result = result * PRIME + ($adminNote == null ? 43 : $adminNote.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $checkOutTime = this.getCheckOutTime();
        result = result * PRIME + ($checkOutTime == null ? 43 : $checkOutTime.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpActivityUserListForReport(userId=" + this.getUserId() + ", groupId=" + this.getGroupId() + ", registrationStatus=" + this.getRegistrationStatus() + ", userType=" + this.getUserType() + ", username=" + this.getUsername() + ", tagName=" + this.getTagName() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", companyJobName=" + this.getCompanyJobName() + ", mobile=" + this.getMobile() + ", committer=" + this.getCommitter() + ", branchIds=" + this.getBranchIds() + ", registrationTrue=" + this.getRegistrationTrue() + ", checkStatus=" + this.getCheckStatus() + ", totalValue=" + this.getTotalValue() + ", activityId=" + this.getActivityId() + ", isCheck=" + this.getIsCheck() + ", adminNote=" + this.getAdminNote() + ", cost=" + this.getCost() + ", feeId=" + this.getFeeId() + ", drawNo=" + this.getDrawNo() + ", certLevel=" + this.getCertLevel() + ", sortOrder=" + this.getSortOrder() + ", actUserId=" + this.getActUserId() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", checkOutTime=" + this.getCheckOutTime() + ", signPic=" + this.getSignPic() + ", memberName=" + this.getMemberName() + ")";
    }
}
