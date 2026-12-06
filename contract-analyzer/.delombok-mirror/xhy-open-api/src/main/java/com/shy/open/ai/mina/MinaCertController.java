package com.shy.open.ai.mina;

import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shy.common.annotation.RequestUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.CertAgentQueryService;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * AI 智能体证书开放接口：给小程序 AI 助手提供「可在线申请的证书」列表。
 * <p>
 * 鉴权与其他 /open/agent/** 一致：visitorId 作 Bearer，服务端反查 userId → shId，
 * 工具层不接收、也不信任任何租户标识入参。
 */
@RestController
@RequestMapping("open/agent/cert")
@Tag(name = "AI 智能体-证书")
public class MinaCertController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MinaCertController.class);
    @Resource
    private UserService userService;
    @Resource
    private CertAgentQueryService certAgentQueryService;

    @GetMapping("applicable")
    @Operation(summary = "可在线申请的证书模板（人员证书 + 企业证书，按 shId 隔离）")
    public Object applicable(@RequestUser Long userId) {
        // 租户从登录用户反查，保证只能看到当前组织配置的申请流程
        XhyUser user = userService.getById(userId);
        return certAgentQueryService.listApplicable(user == null ? null : user.getShId());
    }

    @GetMapping("applies")
    @Operation(summary = "我的证书申请进度（审核中/已退回，含当前节点与退回原因）")
    public Object applies(@RequestUser Long userId) {
        XhyUser user = userService.getById(userId);
        return certAgentQueryService.listCertApplies(user == null ? null : user.getShId(), userId);
    }
}
