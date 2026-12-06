package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;

@Table(name = "`xhy_static_organization`")
public class XhyStaticOrganization implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 组织名称
     */
    @Column(name = "`org_name`")
    private String orgName;
    /**
     * 组织名称
     */
    @Column(name = "`desc`")
    private String desc;
    @Column(name = "`job_type`")
    private Integer jobType;
    /**
     * 顺序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    private static final long serialVersionUID = 1L;

    public XhyStaticOrganization() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 组织名称
     */
    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 组织名称
     */
    public String getDesc() {
        return this.desc;
    }

    public Integer getJobType() {
        return this.jobType;
    }

    /**
     * 顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 组织名称
     */
    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 组织名称
     */
    public void setDesc(final String desc) {
        this.desc = desc;
    }

    public void setJobType(final Integer jobType) {
        this.jobType = jobType;
    }

    /**
     * 顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStaticOrganization)) return false;
        final XhyStaticOrganization other = (XhyStaticOrganization) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$jobType = this.getJobType();
        final Object other$jobType = other.getJobType();
        if (this$jobType == null ? other$jobType != null : !this$jobType.equals(other$jobType)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$orgName = this.getOrgName();
        final Object other$orgName = other.getOrgName();
        if (this$orgName == null ? other$orgName != null : !this$orgName.equals(other$orgName)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStaticOrganization;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $jobType = this.getJobType();
        result = result * PRIME + ($jobType == null ? 43 : $jobType.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $orgName = this.getOrgName();
        result = result * PRIME + ($orgName == null ? 43 : $orgName.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStaticOrganization(id=" + this.getId() + ", orgName=" + this.getOrgName() + ", desc=" + this.getDesc() + ", jobType=" + this.getJobType() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
