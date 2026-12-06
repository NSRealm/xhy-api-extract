package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;

@Table(name = "`xhy_static_job`")
public class XhyStaticJob implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`branch_type`")
    private Integer branchType;
    @Column(name = "`type`")
    private Integer type;
    /**
     * 职务名称
     */
    @Column(name = "`job_name`")
    private String jobName;
    @Column(name = "`desc`")
    private String desc;
    /**
     * 顺序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 1表示能申请
     */
    @Column(name = "`can_apply`")
    private Integer canApply;
    /**
     * 1表示能申请
     */
    @Column(name = "`role_code`")
    private Integer roleCode;
    private static final long serialVersionUID = 1L;

    public XhyStaticJob() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getBranchType() {
        return this.branchType;
    }

    public Integer getType() {
        return this.type;
    }

    /**
     * 职务名称
     */
    public String getJobName() {
        return this.jobName;
    }

    public String getDesc() {
        return this.desc;
    }

    /**
     * 顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 1表示能申请
     */
    public Integer getCanApply() {
        return this.canApply;
    }

    /**
     * 1表示能申请
     */
    public Integer getRoleCode() {
        return this.roleCode;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 职务名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setDesc(final String desc) {
        this.desc = desc;
    }

    /**
     * 顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 1表示能申请
     */
    public void setCanApply(final Integer canApply) {
        this.canApply = canApply;
    }

    /**
     * 1表示能申请
     */
    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStaticJob)) return false;
        final XhyStaticJob other = (XhyStaticJob) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$canApply = this.getCanApply();
        final Object other$canApply = other.getCanApply();
        if (this$canApply == null ? other$canApply != null : !this$canApply.equals(other$canApply)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStaticJob;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $canApply = this.getCanApply();
        result = result * PRIME + ($canApply == null ? 43 : $canApply.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStaticJob(id=" + this.getId() + ", branchType=" + this.getBranchType() + ", type=" + this.getType() + ", jobName=" + this.getJobName() + ", desc=" + this.getDesc() + ", sortOrder=" + this.getSortOrder() + ", canApply=" + this.getCanApply() + ", roleCode=" + this.getRoleCode() + ")";
    }
}
