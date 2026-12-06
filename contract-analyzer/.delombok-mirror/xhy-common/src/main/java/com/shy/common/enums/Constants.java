package com.shy.common.enums;

import cn.hutool.core.date.DateUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Constants {

    public static final String STANDARD_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String STANDARD_DATE_FORMAT = "yyyy-MM-dd";

    public static final String REDIS_SMS_CODE_PREFIX = "sms_code:";

    public static final String MINA_VERIFY_CODE_ERROR = "MINA_VERIFY_CODE_ERROR:";

    public static final String REDIS_EMAIL_CODE_PREFIX = "email_code:";

    public static final String SMS_SIGN = "【协会易】";

    public static final String PROVIDER_VERIFY_CODE = "provider_verify_code:";

    public static final String MATERIAL_SYNC = "material_sync:";

    public static final String BATCH_GET_ARTICLE = "batch_get_article:";

    public static final String WX_LOGIN_SESSION_KEY = "wx_login_session_key:";

    public static final String OPEN_TICKET = "open_ticket:";

    public static final String WX_ADMIN_TICKET = "wx_admin_ticket:";

    /**
     * 租户线上发布版本 Redis 快照 key 前缀（DB 权威：zp_chamber_version.release_version，
     * 由发布/回退动作与启动刷新任务写入；签名验签与登录版本阈值只读该快照，不查库）
     */
    public static final String MINA_RELEASE_VERSION = "mina_release_version:";

    /**
     * token 签名/新协议启用的最低线上发布版本：达到该版本后 token 验签、
     * loginInfo 509 拒绝、authNew 509 拒绝均一刀切生效（老客户端升级前不可用）
     */
    public static final String MINA_TOKEN_SIGN_VERSION = "5.8";

    /**
     * 「新登录态协议」启用的最低小程序版本：达到该版本后，状态 B（游客需登录）返回 449，
     * 客户端据此弹窗引导授权登录；低于该版本回落 401「登录过期！」，保留老客户端
     * 「重新登录」→ 登录页的既有链路，保证行为不退化。
     * <p>
     * 注：状态 A（未携带 token）最终未使用 448，而是与 token 失效统一返回 401
     * （客户端动作一致：静默重登 + 重放），448 目前已无任何抛出点，客户端不再处理该码。
     * 见 docs/design/2026-09-11-小程序登录态与异常码整理.md §4、mina/utils/errno.js 码表
     */
    public static final String NEED_LOGIN_MIN_VERSION = "5.9";

    public static final String MSG_VAR_VERIFY_CODE = "#{verifyCode}";
    public static final String MSG_VAR_USERNAME = "#{username}";
    public static final String MSG_VAR_PASSWORD = "#{password}";
    public static final String MSG_VAR_COMPANY = "#{companyName}";
    public static final String MSG_VAR_JOB_NAME = "#{jobName}";
    /** 短信任职变量：最高在任任职职务名 */
    public static final String MSG_VAR_OFFER_JOB_NAME = "#{offerJobName}";
    public static final String MSG_VAR_SKIP_LINK = "#{link}";

    public static final String MSG_VAR_MEMBER_FEE = "#{memberFee}";
    public static final String MSG_VAR_CREATE_TIME = "#{createTime}";
    public static final String MSG_VAR_RESOURCE_TABLE_NAME = "#{tableName}";
    public static final String MSG_VAR_RESOURCE_GROUP_NO = "#{groupNo}";

    public static final String MSG_VAR_SUBJECT_NAME = "#{subjectName}";
    public static final String MSG_VAR_CERT = "#{certName}";
    public static final String MSG_VAR_EXPIRE_DATE = "#{expireDate}";
    public static final String IMG_VIEW_PARAM = "?imageView2/2/w/2000|imageMogr2/auto-orient";

    public static final String VERIFY_ERR_COUNT_ADMIN = "VERIFY_ERR_COUNT_ADMIN:";

    public static final String VERIFY_ERR_COUNT_MMS = "VERIFY_ERR_COUNT_MMS:";

    public static final String VERIFY_CODE = "verify_code:";

    public static final String MOBILE_LOCK_ADMIN = "MOBILE_LOCK_ADMIN:";

    public static final String MOBILE_LOCK_MMS = "MOBILE_LOCK_MMS:";

    public static final String PASSWORD_TRY_COUNT = "password_try_count:";

    /** MMS 手机号密码错误计数/锁定：与单位密码、短信锁分开，避免互相影响 */
    public static final String MMS_MOBILE_PASSWORD_TRY_COUNT = "MMS_MOBILE_PASSWORD_TRY_COUNT:";
    public static final String MMS_MOBILE_PASSWORD_LOCK = "MMS_MOBILE_PASSWORD_LOCK:";

    /** 邮箱验证码错误计数/锁定：MMS 与会员端分开，避免一个端把另一个端锁住 */
    public static final String EMAIL_VERIFY_ERR_COUNT_MMS = "EMAIL_VERIFY_ERR_COUNT_MMS:";
    public static final String EMAIL_LOCK_MMS = "EMAIL_LOCK_MMS:";
    public static final String EMAIL_VERIFY_ERR_COUNT_MEMBER = "EMAIL_VERIFY_ERR_COUNT_MEMBER:";
    public static final String EMAIL_LOCK_MEMBER = "EMAIL_LOCK_MEMBER:";

    public static final MediaType APPLICATION_JSON_UTF8 = new MediaType("application", "json", StandardCharsets.UTF_8);

    public static final String WEB_DOMAIN_MAPPING = "WEB_DOMAIN_MAPPING:";
    public static final String WEB_DOMAIN_MAPPING_SETTING = "WEB_DOMAIN_MAPPING_SETTING:";

    public static final String PC_WEB_NAVIGATION = "PC_WEB_NAVIGATION:";

    public static final String PC_WEB_SETTINGS = "PC_WEB_SETTINGS:";

    public static final String PC_WEB_EN_NAVIGATION = "PC_WEB_EN_NAVIGATION:";

    public static final String PC_WEB_EN_SETTINGS = "PC_WEB_EN_SETTINGS:";

    public static final String THIRD_REFUND_ID = "THIRD_REFUND_ID:";

    public static final String ACTIVITY_CODE_NUM = "ACTIVITY_CODE_NUM:";

    public static final String ACTIVITY_SCAN_CODE = "ACTIVITY_SCAN_CODE:";

    public static final String SMS_LINK_SCHEMA_LIMIT = "SMS_LINK_SCHEMA_LIMIT:";

    public static final String PUBLISH_LIST_SYNC = "PUBLISH_LIST_SYNC:";

    public static final String IMG_EXT_JPG = ".jpg";

    public static final String IMG_EXT_PNG = ".png";

    public static final String PNG = "png";

    public static final String IMG_EXT_GIF = ".gif";

    public static final String IMG_EXT_WEBP = ".webp";

    /**
     * 测试环境
     */
    public static final String DEP = "dep";
    /**
     * 正式环境
     */
    public static final String PROD = "prod";
    /**
     * 开发环境
     */
    public static final String DEV = "dev";

    /**
     * 官网是否可见
     */
    public static final List<Integer> WEB_VISIBLE_LIST = new ArrayList<>(2);
    /**
     * 小程序是否可见
     */
    public static final List<Integer> MNP_VISIBLE_LIST = new ArrayList<>(2);

    /**
     * 发布终端-官网
     */
    public static final Integer PUBLISH_TERM_WEB = 0x1;

    /**
     * 发布终端-小程序
     */
    public static final Integer PUBLISH_TERM_MNP = 0x1 << 1;

    /**
     * 发布终端-所有
     */
    public static final Integer PUBLISH_TERM_ALL = PUBLISH_TERM_WEB | PUBLISH_TERM_MNP;

    public static final String PC_ARTICLE_IDS = "PC_ARTICLE_IDS:";

    /**
     * 首页轮播取可选活动时表示「不限活动分类」：活动分类 id 均为正数，
     * 用 -1 作哨兵值（Feign 传空参数不可靠，故不传 null）
     */
    public static final int ACTIVITY_CATEGORY_ALL = -1;

    public static final String PC_MEMBER_GUIDE = "PC_MEMBER_GUIDE:";
    public static final String RATE_LIMIT_KEY = "RATE_LIMIT_KEY:";

    public static final int WX_OPEN_ID_LENGTH = 28;

    public static final String REDIS_KEY_PREFIX_QUEST_OPENID = "quest_openId:";

    public static final String IDEMPOTENT_PREFIX = "IDEMPOTENT:";

    public static final String ACTIVITY_PRIZE_LOCK = "ACTIVITY_PRIZE_LOCK:";
    public static final String SMS_WARN_MESSAGE = "SMS_WARN_MESSAGE:";
    public static final String ACTIVITY_DRAW = "ACTIVITY_DRAW:";
    public static final String CONTRIBUTE_LOCK = "CONTRIBUTE_LOCK:";

    public static final String ACTIVITY_GROUP_NO = "ACTIVITY_GROUP_NO:";
    public static final String MINA_TOKEN = "MINA_TOKEN:";

    public static final String REFUND_KEY = "REFUND:";
    /**
     * 小程序递名片秘钥前缀
     */
    public static final String CARD_SHARE_KEY = "CARD_SHARE_KEY:";
    /**
     * 永久有效
     */
    public static final Date FOREVER = DateUtil.parseDate("9999-12-30");

    private static final Date LEGACY_FOREVER = DateUtil.parseDate("9999-12-29");
    /**
     * 最低级别的会员不维护排序号，给此值
     */
    public static final Integer MEMBER_DEFAULT_SORT_VAL = 88888888;

    public static final String BLANK = " ";
    public static final String MEMBER_COUNT = "MEMBER_COUNT:";
    public static final String ATTACHMENT_PATH = "附件/";
    public static final String RACE_TIME = "RACE_TIME:";
    public static final String MC_COUNT = "MC_COUNT:";
    /** 小程序学时证书申请：暂存勾选的学时 id（Redis，30 分钟） */
    public static final String CLASS_HOUR_APPLY_STASH = "CLASS_HOUR_APPLY_STASH:";
    public static final String WX_HOME_NEWS = "WX_HOME_NEWS:";
    public static final String PERIODICAL_IMG = "PERIODICAL_IMG:";
    /**
     * 发票商品编码树
     */
    public static final String INVOICE_PRODUCT_TREE = "INVOICE_PRODUCT_TREE";

    public static final String IMPROVE_FIELD_CONFIG = "IMPROVE_FIELD_CONFIG:";
    public static final String CDN_DOMAIN = "CDN_DOMAIN";
    public static final String ARTICLE_NEW_FLAG = "ARTICLE_NEW_FLAG:";
    public static final String FIELD_OPTION_COUNT = "FIELD_OPTION_COUNT:";
    public static final String MINA_SEC_CHECK = "MINA_SEC_CHECK:";
    public static final String AUTO_INVOICE_ID = "AUTO_INVOICE_ID";
    /** 红冲"已受理、转红字确认单"的回查队列（成员为发票记录id；由 RedPunchConfirmTask 轮询消费） */
    public static final String INVOICE_RED_CONFIRM_ID = "INVOICE_RED_CONFIRM_ID";
    /** 红冲受理回查的记录级节流 key 前缀（后接发票记录id，TTL 即下一次回查的间隔） */
    public static final String INVOICE_RED_CONFIRM_CHECK = "INVOICE_RED_CONFIRM_CHECK:";
    /** 审核通过后建会员失败的重试待办集合（成员为 applyId；由 MemberCreateRetryTask 轮询消费） */
    public static final String MEMBER_CREATE_RETRY_SET = "MEMBER_CREATE_RETRY_SET";
    /** 建会员重试次数（hash：field=applyId，value=次数；超过阈值移出待办并告警） */
    public static final String MEMBER_CREATE_RETRY_COUNT = "MEMBER_CREATE_RETRY_COUNT";
    public static final String SIGN_REQUEST = "SIGN_REQUEST:";
    public static final String EXAMINATION_RESULT_TIMER = "EXAMINATION_RESULT_TIMER:";
    public static final String SIGN_CERT_AWARD = "SIGN_CERT_AWARD";
    public static final String STATISTICS_REPORT = "STATISTICS_REPORT:";
    public static final String TAX_LOGIN_USER = "TAX_LOGIN_USER:";

    public static String MINA_MOBILE_LOCKED = "MINA_MOBILE_LOCKED:";

    public static String THIRD_AUTH_TOKEN = "THIRD_AUTH_TOKEN:";
    public static String FILE_IMPORT_LOCK = "FILE_IMPORT_LOCK:";

    /**
     * 是否删除标志
     */
    public static final Integer DELETED_NO = 0;
    public static final Integer DELETED_YES = 1;

    /**
     * 服务窗口默认提交按钮名称
     */
    public static final String DEFAULT_SUBMIT_NAME = "我要申请";

    /**
     * 活动开始时间年份查询特殊值
     */
    public static final String ACTIVITY_YEAR_SPECIAL = "9999";

    static {
        //是否可见,1官网可见、2小程序可见、3都可见
        WEB_VISIBLE_LIST.add(PUBLISH_TERM_WEB);
        WEB_VISIBLE_LIST.add(PUBLISH_TERM_ALL);
        //是否可见,1官网可见、2小程序可见、3都可见
        MNP_VISIBLE_LIST.add(PUBLISH_TERM_MNP);
        MNP_VISIBLE_LIST.add(PUBLISH_TERM_ALL);
    }

    public static boolean isProd() {
        return PROD.equals(SpringUtil.getActiveProfile());
    }

    public static boolean isDep() {
        return DEP.equals(SpringUtil.getActiveProfile());
    }

    public static boolean isDev() {
        return DEV.equals(SpringUtil.getActiveProfile());
    }

    /**
     * 兼容历史有效期处理减一天后写入的永久日期。
     */
    public static boolean isForever(Date date) {
        return date != null && (DateUtil.isSameDay(date, FOREVER) || DateUtil.isSameDay(date, LEGACY_FOREVER));
    }

    /**
     * 票据重试次数
     */
    public static final int BASE_TICKET_RETRY_COUNT = 5;

    /**
     * 批量通知的批大小：批内由同一个异步任务串行发送，每条消息各自调用一次微信/短信接口。
     * 100 条约几十秒，低于异步池 120s 的慢任务打栈阈值；批太大单任务会长时间占住线程，批太小任务数又重新逼近人数。
     */
    public static final int NOTICE_BATCH_SIZE = 100;

}
