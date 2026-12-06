package com.shy.admin.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyOaTemplate;
import com.shy.db.service.OaApplyService;
import com.shy.db.vo.XhyOaApplyVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/process/form")
@Tag(name = "流程表单管理")
public class AdminOaController {

    @Resource
    private OaApplyService oaApplyService;

    @GetMapping("/applyList")
    @Operation(summary = "申请列表")
    public Object applyList(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
                            @RequestShId Integer shId, Long applyTemplateId, Integer branchId,
                            @LoginInfo XhyPrincipal principal) {
        // 分会管理员身份只看本分会：以登录身份为准收口，忽略前端传的 branchId
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        Integer effectiveBranchId = adminBranch > 0 ? adminBranch : branchId;
        PageHelper.startPage(page, limit);
        List<XhyOaApplyVo> list = oaApplyService.getApplyList(shId, applyTemplateId, effectiveBranchId);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return ResponseUtil.ok(map);
    }

    @GetMapping("/applyDetail")
    @Operation(summary = "申请详情")
    public Object applyDetail(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(oaApplyService.applyDetail(shId, id));
    }

    @GetMapping("/list")
    @Operation(summary = "表单列表")
    public Object getList(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestShId Integer shId) {
        PageHelper.startPage(page, limit);
        List<XhyOaTemplate> list = oaApplyService.getFormList(shId);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return ResponseUtil.ok(map);
    }

    /**
     * 创建流程表单
     */
    @PostMapping("/addOrUpdateProcessForm")
    @Operation(summary = "创建或者编辑表单")
    public Object addOrUpdateProcessForm(@RequestBody @Validated XhyOaTemplate processForm, @RequestShId Integer shId) {
        // 表单归属只认登录租户，忽略请求体传入的 shId
        processForm.setShId(shId);
        oaApplyService.upsertTemplate(processForm, shId);
        return ResponseUtil.ok();
    }

    /**
     * 删除流程表单
     */
    @PostMapping("/delete")
    @Operation(summary = "删除流程表单")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        oaApplyService.deleteProcessForm(shId, id);
        return ResponseUtil.ok();
    }

    /**
     * 流程表单启用/不启用
     */
    @PostMapping("/online")
    @Operation(summary = "流程表单启用/不启用")
    public Object online(@RequestParam Long id, @RequestParam Boolean online, @RequestShId Integer shId) {
        oaApplyService.online(id, online, shId);
        return ResponseUtil.ok();
    }

    /**
     * 绑定流程模板
     */
    @PostMapping("/bindProcessTemplate")
    @Operation(summary = "绑定流程模板")
    public Object bindProcessTemplate(@RequestParam Long id, @RequestParam Integer templateId, @RequestShId Integer shId) {
        oaApplyService.bindProcessTemplate(id, templateId, shId);
        return ResponseUtil.ok();
    }


}
