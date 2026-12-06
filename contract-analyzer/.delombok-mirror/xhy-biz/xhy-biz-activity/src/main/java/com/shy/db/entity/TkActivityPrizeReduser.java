package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_prize_reduser`")
public class TkActivityPrizeReduser implements Serializable, TenantShIdBody {
    /**
     * 主键id，确定某一活动
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can't be null!")
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 本次活动id
     */
    @Column(name = "`activity_id`")
    @NotNull(message = "activityId can't be null!")
    private Integer activityId;

    /**
     * 中奖人id
     */
    @Column(name = "`user_id`")
    private Long userId;

    @Column(name = "`act_user_id`")
    @NotNull(message = "actUserId can't be null!")
    private Long actUserId;

    /**
     * 奖品id
     */
    @Column(name = "`prize_id`")
    @NotNull(message = "prizeId can't be null!")
    private Integer prizeId;

    /**
     * 中奖人名字
     */
    @Column(name = "`username`")
    private String username;

    /**
     * 状态
     */
    @Column(name = "`status`")
    private Integer status;

    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    /**
     * 预留整型字段
     */
    @Column(name = "`reserve_num`")
    private Integer reserveNum;

    /**
     * 预留字符串
     */
    @Column(name = "`reserve_str`")
    private String reserveStr;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`create_user`")
    private String createUser;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`update_user`")
    private String updateUser;

    private static final long serialVersionUID = 1L;

    public Long getActUserId() {
        return actUserId;
    }

    public void setActUserId(Long actUserId) {
        this.actUserId = actUserId;
    }

    /**
     * 获取主键id，确定某一活动
     *
     * @return id - 主键id，确定某一活动
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键id，确定某一活动
     *
     * @param id 主键id，确定某一活动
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

    /**
     * 获取本次活动id
     *
     * @return activity_id - 本次活动id
     */
    public Integer getActivityId() {
        return activityId;
    }

    /**
     * 设置本次活动id
     *
     * @param activityId 本次活动id
     */
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 获取中奖人id
     *
     * @return user_id - 中奖人id
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置中奖人id
     *
     * @param userId 中奖人id
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取奖品id
     *
     * @return prize_id - 奖品id
     */
    public Integer getPrizeId() {
        return prizeId;
    }

    /**
     * 设置奖品id
     *
     * @param prizeId 奖品id
     */
    public void setPrizeId(Integer prizeId) {
        this.prizeId = prizeId;
    }

    /**
     * 获取中奖人名字
     *
     * @return username - 中奖人名字
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置中奖人名字
     *
     * @param username 中奖人名字
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取状态
     *
     * @return status - 状态
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置状态
     *
     * @param status 状态
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 获取预留整型字段
     *
     * @return reserve_num - 预留整型字段
     */
    public Integer getReserveNum() {
        return reserveNum;
    }

    /**
     * 设置预留整型字段
     *
     * @param reserveNum 预留整型字段
     */
    public void setReserveNum(Integer reserveNum) {
        this.reserveNum = reserveNum;
    }

    /**
     * 获取预留字符串
     *
     * @return reserve_str - 预留字符串
     */
    public String getReserveStr() {
        return reserveStr;
    }

    /**
     * 设置预留字符串
     *
     * @param reserveStr 预留字符串
     */
    public void setReserveStr(String reserveStr) {
        this.reserveStr = reserveStr;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", activityId=").append(activityId);
        sb.append(", userId=").append(userId);
        sb.append(", prizeId=").append(prizeId);
        sb.append(", username=").append(username);
        sb.append(", status=").append(status);
        sb.append(", deleted=").append(deleted);
        sb.append(", reserveNum=").append(reserveNum);
        sb.append(", reserveStr=").append(reserveStr);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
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
        TkActivityPrizeReduser other = (TkActivityPrizeReduser) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getActivityId() == null ? other.getActivityId() == null : this.getActivityId().equals(other.getActivityId()))
                && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
                && (this.getPrizeId() == null ? other.getPrizeId() == null : this.getPrizeId().equals(other.getPrizeId()))
                && (this.getUsername() == null ? other.getUsername() == null : this.getUsername().equals(other.getUsername()))
                && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getReserveNum() == null ? other.getReserveNum() == null : this.getReserveNum().equals(other.getReserveNum()))
                && (this.getReserveStr() == null ? other.getReserveStr() == null : this.getReserveStr().equals(other.getReserveStr()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getActivityId() == null) ? 0 : getActivityId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getPrizeId() == null) ? 0 : getPrizeId().hashCode());
        result = prime * result + ((getUsername() == null) ? 0 : getUsername().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getReserveNum() == null) ? 0 : getReserveNum().hashCode());
        result = prime * result + ((getReserveStr() == null) ? 0 : getReserveStr().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        return result;
    }
}