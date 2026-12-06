package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_region_district`")
public class ZpRegionDistrict implements Serializable {
    /**
     * 县区ID
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 县区名称
     */
    @Column(name = "`name`")
    private String name;
    /**
     * 简称
     */
    @Column(name = "`addr_name`")
    private String addrName;
    /**
     * 所属省份ID
     */
    @Column(name = "`province_id`")
    private Integer provinceId;
    /**
     * 所属地市ID
     */
    @Column(name = "`city_id`")
    private Integer cityId;
    /**
     * 经度
     */
    @Column(name = "`lng`")
    private String lng;
    /**
     * 纬度
     */
    @Column(name = "`lat`")
    private String lat;
    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 修改时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 状态0正常1失效
     */
    @Column(name = "`status`")
    private Integer status;
    private static final long serialVersionUID = 1L;

    public ZpRegionDistrict() {
    }

    /**
     * 县区ID
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 县区名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 简称
     */
    public String getAddrName() {
        return this.addrName;
    }

    /**
     * 所属省份ID
     */
    public Integer getProvinceId() {
        return this.provinceId;
    }

    /**
     * 所属地市ID
     */
    public Integer getCityId() {
        return this.cityId;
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
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 状态0正常1失效
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 县区ID
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 县区名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 简称
     */
    public void setAddrName(final String addrName) {
        this.addrName = addrName;
    }

    /**
     * 所属省份ID
     */
    public void setProvinceId(final Integer provinceId) {
        this.provinceId = provinceId;
    }

    /**
     * 所属地市ID
     */
    public void setCityId(final Integer cityId) {
        this.cityId = cityId;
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
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 状态0正常1失效
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpRegionDistrict)) return false;
        final ZpRegionDistrict other = (ZpRegionDistrict) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$provinceId = this.getProvinceId();
        final Object other$provinceId = other.getProvinceId();
        if (this$provinceId == null ? other$provinceId != null : !this$provinceId.equals(other$provinceId)) return false;
        final Object this$cityId = this.getCityId();
        final Object other$cityId = other.getCityId();
        if (this$cityId == null ? other$cityId != null : !this$cityId.equals(other$cityId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$addrName = this.getAddrName();
        final Object other$addrName = other.getAddrName();
        if (this$addrName == null ? other$addrName != null : !this$addrName.equals(other$addrName)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpRegionDistrict;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $provinceId = this.getProvinceId();
        result = result * PRIME + ($provinceId == null ? 43 : $provinceId.hashCode());
        final Object $cityId = this.getCityId();
        result = result * PRIME + ($cityId == null ? 43 : $cityId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $addrName = this.getAddrName();
        result = result * PRIME + ($addrName == null ? 43 : $addrName.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpRegionDistrict(id=" + this.getId() + ", name=" + this.getName() + ", addrName=" + this.getAddrName() + ", provinceId=" + this.getProvinceId() + ", cityId=" + this.getCityId() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", status=" + this.getStatus() + ")";
    }
}
