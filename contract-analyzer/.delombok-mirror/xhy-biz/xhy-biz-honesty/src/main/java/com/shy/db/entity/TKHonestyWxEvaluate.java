package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_honesty_wx_evaluate`")
public class TKHonestyWxEvaluate implements Serializable {
    /**
     * 主键id
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 被评价的会员uid
     */
    @Column(name = "`target_uid`")
    private Long targetUid;

    /**
     * 评价的用户的uid
     */
    @Column(name = "`review_uid`")
    private String reviewUid;

    /**
     * 本次评价的分数，最大为5分
     */
    @Column(name = "`point`")
    private Integer point;

    /**
     * 标签主键id逗号拼接字符串
     */
    @Column(name = "`tags`")
    private String tags;

    /**
     * 本次评价超过4分，被评价者总分加1分
     */
    @Column(name = "`is_like`")
    private Integer isLike;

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

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键id
     *
     * @return id - 主键id
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键id
     *
     * @param id 主键id
     */
    public void setId(Long id) {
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
     * 获取被评价的会员uid
     *
     * @return target_uid - 被评价的会员uid
     */
    public Long getTargetUid() {
        return targetUid;
    }

    /**
     * 设置被评价的会员uid
     *
     * @param targetUid 被评价的会员uid
     */
    public void setTargetUid(Long targetUid) {
        this.targetUid = targetUid;
    }

    /**
     * 获取评价的用户的uid
     *
     * @return review_uid - 评价的用户的uid
     */
    public String getReviewUid() {
        return reviewUid;
    }

    /**
     * 设置评价的用户的uid
     *
     * @param reviewUid 评价的用户的uid
     */
    public void setReviewUid(String reviewUid) {
        this.reviewUid = reviewUid;
    }

    /**
     * 获取本次评价的分数，最大为5分
     *
     * @return point - 本次评价的分数，最大为5分
     */
    public Integer getPoint() {
        return point;
    }

    /**
     * 设置本次评价的分数，最大为5分
     *
     * @param point 本次评价的分数，最大为5分
     */
    public void setPoint(Integer point) {
        this.point = point;
    }

    /**
     * 获取标签主键id逗号拼接字符串
     *
     * @return tags - 标签主键id逗号拼接字符串
     */
    public String getTags() {
        return tags;
    }

    /**
     * 设置标签主键id逗号拼接字符串
     *
     * @param tags 标签主键id逗号拼接字符串
     */
    public void setTags(String tags) {
        this.tags = tags;
    }

    /**
     * 获取本次评价超过4分，被评价者总分加1分
     *
     * @return is_like - 本次评价超过4分，被评价者总分加1分
     */
    public Integer getIsLike() {
        return isLike;
    }

    /**
     * 设置本次评价超过4分，被评价者总分加1分
     *
     * @param isLike 本次评价超过4分，被评价者总分加1分
     */
    public void setIsLike(Integer isLike) {
        this.isLike = isLike;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", targetUid=").append(targetUid);
        sb.append(", reviewUid=").append(reviewUid);
        sb.append(", point=").append(point);
        sb.append(", tags=").append(tags);
        sb.append(", isLike=").append(isLike);
        sb.append(", deleted=").append(deleted);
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
        TKHonestyWxEvaluate other = (TKHonestyWxEvaluate) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getTargetUid() == null ? other.getTargetUid() == null : this.getTargetUid().equals(other.getTargetUid()))
                && (this.getReviewUid() == null ? other.getReviewUid() == null : this.getReviewUid().equals(other.getReviewUid()))
                && (this.getPoint() == null ? other.getPoint() == null : this.getPoint().equals(other.getPoint()))
                && (this.getTags() == null ? other.getTags() == null : this.getTags().equals(other.getTags()))
                && (this.getIsLike() == null ? other.getIsLike() == null : this.getIsLike().equals(other.getIsLike()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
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
        result = prime * result + ((getTargetUid() == null) ? 0 : getTargetUid().hashCode());
        result = prime * result + ((getReviewUid() == null) ? 0 : getReviewUid().hashCode());
        result = prime * result + ((getPoint() == null) ? 0 : getPoint().hashCode());
        result = prime * result + ((getTags() == null) ? 0 : getTags().hashCode());
        result = prime * result + ((getIsLike() == null) ? 0 : getIsLike().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        return result;
    }
}