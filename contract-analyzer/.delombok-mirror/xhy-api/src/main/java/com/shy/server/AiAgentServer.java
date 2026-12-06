package com.shy.server;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalAuthenticationToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.RedisTokenStore;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.util.TokenUtils;

/**
 * AI 智能体（xhy-ai-agent）内部调用接口。
 * <p>
 * 背景：超管后端的「AI 咨询记录」页把超管的登录 token 原样转发给 agent，agent **回调本接口**判定
 * 该 token 是否为**平台超管**——即"鉴权事实来源留在 xhy 侧"，agent 不持有任何静态密钥。
 * 这样即使 agent 的查询接口被人探测到，没有有效且未吊销的超管 token 也拿不到任何数据；
 * 而超管登出/被踢下线时 Redis 登录态立即失效，判定随之失效（比静态密钥更安全）。
 * <p>
 * 本接口放在 {@code /server/**} 前缀下：该前缀是仓库既有的"内部端点免 JWT"约定
 * （见 {@code SecurityConfig#ignorePath()}），由网关/nginx 负责不对外暴露；
 * 因此这里**自己解析 Authorization 头**，不依赖 Spring Security 的上下文。
 * <p>
 * 只返回**判定结果**，不返回任何业务数据。
 */
@RestController
@RequestMapping("/server/aiAgent")
public class AiAgentServer {

    @Resource
    private RedisTokenStore redisTokenStore;

    /**
     * 校验调用方是否为平台超管。
     *
     * @param request 取 Authorization 头（Bearer token 由超管后端原样转发而来）
     * @return {@code {valid: true/false, adminType: 管理员类型或 null}}；永远 200（判定结果在 body 里）
     */
    @GetMapping("verifySuperAdmin")
    public Map<String, Object> verifySuperAdmin(HttpServletRequest request) {
        // 1) 解析 Bearer token：统一走 TokenUtils（与仓库其它取 token 的地方同一入口）
        String token = TokenUtils.resolveBearerToken(request);
        // 2) 用 Redis 里的登录态解析 token——不是本地验签：登出/踢下线后立即失效
        AccessToken accessToken = token == null ? null : redisTokenStore.readAccessToken(token);
        Integer adminType = resolveAdminType(accessToken);
        // 3) 只放行平台超管（SUPER_ADMIN=3）：需求方 2026-09-17 决定不纳入技术支持(4)——
        //    AI 咨询记录含用户对话原文，可见范围宜窄；后续若需放开，改这一处即可
        boolean valid = adminType != null && adminType == AdminTypeEnum.SUPER_ADMIN.getKey();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", valid);
        // adminType 供调用方记日志区分"token 失效"与"权限口径不符"，不含任何业务数据
        result.put("adminType", adminType);
        return result;
    }

    /**
     * 校验调用方是否为**有效后台管理员**（AI 生成活动草稿等内部生成接口用）。
     * <p>
     * 与 {@link #verifySuperAdmin} 同一套思路：token 由 xhy 原样转发而来，agent 拿它回源判定；
     * 这里只要求"登录态有效且是后台管理员主体"，**不限定超管** —— 生成活动草稿是总会秘书处的日常动作，
     * 是否允许该动作由 xhy 业务侧自己校验（HQ 身份），agent 只挡匿名/失效 token。
     *
     * @param request 取 Authorization 头
     * @return {@code {valid, adminType, shId}}；永远 200（判定结果在 body 里）
     */
    @GetMapping("verifyAdmin")
    public Map<String, Object> verifyAdmin(HttpServletRequest request) {
        String token = TokenUtils.resolveBearerToken(request);
        AccessToken accessToken = token == null ? null : redisTokenStore.readAccessToken(token);
        XhyPrincipal principal = resolvePrincipal(accessToken);
        // 只认**后台登录主体**：会员/单位主体的 XhyPrincipal 也可能带 isAdmin（用户主体查询用 ifnull(...,0) 兜底），
        // 单看 isAdmin != null 会放小程序会员 token 进来；同时只允许总会（adminBranch=0），与业务侧 assertHq 同口径。
        boolean adminLogin = principal != null
                && Objects.equals(principal.getPrincipalType(), PrincipalType.ADMIN.getType());
        // adminBranch 可能为 null（旧 token/未带分支），不能用 == 0 自动拆箱
        boolean valid = adminLogin && Objects.equals(principal.getAdminBranch(), 0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", valid);
        result.put("adminType", principal == null ? null : principal.getIsAdmin());
        // shId 供 agent 侧记日志/成本归集；不含任何业务数据
        result.put("shId", principal == null ? null : principal.getShId());
        return result;
    }

    /**
     * 从登录态里取管理员主体（非后台登录主体/小程序会员身份时返回 null）。
     */
    private XhyPrincipal resolvePrincipal(AccessToken accessToken) {
        if (accessToken == null || accessToken.getAuthentication() == null) {
            return null;
        }
        PrincipalAuthenticationToken authentication = accessToken.getAuthentication();
        if (!(authentication.getPrincipal() instanceof XhyPrincipal)) {
            return null;
        }
        return (XhyPrincipal) authentication.getPrincipal();
    }

    /**
     * 从登录态里取管理员类型。
     * token 不存在 / 非后台登录主体（如小程序会员身份）时返回 null。
     */
    private Integer resolveAdminType(AccessToken accessToken) {
        XhyPrincipal principal = resolvePrincipal(accessToken);
        return principal == null ? null : principal.getIsAdmin();
    }
}
