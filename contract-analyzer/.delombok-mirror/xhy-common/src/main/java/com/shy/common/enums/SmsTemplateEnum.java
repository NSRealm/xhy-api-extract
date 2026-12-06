package com.shy.common.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
public enum SmsTemplateEnum {
    CLAIM_NOTICE("认领通知", 1, "尊敬的会员您好，进入小程序登录，快速接收协会讯息，感谢您的支持！", 3, "会员", 0, false), MEMBERSHIP_FEE_TO_MEMBER("会费缴纳", 2, "尊敬的会员您好，新一年度的会费缴纳工作开始了，请您联系秘书处缴纳会费，感谢您对本会工作的支持！", 1, "会员", 0, false), BIRTHDAY_WISH("生日祝福", 3, "尊敬的#{username} 先生/女士，今天是您的生日，感谢您长久以来对本会工作的关心与支持，在这个美好的日子里，愿所有的好运与您相伴，祝您生日快乐、事事如意！", null, "会员", 0, false), JOIN_NOTIFY("入会申请", 5, "#{username}已提交入会申请成为#{jobName}，请登录管理后台查看审核。", 1, "秘书处", 1, true), JOIN_ACCEPT("入会审核通过", 6, "您的入会申请已通过审核，欢迎加入#{chamberName}！ 登录会员查看详情。", 1, "会员", 1, true), JOIN_REFUSE("入会审核未通过", 7, "您的入会申请未通过审核：#{reason}，请重新修改提交或联系秘书处寻求帮助。", 1, "会员", 1, true), MEMBER_SHIP("缴纳会费", 8, "#{username}当前会员等级为#{jobName}，已缴本年度会费#{realPay}元（应缴#{needPay}元）", 1, "秘书处", 1, true), VERIFY_CODE("验证码", 9, "您的验证码#{verifyCode}，该验证码5分钟内有效，请勿泄漏于他人！", 1, "会员", 1, false), ACTIVITY_AUDIT("活动报名审核", 10, "您报名的活动#{auditResult}审核：#{activityName}，进入小程序登录查看详情!", null, "会员", 0, false), SERVICE_CONSULT("服务窗口", 11, "您的咨询有了回复，进入小程序登录查看详情!", null, "会员", 0, false), CHAMBER_JOIN_ACCEPT("入会审核通过-缴费", 12, "您的入会申请已通过审核，欢迎加入#{chamberName}！登录小程序支付缴费会费，如有问题可联系秘书处，感谢您的支持！", 1, "会员", 1, true), CUSTOMIZE("自定义短信", 13, "", null, "会员", 0, false), PRACTITIONER_AUDIT_REJECT("从业审核", 14, "您的从业登记未通过审核，请重新填写提交！未通过原因：#{reason}", null, "会员", 0, false), COOPERATION_AUDIT("项目合作审核", 16, "您发布的项目合作#{auditResult}审核, 进入小程序登录查看详情!", null, "会员", 1, false), ACTIVITY_ADMIN_REGISTRATION("秘书处活动代报名通知", 17, "秘书处已为您代报名参加：#{activityName}，使用此号码登录微信小程序查看详情", null, "会员", 1, false), ACTIVITY_OTHER_REGISTRATION("他人活动代报名通知", 18, "尊敬的#{username}您好,#{committer}已为您代报名参加：#{activityName}，使用此号码登录微信小程序查看详情", null, "会员", 1, true), ACTIVITY_RESOURCE_ALLOCATE("活动资源分配通知", 19, "您报名参与的活动：#{activityName},有新的活动资源分配，登录微信小程序查看详情", null, "会员", 1, false), MY_PAYMENT("发票通知", 20, "您的发票已开好, 进入小程序登录查看!", null, "会员", 1, false), ACTIVITY_CODE_AUDIT("企业码审核", 21, "您的活动企业码码申领已有审核结果, 进入小程序登录查看详情!", null, "会员", 1, false), SUPPLY_AUDIT("供求审核", 22, "您发布的供求#{auditResult}审核, 进入小程序登录查看详情!", null, "会员", 1, false), MEMBER_SHIP_SUCCESS("会费缴纳成功", 23, "尊敬的#{username}，您已成功缴纳#{jobName}的会费，我们将继续为您提供优质的服务，感谢您的支持！", null, "会员", 1, false), SETTLE_AUDIT("商会入驻审核", 24, "#{username}已提交入驻申请，请登录管理后台查看审核！", null, "秘书处", 1, true), SETTLE_SUCCESS("入驻审核通过", 25, "您的入驻申请已通过审核，进入小程序使用相关功能！", null, "会员", 1, false), SETTLE_FAIL("入驻审核失败", 26, "您的入驻申请未通过审核，进入小程序重新修改提交或联系秘书处寻求帮助！", null, "会员", 1, false), ACTIVITY_GIVEN_TICKET("活动赠票", 27, "您有一份活动赠票，进入小程序登录后查看详情！", null, "会员", 1, false), PROJECT_DEC_REJECT("项目申报", 28, "您提交的项目申报材料被驳回，可登录官网查看详情！", null, "会员", 1, false), PROJECT_DEC_PASS("项目申报", 29, "您提交的项目申报已通过评审，可登录官网查看详情！", null, "会员", 1, false), PROJECT_DEC_UN_PASS("项目申报", 30, "您提交的项目申报未通过评审，进入小程序登录后查看详情！", null, "会员", 1, false), PROJECT_DEC_REJECT_APPLY("项目申报", 31, "您提交的项目申报被拒绝，进入小程序登录后查看详情！", null, "会员", 1, false), EXAMINATION_AUDIT("考试报名审核", 32, "您的考试报名#{auditResult}审核,进入小程序登录查看详情!", null, "会员", 0, false), TRAINING_AUDIT("培训报名审核", 33, "您的培训报名#{auditResult}审核,进入小程序登录查看详情!", null, "会员", 0, false), MEMBER_CERT_NOTICE("证书通知", 34, "您有新的证书, 进入小程序登录查看详情!", null, "会员", 0, false), PAY_OFFLINE_AUDIT_NOTICE("对公转账待审核通知", 35, "您有一笔对公转账待复核，请登录后台处理！", null, "秘书处", 0, true), CERT_SHIP("证书通知", 36, "您申领的证书已寄出, 进入小程序登录查看!", null, "会员", 1, false), EXHIBITION_APPLY("展会申请", 37, "您的展会申请已有结果,进入小程序登录查看详情!", null, "会员", 0, false), EXHIBITION_AUDIT("展会报名审核", 38, "您的展会报名#{auditResult}审核, 进入小程序登录查看详情!", null, "会员", 0, false), FEE_NOT_RECEIVED("缴费未确认到账", 39, "您的对公转账缴费还未到账，请及时转账并上传付款截图", null, "会员", 0, false), MEMBER_CERT_AUDIT_PASS("证书审核通过", 40, "您的证书已通过审核, 进入小程序登录查看!", 1, "会员", 1, true), MEMBER_CERT_AUDIT_REFUSE("证书审核未通过", 41, "您的证书未通过审核：#{reason}，请重新修改提交或联系秘书处寻求帮助。", 1, "会员", 1, true), TRAINING_NOTICE("培训通知", 42, "您有新的培训通知, 进入小程序登录查看详情!", null, "会员", 0, false), MEMBER_APPLY_PAY("入会待缴费", 43, "您的入会材料已通过审核，登录#{chamberName}小程序进行缴费！", null, "会员", 0, false), EXPERT_EXTRACT("专家邀请", 44, "您有一份专家邀请, 进入小程序登录查看详情！", null, "会员", 0, false), PROCESS_AUDIT("流程审核", 45, "您有一个新的待处理任务，进入小程序登录查看处理！！", null, "会员", 0, false), PROCESS_PASS("流程通过", 46, "您的申请已通过，进入小程序登录查看！！", null, "会员", 0, false), PROCESS_REJECT("流程驳回", 47, "您的申请未通过，进入小程序登录查看！！", null, "会员", 0, false), PAY_NOTIFY_REJECT("凭证驳回", 48, "您的支付凭证未通过审核，请重新上传，进入小程序登录查看处理！！", null, "会员", 0, false), EXPERT_JOIN_REFUSE("专家申请未通过", 49, "您的专家申请未通过：#{reason}，请重新修改提交或联系秘书处寻求帮助。", 1, "会员", 1, true), EXPERT_COMMENT("专家评审", 50, "您有新的评审任务待处理，请及时前往工作台处理！", 1, "会员", 1, true), ADMIN_AUDIT("管理员审核", 51, "您有新的审核任务，请进入秘书处工作台处理!", 1, "会员", 1, true), NO_PAY_ORDER("无支付凭证通知", 52, "您的支付凭证未上传或有误，请重新上传，进入小程序登录查看处理！", null, "会员", 0, false), TASK("任务通知", 53, "您有任务还未处理，进入小程序登录查看!", null, "会员", 0, false), PROCESS_CC("流程抄送", 54, "有新的流程审批抄送给您，进入小程序登录查看处理！", null, "会员", 0, false), BIZ_CARD_EXCHANGE_APPLY("交换名片消息", 55, "#{username}申请与您交换名片，进入小程序处理！", null, "会员", 0, false), BIZ_CARD_EXCHANGE_REPLY("交换名片回应消息", 56, "#{username}已同意您的名片交换请求，进入小程序查看！", null, "会员", 0, false), ELECTION_NOTICE("选举通知", 57, "您有新的选举需要投票，进入小程序登录查看处理！", 1, "会员", 0, false), PERIODICAL_NOTICE("会刊通知", 58, "有新的会刊上线了，进入小程序登录查看！", 1, "会员", 0, false), MEMBER_SERVICE_NOTICE("服务咨询", 59, "您有新的服务咨询待处理，进入小程序登录查看详情!", null, "会员", 0, false), FORUM_REPLY_NOTICE("论坛通知", 60, "您的帖子有新的回复，进入小程序登录查看详情!", null, "会员", 0, false), PROJECT_DEC_DISPATCH_EXPERT_GROUP("项目申报", 61, "您有新的项目评审待分配，请及时前往工作台处理！", null, "会员", 0, false), PROJECT_DEC_INQUIRY_NOTICE("项目申报", 62, "您有新的项目申报问询待处理，请及时前往工作台处理！", null, "会员", 0, false), EDUCATION_AUDIT("继续教育报名审核", 63, "您的继续教育报名#{auditResult}审核, 进入小程序登录查看详情!", null, "会员", 0, false), LABOR_INVOICE_AGENCY("劳务代开", 64, "您有新的劳务代开待处理，进入小程序登录查看详情!", null, "会员", 0, false), /**
     * 报名信息更新通知：秘书处批量导入/回填报名字段（培训时间地点、考号等）后通知学员。
     */
    SIGN_UP_FIELD_INFO_UPDATE("报名信息更新", 65, "您报名的活动：#{activityName}，报名信息已更新，进入小程序登录查看详情!", null, "会员", 1, false);
    private final String typeName;
    private final Integer type;
    private final String templateContent;
    private final Integer costCount;
    private final String receiver;
    private final Integer overdraft;
    private int sendStatus;
    /**
     * 通过小程序用户自动发送的短信，或入会审核等，当短信余额不足时，不发送短信
     */
    private final Boolean unnecessarySend;

