package com.shy.common.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 批量发送短信入参（**公共字段外提 + 逐行只带收件人标识**）。
 * <p>
 * 改造原因（2026-10-08，导入 1000 人发送报**验签失败**）：原形态把整份收件人明细塞在
 * `userInfoList` 里，且每行重复携带全批一致的 `shId/type/content/sendType/userName` —— Excel 导入还要
 * 逐行带上整行表格列（`excelFieldMap`），1000 行就是 MB 级 body；超过 nginx/容器 body 限制被截断后，
 * 服务端算出的 sign 与前端不一致 → 验签失败。
 * <p>
 * 现形态：**全批一致的字段提到外层**，逐行只保留真正会变的收件人标识；Excel 导入路径改为传批次号
 * （解析结果在导入时已暂存在服务端，见 `SmsImportBatchStore`），前端不再回传表格行数据。
 * **不保留旧字段的兼容分支**（需求方口径）。
 * <p>
 * 服务端还原明细时会覆盖前端可能传的展示字段（姓名/职务按用户与会籍回查），所以这里不再重复携带。
 */
public class SmsRecordForSendDto implements Serializable {
    /**
     * 协会 id（全批一致；服务端仍会与登录态校验）
     */
    private Integer shId;
    /**
     * 短信类型（与改造前逐行传的 type 同义，如 13=短信通知）
     */
    private Integer type;
    /**
     * 短信内容（全批一致；支持模板占位符，由服务端按收件人替换）
     */
    private String content;
    /**
     * 发送方式（仅短信 / 短信+微信…；与改造前逐行传的 sendType 同义）
     */
    private Integer sendType;
    /**
     * 活动 id（全批一致，选填）。
     * <p>会议排桌等按活动维度发的通知需要它：服务端解析 `#{tableName}`/`#{groupNo}` 时按资源维度取数
     * （改动前是逐行携带，服务端只取首行，本质上就是请求级参数）。
     */
    private Integer activityId;
    /**
     * 活动资源 id（全批一致，选填）。
     * <p>同 {@link #activityId}，活动资源（分组桌号）维度发通知时传。
     */
    private Integer resourceId;
    /**
     * 收件人（必填，每行只放逐行差异字段）：
     * <ul>
     *     <li>{@link Recipient#userId}：系统内用户，服务端据此回查姓名/职务/公司；</li>
     *     <li>{@link Recipient#mobile}：不在系统内的人、表格导入的人 —— 服务端按手机号补建用户后再发；</li>
     *     <li>{@link Recipient#memberId}/{@link Recipient#offerId}：会籍/任职上下文，逐行会变，必须带上
     *         （服务端不再按 userId 回查该上下文，缺了就取不到职务）。</li>
     * </ul>
     */
    private List<Recipient> recipients;
    /**
     * 导入批次号（Excel 导入路径必传）。
     * <p>导入接口 `uploadSmsTemplate` 出参返回；带它时服务端从暂存名单里按手机号取回该行的表格列
     * （`excelFieldMap`），用于替换 `#{列名}` 占位符。
     * <p><b>注意</b>：这是「Excel 导入暂存名单」的批次号，与短信批次（zp_sms_batch）不是一回事。
     */
    private String batchId;
    /**
     * 本次是否为「消息发送页手动群发」（选填，true 才落短信批次）。
     * <p>为什么需要这个标记：通讯录单人提醒（smsDialog）与群发页共用 `/sms/foreach_notice`，
     * 按接口或收件人数都无法可靠区分（群发给 1 个人会漏记、单人提醒给多人又不准）；
     * 未升级的 console 不传该字段 → 不落批次，发送行为与改造前完全一致（安全降级）。</p>
     */
    private Boolean groupSend;
    private static final long serialVersionUID = 1L;


    /**
     * 单个收件人标识：只放逐行的差异字段，全批一致的字段一律走外层
     */
    public static class Recipient implements Serializable {
        /** 用户 id（系统内用户传；与 mobile 至少有一个） */
        private Long userId;
        /** 手机号（未入系统的导入人员/选中的人只有明文手机号时传；掩码手机号不要传） */
        private String mobile;
        /** 会籍 id（会员维度发送时带；服务端不再按 userId 回查该上下文） */
        private Long memberId;
        /** 任职 id（任职维度发送时带） */
        private Long offerId;
        private static final long serialVersionUID = 1L;

