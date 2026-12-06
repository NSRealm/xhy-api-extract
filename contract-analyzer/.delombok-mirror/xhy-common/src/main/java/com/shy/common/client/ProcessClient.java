package com.shy.common.client;

import com.shy.common.dto.*;
import com.shy.common.bo.FormBo;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "processClient", path = "/server/process")
public interface ProcessClient {

    /** 业务服务验证申报归属后，维护节点表单引用。 */
    @PostMapping("/saveNodeForm")
    FormBo saveNodeForm(@RequestParam Integer shId, @RequestParam Integer templateId, @RequestParam Long nodeId);

    @PostMapping("/delNodeForm")
    void delNodeForm(@RequestParam Integer shId, @RequestParam Integer templateId, @RequestParam Long nodeId);

    @PostMapping("/updateNodeConfiguration")
    void updateNodeConfiguration(@RequestBody ProcessNodeBo node);

    @GetMapping("/getNodeFormTemplate")
    FormDocExportDto getNodeFormTemplate(@RequestParam Integer shId, @RequestParam Long processId,
                                        @RequestParam Long nodeId, @RequestParam Long userId);

    @PostMapping("start")
    ProcessBo start(@RequestBody StartProcessRequest request);

    @PostMapping("getCurOperateUserInfo")
    Map<Long, ProcessUserBo> getCurOperateUserInfo(@RequestBody ProcessIdsQueryDto queryDto);

    @GetMapping("getCurOperateUserInfoByProcessId")
    ProcessUserBo getCurOperateUserInfoByProcessId(@RequestParam Integer shId, @RequestParam Long processId, @RequestParam Integer processType);

    @GetMapping("findNodesByTemplateIdsAndNodeType")
    List<ProcessNodeBo> findNodesByTemplateIdsAndNodeType(@RequestParam Integer shId, @RequestParam(name = "processTemplateIds") List<Integer> processTemplateIds, @RequestParam String nodeType);

    @PostMapping("audit")
    Boolean audit(@RequestBody ProcessAuditDto processAuditDto);

    @PostMapping("stop")
    Integer stop(@RequestBody ProcessAuditDto processAuditDto);

    @PostMapping("modifyProcessStatus")
    Integer modifyProcessStatus(@RequestParam Long processId, @RequestParam Integer processStatus);

    @PostMapping("/processRollback")
    Integer processRollback(@RequestParam Long userId, @RequestParam Long processId);

    @PostMapping("delete")
    Integer delete(@RequestParam Long processId);

    @GetMapping("getProcessIdsByNodeId")
    List<Long> getProcessIdsByNodeId(@RequestParam Integer shId, @RequestParam Long nodeId, @RequestParam Long parentSubjectId);

    @GetMapping("getNodesByTemplateId")
    List<ProcessNodeBo> getNodesByTemplateId(@RequestParam Integer shId, @RequestParam Integer templateId, @RequestParam(required = false)List<String> nodeType);

    @PostMapping("batchSearchProcessLogs")
    Map<Long, List<ProcessLogVo>> batchSearchProcessLogs(@RequestBody ProcessIdsQueryDto queryDto);

    @GetMapping("getCompanyProcessRecords")
    List<ProcessRecordVo> getCompanyProcessRecords(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam List<Long> allDecList);

    @PostMapping("fillDeclareData")
    DeclareDataVo fillDeclareData(@RequestBody DeclareDataVo dataVo);

    @PostMapping("declareProcessLogs")
    PageResult<ProcessLogVo> declareProcessLogs(@RequestBody ProcessIdsQueryDto queryDto, @RequestParam Integer page, @RequestParam Integer size);

    @PostMapping("addTemplate")
    Integer addTemplate(@RequestParam Integer shId, @RequestParam String title);

    /** 仅申报复制入口使用独立节点表单，其他调用仍走原复制接口。 */
    @PostMapping("/copyTemplateWithForms")
    Integer copyTemplateWithForms(@RequestBody ProcessTemplateCopyDto dto);

    @PostMapping("copyTemplate")
    Integer copyTemplate(@RequestParam Integer shId, @RequestParam Integer processTemplateId);

    @GetMapping("getTemplateShowProcessByIds")
    Map<Integer,Boolean> getTemplateShowProcessByIds(@RequestParam List<Integer> processTemplateIds);

    @PostMapping("/batchAudit")
    @Operation(summary = "批量流程流转")
    Boolean batchAudit(@RequestParam Integer shId, @RequestBody List<Long> processIds, @RequestParam Long nodeId,
                                @RequestParam(required = false) Long optUserId,@RequestParam Integer auditStatus);

    @PostMapping("/batchFinish")
    Boolean batchFinish(@RequestBody com.shy.common.process.dto.ProcessBatchAuditDto dto,
                        @RequestParam Long userId);

