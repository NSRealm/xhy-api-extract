package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationTypeBo;
import com.declare.service.ProjectTypeService;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 项目申报类型 mms前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/mms/declaration/projectType")
@Tag(name= "项目申报类型MmsApi")
public class MmsProjectTypeController {

    @Resource
    private ProjectTypeService projectTypeService;

    @GetMapping("projectTypes")
    @Operation(summary = "项目类型列表")
    public ApiResult<List<XhyProjectDeclarationTypeBo>> projectTypes(@RequestParam Long declareId,
                                                                     @RequestParam(required = false) Long recordId,
                                                                     @LoginInfo XhyPrincipal principal) {
        // 项目筛选项与记录列表使用同一登录协会，忽略客户端附带的旧 shId 参数。
        return ApiResult.ok(projectTypeService.getProjectType(principal.getShId(), declareId, recordId));
    }

}
