package com.shy.common.interceptor;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shy.common.enums.Constants;
import com.shy.common.prop.RequestSignProperties;
import com.shy.common.util.*;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 请求签名校验
 */
@Component
public class SignValidInterceptor implements HandlerInterceptor {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignValidInterceptor.class);
    @Autowired
    private RequestSignProperties requestSignProperties;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;
    @Autowired
    private RedisUtil redisUtil;
    /**
     * 签名时间戳允许的时差（毫秒）。签名原文里带了时间戳，但服务端只拿它算摘要、从不校验新鲜度，
     * 截获的请求可以无限重放；这里限定有效窗口，取值需兼顾手机/PC 时钟偏差，可用配置覆盖。
     */
    @Value("${request.sign.timestampTolerance:600000}")
    private long signTimestampTolerance;
    /**
     * 已使用签名的去重键前缀。
     * 签名原文只覆盖参数、不含请求路径，不同接口带相同参数在同一时间戳调用时签名会完全一致，
     * 因此去重键必须带上「方法 + 路径 + 签名」，否则并行请求不同接口会被误判成重放。
     */
    private static final String SIGN_REPLAY_KEY_PREFIX = "sign:replay:";
    // 不需要编码的字符（对应JavaScript encodeURI的保留字符）
    private static final String UNRESERVED_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.!~*\'()";
    private static final String RESERVED_CHARS = ";/?:@&=+$#,";
    @Autowired
    private ObjectMapper objectMapper;
    /**
     * 会员端小程序 API 的映射前缀，与各 controller 上 ${minaCp.name} 同源（生产形如 mina）。
     * 未配置该前缀的服务（如资源、搜索服务）取空，由 {@link #getIsMina} 按非会员端处理。
     */
    @Value("${minaCp.name:}")
    private String minaCpName;

    public static boolean urlNeedSign(HttpServletRequest request) {
        if (RequestMethod.OPTIONS.name().equals(request.getMethod())) {
            return false;
        }
        String requestUri = request.getRequestURI();
        String refer = request.getHeader("Referer");
        //swagger文档
        if (CommonUtil.isNotBlank(refer) && refer.contains("doc.html")) {
            return false;
        }
        String contentType = request.getContentType();
        //过滤文件上传
        if (StringUtils.isNotBlank(contentType) && contentType.toLowerCase().contains("multipart")) {
            return false;
        }
        String clientIp = IpUtil.getClientIp();
        if (IpUtil.isInnerIp(clientIp)) {
            return false;
        }
        //过滤百度ueditor
        return  //过滤开放接口
        //过滤开放接口
        //过滤二维码
        //过滤对象存储操作（authV2 登录态接口恢复验签）
        //过滤回调
        //过滤回调
        //过滤企业微信
        //过滤活动现场
        //过滤脚本
        //过滤错误返回
        //过滤大数据
        //过滤超管
        // CosInfo 恢复验签（N-02 整改）：COS 信息登记接口由各端带 sign 的封装调用，豁免已移除
        //过滤小程序二维码
        // 支付业务接口恢复验签（N-02 整改）：/pay/ 豁免已移除，
        // 支付回调（notify/callback）由上方全局 notify/callback 豁免行兜底
        // 过滤数据源接口
        // 内部调用
        // 小程序签名密钥下发
        // 微信登录入口免签（code 不可伪造+频控兜底，密钥随登录下发）
        // AI 客服配置下发（小程序用 ticket 换取，H5 无登录态、拿不到签名密钥）
        // 通行证详情（通行证页的 H5 由小程序直接打开，5.11 版起才带登录态，兼容到该版本覆盖后与 Security 白名单同步移除）
        // 单页模式免签：朋友圈单页模式 wx.login 不可用，请求物理上无法签名
        !requestUri.contains("/open/") && !requestUri.contains("/api/") && !requestUri.contains("/qr/") && (!requestUri.contains("resource/cos") || requestUri.contains("authV2")) && !requestUri.toLowerCase().contains("notify") && !requestUri.toLowerCase().contains("callback") && !requestUri.toLowerCase().contains("resource/config") && !requestUri.contains("wechatWork") && !requestUri.contains("activityLive") && !requestUri.contains("/df/") && !requestUri.contains("/error") && !requestUri.contains("admin/signUp/batchSignUpByAdmin") && !requestUri.contains("superAdmin") && !requestUri.contains("getMinaSchema") && !requestUri.contains("cdnDomain/getAvailableDomain") && !requestUri.contains("dataSource/cdnDomain") && !requestUri.contains("DataSource") && !requestUri.contains("/favicon.ico") && !requestUri.contains("/doc.html") && !requestUri.contains("/dashboard/") && !requestUri.contains("webjars") && !requestUri.contains("/server/") && !requestUri.contains("/wx/sign/secretKey") && !requestUri.contains("/wx/user/wxLogin") && !requestUri.contains("/wx/aiBot/config") && !requestUri.contains("/wx/activity_user/pass") && !isPublicReadOnly(requestUri);
    }

    /**
     * 游客只读接口：朋友圈单页模式（scene 1154）没有登录态、wx.login 也不可用，
     * 分享页渲染必需的这些查询既无法签名、也无法带 token，只能免签且匿名可达。
     * <p>
     * 仅限游客口径的只读查询，写入与用户数据接口不在此列；传输完整性由 TLS 保证。
     * 授权侧（SecurityConfig）复用同一判定，避免两处清单各写一份后逐渐漂移。
     */
    public static boolean isPublicReadOnly(String requestUri) {
        return  // 新闻文章详情
        // 会员文章详情
        // 评论列表
        //特殊接口
        // 互动状态查询
        // 样式配置（分享页主题渲染必需）
        // 活动详情
        // 活动可否手签
        // 活动日程
        // 资源域名配置（分享页图片改址必需）
        (requestUri.contains("/wx/infoApp/news_events/") && requestUri.contains("/detail")) || (requestUri.contains("/wx/member_guide/") && requestUri.contains("/detail")) || requestUri.contains("/comment/list") || requestUri.contains("wx/h5cache/setUrl") || requestUri.contains("/wx/interactive/getInteractiveMap") || requestUri.contains("/wx/chamberConfig/minaStyleConfig") || (requestUri.contains("/wx/activity/") && requestUri.contains("detailV3")) || requestUri.contains("/wx/activity/canHandSign") || requestUri.contains("/wx/activity/agenda_list") || requestUri.contains("/dataSource/cdnDomain") || requestUri.contains("/wx/iconList"); // 活动工具栏图标
    }

    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) {
        // 跳过某些不需要验签的接口
        if (!urlNeedSign(request)) {
            return true;
        }
        String sign = request.getHeader("sign");
        String signTimeStamp = request.getHeader("signTimeStamp");
        if (StringUtils.isEmpty(sign) || StringUtils.isEmpty(signTimeStamp)) {
            throw new ValidateException("签名检验失败！");
        }
        // 时间戳新鲜度：截获的旧请求不能无限重放。窗口之外一律拒绝，时间戳非法直接按验签失败处理
        long signTime;
        try {
            signTime = Long.parseLong(signTimeStamp.trim());
        } catch (NumberFormatException e) {
            throw new ValidateException("签名检验失败！");
        }
        if (Math.abs(System.currentTimeMillis() - signTime) > signTimestampTolerance) {
            throw new ValidateException("请求已过期，请检查设备时间后重试！");
        }
        // 获取请求参数
        Map<String, Object> requestData = getRequestData(request);
        //小程序签名时使用了uriEncode编码，需要特殊处理
        boolean isMina = getIsMina(request);
        // g_options 传 object 的放开仅限旧版本（未达 token 签名阈值）：
        // 发版达阈值后不再放行，签名校验恢复完整（与 token 验签一刀切同口径）
        //小程序都升到4.8以后这个兼容逻辑可删
        if (isMina && !isTokenSignEnabled(requestData) && requestData.containsKey("g_options") && requestData.get("g_options").toString().toLowerCase().contains("object")) {
            return true;
        }
        // 验证签名
        boolean isValid = validateSignature(request, requestData, signTimeStamp, sign, isMina);
        if (!isValid) {
            throw new ValidateException("签名检验失败！");
        }
        // 防重放：只对可能产生副作用的请求去重（GET/HEAD 除外）。
        // 首页/官网一次并发十多个只读请求，参数与时间戳常常完全相同、签名必然一致，
        // 对只读请求去重会把正常并发误判成重放；只读请求的时效由上面的时间戳窗口约束。
        // 键里带「方法 + 路径 + 签名」是因为签名原文不含路径，不同接口同参并行时签名会相同。
        String method = request.getMethod();
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            long replaySeconds = Math.max(1, signTimestampTolerance / 1000);
            String replayKey = SIGN_REPLAY_KEY_PREFIX + method + ":" + request.getRequestURI() + ":" + sign;
            if (!Boolean.TRUE.equals(redisUtil.setIfAbsent(replayKey, "1", replaySeconds))) {
                throw new ValidateException("请勿重复提交！");
            }
        }
        return true;
    }

    private void removeQueryParameter(Map<String, Object> requestData, HttpServletRequest request) {
        String queryString = request.getQueryString();
        if (queryString == null) {
            return;
        }
        String[] pair = queryString.split("&");
        for (String pairStr : pair) {
            String[] keyValue = pairStr.split("=");
            if (keyValue.length == 2) {
                requestData.remove(keyValue[0]);
            }
        }
    }

    public boolean isJsonRequest(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }

    /**
     * 是否会员端小程序 API：按 Spring 已解析出的映射路径判定（{@code ${minaCp.name}} 前缀），不再看 Referer。
     * <p>
     * 不用 Referer 的原因：该头由调用方自行填写，不带就能落到非小程序分支、用已公开的静态密钥验签，
     * 等于把验签强度交给调用方选择；映射路径由服务端路由决定，调用方改不了。
     * 管理端（{@code /admin/**}）、秘书处小程序（{@code /minaAdmin/**}）不在该前缀下，口径不变。
     */
    private boolean getIsMina(HttpServletRequest request) {
        // 配置值统一去掉首尾斜杠：若配成 "/mina" 会拼出 "//mina/" 从而永不匹配，静默漏判
        String context = StringUtils.strip(minaCpName, "/");
        if (StringUtils.isBlank(context)) {
            // 未配置该前缀的服务上没有会员端接口，按非会员端处理
            return false;
        }
        Object mapped = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (mapped == null) {
            // 未命中任何映射（如 404）：按非会员端处理，后续由业务与错误处理接管
            return false;
        }
        // 前缀后必须紧跟 "/"：/minaAdmin、/minaBox 这类同名前缀不会被误判成会员端接口
        return mapped.toString().startsWith("/" + context + "/");
    }

    /**
     * 获取请求数据
     */
    private Map<String, Object> getRequestData(HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        // 获取查询参数
        request.getParameterMap().forEach((key, values) -> {
            if (values.length == 1) {
                data.put(key, values[0]);
            } else {
                data.put(key, Arrays.asList(values));
            }
        });
        return data;
    }

    private boolean validateSignature(HttpServletRequest request, Map<String, Object> requestData, String timestamp, String sign, boolean isMina) {
        try {
            boolean needEncode = false;
            if (isMina) {
                Object minaVersion = requestData.get("minaVersion");
                if (minaVersion == null) {
                    return false;
                }
                //4.8版本签名移除这两个参数
                if (StrUtil.compareVersion(minaVersion.toString(), "4.8") >= 0) {
                    requestData.remove("g_route");
                    requestData.remove("g_options");
                } else {
                    needEncode = true;
                }
            }
            //其他端json请求计算签名没有带路径上的参数，需要移除路径上的参数
            if (!isMina && isJsonRequest(request)) {
                removeQueryParameter(requestData, request);
            }
            // 新机制（签名重建 V-02）：token 直接作为签名密钥——token 随 Authorization 头携带，
            // 服务端用同一 token 重算比对，不依赖客户端内置密钥、无需 Redis 查询；
            // 攻击者无 token 无法伪造签名，token 生命周期内密钥天然跟随登录态
            if (isMina) {
                // 发版达到阈值（Redis 快照 release_version >= 5.8）后一律 token 验签，不分客户端版本：
                // 老客户端同样被 447 拒绝（其登录态已被 loginInfo 509 一刀切，签名侧同口径，升级前不可用）
                String minaVersion = requestData.get("minaVersion").toString();
                //判断数据库小程序正式版版本是否大于5.8，大于5.8必须走动态密钥验签
                if (isTokenSignEnabled(requestData)) {
                    String tokenKey = TokenUtils.resolveBearerToken(request);
                    return StringUtils.isNotBlank(tokenKey) && verifyWithSecretKey(requestData, timestamp, sign, tokenKey, needEncode);
                }
                //先用动态密钥验签，如果能过说明是体验版>5.8
                String tokenKey = TokenUtils.resolveBearerToken(request);
                if (StringUtils.isNotBlank(tokenKey) && verifyWithSecretKey(requestData, timestamp, sign, tokenKey, needEncode)) {
                    return true;
                }
                // 未达阈值（灰度期/未发布）：旧密钥验签，行为与现状一致
                String legacySecretKey = requestSignProperties.resolveSecretKey(true, minaVersion);
                return StringUtils.isNotBlank(legacySecretKey) && verifyWithSecretKey(requestData, timestamp, sign, legacySecretKey, needEncode);
            }
            // 非小程序端：配置/动态密钥
            String legacySecretKey = requestSignProperties.resolveSecretKey(false, null);
            return StringUtils.isNotBlank(legacySecretKey) && verifyWithSecretKey(requestData, timestamp, sign, legacySecretKey, needEncode);
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }

    /**
     * 判断当前请求的租户是否已启用 token 签名规则：
     * 按请求参数 xh_id 读 Redis 线上发布版本快照，达到阈值即启用。
     * 快照缺失（未发布过/键丢失）或 xh_id 缺失均视为「已启用」：
     * 前端自密钥清理（r40642）起已删除旧密钥、只能 token 签名，旧验签分支只会拒绝全部新包请求；
     * 与 BearAuthenticationConverter「快照缺失视为新版」口径保持一致
     */
    private boolean isTokenSignEnabled(Map<String, Object> requestData) {
        String releaseVersion = minaReleaseVersionUtil.getReleaseVersion(toShId(requestData.get("xh_id")));
        // 快照缺失（未发布过/键丢失）或 xh_id 无法解析成租户 id：一律视为「已启用」
        return releaseVersion == null || MinaReleaseVersionUtil.isVersionAtLeast(releaseVersion, Constants.MINA_TOKEN_SIGN_VERSION);
    }

    /**
     * 把请求参数里的 xh_id 转成租户 id。
     * 多值（数组）或非数字都当作未标识租户返回 null，与「快照缺失」口径一致，由调用方按已启用处理。
     */
    private Integer toShId(Object shId) {
        if (shId == null) {
            return null;
        }
        try {
            return Integer.valueOf(shId.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 用指定密钥生成签名字符串并比对（含小程序编码、emoji、换行处理）
     */
    private boolean verifyWithSecretKey(Map<String, Object> requestData, String timestamp, String sign, String secretKey, boolean needEncode) {
        String signStr = generateSignString(requestData, timestamp, secretKey);
        //小程序需要编码
        if (needEncode) {
            signStr = encodeURI(signStr);
        }
        // 检测签名字符串中是否包含 emoji
        if (EmojiUtil.containsEmojiComprehensive(signStr)) {
            signStr = EmojiUtil.encodeCompoundEmojis(signStr);
        }
        //换行符统一处理
        signStr = signStr.replace("\r\n", "\n");
        // 计算MD5值
        String calculatedSign = DigestUtils.md5DigestAsHex(signStr.getBytes(StandardCharsets.UTF_8));
        // 比较签名
        return calculatedSign.equals(sign);
    }

    private String encodeURI(String signStr) {
        if (signStr == null) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        for (char c : signStr.toCharArray()) {
            if (UNRESERVED_CHARS.indexOf(c) != -1 || RESERVED_CHARS.indexOf(c) != -1) {
                // 不需要编码的字符直接添加
                result.append(c);
            } else {
                // 需要编码的字符
                result.append(encodeChar(c));
            }
        }
        return result.toString();
    }

    private String encodeChar(char c) {
        if (c < 128) {
            // ASCII字符
            return String.format("%%%02X", (int) c);
        } else {
            // 非ASCII字符，使用UTF-8编码
            byte[] bytes = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
            StringBuilder encoded = new StringBuilder();
            for (byte b : bytes) {
                encoded.append(String.format("%%%02X", b & 255));
            }
            return encoded.toString();
        }
    }

    /**
     * 生成签名字符串（对应JavaScript的genSignStr函数，密钥由调用方指定）
     *
     * @param requestData 请求数据
     * @param timestamp   时间戳
     * @param secretKey   签名密钥
     * @return 签名字符串
     */
    private String generateSignString(Map<String, Object> requestData, String timestamp, String secretKey) {
        // 如果data为空，设为空Map
        if (requestData == null) {
            requestData = new HashMap<>();
        }
        // 获取所有key并排序
        List<String> sortedKeys = requestData.keySet().stream().sorted().collect(Collectors.toList());
        List<String> dataArr = new ArrayList<>();
        for (String key : sortedKeys) {
            Object value = requestData.get(key);
            // 过滤条件：不为null、不为空字符串、不为undefined
            if (value != null && !isEmptyValue(value)) {
                String keyValuePair;
                if (value instanceof Map || value instanceof List) {
                    // 对象类型，使用JSON序列化
                    try {
                        keyValuePair = key + "=" + objectMapper.writeValueAsString(value);
                    } catch (Exception e) {
                        log.error(e.getMessage());
                        continue; // 序列化失败则跳过
                    }
                } else {
                    // 其他类型直接转字符串
                    keyValuePair = key + "=" + value;
                }
                dataArr.add(keyValuePair);
            }
        }
        // 用&连接所有键值对
        String signStr = String.join("&", dataArr);
        if (StringUtils.isBlank(secretKey)) {
            return signStr + timestamp;
        }
        // 拼接时间戳和密钥
        return signStr + timestamp + secretKey;
    }

    /**
     * 判断值是否为空（对应JavaScript的过滤条件）
     */
    private boolean isEmptyValue(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof List) {
            return ((List<?>) value).isEmpty();
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        String strValue = String.valueOf(value);
        // 空白判定必须与前端 hasSignValue（!/^\s*$/.test(value)）完全一致，不能用 StringUtils.isBlank：
        // 它底层是 Character.isWhitespace，会把 U+001C~U+001F（含常用作分隔符的记录分隔符 U+001E）
        // 当成空白，从而把该字段从签名原文里过滤掉；而 JS 的 \s 不认这几个字符，前端仍会拼上
        // "key=值"，同一请求两端原文不同，MD5 比对必然失败（表现为「签名检验失败！」）。
        return isJsBlank(strValue) || strValue.equals("null") || strValue.equals("undefined");
    }

    /**
     * 判断字符串是否为「前端 JS 口径的空白串」：等价于 /^\s*$/ 为 true。
     * 只有整串都由下列字符组成才算空白，与前端过滤条件逐字符对齐。
     */
    private static boolean isJsBlank(String str) {
        if (str.isEmpty()) {
            return true;
        }
        for (int i = 0; i < str.length(); i++) {
            if (!isJsWhitespace(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 单个字符是否属于 JS 正则 \s 的字符集（ECMAScript 的 WhiteSpace ∪ LineTerminator）。
     * 与 Java Character.isWhitespace 的差异必须保留：不含 U+001C~U+001F，
     * 但包含 U+00A0、U+2007、U+202F、U+FEFF（这几个 Java 不认，若按 Java 口径会把
     * 前端已过滤掉的字段又拼进签名原文，同样验签失败）。
     */
    private static boolean isJsWhitespace(char c) {
        return c == '\t' || c == '\n' || c == '\013' || c == '\f' || c == '\r' || c == ' ' || c == ' ' || c == ' ' || (c >= ' ' && c <= ' ') || c == ' ' || c == ' ' || c == ' ' || c == ' ' || c == '　' || c == '﻿';
    }
}
