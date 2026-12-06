package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.service.SubscribeTemplateService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("${minaCp.name}/wx/subscribe")
public class WxSubscribeTemplateController {

    @Resource
    private SubscribeTemplateService subscribeTemplateService;

    @GetMapping("/templateId")
    public Object getTemplateIdByShId(@RequestParam Integer shId) {
        TkSubscribeTemplate template = subscribeTemplateService.getTemplateIdByScenarioId(shId, 3);
        if (template == null) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(template.getTemplateId());
    }


}
