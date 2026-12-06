package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.*;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberService;
import com.shy.db.vo.FormStatReqVo;
import com.shy.db.vo.FormStatRespVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @desc 看板数据api
 */
@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private MemberService memberService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    @GetMapping("config")
    @Operation(summary = "看板配置")
    public Object config(@RequestShId Integer shId) {
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        return ResponseUtil.ok(globalConfig == null ? null : globalConfig.getDashboardConfig());
    }

    @GetMapping("memberOverview")
    @Operation(summary = "会员数据总览")
    public Object memberOverview(@RequestShId Integer shId) {
        MemberOverviewVo memberOverviewVo = memberService.getMemberOverviewVo(shId);
        return ResponseUtil.ok(memberOverviewVo);
    }

    @GetMapping("memberCount")
    @Operation(summary = "分支机构会员数量统计结果")
    public Object memberCount(@RequestShId Integer shId) {
        List<MemberStatVo> branchMemberCount = memberService.getBranchMemberCountByCache(shId);
        return ResponseUtil.ok(branchMemberCount);
    }

    @GetMapping("memberJobStat")
    @Operation(summary = "职务统计结果",parameters = {
            @Parameter(name = "memberJobStatType",description = "统计类型，1：按职级，2：按职务")
    })
    public Object memberJobStat(@RequestShId Integer shId,@RequestParam Integer memberJobStatType) {
        List<MemberStatVo> memberJobStat = memberService.getMemberJobStatByCache(shId, memberJobStatType);
        return ResponseUtil.ok(memberJobStat);
    }

    @GetMapping("memberAgeStat")
    @Operation(summary = "会龄统计")
    public Object memberAgeStat(@RequestShId Integer shId) {
        List<MemberStatVo> memberAgeStat = memberService.getMemberAgeStatByCache(shId);
        return ResponseUtil.ok(memberAgeStat);
    }

    @GetMapping("membershipStat")
    @Operation(summary = "会费统计")
    public Object membershipStat(@RequestShId Integer shId) {
        List<MembershipStatVo> membershipStatVos = memberService.getMembershipStatByCache(shId);
        return ResponseUtil.ok(membershipStatVos);
    }

    @GetMapping("policyStat")
    @Operation(summary = "政治面貌统计结果")
    public Object policyStat(@RequestShId Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormField formField = formService.getFieldByProperty(shId, formConfig.getUserPool(), StaticFieldPool.POLITIC_GROUP.getFieldProperty());
        if (formField == null) {
            return ResponseUtil.ok();
        }
        List<FieldStatVo> statFields = memberService.fieldStat(shId, null, formField.getId(), null);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("genderStat")
    @Operation(summary = "性别统计结果")
    public Object genderStat(@RequestShId Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormField formField = formService.getFieldByProperty(shId, formConfig.getUserPool(), StaticFieldPool.GENDER.getFieldProperty());
        if (formField == null) {
            return ResponseUtil.ok();
        }
        List<FieldStatVo> statFields = memberService.fieldStat(shId, null, formField.getId(), null);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("industryStat")
    @Operation(summary = "行业统计结果")
    public Object industryStat(@RequestShId Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormField formField = formService.getFieldByProperty(shId, formConfig.getCompanyPool(), StaticFieldPool.INDUSTRY_IDS.getFieldProperty());
        if (formField == null) {
            return ResponseUtil.ok();
        }
        List<FieldStatVo> statFields = memberService.fieldStat(shId, 2, formField.getId(), null);
        return ResponseUtil.ok(statFields);
    }

    @GetMapping("memberRegionStat")
    @Operation(summary = "会员区域统计结果")
    public Object memberRegionStat(@RequestShId Integer shId, String regionCode) {
        List<RegionStatVo> regionStat = memberService.memberRegionStat(shId, regionCode);
        return ResponseUtil.ok(regionStat);
    }

    @GetMapping("fieldStat")
    @Operation(summary = "字段统计结果")
    public Object fieldStat(@RequestShId Integer shId, @RequestParam Integer memberType, @RequestParam Long fieldId,
                           Integer branchId) {
        List<FieldStatVo> statFields = memberService.fieldStat(shId, memberType, fieldId, branchId);
        return ResponseUtil.ok(statFields);
    }

    @PostMapping("formStat")
    @Operation(summary = "表单统计结果（数据看板）")
    public ApiResult<FormStatRespVo> formStat(@RequestBody FormStatReqVo reqVo) {
        // 看板统计只允许访问本协会的统计配置
        formService.assertFormStatTenant(reqVo.getFormStatId(), reqVo.getShId());
        return ApiResult.ok(formService.formStatDashboard(reqVo.getFormStatId(), reqVo.getSearchVos()));
    }

}
