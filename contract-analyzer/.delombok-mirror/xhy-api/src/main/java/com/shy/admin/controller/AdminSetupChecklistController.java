package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySetupChecklist;
import com.shy.db.service.SetupChecklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/setupChecklist")
public class AdminSetupChecklistController {

    @Autowired
    private SetupChecklistService setupChecklistService;

    @GetMapping("detail")
    public Object detail(@RequestShId Integer shId) {
        XhySetupChecklist checklist = setupChecklistService.getByShId(shId);
        return ResponseUtil.ok(checklist);
    }

    @PostMapping("submit")
    public Object submit(@RequestBody XhySetupChecklist checklist, @RequestShId Integer shId) {
        // 清单归属只取登录令牌
        checklist.setShId(shId);
        XhySetupChecklist savedChecklist = setupChecklistService.submit(checklist);
        return ResponseUtil.ok(savedChecklist);
    }
}
