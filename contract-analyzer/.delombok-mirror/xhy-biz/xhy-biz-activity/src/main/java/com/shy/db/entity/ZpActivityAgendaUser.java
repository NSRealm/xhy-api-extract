package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_agenda_user`")
public class ZpActivityAgendaUser implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 活动id
     */
    @Column(name = "`activity_id`")
    private Integer activityId;

    /**
     * 活动议程项id
     */
    @Column(name = "`agenda_id`")
    private Long agendaId;

    /**
     * 活动人员id
     */
    @Column(name = "`act_user_id`")
    private Long actUserId;

    @Column(name = "`result`")
    private String result;

    @Column(name = "`prize`")
    private String prize;

    /**
     * 赛事排名
     */
    @Column(name = "`rank_num`")
    private Integer rankNum;

    /**
     * 三方赛事比赛结果的额外字段信息
     */
    @Column(name = "`extra_result_fields`")
    @ColumnType(typeHandler = JsonArrayTypeHandler.class)
    private JSONArray extraResultFields;

    @Column(name = "`mc_id`")
    private Long mcId;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getPrize() {
        return prize;
    }

    public void setPrize(String prize) {
        this.prize = prize;
    }

    public Integer getRankNum() {
        return rankNum;
    }

    public void setRankNum(Integer rankNum) {
        this.rankNum = rankNum;
    }

    public JSONArray getExtraResultFields() {
        return extraResultFields;
    }

    public void setExtraResultFields(JSONArray extraResultFields) {
        this.extraResultFields = extraResultFields;
    }

    public Long getMcId() {
        return mcId;
    }

    public void setMcId(Long mcId) {
        this.mcId = mcId;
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

    /**
     * 获取活动id
     *
     * @return activity_id - 活动id
     */
    public Integer getActivityId() {
        return activityId;
    }

    /**
     * 设置活动id
     *
     * @param activityId 活动id
     */
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 获取活动议程项id
     *
     * @return agenda_id - 活动议程项id
     */
    public Long getAgendaId() {
        return agendaId;
    }

    /**
     * 设置活动议程项id
     *
     * @param agendaId 活动议程项id
     */
    public void setAgendaId(Long agendaId) {
        this.agendaId = agendaId;
    }

    /**
     * 获取活动人员id
     *
     * @return act_user_id - 活动人员id
     */
    public Long getActUserId() {
        return actUserId;
    }

    /**
     * 设置活动人员id
     *
     * @param actUserId 活动人员id
     */
    public void setActUserId(Long actUserId) {
        this.actUserId = actUserId;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", activityId=").append(activityId);
        sb.append(", agendaId=").append(agendaId);
        sb.append(", actUserId=").append(actUserId);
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
        ZpActivityAgendaUser other = (ZpActivityAgendaUser) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getActivityId() == null ? other.getActivityId() == null : this.getActivityId().equals(other.getActivityId()))
                && (this.getAgendaId() == null ? other.getAgendaId() == null : this.getAgendaId().equals(other.getAgendaId()))
                && (this.getActUserId() == null ? other.getActUserId() == null : this.getActUserId().equals(other.getActUserId()))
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
        result = prime * result + ((getActivityId() == null) ? 0 : getActivityId().hashCode());
        result = prime * result + ((getAgendaId() == null) ? 0 : getAgendaId().hashCode());
        result = prime * result + ((getActUserId() == null) ? 0 : getActUserId().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}