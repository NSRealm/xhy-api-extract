package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/superAdmin/chamberConfig")
public class SuperChamberConfigController {

    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private FormService formService;

    @GetMapping("globalConfig")
    public Object globalConfig(@RequestParam Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        return ResponseUtil.ok(globalConfig);
    }

    @GetMapping("formConfig")
    public Object formConfig(@RequestParam Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return ResponseUtil.ok(formConfig);
    }

    @PostMapping("updateGlobalConfig")
    public Object updateGlobalConfig(@Validated(Valid.Update.class) @RequestBody XhyGlobalConfig globalConfig) {
        chamberConfigService.updateGlobalConfig(globalConfig);
        return ResponseUtil.ok();
    }
}
