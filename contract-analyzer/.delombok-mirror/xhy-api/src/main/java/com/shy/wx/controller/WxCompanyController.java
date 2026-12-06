package com.shy.wx.controller;

import com.shy.db.service.MemberCompanyService;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormService;
import com.shy.db.service.UserApplyConfigService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/19
 */
@RestController
@RequestMapping("${minaCp.name}/wx/company")
public class WxCompanyController {

    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Autowired
    private FormService formService;

    @GetMapping("companyList")
    public Object companyList(@RequestParam Integer shId, String companyName, Integer tagId, @RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size){
        Map<String, Object> companyList = MemberCompanyService.getCompanyList(shId, companyName, tagId, page, size);
        return ResponseUtil.ok(companyList);
    }

    @GetMapping("/registerFields")
    @Operation(summary = "获取单位注册字段")
    public Object registerFields(@RequestParam Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> companyRegisterFields = formService.getFields(shId, formConfig.getCompanyForm(), true);
        return ResponseUtil.ok(companyRegisterFields);
    }

    @PostMapping("register/commit")
    @Operation(summary = "提交单位注册信息")
    @Idempotent
    public Object commitRegister(@RequestBody List<FormFieldBo> answers, @RequestParam Integer shId, @RequestUser Long userId) {
        companyService.register(answers, shId, userId);
        return ResponseUtil.ok();
    }
}
