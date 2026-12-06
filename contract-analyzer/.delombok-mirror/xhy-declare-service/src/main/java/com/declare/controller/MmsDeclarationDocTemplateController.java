package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationDocTemplateBo;
import com.declare.service.ProjectDeclarationDocTemplateService;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * mms项目申报导出模板controller
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 14:36
 */
@RestController
@RequestMapping("/mms/declaration/docTemplate")
public class MmsDeclarationDocTemplateController {

    @Resource
    private ProjectDeclarationDocTemplateService docTemplateService;

    @PostMapping("/list")
    @Operation(summary = "项目申报导出模板列表")
    public ApiResult<List<XhyProjectDeclarationDocTemplateBo>> list(@RequestParam Long declarationId, @RequestParam Integer type) {
        return ApiResult.ok(docTemplateService.getByDeclarationIdAndType(declarationId, type));
    }

}
