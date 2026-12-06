package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.DateDuration;
import com.shy.common.vo.SearchFieldVo;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 官网会员名录搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class PcMemberSearchBo extends PcExpertSearchBo {
    /**
     * 会员类型
     */
    private Integer memberType;
    /**
     * 地图区域
     */
    private String regionCode;
    /**
     * 会员行业分类 id（xhy_classification），与单位 zp_member_industry 关联；由前端按需传入
     */
    private Integer industryId;
    /**
     * 会员标签 id（xhy_tag.id），与 xhy_tag_subject 关联；由前端按需传入
     */
    private Integer memberTagId;
    /**
     * 会员标签分组 id（xhy_tag_group.id）：筛选「该组下任意二级标签」的会员；与 memberTagId 二选一，memberTagId 优先
     */
    private Long memberTagGroupId;

    public PcMemberSearchBo() {
    }

    /**
     * 会员类型
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 地图区域
     */
    public String getRegionCode() {
        return this.regionCode;
    }

    /**
     * 会员行业分类 id（xhy_classification），与单位 zp_member_industry 关联；由前端按需传入
     */
    public Integer getIndustryId() {
        return this.industryId;
    }

    /**
     * 会员标签 id（xhy_tag.id），与 xhy_tag_subject 关联；由前端按需传入
     */
    public Integer getMemberTagId() {
        return this.memberTagId;
    }

    /**
     * 会员标签分组 id（xhy_tag_group.id）：筛选「该组下任意二级标签」的会员；与 memberTagId 二选一，memberTagId 优先
     */
    public Long getMemberTagGroupId() {
        return this.memberTagGroupId;
    }

    /**
     * 会员类型
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 地图区域
     */
    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 会员行业分类 id（xhy_classification），与单位 zp_member_industry 关联；由前端按需传入
     */
    public void setIndustryId(final Integer industryId) {
        this.industryId = industryId;
    }

    /**
     * 会员标签 id（xhy_tag.id），与 xhy_tag_subject 关联；由前端按需传入
     */
    public void setMemberTagId(final Integer memberTagId) {
        this.memberTagId = memberTagId;
    }

    /**
     * 会员标签分组 id（xhy_tag_group.id）：筛选「该组下任意二级标签」的会员；与 memberTagId 二选一，memberTagId 优先
     */
    public void setMemberTagGroupId(final Long memberTagGroupId) {
        this.memberTagGroupId = memberTagGroupId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcMemberSearchBo)) return false;
        final PcMemberSearchBo other = (PcMemberSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$industryId = this.getIndustryId();
        final Object other$industryId = other.getIndustryId();
        if (this$industryId == null ? other$industryId != null : !this$industryId.equals(other$industryId)) return false;
        final Object this$memberTagId = this.getMemberTagId();
        final Object other$memberTagId = other.getMemberTagId();
        if (this$memberTagId == null ? other$memberTagId != null : !this$memberTagId.equals(other$memberTagId)) return false;
        final Object this$memberTagGroupId = this.getMemberTagGroupId();
        final Object other$memberTagGroupId = other.getMemberTagGroupId();
        if (this$memberTagGroupId == null ? other$memberTagGroupId != null : !this$memberTagGroupId.equals(other$memberTagGroupId)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcMemberSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $industryId = this.getIndustryId();
        result = result * PRIME + ($industryId == null ? 43 : $industryId.hashCode());
        final Object $memberTagId = this.getMemberTagId();
        result = result * PRIME + ($memberTagId == null ? 43 : $memberTagId.hashCode());
        final Object $memberTagGroupId = this.getMemberTagGroupId();
        result = result * PRIME + ($memberTagGroupId == null ? 43 : $memberTagGroupId.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcMemberSearchBo(memberType=" + this.getMemberType() + ", regionCode=" + this.getRegionCode() + ", industryId=" + this.getIndustryId() + ", memberTagId=" + this.getMemberTagId() + ", memberTagGroupId=" + this.getMemberTagGroupId() + ")";
    }
}
