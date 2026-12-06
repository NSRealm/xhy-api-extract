package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 项目申报 评选结果类型 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/mms/declaration/resultType")
@Tag(name= "【MmsApi】项目申报-评选结果类型")
public class MmsProjectResultTypeController {

    @Resource
    private ProjectResultTypeService projectResultTypeService;

    @GetMapping("/list")
    @Operation(summary = "评选结果类型列表")
    public ApiResult<List<XhyProjectDeclarationResultTypeBo>> projectTypes(@RequestParam Long declareId,
                                                                           @RequestParam(required = false) Long nodeId,
                                                                           @LoginInfo XhyPrincipal principal) {
        // 结果筛选项与记录列表使用同一登录协会，忽略客户端附带的旧 shId 参数。
        return ApiResult.ok(projectResultTypeService.getByDeclarationId(principal.getShId(), declareId, nodeId));
    }

}
