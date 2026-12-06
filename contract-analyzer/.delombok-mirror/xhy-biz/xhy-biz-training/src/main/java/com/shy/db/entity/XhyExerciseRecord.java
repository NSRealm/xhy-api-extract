package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_exercise_record`")
public class XhyExerciseRecord implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 练习id
     */
    @Column(name = "`exercise_id`")
    private Long exerciseId;
    /**
     * 用户ID
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 刷题开始时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 刷题结束时间
     */
    @Column(name = "`finish_time`")
    private Date finishTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyExerciseRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 练习id
     */
    public Long getExerciseId() {
        return this.exerciseId;
    }

    /**
     * 用户ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 刷题开始时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 刷题结束时间
     */
    public Date getFinishTime() {
        return this.finishTime;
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

    /**
     * 练习id
     */
    public void setExerciseId(final Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    /**
     * 用户ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 刷题开始时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 刷题结束时间
     */
    public void setFinishTime(final Date finishTime) {
        this.finishTime = finishTime;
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
        if (!(o instanceof XhyExerciseRecord)) return false;
        final XhyExerciseRecord other = (XhyExerciseRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$exerciseId = this.getExerciseId();
        final Object other$exerciseId = other.getExerciseId();
        if (this$exerciseId == null ? other$exerciseId != null : !this$exerciseId.equals(other$exerciseId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$finishTime = this.getFinishTime();
        final Object other$finishTime = other.getFinishTime();
        if (this$finishTime == null ? other$finishTime != null : !this$finishTime.equals(other$finishTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExerciseRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $exerciseId = this.getExerciseId();
        result = result * PRIME + ($exerciseId == null ? 43 : $exerciseId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $finishTime = this.getFinishTime();
        result = result * PRIME + ($finishTime == null ? 43 : $finishTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExerciseRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", exerciseId=" + this.getExerciseId() + ", userId=" + this.getUserId() + ", createTime=" + this.getCreateTime() + ", finishTime=" + this.getFinishTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
