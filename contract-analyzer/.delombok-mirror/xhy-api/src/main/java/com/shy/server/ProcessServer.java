package com.shy.server;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.db.service.ProcessDocumentService;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.*;
import com.shy.common.util.Valid;
import com.shy.common.vo.DeclareDataVo;
import com.shy.common.vo.ProcessAuditStatVo;
import com.shy.common.vo.ProcessLogVo;
import com.shy.common.vo.ProcessRecordVo;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessGroup;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.ProcessInstanceService;
import com.shy.db.service.ProcessService;
import com.shy.db.service.ProcessNodeFormService;
import com.shy.db.service.ProcessTemplateCopyService;
import com.shy.common.dto.ProcessTemplateCopyDto;
import com.shy.common.dto.FormDocExportDto;
import com.shy.common.bo.FormBo;
import com.shy.db.service.ProcessTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/server/process")
public class ProcessServer {
    @Resource
    private ProcessDocumentService processDocumentService;

    @Resource
    private ProcessNodeFormService nodeFormService;
    @Resource
    private ProcessTemplateCopyService templateCopyService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProcessInstanceService processInstanceService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ProcessTemplateService processTemplateService;

    @PostMapping("/copyTemplateWithForms")
    public Integer copyTemplateWithForms(@RequestBody ProcessTemplateCopyDto dto) {
        return templateCopyService.createTemplateCopy(dto);
    }

    /** 内部接口由申报服务传入已校验的模板上下文。 */
    @PostMapping("/saveNodeForm")
    public FormBo saveNodeForm(@RequestParam Integer shId, @RequestParam Integer templateId,
                              @RequestParam Long nodeId) {
        return nodeFormService.saveNodeForm(shId, templateId, nodeId);
    }

    @PostMapping("/delNodeForm")
    public void delNodeForm(@RequestParam Integer shId, @RequestParam Integer templateId,
                            @RequestParam Long nodeId) {
        nodeFormService.delNodeForm(shId, templateId, nodeId);
    }

    @PostMapping("/updateNodeConfiguration")
    public void updateNodeConfiguration(@RequestBody ProcessNodeBo node) {
        nodeFormService.updateNodeConfiguration(node);
    }

    @GetMapping("/getNodeFormTemplate")
    public FormDocExportDto getNodeFormTemplate(@RequestParam Integer shId, @RequestParam Long processId,
                                                @RequestParam Long nodeId, @RequestParam Long userId) {
        return processApplicationService.getNodeFormTemplate(shId, processId, nodeId, userId);
    }

    @GetMapping("/getGroupByUserIds")
    List<ProcessGroupUserDto> getGroupByUserIds(@RequestParam Integer shId, @RequestParam List<Long> userIds){
        return processTemplateService.getGroupByUserIds(shId, userIds);
    }

    @GetMapping("/getGroupUsersByGroupId")
    List<ProcessGroupUserDto> getGroupUsersByGroupId(@RequestParam Integer shId, @RequestParam Long groupId){
        return processTemplateService.getGroupUsersByGroupIds(shId, Collections.singletonList(groupId));
    }

    @GetMapping("/getGroupNames")
    Map<Long, String> getGroupNames(@RequestParam Integer shId, @RequestParam List<Long> groupIds) {
        List<XhyProcessGroup> groups = processTemplateService.getGroupByIds(groupIds);
        return groups.stream()
                .collect(Collectors.toMap(XhyProcessGroup::getId, XhyProcessGroup::getGroupName, (a, b) -> a));
    }


    @GetMapping("/getGroupIdsByUsername")
    List<Long> getGroupIdsByUsername(@RequestParam Integer shId, @RequestParam String expertName){
        return processTemplateService.getGroupIdsByUsername(shId, expertName);
    }

    @GetMapping("/existExpertTeams")
    @Operation(summary = "获取工作组内的评审小组")
    public List<ProcessGroupDto> existExpertTeams(@RequestParam Integer shId, @RequestParam Long expertGroupId){
        return processTemplateService.existExpertGroups(shId,expertGroupId);
    }

