package com.shy.open.ai.mina;

import com.shy.common.annotation.RequestUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 智能体开放接口：供自建 agent 服务（xhy-ai-agent）解析租户/用户身份。
 * Bearer visitorId 鉴权，服务端反查 userId→shId；agent 侧对话记录按 shId/userId 落审计数据。
 * 注：模型 API Key 与系统提示词已改平台统一维护，不再经此接口下发。
 */
@RestController
@RequestMapping("open/agent/aiAgent")
public class MinaAiAgentController {

    @Autowired
    private UserService userService;

    @GetMapping("config")
    @Operation(summary = "获取租户/用户身份（shId/userId，供agent对话记录落库）")
    public Object config(@RequestUser Long userId) {
        XhyUser user = userService.getById(userId);
        // shId/userId：visitorId 是时效 token，过期后无法回溯到人，持久标识由服务端反查下发
        Map<String, Object> res = new HashMap<>(2);
        res.put("shId", user.getShId());
        res.put("userId", user.getId());
        return res;
    }
}
