package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_statistics_report_temporary`")
public class ZpStatisticsReportTemporary implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 每天的累加值
     */
    @Column(name = "`count`")
    private Integer count;
    /**
     * 统计的类型 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private Integer total;
    @Transient
    private String date;

    public ZpStatisticsReportTemporary() {
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 每天的累加值
     */
    public Integer getCount() {
        return this.count;
    }

    /**
     * 统计的类型 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     */
    public Integer getType() {
        return this.type;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getTotal() {
        return this.total;
    }

    public String getDate() {
        return this.date;
    }

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 每天的累加值
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    /**
     * 统计的类型 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setDate(final String date) {
        this.date = date;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpStatisticsReportTemporary)) return false;
        final ZpStatisticsReportTemporary other = (ZpStatisticsReportTemporary) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$date = this.getDate();
        final Object other$date = other.getDate();
        if (this$date == null ? other$date != null : !this$date.equals(other$date)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpStatisticsReportTemporary;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $date = this.getDate();
        result = result * PRIME + ($date == null ? 43 : $date.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpStatisticsReportTemporary(id=" + this.getId() + ", shId=" + this.getShId() + ", count=" + this.getCount() + ", type=" + this.getType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", total=" + this.getTotal() + ", date=" + this.getDate() + ")";
    }
}
