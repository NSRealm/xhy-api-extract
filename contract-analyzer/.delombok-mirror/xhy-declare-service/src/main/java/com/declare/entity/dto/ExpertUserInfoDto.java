package com.declare.entity.dto;

import com.shy.common.bo.UserBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 专家信息dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/28 11:18
 */
@Schema(description = "专家信息dto")
public class ExpertUserInfoDto implements Serializable {
    @Schema(description = "专家userId")
    private Long userId;
    @Schema(description = "专家名称")
    private String userName;
    @Schema(description = "单位名称")
    private String companyName;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "所属专家组名称")
    private String groupName;

    public ExpertUserInfoDto(UserBo userBo) {
        this.userId = userBo.getId();
        this.userName = userBo.getUsername();
        this.companyName = userBo.getCompanyName();
        this.mobile = userBo.getMobile();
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertUserInfoDto)) return false;
        final ExpertUserInfoDto other = (ExpertUserInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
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
        return other instanceof ExpertUserInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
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
        return "ExpertUserInfoDto(userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", groupName=" + this.getGroupName() + ")";
    }

    public ExpertUserInfoDto() {
    }
}
