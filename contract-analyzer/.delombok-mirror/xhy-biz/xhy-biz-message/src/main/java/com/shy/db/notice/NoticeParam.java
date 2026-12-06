package com.shy.db.notice;

import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.entity.XhyUser;

/**
 * @author lxl
 * @Description 通知参数
 * @createTime 2023年10月17日 16:31:00
 */
public class NoticeParam {
    private ChamberBo chamber;
    /**
     * 小程序openId
     */
    private String openId;
    private XhyUser user;
    /**
     * 小程序订阅消息模板
     */
    private TkSubscribeTemplate subscribeTemplate;
    /**
     * 消息通知类型
     */
    private SystemMessageTypeEnum messageType;
    /**
     * 短信/邮件内容
     */
    private VarReplaceBo varReplaceBo;
    /**
     * 密信发送方式
     * @see com.shy.db.enums.ReceiptSendTypeEnum
     */
    private Integer sendType;
    /**
     * 短信发送来源
     */
    private SmsSendSourceEnum smsSendSource;
    /**
     * 小程序跳转详情页id、即消息关联的某个具体事项的id
     */
    private Long id;
    /**
     * 服务号粉丝openId
     */
    private String mpOpenId;
    /**
     * 服务号appId
     */
    private String mpAppId;
    /**
     * 服务号模板消息id
     */
    private String mpTemplateId;

    NoticeParam(final ChamberBo chamber, final String openId, final XhyUser user, final TkSubscribeTemplate subscribeTemplate, final SystemMessageTypeEnum messageType, final VarReplaceBo varReplaceBo, final Integer sendType, final SmsSendSourceEnum smsSendSource, final Long id, final String mpOpenId, final String mpAppId, final String mpTemplateId) {
        this.chamber = chamber;
        this.openId = openId;
        this.user = user;
        this.subscribeTemplate = subscribeTemplate;
        this.messageType = messageType;
        this.varReplaceBo = varReplaceBo;
        this.sendType = sendType;
        this.smsSendSource = smsSendSource;
        this.id = id;
        this.mpOpenId = mpOpenId;
        this.mpAppId = mpAppId;
        this.mpTemplateId = mpTemplateId;
    }


    public static class NoticeParamBuilder {
        private ChamberBo chamber;
        private String openId;
        private XhyUser user;
        private TkSubscribeTemplate subscribeTemplate;
        private SystemMessageTypeEnum messageType;
        private VarReplaceBo varReplaceBo;
        private Integer sendType;
        private SmsSendSourceEnum smsSendSource;
        private Long id;
        private String mpOpenId;
        private String mpAppId;
        private String mpTemplateId;

        NoticeParamBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder chamber(final ChamberBo chamber) {
            this.chamber = chamber;
            return this;
        }

        /**
         * 小程序openId
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder openId(final String openId) {
            this.openId = openId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder user(final XhyUser user) {
            this.user = user;
            return this;
        }

        /**
         * 小程序订阅消息模板
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder subscribeTemplate(final TkSubscribeTemplate subscribeTemplate) {
            this.subscribeTemplate = subscribeTemplate;
            return this;
        }

        /**
         * 消息通知类型
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder messageType(final SystemMessageTypeEnum messageType) {
            this.messageType = messageType;
            return this;
        }

        /**
         * 短信/邮件内容
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder varReplaceBo(final VarReplaceBo varReplaceBo) {
            this.varReplaceBo = varReplaceBo;
            return this;
        }

        /**
         * 密信发送方式
         * @see com.shy.db.enums.ReceiptSendTypeEnum
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder sendType(final Integer sendType) {
            this.sendType = sendType;
            return this;
        }

        /**
         * 短信发送来源
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder smsSendSource(final SmsSendSourceEnum smsSendSource) {
            this.smsSendSource = smsSendSource;
            return this;
        }

        /**
         * 小程序跳转详情页id、即消息关联的某个具体事项的id
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * 服务号粉丝openId
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder mpOpenId(final String mpOpenId) {
            this.mpOpenId = mpOpenId;
            return this;
        }

        /**
         * 服务号appId
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder mpAppId(final String mpAppId) {
            this.mpAppId = mpAppId;
            return this;
        }

        /**
         * 服务号模板消息id
         * @return {@code this}.
         */
        public NoticeParam.NoticeParamBuilder mpTemplateId(final String mpTemplateId) {
            this.mpTemplateId = mpTemplateId;
            return this;
        }

