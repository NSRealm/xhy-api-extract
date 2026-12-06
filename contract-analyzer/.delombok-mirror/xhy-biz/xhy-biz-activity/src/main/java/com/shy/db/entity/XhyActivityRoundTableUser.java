package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_activity_round_table_user`")
public class XhyActivityRoundTableUser implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 赛事一个轮次的一个桌子id
     */
    @Column(name = "`table_id`")
    private Long tableId;

    /**
     * 人员编号
     */
    @Column(name = "`user_no`")
    private Integer userNo;

    /**
     * 用户id
     */
    @Column(name = "`user_id`")
    private Long userId;

    /**
     * 是否先手
     */
    @Column(name = "`starts_first`")
    private Boolean startsFirst;

    /**
     * 人员名称
     */
    @Column(name = "`name`")
    private String name;

    /**
     * 队伍名称
     */
    @Column(name = "`team`")
    private String team;

    /**
     * 分数
     */
    @Column(name = "`point`")
    private Integer point;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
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
     * 获取赛事一个轮次的一个桌子id
     *
     * @return table_id - 赛事一个轮次的一个桌子id
     */
    public Long getTableId() {
        return tableId;
    }

    /**
     * 设置赛事一个轮次的一个桌子id
     *
     * @param tableId 赛事一个轮次的一个桌子id
     */
    public void setTableId(Long tableId) {
        this.tableId = tableId;
    }

    /**
     * 获取人员编号
     *
     * @return user_no - 人员编号
     */
    public Integer getUserNo() {
        return userNo;
    }

    /**
     * 设置人员编号
     *
     * @param userNo 人员编号
     */
    public void setUserNo(Integer userNo) {
        this.userNo = userNo;
    }

    /**
     * 获取用户id
     *
     * @return user_id - 用户id
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户id
     *
     * @param userId 用户id
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取是否先手
     *
     * @return starts_first - 是否先手
     */
    public Boolean getStartsFirst() {
        return startsFirst;
    }

    /**
     * 设置是否先手
     *
     * @param startsFirst 是否先手
     */
    public void setStartsFirst(Boolean startsFirst) {
        this.startsFirst = startsFirst;
    }

    /**
     * 获取人员名称
     *
     * @return name - 人员名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置人员名称
     *
     * @param name 人员名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取队伍名称
     *
     * @return team - 队伍名称
     */
    public String getTeam() {
        return team;
    }

    /**
     * 设置队伍名称
     *
     * @param team 队伍名称
     */
    public void setTeam(String team) {
        this.team = team;
    }

    /**
     * 获取分数
     *
     * @return point - 分数
     */
    public Integer getPoint() {
        return point;
    }

    /**
     * 设置分数
     *
     * @param point 分数
     */
    public void setPoint(Integer point) {
        this.point = point;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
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
        sb.append(", tableId=").append(tableId);
        sb.append(", userNo=").append(userNo);
        sb.append(", userId=").append(userId);
        sb.append(", startsFirst=").append(startsFirst);
        sb.append(", name=").append(name);
        sb.append(", team=").append(team);
        sb.append(", point=").append(point);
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
        XhyActivityRoundTableUser other = (XhyActivityRoundTableUser) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getTableId() == null ? other.getTableId() == null : this.getTableId().equals(other.getTableId()))
            && (this.getUserNo() == null ? other.getUserNo() == null : this.getUserNo().equals(other.getUserNo()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getStartsFirst() == null ? other.getStartsFirst() == null : this.getStartsFirst().equals(other.getStartsFirst()))
            && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
            && (this.getTeam() == null ? other.getTeam() == null : this.getTeam().equals(other.getTeam()))
            && (this.getPoint() == null ? other.getPoint() == null : this.getPoint().equals(other.getPoint()))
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
        result = prime * result + ((getTableId() == null) ? 0 : getTableId().hashCode());
        result = prime * result + ((getUserNo() == null) ? 0 : getUserNo().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getStartsFirst() == null) ? 0 : getStartsFirst().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getTeam() == null) ? 0 : getTeam().hashCode());
        result = prime * result + ((getPoint() == null) ? 0 : getPoint().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }

    public XhyActivityRoundTableUser() {
    }

    public XhyActivityRoundTableUser(Long id, Integer shId, Long tableId, Integer userNo, Long userId,
                                     Boolean startsFirst, String name, String team, Integer point, Date createTime,
                                     Date updateTime, Boolean deleted) {
        this.id = id;
        this.shId = shId;
        this.tableId = tableId;
        this.userNo = userNo;
        this.userId = userId;
        this.startsFirst = startsFirst;
        this.name = name;
        this.team = team;
        this.point = point;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.deleted = deleted;
    }
}