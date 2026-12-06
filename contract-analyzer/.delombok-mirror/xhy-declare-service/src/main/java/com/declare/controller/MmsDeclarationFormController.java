package com.declare.controller;

import com.declare.entity.bo.DeclareFormPageBo;
import com.declare.service.DeclarationFormService;
import com.declare.service.DeclarationNodeDocumentService;
import com.declare.entity.dto.NodeFormExportDto;
import com.declare.entity.vo.ProcessDocumentVo;
import com.declare.entity.vo.NodeFormContextVo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import javax.validation.Valid;
import com.shy.common.entity.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 项目申报表单相关controller 代理表单的接口 将申报的逻辑解耦出来
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 14:36
 */
@RestController
@RequestMapping("/mms/declaration/form")
@Tag(name= "【MmsApi】项目申报-表单相关")
public class MmsDeclarationFormController {

    @Autowired
    private DeclarationFormService declarationFormService;

    @Autowired
    private DeclarationNodeDocumentService nodeDocumentService;

    @GetMapping("/nodeContext")
    @Operation(summary = "获取当前审核节点表单能力")
    public ApiResult<NodeFormContextVo> nodeContext(@RequestParam Long processId, @RequestParam Long nodeId,
                                                    @LoginInfo XhyPrincipal principal) {
        return ApiResult.ok(nodeDocumentService.getNodeFormContext(processId, nodeId, principal));
    }

    @PostMapping("/nodeTemplate")
    @Operation(summary = "合并当前节点答案和已保存申报答案下载模板")
    public ApiResult<String> nodeTemplate(@RequestBody @Valid NodeFormExportDto input,
                                          @LoginInfo XhyPrincipal principal) {
        return ApiResult.ok(nodeDocumentService.getNodeTemplate(input, principal));
    }

    @GetMapping("/processDocuments")
    @Operation(summary = "查看已上传的流程文档")
    public ApiResult<List<ProcessDocumentVo>> processDocuments(@RequestParam Long recordId,
            @RequestParam Long roundId, @LoginInfo XhyPrincipal principal) {
        return ApiResult.ok(nodeDocumentService.getExpertDocuments(principal.getShId(), principal.getUserId(), recordId, roundId));
    }

    @PostMapping("/pageWithAnswer")
    @Operation(summary = "获取表单结构及答案", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "projectTypeId", description = "申报类型id")
    })
    public ApiResult<List<DeclareFormPageBo>> pageWithAnswer(@RequestParam Integer shId,
                                                             @RequestParam Long formId,
                                                             Long recordId,
                                                             @RequestParam Long declareId,
                                                             @RequestParam Long projectTypeId){
        return ApiResult.ok(declarationFormService.pageWithAnswer(shId, formId, recordId, declareId, projectTypeId));
    }

}
