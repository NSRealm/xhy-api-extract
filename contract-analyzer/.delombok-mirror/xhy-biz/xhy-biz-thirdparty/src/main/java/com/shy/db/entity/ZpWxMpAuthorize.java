package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_wx_mp_authorize`")
public class ZpWxMpAuthorize implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    @Column(name = "`branch_id`")
    private Integer branchId;

    /**
     * 公众号appId
     */
    @Column(name = "`app_id`")
    private String appId;

    /**
     * 公众号头像
     */
    @Column(name = "`head_img`")
    private String headImg;

    /**
     * 公众号昵称
     */
    @Column(name = "`nickname`")
    private String nickname;

    /**
     * g公众号类型 1订阅号 2服务号
     */
    @Column(name = "`type`")
    private Integer type;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 是否授权
     */
    @Column(name = "`authorized`")
    private Boolean authorized;

    @Transient
    private String openAppId;

    private static final long serialVersionUID = 1L;

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }

    public String getOpenAppId() {
        return openAppId;
    }

    public void setOpenAppId(String openAppId) {
        this.openAppId = openAppId;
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
     * 获取公众号appId
     *
     * @return app_id - 公众号appId
     */
    public String getAppId() {
        return appId;
    }

    /**
     * 设置公众号appId
     *
     * @param appId 公众号appId
     */
    public void setAppId(String appId) {
        this.appId = appId;
    }

    /**
     * 获取公众号头像
     *
     * @return head_img - 公众号头像
     */
    public String getHeadImg() {
        return headImg;
    }

    /**
     * 设置公众号头像
     *
     * @param headImg 公众号头像
     */
    public void setHeadImg(String headImg) {
        this.headImg = headImg;
    }

    /**
     * 获取公众号昵称
     *
     * @return nickname - 公众号昵称
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * 设置公众号昵称
     *
     * @param nickname 公众号昵称
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * 获取g公众号类型 1订阅号 2服务号
     *
     * @return type - g公众号类型 1订阅号 2服务号
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置g公众号类型 1订阅号 2服务号
     *
     * @param type g公众号类型 1订阅号 2服务号
     */
    public void setType(Integer type) {
        this.type = type;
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
     * 获取是否授权
     *
     * @return authorized - 是否授权
     */
    public Boolean getAuthorized() {
        return authorized;
    }

    /**
     * 设置是否授权
     *
     * @param authorized 是否授权
     */
    public void setAuthorized(Boolean authorized) {
        this.authorized = authorized;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", appId=").append(appId);
        sb.append(", headImg=").append(headImg);
        sb.append(", nickname=").append(nickname);
        sb.append(", type=").append(type);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", authorized=").append(authorized);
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
        ZpWxMpAuthorize other = (ZpWxMpAuthorize) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getAppId() == null ? other.getAppId() == null : this.getAppId().equals(other.getAppId()))
                && (this.getHeadImg() == null ? other.getHeadImg() == null : this.getHeadImg().equals(other.getHeadImg()))
                && (this.getNickname() == null ? other.getNickname() == null : this.getNickname().equals(other.getNickname()))
                && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getAuthorized() == null ? other.getAuthorized() == null : this.getAuthorized().equals(other.getAuthorized()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getAppId() == null) ? 0 : getAppId().hashCode());
        result = prime * result + ((getHeadImg() == null) ? 0 : getHeadImg().hashCode());
        result = prime * result + ((getNickname() == null) ? 0 : getNickname().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getAuthorized() == null) ? 0 : getAuthorized().hashCode());
        return result;
    }
}