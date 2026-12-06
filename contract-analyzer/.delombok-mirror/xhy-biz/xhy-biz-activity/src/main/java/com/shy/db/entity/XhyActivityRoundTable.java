package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_activity_round_table`")
public class XhyActivityRoundTable implements Serializable {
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
     * 赛事轮次表的id
     */
    @Column(name = "`round_id`")
    private Long roundId;

    /**
     * 桌号
     */
    @Column(name = "`table_num`")
    private Integer tableNum;

    /**
     * 比赛结果
     */
    @Column(name = "`result`")
    private String result;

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
     * 获取赛事轮次表的id
     *
     * @return round_id - 赛事轮次表的id
     */
    public Long getRoundId() {
        return roundId;
    }

    /**
     * 设置赛事轮次表的id
     *
     * @param roundId 赛事轮次表的id
     */
    public void setRoundId(Long roundId) {
        this.roundId = roundId;
    }

    /**
     * 获取桌号
     *
     * @return table_num - 桌号
     */
    public Integer getTableNum() {
        return tableNum;
    }

    /**
     * 设置桌号
     *
     * @param tableNum 桌号
     */
    public void setTableNum(Integer tableNum) {
        this.tableNum = tableNum;
    }

    /**
     * 获取比赛结果
     *
     * @return result - 比赛结果
     */
    public String getResult() {
        return result;
    }

    /**
     * 设置比赛结果
     *
     * @param result 比赛结果
     */
    public void setResult(String result) {
        this.result = result;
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
        sb.append(", roundId=").append(roundId);
        sb.append(", tableNum=").append(tableNum);
        sb.append(", result=").append(result);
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
        XhyActivityRoundTable other = (XhyActivityRoundTable) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getRoundId() == null ? other.getRoundId() == null : this.getRoundId().equals(other.getRoundId()))
            && (this.getTableNum() == null ? other.getTableNum() == null : this.getTableNum().equals(other.getTableNum()))
            && (this.getResult() == null ? other.getResult() == null : this.getResult().equals(other.getResult()))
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
        result = prime * result + ((getRoundId() == null) ? 0 : getRoundId().hashCode());
        result = prime * result + ((getTableNum() == null) ? 0 : getTableNum().hashCode());
        result = prime * result + ((getResult() == null) ? 0 : getResult().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }

    public XhyActivityRoundTable() {
    }

    public XhyActivityRoundTable(Long id, Integer shId, Long roundId, Integer tableNum, String result, Date createTime,
                                 Date updateTime, Boolean deleted) {
        this.id = id;
        this.shId = shId;
        this.roundId = roundId;
        this.tableNum = tableNum;
        this.result = result;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.deleted = deleted;
    }
}