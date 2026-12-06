package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_stat_member_fee`")
public class ZpStatMemberFee implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`job_id`")
    private Integer jobId;
    /**
     * 职务名称
     */
    @Column(name = "`job_name`")
    private String jobName;
    /**
     * 人数
     */
    @Column(name = "`member_num`")
    private Integer memberNum;
    /**
     * 统计年份
     */
    @Column(name = "`stat_year`")
    private Integer statYear;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public ZpStatMemberFee() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    /**
     * 职务名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 人数
     */
    public Integer getMemberNum() {
        return this.memberNum;
    }

    /**
     * 统计年份
     */
    public Integer getStatYear() {
        return this.statYear;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    /**
     * 职务名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 人数
     */
    public void setMemberNum(final Integer memberNum) {
        this.memberNum = memberNum;
    }

    /**
     * 统计年份
     */
    public void setStatYear(final Integer statYear) {
        this.statYear = statYear;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpStatMemberFee)) return false;
        final ZpStatMemberFee other = (ZpStatMemberFee) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberNum = this.getMemberNum();
        final Object other$memberNum = other.getMemberNum();
        if (this$memberNum == null ? other$memberNum != null : !this$memberNum.equals(other$memberNum)) return false;
        final Object this$statYear = this.getStatYear();
        final Object other$statYear = other.getStatYear();
        if (this$statYear == null ? other$statYear != null : !this$statYear.equals(other$statYear)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpStatMemberFee;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberNum = this.getMemberNum();
        result = result * PRIME + ($memberNum == null ? 43 : $memberNum.hashCode());
        final Object $statYear = this.getStatYear();
        result = result * PRIME + ($statYear == null ? 43 : $statYear.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpStatMemberFee(id=" + this.getId() + ", shId=" + this.getShId() + ", jobId=" + this.getJobId() + ", jobName=" + this.getJobName() + ", memberNum=" + this.getMemberNum() + ", statYear=" + this.getStatYear() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
