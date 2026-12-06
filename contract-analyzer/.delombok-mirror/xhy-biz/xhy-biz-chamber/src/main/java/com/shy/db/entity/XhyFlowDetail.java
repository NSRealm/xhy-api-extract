package com.shy.db.entity;

import com.shy.common.util.COSClientUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_flow_detail`")
public class XhyFlowDetail implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`url`")
    private String url;
    @Column(name = "`used_flow`")
    private Long usedFlow;
    @Column(name = "`stat_time`")
    private Date statTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;
    public static final Float GB = 1024 * 1024 * 1024.0F;
    public static final Float MB = 1024 * 1024.0F;
    public static final Float KB = 1024.0F;

    @Transient
    public String getUsedFlowShow() {
        return COSClientUtils.getFileSizeShow(usedFlow);
    }

    public XhyFlowDetail() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getUrl() {
        return this.url;
    }

    public Long getUsedFlow() {
        return this.usedFlow;
    }

    public Date getStatTime() {
        return this.statTime;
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

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setUsedFlow(final Long usedFlow) {
        this.usedFlow = usedFlow;
    }

    public void setStatTime(final Date statTime) {
        this.statTime = statTime;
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
        if (!(o instanceof XhyFlowDetail)) return false;
        final XhyFlowDetail other = (XhyFlowDetail) o;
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
        final Object this$url = this.getUrl();
        final Object other$url = other.getUrl();
        if (this$url == null ? other$url != null : !this$url.equals(other$url)) return false;
        final Object this$statTime = this.getStatTime();
        final Object other$statTime = other.getStatTime();
        if (this$statTime == null ? other$statTime != null : !this$statTime.equals(other$statTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFlowDetail;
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
        final Object $url = this.getUrl();
        result = result * PRIME + ($url == null ? 43 : $url.hashCode());
        final Object $statTime = this.getStatTime();
        result = result * PRIME + ($statTime == null ? 43 : $statTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFlowDetail(id=" + this.getId() + ", shId=" + this.getShId() + ", url=" + this.getUrl() + ", usedFlow=" + this.getUsedFlow() + ", statTime=" + this.getStatTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