    @GetMapping("/listGroupIdsByExpertGroupId")
    @Operation(summary = "工作组下的流程组id，含临时组")
    public List<Long> listGroupIdsByExpertGroupId(@RequestParam Integer shId, @RequestParam Long expertGroupId) {
        return processTemplateService.listGroupIdsByExpertGroupId(shId, expertGroupId);
    }

    @PostMapping("/saveTeam")
    @Operation(summary = "保存评审小组")
    public Long saveTeam(@RequestBody ProcessGroupDto processGroupDto){
        return processTemplateService.saveGroupUser(processGroupDto);
    }

    @PostMapping("/delTeam")
    @Operation(summary = "删除评审小组")
    public Boolean delTeam(@RequestParam Integer shId, @RequestParam Long groupId){
        processTemplateService.delTeam(shId, groupId);
        return true;
    }

    @PostMapping("updateProcessOperateUser")
    public Boolean updateProcessOperateUser(@RequestBody AssignExpertDto dto){
        processInstanceService.updateProcessOperateUser(dto);
        return true;
    }

    @PostMapping("/removeGroupUserByExpertGroup")
    @Operation(summary = "移除专家工作组已分配小组成员")
    public Boolean removeGroupUserByExpertGroup(@RequestParam Integer shId, @RequestParam Long expertGroupId, @RequestParam Long userId){
        processTemplateService.removeGroupUserByExpertGroup(shId, expertGroupId, userId);
        return true;
    }

    @PostMapping("/getGroupUsersByGroupIds")
    List<ProcessGroupUserDto> getGroupUsersByGroupIds(@RequestBody ProcessIdsQueryDto queryDto){
        return processTemplateService.getGroupUsersByGroupIds(queryDto.getShId(), queryDto.getGroupIds());
    }

    @GetMapping("getTemplateShowProcessByIds")
    public Map<Integer,Boolean> getTemplateShowProcessByIds(@RequestParam List<Integer> processTemplateIds){
        return processTemplateService.getTemplateShowProcessByIds(processTemplateIds);
    }

    @PostMapping("addTemplate")
    public Integer addTemplate(@RequestParam Integer shId, @RequestParam String title) {
        return processTemplateService.addTemplate(shId,title);
    }

    @PostMapping("copyTemplate")
    public Integer copyTemplate(@RequestParam Integer shId, @RequestParam Integer processTemplateId){
        return processTemplateService.copyTemplate(shId,processTemplateId);
    }


    @PostMapping("/start")
    public XhyProcess start(@RequestBody StartProcessRequest request) {
        return processApplicationService.start(request);
    }

    @PostMapping("fillDeclareData")
    public DeclareDataVo fillDeclareData(@RequestBody DeclareDataVo dataVo) {
        return  processService.fillDeclareData(dataVo);
    }

    @PostMapping("/audit")
    public Boolean audit(@RequestBody @Validated ProcessAuditDto processAuditDto) {
        processService.audit(processAuditDto);
        return true;
    }

    @PostMapping("deleteByParentSubjectId")
    public Boolean deleteByParentSubjectId(@RequestParam Integer shId, @RequestParam Long declareId){
        processInstanceService.deleteByParentSubjectId(shId, declareId);
        return true;
    }

    @PostMapping("/stop")
    public Integer stop(@RequestBody @Validated ProcessAuditDto processAuditDto) {
        processService.adminTerminate(processAuditDto, processAuditDto.getUserId());
        return 1;
    }

    @PostMapping("/processRollback")
    public Integer processRollback(@RequestParam Long userId, @RequestParam Long processId) {
        processService.processRollback(userId, processId);
        return 1;
    }

    @PostMapping("/modifyProcessStatus")
    public Integer modifyProcessStatus(@RequestParam Long processId, @RequestParam Integer processStatus) {
        processService.modifyProcessStatus(processId, processStatus);
        return 1;
    }

