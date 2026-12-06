package com.shy.wx.controller;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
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
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 微信端申请中心模板
 */
@RestController
@RequestMapping("${minaCp.name}/wx/apply/template")
@Tag(name = "微信申请中心模板")
public class WxApplyTemplateController {

    @Resource
    private ApplyTemplateService applyTemplateService;
    @Resource
    private TokenUtils tokenUtils;

    @GetMapping("/applyEnableTemplates")
    @Operation(summary = "当前用户可发起的申请中心模板")
    public Object applyEnableTemplates(@RequestParam Integer shId, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipalWithOutCheck(request);
        List<XhyApplyTemplate> applyTemplates = applyTemplateService.applyEnableTemplates(shId, principal);
        return ResponseUtil.ok(applyTemplates);
    }
}