    @PostMapping("/finishExpertSign")
    @Operation(summary = "专家会签结束评审")
    Boolean finishExpertSign(@RequestBody FinishExpertSignDto dto);

    @GetMapping("/getNodeByNodeId")
    @Operation(summary = "根据id获取流程节点信息")
    ProcessNodeBo getNodeByNodeId(@RequestParam Long nodeId);

    @GetMapping("/getProcessWithCurNode")
    @Operation(summary = "根据id获取流程信息和当前节点信息")
    ProcessBo getProcessWithCurNode(@RequestParam Long processId);

    @PostMapping("/getProcessLogWithForm")
    @Operation(summary = "获取提交记录信息和节点携带的表单信息")
    List<ProcessLogBo> getProcessLogWithForm(@RequestBody ProcessIdsQueryDto queryDto, @RequestParam(required = false) String nodeType);

    @GetMapping("/getProcessDocumentLogs")
    List<ProcessLogBo> getProcessDocumentLogs(@RequestParam Integer shId, @RequestParam Long processId);

    @GetMapping("/getProcessLogWithFormByProcessId")
    @Operation(summary = "获取提交记录信息和节点携带的表单信息")
    List<ProcessLogBo> getProcessLogWithFormByProcessId(@RequestParam Integer shId,@RequestParam Long processId, @RequestParam(required = false) String nodeType);

    @PostMapping("/addProcessNode")
    @Operation(summary = "创建流程节点")
    ProcessNodeBo addProcessNode(@RequestBody ProcessNodeBo processNodeBo);

    @PostMapping("/updateProcessNode")
    @Operation(summary = "编辑流程节点")
    Object updateProcessNode(@RequestBody ProcessNodeBo processNodeBo);

    @PostMapping("/rollbackExpertAudit")
    @Operation(summary = "退回专家评审为可修改状态")
    Object rollbackExpertAudit(@RequestParam Long processLogId);

    @PostMapping("/finish")
    @Operation(summary = "秘书处结束流程")
    Object finish(@RequestBody ProcessAuditDto processAuditDto, @RequestParam Long userId);

    @GetMapping("/getRefuseReasonByProcessId")
    @Operation(summary = "获取流程拒绝原因")
    String getRefuseReasonByProcessId(@RequestParam Integer shId, @RequestParam Long processId);

    @GetMapping("/existExpertTeams")
    @Operation(summary = "获取工作组内的评审小组")
    List<ProcessGroupDto> existExpertTeams(@RequestParam Integer shId, @RequestParam Long expertGroupId);

    @GetMapping("/listGroupIdsByExpertGroupId")
    @Operation(summary = "工作组下的流程组id，含临时组")
    List<Long> listGroupIdsByExpertGroupId(@RequestParam Integer shId, @RequestParam Long expertGroupId);

    @PostMapping("/saveTeam")
    @Operation(summary = "保存评审小组")
    Long saveTeam(@RequestBody ProcessGroupDto processGroupDto);

    @PostMapping("/delTeam")
    @Operation(summary = "删除评审小组")
    Boolean delTeam(@RequestParam Integer shId, @RequestParam Long groupId);

    @PostMapping("/removeGroupUserByExpertGroup")
    @Operation(summary = "移除专家工作组已分配小组成员")
    Boolean removeGroupUserByExpertGroup(@RequestParam Integer shId, @RequestParam Long expertGroupId, @RequestParam Long userId);

    @GetMapping("/getGroupIdsByUsername")
    List<Long> getGroupIdsByUsername(@RequestParam Integer shId, @RequestParam String expertName);

    @PostMapping("/getGroupUsersByGroupIds")
    List<ProcessGroupUserDto> getGroupUsersByGroupIds(@RequestBody ProcessIdsQueryDto queryDto);

    @GetMapping("/getGroupUsersByGroupId")
    List<ProcessGroupUserDto> getGroupUsersByGroupId(@RequestParam Integer shId, @RequestParam Long groupId);

    @GetMapping("/getGroupNames")
    Map<Long, String> getGroupNames(@RequestParam Integer shId, @RequestParam List<Long> groupIds);

    @GetMapping("/getGroupByUserIds")
    List<ProcessGroupUserDto> getGroupByUserIds(@RequestParam Integer shId, @RequestParam List<Long> userIds);

    @GetMapping("/getNodeByNodeIds")
    List<ProcessNodeBo> getNodeByNodeIds(@RequestParam Integer shId, @RequestParam List<Long> nodeIds);

    @PostMapping("updateProcessOperateUser")
    Boolean updateProcessOperateUser(@RequestBody AssignExpertDto dto);

    @PostMapping("deleteByParentSubjectId")
    Boolean deleteByParentSubjectId(@RequestParam Integer shId, @RequestParam Long declareId);
}
