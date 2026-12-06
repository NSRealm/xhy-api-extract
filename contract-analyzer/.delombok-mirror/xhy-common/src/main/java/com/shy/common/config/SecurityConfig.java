package com.shy.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.auth.entity.RedisTokenStore;
import com.shy.common.auth.filter.*;
import com.shy.common.enums.Constants;
import com.shy.common.interceptor.SignValidInterceptor;
import com.shy.common.util.MinaReleaseVersionUtil;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.AuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author:
 * @Date: 2020-05-22 12:27
 * @describe 安全配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity()
public class SecurityConfig {

    @Autowired
    private RedisTokenStore tokenStore;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;

    /**
     * http安全配置
     * @param http http安全对象
     * @throws Exception http安全异常信息
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .antMatchers("/mina/**").access((authentication, ctx) -> {
                            HttpServletRequest req = ctx.getRequest();
                            Authentication current = authentication.get();
                            // 匿名令牌本身是"已认证"的，必须按类型排除，不能只看 isAuthenticated()
                            boolean anonymous = current == null || current instanceof AnonymousAuthenticationToken;
                            if (!anonymous) {
                                // 已登录：准入交给后续 authenticated() 和业务鉴权，这里不拦
                                return new AuthorizationDecision(true);
                            }
                            // 匿名：只有「未达 token 签名阈值的老租户」才允许（历史兼容）
                            // 快照缺失按"已启用"处理（fail-closed），与 SignValidInterceptor 同口径
                            // 例外：游客只读接口（朋友圈单页模式无登录态、wx.login 不可用，物理上无法登录）
                            if (SignValidInterceptor.isPublicReadOnly(req.getRequestURI())) {
                                return new AuthorizationDecision(true);
                            }
                            String releaseVersion = minaReleaseVersionUtil.getReleaseVersion(req);
                            boolean legacyTenant = releaseVersion != null
                                    && !MinaReleaseVersionUtil.isVersionAtLeast(releaseVersion, Constants.MINA_TOKEN_SIGN_VERSION);
                            return new AuthorizationDecision(legacyTenant);
                        })
                .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .addFilterBefore(new InnerAccessAuthFilter(), BasicAuthenticationFilter.class)
                .addFilterAfter(authenticationFilter(), BasicAuthenticationFilter.class)
                // 管理端接口只允许管理员令牌；放在授权过滤器之前，匿名请求仍由 authenticated() 返回 401
                .addFilterBefore(new PrincipalTypeFilter(objectMapper), AuthorizationFilter.class)
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new BearAuthenticationEntryPoint(objectMapper)));
        return http.build();
    }


    /**
     * CORS 全局过滤器注册：CorsFilter 未实现 Ordered，直接 @Bean 会被 Spring Boot 以默认低优先级
     * 注册到 Security filterChainProxy（order=-100）之后，导致带自定义头的跨域预检（OPTIONS）
     * 先被认证过滤器 401 拦截、根本到不了 CORS 处理——必须显式 FilterRegistrationBean 提升到最高优先级，
     * 保证预检先于认证处理（CorsFilter 对无配置路径直接放行，不影响其余链路）。
     * <p>
     * prod 跨域策略：
     * 1) /pcWeb/**、/qr/**、/mms/**：Origin 全放行（*）+ 无凭证——客户官网（xhy_web_domain_site
     *    动态登记域名）与现有多端调用，token 走 Authorization 头（localStorage 持有，跨域页面不可得），
     *    无 cookie 会话，* 不产生 CSRF 面；收敛靠路径限定；
     * 2) 其余路径：仅放行平台域内域名（*.xiehuiyi.com 子域）——平台自建前端（console/mms/h5 等子域部署）
     *    全路径可跨域，第三方/未知 Origin 一律拒绝；
     * 3) 未命中白名单的跨域请求预检直接 403（同源策略之外的请求被拒）。
     * <p>
     * 非 prod（dev/dep/pre）为测试联调便利，全路径放开跨域（Origin * + 凭证模式）。
     * 自定义 CorsConfigurationSource 而非 UrlBasedCorsConfigurationSource 多 pattern 注册：
     * 后者内部为 HashMap，/pcWeb/** 与 /** 等重叠 pattern 的匹配顺序不保证，会导致客户官网请求
     * 先命中 /** 白名单配置而误拒——按路径显式判断优先级。
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {
        CorsConfiguration wildcardConfig = new CorsConfiguration();
        wildcardConfig.setAllowedOriginPatterns(Collections.singletonList("*"));
        // 预检放行所有请求头（请求带 Authorization/sign 等自定义头，非简单请求必过预检）
        wildcardConfig.addAllowedHeader("*");
        wildcardConfig.addAllowedMethod("*");
        wildcardConfig.setMaxAge(3600L);

        CorsConfiguration xiehuiyiConfig = new CorsConfiguration();
        // 平台域内前端域名：xiehuiyi.com 与 shanghuiyi.com 全部子域（mms/console/h5 等子域部署可全路径跨域）
        xiehuiyiConfig.setAllowedOriginPatterns(Arrays.asList("https://*.xiehuiyi.com", "https://*.shanghuiyi.com"));
        xiehuiyiConfig.addAllowedHeader("*");
        xiehuiyiConfig.addAllowedMethod("*");
        xiehuiyiConfig.setMaxAge(3600L);

        CorsConfiguration nonProdConfig = new CorsConfiguration();
        nonProdConfig.setAllowedOriginPatterns(Collections.singletonList("*"));
        nonProdConfig.addAllowedHeader("*");
        nonProdConfig.addAllowedMethod("*");
        nonProdConfig.setAllowCredentials(true);
        nonProdConfig.setMaxAge(3600L);

        // 按路径显式分派（不存在多 pattern 无序问题）：/pcWeb//qr//mms 保持 *，其余走平台域名白名单
        return buildCorsFilterFilterRegistrationBean(nonProdConfig, wildcardConfig, xiehuiyiConfig);
    }

    private FilterRegistrationBean<CorsFilter> buildCorsFilterFilterRegistrationBean(CorsConfiguration nonProdConfig,
                                                                                     CorsConfiguration wildcardConfig,
                                                                                     CorsConfiguration xiehuiyiConfig) {
        CorsConfigurationSource source = request -> {
            if (!Constants.isProd()) {
                return nonProdConfig;
            }
            String uri = request.getRequestURI();
            if (uri.startsWith("/pcWeb/") || uri.startsWith("/qr/")
                    || uri.startsWith("/mms/")
                    || uri.startsWith("/admin/dashboard")
                    || uri.startsWith("/resource/")) {
                return wildcardConfig;
            }
            // 内网 172.17.0.0/16（Docker bridge 默认网段）：内网服务/容器页面跨域调用放行，无凭证模式
            if (isPrivateOrigin(request.getHeader("Origin"))) {
                return wildcardConfig;
            }
            return xiehuiyiConfig;
        };

        FilterRegistrationBean<CorsFilter> registration = new FilterRegistrationBean<>(new CorsFilter(source));
        // 最高优先级：CORS 预检必须先于 Security 认证处理，否则跨域预检被 401 拦（CORS 头永远发不出）
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    /**
     * 判断 Origin 是否来自内网 172.17.0.0/16 网段（Docker bridge 默认网段）：
     * 解析 Origin 的 host 为 IP 后按 172.17.x.x 校验（含端口剥离，格式异常返回 false）
     */
    private boolean isPrivateOrigin(String origin) {
        if (origin == null || origin.isEmpty()) {
            return false;
        }
        try {
            String host = new URI(origin).getHost();
            return host != null && host.matches("172\\.17\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)");
        } catch (Exception e) {
            return false;
        }
    }

