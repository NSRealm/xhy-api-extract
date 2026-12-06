package com.declare.controller;

import com.declare.entity.bo.DeclareFormPageBo;
import com.declare.entity.dto.DeclareFieldMapDto;
import com.declare.entity.vo.DeclareFieldMappingOptionsVo;
import com.declare.service.DeclarationFormService;
import com.declare.service.DeclarationNodeDocumentService;
import com.declare.entity.dto.NodeFormExportDto;
import com.declare.entity.vo.ProcessDocumentVo;
import com.declare.entity.vo.NodeFormContextVo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.AdminTypeEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


/**
 * 项目申报表单相关controller 代理表单的接口 将申报的逻辑解耦出来
 * @author ：ZhaoYuhao
 * @date   ：2025/10/23 14:36
 */
@RestController
@RequestMapping("/admin/declaration/form")
@Tag(name= "【adminApi】项目申报-表单相关")
public class AdminDeclarationFormController {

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
            @LoginInfo XhyPrincipal principal) {
        return ApiResult.ok(nodeDocumentService.getConsoleDocuments(principal.getShId(), recordId));
    }

    @PostMapping("/pageWithAnswer")
    @Operation(summary = "获取表单结构及答案")
    public ApiResult<List<DeclareFormPageBo>> pageWithAnswer(@RequestShId Integer shId, @RequestParam Long formId,
                                                             Long recordId, @RequestParam Long declareId,
                                                             Long projectTypeId){
        return ApiResult.ok(declarationFormService.pageWithAnswer(shId, formId, recordId, declareId, projectTypeId));
    }

    @PostMapping("/addPage")
    @Operation(summary = "添加表单页")
    public ApiResult<Boolean> addPage(@RequestShId Integer shId, @RequestBody DeclareFormPageBo pageConfig, @LoginInfo XhyPrincipal principal){
        // 表单页的协会以登录上下文为准，请求体 shId 不作为租户来源
        pageConfig.setShId(shId);
        declarationFormService.addPageConfig(pageConfig, AdminTypeEnum.isSuper(principal.getIsAdmin()));
        return ApiResult.ok();
    }

    @PostMapping("/updatePage")
    @Operation(summary = "更新表单页")
    public ApiResult<Boolean> updatePage(@RequestShId Integer shId, @RequestBody DeclareFormPageBo pageConfig, @LoginInfo XhyPrincipal principal){
        // 更新时同样用登录协会覆盖请求体
        pageConfig.setShId(shId);
        declarationFormService.updatePageConfig(pageConfig, AdminTypeEnum.isSuper(principal.getIsAdmin()));
        return ApiResult.ok();
    }

    @GetMapping("/mappingOptions")
    @Operation(summary = "申报字段映射可选项")
    public ApiResult<DeclareFieldMappingOptionsVo> mappingOptions(@RequestShId Integer shId, @RequestParam Long pageId, @RequestParam Long fieldId,
                                                                  @LoginInfo XhyPrincipal principal) {
        if (!AdminTypeEnum.isSuper(principal.getIsAdmin())) {
            return ApiResult.fail(426, "无访问权限！");
        }
        return ApiResult.ok(declarationFormService.mappingOptions(shId, pageId, fieldId));
    }

    @PostMapping("/mapField")
    @Operation(summary = "映射申报字段业务属性或字段池")
    public ApiResult<Boolean> mapField(@RequestShId Integer shId, @RequestBody @Valid DeclareFieldMapDto mapDto, @LoginInfo XhyPrincipal principal) {
        if (!AdminTypeEnum.isSuper(principal.getIsAdmin())) {
            return ApiResult.fail(426, "无访问权限！");
        }
        declarationFormService.mapField(shId, mapDto);
        return ApiResult.ok();
    }

    @PostMapping("/deletePage")
    @Operation(summary = "删除表单页")
    public ApiResult<Boolean> deletePage(@RequestShId Integer shId, @RequestParam Long pageId, @RequestParam Long declareId){
        declarationFormService.deletePageConfig(shId, pageId, declareId);
        return ApiResult.ok();
    }

}
