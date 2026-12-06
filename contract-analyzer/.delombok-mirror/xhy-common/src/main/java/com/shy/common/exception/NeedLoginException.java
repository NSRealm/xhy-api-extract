package com.shy.common.exception;

/**
 * 状态 B：token 有效但登录态不足（游客，无 userId），需要用户登录到系统——对应 errno 449。
 * <p>
 * 产生点：① {@code @RequestUser}（默认必须登录）解析到匿名身份时；② 业务侧需要"必须登录"时
 * **统一抛本异常**（不要在 Controller 里直接返回码值）——版本分流、文案、是否带 traceId 只在
 * {@code GlobeExceptionHandler} 一处维护。
 * 客户端处置：弹窗提示并引导授权手机号登录（不是"重登能自愈"的场景，故与 401 分开）。
 * 老版本客户端（minaVersion &lt; 5.9）不认识新码，由 GlobeExceptionHandler 按版本回落为
 * 401「登录过期！」，保留其「重新登录」引导链路。
 *
 * @see com.shy.common.enums.Constants#NEED_LOGIN_MIN_VERSION
 */
public class NeedLoginException extends RuntimeException {

}
