package com.shy.common.auth;

import cn.hutool.extra.spring.SpringUtil;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.RequestContextUtil;
import com.shy.common.util.TokenUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;

/**
 * 统一的登录主体上下文入口。
 *
 * <p>取值优先级：
 * <ol>
 *   <li>SecurityContext：安全链认证后写入，零 IO；</li>
 *   <li>Redis 会话：白名单路径（如 /pcWeb/**）不经过安全链，SecurityContext 为空，回退到 TokenUtils；</li>
 *   <li>匿名：两者都取不到时返回固定的匿名实例。</li>
 * </ol>
 *
 * <p>解析结果按请求缓存，同一请求内多次调用只解析一次。缓存放在 request attribute 而不是 ThreadLocal，
 * 避免线程池复用导致上一个请求的身份串到下一个请求。
 *
 * <p>边界：@Async、定时任务、Feign 内部 /server/** 调用没有请求上下文，本类只能返回匿名，
 * 这些场景必须显式传参，不能依赖本类。
 */
public final class AuthContext {

    /**
     * 请求级缓存键：用类全名，避免与其它组件的 attribute 冲突
     */
    private static final String REQUEST_ATTRIBUTE = AuthContext.class.getName();

    /**
     * 匿名实例：没有请求上下文或没有登录态时统一返回它，保证调用方不需要判 null
     */
    private static final AuthContext ANONYMOUS = new AuthContext(null);

    private final XhyPrincipal principal;

    private AuthContext(XhyPrincipal principal) {
        this.principal = principal;
    }

    /**
     * 取当前请求的身份上下文；无请求上下文时返回匿名实例
     */
    public static AuthContext current() {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            return ANONYMOUS;
        }
        Object cached = request.getAttribute(REQUEST_ATTRIBUTE);
        if (cached instanceof AuthContext) {
            return (AuthContext) cached;
        }
        AuthContext context = of(resolve(request));
        request.setAttribute(REQUEST_ATTRIBUTE, context);
        return context;
    }

    /**
     * 重新解析并覆盖本次请求的缓存。
     *
     * <p>仅用于同一请求内主动更新会话（如绑定会员后刷新身份）的场景，本轮不接入调用点：
     * 管理端身份在请求期内不会变化，直接复用首次解析结果即可。
     */
    public static AuthContext refresh() {
        HttpServletRequest request = RequestContextUtil.getRequest();
        if (request == null) {
            return ANONYMOUS;
        }
        AuthContext context = of(resolve(request));
        request.setAttribute(REQUEST_ATTRIBUTE, context);
        return context;
    }

    /**
     * 先取安全链写入的主体，取不到再回退到 Redis 会话（白名单路径没有安全链）
     */
    private static XhyPrincipal resolve(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof XhyPrincipal) {
            return (XhyPrincipal) authentication.getPrincipal();
        }
        return SpringUtil.getBean(TokenUtils.class).getPrincipalWithOutCheck(request);
    }

    /**
     * 识别匿名主体：TokenUtils 的匿名对象只有 userId=0、memberId=0，其余字段全空；
     * 管理员主体一定带 id 或 shId，会员主体带 memberId，因此不能用 userId==0 单独判匿名。
     */
    private static AuthContext of(XhyPrincipal principal) {
        if (principal == null) {
            return ANONYMOUS;
        }
        boolean anonymous = principal.getId() == null
                && principal.getShId() == null
                && principal.getUserId() == 0L
                && principal.getMemberId() == null;
        return anonymous ? ANONYMOUS : new AuthContext(principal);
    }

    /**
     * 是否为已登录身份
     */
    public boolean isAuthenticated() {
        return principal != null;
    }

    /**
     * 是否为平台身份：没有租户归属（shId 为空或 <= 0），如超管、内部任务令牌
     */
    public boolean isPlatform() {
        return principal == null || principal.getShId() == null || principal.getShId() <= 0;
    }

    /**
     * 当前登录主体的租户 id；匿名或平台身份返回 null
     */
    public Integer getShId() {
        return principal == null ? null : principal.getShId();
    }

    /**
     * 当前登录主体绑定的用户 id；匿名返回 0，与 @RequestUser 的历史返回值保持一致
     */
    public Long getUserId() {
        return principal == null ? 0L : principal.getUserId();
    }

    /**
     * 取租户 id，取不到即拒绝：用于必须落到具体租户的接口
     *
     * @throws NoAuthorityException 未登录或平台身份（无租户归属），由全局异常处理转成 426
     */
    public Integer requireShId() {
        if (isPlatform()) {
            throw new NoAuthorityException();
        }
        return principal.getShId();
    }

    /**
     * 取登录主体，未登录即拒绝：用于必须登录才能访问的接口
     *
     * @throws AuthorityExpiredException 未登录或会话失效，由全局异常处理转成 401「登录过期！」
     */
    public XhyPrincipal requirePrincipal() {
        if (principal == null) {
            throw new AuthorityExpiredException();
        }
        return principal;
    }

    /**
     * 原始登录主体；匿名返回 null
     */
    public XhyPrincipal getPrincipal() {
        return principal;
    }
}