        public Recipient() {
        }

        public Long getUserId() {
            return this.userId;
        }

        public String getMobile() {
            return this.mobile;
        }

        public Long getMemberId() {
            return this.memberId;
        }

        public Long getOfferId() {
            return this.offerId;
        }

        public void setUserId(final Long userId) {
            this.userId = userId;
        }

        public void setMobile(final String mobile) {
            this.mobile = mobile;
        }

        public void setMemberId(final Long memberId) {
            this.memberId = memberId;
        }

        public void setOfferId(final Long offerId) {
            this.offerId = offerId;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SmsRecordForSendDto.Recipient)) return false;
            final SmsRecordForSendDto.Recipient other = (SmsRecordForSendDto.Recipient) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$userId = this.getUserId();
            final Object other$userId = other.getUserId();
            if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
            final Object this$memberId = this.getMemberId();
            final Object other$memberId = other.getMemberId();
            if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
            final Object this$offerId = this.getOfferId();
            final Object other$offerId = other.getOfferId();
            if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
            final Object this$mobile = this.getMobile();
            final Object other$mobile = other.getMobile();
            if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SmsRecordForSendDto.Recipient;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $userId = this.getUserId();
            result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
            final Object $memberId = this.getMemberId();
            result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
            final Object $offerId = this.getOfferId();
            result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
            final Object $mobile = this.getMobile();
            result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SmsRecordForSendDto.Recipient(userId=" + this.getUserId() + ", mobile=" + this.getMobile() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ")";
        }
    }

    public SmsRecordForSendDto() {
    }

    /**
     * 协会 id（全批一致；服务端仍会与登录态校验）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 短信类型（与改造前逐行传的 type 同义，如 13=短信通知）
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 短信内容（全批一致；支持模板占位符，由服务端按收件人替换）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 发送方式（仅短信 / 短信+微信…；与改造前逐行传的 sendType 同义）
     */
    public Integer getSendType() {
        return this.sendType;
    }

    /**
     * 活动 id（全批一致，选填）。
     * <p>会议排桌等按活动维度发的通知需要它：服务端解析 `#{tableName}`/`#{groupNo}` 时按资源维度取数
     * （改动前是逐行携带，服务端只取首行，本质上就是请求级参数）。
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 活动资源 id（全批一致，选填）。
     * <p>同 {@link #activityId}，活动资源（分组桌号）维度发通知时传。
     */
    public Integer getResourceId() {
        return this.resourceId;
    }

    /**
     * 收件人（必填，每行只放逐行差异字段）：
     * <ul>
     *     <li>{@link Recipient#userId}：系统内用户，服务端据此回查姓名/职务/公司；</li>
     *     <li>{@link Recipient#mobile}：不在系统内的人、表格导入的人 —— 服务端按手机号补建用户后再发；</li>
     *     <li>{@link Recipient#memberId}/{@link Recipient#offerId}：会籍/任职上下文，逐行会变，必须带上
     *         （服务端不再按 userId 回查该上下文，缺了就取不到职务）。</li>
     * </ul>
     */
    public List<Recipient> getRecipients() {
        return this.recipients;
    }

    /**
     * 导入批次号（Excel 导入路径必传）。
     * <p>导入接口 `uploadSmsTemplate` 出参返回；带它时服务端从暂存名单里按手机号取回该行的表格列
     * （`excelFieldMap`），用于替换 `#{列名}` 占位符。
     * <p><b>注意</b>：这是「Excel 导入暂存名单」的批次号，与短信批次（zp_sms_batch）不是一回事。
     */
    public String getBatchId() {
        return this.batchId;
    }

    /**
     * 本次是否为「消息发送页手动群发」（选填，true 才落短信批次）。
     * <p>为什么需要这个标记：通讯录单人提醒（smsDialog）与群发页共用 `/sms/foreach_notice`，
     * 按接口或收件人数都无法可靠区分（群发给 1 个人会漏记、单人提醒给多人又不准）；
     * 未升级的 console 不传该字段 → 不落批次，发送行为与改造前完全一致（安全降级）。</p>
     */
    public Boolean getGroupSend() {
        return this.groupSend;
    }

    /**
     * 协会 id（全批一致；服务端仍会与登录态校验）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 短信类型（与改造前逐行传的 type 同义，如 13=短信通知）
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 短信内容（全批一致；支持模板占位符，由服务端按收件人替换）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 发送方式（仅短信 / 短信+微信…；与改造前逐行传的 sendType 同义）
     */
    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    /**
     * 活动 id（全批一致，选填）。
     * <p>会议排桌等按活动维度发的通知需要它：服务端解析 `#{tableName}`/`#{groupNo}` 时按资源维度取数
     * （改动前是逐行携带，服务端只取首行，本质上就是请求级参数）。
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 活动资源 id（全批一致，选填）。
     * <p>同 {@link #activityId}，活动资源（分组桌号）维度发通知时传。
     */
    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * 收件人（必填，每行只放逐行差异字段）：
     * <ul>
     *     <li>{@link Recipient#userId}：系统内用户，服务端据此回查姓名/职务/公司；</li>
     *     <li>{@link Recipient#mobile}：不在系统内的人、表格导入的人 —— 服务端按手机号补建用户后再发；</li>
     *     <li>{@link Recipient#memberId}/{@link Recipient#offerId}：会籍/任职上下文，逐行会变，必须带上
     *         （服务端不再按 userId 回查该上下文，缺了就取不到职务）。</li>
     * </ul>
     */
    public void setRecipients(final List<Recipient> recipients) {
        this.recipients = recipients;
    }

    /**
     * 导入批次号（Excel 导入路径必传）。
     * <p>导入接口 `uploadSmsTemplate` 出参返回；带它时服务端从暂存名单里按手机号取回该行的表格列
     * （`excelFieldMap`），用于替换 `#{列名}` 占位符。
     * <p><b>注意</b>：这是「Excel 导入暂存名单」的批次号，与短信批次（zp_sms_batch）不是一回事。
     */
    public void setBatchId(final String batchId) {
        this.batchId = batchId;
    }

    /**
     * 本次是否为「消息发送页手动群发」（选填，true 才落短信批次）。
     * <p>为什么需要这个标记：通讯录单人提醒（smsDialog）与群发页共用 `/sms/foreach_notice`，
     * 按接口或收件人数都无法可靠区分（群发给 1 个人会漏记、单人提醒给多人又不准）；
     * 未升级的 console 不传该字段 → 不落批次，发送行为与改造前完全一致（安全降级）。</p>
     */
    public void setGroupSend(final Boolean groupSend) {
        this.groupSend = groupSend;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SmsRecordForSendDto)) return false;
        final SmsRecordForSendDto other = (SmsRecordForSendDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$groupSend = this.getGroupSend();
        final Object other$groupSend = other.getGroupSend();
        if (this$groupSend == null ? other$groupSend != null : !this$groupSend.equals(other$groupSend)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$recipients = this.getRecipients();
        final Object other$recipients = other.getRecipients();
        if (this$recipients == null ? other$recipients != null : !this$recipients.equals(other$recipients)) return false;
        final Object this$batchId = this.getBatchId();
        final Object other$batchId = other.getBatchId();
        if (this$batchId == null ? other$batchId != null : !this$batchId.equals(other$batchId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SmsRecordForSendDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $groupSend = this.getGroupSend();
        result = result * PRIME + ($groupSend == null ? 43 : $groupSend.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $recipients = this.getRecipients();
        result = result * PRIME + ($recipients == null ? 43 : $recipients.hashCode());
        final Object $batchId = this.getBatchId();
        result = result * PRIME + ($batchId == null ? 43 : $batchId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SmsRecordForSendDto(shId=" + this.getShId() + ", type=" + this.getType() + ", content=" + this.getContent() + ", sendType=" + this.getSendType() + ", activityId=" + this.getActivityId() + ", resourceId=" + this.getResourceId() + ", recipients=" + this.getRecipients() + ", batchId=" + this.getBatchId() + ", groupSend=" + this.getGroupSend() + ")";
    }
}
