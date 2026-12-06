package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_user_visit`")
public class TkUserVisit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can't be null!")
    private Integer shId;

    /**
     * 用户uid
     */
    @Column(name = "`member_id`")
    @NotNull(message = "memberId can't be null!")
    private Long memberId;

    @Column(name = "`visit_status`")
    private Integer visitStatus;

    /**
     * 拜访日期
     */
    @Column(name = "`visit_time`")
    @NotNull(message = "visitTime can't be null!")
    private Date visitTime;

    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`create_user`")
    private String createUser;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`update_user`")
    private String updateUser;

    /**
     * 会员姓名
     */
    @Column(name = "`username`")
    private String username;

    /**
     * 商会职务
     */
    @Column(name = "`job_name`")
    private String jobName;

    /**
     * 公司名称
     */
    @Column(name = "`company_name`")
    private String companyName;

    /**
     * 公司职务
     */
    @Column(name = "`company_job`")
    private String companyJob;

    @Column(name = "`note`")
    private String note;

    @Transient
    private XhyFormAnswer answers;

    private static final long serialVersionUID = 1L;

    public XhyFormAnswer getAnswers() {
        return answers;
    }

    public void setAnswers(XhyFormAnswer answers) {
        this.answers = answers;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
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

    /**
     * @return visit_status
     */
    public Integer getVisitStatus() {
        return visitStatus;
    }

    /**
     * @param visitStatus
     */
    public void setVisitStatus(Integer visitStatus) {
        this.visitStatus = visitStatus;
    }

    /**
     * 获取拜访日期
     *
     * @return visit_time - 拜访日期
     */
    public Date getVisitTime() {
        return visitTime;
    }

    /**
     * 设置拜访日期
     *
     * @param visitTime 拜访日期
     */
    public void setVisitTime(Date visitTime) {
        this.visitTime = visitTime;
    }

    /**
     * 获取1-删除，0-不删除
     *
     * @return deleted - 1-删除，0-不删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置1-删除，0-不删除
     *
     * @param deleted 1-删除，0-不删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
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
     * @return create_user
     */
    public String getCreateUser() {
        return createUser;
    }

    /**
     * @param createUser
     */
    public void setCreateUser(String createUser) {
        this.createUser = createUser;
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

    /**
     * @return update_user
     */
    public String getUpdateUser() {
        return updateUser;
    }

    /**
     * @param updateUser
     */
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * 获取会员姓名
     *
     * @return username - 会员姓名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置会员姓名
     *
     * @param username 会员姓名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取商会职务
     *
     * @return job_name - 商会职务
     */
    public String getJobName() {
        return jobName;
    }

    /**
     * 设置商会职务
     *
     * @param jobName 商会职务
     */
    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    /**
     * 获取公司名称
     *
     * @return company_name - 公司名称
     */
    public String getCompanyName() {
        return companyName;
    }

    /**
     * 设置公司名称
     *
     * @param companyName 公司名称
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", memberId=").append(memberId);
        sb.append(", visitStatus=").append(visitStatus);
        sb.append(", visitTime=").append(visitTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
        sb.append(", username=").append(username);
        sb.append(", jobName=").append(jobName);
        sb.append(", companyName=").append(companyName);
        sb.append(", companyJob=").append(companyJob);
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
        TkUserVisit other = (TkUserVisit) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getMemberId() == null ? other.getMemberId() == null : this.getMemberId().equals(other.getMemberId()))
                && (this.getVisitStatus() == null ? other.getVisitStatus() == null : this.getVisitStatus().equals(other.getVisitStatus()))
                && (this.getVisitTime() == null ? other.getVisitTime() == null : this.getVisitTime().equals(other.getVisitTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()))
                && (this.getUsername() == null ? other.getUsername() == null : this.getUsername().equals(other.getUsername()))
                && (this.getJobName() == null ? other.getJobName() == null : this.getJobName().equals(other.getJobName()))
                && (this.getCompanyName() == null ? other.getCompanyName() == null : this.getCompanyName().equals(other.getCompanyName()))
                && (this.getCompanyJob() == null ? other.getCompanyJob() == null : this.getCompanyJob().equals(other.getCompanyJob()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getMemberId() == null) ? 0 : getMemberId().hashCode());
        result = prime * result + ((getVisitStatus() == null) ? 0 : getVisitStatus().hashCode());
        result = prime * result + ((getVisitTime() == null) ? 0 : getVisitTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        result = prime * result + ((getUsername() == null) ? 0 : getUsername().hashCode());
        result = prime * result + ((getJobName() == null) ? 0 : getJobName().hashCode());
        result = prime * result + ((getCompanyName() == null) ? 0 : getCompanyName().hashCode());
        result = prime * result + ((getCompanyJob() == null) ? 0 : getCompanyJob().hashCode());
        return result;
    }
}