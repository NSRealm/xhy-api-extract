package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_sh_flow_statis`")
public class ZpShFlowStatis implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 已使用流量 单位：Byte
     */
    @Column(name = "`used_flow`")
    private Long usedFlow;
    /**
     * 统计时间(每天一统计),格式：yyyy-MM-dd
     */
    @Column(name = "`statis_time`")
    private String statisTime;
    /**
     * 域名
     */
    @Column(name = "`domain`")
    private String domain;
    /**
     * 类型 0网页小文件 1音视频点播
     */
    @Column(name = "`cdnType`")
    private Integer cdntype;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final Long serialVersionUID = 1L;

    public ZpShFlowStatis() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 已使用流量 单位：Byte
     */
    public Long getUsedFlow() {
        return this.usedFlow;
    }

    /**
     * 统计时间(每天一统计),格式：yyyy-MM-dd
     */
    public String getStatisTime() {
        return this.statisTime;
    }

    /**
     * 域名
     */
    public String getDomain() {
        return this.domain;
    }

    /**
     * 类型 0网页小文件 1音视频点播
     */
    public Integer getCdntype() {
        return this.cdntype;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 已使用流量 单位：Byte
     */
    public void setUsedFlow(final Long usedFlow) {
        this.usedFlow = usedFlow;
    }

    /**
     * 统计时间(每天一统计),格式：yyyy-MM-dd
     */
    public void setStatisTime(final String statisTime) {
        this.statisTime = statisTime;
    }

    /**
     * 域名
     */
    public void setDomain(final String domain) {
        this.domain = domain;
    }

    /**
     * 类型 0网页小文件 1音视频点播
     */
    public void setCdntype(final Integer cdntype) {
        this.cdntype = cdntype;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpShFlowStatis)) return false;
        final ZpShFlowStatis other = (ZpShFlowStatis) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$usedFlow = this.getUsedFlow();
        final Object other$usedFlow = other.getUsedFlow();
        if (this$usedFlow == null ? other$usedFlow != null : !this$usedFlow.equals(other$usedFlow)) return false;
        final Object this$cdntype = this.getCdntype();
        final Object other$cdntype = other.getCdntype();
        if (this$cdntype == null ? other$cdntype != null : !this$cdntype.equals(other$cdntype)) return false;
        final Object this$statisTime = this.getStatisTime();
        final Object other$statisTime = other.getStatisTime();
        if (this$statisTime == null ? other$statisTime != null : !this$statisTime.equals(other$statisTime)) return false;
        final Object this$domain = this.getDomain();
        final Object other$domain = other.getDomain();
        if (this$domain == null ? other$domain != null : !this$domain.equals(other$domain)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpShFlowStatis;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $usedFlow = this.getUsedFlow();
        result = result * PRIME + ($usedFlow == null ? 43 : $usedFlow.hashCode());
        final Object $cdntype = this.getCdntype();
        result = result * PRIME + ($cdntype == null ? 43 : $cdntype.hashCode());
        final Object $statisTime = this.getStatisTime();
        result = result * PRIME + ($statisTime == null ? 43 : $statisTime.hashCode());
        final Object $domain = this.getDomain();
        result = result * PRIME + ($domain == null ? 43 : $domain.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpShFlowStatis(id=" + this.getId() + ", shId=" + this.getShId() + ", usedFlow=" + this.getUsedFlow() + ", statisTime=" + this.getStatisTime() + ", domain=" + this.getDomain() + ", cdntype=" + this.getCdntype() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
