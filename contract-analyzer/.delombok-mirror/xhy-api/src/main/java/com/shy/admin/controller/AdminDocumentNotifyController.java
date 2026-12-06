package com.shy.admin.controller;

import com.shy.common.exception.BizException;
import com.shy.db.asign.AiQianException;
import com.shy.db.service.DocumentAsignAuthService;
import com.shy.db.service.DocumentSealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;

/**
 * 爱签回调（公网免登）。
 * <p>
 * **为什么挂在 {@code /admin/document/notify/**} 而不是 {@code /server/**}**：
 * 本项目 {@code /server/**} 是服务间 Feign 内部通道（{@code xhy-api} 下 26 个 {@code /server/xxx} 全是内部接口），
 * 而公网第三方回调的既有落点都在 {@code /admin/**}（{@code /admin/pay_notify/refund/notify}、
 * {@code /admin/exportFile/callback} 等）。放在 {@code /server} 下要赌 nginx 是否对外暴露该前缀，
 * 一旦没暴露就是"回调静默不到"——{@code personId} 永远拿不到、授权永远卡在未认证，且我们这边一条日志都没有。
 * <p>
 * 免登与免验签的生效方式：路径已加入 {@code SecurityConfig} 白名单，且含 {@code notify}
 * （{@code SignValidInterceptor} 对含 notify 的 URI 跳过自有签名校验）。
 * <p>
 * 三个硬要求（二期 §4.5）：
 * ① 收**原始字节流**（{@code byte[]}）——先反序列化再序列化会导致验签失败；
 * ② 只按 body 里的合同号反查，**不信 URL 参数**（授权回调例外：body 无协会标识，只能靠 notifyUrl 上的 shId）；
 * ③ 返回 200 纯文本（爱签对 [100,400) 视为成功），验签失败 401、解析失败 400、异常 500 让它重试。
 */
@RestController
@RequestMapping("/admin/document/notify")
@Tag(name = "公文-爱签回调")
public class AdminDocumentNotifyController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminDocumentNotifyController.class);
    /**
     * 爱签回调签名头
     */
    private static final String HEADER_TIMESTAMP = "X-ASSA-Timestamp";
    private static final String HEADER_SIGNATURE = "X-ASSA-Signature";
    @Resource
    private DocumentAsignAuthService documentAsignAuthService;
    @Resource
    private DocumentSealService documentSealService;

    /**
     * 授权完成回调：带 companyId + personId（personId 只有这里能给）。
     * 回调 body 里没有协会标识，落库靠 notifyUrl 上带的 {@code shId}。
     */
    @PostMapping(value = "/asignAuth", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "爱签授权完成回调")
    public ResponseEntity<String> asignAuth(@RequestBody(required = false) byte[] rawBody, @RequestParam(required = false) String shId, @RequestHeader(value = HEADER_TIMESTAMP, required = false) String timestamp, @RequestHeader(value = HEADER_SIGNATURE, required = false) String signature) {
        String body = rawBody == null ? "" : new String(rawBody, StandardCharsets.UTF_8);
        log.info("收到爱签授权回调 shId={} bodyLength={}", shId, body.length());
        try {
            boolean ok = documentAsignAuthService.updateAuthFromCallback(shId, body);
            if (!ok) {
                // 缺 shId / 缺 companyId：落不了库，但也不能让爱签无限重试，返回 200 并记日志
                log.error("爱签授权回调无法落库 shId={} body={}", shId, body);
            }
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            log.error("爱签授权回调处理异常 shId={}", shId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }

    /**
     * 盖章结果回调：验签 → 按合同号幂等落库 → 取盖章件。
     */
    @PostMapping(value = "/asignSeal", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "爱签盖章结果回调")
    public ResponseEntity<String> asignSeal(@RequestBody(required = false) byte[] rawBody, HttpServletRequest request, @RequestHeader(value = HEADER_TIMESTAMP, required = false) String timestamp, @RequestHeader(value = HEADER_SIGNATURE, required = false) String signature) {
        String body = rawBody == null ? "" : new String(rawBody, StandardCharsets.UTF_8);
        // query 必须取原始串（验签材料的一部分），不能用 @RequestParam 单取某个参数
        String query = request == null ? "" : request.getQueryString();
        log.info("收到爱签盖章回调 timestamp={} bodyLength={}", timestamp, body.length());
        try {
            boolean ok = documentSealService.updateSealFromCallback(timestamp, query, body, signature);
            if (!ok) {
                // 验签失败：401 且不写库
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalid signature");
            }
            return ResponseEntity.ok("success");
        } catch (AiQianException e) {
            // 只有"验签失败"才是 401（不让爱签无限重试）；其余爱签侧业务错误按 400
            if (DocumentSealService.SIGN_INVALID_CODE.equals(e.getCode())) {
                log.warn("爱签盖章回调验签失败，拒收");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("invalid signature");
            }
            log.warn("爱签盖章回调业务失败：{}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("rejected");
        } catch (BizException e) {
            // 参数缺失等业务校验：400，同样不写库
            log.warn("爱签盖章回调被拒：{}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("rejected");
        } catch (Exception e) {
            // 解析/网络等异常返回 500，让爱签按策略重试
            log.error("爱签盖章回调处理异常", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("error");
        }
    }
}
