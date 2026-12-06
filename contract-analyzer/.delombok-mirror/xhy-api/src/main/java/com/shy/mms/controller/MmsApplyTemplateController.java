package com.shy.mms.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.service.ApplyTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * MMS 申请中心模板
 */
@RestController
@RequestMapping("/mms/apply/template")
@Tag(name = "MMS申请中心模板")
public class MmsApplyTemplateController {

    @Resource
    private ApplyTemplateService applyTemplateService;

    @GetMapping("/applyEnableTemplates")
    @Operation(summary = "当前用户可发起的申请中心模板")
    public Object applyEnableTemplates(@RequestParam Integer shId, @LoginInfo XhyPrincipal principal) {
        List<XhyApplyTemplate> applyTemplates = applyTemplateService.applyEnableTemplates(shId, principal);
        return ResponseUtil.ok(applyTemplates);
    }
}
