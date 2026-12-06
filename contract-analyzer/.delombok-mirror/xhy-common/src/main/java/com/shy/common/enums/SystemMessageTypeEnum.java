package com.shy.common.enums;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/18
 */
public enum SystemMessageTypeEnum {
    NEWS(1, "/pages/news/article/article?id=", "", "新闻动态", false, SmsTemplateEnum.CUSTOMIZE), ACTIVITY(2, "/pages/activity/detail/activityDetail?id=", "", "活动通知", false, SmsTemplateEnum.CUSTOMIZE), RECEIPT_MESSAGE(3, "/package-mine/pages/receipDetail/receipDetail?id=", "", "回执消息", false, SmsTemplateEnum.CUSTOMIZE), SERVICE_CONSULT(4, "/package-home/pages/memberServe/serveDetail/serveDetail", "您的咨询有了回复，可点击查看！", "服务窗口", false, SmsTemplateEnum.SERVICE_CONSULT), MEMBER_FEE_NOTICE(5, "/package-member/pages/mychamber/mychamber", "", "会费缴纳", false, SmsTemplateEnum.CUSTOMIZE), LOGIN_NOTICE(6, "", "", "登录通知", false, SmsTemplateEnum.CUSTOMIZE), SELF_SMS(7, "", "", "系统通知", false, SmsTemplateEnum.CUSTOMIZE), ACTIVITY_AUDIT(8, "/pages/activity/detail/activityDetail?id=", "您的活动报名已通过审核，点击跳转到活动详情页查看！", "活动审核", true, SmsTemplateEnum.ACTIVITY_AUDIT), ACTIVITY_AUDIT_FAIL(8, "/pages/activity/detail/activityDetail?id=", "您的活动报名审核未通过，点击跳转到活动详情页查看！", "活动审核", true, SmsTemplateEnum.ACTIVITY_AUDIT), CHAMBER_APPLY_SUCCESS_NOTICE_PAY(9, "/pages/mine/mine", "您的入会申请已通过审核！", "入会审核", false, SmsTemplateEnum.CHAMBER_JOIN_ACCEPT), CHAMBER_APPLY_SUCCESS_PAY(100, "/pages/join/memberApply/memberPay/memberPay?applyId=", "您的入会材料已通过审核，请在入会申请界面完成缴费成为会员！", "入会审核", false, SmsTemplateEnum.MEMBER_APPLY_PAY), CHAMBER_APPLY_FAIL(10, "", "您的入会申请未通过审核：#{reason}", "入会审核", false, SmsTemplateEnum.JOIN_REFUSE), SUPPLY_AUDIT_SUCCESS(11, "/package-supplydemand/pages/detail/detail?id=", "您的供求审核已通过！", "供求审核", false, SmsTemplateEnum.SUPPLY_AUDIT), SUPPLY_AUDIT_FAIL(12, "/package-supplydemand/pages/detail/detail?id=", "您的供求审核未通过，请联系秘书处咨询！", "供求审核", false, SmsTemplateEnum.SUPPLY_AUDIT), BENEFIT_CONSUME(13, "", "会员权益消费成功！", "会员权益", false, SmsTemplateEnum.CUSTOMIZE), ACTIVITY_CODE_AUDIT(14, "/pages/activity/detail/activityDetail?id=", "您的活动企业码码申领已有审核结果，点击进入我的报名查看详情！", "企业码审核", true, SmsTemplateEnum.ACTIVITY_CODE_AUDIT), QUESTIONNAIRE(15, "/pages/question/questStart/questStart?id=", "", "问卷调查", false, SmsTemplateEnum.CUSTOMIZE), VOTE(16, "/package-vote/pages/voteDetail/voteDetail?id=", "", "投票评选", false, SmsTemplateEnum.CUSTOMIZE), MY_PAYMENT(17, "/package-mine/pages/myPayInvoice/myPayInvoice", "您的发票已开好，点击查看详情！", "开票通知", true, SmsTemplateEnum.MY_PAYMENT), INFO_COLLECT_DETAIL(18, "/pages/question/questStart/questStart?type=9&id=", "", "信息收集", false, SmsTemplateEnum.CUSTOMIZE), COOPERATION_AUDIT_SUCCESS(19, "/package-supplydemand/pages/detail/detail?id=", "您的项目合作审核已通过！", "项目合作", false, SmsTemplateEnum.COOPERATION_AUDIT), COOPERATION_AUDIT_FAIL(20, "/package-supplydemand/pages/detail/detail?id=", "您的项目合作审核未通过，请联系秘书处咨询！", "项目合作", false, SmsTemplateEnum.COOPERATION_AUDIT), ACTIVITY_ADMIN_REGISTRATION(21, "/pages/activity/detail/activityDetail?id=", "邀请您参与活动，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_ADMIN_REGISTRATION), ACTIVITY_OTHER_REGISTRATION(22, "/pages/activity/detail/activityDetail?id=", "邀请您参与活动，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_OTHER_REGISTRATION), ACTIVITY_RESOURCE_ALLOCATE(23, "/pages/activity/detail/activityDetail?id=", "您有新的活动资源分配，点击前往活动页面查看详情！", "活动通知", true, SmsTemplateEnum.CUSTOMIZE), TRAINING_ADMIN_REGISTRATION(24, "/package-training/pages/content/content?id=", "邀请您参与培训，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_ADMIN_REGISTRATION), TRAINING_OTHER_REGISTRATION(25, "/package-training/pages/content/content?id=", "邀请您参与培训，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_OTHER_REGISTRATION), EXAMINATION_ADMIN_REGISTRATION(26, "/package-training/pages/examDetail/examDetail?id=", "邀请您参与考试，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_ADMIN_REGISTRATION), EXAMINATION_OTHER_REGISTRATION(27, "/package-training/pages/examDetail/examDetail?id=", "邀请您参与考试，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_OTHER_REGISTRATION), EXAMINATION_AUDIT(28, "/package-training/pages/examDetail/examDetail?id=", "您的考试报名已通过审核，点击跳转到考试详情页查看！", "报名审核", true, SmsTemplateEnum.EXAMINATION_AUDIT), EXAMINATION_AUDIT_FAIL(28, "/package-training/pages/examDetail/examDetail?id=", "您的考试报名审核未通过，点击跳转到考试详情页查看！", "报名审核", true, SmsTemplateEnum.EXAMINATION_AUDIT), TRAINING_AUDIT(29, "/package-training/pages/content/content?id=", "您的培训报名已通过审核，点击跳转到活动详情页查看！", "报名审核", true, SmsTemplateEnum.TRAINING_AUDIT), TRAINING_AUDIT_FAIL(29, "/package-training/pages/content/content?id=", "您的培训报名审核未通过，点击跳转到活动详情页查看！", "报名审核", true, SmsTemplateEnum.TRAINING_AUDIT), EDUCATION_AUDIT(30, "/package-training/pages/continueEducation/educationDetail/educationDetail?id=", "您的继续教育报名已通过审核，点击跳转详情页查看！", "报名审核", true, SmsTemplateEnum.EDUCATION_AUDIT), ALBUM_IMG(31, "/package-album/pages/albumDetail/albumDetail?gIndex=0&id=", "", "协会相册", false, SmsTemplateEnum.CUSTOMIZE), ALBUM_VIDEO(32, "/package-album/pages/albumDetail/albumDetail?gIndex=0&id=", "", "协会视频", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 逾期缴费
     */
    MEMBER_FEE_EXPIRED_NOTICE(41, "/package-member/pages/mychamber/mychamber", "", "会费缴费", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 缴费预警
     */
    MEMBER_FEE_EXPIRE_SOON_NOTICE(42, "/package-member/pages/mychamber/mychamber", "", "会费缴费", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 供求信息
     */
    SUPPLY_DEMAND(43, "/package-supplydemand/pages/detail/detail?id=", "", "供求信息", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 项目合作
     */
    PROJECT_COP(44, "/package-supplydemand/pages/detail/detail?id=", "", "项目合作", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 入驻审核
     */
    SETTLE_AUDIT(45, "", "", "入驻审核", true, SmsTemplateEnum.SETTLE_AUDIT), /**
     * 入驻审核成功
     */
    SETTLE_SUCCESS(46, "/pages/mine/mine", "您的入驻审核已通过审核！", "入驻审核", true, SmsTemplateEnum.SETTLE_SUCCESS), /**
     * 入驻审核失败
     */
    SETTLE_FAIL(47, "/pages/mine/mine", "您的入驻审核未通过审核！", "入驻审核", true, SmsTemplateEnum.SETTLE_FAIL), /**
     * 活动赠票
     */
    ACTIVITY_GIVEN_TICKET(48, "/pages/activity/detail/activityDetail?id=", "您有一份活动赠票，可在活动详情页点击我的报名查看！", "活动赠票", true, SmsTemplateEnum.ACTIVITY_GIVEN_TICKET), /**
     * 分组表决
     */
    MESSAGE_VOTE(51, "/package-vote/pages/batchResolve/batchResolve?id=", "", "议事表决", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 表决结果
     */
    MESSAGE_VOTE_DEPLOY(52, "/package-vote/pages/resolveDetail/resolveDetail?msgType=52&id=", "", "表决结果", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 项目申报审核驳回
     */
    PROJECT_DEC_REJECT(53, "", "您的项目申报材料审核未通过，可登录官网查看详情！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_REJECT), /**
     * 项目申报审核评审通过
     */
    PROJECT_DEC_PASS(54, "", "您的项目申报已通过评审，可登录官网查看详情！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_PASS), /**
     * 项目申报评审没通过
     */
    PROJECT_DEC_UN_PASS(55, "", "您的项目申报未通过评审！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_UN_PASS), /**
     * 项目申报评审拒绝申报
     */
    PROJECT_DEC_REJECT_APPLY(56, "", "您的项目申报未通过！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_REJECT_APPLY), /**
     * 证书通知
     */
    MEMBER_CERT_NOTICE(57, "/package-home/pages/certDetail/certDetail?id=", "您有新的证书，请查收！", "证书通知", true, SmsTemplateEnum.MEMBER_CERT_NOTICE), /**
     * 考试赠票
     */
    EXAM_GIVEN_TICKET(58, "/package-training/pages/examDetail/examDetail?id=", "您有一份考试赠票，可在考试详情页点击我的报名查看！", "考试赠票", true, SmsTemplateEnum.ACTIVITY_GIVEN_TICKET), /**
     * 培训赠票
     */
    TRAINING_GIVEN_TICKET(59, "/package-training/pages/content/content?id=", "您有一份课程赠票，可在课程详情页点击我的报名查看！", "培训赠票", true, SmsTemplateEnum.ACTIVITY_GIVEN_TICKET), /**
     * 证书申领发货
     */
    CERT_SHIP(60, "/package-mine/pages/myPayRecord/myPayRecord", "您申领的证书已发货，可在我的缴费页面查看快递单号！", "证书申领", true, SmsTemplateEnum.CERT_SHIP), /**
     * 展会报名成功通知
     */
    EXHIBITION_APPLY_SUCCESS(61, "/package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "您的展会申请已通过，请点击查看！", "展会报名成功", true, SmsTemplateEnum.EXHIBITION_APPLY), EXHIBITION_OTHER_REGISTRATION(62, "/package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "邀请您参与展会，点击查看展会详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_OTHER_REGISTRATION), EXHIBITION_ADMIN_REGISTRATION(62, "/package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "邀请您参与展会，点击查看展会详情！", "报名通知", true, SmsTemplateEnum.ACTIVITY_ADMIN_REGISTRATION), EXHIBITION_AUDIT(63, "/package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "您的展会报名已有审核结果，点击跳转到展会详情页查看！", "报名审核", true, SmsTemplateEnum.EXHIBITION_AUDIT), EXHIBITION_AUDIT_FAIL(63, "/package-exhibition/pages/exhibitionDetail/exhibitionDetail?id=", "您的展会报名审核未通过，点击跳转到展会详情页查看！", "报名审核", true, SmsTemplateEnum.EXHIBITION_AUDIT), FEE_NOT_RECEIVED(64, "/package-mine/pages/myPayRecord/myPayRecord", "您有一笔对公转账缴费还未到账，请及时处理", "对公转账", true, SmsTemplateEnum.FEE_NOT_RECEIVED), OFFLINE_PAY_AUDIT(65, "", "您有一笔对公转账待复核，请登录后台处理！", "系统通知", true, SmsTemplateEnum.PAY_OFFLINE_AUDIT_NOTICE), JOIN_NOTIFY(66, "", "有新的入会申请待审核，请登录后台处理！", "系统通知", true, SmsTemplateEnum.JOIN_NOTIFY), MEMBER_SHIP_PAYED(67, "", "", "系统通知", true, SmsTemplateEnum.MEMBER_SHIP), MEMBER_SERVICE_NOTICE(68, "/package-home/pages/consultDetail/consultDetail?isReply=1&id=", "您有新的服务咨询待处理，点击查看处理！", "服务咨询", true, SmsTemplateEnum.MEMBER_SERVICE_NOTICE), MEMBER_SHIP_SUCCESS(69, "", "", "系统通知", true, SmsTemplateEnum.MEMBER_SHIP_SUCCESS), BIZ_CARD_EXCHANGE_APPLY(70, "/package-mine/pages/exchangeCard/exchangeCard?messageType=70&messageId=", "交换名片消息", "名片交换", true, SmsTemplateEnum.BIZ_CARD_EXCHANGE_APPLY), BIZ_CARD_EXCHANGE_REPLY(71, "/package-mine/pages/exchangeCard/exchangeCard?messageType=71&messageId=", "交换名片回应消息", "名片交换", true, SmsTemplateEnum.BIZ_CARD_EXCHANGE_REPLY), /**
     * 证书审核通过
     */
    MEMBER_CERT_AUDIT_PASS(72, "/package-home/pages/certDetail/certDetail?id=", "您的证书审核通过！", "证书审核", true, SmsTemplateEnum.MEMBER_CERT_AUDIT_PASS), /**
     * 证书审核拒绝。self、showReject 必须写在 id 前面：消息列表把 linkId 拼在路径末尾。
     * self 用来显示重填；showReject 只让这条通知展示驳回到结束节点的原因。
     */
    MEMBER_CERT_AUDIT_REJECT(73, "/package-home/pages/certDetail/certDetail?self=1&showReject=1&id=", "您的证书审核未通过！", "证书审核", true, SmsTemplateEnum.MEMBER_CERT_AUDIT_REFUSE), TRAINING_NOTICE(74, "/package-training/pages/content/content?id=", "您有新的培训通知，点击查看活动详情！", "培训通知", true, SmsTemplateEnum.TRAINING_NOTICE), /**
     * 从业审核拒绝
     */
    PRACTITIONER_AUDIT_REJECT(75, "/package-practice/pages/practiceUserInfo/practiceUserInfo?id=", "", "从业审核", true, SmsTemplateEnum.PRACTITIONER_AUDIT_REJECT), /**
     * 从业审核拒绝
     */
    MEMBER_CERT_EXPIRED(76, "/package-home/pages/certDetail/certDetail?id=", "您的证书即将过期，点击查看证书详情！", "证书预警", true, SmsTemplateEnum.CUSTOMIZE), /**
     * 专家邀请
     */
    EXPERT_EXTRACT(77, "", "", "专家邀请", true, SmsTemplateEnum.EXPERT_EXTRACT), /**
     * 流程审核
     */
    PROCESS_AUDIT(78, "/package-approval/pages/applyTodo/applyTodo?showType=2&subjectId=", "您有新的待办事项未处理！", "流程审核", true, SmsTemplateEnum.PROCESS_AUDIT), /**
     * 流程审核
     */
    PROCESS_PASS(79, "/package-approval/pages/applyTodo/applyTodo?showType=1&subjectId=", "您的流程提交已审核通过！", "流程通过", true, SmsTemplateEnum.PROCESS_PASS), /**
     * 流程审核
     */
    PROCESS_REJECT(80, "/package-approval/pages/applyTodo/applyTodo?showType=1&subjectId=", "您的流程提交未通过", "流程驳回", true, SmsTemplateEnum.PROCESS_REJECT), /**
     * 流程审核
     */
    PAY_NOTIFY_REJECT(81, "/package-mine/pages/myPayRecord/myPayRecord?notifyId=", "您的支付凭证未通过审核，请重新上传！", "凭证驳回", true, SmsTemplateEnum.PAY_NOTIFY_REJECT), /**
     * 专家申请
     */
    EXPERT_APPLY_FAIL(82, "", "您的专家申请未通过审核：#{reason}", "专家申请", false, SmsTemplateEnum.EXPERT_JOIN_REFUSE), /**
     * 专家评审通知
     */
    EXPERT_COMMENT(83, "", "您有新的评审任务待处理，请及时前往工作台处理！", "专家评审", true, SmsTemplateEnum.EXPERT_COMMENT), /**
     * 无支付凭证通知
     */
    NO_PAY_ORDER(84, "", "您的支付凭证未上传或有误，请上传支付凭证", "无支付凭证通知", true, SmsTemplateEnum.NO_PAY_ORDER), /**
     * 任务下发通知
     */
    TASK(85, "", "您有新的任务，请点击查看处理！", "任务处理", true, SmsTemplateEnum.TASK), /**
     * 分组表决
     */
    VOTE_SINGLE(86, "/package-vote/pages/resolveDetail/resolveDetail?msgType=51&id=", "", "议事表决", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 流程抄送
     */
    PROCESS_CC(87, "/package-approval/pages/applyTodo/applyTodo?showType=4&subjectId=", "有新的流程审批抄送给您，请点击查看！", "流程抄送", true, SmsTemplateEnum.PROCESS_CC), /**
     * 选举通知
     */
    ELECTION_NOTICE(88, "/package-vote/pages/electionDetail/electionDetail?id=", "您有新的选举需要投票，点击查看详情！", "选举通知", true, SmsTemplateEnum.ELECTION_NOTICE), /**
     * 会刊通知
     */
    PERIODICAL_NOTICE(89, "/package-chamber/pages/journalDetail/journalDetail?id=", "有新的会刊上线了，点击查看详情！", "会刊通知", true, SmsTemplateEnum.PERIODICAL_NOTICE), MEMBER_CONSULT_NOTICE(90, "/package-home/pages/consultDetail/consultDetail?isReply=0&id=", "您的咨询有了回复，可点击查看！", "服务咨询", true, SmsTemplateEnum.SERVICE_CONSULT), /**
     * 论坛 回帖通知
     */
    FORUM_REPLY_NOTICE(91, "/pages/web/web?orientation=portrait&title=论坛&webUrl=", "您的帖子#{title}有新的回复，可点击查看详情！", "论坛通知", false, SmsTemplateEnum.FORUM_REPLY_NOTICE), /**
     * 项目申报-分配工作组 通知组长
     */
    PROJECT_DEC_DISPATCH_EXPERT_GROUP(92, "", "您有新的项目评审待分配，请及时前往工作台处理！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_DISPATCH_EXPERT_GROUP), /**
     * 项目申报-问询节点
     */
    PROJECT_DEC_INQUIRY_NOTICE(93, "/package-utils/pages/processForm/processForm?nodeType={nodeType}&processId={processId}&nodeId={nodeId}&formId={formId}&recordId={recordId}", "您有新的项目申报问询#{title}待处理，点击查看详情！", "项目申报", true, SmsTemplateEnum.PROJECT_DEC_INQUIRY_NOTICE), /**
     * 文件库通知
     */
    FILE(94, "/package-home/pages/fileDown/fileDown?id=", "", "文件库", false, SmsTemplateEnum.CUSTOMIZE), /**
     * 项目申报结果通知
     */
    DECLARE_RESULT_NOTICE(95, "", "", "项目申报", true, SmsTemplateEnum.CUSTOMIZE), /**
     * 劳务代开发放通知
     */
    LABOR_INVOICE_AGENCY(96, "/pages/web/web?title=代开发票&webUrl={webUrl}", "您有新的劳务代开待处理，点击查看处理!", "劳务代开", true, SmsTemplateEnum.LABOR_INVOICE_AGENCY), /**
     * 在线培训课程通知，面向所有可选通知对象开放报名入口。
     */
    TRAINING_COURSE_NOTICE(97, "/package-training/pages/content/content?id=", "", "培训通知", false, SmsTemplateEnum.TRAINING_NOTICE), /**
     * 任职申请驳回
     */
    OFFER_APPLY_FAIL(98, "", "您的任职申请未通过审核：#{reason}", "任职审核", false, SmsTemplateEnum.JOIN_REFUSE), /**
     * 退会申请驳回
     */
    MEMBER_DEPART_APPLY_FAIL(99, "", "您的退会申请未通过审核：#{reason}", "退会审核", false, SmsTemplateEnum.JOIN_REFUSE), /**
     * 报名信息更新通知：秘书处批量导入/回填报名字段（如培训时间地点、考号）后，
     * 仅通知值真正发生变化的学员；订阅消息 + 短信双通道（sendSms=true）。
     */
    SIGN_UP_FIELD_INFO_UPDATE(100, "/pages/activity/detail/activityDetail?id=", "您的报名信息已更新，点击查看活动详情！", "报名通知", true, SmsTemplateEnum.SIGN_UP_FIELD_INFO_UPDATE), /**
     * 仅 Console 站内展示，不投递短信或微信通知。
     */
    ADMIN_PRODUCT_EXPIRE(101, "", "", "产品即将到期", false, null), ADMIN_SMS_LOW(102, "", "", "短信余额不足", false, null);
    private final int type;
    private final String pagePath;
    private final String title;
    private final String tag;
    private final Boolean sendSms;
    private final SmsTemplateEnum smsEnum;

    SystemMessageTypeEnum(int type, String pagePath, String title, String tag, Boolean sendSms, SmsTemplateEnum smsEnum) {
        this.type = type;
        this.pagePath = pagePath;
        this.title = title;
        this.tag = tag;
        this.sendSms = sendSms;
        this.smsEnum = smsEnum;
    }

    public static SystemMessageTypeEnum getOtherRegisterMsgByOrderType(Integer orderType) {
        switch (orderType) {
        case 3: 
            return ACTIVITY_OTHER_REGISTRATION;
        case 5: 
            return TRAINING_OTHER_REGISTRATION;
        case 6: 
            return EXAMINATION_OTHER_REGISTRATION;
        default: 
            return EXHIBITION_OTHER_REGISTRATION;
        }
    }

    public static SystemMessageTypeEnum getAdminRegisterMsgByOrderType(Integer signType) {
        switch (signType) {
        case 1: 
            return ACTIVITY_ADMIN_REGISTRATION;
        case 2: 
            return TRAINING_ADMIN_REGISTRATION;
        case 3: 
            return EXAMINATION_ADMIN_REGISTRATION;
        default: 
            return EXHIBITION_ADMIN_REGISTRATION;
        }
    }

    public String getSmsContent() {
        return smsEnum.getTemplateContent();
    }

    public static String getPagePathByType(Integer type) {
        if (type == null) {
            return "";
        }
        for (SystemMessageTypeEnum value : values()) {
            if (value.getType() == type) {
                return value.pagePath;
            }
        }
        return "";
    }

    public static String getTagByType(Integer type) {
        if (type == null) {
            return "";
        }
        for (SystemMessageTypeEnum value : values()) {
            if (value.getType() == type) {
                return value.tag;
            }
        }
        return "";
    }

    public static SystemMessageTypeEnum getByType(Integer type) {
        if (type == null) {
            return null;
        }
        for (SystemMessageTypeEnum value : values()) {
            if (value.getType() == type) {
                return value;
            }
        }
        return null;
    }

    public int getType() {
        return this.type;
    }

    public String getPagePath() {
        return this.pagePath;
    }

    public String getTitle() {
        return this.title;
    }

    public String getTag() {
        return this.tag;
    }

    public Boolean getSendSms() {
        return this.sendSms;
    }

    public SmsTemplateEnum getSmsEnum() {
        return this.smsEnum;
    }
}
