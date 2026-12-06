package com.shy.db.entity;

import cn.hutool.http.HttpUtil;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.ArticleContentUtil;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Table(name = "`zp_message_config`")
public class ZpMessageConfig implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 发送事项
     */
    @Column(name = "`msg_desc`")
    private String msgDesc;
    /**
     * 触发条件
     */
    @Column(name = "`msg_rule`")
    private String msgRule;
    @Column(name = "`msg_rule_days`")
    private Integer msgRuleDays;
    /**
     * 类型
     */
    @Column(name = "`msg_type`")
    private Short msgType;
    /**
     * 1 秘信  2 短信  3 微信
     */
    @Column(name = "`send_type`")
    private Integer sendType;
    /**
     * 是否自动发送
     */
    @Column(name = "`auto_send`")
    private Boolean autoSend;
    /**
     * 消息模板
     */
    @Column(name = "`msg_template`")
    private String msgTemplate;
    /**
     * 发送对象类型 1 代表人 3 联络人 0 代表人和联络人
     */
    @Column(name = "`send_to`")
    private Integer sendTo;
    /**
     * 生日短信发送对象 1 会员 2 有会籍的任职人员
     */
    @Column(name = "`birthday_send_target`")
    private Integer birthdaySendTarget;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public String getMsgTemplate() {
        return ArticleContentUtil.getContent(msgTemplate);
    }

    public ZpMessageConfig() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 发送事项
     */
    public String getMsgDesc() {
        return this.msgDesc;
    }

    /**
     * 触发条件
     */
    public String getMsgRule() {
        return this.msgRule;
    }

    public Integer getMsgRuleDays() {
        return this.msgRuleDays;
    }

    /**
     * 类型
     */
    public Short getMsgType() {
        return this.msgType;
    }

    /**
     * 1 秘信  2 短信  3 微信
     */
    public Integer getSendType() {
        return this.sendType;
    }

    /**
     * 是否自动发送
     */
    public Boolean getAutoSend() {
        return this.autoSend;
    }

    /**
     * 发送对象类型 1 代表人 3 联络人 0 代表人和联络人
     */
    public Integer getSendTo() {
        return this.sendTo;
    }

    /**
     * 生日短信发送对象 1 会员 2 有会籍的任职人员
     */
    public Integer getBirthdaySendTarget() {
        return this.birthdaySendTarget;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 发送事项
     */
    public void setMsgDesc(final String msgDesc) {
        this.msgDesc = msgDesc;
    }

    /**
     * 触发条件
     */
    public void setMsgRule(final String msgRule) {
        this.msgRule = msgRule;
    }

    public void setMsgRuleDays(final Integer msgRuleDays) {
        this.msgRuleDays = msgRuleDays;
    }

    /**
     * 类型
     */
    public void setMsgType(final Short msgType) {
        this.msgType = msgType;
    }

    /**
     * 1 秘信  2 短信  3 微信
     */
    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    /**
     * 是否自动发送
     */
    public void setAutoSend(final Boolean autoSend) {
        this.autoSend = autoSend;
    }

    /**
     * 消息模板
     */
    public void setMsgTemplate(final String msgTemplate) {
        this.msgTemplate = msgTemplate;
    }

    /**
     * 发送对象类型 1 代表人 3 联络人 0 代表人和联络人
     */
    public void setSendTo(final Integer sendTo) {
        this.sendTo = sendTo;
    }

    /**
     * 生日短信发送对象 1 会员 2 有会籍的任职人员
     */
    public void setBirthdaySendTarget(final Integer birthdaySendTarget) {
        this.birthdaySendTarget = birthdaySendTarget;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMessageConfig)) return false;
        final ZpMessageConfig other = (ZpMessageConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$msgRuleDays = this.getMsgRuleDays();
        final Object other$msgRuleDays = other.getMsgRuleDays();
        if (this$msgRuleDays == null ? other$msgRuleDays != null : !this$msgRuleDays.equals(other$msgRuleDays)) return false;
        final Object this$msgType = this.getMsgType();
        final Object other$msgType = other.getMsgType();
        if (this$msgType == null ? other$msgType != null : !this$msgType.equals(other$msgType)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$autoSend = this.getAutoSend();
        final Object other$autoSend = other.getAutoSend();
        if (this$autoSend == null ? other$autoSend != null : !this$autoSend.equals(other$autoSend)) return false;
        final Object this$sendTo = this.getSendTo();
        final Object other$sendTo = other.getSendTo();
        if (this$sendTo == null ? other$sendTo != null : !this$sendTo.equals(other$sendTo)) return false;
        final Object this$birthdaySendTarget = this.getBirthdaySendTarget();
        final Object other$birthdaySendTarget = other.getBirthdaySendTarget();
        if (this$birthdaySendTarget == null ? other$birthdaySendTarget != null : !this$birthdaySendTarget.equals(other$birthdaySendTarget)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$msgDesc = this.getMsgDesc();
        final Object other$msgDesc = other.getMsgDesc();
        if (this$msgDesc == null ? other$msgDesc != null : !this$msgDesc.equals(other$msgDesc)) return false;
        final Object this$msgRule = this.getMsgRule();
        final Object other$msgRule = other.getMsgRule();
        if (this$msgRule == null ? other$msgRule != null : !this$msgRule.equals(other$msgRule)) return false;
        final Object this$msgTemplate = this.getMsgTemplate();
        final Object other$msgTemplate = other.getMsgTemplate();
        if (this$msgTemplate == null ? other$msgTemplate != null : !this$msgTemplate.equals(other$msgTemplate)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMessageConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $msgRuleDays = this.getMsgRuleDays();
        result = result * PRIME + ($msgRuleDays == null ? 43 : $msgRuleDays.hashCode());
        final Object $msgType = this.getMsgType();
        result = result * PRIME + ($msgType == null ? 43 : $msgType.hashCode());
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $autoSend = this.getAutoSend();
        result = result * PRIME + ($autoSend == null ? 43 : $autoSend.hashCode());
        final Object $sendTo = this.getSendTo();
        result = result * PRIME + ($sendTo == null ? 43 : $sendTo.hashCode());
        final Object $birthdaySendTarget = this.getBirthdaySendTarget();
        result = result * PRIME + ($birthdaySendTarget == null ? 43 : $birthdaySendTarget.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $msgDesc = this.getMsgDesc();
        result = result * PRIME + ($msgDesc == null ? 43 : $msgDesc.hashCode());
        final Object $msgRule = this.getMsgRule();
        result = result * PRIME + ($msgRule == null ? 43 : $msgRule.hashCode());
        final Object $msgTemplate = this.getMsgTemplate();
        result = result * PRIME + ($msgTemplate == null ? 43 : $msgTemplate.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMessageConfig(id=" + this.getId() + ", shId=" + this.getShId() + ", msgDesc=" + this.getMsgDesc() + ", msgRule=" + this.getMsgRule() + ", msgRuleDays=" + this.getMsgRuleDays() + ", msgType=" + this.getMsgType() + ", sendType=" + this.getSendType() + ", autoSend=" + this.getAutoSend() + ", msgTemplate=" + this.getMsgTemplate() + ", sendTo=" + this.getSendTo() + ", birthdaySendTarget=" + this.getBirthdaySendTarget() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
