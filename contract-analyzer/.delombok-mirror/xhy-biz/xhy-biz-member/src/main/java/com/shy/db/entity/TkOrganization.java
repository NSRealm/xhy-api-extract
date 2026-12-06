package com.shy.db.entity;

import com.shy.common.itfc.HasSort;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_organization`")
public class TkOrganization implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 1会员 2任职
     */
    @Column(name = "`job_type`")
    private Integer jobType;
    /**
     * 组织名称
     */
    @Column(name = "`org_name`")
    private String orgName;
    /**
     * 组织描述
     */
    @Column(name = "`desc`")
    private String desc;
    /**
     * 顺序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private List<Integer> jobIds;
    /**
     * 组织架构人数
     */
    @Transient
    private Integer count;
    private static final long serialVersionUID = 1L;

    public TkOrganization() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 1会员 2任职
     */
    public Integer getJobType() {
        return this.jobType;
    }

    /**
     * 组织名称
     */
    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 组织描述
     */
    public String getDesc() {
        return this.desc;
    }

    /**
     * 顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public List<Integer> getJobIds() {
        return this.jobIds;
    }

    /**
     * 组织架构人数
     */
    public Integer getCount() {
        return this.count;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 1会员 2任职
     */
    public void setJobType(final Integer jobType) {
        this.jobType = jobType;
    }

    /**
     * 组织名称
     */
    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 组织描述
     */
    public void setDesc(final String desc) {
        this.desc = desc;
    }

    /**
     * 顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setJobIds(final List<Integer> jobIds) {
        this.jobIds = jobIds;
    }

    /**
     * 组织架构人数
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkOrganization)) return false;
        final TkOrganization other = (TkOrganization) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$jobType = this.getJobType();
        final Object other$jobType = other.getJobType();
        if (this$jobType == null ? other$jobType != null : !this$jobType.equals(other$jobType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$orgName = this.getOrgName();
        final Object other$orgName = other.getOrgName();
        if (this$orgName == null ? other$orgName != null : !this$orgName.equals(other$orgName)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobIds = this.getJobIds();
        final Object other$jobIds = other.getJobIds();
        if (this$jobIds == null ? other$jobIds != null : !this$jobIds.equals(other$jobIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkOrganization;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $jobType = this.getJobType();
        result = result * PRIME + ($jobType == null ? 43 : $jobType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $orgName = this.getOrgName();
        result = result * PRIME + ($orgName == null ? 43 : $orgName.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobIds = this.getJobIds();
        result = result * PRIME + ($jobIds == null ? 43 : $jobIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkOrganization(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", jobType=" + this.getJobType() + ", orgName=" + this.getOrgName() + ", desc=" + this.getDesc() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", jobIds=" + this.getJobIds() + ", count=" + this.getCount() + ")";
    }
}
