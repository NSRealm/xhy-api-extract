package com.shy.common.config;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.shy.common.dto.ExceptionLogDto;
import com.shy.common.enums.Constants;
import com.shy.common.exception.*;
import com.shy.common.service.ExceptionLogAsyncService;
import com.shy.common.util.*;
import feign.FeignException;
import lombok.Getter;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/13
 */
@RestControllerAdvice
@Component
public class GlobeExceptionHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GlobeExceptionHandler.class);
    @Autowired
    private ExceptionLogAsyncService exceptionLogAsyncService;

    @ExceptionHandler(Exception.class)
    public Object exceptionHandle(Exception e) {
        HttpServletRequest request = RequestContextUtil.getRequest();
        Long traceId = null;
        if (request != null) {
            // 参数绑定/校验失败（表单绑定、@RequestBody @Validated 校验）：
            // 对外统一固定文案「参数不对」，不回显字段名与校验细节（V-09/P2-2 参数回显整改），
            // 字段明细仅记 error 日志供内部排障（线上日志只收 error 级别）
            if (e instanceof BindException) {
                List<FieldError> fieldErrors = ((BindException) e).getBindingResult().getFieldErrors();
                log.warn("参数校验失败，ip:{}, uri:{}, detail:{}", IpUtil.getClientIp(), request.getRequestURI(), buildFieldErrorDetail(fieldErrors));
                return ResponseUtil.badArgument();
            }
            if (e instanceof HttpRequestMethodNotSupportedException) {
                log.warn("http请求方式错误，ip:{}, uri:{}, detail:{}", IpUtil.getClientIp(), request.getRequestURI(), e.getMessage());
                return ResponseUtil.badRequest();
            }
            // 缺少请求参数：Spring 默认消息会回显参数名与类型（如 "Required request parameter 'memberId'..."），
            // 属渗透报告 V-09 的参数回显问题，统一固定文案对外、原文仅记日志供内部排障
            if (e instanceof MissingServletRequestParameterException) {
                log.warn("缺少必要参数，ip:{}, uri:{}, detail:{}", IpUtil.getClientIp(), request.getRequestURI(), e.getMessage());
                return ResponseUtil.badArgument();
            }
            if (e instanceof ValidationException) {
                return ResponseUtil.fail(447, e.getMessage());
            }
            if (e instanceof BizException) {
                BizException be = (BizException) e;
                int status = be.getStatus();
                return ResponseUtil.fail(status == 0 ? 447 : status, be.getMessage());
            }
            // 客户端提前关闭连接（刷新、关页、超时、弱网等），写入响应体时触发，非业务异常
            if (isClientDisconnectedException(e)) {
                log.warn("客户端断开连接，响应写入中断，ip:{}, uri:{}", IpUtil.getClientIp(), request.getRequestURI());
                return null;
            }
            HashMap<String, String> params = RequestContextUtil.getRequestParams(request);
            ExceptionLogDto exceptionLogDto = buildExceptionLog(e, params, request);
            traceId = exceptionLogAsyncService.saveExceptionLogAsync(exceptionLogDto);
            if (e instanceof MethodArgumentTypeMismatchException) {
                return ResponseUtil.badArgumentValue();
            }
            if (e instanceof FeignException.ServiceUnavailable) {
                log.error(e.getMessage());
                return ResponseUtil.fail(523, "系统繁忙，请稍后再试！", traceId);
            }
            if (e instanceof ValidateException) {
                ValidateException validateException = (ValidateException) e;
                int status = validateException.getStatus();
                return ResponseUtil.fail(status == 0 ? 447 : status, e.getMessage(), traceId);
            }
            if (e.getCause() != null && e.getCause() instanceof ValidateException) {
                return ResponseUtil.fail(447, e.getCause().getMessage(), traceId);
            }
            // 状态 B：token 有效但登录态为游客（无 userId）——需登录到系统：
            //   · 新版客户端（minaVersion ≥ NEED_LOGIN_MIN_VERSION）返回 449，客户端弹窗引导授权登录；
            //     449 不带 traceId：该文案会直接显示在引导弹窗里，不应带排查用的 traceId；
            //   · 老客户端返回 401「登录过期！」，保留其既有「重新登录」→ claimInfo 引导链路
            //     （见《设计说明书 · 小程序登录态与异常码整理》§1-11）。
            // 业务侧需要"必须登录"时统一抛 NeedLoginException，版本分流只在这里做一处，
            // 不要在 Controller 里手写码值（历史上曾用 ResponseUtil.needUserLogin() 无条件返回 449，
            // 老客户端不认识该码 → 引导登录失效，已统一收口）
            if (e instanceof NeedLoginException) {
                if (isNeedLoginProtocolNew(params)) {
                    return ResponseUtil.fail(449, "请先登录");
                }
                return ResponseUtil.unauthorized();
            }
            if (e instanceof NoAuthorityException) {
                return ResponseUtil.noResource();
            }
            if (e instanceof AuthorityExpiredException) {
                return ResponseUtil.unauthorized(e.getMessage(), traceId);
            }
            if (e instanceof PayBizException) {
                log.error("微信支付回调异常，traceId：{}", traceId);
                return e.getMessage();
            }
            if (e instanceof WxErrorException) {
                WxErrorException wxErrorException = (WxErrorException) e;
                String errorMsg = wxErrorException.getError() != null ? wxErrorException.getError().getErrorMsg() : wxErrorException.getMessage();
                return ResponseUtil.fail(488, errorMsg, traceId);
            }
            log.error("请求报错 【traceId】{}，ip:{}, uri:{}, 参数：{},错误信息：", traceId, IpUtil.getClientIp(), request.getRequestURI(), JSONUtil.toJsonStr(params), e);
        } else {
            log.error("系统异常：", e);
        }
        return ResponseUtil.fail(534, "网络开小差啦，请稍后重试或联系系统管理员！", traceId);
    }

    /**
     * 判断该请求的客户端是否已升级到「新登录态协议」（minaVersion ≥ Constants.NEED_LOGIN_MIN_VERSION）：
     * 只有达到阈值的新版客户端认识 448/449 并具备对应的静默重登/授权引导交互；
     * 版本参数缺失或格式非法一律按老版本处理（返回 447/401），保证老客户端行为不退化。
     * 见 docs/design/2026-09-11-小程序登录态与异常码整理.md §4
     */
    private boolean isNeedLoginProtocolNew(HashMap<String, String> params) {
        if (params == null) {
            return false;
        }
        String minaVersion = params.get("minaVersion");
        if (StrUtil.isBlank(minaVersion)) {
            return false;
        }
        try {
            return StrUtil.compareVersion(minaVersion, Constants.NEED_LOGIN_MIN_VERSION) >= 0;
        } catch (Exception ex) {
            // 版本号格式非法（客户端传入异常值）按老版本处理
            return false;
        }
    }

    /**
     * 判断是否为对端已关闭 TCP 连接导致的 IOException（Undertow/Tomcat 等），避免记入异常库与 ERROR 噪声。
     */
    private boolean isClientDisconnectedException(Throwable ex) {
        if (ex == null) {
            return false;
        }
        if (isClientDisconnectedMessage(ex)) {
            return true;
        }
        for (Throwable suppressed : ex.getSuppressed()) {
            if (isClientDisconnectedException(suppressed)) {
                return true;
            }
        }
        return isClientDisconnectedException(ex.getCause());
    }

    private boolean isClientDisconnectedMessage(Throwable ex) {
        if (ex instanceof IOException) {
            String name = ex.getClass().getName();
            if ("org.apache.catalina.connector.ClientAbortException".equals(name)) {
                return true;
            }
        }
        String msg = ex.getMessage();
        if (msg == null) {
            return false;
        }
        return msg.contains("Connection reset by peer") || msg.contains("Broken pipe") || (msg.contains("UT010029") && msg.contains("Stream is closed"));
    }

    /**
     * 拼装字段校验错误明细（仅用于日志排障，不回传前端）：
     * 形如 "mobile=手机号不能为空; email=邮箱格式错误"
     */
    private String buildFieldErrorDetail(List<FieldError> fieldErrors) {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return "无字段错误明细";
        }
        return fieldErrors.stream().map(fieldError -> fieldError.getField() + "=" + fieldError.getDefaultMessage()).collect(Collectors.joining("; "));
    }

    private ExceptionLogDto buildExceptionLog(Exception exception, HashMap<String, String> params, HttpServletRequest request) {
        ExceptionLogDto exceptionLogDto = new ExceptionLogDto();
        exceptionLogDto.setId(SequenceUtils.getLongSequence());
        exceptionLogDto.setLogLevel(LogLevel.ERROR.name());
        exceptionLogDto.setExceptionType(exception.getClass().getSimpleName());
        exceptionLogDto.setIpAddress(IpUtil.getClientIp());
        exceptionLogDto.setRequestParams(JsonUtils.objectToJson(params));
        exceptionLogDto.setRequestUrl(request.getRequestURI());
        // 将异常堆栈转换为字符串格式（类似日志输出，包含完整的异常链）
        exceptionLogDto.setMessage(getStackTraceAsString(exception));
        exceptionLogDto.setCreateTime(new Date());
        return exceptionLogDto;
    }

    /**
     * 将异常堆栈转换为字符串格式（类似printStackTrace的输出）
     * 包含完整的异常链信息（cause）
     * @param exception 异常对象
     * @return 异常堆栈字符串
     */
    private String getStackTraceAsString(Exception exception) {
        if (exception == null) {
            return null;
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        return sw.toString();
    }
}
