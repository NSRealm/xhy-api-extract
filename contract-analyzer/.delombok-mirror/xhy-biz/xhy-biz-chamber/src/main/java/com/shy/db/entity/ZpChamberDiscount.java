package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.bo.JobItemSetting;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.CommonUtil;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Table(name = "`zp_chamber_discount`")
public class ZpChamberDiscount implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 协会ID
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 优惠类型：1 活动折扣
     */
    @Column(name = "`type`")
    private Short type;
    /**
     * 折扣配置信息，json格式
     */
    @Column(name = "`config`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(JobItemSetting.class)
    private List<JobItemSetting> config;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private JSONObject couponConfig;
    private static final long serialVersionUID = 1L;

    public BigDecimal getDiscount(Integer jobId) {
        if (config == null) {
            return BigDecimal.TEN;
        }
        JobItemSetting jobItemSetting = config.stream().filter(e -> Objects.equals(jobId, e.getId())).findFirst().orElse(null);
        if (jobItemSetting == null) {
            return BigDecimal.TEN;
        }
        // 历史数据里可能存了空折扣，统一按 10 折（不打折）兜底，避免算价时 NPE
        return jobItemSetting.getDiscount() == null ? BigDecimal.TEN : jobItemSetting.getDiscount();
    }

    public ZpChamberDiscount() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 协会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 优惠类型：1 活动折扣
     */
    public Short getType() {
        return this.type;
    }

    /**
     * 折扣配置信息，json格式
     */
    public List<JobItemSetting> getConfig() {
        return this.config;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public JSONObject getCouponConfig() {
        return this.couponConfig;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 协会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 优惠类型：1 活动折扣
     */
    public void setType(final Short type) {
        this.type = type;
    }

    /**
     * 折扣配置信息，json格式
     */
    public void setConfig(final List<JobItemSetting> config) {
        this.config = config;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCouponConfig(final JSONObject couponConfig) {
        this.couponConfig = couponConfig;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpChamberDiscount)) return false;
        final ZpChamberDiscount other = (ZpChamberDiscount) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$config = this.getConfig();
        final Object other$config = other.getConfig();
        if (this$config == null ? other$config != null : !this$config.equals(other$config)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$couponConfig = this.getCouponConfig();
        final Object other$couponConfig = other.getCouponConfig();
        if (this$couponConfig == null ? other$couponConfig != null : !this$couponConfig.equals(other$couponConfig)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpChamberDiscount;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $config = this.getConfig();
        result = result * PRIME + ($config == null ? 43 : $config.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $couponConfig = this.getCouponConfig();
        result = result * PRIME + ($couponConfig == null ? 43 : $couponConfig.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpChamberDiscount(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", config=" + this.getConfig() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", couponConfig=" + this.getCouponConfig() + ")";
    }
}
