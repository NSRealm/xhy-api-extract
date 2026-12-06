package com.declare.controller;

import com.declare.entity.bo.DeclareProcessNodeBo;
import com.declare.entity.dto.DeclareProcessAuditDto;
import com.declare.service.DeclarationProcessService;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormBo;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.util.Valid;
import com.shy.common.vo.ProcessNodeUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 项目申报流程相关controller 代理流程的接口 将申报的逻辑解耦出来
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 14:36
 */
@RestController
@RequestMapping("/admin/declaration/process")
@Tag(name= "【adminApi】项目申报-流程相关")
public class AdminDeclarationProcessController {

    @Autowired
    private DeclarationProcessService processService;

    /** 项目申报普通节点的配置入口，身份取登录上下文。 */
    @PostMapping("/ensureNodeForm")
    @Operation(summary = "配置节点表单")
    public ApiResult<FormBo> ensureNodeForm(@RequestParam Long declareId, @RequestParam Long nodeId,
                                            @LoginInfo XhyPrincipal principal) {
        return ApiResult.ok(processService.saveNodeForm(principal.getShId(), declareId, nodeId));
    }

    @PostMapping("/clearNodeForm")
    @Operation(summary = "取消节点表单")
    public ApiResult<Boolean> clearNodeForm(@RequestParam Long declareId, @RequestParam Long nodeId,
                                            @LoginInfo XhyPrincipal principal) {
        processService.delNodeForm(principal.getShId(), declareId, nodeId);
        return ApiResult.ok();
    }

    @PostMapping("addProcessNode")
    @Operation(summary = "创建流程节点")
    public ApiResult<ProcessNodeBo> addProcessNode(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) DeclareProcessNodeBo processNodeBo){
        // 流程节点的协会以登录上下文为准，请求体 shId 不作为租户来源
        processNodeBo.setShId(shId);
        return ApiResult.ok(processService.addProcessNode(processNodeBo));
    }

    @PostMapping("updateProcessNode")
    @Operation(summary = "编辑流程节点")
    @AdminOperateLog(AdminOperateEnum.EDIT_PROCESS_NODE)
    public ApiResult<Boolean> updateProcessNode(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) DeclareProcessNodeBo processNodeBo){
        // 更新节点时同样用登录协会覆盖请求体
        processNodeBo.setShId(shId);
        processService.updateProcessNode(processNodeBo);
        return ApiResult.ok();
    }

    @GetMapping("/getNodesByTemplateId")
    @Operation(summary = "流程模版节点")
    public ApiResult<List<DeclareProcessNodeBo>> getNodesByTemplateId(@RequestShId Integer shId, @RequestParam Integer templateId, @RequestParam(name = "nodeType",required = false)List<String> nodeType) {
        List<DeclareProcessNodeBo> list = processService.getNodesByTemplateId(shId, templateId, nodeType);
        return ApiResult.ok(list);
    }


    @PostMapping("/finish")
    @Operation(summary = "秘书处结束流程（淘汰）")
    public ApiResult<Boolean> finish(@RequestShId Integer shId, @RequestBody @Validated DeclareProcessAuditDto processAuditDto, @RequestUser Long userId) {
        // 结束流程的协会以登录上下文为准
        processAuditDto.setShId(shId);
        processService.finish(processAuditDto, userId);
        return ApiResult.ok();
    }

}
