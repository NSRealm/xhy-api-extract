package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertApplyDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpExpertApplyDescribe;
import com.shy.db.service.ExpertApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoli
 * @date 2022/12/25
 * @desc
 */
@Tag(name= "专家入库申请")
@RestController
@RequestMapping("/admin/expertApply")
public class AdminExpertApplyController {

    @Autowired
    private ExpertApplyService expertApplyService;

    @Operation(summary="专家申请列表")
    @GetMapping("/list")
    public Object list(ExpertApplyDto expertApplyDto, @RequestShId Integer shId) {
        // 查询条件中的 shId 统一由登录令牌覆盖，避免客户端伪造租户
        expertApplyDto.setShId(shId);
        HashMap<String, Object> map = expertApplyService.getExpertApplyList(expertApplyDto);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="专家入会申请列表导出")
    @GetMapping("/export")
    public Object export(ExpertApplyDto expertApplyDto, @RequestShId Integer shId) {
        expertApplyDto.setShId(shId);
        return ResponseUtil.ok(expertApplyService.exportExpertApplyList(expertApplyDto));
    }

    @Operation(summary="根据申请ID导出专家申请扫描件")
    @GetMapping("/exportApplyDoc")
    public Object exportApplyDoc(@RequestShId Integer shId, @RequestParam Long applyId) {
        String applyDoc = expertApplyService.genApplyDocByApplyId(shId, applyId);
        return ResponseUtil.ok(applyDoc);
    }

    /**
     */
    @GetMapping("/getExpertApplyFields")
    @Operation(summary="获取专家申请字段")
    public Object getExpertApplyFields(@RequestShId Integer shId, Long actorTypeId) {
        // actorTypeId 为空 = 默认专家类型：个人信息页用专家表单原样，与改动前一致
        List<FormPageBo> pages = expertApplyService.getApplyPageFields(shId, true, actorTypeId);
        return ResponseUtil.ok(pages);
    }

    /**
     * 获取专家申请答案详情
     */
    @GetMapping("/getExpertApplyAnswers")
    @Operation(summary="获取专家申请答案详情")
    public Object getExpertApplyAnswers(@RequestShId Integer shId, @RequestParam Long applyId) {
        Map<String, Object> map = expertApplyService.getApplyAnswerDetail(shId, applyId);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="专家入会审核")
    @PostMapping("/{id}/audit")
    public Object audit(@PathVariable(value = "id") Integer id, @RequestShId Integer shId, @RequestParam Integer applyStatus, String rejectRemark) {
        expertApplyService.audit(id, shId, applyStatus, rejectRemark);
        return ResponseUtil.ok();
    }

    @Operation(summary="查找专家入会申请前言")
    @GetMapping("/getApplyDescribeDetail")
    public Object getApplyDescribeDetail(@RequestShId Integer shId) {
        ZpExpertApplyDescribe desc = expertApplyService.getApplyDescribeByShId(shId);
        return ResponseUtil.ok(desc);
    }

    @Operation(summary="添加申请前言")
    @PostMapping("/saveApplyDescribe")
    public Object saveApplyDescribe(@RequestBody ZpExpertApplyDescribe desc) {
        // 请求体实现 TenantShIdBody，由 advice 在校验前用登录令牌覆盖 shId
        expertApplyService.saveApplyDescribe(desc);

        return ResponseUtil.ok(desc);
    }

    @Operation(summary="保存专家申请扫描件模版")
    @PostMapping("/saveApplyDocTemplate")
    public Object saveApplyDocTemplate(@RequestShId Integer shId,@RequestParam String docTemplate) {
        expertApplyService.saveApplyDocTemplate(shId, docTemplate);
        return ResponseUtil.ok();
    }

    @Operation(summary="获取专家申请扫描件模版")
    @GetMapping("/getApplyDocTemplate")
    public Object getApplyDocTemplate(@RequestShId Integer shId) {
        String docTemplate = expertApplyService.getApplyDocTemplate(shId);
        return ResponseUtil.ok(docTemplate);
    }

}
