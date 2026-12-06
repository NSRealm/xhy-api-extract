package com.shy.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shy.common.vo.MemberOverviewVo;
import com.shy.common.vo.MemberStatVo;
import java.util.List;

/**
 * @author lxl
 * @Description 会员看板配置
 * @createTime 2025年02月12日 14:27:00
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardConfigDto {
    /**
     * 展示的会员类型 1 单位  2 个人 3 都展示
     */
    private Integer memberTypeShow;
    /**
     * 地图区域编码，默认为空，为空则展示全国
     */
    private String regionCode;
    /**
     * 布局槽位配置：7 个槽位的组件定义，按显示顺序
     * 为空时使用默认顺序：branchMember, memberAge, activity, jobStat, industry, policy, gender
     */
    private List<DashboardSlotDto> layoutSlots;

    public void resetData(MemberOverviewVo memberOverviewVo) {
        if (memberTypeShow == 3) {
            return;
        }
        if (memberTypeShow == 2) {
            memberOverviewVo.setCompanyMemberCount(null);
        } else {
            memberOverviewVo.setPersonalMemberCount(null);
        }
    }

    public void resetData(List<MemberStatVo> memberCount) {
        memberCount.forEach(e -> {
            if (memberTypeShow == 2) {
                e.setCompanyMemberCount(null);
            } else if (memberTypeShow == 1) {
                e.setPersonalMemberCount(null);
            }
        });
    }

    public DashboardConfigDto() {
    }

    /**
     * 展示的会员类型 1 单位  2 个人 3 都展示
     */
    public Integer getMemberTypeShow() {
        return this.memberTypeShow;
    }

    /**
     * 地图区域编码，默认为空，为空则展示全国
     */
    public String getRegionCode() {
        return this.regionCode;
    }

    /**
     * 布局槽位配置：7 个槽位的组件定义，按显示顺序
     * 为空时使用默认顺序：branchMember, memberAge, activity, jobStat, industry, policy, gender
     */
    public List<DashboardSlotDto> getLayoutSlots() {
        return this.layoutSlots;
    }

    /**
     * 展示的会员类型 1 单位  2 个人 3 都展示
     */
    public void setMemberTypeShow(final Integer memberTypeShow) {
        this.memberTypeShow = memberTypeShow;
    }

    /**
     * 地图区域编码，默认为空，为空则展示全国
     */
    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 布局槽位配置：7 个槽位的组件定义，按显示顺序
     * 为空时使用默认顺序：branchMember, memberAge, activity, jobStat, industry, policy, gender
     */
    public void setLayoutSlots(final List<DashboardSlotDto> layoutSlots) {
        this.layoutSlots = layoutSlots;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DashboardConfigDto)) return false;
        final DashboardConfigDto other = (DashboardConfigDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberTypeShow = this.getMemberTypeShow();
        final Object other$memberTypeShow = other.getMemberTypeShow();
        if (this$memberTypeShow == null ? other$memberTypeShow != null : !this$memberTypeShow.equals(other$memberTypeShow)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$layoutSlots = this.getLayoutSlots();
        final Object other$layoutSlots = other.getLayoutSlots();
        if (this$layoutSlots == null ? other$layoutSlots != null : !this$layoutSlots.equals(other$layoutSlots)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DashboardConfigDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberTypeShow = this.getMemberTypeShow();
        result = result * PRIME + ($memberTypeShow == null ? 43 : $memberTypeShow.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $layoutSlots = this.getLayoutSlots();
        result = result * PRIME + ($layoutSlots == null ? 43 : $layoutSlots.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DashboardConfigDto(memberTypeShow=" + this.getMemberTypeShow() + ", regionCode=" + this.getRegionCode() + ", layoutSlots=" + this.getLayoutSlots() + ")";
    }
}
