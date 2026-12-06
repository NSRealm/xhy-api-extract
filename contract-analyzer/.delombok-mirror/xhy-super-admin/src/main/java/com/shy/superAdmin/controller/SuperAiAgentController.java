package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyAiAgentConfig;
import com.shy.db.service.AiAgentConfigService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 * 超管：AI 智能体租户配置（展示三件套 + 上下线；模型 Key/提示词平台统一维护，不在租户维度配置）。
 */
@RestController
@RequestMapping("/superAdmin/aiAgent")
public class SuperAiAgentController {
    @Autowired
    private AiAgentConfigService aiAgentConfigService;

    /**
     * 超管列表：已配置 AI 智能体的商会（分页 + 商会名模糊搜索）
     */
    @GetMapping("list")
    @Operation(summary = "已配置AI智能体的商会列表")
    public Object list(@RequestParam(required = false) String name, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(aiAgentConfigService.list(name, page, size));
    }

    /**
     * 详情：租户配置（名字/头像/欢迎语/上线状态），未配置返回空字段
     */
    @GetMapping("detail")
    @Operation(summary = "租户AI智能体配置详情")
    public Object detail(@RequestParam Integer shId) {
        XhyAiAgentConfig config = aiAgentConfigService.getByShId(shId);
        Map<String, Object> res = new HashMap<>(5);
        // 字段原样返回（未配置为 null，前端判空处理）
        res.put("agentName", config == null ? null : config.getAgentName());
        res.put("avatar", config == null ? null : config.getAvatar());
        res.put("welcomeMessage", config == null ? null : config.getWelcomeMessage());
        res.put("online", config != null && !Boolean.FALSE.equals(config.getOnline()));
        return ResponseUtil.ok(res);
    }


    /**
     * 保存参数全部走 body（网关下 @RequestBody 与 @RequestParam 混用会丢 query 参数）。
     */
    public static class SaveConfigBody {
        private Integer shId;
        private String agentName;
        private String avatar;
        private String welcomeMessage;

        public SaveConfigBody() {
        }

        public Integer getShId() {
            return this.shId;
        }

        public String getAgentName() {
            return this.agentName;
        }

        public String getAvatar() {
            return this.avatar;
        }

        public String getWelcomeMessage() {
            return this.welcomeMessage;
        }

        public void setShId(final Integer shId) {
            this.shId = shId;
        }

        public void setAgentName(final String agentName) {
            this.agentName = agentName;
        }

        public void setAvatar(final String avatar) {
            this.avatar = avatar;
        }

        public void setWelcomeMessage(final String welcomeMessage) {
            this.welcomeMessage = welcomeMessage;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SuperAiAgentController.SaveConfigBody)) return false;
            final SuperAiAgentController.SaveConfigBody other = (SuperAiAgentController.SaveConfigBody) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$shId = this.getShId();
            final Object other$shId = other.getShId();
            if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
            final Object this$agentName = this.getAgentName();
            final Object other$agentName = other.getAgentName();
            if (this$agentName == null ? other$agentName != null : !this$agentName.equals(other$agentName)) return false;
            final Object this$avatar = this.getAvatar();
            final Object other$avatar = other.getAvatar();
            if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
            final Object this$welcomeMessage = this.getWelcomeMessage();
            final Object other$welcomeMessage = other.getWelcomeMessage();
            if (this$welcomeMessage == null ? other$welcomeMessage != null : !this$welcomeMessage.equals(other$welcomeMessage)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SuperAiAgentController.SaveConfigBody;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $shId = this.getShId();
            result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
            final Object $agentName = this.getAgentName();
            result = result * PRIME + ($agentName == null ? 43 : $agentName.hashCode());
            final Object $avatar = this.getAvatar();
            result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
            final Object $welcomeMessage = this.getWelcomeMessage();
            result = result * PRIME + ($welcomeMessage == null ? 43 : $welcomeMessage.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SuperAiAgentController.SaveConfigBody(shId=" + this.getShId() + ", agentName=" + this.getAgentName() + ", avatar=" + this.getAvatar() + ", welcomeMessage=" + this.getWelcomeMessage() + ")";
        }
    }

    @PostMapping("saveConfig")
    @Operation(summary = "保存租户AI智能体配置（名字/头像/欢迎语）")
    public Object saveConfig(@RequestBody SaveConfigBody body) {
        aiAgentConfigService.save(body.getShId(), body.getAgentName(), body.getAvatar(), body.getWelcomeMessage());
        return ResponseUtil.ok();
    }


    /**
     * 上下线切换参数全部走 body（网关下混用 @RequestBody/@RequestParam 会丢 query 参数）
     */
    public static class ToggleOnlineBody {
        private Integer shId;
        private Boolean online;

        public ToggleOnlineBody() {
        }

        public Integer getShId() {
            return this.shId;
        }

        public Boolean getOnline() {
            return this.online;
        }

        public void setShId(final Integer shId) {
            this.shId = shId;
        }

        public void setOnline(final Boolean online) {
            this.online = online;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof SuperAiAgentController.ToggleOnlineBody)) return false;
            final SuperAiAgentController.ToggleOnlineBody other = (SuperAiAgentController.ToggleOnlineBody) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$shId = this.getShId();
            final Object other$shId = other.getShId();
            if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
            final Object this$online = this.getOnline();
            final Object other$online = other.getOnline();
            if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof SuperAiAgentController.ToggleOnlineBody;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $shId = this.getShId();
            result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
            final Object $online = this.getOnline();
            result = result * PRIME + ($online == null ? 43 : $online.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "SuperAiAgentController.ToggleOnlineBody(shId=" + this.getShId() + ", online=" + this.getOnline() + ")";
        }
    }

    @PostMapping("toggleOnline")
    @Operation(summary = "切换AI智能体上下线（下线后悬浮球隐藏、对话不可用）")
    public Object toggleOnline(@RequestBody ToggleOnlineBody body) {
        aiAgentConfigService.toggleOnline(body.getShId(), Boolean.TRUE.equals(body.getOnline()));
        return ResponseUtil.ok();
    }
}
