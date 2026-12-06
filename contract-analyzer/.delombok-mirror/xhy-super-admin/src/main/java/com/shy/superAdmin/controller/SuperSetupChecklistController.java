package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySetupChecklist;
import com.shy.db.service.SetupChecklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 超管查询控制台「搭建清单」已提交数据（xhy_setup_checklist）
 */
@RestController
@RequestMapping("/superAdmin/api/setupChecklist")
@Tag(name = "超管-搭建清单")
public class SuperSetupChecklistController {

    @Resource
    private SetupChecklistService setupChecklistService;

    @GetMapping("/detail")
    @Operation(summary = "按协会查询搭建清单详情（含各步骤填写内容）")
    public Object detail(@RequestParam Integer shId) {
        XhySetupChecklist raw = setupChecklistService.getByShId(shId);
        if (raw == null) {
            return ResponseUtil.ok(null);
        }
        XhySetupChecklist out = new XhySetupChecklist();
        BeanUtils.copyProperties(raw, out);
        if (StringUtils.isNotBlank(out.getMinaAccountPassword())) {
            out.setMinaAccountPassword("******");
        }
        if (StringUtils.isNotBlank(out.getGzhAccountPassword())) {
            out.setGzhAccountPassword("******");
        }
        return ResponseUtil.ok(out);
    }
}