    SmsTemplateEnum(String typeName, Integer type, String templateContent, Integer costCount, String receiver, Integer overdraft, Boolean unnecessarySend) {
        this.typeName = typeName;
        this.type = type;
        this.templateContent = templateContent;
        this.costCount = costCount;
        this.receiver = receiver;
        this.overdraft = overdraft;
        this.unnecessarySend = unnecessarySend;
    }

    public Integer getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(Integer sendStatus) {
        this.sendStatus = sendStatus;
    }

    public static List<SmsTemplateEnum> getAll() {
        SmsTemplateEnum[] templateEnums = SmsTemplateEnum.values();
        return Arrays.stream(templateEnums).collect(Collectors.toList());
    }

    public Integer getCostCount() {
        return costCount == null ? 1 : costCount;
    }

    public static SmsTemplateEnum getEnumByType(Integer type) {
        for (SmsTemplateEnum value : SmsTemplateEnum.values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return CLAIM_NOTICE;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Integer getType() {
        return this.type;
    }

    public String getTemplateContent() {
        return this.templateContent;
    }

    public String getReceiver() {
        return this.receiver;
    }

    public Integer getOverdraft() {
        return this.overdraft;
    }

    /**
     * 通过小程序用户自动发送的短信，或入会审核等，当短信余额不足时，不发送短信
     */
    public Boolean getUnnecessarySend() {
        return this.unnecessarySend;
    }
}
