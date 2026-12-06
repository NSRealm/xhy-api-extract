package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMinaStyleConfig;
import com.shy.db.entity.XhyPhoneListConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author lxl
 * @Description 配置相关api
 * @createTime 2024年03月22日 09:59:00
 */
@RequestMapping("${minaCp.name}/wx/chamberConfig")
@RestController
public class WxChamberConfigController {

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

    @GetMapping("minaStyleConfig")
    public Object minaStyleConfig(@RequestParam Integer shId) {
        XhyMinaStyleConfig minaStyleConfig = chamberConfigService.getMinaStyleConfig(shId);
        return ResponseUtil.ok(minaStyleConfig);
    }

    @GetMapping("phoneListConfig")
    public Object phoneListConfig(@RequestParam Integer shId) {
        XhyPhoneListConfig phoneListConfig = chamberConfigService.getPhotoListConfig(shId);
        return ResponseUtil.ok(phoneListConfig);
    }

    @GetMapping("branchColumnConfig")
    @Operation(summary = "分支机构栏目配置")
    public Object branchColumnConfig(@RequestParam Integer shId,
                                     @RequestParam(required = false) Integer branchId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig == null) {
            return ResponseUtil.ok();
        }
        //处理分支机构栏目 存在动态则添加分支机构所有栏目
        if(branchId != null){
            chamberConfigService.dealBranchColumnsConfig(globalConfig, shId, branchId);
        }

        return ResponseUtil.ok(globalConfig.getBranchColumnConfig());
    }

}
