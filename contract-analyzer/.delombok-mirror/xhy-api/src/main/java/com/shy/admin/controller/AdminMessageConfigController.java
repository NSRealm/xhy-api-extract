package com.shy.admin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.ZpMessageConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoli
 */
@RestController
@RequestMapping("/admin/message/config")
@Tag(name = "自动发送管理")
public class AdminMessageConfigController {

    @Resource
    private MessageService messageService;
    @Resource
    private ChamberConfigService chamberConfigService;

    @GetMapping("/list")
    @Operation(summary = "获取自动发送配置列表")
    public Object list(@RequestShId Integer shId) {
        Map<String, Object> result = new HashMap<>(2);
        List<ZpMessageConfig> list = messageService.getList(shId);
        result.put("list", list);
        long autoSendCount = list.stream().filter(e -> e.getAutoSend() != null && e.getAutoSend()).count();
        result.put("autoSendCount", autoSendCount);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getMessageConfig")
    @Operation(summary = "获取自动发送配置")
    public Object getMessageConfig(@RequestShId Integer shId, Integer type) {
        return ResponseUtil.ok(messageService.findByType(shId, type));
    }

    @PostMapping("/updateConfig")
    @Operation(summary = "修改自动发送配置")
    public Object updateConfig(@RequestBody ZpMessageConfig config) {
        messageService.update(config);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateRuleDays")
    @Operation(summary = "修改自动发送配置的规则天数")
    public Object updateRuleDays(@RequestBody ZpMessageConfig config) {
        messageService.updateRuleDays(config);
        return ResponseUtil.ok();
    }

    @GetMapping("/autoSmsSwitch")
    @Operation(summary = "获取自动短信全局开关")
    public Object autoSmsSwitch(@RequestShId Integer shId) {
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        Map<String, Object> result = new HashMap<>(1);
        result.put("autoSmsEnabled", config == null || config.getAutoSmsEnabled() == null || config.getAutoSmsEnabled());
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateAutoSmsSwitch")
    @Operation(summary = "修改自动短信全局开关")
    public Object updateAutoSmsSwitch(@RequestBody XhyGlobalConfig config, @RequestShId Integer shId) {
        if (config == null || config.getAutoSmsEnabled() == null) {
            throw new ValidateException("参数错误");
        }
        XhyGlobalConfig update = new XhyGlobalConfig();
        update.setId(shId);
        update.setAutoSmsEnabled(config.getAutoSmsEnabled());
        update.setUpdateTime(new Date());
        chamberConfigService.updateGlobalConfigSelective(update);
        return ResponseUtil.ok();
    }
}
