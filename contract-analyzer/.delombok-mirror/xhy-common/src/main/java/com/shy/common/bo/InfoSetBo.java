package com.shy.common.bo;

import java.util.Date;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2026年07月29日 11:53:00
 */
public class InfoSetBo {
    private Long id;
    private Integer shId;
    /**
     * 信息查询id
     */
    private Integer infoId;
    /**
     * 信息数据
     */
    private Map<String, String> infoResult;
    /**
     * 索引数据
     */
    private String idx;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String k1;
    private String k2;
    private String k3;
    private Boolean syncEs;

    public InfoSetBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 信息查询id
     */
    public Integer getInfoId() {
        return this.infoId;
    }

    /**
     * 信息数据
     */
    public Map<String, String> getInfoResult() {
        return this.infoResult;
    }

    /**
     * 索引数据
     */
    public String getIdx() {
        return this.idx;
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

    public String getK1() {
        return this.k1;
    }

    public String getK2() {
        return this.k2;
    }

    public String getK3() {
        return this.k3;
    }

    public Boolean getSyncEs() {
        return this.syncEs;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 信息查询id
     */
    public void setInfoId(final Integer infoId) {
        this.infoId = infoId;
    }

    /**
     * 信息数据
     */
    public void setInfoResult(final Map<String, String> infoResult) {
        this.infoResult = infoResult;
    }

    /**
     * 索引数据
     */
    public void setIdx(final String idx) {
        this.idx = idx;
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

    public void setK1(final String k1) {
        this.k1 = k1;
    }

    public void setK2(final String k2) {
        this.k2 = k2;
    }

    public void setK3(final String k3) {
        this.k3 = k3;
    }

    public void setSyncEs(final Boolean syncEs) {
        this.syncEs = syncEs;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InfoSetBo)) return false;
        final InfoSetBo other = (InfoSetBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$infoId = this.getInfoId();
        final Object other$infoId = other.getInfoId();
        if (this$infoId == null ? other$infoId != null : !this$infoId.equals(other$infoId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$syncEs = this.getSyncEs();
        final Object other$syncEs = other.getSyncEs();
        if (this$syncEs == null ? other$syncEs != null : !this$syncEs.equals(other$syncEs)) return false;
        final Object this$infoResult = this.getInfoResult();
        final Object other$infoResult = other.getInfoResult();
        if (this$infoResult == null ? other$infoResult != null : !this$infoResult.equals(other$infoResult)) return false;
        final Object this$idx = this.getIdx();
        final Object other$idx = other.getIdx();
        if (this$idx == null ? other$idx != null : !this$idx.equals(other$idx)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$k1 = this.getK1();
        final Object other$k1 = other.getK1();
        if (this$k1 == null ? other$k1 != null : !this$k1.equals(other$k1)) return false;
        final Object this$k2 = this.getK2();
        final Object other$k2 = other.getK2();
        if (this$k2 == null ? other$k2 != null : !this$k2.equals(other$k2)) return false;
        final Object this$k3 = this.getK3();
        final Object other$k3 = other.getK3();
        if (this$k3 == null ? other$k3 != null : !this$k3.equals(other$k3)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InfoSetBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $infoId = this.getInfoId();
        result = result * PRIME + ($infoId == null ? 43 : $infoId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $syncEs = this.getSyncEs();
        result = result * PRIME + ($syncEs == null ? 43 : $syncEs.hashCode());
        final Object $infoResult = this.getInfoResult();
        result = result * PRIME + ($infoResult == null ? 43 : $infoResult.hashCode());
        final Object $idx = this.getIdx();
        result = result * PRIME + ($idx == null ? 43 : $idx.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $k1 = this.getK1();
        result = result * PRIME + ($k1 == null ? 43 : $k1.hashCode());
        final Object $k2 = this.getK2();
        result = result * PRIME + ($k2 == null ? 43 : $k2.hashCode());
        final Object $k3 = this.getK3();
        result = result * PRIME + ($k3 == null ? 43 : $k3.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InfoSetBo(id=" + this.getId() + ", shId=" + this.getShId() + ", infoId=" + this.getInfoId() + ", infoResult=" + this.getInfoResult() + ", idx=" + this.getIdx() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", k1=" + this.getK1() + ", k2=" + this.getK2() + ", k3=" + this.getK3() + ", syncEs=" + this.getSyncEs() + ")";
    }
}
