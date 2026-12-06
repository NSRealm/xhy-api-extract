package com.declare.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.declare.entity.bo.XhyProjectDeclarationTypeBo;
import com.declare.entity.bo.XhyProjectProcessFormBo;
import com.declare.service.ProjectTypeService;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.bo.UserBo;
import com.shy.common.client.UserClient;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 项目申报类型 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/declaration/projectType")
@Tag(name = "【adminApi】项目申报-申报类型")
public class AdminProjectTypeController {

    @Resource
    private ProjectTypeService projectTypeService;

    @Resource
    private UserClient userClient;

    @GetMapping("projectTypes")
    @Operation(summary = "获取申报类型列表")
    public ApiResult<List<XhyProjectDeclarationTypeBo>> projectTypes(@RequestShId Integer shId, @RequestParam Long declareId) {
        return ApiResult.ok(projectTypeService.getProjectType(shId, declareId));
    }

    @PostMapping("addType")
    @Operation(summary = "新增申报类型")
    public ApiResult<Long> addType(@RequestShId Integer shId, @RequestBody XhyProjectDeclarationTypeBo projectTypeBo) {
        // 申报类型归属协会以登录上下文为准
        projectTypeBo.setShId(shId);
        return ApiResult.ok(projectTypeService.addType(projectTypeBo));
    }

    @PostMapping("update")
    @Operation(summary = "更新申报类型")
    public ApiResult<Boolean> update(@RequestShId Integer shId, @RequestBody XhyProjectDeclarationTypeBo projectTypeBo) {
        // 更新时用登录协会覆盖请求体，服务层按 id+shId 校验归属
        projectTypeBo.setShId(shId);
        return ApiResult.ok(projectTypeService.update(projectTypeBo));
    }

    @PostMapping("delete")
    @Operation(summary = "删除申报类型")
    public ApiResult<Boolean> delete(@RequestShId Integer shId, @RequestParam Long typeId) {
        return ApiResult.ok(projectTypeService.delete(shId, typeId));
    }

    @GetMapping("getFormId")
    @Operation(summary = "获取当前流程节点对应的申报类型专家评审表单ID")
    public ApiResult<Long> getFormId(@RequestShId Integer shId, @RequestParam Long declareId,
                                     @RequestParam Long processNode, @RequestParam Long projectType) {
        return ApiResult.ok(projectTypeService.getFormId(shId, declareId, processNode, projectType, false));
    }

    @PostMapping("formEnable")
    @Operation(summary = "开启申报类型专属评审表单")
    public ApiResult<Boolean> formEnable(@RequestShId Integer shId, @RequestBody @Validated XhyProjectProcessFormBo processFormBo) {
        // 专属表单的协会以登录上下文为准
        processFormBo.setShId(shId);
        projectTypeService.formEnable(processFormBo);
        return ApiResult.ok();
    }

    @PostMapping("formDisable")
    @Operation(summary = "关闭申报类型专属评审表单")
    public ApiResult<Boolean> formDisable(@RequestShId Integer shId, @RequestBody @Validated XhyProjectProcessFormBo processFormBo) {
        // 关闭时同样以登录协会为准
        processFormBo.setShId(shId);
        projectTypeService.formDisable(processFormBo);
        return ApiResult.ok();
    }

    @PostMapping("changeType")
    @Operation(summary = "修改申报记录的申报类型")
    public ApiResult<Boolean> changeType(@RequestShId Integer shId, @RequestParam Long typeId,
                                         @RequestParam Long recordId, @RequestUser Long userId) {
        UserBo user = userClient.findById(userId);
        if (user == null) {
            throw new ValidateException("无操作权限！");
        }
        return ApiResult.ok(projectTypeService.changeType(shId, typeId, recordId));
    }

}
