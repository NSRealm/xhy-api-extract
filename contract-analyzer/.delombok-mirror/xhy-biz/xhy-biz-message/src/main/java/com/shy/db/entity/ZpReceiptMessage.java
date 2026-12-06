package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.vo.ReceiptSendUserVO;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_receipt_message`")
public class ZpReceiptMessage implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 发送机构：发送人所属分支机构 id，0 = 本会（总会）。
     * 只由服务端按登录身份写入，不接收前端传值（见 ReceiptMessageServiceImpl 的 insert/update 重载）。
     */
    @Column(name = "`branch_id`")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer branchId;
    /**
     * 回执标题
     */
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 回执消息内容
     */
    @Column(name = "`content_id`")
    private Long contentId;
    //cos文章链接
    @Column(name = "`content_url`")
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    @Column(name = "`link_id`")
    private Long linkId;
    @Column(name = "`attachment`")
    private String attachment;
    @Column(name = "`param_id`")
    private Long paramId;
    @Column(name = "`param_code`")
    private String paramCode;
    @Column(name = "`official_letter_template`")
    private String officialLetterTemplate;
    /**
     * 是否已发送
     */
    @Column(name = "`send_time`")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date sendTime;
    /**
     * 同SystemMessageTypeEnum
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`send_type`")
    private Integer sendType;
    /**
     * 回执需要处理的状态  2需要表决 1确认收到 3需要回复
     */
    @Column(name = "`confirm_type`")
    private Integer confirmType;
    /**
     * 回执消息发送至
     */
    @Column(name = "receipt_users")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String receiptUsers;
    @Column(name = "`deleted`")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean deleted;
    @Column(name = "`create_time`")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date createTime;
    @Column(name = "`update_time`")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date updateTime;
    @Transient
    private String content;
    @Transient
    private Integer readCount;
    @Transient
    private Integer sendCount;
    @Transient
    private String username;
    @Transient
    private Date dealTime;
    @Transient
    private String smsContent;
    @Transient
    private Long msgId;
    @Transient
    private Integer readStatus;
    @Transient
    private Integer canDeal;
    @Transient
    private String reply;
    @Transient
    private String pagePath;
    /**
     * 回执需要处理的状态  2需要表决 1确认收到 3需要回复  3.0.9可删除
     */
    @Transient
    private Integer questionnaireId;
    @Transient
    private List<ReceiptUserDto> receiptUserList;
    @Transient
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<ReceiptSendUserVO> receiptSendUserVOList;

    public boolean hasContent() {
        if (getContentId() != null && getContentId() > 0) {
            return true;
        }
        return StringUtils.isNotBlank(contentUrl);
    }

    public String articleContent() {
        return ArticleContentUtil.getFullContent(contentUrl, getShId(), getContentId(), ArticleTypeEnum.MESSAGE, getUpdateTime());
    }

    private static final long serialVersionUID = 1L;

    public Integer getQuestionnaireId() {
        return this.confirmType;
    }

    public ZpReceiptMessage() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 发送机构：发送人所属分支机构 id，0 = 本会（总会）。
     * 只由服务端按登录身份写入，不接收前端传值（见 ReceiptMessageServiceImpl 的 insert/update 重载）。
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 回执标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 回执消息内容
     */
    public Long getContentId() {
        return this.contentId;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public Long getLinkId() {
        return this.linkId;
    }

    public String getAttachment() {
        return this.attachment;
    }

    public Long getParamId() {
        return this.paramId;
    }

    public String getParamCode() {
        return this.paramCode;
    }

    public String getOfficialLetterTemplate() {
        return this.officialLetterTemplate;
    }

    /**
     * 是否已发送
     */
    public Date getSendTime() {
        return this.sendTime;
    }

    /**
     * 同SystemMessageTypeEnum
     */
    public Integer getType() {
        return this.type;
    }

    public Integer getSendType() {
        return this.sendType;
    }

    /**
     * 回执需要处理的状态  2需要表决 1确认收到 3需要回复
     */
    public Integer getConfirmType() {
        return this.confirmType;
    }

    /**
     * 回执消息发送至
     */
    public String getReceiptUsers() {
        return this.receiptUsers;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getContent() {
        return this.content;
    }

    public Integer getReadCount() {
        return this.readCount;
    }

    public Integer getSendCount() {
        return this.sendCount;
    }

    public String getUsername() {
        return this.username;
    }

    public Date getDealTime() {
        return this.dealTime;
    }

    public String getSmsContent() {
        return this.smsContent;
    }

    public Long getMsgId() {
        return this.msgId;
    }

    public Integer getReadStatus() {
        return this.readStatus;
    }

    public Integer getCanDeal() {
        return this.canDeal;
    }

    public String getReply() {
        return this.reply;
    }

    public String getPagePath() {
        return this.pagePath;
    }

    public List<ReceiptUserDto> getReceiptUserList() {
        return this.receiptUserList;
    }

    public List<ReceiptSendUserVO> getReceiptSendUserVOList() {
        return this.receiptSendUserVOList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 发送机构：发送人所属分支机构 id，0 = 本会（总会）。
     * 只由服务端按登录身份写入，不接收前端传值（见 ReceiptMessageServiceImpl 的 insert/update 重载）。
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 回执标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 回执消息内容
     */
    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    public void setParamId(final Long paramId) {
        this.paramId = paramId;
    }

    public void setParamCode(final String paramCode) {
        this.paramCode = paramCode;
    }

    public void setOfficialLetterTemplate(final String officialLetterTemplate) {
        this.officialLetterTemplate = officialLetterTemplate;
    }

    /**
     * 是否已发送
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setSendTime(final Date sendTime) {
        this.sendTime = sendTime;
    }

    /**
     * 同SystemMessageTypeEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    /**
     * 回执需要处理的状态  2需要表决 1确认收到 3需要回复
     */
    public void setConfirmType(final Integer confirmType) {
        this.confirmType = confirmType;
    }

    /**
     * 回执消息发送至
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setReceiptUsers(final String receiptUsers) {
        this.receiptUsers = receiptUsers;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setReadCount(final Integer readCount) {
        this.readCount = readCount;
    }

    public void setSendCount(final Integer sendCount) {
        this.sendCount = sendCount;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setDealTime(final Date dealTime) {
        this.dealTime = dealTime;
    }

    public void setSmsContent(final String smsContent) {
        this.smsContent = smsContent;
    }

    public void setMsgId(final Long msgId) {
        this.msgId = msgId;
    }

    public void setReadStatus(final Integer readStatus) {
        this.readStatus = readStatus;
    }

    public void setCanDeal(final Integer canDeal) {
        this.canDeal = canDeal;
    }

    public void setReply(final String reply) {
        this.reply = reply;
    }

    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    /**
     * 回执需要处理的状态  2需要表决 1确认收到 3需要回复  3.0.9可删除
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setReceiptUserList(final List<ReceiptUserDto> receiptUserList) {
        this.receiptUserList = receiptUserList;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public void setReceiptSendUserVOList(final List<ReceiptSendUserVO> receiptSendUserVOList) {
        this.receiptSendUserVOList = receiptSendUserVOList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpReceiptMessage)) return false;
        final ZpReceiptMessage other = (ZpReceiptMessage) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$paramId = this.getParamId();
        final Object other$paramId = other.getParamId();
        if (this$paramId == null ? other$paramId != null : !this$paramId.equals(other$paramId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$confirmType = this.getConfirmType();
        final Object other$confirmType = other.getConfirmType();
        if (this$confirmType == null ? other$confirmType != null : !this$confirmType.equals(other$confirmType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$readCount = this.getReadCount();
        final Object other$readCount = other.getReadCount();
        if (this$readCount == null ? other$readCount != null : !this$readCount.equals(other$readCount)) return false;
        final Object this$sendCount = this.getSendCount();
        final Object other$sendCount = other.getSendCount();
        if (this$sendCount == null ? other$sendCount != null : !this$sendCount.equals(other$sendCount)) return false;
        final Object this$msgId = this.getMsgId();
        final Object other$msgId = other.getMsgId();
        if (this$msgId == null ? other$msgId != null : !this$msgId.equals(other$msgId)) return false;
        final Object this$readStatus = this.getReadStatus();
        final Object other$readStatus = other.getReadStatus();
        if (this$readStatus == null ? other$readStatus != null : !this$readStatus.equals(other$readStatus)) return false;
        final Object this$canDeal = this.getCanDeal();
        final Object other$canDeal = other.getCanDeal();
        if (this$canDeal == null ? other$canDeal != null : !this$canDeal.equals(other$canDeal)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$paramCode = this.getParamCode();
        final Object other$paramCode = other.getParamCode();
        if (this$paramCode == null ? other$paramCode != null : !this$paramCode.equals(other$paramCode)) return false;
        final Object this$officialLetterTemplate = this.getOfficialLetterTemplate();
        final Object other$officialLetterTemplate = other.getOfficialLetterTemplate();
        if (this$officialLetterTemplate == null ? other$officialLetterTemplate != null : !this$officialLetterTemplate.equals(other$officialLetterTemplate)) return false;
        final Object this$sendTime = this.getSendTime();
        final Object other$sendTime = other.getSendTime();
        if (this$sendTime == null ? other$sendTime != null : !this$sendTime.equals(other$sendTime)) return false;
        final Object this$receiptUsers = this.getReceiptUsers();
        final Object other$receiptUsers = other.getReceiptUsers();
        if (this$receiptUsers == null ? other$receiptUsers != null : !this$receiptUsers.equals(other$receiptUsers)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$dealTime = this.getDealTime();
        final Object other$dealTime = other.getDealTime();
        if (this$dealTime == null ? other$dealTime != null : !this$dealTime.equals(other$dealTime)) return false;
        final Object this$smsContent = this.getSmsContent();
        final Object other$smsContent = other.getSmsContent();
        if (this$smsContent == null ? other$smsContent != null : !this$smsContent.equals(other$smsContent)) return false;
        final Object this$reply = this.getReply();
        final Object other$reply = other.getReply();
        if (this$reply == null ? other$reply != null : !this$reply.equals(other$reply)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$receiptUserList = this.getReceiptUserList();
        final Object other$receiptUserList = other.getReceiptUserList();
        if (this$receiptUserList == null ? other$receiptUserList != null : !this$receiptUserList.equals(other$receiptUserList)) return false;
        final Object this$receiptSendUserVOList = this.getReceiptSendUserVOList();
        final Object other$receiptSendUserVOList = other.getReceiptSendUserVOList();
        if (this$receiptSendUserVOList == null ? other$receiptSendUserVOList != null : !this$receiptSendUserVOList.equals(other$receiptSendUserVOList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpReceiptMessage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $paramId = this.getParamId();
        result = result * PRIME + ($paramId == null ? 43 : $paramId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $confirmType = this.getConfirmType();
        result = result * PRIME + ($confirmType == null ? 43 : $confirmType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $readCount = this.getReadCount();
        result = result * PRIME + ($readCount == null ? 43 : $readCount.hashCode());
        final Object $sendCount = this.getSendCount();
        result = result * PRIME + ($sendCount == null ? 43 : $sendCount.hashCode());
        final Object $msgId = this.getMsgId();
        result = result * PRIME + ($msgId == null ? 43 : $msgId.hashCode());
        final Object $readStatus = this.getReadStatus();
        result = result * PRIME + ($readStatus == null ? 43 : $readStatus.hashCode());
        final Object $canDeal = this.getCanDeal();
        result = result * PRIME + ($canDeal == null ? 43 : $canDeal.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $paramCode = this.getParamCode();
        result = result * PRIME + ($paramCode == null ? 43 : $paramCode.hashCode());
        final Object $officialLetterTemplate = this.getOfficialLetterTemplate();
        result = result * PRIME + ($officialLetterTemplate == null ? 43 : $officialLetterTemplate.hashCode());
        final Object $sendTime = this.getSendTime();
        result = result * PRIME + ($sendTime == null ? 43 : $sendTime.hashCode());
        final Object $receiptUsers = this.getReceiptUsers();
        result = result * PRIME + ($receiptUsers == null ? 43 : $receiptUsers.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $dealTime = this.getDealTime();
        result = result * PRIME + ($dealTime == null ? 43 : $dealTime.hashCode());
        final Object $smsContent = this.getSmsContent();
        result = result * PRIME + ($smsContent == null ? 43 : $smsContent.hashCode());
        final Object $reply = this.getReply();
        result = result * PRIME + ($reply == null ? 43 : $reply.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $receiptUserList = this.getReceiptUserList();
        result = result * PRIME + ($receiptUserList == null ? 43 : $receiptUserList.hashCode());
        final Object $receiptSendUserVOList = this.getReceiptSendUserVOList();
        result = result * PRIME + ($receiptSendUserVOList == null ? 43 : $receiptSendUserVOList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpReceiptMessage(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", title=" + this.getTitle() + ", contentId=" + this.getContentId() + ", contentUrl=" + this.getContentUrl() + ", linkId=" + this.getLinkId() + ", attachment=" + this.getAttachment() + ", paramId=" + this.getParamId() + ", paramCode=" + this.getParamCode() + ", officialLetterTemplate=" + this.getOfficialLetterTemplate() + ", sendTime=" + this.getSendTime() + ", type=" + this.getType() + ", sendType=" + this.getSendType() + ", confirmType=" + this.getConfirmType() + ", receiptUsers=" + this.getReceiptUsers() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", content=" + this.getContent() + ", readCount=" + this.getReadCount() + ", sendCount=" + this.getSendCount() + ", username=" + this.getUsername() + ", dealTime=" + this.getDealTime() + ", smsContent=" + this.getSmsContent() + ", msgId=" + this.getMsgId() + ", readStatus=" + this.getReadStatus() + ", canDeal=" + this.getCanDeal() + ", reply=" + this.getReply() + ", pagePath=" + this.getPagePath() + ", questionnaireId=" + this.getQuestionnaireId() + ", receiptUserList=" + this.getReceiptUserList() + ", receiptSendUserVOList=" + this.getReceiptSendUserVOList() + ")";
    }
}
