package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "zp_activity_organizers_config")
public class ZpActivityOrganizersConfig implements Serializable {

    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "sh_id")
    private Integer shId;

    @Column(name = "activity_id")
    private Integer activityId;

    @Column(name = "organizers_name")
    private String organizersName;

    @Column(name = "answer")
    private String answer;

    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 字段类型 1 单位展示字段 2 赛事活动字段
     */
    @Column(name = "type")
    private Integer type;

    @Column(name = "`deleted`")
    private Short deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public String getOrganizersName() {
        return organizersName;
    }

    public void setOrganizersName(String organizersName) {
        this.organizersName = organizersName;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Short getDeleted() {
        return deleted;
    }

    public void setDeleted(Short deleted) {
        this.deleted = deleted;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "ZpActivityOrganizersConfig{" +
                "id=" + id +
                ", shId=" + shId +
                ", activityId=" + activityId +
                ", organizersName='" + organizersName + '\'' +
                ", answer='" + answer + '\'' +
                ", sortOrder=" + sortOrder +
                ", deleted=" + deleted +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
