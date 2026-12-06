package com.shy.open.ai.mina;

import com.shy.common.annotation.RequestUser;
import com.shy.db.service.MemberAgentQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 智能体会员开放接口：供自建 agent 服务（xhy-ai-agent）的会员工具调用。
 * <p>
 * 鉴权与隔离：Bearer visitorId 由 @RequestUser 解析为 userId，Service 内再取 user.getShId() 完成多租户隔离；
 * 会籍判定口径、单位定位、任职装配、证书组装全部下沉在 Service，Controller 保持薄层。
 */
@RestController
@RequestMapping("open/agent/member")
@Tag(name = "ai客服-会员开放接口")
public class MinaMemberController {

    @Autowired
    private MemberAgentQueryService memberAgentQueryService;

    @GetMapping("status")
    @Operation(summary = "用户会籍状态 + 在任任职（scope=self 只查本人；scope=company 才做单位会籍判定）")
    public Object status(@RequestUser Long userId, String scope) {
        return memberAgentQueryService.getMemberStatus(userId, scope);
    }

    @GetMapping("cert")
    @Operation(summary = "会员证书（取最新一张，其余只回数量）")
    public Object cert(@RequestUser Long userId) {
        return memberAgentQueryService.getMemberCert(userId);
    }

    @GetMapping("certs")
    @Operation(summary = "我的证书：人员证书 + 企业资质（与小程序「我的证书」口径一致，欠费时返回拦截标记）")
    public Object certs(@RequestUser Long userId) {
        return memberAgentQueryService.getMyCerts(userId);
    }

    @GetMapping("applies")
    @Operation(summary = "我的入会/任职申请进度（进行中优先；无进行中时回最近已完成最多 5 条）")
    public Object applies(@RequestUser Long userId) {
        return memberAgentQueryService.getMyApplies(userId);
    }

    @GetMapping("changeApplyConfig")
    @Operation(summary = "会员变更配置（单位变更流程/联系人直接编辑/是否有可维护单位）")
    public Object changeApplyConfig(@RequestUser Long userId) {
        return memberAgentQueryService.getChangeApplyConfig(userId);
    }
}
