package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.service.SubscribeTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/26
 */
@RestController
@RequestMapping("/superAdmin/subscribe/template")
public class SuperAdminSubscribeTemplateController {

    @Autowired
    private SubscribeTemplateService subscribeTemplateService;

    @GetMapping("list")
    public Object list(@RequestParam Integer shId) {
        List<TkSubscribeTemplate> templates = subscribeTemplateService.getByShId(shId);
        return ResponseUtil.ok(templates);
    }

    @PostMapping("submit")
    public Object submit(@RequestBody @Validated List<TkSubscribeTemplate> templates) {
        if (templates == null || templates.isEmpty()) {
            return ResponseUtil.badArgument();
        }
        subscribeTemplateService.submit(templates);
        return ResponseUtil.ok();
    }
}
