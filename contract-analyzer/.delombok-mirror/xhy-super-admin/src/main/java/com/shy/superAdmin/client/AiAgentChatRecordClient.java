package com.shy.superAdmin.client;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.shy.superAdmin.dto.AiChatRecordDetailVo;
import com.shy.superAdmin.dto.AiChatRecordQuery;
import com.shy.superAdmin.dto.AiChatTokenStatListVo;
import com.shy.superAdmin.dto.AiChatSessionPageVo;

/**
 * 调用 xhy-ai-agent 的内部查询接口（对话记录）。
 * <p>
 * 两个关键约定：
 * <ol>
 *   <li><b>原样转发超管的 {@code Authorization} 头</b>——agent 侧不持有任何静态密钥，它拿这个 token
 *       **回调 xhy** 判定是否平台超管（见 agent 的 {@code InternalAuthInterceptor}）。因此这里不做任何凭据加工，
 *       也**绝不打日志**。</li>
 *   <li><b>fail-fast 超时</b>（连接 1s / 读取 3s）：agent 不可达时超管页要立刻给出可读提示；
 *       不能复用共享的 {@code restTemplate} Bean（那是 30s 超时）。</li>
 * </ol>
 * agent 不是 Nacos 微服务（无服务注册），故只能按**地址**调用：地址走配置项
 * {@code agent.ai-agent.base-url}（Nacos 配置），未配置时默认本机 8190（便于联调），生产以配置为准。
 */
@Component
public class AiAgentChatRecordClient {

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final int CONNECT_TIMEOUT_MS = 1000;
    private static final int READ_TIMEOUT_MS = 3000;

    /** agent 服务基地址（如 http://172.17.0.5:8190 或内网域名）；未配置时默认本机 8190（便于联调），生产以 Nacos 配置为准 */
    @Value("${agent.ai-agent.base-url:http://localhost:8190}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public AiAgentChatRecordClient() {
        // 私有实例（非 Bean）：共享 restTemplate 超时 30s，这里必须快速失败
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(READ_TIMEOUT_MS);
        this.restTemplate = new RestTemplate(factory);
    }

    /** 列表：一行 = 一轮问答 */
    public AiChatSessionPageVo list(String authorization, AiChatRecordQuery query) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("shId", query.getShId());
        params.put("userId", query.getUserId());
        params.put("conversationId", query.getConversationId());
        params.put("keyword", query.getKeyword());
        params.put("status", query.getStatus());
        params.put("hasToolCalls", query.getHasToolCalls());
        params.put("startTime", query.getStartTime());
        params.put("endTime", query.getEndTime());
        params.put("page", query.getPage());
        params.put("size", query.getSize());
        return get(authorization, "/aiAgent/chatRecord/list", params, AiChatSessionPageVo.class);
    }

    /** 会话详情：整段会话的原始行 */
    public AiChatRecordDetailVo detail(String authorization, String conversationId, Integer limit) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("conversationId", conversationId);
        params.put("limit", limit);
        return get(authorization, "/aiAgent/chatRecord/detail", params, AiChatRecordDetailVo.class);
    }

    /** 按商会汇总 token */
    public AiChatTokenStatListVo stat(String authorization, Integer shId, String startTime, String endTime) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("shId", shId);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return get(authorization, "/aiAgent/chatRecord/stat", params, AiChatTokenStatListVo.class);
    }

    /** 统一 GET：只带 Authorization 与查询参数，空值不入 URI */
    private <T> T get(String authorization, String path, Map<String, Object> params, Class<T> type) {
        if (!StringUtils.hasText(baseUrl)) {
            // 配置缺失要显式报错：静默打到错误地址会让排查变成猜谜
            throw new IllegalStateException("未配置 agent.ai-agent.base-url（Nacos：xhy-super-admin.properties）");
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(trimTrailingSlash(baseUrl) + path);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            String text = String.valueOf(value);
            if (StringUtils.hasText(text)) {
                builder.queryParam(entry.getKey(), text);
            }
        }
        HttpHeaders headers = new HttpHeaders();
        // 原样转发超管 token：agent 回调 xhy 判定是否超管；此处不解析、不记录
        headers.set(HEADER_AUTHORIZATION, authorization);
        ResponseEntity<T> response = restTemplate.exchange(
                builder.build().encode(StandardCharsets.UTF_8).toUri(), HttpMethod.GET,
                new HttpEntity<Void>(headers), type);
        return response.getBody();
    }

    /** 去掉配置里可能多写的结尾斜杠，避免拼出 //internal 这种路径 */
    private String trimTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
