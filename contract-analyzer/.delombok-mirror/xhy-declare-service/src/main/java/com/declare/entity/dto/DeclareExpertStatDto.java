package com.declare.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 专家评审工作汇总dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/28 11:18
 */
@Schema(description = "专家评审工作汇总dto")
public class DeclareExpertStatDto implements Serializable {
    @ExcelIgnore
    @Schema(description = "专家userId")
    private Long userId;
    @ExcelProperty("专家名称")
    @Schema(description = "专家名称")
    private String userName;
    @ExcelProperty("单位名称")
    @Schema(description = "单位名称")
    private String companyName;
    @ExcelProperty("手机号")
    @Schema(description = "手机号")
    private String mobile;
    @ExcelProperty("所属专家组名称")
    @Schema(description = "所属专家组名称")
    private String groupName;
    @ExcelProperty("已审核数量")
    @Schema(description = "已审核数量")
    private Integer reviewedCount = 0;
    @ExcelProperty("待审核数量")
    @Schema(description = "待审核数量")
    private Integer unreviewedCount = 0;

    public DeclareExpertStatDto() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public Integer getReviewedCount() {
        return this.reviewedCount;
    }

    public Integer getUnreviewedCount() {
        return this.unreviewedCount;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setGroupName(final String groupName) {
        this.groupName = groupName;
    }

    public void setReviewedCount(final Integer reviewedCount) {
        this.reviewedCount = reviewedCount;
    }

    public void setUnreviewedCount(final Integer unreviewedCount) {
        this.unreviewedCount = unreviewedCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareExpertStatDto)) return false;
        final DeclareExpertStatDto other = (DeclareExpertStatDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$reviewedCount = this.getReviewedCount();
        final Object other$reviewedCount = other.getReviewedCount();
        if (this$reviewedCount == null ? other$reviewedCount != null : !this$reviewedCount.equals(other$reviewedCount)) return false;
        final Object this$unreviewedCount = this.getUnreviewedCount();
        final Object other$unreviewedCount = other.getUnreviewedCount();
        if (this$unreviewedCount == null ? other$unreviewedCount != null : !this$unreviewedCount.equals(other$unreviewedCount)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$groupName = this.getGroupName();
        final Object other$groupName = other.getGroupName();
        if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareExpertStatDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $reviewedCount = this.getReviewedCount();
        result = result * PRIME + ($reviewedCount == null ? 43 : $reviewedCount.hashCode());
        final Object $unreviewedCount = this.getUnreviewedCount();
        result = result * PRIME + ($unreviewedCount == null ? 43 : $unreviewedCount.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $groupName = this.getGroupName();
        result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareExpertStatDto(userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", groupName=" + this.getGroupName() + ", reviewedCount=" + this.getReviewedCount() + ", unreviewedCount=" + this.getUnreviewedCount() + ")";
    }
}
