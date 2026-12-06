package com.shy.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
public class RegionInfo {
    private Integer id;
    private Integer regionCode;
    /**
     * 父节点id
     */
    private Integer pId;
    /**
     * 祖父节点id
     */
    private Integer gId;
    private String regionName;
    /**
     * 经度
     */
    private String lng;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 子节点
     */
    private List<RegionInfo> childrens;
    /**
     * Map<子节点名称，子节点对象>
     */
    @JsonIgnore
    private Map<String, RegionInfo> childrenNameMap;

    public String fullRegionNames() {
        StringBuilder builder = new StringBuilder();
        getRegionNamesRecursive(this, builder, 0);
        return builder.toString();
    }

    private void getRegionNamesRecursive(RegionInfo region, StringBuilder builder, int deep) {
        if (region == null || deep > 6) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(",");
        }
        builder.append(region.getRegionName());
        List<RegionInfo> children = region.getChildrens();
        if (children != null) {
            for (RegionInfo child : children) {
                getRegionNamesRecursive(child, builder, deep + 1);
            }
        }
    }

    public RegionInfo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getRegionCode() {
        return this.regionCode;
    }

    /**
     * 父节点id
     */
    public Integer getPId() {
        return this.pId;
    }

    /**
     * 祖父节点id
     */
    public Integer getGId() {
        return this.gId;
    }

    public String getRegionName() {
        return this.regionName;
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
     * 子节点
     */
    public List<RegionInfo> getChildrens() {
        return this.childrens;
    }

    /**
     * Map<子节点名称，子节点对象>
     */
    public Map<String, RegionInfo> getChildrenNameMap() {
        return this.childrenNameMap;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setRegionCode(final Integer regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 父节点id
     */
    public void setPId(final Integer pId) {
        this.pId = pId;
    }

    /**
     * 祖父节点id
     */
    public void setGId(final Integer gId) {
        this.gId = gId;
    }

    public void setRegionName(final String regionName) {
        this.regionName = regionName;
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
     * 子节点
     */
    public void setChildrens(final List<RegionInfo> childrens) {
        this.childrens = childrens;
    }

    /**
     * Map<子节点名称，子节点对象>
     */
    @JsonIgnore
    public void setChildrenNameMap(final Map<String, RegionInfo> childrenNameMap) {
        this.childrenNameMap = childrenNameMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegionInfo)) return false;
        final RegionInfo other = (RegionInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$pId = this.getPId();
        final Object other$pId = other.getPId();
        if (this$pId == null ? other$pId != null : !this$pId.equals(other$pId)) return false;
        final Object this$gId = this.getGId();
        final Object other$gId = other.getGId();
        if (this$gId == null ? other$gId != null : !this$gId.equals(other$gId)) return false;
        final Object this$regionName = this.getRegionName();
        final Object other$regionName = other.getRegionName();
        if (this$regionName == null ? other$regionName != null : !this$regionName.equals(other$regionName)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$childrens = this.getChildrens();
        final Object other$childrens = other.getChildrens();
        if (this$childrens == null ? other$childrens != null : !this$childrens.equals(other$childrens)) return false;
        final Object this$childrenNameMap = this.getChildrenNameMap();
        final Object other$childrenNameMap = other.getChildrenNameMap();
        if (this$childrenNameMap == null ? other$childrenNameMap != null : !this$childrenNameMap.equals(other$childrenNameMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegionInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $pId = this.getPId();
        result = result * PRIME + ($pId == null ? 43 : $pId.hashCode());
        final Object $gId = this.getGId();
        result = result * PRIME + ($gId == null ? 43 : $gId.hashCode());
        final Object $regionName = this.getRegionName();
        result = result * PRIME + ($regionName == null ? 43 : $regionName.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $childrens = this.getChildrens();
        result = result * PRIME + ($childrens == null ? 43 : $childrens.hashCode());
        final Object $childrenNameMap = this.getChildrenNameMap();
        result = result * PRIME + ($childrenNameMap == null ? 43 : $childrenNameMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RegionInfo(id=" + this.getId() + ", regionCode=" + this.getRegionCode() + ", pId=" + this.getPId() + ", gId=" + this.getGId() + ", regionName=" + this.getRegionName() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", childrens=" + this.getChildrens() + ", childrenNameMap=" + this.getChildrenNameMap() + ")";
    }
}