    public AuthenticationFilter authenticationFilter() {
        AuthenticationManager authenticationManager = new TokenAuthenticationManager(tokenStore);
        AuthenticationFilter authenticationWebFilter = new AuthenticationFilter(authenticationManager, new BearAuthenticationConverter(minaReleaseVersionUtil));
        authenticationWebFilter.setSuccessHandler(new BearAuthenticationSuccessHandler());
        authenticationWebFilter.setFailureHandler(new BearAuthenticationFailureHandler(objectMapper));
        return authenticationWebFilter;
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().antMatchers(ignorePath());
    }


    public String[] ignorePath() {
        //忽略ignoring以下路径,跳过权限校验
        List<String> ignorePaths = Stream.of("/error",
                "/static/**",
                "/wx/CosInfo/insertCosInfo",
                "/v2/api-docs/**",
                "/v3/api-docs/**",
                "/swagger-resources/**",
                "/swagger-ui/*",
                "/doc.html",
                "/webjars/**",
                "/favicon.ico",
                "/pcWeb/**",
                "/mms/getLoginConfig",
                "/open/**",
                "/wechatWork/**",
                "/qr/**",
                "/admin/cdnDomain/getAvailableDomain",
                "/admin/api/**",
                "/admin/eleInvoice/callBack",
                "/admin/chamber_admin/login",
                "/admin/chamber_admin/checkMobile/**",
                "/admin/chamber_admin/loginByQrCode",
                "/admin/chamber_admin/loginByVerifyCode",
                "/admin/pay/ali/pay-notify",
                "/**/refund/notify",
                "/**/pay/pay-notify",
                "/**/loginInfo",
                "/**/wxLogin",
                // AI 客服配置下发：小程序生成短期 ticket，H5 无登录态、只带 ticket 换取会话配置
                "/**/aiBot/config",
                // 通行证详情：通行证页由小程序直接以 web-view 打开，5.11 版之前的小程序不带登录态，
                // 兼容期先放开匿名访问；该接口只按 conditionId 查询、无登录校验，
                // 5.11 版覆盖后与验签侧的同名放行一起移除
                "/**/activity_user/pass",
                "/**/partRefund/notify",
                "/mms/form/subFormAnswers",
                "/mms/CosInfo/insertCosInfo",
                "/mms/region/regionList",
                "/mms/dataSource/getDataList",
                "/**/refund/notifyThird",
                "/admin/sms/dhNotify",
                "/**/companyBusiness",
                "/**/chamber/login",
                "/superAdmin/chamber_trial/**",
                "/superAdmin/superAdmin_image/**",
                "/superAdmin/applyPartner/**",
                "/superAdmin/wx_auth_notice",
                "/superAdmin/**/wx_msg_notice",
                "/superAdmin/api/auth/jump",
                "/superAdmin/api/auth/fastRegister/jump",
                // 小程序发布脚本 miniprogram-ci/ci.js 无凭证调用；改为校验 X-Ops-Token 后才能移出白名单
                "/superAdmin/api/promoteLatestDraftToTemplate",
                "/websocket/**",
                "/minaAdmin/loginByVerifyCode",
                "/minaAdmin/checkMobile",
                "/minaAdmin/**/login",
                "/resource/cos/**",
                "/resource/config",
                // Prometheus 抓取端无凭证，目前仅内网可达；后续收敛到独立管理端口或抓取令牌
                "/shy/appMonitor/prometheus",
                // 数据迁移服务 xhy-nodejs 内部调用，无凭证；后续改服务间令牌
                "/common/getLongId",
                "/admin/CosInfo/getFileName",
                "/admin/CosInfo/insertCosInfo",
                "/admin/region/allAreaMobileCode",
                //腾讯云回调
                "/superAdmin/compressUrl/callback",
                "/superAdmin/xinchacha/eventCallback",
                "/superAdmin/xinchacha/autoUpdateCallback",
                "/admin/exportFile/callback",
                // 爱签电子签章回调（授权完成 + 盖章结果）：第三方公网回调，无登录态，靠厂商 HMAC 验签
                "/admin/document/notify/**",
                // 方正审校回调：公网、无登录态，按 body 里的 jobId 对任务
                "/admin/infoApp/article/proofread/callback",
                "/**/server/**",
                "/admin/chamber/get_wxacode",
                "/admin/dashboard/formStat",
                "/admin/chamber/detail_mini",
                "/superAdmin/wechatWork/**",
                "/resource/pdf2Images/**").collect(Collectors.toList());
        //网站搬迁需要额外用到的接口，需要放行 供prod调用
        if (Constants.isDep()) {
            ignorePaths.add("/superAdmin/chamber/getAll");
            ignorePaths.add("/admin/infoApp/category/categoryList");
            ignorePaths.add("/superAdmin/webFetch/**");
        }
        return ignorePaths.toArray(new String[0]);
    }

}
