package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_wechat_work`")
public class ZpWechatWork implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 企业简称
     */
    @Column(name = "`name`")
    private String name;

    @Column(name = "`logo`")
    private String logo;

    /**
     * 企业微信id
     */
    @Column(name = "`corp_id`")
    private String corpId;

    /**
     * 认证号：verified, 注册号：unverified
     */
    @Column(name = "`corp_type`")
    private String corpType;

    @Column(name = "`agent_id`")
    private Integer agentId;

    /**
     * 企业微信永久授权码
     */
    @Column(name = "`permanent_code`")
    private String permanentCode;

    @Column(name = "`contact_secret`")
    private String contactSecret;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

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

    public Integer getAgentId() {
        return agentId;
    }

    public void setAgentId(Integer agentId) {
        this.agentId = agentId;
    }

    /**
     * 获取企业简称
     *
     * @return name - 企业简称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置企业简称
     *
     * @param name 企业简称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return logo
     */
    public String getLogo() {
        return logo;
    }

    /**
     * @param logo
     */
    public void setLogo(String logo) {
        this.logo = logo;
    }

    /**
     * 获取企业微信id
     *
     * @return corp_id - 企业微信id
     */
    public String getCorpId() {
        return corpId;
    }

    /**
     * 设置企业微信id
     *
     * @param corpId 企业微信id
     */
    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    /**
     * 获取认证号：verified, 注册号：unverified
     *
     * @return corp_type - 认证号：verified, 注册号：unverified
     */
    public String getCorpType() {
        return corpType;
    }

    /**
     * 设置认证号：verified, 注册号：unverified
     *
     * @param corpType 认证号：verified, 注册号：unverified
     */
    public void setCorpType(String corpType) {
        this.corpType = corpType;
    }

    /**
     * 获取企业微信永久授权码
     *
     * @return permanent_code - 企业微信永久授权码
     */
    public String getPermanentCode() {
        return permanentCode;
    }

    /**
     * 设置企业微信永久授权码
     *
     * @param permanentCode 企业微信永久授权码
     */
    public void setPermanentCode(String permanentCode) {
        this.permanentCode = permanentCode;
    }

    /**
     * @return contact_secret
     */
    public String getContactSecret() {
        return contactSecret;
    }

    /**
     * @param contactSecret
     */
    public void setContactSecret(String contactSecret) {
        this.contactSecret = contactSecret;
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
        sb.append(", name=").append(name);
        sb.append(", logo=").append(logo);
        sb.append(", corpId=").append(corpId);
        sb.append(", corpType=").append(corpType);
        sb.append(", permanentCode=").append(permanentCode);
        sb.append(", contactSecret=").append(contactSecret);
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
        ZpWechatWork other = (ZpWechatWork) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
                && (this.getLogo() == null ? other.getLogo() == null : this.getLogo().equals(other.getLogo()))
                && (this.getCorpId() == null ? other.getCorpId() == null : this.getCorpId().equals(other.getCorpId()))
                && (this.getCorpType() == null ? other.getCorpType() == null : this.getCorpType().equals(other.getCorpType()))
                && (this.getPermanentCode() == null ? other.getPermanentCode() == null : this.getPermanentCode().equals(other.getPermanentCode()))
                && (this.getContactSecret() == null ? other.getContactSecret() == null : this.getContactSecret().equals(other.getContactSecret()))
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
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getLogo() == null) ? 0 : getLogo().hashCode());
        result = prime * result + ((getCorpId() == null) ? 0 : getCorpId().hashCode());
        result = prime * result + ((getCorpType() == null) ? 0 : getCorpType().hashCode());
        result = prime * result + ((getPermanentCode() == null) ? 0 : getPermanentCode().hashCode());
        result = prime * result + ((getContactSecret() == null) ? 0 : getContactSecret().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}