package com.shy.open.thirdPlatform.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySetupChecklist;
import com.shy.db.service.SetupChecklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("open/setupChecklist")
@Tag(name = "搭建清单")
public class OpenSetupChecklistController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenSetupChecklistController.class);
    @Autowired
    private SetupChecklistService setupChecklistService;

    @GetMapping("status")
    @Operation(summary = "查询搭建清单提交状态")
    public Object status(@RequestParam Integer shId) {
        XhySetupChecklist checklist = setupChecklistService.getByShId(shId);
        Map<String, Object> result = new HashMap<>();
        if (checklist != null) {
            result.put("submitted", true);
            result.put("status", checklist.getStatus());
            result.put("submitTime", checklist.getSubmitTime());
        } else {
            result.put("submitted", false);
        }
        return ResponseUtil.ok(result);
    }

    @PostMapping("submit")
    @Operation(summary = "提交搭建清单")
    public Object submit(@RequestBody XhySetupChecklist checklist) {
        if (checklist.getShId() == null) {
            return ResponseUtil.badArgument();
        }
        XhySetupChecklist savedChecklist = setupChecklistService.submit(checklist);
        return ResponseUtil.ok(savedChecklist);
    }
}