        public NoticeParam build() {
            return new NoticeParam(this.chamber, this.openId, this.user, this.subscribeTemplate, this.messageType, this.varReplaceBo, this.sendType, this.smsSendSource, this.id, this.mpOpenId, this.mpAppId, this.mpTemplateId);
        }

        @Override
        public String toString() {
            return "NoticeParam.NoticeParamBuilder(chamber=" + this.chamber + ", openId=" + this.openId + ", user=" + this.user + ", subscribeTemplate=" + this.subscribeTemplate + ", messageType=" + this.messageType + ", varReplaceBo=" + this.varReplaceBo + ", sendType=" + this.sendType + ", smsSendSource=" + this.smsSendSource + ", id=" + this.id + ", mpOpenId=" + this.mpOpenId + ", mpAppId=" + this.mpAppId + ", mpTemplateId=" + this.mpTemplateId + ")";
        }
    }

    public static NoticeParam.NoticeParamBuilder builder() {
        return new NoticeParam.NoticeParamBuilder();
    }

    public ChamberBo getChamber() {
        return this.chamber;
    }

    /**
     * 小程序openId
     */
    public String getOpenId() {
        return this.openId;
    }

    public XhyUser getUser() {
        return this.user;
    }

    /**
     * 小程序订阅消息模板
     */
    public TkSubscribeTemplate getSubscribeTemplate() {
        return this.subscribeTemplate;
    }

    /**
     * 消息通知类型
     */
    public SystemMessageTypeEnum getMessageType() {
        return this.messageType;
    }

    /**
     * 短信/邮件内容
     */
    public VarReplaceBo getVarReplaceBo() {
        return this.varReplaceBo;
    }

    /**
     * 密信发送方式
     * @see com.shy.db.enums.ReceiptSendTypeEnum
     */
    public Integer getSendType() {
        return this.sendType;
    }

    /**
     * 短信发送来源
     */
    public SmsSendSourceEnum getSmsSendSource() {
        return this.smsSendSource;
    }

    /**
     * 小程序跳转详情页id、即消息关联的某个具体事项的id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 服务号粉丝openId
     */
    public String getMpOpenId() {
        return this.mpOpenId;
    }

    /**
     * 服务号appId
     */
    public String getMpAppId() {
        return this.mpAppId;
    }

    /**
     * 服务号模板消息id
     */
    public String getMpTemplateId() {
        return this.mpTemplateId;
    }

    public void setChamber(final ChamberBo chamber) {
        this.chamber = chamber;
    }

    /**
     * 小程序openId
     */
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setUser(final XhyUser user) {
        this.user = user;
    }

    /**
     * 小程序订阅消息模板
     */
    public void setSubscribeTemplate(final TkSubscribeTemplate subscribeTemplate) {
        this.subscribeTemplate = subscribeTemplate;
    }

    /**
     * 消息通知类型
     */
    public void setMessageType(final SystemMessageTypeEnum messageType) {
        this.messageType = messageType;
    }

    /**
     * 短信/邮件内容
     */
    public void setVarReplaceBo(final VarReplaceBo varReplaceBo) {
        this.varReplaceBo = varReplaceBo;
    }

    /**
     * 密信发送方式
     * @see com.shy.db.enums.ReceiptSendTypeEnum
     */
    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    /**
     * 短信发送来源
     */
    public void setSmsSendSource(final SmsSendSourceEnum smsSendSource) {
        this.smsSendSource = smsSendSource;
    }

    /**
     * 小程序跳转详情页id、即消息关联的某个具体事项的id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 服务号粉丝openId
     */
    public void setMpOpenId(final String mpOpenId) {
        this.mpOpenId = mpOpenId;
    }

