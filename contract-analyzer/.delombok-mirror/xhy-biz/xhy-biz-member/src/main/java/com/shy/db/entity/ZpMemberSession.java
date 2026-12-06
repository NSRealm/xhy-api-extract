package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_member_session`")
public class ZpMemberSession implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 关联user表id
     */
    @Column(name = "`member_id`")
    private Long memberId;

    /**
     * 会员名
     */
    @Column(name = "`username`")
    private String username;

    /**
     * 手机号
     */
    @Column(name = "`mobile`")
    private String mobile;

    /**
     * 公司名
     */
    @Column(name = "`company_name`")
    private String companyName;

    /**
     * 公司职务
     */
    @Column(name = "`company_job`")
    private String companyJob;

    /**
     * 这一届的商会职务
     */
    @Column(name = "`job_name`")
    private String jobName;

    /**
     * 这一届的商会职务
     */
    @Column(name = "`job_sort`")
    private Integer jobSort;

    /**
     * 第几届
     */
    @Column(name = "`session_num`")
    private Integer sessionNum;

    /**
     * 会员类型 2-单位会员，1-个人会员
     */
    @Column(name = "member_type")
    private Integer memberType;

    /**
     * 这一届入会的起始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;

    /**
     * 这一届的退会时间
     */
    @Column(name = "`end_time`")
    private Date endTime;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "note")
    private String note;

    @Column(name = "deleted")
    private Integer deleted;

    //该历届会员是否因为退会而成的历届会员
    @Transient
    private Integer isDepart;

    @Transient
    private Long companyId;

    private static final long serialVersionUID = 1L;

    public Integer getDepart() {
        return isDepart;
    }

    public void setDepart(Integer depart) {
        isDepart = depart;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public Integer getJobSort() {
        return jobSort;
    }

    public void setJobSort(Integer jobSort) {
        this.jobSort = jobSort;
    }

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取手机号
     *
     * @return mobile - 手机号
     */
    public String getMobile() {
        return mobile;
    }

    /**
     * 设置手机号
     *
     * @param mobile 手机号
     */
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    /**
     * 获取公司名
     *
     * @return company_name - 公司名
     */
    public String getCompanyName() {
        return companyName;
    }

    /**
     * 设置公司名
     *
     * @param companyName 公司名
     */
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    /**
     * 获取公司职务
     *
     * @return company_job - 公司职务
     */
    public String getCompanyJob() {
        return companyJob;
    }

    /**
     * 设置公司职务
     *
     * @param companyJob 公司职务
     */
    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 获取这一届的商会职务
     *
     * @return job_name - 这一届的商会职务
     */
    public String getJobName() {
        return jobName;
    }

    /**
     * 设置这一届的商会职务
     *
     * @param jobName 这一届的商会职务
     */
    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    /**
     * 获取第几届
     *
     * @return session_num - 第几届
     */
    public Integer getSessionNum() {
        return sessionNum;
    }

    /**
     * 设置第几届
     *
     * @param sessionNum 第几届
     */
    public void setSessionNum(Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    public Integer getMemberType() {
        return memberType;
    }

    public void setMemberType(Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 获取这一届入会的起始时间
     *
     * @return start_time - 这一届入会的起始时间
     */
    public Date getStartTime() {
        return startTime;
    }

    /**
     * 设置这一届入会的起始时间
     *
     * @param startTime 这一届入会的起始时间
     */
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 获取这一届的退会时间
     *
     * @return end_time - 这一届的退会时间
     */
    public Date getEndTime() {
        return endTime;
    }

    /**
     * 设置这一届的退会时间
     *
     * @param endTime 这一届的退会时间
     */
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }



    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", mobile=").append(mobile);
        sb.append(", companyName=").append(companyName);
        sb.append(", companyJob=").append(companyJob);
        sb.append(", jobName=").append(jobName);
        sb.append(", sessionNum=").append(sessionNum);
        sb.append(", startTime=").append(startTime);
        sb.append(", endTime=").append(endTime);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", note=").append(note);
        sb.append(", deleted=").append(deleted);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpMemberSession other = (ZpMemberSession) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getMobile() == null ? other.getMobile() == null : this.getMobile().equals(other.getMobile()))
                && (this.getCompanyName() == null ? other.getCompanyName() == null : this.getCompanyName().equals(other.getCompanyName()))
                && (this.getCompanyJob() == null ? other.getCompanyJob() == null : this.getCompanyJob().equals(other.getCompanyJob()))
                && (this.getJobName() == null ? other.getJobName() == null : this.getJobName().equals(other.getJobName()))
                && (this.getSessionNum() == null ? other.getSessionNum() == null : this.getSessionNum().equals(other.getSessionNum()))
                && (this.getStartTime() == null ? other.getStartTime() == null : this.getStartTime().equals(other.getStartTime()))
                && (this.getEndTime() == null ? other.getEndTime() == null : this.getEndTime().equals(other.getEndTime()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getNote() == null ? other.getNote() == null : this.getNote().equals(other.getNote()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getMobile() == null) ? 0 : getMobile().hashCode());
        result = prime * result + ((getCompanyName() == null) ? 0 : getCompanyName().hashCode());
        result = prime * result + ((getCompanyJob() == null) ? 0 : getCompanyJob().hashCode());
        result = prime * result + ((getJobName() == null) ? 0 : getJobName().hashCode());
        result = prime * result + ((getSessionNum() == null) ? 0 : getSessionNum().hashCode());
        result = prime * result + ((getStartTime() == null) ? 0 : getStartTime().hashCode());
        result = prime * result + ((getEndTime() == null) ? 0 : getEndTime().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getNote() == null) ? 0 : getNote().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}
