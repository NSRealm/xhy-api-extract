package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import com.shy.common.annotation.RequestShId;

/**
 * <p>
 * 项目申报 评选结果类型 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/declaration/resultType")
@Tag(name= "【adminApi】项目申报-评选结果类型")
public class AdminProjectResultTypeController {

    @Resource
    private ProjectResultTypeService projectResultTypeService;

    @GetMapping("list")
    @Operation(summary = "评选结果类型列表")
    public ApiResult<List<XhyProjectDeclarationResultTypeBo>> projectTypes(@RequestShId Integer shId, @RequestParam Long declareId,
                                                                           @RequestParam(required = false) Long nodeId) {
        return ApiResult.ok(projectResultTypeService.getByDeclarationId(shId, declareId, nodeId));
    }

    @PostMapping("addType")
    @Operation(summary = "增加评选结果类型")
    public ApiResult<Boolean> addType(@RequestShId Integer shId, @RequestBody XhyProjectDeclarationResultTypeBo resultTypeBo) {
        // 结果类型归属协会以登录上下文为准
        resultTypeBo.setShId(shId);
        return ApiResult.ok(projectResultTypeService.save(resultTypeBo));
    }

    @PostMapping("update")
    @Operation(summary = "更新评选结果类型")
    public ApiResult<Boolean> update(@RequestShId Integer shId, @RequestBody XhyProjectDeclarationResultTypeBo projectTypeBo) {
        // 更新时用登录协会覆盖请求体，服务层按 id+shId 校验归属
        projectTypeBo.setShId(shId);
        return ApiResult.ok(projectResultTypeService.updateById(projectTypeBo));
    }

    @PostMapping("delete")
    @Operation(summary = "删除评选结果类型")
    public ApiResult<Boolean> delete(@RequestShId Integer shId, @RequestParam Long typeId) {
        return ApiResult.ok(projectResultTypeService.deleteById(shId, typeId));
    }


}
