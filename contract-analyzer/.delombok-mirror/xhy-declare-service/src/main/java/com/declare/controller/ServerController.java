package com.declare.controller;

import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectExpertGroupBo;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.service.*;
import com.shy.common.bo.FormBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.*;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.vo.DeclareRecordVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目申报表 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/declaration/server/")
public class ServerController {

    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private ProjectResultTypeService projectResultTypeService;
    @Autowired
    private ExpertGroupService expertGroupService;
    @Resource
    private ExpertReviewMigrationWriteService expertReviewMigrationWriteService;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;
    @Resource
    private ExpertReviewSubmissionService expertReviewSubmissionService;

    @PostMapping("/bindingForm")
    public String bindingForm(@RequestParam Integer shId, @RequestParam String decTitle, @RequestParam Long formId) {
        projectDeclarationService.bindingForm(shId, decTitle, formId);
        return "申报表单绑定成功";
    }

    @PostMapping("/bindingExpertCommonForm")
    public String bindingExpertCommonForm(@RequestParam Integer shId, @RequestParam String decTitle,
                                          @RequestParam String nodeName, @RequestParam Long formId) {
        projectDeclarationService.bindingExpertCommonForm(shId, decTitle, nodeName, formId);
        return "专家评审表单绑定成功";
    }

    @GetMapping("getNeedTrimMin")
    public Boolean getNeedTrimMin(@RequestParam Long recordId){
        return projectDeclarationService.getNeedTrimMin(recordId);
    }

    @GetMapping("/getExpertGroupByProcessId")
    public XhyProjectExpertGroupBo getExpertGroupByProcessId(@RequestParam Integer shId, @RequestParam Long processId){
       return expertGroupService.getExpertGroupByProcessId(shId, processId);
    }

    @PostMapping("/getExpertGroupByProcessIds")
    public Map<Long, XhyProjectExpertGroupBo> getExpertGroupByProcessIds(@RequestParam Integer shId, @RequestParam List<Long> processIds){
        return expertGroupService.getExpertGroupByProcessIds(shId, processIds);
    }

    @PostMapping("/getExpertGroupByProcessIdsByPost")
    public Map<Long, XhyProjectExpertGroupBo> getExpertGroupByProcessIdsByPost(@RequestBody ProcessIdsQueryDto queryDto){
        return expertGroupService.getExpertGroupByProcessIds(queryDto.getShId(), queryDto.getProcessIds());
    }


    @PostMapping("/allocateDefaultGroup")
    @Operation(summary = "尝试分配默认工作组")
    public Boolean allocateDefaultGroup(@RequestParam Integer shId, @RequestParam Long processId){
        expertGroupService.allocateDefaultGroup(shId, processId);
        return true;
    }

    @PostMapping("modifyRecordStatus")
    @Operation(summary = "修改申报记录的评审状态")
    public void modifyRecordStatus(@RequestParam Long recordId, @RequestParam Integer status, String remark) {
        projectDeclarationService.declarationReview(recordId, remark, status);
    }

    @GetMapping("getApplySubject")
    @Operation(summary = "获取申请主题")
    public Map<Long, String> getApplySubject(@RequestParam Integer shId, @RequestParam List<Long> subjectIds) {
        return projectDeclarationService.getApplySubject(shId, subjectIds);
    }

    @GetMapping("getDeclareByIds")
    @Operation(summary = "根据id批量获取申报标题")
    public Map<Long, String> getDeclareByIds(@RequestParam Integer shId, @RequestParam List<Long> decIds) {
        return projectDeclarationService.getDeclareByIds(shId, decIds);
    }

    @GetMapping("searchApplySubject")
    @Operation(summary = "按关键词搜索申报流程")
    public List<Long> searchApplySubject(@RequestParam Integer shId, @RequestParam String applySubject) {
        return projectDeclarationService.searchApplySubject(shId, applySubject);
    }

    @GetMapping("certFillInfo")
    @Operation(summary = "项目申报发证预填信息")
    public DeclareCertFillDto certFillInfo(@RequestParam Long recordId) {
        return projectDeclarationService.getCertFillDto(recordId);
    }

    @GetMapping("recordDetail")
    @Operation(summary = "申报详情")
    public XhyProjectDeclareRecordBo recordDetail(@RequestParam Long recordId) {
        return projectDeclarationService.getRecordDetail(recordId);
    }

    @PostMapping("getRecordInfo")
    @Operation(summary = "获取record信息")
    public List<DeclareRecordVo> getRecordInfo(@RequestParam Integer shId, @RequestParam List<Long> declareRecordIds){
        return projectDeclarationService.getRecordInfo(shId, declareRecordIds);
    }

    @PostMapping("/getDeclareResultDisplayNamesByRecordIds")
    @Operation(summary = "按申报记录批量取评审结果展示名（表决列表等）")
    public List<DeclareRecordResultLabelDto> getDeclareResultDisplayNamesByRecordIds(
            @RequestParam Integer shId,
            @RequestParam List<Long> recordIds,
            @RequestParam(required = false) Long processNodeId) {
        return projectResultTypeService.getDeclareResultDisplayNamesByRecordIds(recordIds, processNodeId);
    }

