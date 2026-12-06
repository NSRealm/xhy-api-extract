package com.info.proofread;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.info.config.FounderProofreadProperties;
import com.info.config.ProofreadProperties;
import com.shy.common.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 方正 HTML 审校。密钥只在发请求时从配置读取，日志不打印地址和密钥。
 */
@Component
public class FounderArticleProofreader implements ArticleProofreader {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FounderArticleProofreader.class);
    private static final String SYNC_PATH = "/book-review-api/api/doc/v4/reviewHtml";
    private static final String ASYNC_PATH = "/book-review-api/api/doc/v4/reviewHtmlAsync";
    private static final String STATE_PATH = "/book-review-api/api/doc/review/result/";
    private static final String RESULT_PATH = "/book-review-api/api/doc/review/getResultList/v4/";
    private static final int SYNC_TIMEOUT_MS = 60000;
    private static final int ASYNC_TIMEOUT_MS = 15000;
    @Resource
    private FounderProofreadProperties founderProperties;
    @Resource
    private ProofreadProperties proofreadProperties;

    @Override
    public boolean ready() {
        return ArticleProofreadTexts.VENDOR.equals(proofreadProperties.getVendor()) && configured();
    }

    @Override
    public ProofreadVendorResult submitSync(String html, String bid) {
        requireReady();
        String raw = post(SYNC_PATH, body(html, bid, null), SYNC_TIMEOUT_MS);
        return parseFinished(raw);
    }

    @Override
    public String submitAsync(String html, String bid, String callbackUrl) {
        requireReady();
        String raw = post(ASYNC_PATH, body(html, bid, callbackUrl), ASYNC_TIMEOUT_MS);
        return readJobId(parseRoot(raw));
    }

    @Override
    public ProofreadVendorResult fetchResult(String jobId) {
        requireReady();
        String stateRaw = get(STATE_PATH + encode(jobId));
        JSONObject state = objectData(parseRoot(stateRaw));
        String jobState = state.getString("jobState");
        if ("2".equals(jobState)) {
            return loadResult(jobId);
        }
        if (FounderResultParser.failedState(state)) {
            ProofreadVendorResult failed = new ProofreadVendorResult();
            failed.setFailed(true);
            failed.setMessage(FounderResultParser.messageOf(state, ArticleProofreadTexts.CALL_FAILED));
            return failed;
        }
        ProofreadVendorResult processing = new ProofreadVendorResult();
        processing.setProcessing(true);
        return processing;
    }

    @Override
    public String callbackUrl() {
        String base = founderProperties.getCallbackBaseUrl();
        if (StringUtils.isBlank(base)) {
            return null;
        }
        String trimmed = base.endsWith("/") ? base.substring(0, base.length() - 1) : base.trim();
        return trimmed + "/admin/infoApp/article/proofread/callback";
    }

    private ProofreadVendorResult loadResult(String jobId) {
        String raw = get(RESULT_PATH + encode(jobId));
        return parseFinished(raw);
    }

    private ProofreadVendorResult parseFinished(String raw) {
        JSONObject data = objectData(parseRoot(raw));
        if (FounderResultParser.failedState(data) && data.getJSONArray("detail") == null) {
            throw new BizException(FounderResultParser.messageOf(data, ArticleProofreadTexts.CALL_FAILED));
        }
        ProofreadVendorResult result = new ProofreadVendorResult();
        result.setFinished(true);
        result.setJobId(data.getString("jobId"));
        result.setCharCount(FounderResultParser.charCountOf(data));
        result.setItems(FounderResultParser.itemsOf(data));
        return result;
    }

    private JSONObject body(String html, String bid, String callbackUrl) {
        JSONObject body = new JSONObject();
        body.put("text", html);
        String etype = StringUtils.trimToNull(founderProperties.getEtype());
        if (etype != null) {
            body.put("etype", etype);
        }
        body.put("bid", bid);
        if (StringUtils.isNotBlank(callbackUrl)) {
            body.put("callbackUrl", callbackUrl);
        }
        return body;
    }

    private String post(String path, JSONObject body, int timeoutMs) {
        log.info("方正审校提交 path={}", path);
        HttpResponse response = HttpRequest.post(endpoint(path)).timeout(timeoutMs).body(body.toJSONString(), "application/json;charset=UTF-8").execute();
        return readBody(response);
    }

    private String get(String path) {
        log.info("方正审校查询 path={}", path);
        HttpResponse response = HttpRequest.get(endpoint(path)).timeout(ASYNC_TIMEOUT_MS).execute();
        return readBody(response);
    }

    private String readBody(HttpResponse response) {
        if (response == null || !response.isOk()) {
            int status = response == null ? 0 : response.getStatus();
            log.error("方正审校HTTP失败 status={}", status);
            throw new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
        return response.body();
    }

    private JSONObject parseRoot(String raw) {
        JSONObject root;
        try {
            root = JSON.parseObject(raw);
        } catch (Exception ex) {
            throw new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
        if (root == null || root.getIntValue("status") != 0) {
            String message = root == null ? null : root.getString("message");
            throw new BizException(StringUtils.isBlank(message) ? ArticleProofreadTexts.CALL_FAILED : message);
        }
        return root;
    }

    private JSONObject objectData(JSONObject root) {
        JSONObject data = root.getJSONObject("data");
        if (data == null) {
            throw new BizException(FounderResultParser.messageOf(root, ArticleProofreadTexts.CALL_FAILED));
        }
        return data;
    }

    private String readJobId(JSONObject root) {
        Object data = root.get("data");
        if (data instanceof String && StringUtils.isNotBlank((String) data)) {
            return ((String) data).trim();
        }
        if (data instanceof JSONObject) {
            String jobId = ((JSONObject) data).getString("jobId");
            if (StringUtils.isNotBlank(jobId)) {
                return jobId.trim();
            }
        }
        throw new BizException(ArticleProofreadTexts.CALL_FAILED);
    }

    private void requireReady() {
        if (!ArticleProofreadTexts.VENDOR.equals(proofreadProperties.getVendor()) || !configured()) {
            throw new BizException(ArticleProofreadTexts.NOT_CONFIGURED);
        }
    }

    private boolean configured() {
        return StringUtils.isNotBlank(founderProperties.getUrl()) && StringUtils.isNotBlank(founderProperties.getSecretId()) && StringUtils.isNotBlank(founderProperties.getSecretKey());
    }

    private String endpoint(String path) {
        String base = founderProperties.getUrl().trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + path + "?secretId=" + encode(founderProperties.getSecretId()) + "&secretKey=" + encode(founderProperties.getSecretKey());
    }

    private String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Exception ex) {
            throw new BizException(ArticleProofreadTexts.CALL_FAILED);
        }
    }
}
