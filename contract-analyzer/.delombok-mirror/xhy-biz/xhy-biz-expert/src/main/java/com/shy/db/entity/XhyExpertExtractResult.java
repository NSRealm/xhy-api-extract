package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_expert_extract_result`")
public class XhyExpertExtractResult implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 专家ID
     */
    @Column(name = "`expert_id`")
    private Long expertId;

    /**
     * 抽签事项ID
     */
    @Column(name = "`extract_id`")
    private Integer extractId;

    /**
     * 专家通过状态：0 待通过 -1 拒绝 1 已通过
     */
    @Column(name = "`status`")
    private Integer status;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    @Column(name = "`draw_code`")
    private Integer drawCode;

    @Column(name = "`avoid_reason`")
    private String avoidReason;

    @Column(name = "`formal_type`")
    private Integer formalType;

    @Column(name = "`draw_party`")
    private String drawParty;

    private static final long serialVersionUID = 1L;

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

    /**
     * 获取专家ID
     *
     * @return expert_id - 专家ID
     */
    public Long getExpertId() {
        return expertId;
    }

    /**
     * 设置专家ID
     *
     * @param expertId 专家ID
     */
    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    /**
     * 获取抽签事项ID
     *
     * @return extract_id - 抽签事项ID
     */
    public Integer getExtractId() {
        return extractId;
    }

    /**
     * 设置抽签事项ID
     *
     * @param extractId 抽签事项ID
     */
    public void setExtractId(Integer extractId) {
        this.extractId = extractId;
    }

    /**
     * 获取专家通过状态：0 待通过 -1 拒绝 1 已通过
     *
     * @return status - 专家通过状态：0 待通过 -1 拒绝 1 已通过
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置专家通过状态：0 待通过 -1 拒绝 1 已通过
     *
     * @param status 专家通过状态：0 待通过 -1 拒绝 1 已通过
     */
    public void setStatus(Integer status) {
        this.status = status;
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
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Integer getDrawCode() {
        return drawCode;
    }

    public void setDrawCode(Integer drawCode) {
        this.drawCode = drawCode;
    }

    public String getAvoidReason() {
        return avoidReason;
    }

    public void setAvoidReason(String avoidReason) {
        this.avoidReason = avoidReason;
    }

    public Integer getFormalType() {
        return formalType;
    }

    public void setFormalType(Integer formalType) {
        this.formalType = formalType;
    }

    public String getDrawParty() {
        return drawParty;
    }

    public void setDrawParty(String drawParty) {
        this.drawParty = drawParty;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", expertId=").append(expertId);
        sb.append(", extractId=").append(extractId);
        sb.append(", status=").append(status);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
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
        XhyExpertExtractResult other = (XhyExpertExtractResult) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getExpertId() == null ? other.getExpertId() == null : this.getExpertId().equals(other.getExpertId()))
            && (this.getExtractId() == null ? other.getExtractId() == null : this.getExtractId().equals(other.getExtractId()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getExpertId() == null) ? 0 : getExpertId().hashCode());
        result = prime * result + ((getExtractId() == null) ? 0 : getExtractId().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}