package com.shy.db.entity;

import com.shy.common.itfc.HasSort;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_activity_resource_group`")
public class ZpActivityResourceGroup implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 活动ID
     */
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 活动ID
     */
    @Column(name = "`resource_id`")
    private Integer resourceId;
    /**
     * 座位数
     */
    @Column(name = "`seat_num`")
    private Integer seatNum;
    /**
     * 宴会桌类型 1贵宾席 2普通席
     */
    @Column(name = "`type`")
    private Byte type;
    @Column(name = "`table_name`")
    private String tableName;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private List<ZpActivityResourceUser> users;
    private static final long serialVersionUID = 1L;

    public ZpActivityResourceGroup() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动ID
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 活动ID
     */
    public Integer getResourceId() {
        return this.resourceId;
    }

    /**
     * 座位数
     */
    public Integer getSeatNum() {
        return this.seatNum;
    }

    /**
     * 宴会桌类型 1贵宾席 2普通席
     */
    public Byte getType() {
        return this.type;
    }

    public String getTableName() {
        return this.tableName;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public List<ZpActivityResourceUser> getUsers() {
        return this.users;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动ID
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 活动ID
     */
    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * 座位数
     */
    public void setSeatNum(final Integer seatNum) {
        this.seatNum = seatNum;
    }

    /**
     * 宴会桌类型 1贵宾席 2普通席
     */
    public void setType(final Byte type) {
        this.type = type;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setUsers(final List<ZpActivityResourceUser> users) {
        this.users = users;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpActivityResourceGroup)) return false;
        final ZpActivityResourceGroup other = (ZpActivityResourceGroup) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$seatNum = this.getSeatNum();
        final Object other$seatNum = other.getSeatNum();
        if (this$seatNum == null ? other$seatNum != null : !this$seatNum.equals(other$seatNum)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpActivityResourceGroup;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $seatNum = this.getSeatNum();
        result = result * PRIME + ($seatNum == null ? 43 : $seatNum.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpActivityResourceGroup(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", resourceId=" + this.getResourceId() + ", seatNum=" + this.getSeatNum() + ", type=" + this.getType() + ", tableName=" + this.getTableName() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", users=" + this.getUsers() + ")";
    }
}
