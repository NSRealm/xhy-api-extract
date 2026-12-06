package com.shy.wx.controller;


import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
import com.shy.db.entity.XhyAiAgentConfig;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.AiAgentConfigService;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/${minaCp.name}/wx/aiBot")
@Tag(name= "ai客服api")
public class WxAiBotController {

    @Resource
    private UserService userService;
    @Resource
    private AiAgentConfigService aiAgentConfigService;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private TokenUtils tokenUtils;

    @GetMapping("appDetail")
    @Operation(summary = "应用详情（自建agent后返回租户配置摘要）")
    public Object appDetail(@RequestParam Integer shId){
        // 下线拦截：超管下线后小程序端不可用
        aiAgentConfigService.assertOnline(shId);
        XhyAiAgentConfig config = aiAgentConfigService.getByShId(shId);
        Map<String, Object> res = new HashMap<>(4);
        // 字段原样返回（未配置为 null，前端判空处理）
        res.put("botName", config.getAgentName());
        res.put("avatar", config.getAvatar());
        res.put("online", !Boolean.FALSE.equals(config.getOnline()));
        return ResponseUtil.ok(res);
    }

    /**
     * 悬浮球轻量数据：本地配置表查询（上线/名称/头像），免云 API 调用，悬浮球每次出现实时拉取
     */
    @GetMapping("floatInfo")
    @Operation(summary = "悬浮球轻量数据")
    public Object floatInfo(@RequestParam Integer shId) {
        return ResponseUtil.ok(aiAgentConfigService.floatInfo(shId));
    }

    /**
     * H5 端用 baseTicket 换取 aiBot 会话配置（botName/avatar/welcomeMessage/appKey/visitorBizId）。
     * 背景：小程序 web-view 内的 H5 没有小程序登录态，无法直接调登录鉴权接口，
     * 故小程序侧通过 /wx/user/baseTicket 生成短时效 ticket（3 分钟），H5 拿 ticket 在此换取数据，
     * 避免把配置直接拼在 URL 上泄露。
     * 新版对话端接口（HTTP SSE /adp/v2/chat）由 H5 直连腾讯云，需要下发 AppKey 与 VisitorId。
     */
    @GetMapping("config")
    @Operation(summary = "根据ticket换取aiBot会话配置")
    public Object config(@RequestParam String ticket) {
        // 校验票据：open_ticket: 前缀由 baseTicket 接口写入（值为 userId，3 分钟有效）
        Object ticketInfo = redisUtil.get(Constants.OPEN_TICKET + ticket);
        if (ticketInfo == null) {
            return ResponseUtil.fail(-1, "票据已过期");
        }
        Long userId;
        try {
            userId = Long.valueOf(ticketInfo.toString());
        } catch (NumberFormatException e) {
            return ResponseUtil.fail(-1, "票据信息异常");
        }

        // 按 userId 反查用户与租户，防止横向越权
        XhyUser user = userService.getById(userId);
        if (user == null) {
            return ResponseUtil.fail(-1, "用户不存在");
        }
        // 下线拦截：超管下线后 H5 无法换取会话配置
        try {
            aiAgentConfigService.assertOnline(user.getShId());
        } catch (ValidateException e) {
            return ResponseUtil.fail(-1, e.getMessage());
        }
        // 应用配置：自建 agent 后展示三件套只读 xhy_ai_agent_config（不再依赖 LKE 云 API）；
        // VisitorBizId 用平台 token 串（LKE 访客ID有格式要求，纯数字 userId 会被 460001 拒绝）；
        // Redis 无 token 说明登录态已失效，直接报错让用户重新进入小程序
        String visitorBizId = tokenUtils.getMinaTokenValue(userId);
        if (StringUtils.isBlank(visitorBizId)) {
            return ResponseUtil.fail(-1, "登录态已失效，请重新进入小程序");
        }
        XhyAiAgentConfig agentConfig = aiAgentConfigService.getByShId(user.getShId());

        // 组装返回：字段名与 H5 原有 URL 参数（botName/avatar/welcomeMessage）保持一致；
        // appKey 是自建 agent 后拼的占位串，新版 H5 已不再上行（真实身份以 visitorBizId 反查为准）；
        // 这里暂时保留该字段仅为一个发版窗口的兼容——旧版 H5 构建仍会因缺字段判"换取失败"，前端发版后可删
        Map<String, Object> res = new HashMap<>(8);
        res.put("appKey", "agent-" + user.getShId());
        // assertOnline 已保证 agentConfig 非 null；botName 缺省给平台默认名，其余字段原样返回（null 前端判空）
        res.put("botName", StringUtils.isNotBlank(agentConfig.getAgentName()) ? agentConfig.getAgentName() : "AI助手");
        res.put("avatar", agentConfig.getAvatar());
        res.put("welcomeMessage", agentConfig.getWelcomeMessage());
        res.put("visitorBizId", visitorBizId);
        res.put("shId", user.getShId());
        // 注意：ticket 不在此处删除，靠 3 分钟 TTL 自然过期——H5 刷新页面时可用同一 ticket 重复换取，避免白屏
        return ResponseUtil.ok(res);
    }

}