    @GetMapping("getRecordById")
    @Operation(summary = "获取record信息")
    public DeclareRecordVo getRecordById(@RequestParam Long recordId) {
        return projectDeclarationService.getRecordById(recordId);
    }

    @PostMapping("updatePay")
    @Operation(summary = "修改支付信息")
    public void updatePay(@RequestParam Long recordId, @RequestParam Integer payNotifyId, @RequestParam Integer payStatus) {
        projectDeclarationService.updatePay(recordId, payNotifyId, payStatus);
    }

    @GetMapping("getDeclareFormId")
    public Long getDeclareFormId(@RequestParam Integer shId, @RequestParam Long declareId) {
        return projectDeclarationService.getDeclareFormId(shId, declareId);
    }

    /**
     * 内网接口：统计归属指定管理部门的未删除申报条数（xhy-api 删除秘书处部门前做引用校验）。
     * 只返回条数、由 Service 查库；`/admin/declaration/server/**` 与既有内网接口同口径免鉴权。
     */
    @GetMapping("countByManageDept")
    @Operation(summary = "统计归属指定管理部门的项目申报条数")
    public Long countByManageDept(@RequestParam Integer shId, @RequestParam Long deptId) {
        return projectDeclarationService.countByManageDept(shId, deptId);
    }

    @PostMapping("/setDeclareResultByProcessId")
    @Operation(summary = "根据流程id设置全局评审结果", parameters = {
            @Parameter(name = "processId", description = "流程id"),
            @Parameter(name = "typeId", description = "评审结果类型id")
    })
    public Boolean setDeclareResultByProcessId(@RequestParam Integer shId,@RequestParam Long processId, @RequestParam Long typeId){
        return projectDeclarationService.setDeclareResultByProcessId(shId, processId, typeId);
    }

    @PostMapping("/bindRecordMcId")
    @Operation(summary = "申报记录绑定已颁发证书 mcId")
    public Boolean bindRecordMcId(@RequestParam Integer shId, @RequestParam Long recordId, @RequestParam Long mcId) {
        return projectDeclarationService.bindRecordMcId(shId, recordId, mcId);
    }

    @PostMapping("/clearRecordMcId")
    @Operation(summary = "按 mcId 清空申报记录证书绑定")
    public Boolean clearRecordMcId(@RequestParam Integer shId, @RequestParam List<Long> mcIds) {
        return projectDeclarationService.clearRecordMcId(shId, mcIds);
    }

    @PostMapping("/getResultTypeByProcessIds")
    @Operation(summary = "根据流程id获取评审结果", parameters = {
            @Parameter(name = "processIds", description = "流程id集合"),
            @Parameter(name = "nodeId", description = "节点id")
    })
    public List<DeclareResultTypeDto> getResultTypeByProcessIds(@RequestParam Integer shId, @RequestParam List<Long> processIds, @RequestParam Long nodeId){
        return projectDeclarationService.getResultTypeByProcessIds(shId, processIds, nodeId)
                .stream().map(e -> {
                    DeclareResultTypeDto dto = new DeclareResultTypeDto();
                    dto.setProcessId(e.getProcessId());
                    dto.setResultTypeId(e.getResultTypeId());
                    dto.setResultTypeName(e.getResultTypeName());
                    return dto;
                }).collect(Collectors.toList());
    }


    @GetMapping("getNeedTrimMinByShId")
    public Map<Long, Boolean> getNeedTrimMinByShId(@RequestParam Integer shId){
        return projectDeclarationService.getNeedTrimMinByShId(shId);
    }


    @PostMapping("/expertReviewMigration/applyRound")
    @Operation(summary = "专家评审迁移单轮次写入")
    public Boolean applyExpertReviewMigrationRound(
            @RequestBody List<ExpertReviewMigrationApplyRoundRequest> request) {
        expertReviewMigrationWriteService.applyRound(request);
        return true;
    }

    @GetMapping("/expertReview/hasSubmitted")
    @Operation(summary = "专家是否已在该节点提交")
    public Boolean hasExpertReviewSubmitted(@RequestParam Integer shId,
                                            @RequestParam Long processId,
                                            @RequestParam Long nodeId,
                                            @RequestParam Long expertUserId) {
        return expertReviewSubmissionService.hasSubmitted(shId, processId, nodeId, expertUserId);
    }

    @PostMapping("/expertReview/openRound")
    @Operation(summary = "打开专家评审轮次")
    public ExpertReviewOpenRoundResult openExpertReviewRound(@RequestBody ExpertReviewOpenRoundRequest request) {
        return expertGroupService.openRound(request);
    }

    @PostMapping("/expertReview/closeRound")
    @Operation(summary = "结束专家评审轮次")
    public void closeExpertReviewRound(@RequestBody ExpertReviewCloseRoundRequest request) {
        expertReviewRoundService.closeRound(request);
    }

}