    /**
     * 服务号appId
     */
    public void setMpAppId(final String mpAppId) {
        this.mpAppId = mpAppId;
    }

    /**
     * 服务号模板消息id
     */
    public void setMpTemplateId(final String mpTemplateId) {
        this.mpTemplateId = mpTemplateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NoticeParam)) return false;
        final NoticeParam other = (NoticeParam) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$chamber = this.getChamber();
        final Object other$chamber = other.getChamber();
        if (this$chamber == null ? other$chamber != null : !this$chamber.equals(other$chamber)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$subscribeTemplate = this.getSubscribeTemplate();
        final Object other$subscribeTemplate = other.getSubscribeTemplate();
        if (this$subscribeTemplate == null ? other$subscribeTemplate != null : !this$subscribeTemplate.equals(other$subscribeTemplate)) return false;
        final Object this$messageType = this.getMessageType();
        final Object other$messageType = other.getMessageType();
        if (this$messageType == null ? other$messageType != null : !this$messageType.equals(other$messageType)) return false;
        final Object this$varReplaceBo = this.getVarReplaceBo();
        final Object other$varReplaceBo = other.getVarReplaceBo();
        if (this$varReplaceBo == null ? other$varReplaceBo != null : !this$varReplaceBo.equals(other$varReplaceBo)) return false;
        final Object this$smsSendSource = this.getSmsSendSource();
        final Object other$smsSendSource = other.getSmsSendSource();
        if (this$smsSendSource == null ? other$smsSendSource != null : !this$smsSendSource.equals(other$smsSendSource)) return false;
        final Object this$mpOpenId = this.getMpOpenId();
        final Object other$mpOpenId = other.getMpOpenId();
        if (this$mpOpenId == null ? other$mpOpenId != null : !this$mpOpenId.equals(other$mpOpenId)) return false;
        final Object this$mpAppId = this.getMpAppId();
        final Object other$mpAppId = other.getMpAppId();
        if (this$mpAppId == null ? other$mpAppId != null : !this$mpAppId.equals(other$mpAppId)) return false;
        final Object this$mpTemplateId = this.getMpTemplateId();
        final Object other$mpTemplateId = other.getMpTemplateId();
        if (this$mpTemplateId == null ? other$mpTemplateId != null : !this$mpTemplateId.equals(other$mpTemplateId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NoticeParam;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $chamber = this.getChamber();
        result = result * PRIME + ($chamber == null ? 43 : $chamber.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $subscribeTemplate = this.getSubscribeTemplate();
        result = result * PRIME + ($subscribeTemplate == null ? 43 : $subscribeTemplate.hashCode());
        final Object $messageType = this.getMessageType();
        result = result * PRIME + ($messageType == null ? 43 : $messageType.hashCode());
        final Object $varReplaceBo = this.getVarReplaceBo();
        result = result * PRIME + ($varReplaceBo == null ? 43 : $varReplaceBo.hashCode());
        final Object $smsSendSource = this.getSmsSendSource();
        result = result * PRIME + ($smsSendSource == null ? 43 : $smsSendSource.hashCode());
        final Object $mpOpenId = this.getMpOpenId();
        result = result * PRIME + ($mpOpenId == null ? 43 : $mpOpenId.hashCode());
        final Object $mpAppId = this.getMpAppId();
        result = result * PRIME + ($mpAppId == null ? 43 : $mpAppId.hashCode());
        final Object $mpTemplateId = this.getMpTemplateId();
        result = result * PRIME + ($mpTemplateId == null ? 43 : $mpTemplateId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NoticeParam(chamber=" + this.getChamber() + ", openId=" + this.getOpenId() + ", user=" + this.getUser() + ", subscribeTemplate=" + this.getSubscribeTemplate() + ", messageType=" + this.getMessageType() + ", varReplaceBo=" + this.getVarReplaceBo() + ", sendType=" + this.getSendType() + ", smsSendSource=" + this.getSmsSendSource() + ", id=" + this.getId() + ", mpOpenId=" + this.getMpOpenId() + ", mpAppId=" + this.getMpAppId() + ", mpTemplateId=" + this.getMpTemplateId() + ")";
    }
}
