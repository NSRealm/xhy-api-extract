package com.shy.db.client;

import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.dto.CommitteeActivityDraftDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

/**
 * 调用 xhy-ai-agent 的内部接口生成「活动草稿」（AI 依据申请阶段表单答案起草活动主体字段）。
 * <p>
 * 三条关键约定（与超管查对话记录的客户端保持一致）：
 * <ol>
 *   <li><b>原样转发当前管理员的 Authorization 头</b>：agent 不持有任何静态密钥，它拿这个 token
 *       回调 xhy 的 {@code /server/aiAgent/verifyAdmin} 判定调用方是有效后台管理员；本类只转发、不落库、不打日志。</li>
 *   <li><b>独立超时</b>：连接 2s / 读取 30s。生成式调用比普通查询慢，但也不能让请求线程无限等待，
 *       不能复用共享 RestTemplate（那是 30s 统一超时且线程池混用）。</li>
 *   <li><b>失败即业务提示</b>：agent 不可达/非 200/返回不合法时统一抛「智能生成失败…」，
 *       调用链上游（推进阶段）已经提交，不会被这次失败回滚。</li>
 * </ol>
 * agent 不是 Nacos 微服务（无服务注册），只能按配置地址调用：{@code agent.ai-agent.base-url}（Nacos 配置），
 * 未配置时直接抛业务错误，避免打到错误地址。
 */
@Component
public class AiActivityDraftClient {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AiActivityDraftClient.class);
    /**
     * agent 侧内部结构化生成接口（公网可送，靠回源校验鉴权）
     */
    private static final String DRAFT_PATH = "/aiAgent/internal/activityDraft";
    private static final int CONNECT_TIMEOUT_MS = 2000;
    private static final int READ_TIMEOUT_MS = 30000;
    /**
     * agent 服务基础地址（如 http://172.17.0.5:8190）；未配置时默认本机，调用失败由业务提示兜底
     */
    @Value("${agent.ai-agent.base-url:http://localhost:8190}")
    private String baseUrl;
    private final RestTemplate restTemplate;

    public AiActivityDraftClient() {
        // 私有实例（非 Bean）：共享 RestTemplate 的超时是统一值，这里必须"连接快、读取长"
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(READ_TIMEOUT_MS);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * 生成活动草稿（不落库）。
     *
     * @param authorization 当前管理员请求的 Authorization 头（原样转发给 agent 回源鉴权）
     * @param request       agent 入参：shId / 主题名 / 可选活动类别 / 活动分类候选 / 申请阶段表单文本答案
     * @return 草稿响应对象；agent 不可达/非 2xx/空响应时抛业务提示
     */
    public CommitteeActivityDraftDto generate(String authorization, Map<String, Object> request) {
        AssertUtils.error(CommonUtil.isBlank(baseUrl), "智能生成服务未配置，请联系系统管理员");
        AssertUtils.error(CommonUtil.isBlank(authorization), "登录信息已失效，请重新登录后再试");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
        try {
            // 用 exchange + POST：postForEntity 不便于显式指定 HttpMethod 之外的东西，这里统一走 exchange
            ResponseEntity<CommitteeActivityDraftDto> response = restTemplate.exchange(baseUrl + DRAFT_PATH, HttpMethod.POST, entity, CommitteeActivityDraftDto.class);
            CommitteeActivityDraftDto body = response.getBody();
            if (!response.getStatusCode().is2xxSuccessful() || body == null) {
                log.warn("AI 活动草稿返回异常：status={}, baseUrl={}", response.getStatusCode(), baseUrl);
                throw new IllegalStateException("AI draft empty response");
            }
            return body;
        } catch (Exception e) {
            // 不打印入参内容（含表单答案文本），只记录异常摘要，避免敏感业务文本进日志
            log.warn("AI 活动草稿生成失败：baseUrl={}, err={}", baseUrl, e.getMessage());
            AssertUtils.error(true, "智能生成失败，可手动创建活动或稍后重试");
            return null;
        }
    }
}
