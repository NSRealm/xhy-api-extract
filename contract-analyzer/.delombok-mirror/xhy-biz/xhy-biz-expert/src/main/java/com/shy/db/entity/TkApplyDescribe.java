package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_apply_describe`")
public class TkApplyDescribe implements Serializable {

    public static final int DESCRIBE_TYPE_JOIN = 1;
    public static final int DESCRIBE_TYPE_DEPART = 2;

    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 前言类型：1 入会 2 退会
     */
    @Column(name = "`describe_type`")
    private Integer describeType;

    /**
     * 是否软删除1表示删除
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

    /**
     * 申请问卷的背景图片
     */
    @Column(name = "`apply_img`")
    private String applyImg;

    /**
     * 入会申请前的序言
     */
    @Column(name = "`introduction`")
    private String introduction;

    /**
     * 入会申请后的结束语
     */
    @Column(name = "`conclusion`")
    private String conclusion;

    /**
     * 入会须知
     */
    @Column(name = "`membership_notice`")
    private String membershipNotice;

    @Transient
    private String article;

    @Transient
    private String wxacode;

    private static final long serialVersionUID = 1L;

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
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

    public Integer getDescribeType() {
        return describeType;
    }

    public void setDescribeType(Integer describeType) {
        this.describeType = describeType;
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

    /**
     * 获取申请问卷的背景图片
     *
     * @return apply_img - 申请问卷的背景图片
     */
    public String getApplyImg() {
        return applyImg;
    }

    /**
     * 设置申请问卷的背景图片
     *
     * @param applyImg 申请问卷的背景图片
     */
    public void setApplyImg(String applyImg) {
        this.applyImg = applyImg;
    }

    /**
     * 获取入会申请前的序言
     *
     * @return introduction - 入会申请前的序言
     */
    public String getIntroduction() {
        return introduction;
    }

    /**
     * 设置入会申请前的序言
     *
     * @param introduction 入会申请前的序言
     */
    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    /**
     * 获取入会申请后的结束语
     *
     * @return conclusion - 入会申请后的结束语
     */
    public String getConclusion() {
        return conclusion;
    }

    /**
     * 设置入会申请后的结束语
     *
     * @param conclusion 入会申请后的结束语
     */
    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getMembershipNotice() {
        return membershipNotice;
    }

    public void setMembershipNotice(String membershipNotice) {
        this.membershipNotice = membershipNotice;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", createUser=").append(createUser);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", updateUser=").append(updateUser);
        sb.append(", applyImg=").append(applyImg);
        sb.append(", introduction=").append(introduction);
        sb.append(", conclusion=").append(conclusion);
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
        TkApplyDescribe other = (TkApplyDescribe) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getCreateUser() == null ? other.getCreateUser() == null : this.getCreateUser().equals(other.getCreateUser()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getUpdateUser() == null ? other.getUpdateUser() == null : this.getUpdateUser().equals(other.getUpdateUser()))
                && (this.getApplyImg() == null ? other.getApplyImg() == null : this.getApplyImg().equals(other.getApplyImg()))
                && (this.getIntroduction() == null ? other.getIntroduction() == null : this.getIntroduction().equals(other.getIntroduction()))
                && (this.getConclusion() == null ? other.getConclusion() == null : this.getConclusion().equals(other.getConclusion()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getCreateUser() == null) ? 0 : getCreateUser().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getUpdateUser() == null) ? 0 : getUpdateUser().hashCode());
        result = prime * result + ((getApplyImg() == null) ? 0 : getApplyImg().hashCode());
        result = prime * result + ((getIntroduction() == null) ? 0 : getIntroduction().hashCode());
        result = prime * result + ((getConclusion() == null) ? 0 : getConclusion().hashCode());
        return result;
    }

    public String getArticle() {
        return article;
    }

    public void setArticle(String article) {
        this.article = article;
    }

    public String getWxacode() {
        return wxacode;
    }

    public void setWxacode(String wxacode) {
        this.wxacode = wxacode;
    }


}
