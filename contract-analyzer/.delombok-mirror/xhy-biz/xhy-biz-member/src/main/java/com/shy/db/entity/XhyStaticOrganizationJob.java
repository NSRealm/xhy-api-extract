package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;

@Table(name = "`xhy_static_organization_job`")
public class XhyStaticOrganizationJob implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 组织id
     */
    @Column(name = "`org_name`")
    private String orgName;
    /**
     * 职务id
     */
    @Column(name = "`job_name`")
    private String jobName;
    /**
     * 顺序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    private static final long serialVersionUID = 1L;

    public XhyStaticOrganizationJob() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 组织id
     */
    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 职务id
     */
    public String getJobName() {
        return this.jobName;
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
     * 组织id
     */
    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 职务id
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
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
        if (!(o instanceof XhyStaticOrganizationJob)) return false;
        final XhyStaticOrganizationJob other = (XhyStaticOrganizationJob) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$orgName = this.getOrgName();
        final Object other$orgName = other.getOrgName();
        if (this$orgName == null ? other$orgName != null : !this$orgName.equals(other$orgName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStaticOrganizationJob;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $orgName = this.getOrgName();
        result = result * PRIME + ($orgName == null ? 43 : $orgName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStaticOrganizationJob(id=" + this.getId() + ", orgName=" + this.getOrgName() + ", jobName=" + this.getJobName() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
