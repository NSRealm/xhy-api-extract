package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author 
 * @since 2025-04-27
 */
@TableName("xhy_wx_mp_news_sync")
public class XhyWxMpNewsSync implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer shId;
    /**
     * 公众号appId
     */
    private String appId;
    /**
     * 公众号消息id---微信返回，用于查询发送结果
     */
    private String msgId;
    /**
     * 同步配图
     */
    private String thumbImg;
    /**
     * 7:3图片坐标
     */
    @TableField("pic_crop_73")
    private String picCrop73;
    /**
     * 1:1图片坐标
     */
    @TableField("pic_crop_11")
    private String picCrop11;
    /**
     * 同步的文章id
     */
    private String articleIds;
    /**
     * 发布文章的相关配置信息
     */
    private String articleInfo;
    /**
     * 同步文章类型 0发送小程序码通知  1发送全文
     */
    private Integer articleType;
    /**
     * 预览的微信号openId
     */
    private String openId;
    /**
     * 是否保存草稿
     */
    private Boolean saveMt;
    /**
     * 定时发送时间
     */
    private Date sendTime;
    /**
     * 同步类型 1预览 0同步群发
     */
    private Integer syncType;
    /**
     * 同步结果 -2 未发送 -1失败 0发送中 1成功
     */
    private Integer result;
    /**
     * 失败原因
     */
    private String cause;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 公众号appId
     */
    public String getAppId() {
        return this.appId;
    }

    /**
     * 公众号消息id---微信返回，用于查询发送结果
     */
    public String getMsgId() {
        return this.msgId;
    }

    /**
     * 同步配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 7:3图片坐标
     */
    public String getPicCrop73() {
        return this.picCrop73;
    }

    /**
     * 1:1图片坐标
     */
    public String getPicCrop11() {
        return this.picCrop11;
    }

    /**
     * 同步的文章id
     */
    public String getArticleIds() {
        return this.articleIds;
    }

    /**
     * 发布文章的相关配置信息
     */
    public String getArticleInfo() {
        return this.articleInfo;
    }

    /**
     * 同步文章类型 0发送小程序码通知  1发送全文
     */
    public Integer getArticleType() {
        return this.articleType;
    }

    /**
     * 预览的微信号openId
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * 是否保存草稿
     */
    public Boolean getSaveMt() {
        return this.saveMt;
    }

    /**
     * 定时发送时间
     */
    public Date getSendTime() {
        return this.sendTime;
    }

    /**
     * 同步类型 1预览 0同步群发
     */
    public Integer getSyncType() {
        return this.syncType;
    }

    /**
     * 同步结果 -2 未发送 -1失败 0发送中 1成功
     */
    public Integer getResult() {
        return this.result;
    }

    /**
     * 失败原因
     */
    public String getCause() {
        return this.cause;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 公众号appId
     */
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    /**
     * 公众号消息id---微信返回，用于查询发送结果
     */
    public void setMsgId(final String msgId) {
        this.msgId = msgId;
    }

    /**
     * 同步配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 7:3图片坐标
     */
    public void setPicCrop73(final String picCrop73) {
        this.picCrop73 = picCrop73;
    }

    /**
     * 1:1图片坐标
     */
    public void setPicCrop11(final String picCrop11) {
        this.picCrop11 = picCrop11;
    }

    /**
     * 同步的文章id
     */
    public void setArticleIds(final String articleIds) {
        this.articleIds = articleIds;
    }

    /**
     * 发布文章的相关配置信息
     */
    public void setArticleInfo(final String articleInfo) {
        this.articleInfo = articleInfo;
    }

    /**
     * 同步文章类型 0发送小程序码通知  1发送全文
     */
    public void setArticleType(final Integer articleType) {
        this.articleType = articleType;
    }

    /**
     * 预览的微信号openId
     */
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    /**
     * 是否保存草稿
     */
    public void setSaveMt(final Boolean saveMt) {
        this.saveMt = saveMt;
    }

    /**
     * 定时发送时间
     */
    public void setSendTime(final Date sendTime) {
        this.sendTime = sendTime;
    }

    /**
     * 同步类型 1预览 0同步群发
     */
    public void setSyncType(final Integer syncType) {
        this.syncType = syncType;
    }

    /**
     * 同步结果 -2 未发送 -1失败 0发送中 1成功
     */
    public void setResult(final Integer result) {
        this.result = result;
    }

    /**
     * 失败原因
     */
    public void setCause(final String cause) {
        this.cause = cause;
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
}
