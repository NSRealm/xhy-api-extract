package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationTypeBo;
import com.declare.entity.bo.XhyProjectProcessFormBo;
import com.declare.service.ProjectTypeService;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 项目申报类型 wx前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("${minaCp.name}/wx/declaration/projectType")
@Tag(name= "项目申报类型WxApi")
public class WxProjectTypeController {

    @Resource
    private ProjectTypeService projectTypeService;

    @GetMapping("projectTypes")
    @Operation(summary = "项目类型列表")
    public ApiResult<List<XhyProjectDeclarationTypeBo>> projectTypes(@RequestParam Integer shId,
                                                                     @RequestParam Long declareId,
                                                                     @RequestParam(required = false) Long recordId) {
        return ApiResult.ok(projectTypeService.getProjectType(shId, declareId, recordId));
    }

}
