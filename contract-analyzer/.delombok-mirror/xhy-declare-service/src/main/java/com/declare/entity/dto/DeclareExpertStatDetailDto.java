package com.declare.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * 专家评审工作汇总详情dto
 * @author ：ZhaoYuhao
 * @date   ：2025/10/28 11:18
 */
@Schema(description = "专家评审工作汇总详情dto")
public class DeclareExpertStatDetailDto implements Serializable {
    @Schema(description = "专家信息dto")
    ExpertUserInfoDto userInfo;
    @Schema(description = "专家评审汇总dto集合")
    List<ExpertAuditStatDto> statList;

    public DeclareExpertStatDetailDto() {
    }

    public ExpertUserInfoDto getUserInfo() {
        return this.userInfo;
    }

    public List<ExpertAuditStatDto> getStatList() {
        return this.statList;
    }

    public void setUserInfo(final ExpertUserInfoDto userInfo) {
        this.userInfo = userInfo;
    }

    public void setStatList(final List<ExpertAuditStatDto> statList) {
        this.statList = statList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareExpertStatDetailDto)) return false;
        final DeclareExpertStatDetailDto other = (DeclareExpertStatDetailDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userInfo = this.getUserInfo();
        final Object other$userInfo = other.getUserInfo();
        if (this$userInfo == null ? other$userInfo != null : !this$userInfo.equals(other$userInfo)) return false;
        final Object this$statList = this.getStatList();
        final Object other$statList = other.getStatList();
        if (this$statList == null ? other$statList != null : !this$statList.equals(other$statList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareExpertStatDetailDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userInfo = this.getUserInfo();
        result = result * PRIME + ($userInfo == null ? 43 : $userInfo.hashCode());
        final Object $statList = this.getStatList();
        result = result * PRIME + ($statList == null ? 43 : $statList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareExpertStatDetailDto(userInfo=" + this.getUserInfo() + ", statList=" + this.getStatList() + ")";
    }
}