    @PostMapping("/delete")
    public Integer delete(@RequestParam Long processId) {
        processService.delete(processId);
        return 1;
    }

    @PostMapping("/getCurOperateUserInfo")
    public Map<Long, ProcessUserBo> getCurOperateUserInfo(@RequestBody ProcessIdsQueryDto queryDto) {
        return processApplicationService.getCurOperateUserInfoBatch(queryDto.getShId(), queryDto.getProcessIds());
    }

    @GetMapping("/getCurOperateUserInfoByProcessId")
    public ProcessUserBo getCurOperateUserInfoByProcessId(@RequestParam Integer shId, @RequestParam Long processId,
                                                          @RequestParam int processType) {
        return processApplicationService.getCurOperateUserInfo(shId, processId);
    }

    @GetMapping("/getNodeByNodeIds")
    public List<XhyProcessNode> getNodeByNodeIds(@RequestParam Integer shId, @RequestParam List<Long> nodeIds){
        return processTemplateService.getNodeByIds(shId, nodeIds);
    }

    @PostMapping("/batchAudit")
    @Operation(summary = "批量流程流转")
    Boolean batchAudit(@RequestParam Integer shId, @RequestBody List<Long> processIds, @RequestParam Long nodeId,
                       @RequestParam(required = false) Long optUserId,@RequestParam Integer auditStatus){
        ProcessBatchAuditDto auditDto = ProcessBatchAuditDto.builder()
                .shId(shId).auditStatus(auditStatus)
                .processIds(processIds).auditRemark("")
                .userId(optUserId).curNodeId(nodeId).build();
        processService.batchAudit(auditDto);
        return true;
    }

    @PostMapping("/finishExpertSign")
    @Operation(summary = "专家会签结束评审")
    public Boolean finishExpertSign(@RequestBody @Validated FinishExpertSignDto dto) {
        processService.finishExpertSign(dto);
        return true;
    }

    @GetMapping("/findNodesByTemplateIdsAndNodeType")
    public List<XhyProcessNode> findNodesByTemplateIdsAndNodeType(@RequestParam Integer shId, @RequestParam(name = "processTemplateIds") List<Integer> processTemplateIds, @RequestParam String nodeType) {
        return processTemplateService.findNodesByTemplateIdsAndNodeType(shId, processTemplateIds, nodeType);
    }

    @GetMapping("/findNodeTypeByProcessTemplateId")
    public List<String> findNodeTypeByProcessTemplateId(@RequestParam Integer shId, @RequestParam Integer processTemplateId) {
        return processTemplateService.findNodeTypeByProcessTemplateId(shId, processTemplateId);
    }

    @GetMapping("/getAuditSubjectIdByNodeType")
    public List<Long> getAuditSubjectIdByNodeType(@RequestParam Integer shId, @RequestParam Integer processTemplateId, @RequestParam String nodeType, @RequestParam Long userId) {
        return processService.getAuditSubjectIdByNodeType(shId, processTemplateId, nodeType, userId);
    }

    @GetMapping("/getCompanyProcessRecords")
    public List<ProcessRecordVo> getCompanyProcessRecords(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam List<Long> allDecList) {
        return processService.getCompanyProcessRecords(shId, companyId, allDecList);
    }

    @GetMapping("/getProcessIdsByNodeId")
    public List<Long> getProcessIdsByNodeId(@RequestParam Integer shId, @RequestParam Long nodeId, @RequestParam Long parentSubjectId){
        return processService.getProcessIdsByNodeId(shId, nodeId, parentSubjectId);
    }

    @GetMapping("/getNodesByTemplateId")
    public List<ProcessNodeBo> getNodesByTemplateId(@RequestParam Integer shId, @RequestParam Integer templateId, @RequestParam(required = false)List<String> nodeType) {
        return processTemplateService.getNodesByTemplateId(shId, templateId, nodeType);
    }

