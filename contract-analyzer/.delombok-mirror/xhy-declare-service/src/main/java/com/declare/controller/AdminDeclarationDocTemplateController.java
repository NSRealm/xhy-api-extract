package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.service.ProjectDeclarationDocTemplateService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 项目申报导出模板controller
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 14:36
 */
@RestController
@RequestMapping("/admin/declaration/docTemplate")
@Tag(name= "【adminApi】项目申报-导出模板")
public class AdminDeclarationDocTemplateController {

    @Resource
    private ProjectDeclarationDocTemplateService docTemplateService;

    @PostMapping("/add")
    @Operation(summary = "新增项目申报导出模板")
    public ApiResult<Long> add(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyProjectDeclarationDocTemplateBo templateBo) {
        return ApiResult.ok(docTemplateService.save(shId, templateBo));
    }

    @PostMapping("/update")
    @Operation(summary = "更新项目申报导出模板")
    public ApiResult<Boolean> update(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) XhyProjectDeclarationDocTemplateBo templateBo) {
        docTemplateService.update(shId, templateBo);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除项目申报导出模板")
    public ApiResult<Boolean> delete(@RequestShId Integer shId, @RequestParam Long templateId) {
        return ApiResult.ok(docTemplateService.removeById(shId, templateId));
    }

    @GetMapping("/list")
    @Operation(summary = "项目申报导出模板列表", parameters = {
            @Parameter(name = "declarationId", description = "申报id"),
            @Parameter(name = "type", description = "模板类型: 1-申报表 2-专家评审模板")
    })
    public ApiResult<List<XhyProjectDeclarationDocTemplateBo>> list(@RequestShId Integer shId, @RequestParam Long declarationId, @RequestParam Integer type) {
        return ApiResult.ok(docTemplateService.getByDeclarationIdAndType(shId, declarationId, type));
    }

}
