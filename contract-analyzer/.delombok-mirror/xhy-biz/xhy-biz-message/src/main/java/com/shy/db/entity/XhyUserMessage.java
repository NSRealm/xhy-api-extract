package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.mybatis.typeHandler.StringMapTypeHandler;
import com.shy.common.util.ArticleContentUtil;
import tk.mybatis.mapper.annotation.ColumnType;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;
import javax.persistence.*;

@Table(name = "`xhy_user_message`")
public class XhyUserMessage implements Serializable {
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
     * 收件人user_id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 消息标题
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 回执消息id，管理员主动推送的消息
     */
    @Column(name = "`receipt_id`")
    private Long receiptId;
    /**
     * 当使用Excel消息发送模板时，存储发送消息的富文本articleContent的id，其他情况为0
     */
    @Column(name = "`content_id`")
    private Long contentId;
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    /**
     * 每条消息单独的linkId
     */
    @Column(name = "`link_id`")
    private Long linkId;
    /**
     * 消息类型 见枚举 SystemMessageTypeEnum
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 已读状态,1-已读，0-未读 2已处理
     */
    @Column(name = "`read_status`")
    private Integer readStatus;
    /**
     * 系统消息回复
     */
    @Column(name = "`reply`")
    private String reply;
    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    @Column(name = "`sub_status`")
    private Integer subStatus;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 是否删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 消息携带参数 拼接在路径上
     */
    @JsonIgnore
    @Column(name = "`params`")
    @ColumnType(typeHandler = StringMapTypeHandler.class)
    private Map<String, String> params;
    private static final long serialVersionUID = 1L;
    @Transient
    private Integer canDeal = 1;
    @Transient
    private String pagePath;
    @Transient
    private String tag;
    @Transient
    private String smsContent;

    public String getMessage() {
        return this.receiptId != null && this.receiptId > 0 ? this.receiptId.toString() : null;
    }

    public String articleContent() {
        return ArticleContentUtil.getFullContent(getContentUrl(), getShId(), getId(), ArticleTypeEnum.MESSAGE, getUpdateTime());
    }

    public XhyUserMessage() {
    }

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
     * 收件人user_id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 消息标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 回执消息id，管理员主动推送的消息
     */
    public Long getReceiptId() {
        return this.receiptId;
    }

    /**
     * 当使用Excel消息发送模板时，存储发送消息的富文本articleContent的id，其他情况为0
     */
    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    /**
     * 每条消息单独的linkId
     */
    public Long getLinkId() {
        return this.linkId;
    }

    /**
     * 消息类型 见枚举 SystemMessageTypeEnum
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 已读状态,1-已读，0-未读 2已处理
     */
    public Integer getReadStatus() {
        return this.readStatus;
    }

    /**
     * 系统消息回复
     */
    public String getReply() {
        return this.reply;
    }

    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    public Integer getSubStatus() {
        return this.subStatus;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 消息携带参数 拼接在路径上
     */
    public Map<String, String> getParams() {
        return this.params;
    }

    public Integer getCanDeal() {
        return this.canDeal;
    }

    public String getPagePath() {
        return this.pagePath;
    }

    public String getTag() {
        return this.tag;
    }

    public String getSmsContent() {
        return this.smsContent;
    }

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
     * 收件人user_id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 消息标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 回执消息id，管理员主动推送的消息
     */
    public void setReceiptId(final Long receiptId) {
        this.receiptId = receiptId;
    }

    /**
     * 当使用Excel消息发送模板时，存储发送消息的富文本articleContent的id，其他情况为0
     */
    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    /**
     * 每条消息单独的linkId
     */
    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    /**
     * 消息类型 见枚举 SystemMessageTypeEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 已读状态,1-已读，0-未读 2已处理
     */
    public void setReadStatus(final Integer readStatus) {
        this.readStatus = readStatus;
    }

    /**
     * 系统消息回复
     */
    public void setReply(final String reply) {
        this.reply = reply;
    }

    /**
     * 订阅消息发送状态 0 未发送 1 微信成功  3 短信成功 4 邮件成功 -1 短信失败 -2 微信失败
     */
    public void setSubStatus(final Integer subStatus) {
        this.subStatus = subStatus;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 消息携带参数 拼接在路径上
     */
    @JsonIgnore
    public void setParams(final Map<String, String> params) {
        this.params = params;
    }

    public void setCanDeal(final Integer canDeal) {
        this.canDeal = canDeal;
    }

    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    public void setTag(final String tag) {
        this.tag = tag;
    }

    public void setSmsContent(final String smsContent) {
        this.smsContent = smsContent;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyUserMessage)) return false;
        final XhyUserMessage other = (XhyUserMessage) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$receiptId = this.getReceiptId();
        final Object other$receiptId = other.getReceiptId();
        if (this$receiptId == null ? other$receiptId != null : !this$receiptId.equals(other$receiptId)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$readStatus = this.getReadStatus();
        final Object other$readStatus = other.getReadStatus();
        if (this$readStatus == null ? other$readStatus != null : !this$readStatus.equals(other$readStatus)) return false;
        final Object this$subStatus = this.getSubStatus();
        final Object other$subStatus = other.getSubStatus();
        if (this$subStatus == null ? other$subStatus != null : !this$subStatus.equals(other$subStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$canDeal = this.getCanDeal();
        final Object other$canDeal = other.getCanDeal();
        if (this$canDeal == null ? other$canDeal != null : !this$canDeal.equals(other$canDeal)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$reply = this.getReply();
        final Object other$reply = other.getReply();
        if (this$reply == null ? other$reply != null : !this$reply.equals(other$reply)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$params = this.getParams();
        final Object other$params = other.getParams();
        if (this$params == null ? other$params != null : !this$params.equals(other$params)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$smsContent = this.getSmsContent();
        final Object other$smsContent = other.getSmsContent();
        if (this$smsContent == null ? other$smsContent != null : !this$smsContent.equals(other$smsContent)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyUserMessage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $receiptId = this.getReceiptId();
        result = result * PRIME + ($receiptId == null ? 43 : $receiptId.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $readStatus = this.getReadStatus();
        result = result * PRIME + ($readStatus == null ? 43 : $readStatus.hashCode());
        final Object $subStatus = this.getSubStatus();
        result = result * PRIME + ($subStatus == null ? 43 : $subStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $canDeal = this.getCanDeal();
        result = result * PRIME + ($canDeal == null ? 43 : $canDeal.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $reply = this.getReply();
        result = result * PRIME + ($reply == null ? 43 : $reply.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $params = this.getParams();
        result = result * PRIME + ($params == null ? 43 : $params.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $smsContent = this.getSmsContent();
        result = result * PRIME + ($smsContent == null ? 43 : $smsContent.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyUserMessage(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", title=" + this.getTitle() + ", receiptId=" + this.getReceiptId() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", linkId=" + this.getLinkId() + ", type=" + this.getType() + ", readStatus=" + this.getReadStatus() + ", reply=" + this.getReply() + ", subStatus=" + this.getSubStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", params=" + this.getParams() + ", canDeal=" + this.getCanDeal() + ", pagePath=" + this.getPagePath() + ", tag=" + this.getTag() + ", smsContent=" + this.getSmsContent() + ")";
    }
}