    /**
     * 批量查询审批记录
     */
    @PostMapping("/batchSearchProcessLogs")
    @Operation(summary = "批量查询审批记录")
    public Map<Long, List<XhyProcessLog>> searchProcessLogs(@RequestBody ProcessIdsQueryDto queryDto) {
        return processService.findByProcessIds(queryDto.getShId(), queryDto.getProcessIds());
    }

    @PostMapping("declareProcessLogs")
    public PageResult<ProcessLogVo> declareProcessLogs(@RequestBody ProcessIdsQueryDto queryDto, @RequestParam Integer page, @RequestParam Integer size){
        return processService.getLogsByProcessIds(queryDto.getShId(), queryDto.getProcessIds(), page, size);
    }

    @GetMapping("/getNodeByNodeId")
    @Operation(summary = "根据id获取流程节点信息")
    public ProcessNodeBo getNodeByNodeId(@RequestParam Long nodeId){
        XhyProcessNode node = processTemplateService.getNodeById(nodeId);
        ProcessNodeBo nodeBo = new ProcessNodeBo();
        BeanUtil.copyProperties(node, nodeBo);
        return nodeBo;
    }

    @GetMapping("getProcessWithCurNode")
    @Operation(summary = "根据id获取流程信息和当前节点信息")
    public ProcessBo getProcessWithCurNode(@RequestParam Long processId){
        return processService.getProcessWithCurNode(processId);
    }

    @PostMapping("/getProcessLogWithForm")
    @Operation(summary = "获取提交记录信息和节点携带的表单信息")
    public List<ProcessLogBo> getProcessLogWithForm(@RequestBody ProcessIdsQueryDto queryDto, @RequestParam(required = false) String nodeType){
        return processService.getProcessLogWithForm(queryDto.getShId(), queryDto.getProcessIds(), nodeType);
    }

    @GetMapping("/getProcessDocumentLogs")
    public List<ProcessLogBo> getProcessDocumentLogs(@RequestParam Integer shId, @RequestParam Long processId) {
        return processDocumentService.getDocumentLogs(shId, processId);
    }

    @GetMapping("/getProcessLogWithFormByProcessId")
    @Operation(summary = "获取提交记录信息和节点携带的表单信息")
    List<ProcessLogBo> getProcessLogWithFormByProcessId(@RequestParam Integer shId,@RequestParam Long processId, @RequestParam(required = false) String nodeType){
        return processService.getProcessLogWithForm(shId, Collections.singletonList(processId), nodeType);
    }


    @PostMapping("/addProcessNode")
    @Operation(summary = "创建流程节点")
    public ProcessNodeBo addProcessNode(@RequestBody @Validated(Valid.Create.class) ProcessNodeBo processNodeBo){
        return processTemplateService.addProcessNode(processNodeBo);
    }

    @PostMapping("/updateProcessNode")
    @Operation(summary = "编辑流程节点")
    public void updateProcessNode(@OperateLogParam @RequestBody @Validated(Valid.Update.class) ProcessNodeBo processNodeBo){
        processTemplateService.updateProcessNode(processNodeBo);
    }

    @PostMapping("/finish")
    @Operation(summary = "秘书处结束流程")
    public void finish(@RequestBody @Validated ProcessAuditDto processAuditDto, @RequestParam Long userId) {
        processService.adminTerminate(processAuditDto, userId);
    }

    @PostMapping("/batchFinish")
    public Boolean batchFinish(@RequestBody @Validated com.shy.common.process.dto.ProcessBatchAuditDto dto,
                               @RequestParam Long userId) {
        processService.batchFinish(dto, userId);
        return true;
    }

    @GetMapping("/getRefuseReasonByProcessId")
    @Operation(summary = "获取流程拒绝原因")
    public String getRefuseReasonByProcessId(@RequestParam Integer shId, @RequestParam Long processId){
        return processService.getRefuseReasonByProcessId(shId, processId);
    }

}
