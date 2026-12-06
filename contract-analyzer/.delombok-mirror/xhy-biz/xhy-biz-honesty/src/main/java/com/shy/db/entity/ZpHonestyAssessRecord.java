package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_honesty_assess_record`")
public class ZpHonestyAssessRecord implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 参评人数
     */
    @Column(name = "`partake_num`")
    private Integer partakeNum;
    /**
     * 未评人数
     */
    @Column(name = "`no_assess_num`")
    private Integer noAssessNum;

    @Column(name = "`create_time`")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 是否评审结束
     */
    @Column(name = "`finished`")
    private Boolean finished;

    private static final long serialVersionUID = 1L;

    public Integer getNoAssessNum() {
        return noAssessNum;
    }

    public void setNoAssessNum(Integer noAssessNum) {
        this.noAssessNum = noAssessNum;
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

    /**
     * 获取参评人数
     *
     * @return partake_num - 参评人数
     */
    public Integer getPartakeNum() {
        return partakeNum;
    }

    /**
     * 设置参评人数
     *
     * @param partakeNum 参评人数
     */
    public void setPartakeNum(Integer partakeNum) {
        this.partakeNum = partakeNum;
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

    /**
     * 获取是否评审结束
     *
     * @return finished - 是否评审结束
     */
    public Boolean getFinished() {
        return finished;
    }

    /**
     * 设置是否评审结束
     *
     * @param finished 是否评审结束
     */
    public void setFinished(Boolean finished) {
        this.finished = finished;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", partakeNum=").append(partakeNum);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", finished=").append(finished);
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
        ZpHonestyAssessRecord other = (ZpHonestyAssessRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getPartakeNum() == null ? other.getPartakeNum() == null : this.getPartakeNum().equals(other.getPartakeNum()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getFinished() == null ? other.getFinished() == null : this.getFinished().equals(other.getFinished()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getPartakeNum() == null) ? 0 : getPartakeNum().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getFinished() == null) ? 0 : getFinished().hashCode());
        return result;
    }
}