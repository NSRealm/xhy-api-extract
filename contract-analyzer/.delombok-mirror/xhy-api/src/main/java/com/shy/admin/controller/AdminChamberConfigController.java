package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.BusinessCardConfigDto;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.UpdateOfferApplyBranchConfigDto;
import com.shy.db.dto.UpdateOfferApplyPayedToDto;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author lxl
 * @Description 配置相关api
 * @createTime 2024年03月22日 09:59:00
 */
@RequestMapping("admin/chamberConfig")
@RestController
@Tag(name = "配置相关api")
public class AdminChamberConfigController {

    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private UserPointService userPointService;
    @Autowired
    private FormService formService;

    @GetMapping("globalConfig")
    public Object globalConfig(@RequestShId Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        return ResponseUtil.ok(globalConfig);
    }

    @GetMapping("formConfig")
    public Object formConfig(@RequestShId Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        return ResponseUtil.ok(formConfig);
    }

    @GetMapping("processConfig")
    public Object processConfig(@RequestShId Integer shId) {
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(shId);
        return ResponseUtil.ok(processConfig);
    }

    @PostMapping("updateProcessConfig")
    public Object updateProcessConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) XhyGlobalProcessConfig processConfig) {
        // 全局配置主键即租户 id，强制按登录租户落库
        processConfig.setId(shId);
        processTemplateService.updateProcessConfig(processConfig);
        return ResponseUtil.ok();
    }

    @PostMapping("updateGlobalConfig")
    public Object updateGlobalConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyGlobalConfig globalConfig) {
        globalConfig.setId(shId);
        chamberConfigService.updateGlobalConfig(globalConfig);
        return ResponseUtil.ok();
    }

    @GetMapping("scoreConfig")
    public Object scoreConfig(@RequestShId Integer shId) {
        return ResponseUtil.ok(userPointService.getScoreConfig(shId));
    }

    @PostMapping("updateScoreConfig")
    public Object updateScoreConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyGlobalScoreConfig scoreConfig) {
        scoreConfig.setId(shId);
        userPointService.updateScoreConfigWithOutSelective(scoreConfig);
        return ResponseUtil.ok();
    }

    @Operation(summary = "获取小程序配置")
    @GetMapping("minaStyleConfig")
    public Object minaStyleConfig(@RequestShId Integer shId) {
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        return ResponseUtil.ok(minaStyleConfig);
    }

    @Operation(summary = "更新小程序配置", parameters = {
            @Parameter(name = "minaStyleConfig", description = "小程序配置")
    })
    @PostMapping("updateMinaStyleConfig")
    public Object updateMinaStyleConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) @RequestBody XhyMinaStyleConfig minaStyleConfig) {
        minaStyleConfig.setId(shId);
        chamberConfigService.updateMinaStyleConfig(minaStyleConfig);
        return ResponseUtil.ok();
    }

    @GetMapping("phoneListConfig")
    public Object phoneListConfig(@RequestShId Integer shId) {
        XhyPhoneListConfig phoneListConfig = chamberConfigService.getPhotoListConfig(shId);
        return ResponseUtil.ok(phoneListConfig);
    }

    @PostMapping("updatePhoneListConfig")
    public Object updatePhoneListConfig(@RequestShId Integer shId, @Validated(Valid.Update.class) XhyPhoneListConfig phoneListConfig) {
        phoneListConfig.setId(shId);
        chamberConfigService.updatePhoneListConfig(phoneListConfig);
        return ResponseUtil.ok();
    }

    @GetMapping("offerApplyBranchConfig")
    @Operation(summary = "申请所属/机构可选范围配置")
    public Object offerApplyBranchConfig(@RequestShId Integer shId, String mode) {
        return ResponseUtil.ok(chamberBranchService.getOfferApplyBranchConfig(shId, mode));
    }

    @PostMapping("updateOfferApplyBranchConfig")
    @Operation(summary = "更新申请所属/机构可选范围配置")
    public Object updateOfferApplyBranchConfig(@Validated @RequestBody UpdateOfferApplyBranchConfigDto dto) {
        chamberBranchService.updateOfferApplyBranchConfig(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("updateOfferApplyPayedTo")
    @Operation(summary = "更新任职申请的会籍缴费限制（payedTo 为空表示清除限制）")
    public Object updateOfferApplyPayedTo(@Validated @RequestBody UpdateOfferApplyPayedToDto dto) {
        chamberConfigService.updateOfferApplyPayedTo(dto.getShId(), dto.getPayedTo());
        return ResponseUtil.ok();
    }

}
