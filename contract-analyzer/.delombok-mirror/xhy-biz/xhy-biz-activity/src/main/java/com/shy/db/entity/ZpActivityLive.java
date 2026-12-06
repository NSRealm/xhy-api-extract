package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_live`")
public class ZpActivityLive implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    @Column(name = "`activity_id`")
    private Integer activityId;

    /**
     * 直播类型 1视频号 2小程序
     */
    @Column(name = "`live_type`")
    private Byte liveType;

    /**
     * 微信视频号id
     */
    @Column(name = "`wx_video_id`")
    private String wxVideoId;

    /**
     * 直播小程序appId
     */
    @Column(name = "`app_id`")
    private String appId;

    /**
     * 小程序直播跳转路径
     */
    @Column(name = "`app_path`")
    private String appPath;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    @Column(name = "`open`")
    private Boolean open;

    private static final long serialVersionUID = 1L;

    public Boolean getOpen() {
        return open;
    }

    public void setOpen(Boolean open) {
        this.open = open;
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
     * @return activity_id
     */
    public Integer getActivityId() {
        return activityId;
    }

    /**
     * @param activityId
     */
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 获取直播类型 1视频号 2小程序
     *
     * @return live_type - 直播类型 1视频号 2小程序
     */
    public Byte getLiveType() {
        return liveType;
    }

    /**
     * 设置直播类型 1视频号 2小程序
     *
     * @param liveType 直播类型 1视频号 2小程序
     */
    public void setLiveType(Byte liveType) {
        this.liveType = liveType;
    }

    /**
     * 获取微信视频号id
     *
     * @return wx_video_id - 微信视频号id
     */
    public String getWxVideoId() {
        return wxVideoId;
    }

    /**
     * 设置微信视频号id
     *
     * @param wxVideoId 微信视频号id
     */
    public void setWxVideoId(String wxVideoId) {
        this.wxVideoId = wxVideoId;
    }

    /**
     * 获取直播小程序appId
     *
     * @return app_id - 直播小程序appId
     */
    public String getAppId() {
        return appId;
    }

    /**
     * 设置直播小程序appId
     *
     * @param appId 直播小程序appId
     */
    public void setAppId(String appId) {
        this.appId = appId;
    }

    /**
     * 获取小程序直播跳转路径
     *
     * @return app_path - 小程序直播跳转路径
     */
    public String getAppPath() {
        return appPath;
    }

    /**
     * 设置小程序直播跳转路径
     *
     * @param appPath 小程序直播跳转路径
     */
    public void setAppPath(String appPath) {
        this.appPath = appPath;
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
        sb.append(", liveType=").append(liveType);
        sb.append(", wxVideoId=").append(wxVideoId);
        sb.append(", appId=").append(appId);
        sb.append(", appPath=").append(appPath);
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
        ZpActivityLive other = (ZpActivityLive) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getActivityId() == null ? other.getActivityId() == null : this.getActivityId().equals(other.getActivityId()))
                && (this.getLiveType() == null ? other.getLiveType() == null : this.getLiveType().equals(other.getLiveType()))
                && (this.getWxVideoId() == null ? other.getWxVideoId() == null : this.getWxVideoId().equals(other.getWxVideoId()))
                && (this.getAppId() == null ? other.getAppId() == null : this.getAppId().equals(other.getAppId()))
                && (this.getAppPath() == null ? other.getAppPath() == null : this.getAppPath().equals(other.getAppPath()))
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
        result = prime * result + ((getLiveType() == null) ? 0 : getLiveType().hashCode());
        result = prime * result + ((getWxVideoId() == null) ? 0 : getWxVideoId().hashCode());
        result = prime * result + ((getAppId() == null) ? 0 : getAppId().hashCode());
        result = prime * result + ((getAppPath() == null) ? 0 : getAppPath().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}