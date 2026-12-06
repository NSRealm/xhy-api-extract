package com.shy.common.vo;

import java.util.Arrays;
import java.util.List;

/**
 * @author lxl
 * @Description 字段分析vo
 * @createTime 2024年09月11日 17:20:00
 */
public class RegionStatVo {
    private Integer pId;
    private String name;
    private Integer regionCode;
    /**
     * 经度
     */
    private String lng;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 数量
     */
    private Integer count;
    private List<RegionStatVo> children;

    public List<String> getValue() {
        return Arrays.asList(lng, lat, String.valueOf(count));
    }

    public RegionStatVo() {
    }

    public Integer getPId() {
        return this.pId;
    }

    public String getName() {
        return this.name;
    }

    public Integer getRegionCode() {
        return this.regionCode;
    }

    /**
     * 经度
     */
    public String getLng() {
        return this.lng;
    }

    /**
     * 纬度
     */
    public String getLat() {
        return this.lat;
    }

    /**
     * 数量
     */
    public Integer getCount() {
        return this.count;
    }

    public List<RegionStatVo> getChildren() {
        return this.children;
    }

    public void setPId(final Integer pId) {
        this.pId = pId;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setRegionCode(final Integer regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 经度
     */
    public void setLng(final String lng) {
        this.lng = lng;
    }

    /**
     * 纬度
     */
    public void setLat(final String lat) {
        this.lat = lat;
    }

    /**
     * 数量
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    public void setChildren(final List<RegionStatVo> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegionStatVo)) return false;
        final RegionStatVo other = (RegionStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pId = this.getPId();
        final Object other$pId = other.getPId();
        if (this$pId == null ? other$pId != null : !this$pId.equals(other$pId)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegionStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pId = this.getPId();
        result = result * PRIME + ($pId == null ? 43 : $pId.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RegionStatVo(pId=" + this.getPId() + ", name=" + this.getName() + ", regionCode=" + this.getRegionCode() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", count=" + this.getCount() + ", children=" + this.getChildren() + ")";
    }
}
