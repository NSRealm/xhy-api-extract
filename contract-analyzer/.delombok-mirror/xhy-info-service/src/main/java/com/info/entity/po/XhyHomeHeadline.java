package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-04-23
 */
@TableName("xhy_home_headline")
public class XhyHomeHeadline implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    private Long id;
    /**
     * 商会id
     */
    private Integer shId;
    /**
     * 1-会费缴纳，2-新闻动态，3-活动捐款，4-新入会会员，5-新活动，0-不会跳转，后台手动添加的
     */
    private Integer type;
    /**
     * 头条滚动的内容
     */
    private String content;
    /**
     * 可以是活动id，文章id，uid，用于跳转
     */
    private String linkId;
    /**
     * 1-上线显示，0-下线不显示
     */
    private Integer upline;
    /**
     * 1-删除，0-不删除
     */
    @TableLogic
    private Integer deleted;
    /**
     * 过期时间
     */
    private Date expiredTime;
    private Date createTime;
    private Date updateTime;
    private String createUser;
    private String updateUser;

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 1-会费缴纳，2-新闻动态，3-活动捐款，4-新入会会员，5-新活动，0-不会跳转，后台手动添加的
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 头条滚动的内容
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 可以是活动id，文章id，uid，用于跳转
     */
    public String getLinkId() {
        return this.linkId;
    }

    /**
     * 1-上线显示，0-下线不显示
     */
    public Integer getUpline() {
        return this.upline;
    }

    /**
     * 1-删除，0-不删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    /**
     * 过期时间
     */
    public Date getExpiredTime() {
        return this.expiredTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    /**
     * 主键id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 1-会费缴纳，2-新闻动态，3-活动捐款，4-新入会会员，5-新活动，0-不会跳转，后台手动添加的
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 头条滚动的内容
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 可以是活动id，文章id，uid，用于跳转
     */
    public void setLinkId(final String linkId) {
        this.linkId = linkId;
    }

    /**
     * 1-上线显示，0-下线不显示
     */
    public void setUpline(final Integer upline) {
        this.upline = upline;
    }

    /**
     * 1-删除，0-不删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 过期时间
     */
    public void setExpiredTime(final Date expiredTime) {
        this.expiredTime = expiredTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }
}
