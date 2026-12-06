package com.shy.admin.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserGroupBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyForm;
import com.shy.db.entity.XhyProcessTemplate;
import com.shy.db.service.FormService;
import com.shy.db.service.ProcessService;
import com.shy.db.service.ProcessTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/process")
@Tag(name = "流程管理")
public class AdminProcessController {

    @Resource
    private ProcessService processService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Autowired
    private FormService formService;

    @GetMapping("/exportProcessLog2Doc")
    @Operation(summary = "导出流程审批日志")
    public Object exportProcessLog2Doc(@RequestParam Long processId, @RequestShId Integer shId) {
        return ResponseUtil.ok(processService.exportProcessLog2Doc(processId, shId));
    }

    @GetMapping("/getMyTodoNew")
    @Operation(summary = "我的待办列表", parameters = {
            @Parameter(name = "page", description = "页码"),
            @Parameter(name = "limit", description = "每页数量"),
            @Parameter(name = "shId", description = "商会ID"),
            @Parameter(name = "processType", description = "流程类型"),
            @Parameter(name = "applyUserCompany", description = "单位名称"),
            @Parameter(name = "applySubject", description = "申请事项"),
            @Parameter(name = "remark", description = "审批意见"),
            @Parameter(name = "applyUserName", description = "申请人"),
            @Parameter(name = "applyUserMobile", description = "申请人手机号")
    })
    public Object getMyTodo(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer limit,
                            @RequestShId Integer shId,
                            @LoginInfo XhyPrincipal principal,
                            Integer processType,
                            String applyUserCompany,
                            String applySubject,
                            String remark,
                            String applyUserName,
                            String applyUserMobile) {
        return ResponseUtil.ok(processService.getMyTodo(shId, principal.getUserId(), page, limit, processType,
                true, principal.getAdminBranch(), applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
    }

    @GetMapping("/getMyDeal")
    @Operation(summary = "我处理过的")
    public Object getMyDeal(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer limit,
                            @RequestShId Integer shId,
                            @RequestUser Long userId,
                            Integer processType,
                            String applyUserCompany,
                            String applySubject,
                            String remark,
                            String applyUserName,
                            String applyUserMobile) {
        return ResponseUtil.ok(processService.getMyDeal(shId, userId, page, limit, processType,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile));
    }

    @GetMapping("/getMyCc")
    @Operation(summary = "抄送给我的")
    public Object getMyCc(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit,
                          @RequestShId Integer shId,
                          @RequestUser Long userId) {
        return ResponseUtil.ok(processService.getMyCc(shId, userId, page, limit));
    }

    @PostMapping("/rollback")
    @Operation(summary = "流程回退")
    public Object rollback(@RequestUser Long userId, @RequestParam Long processId, @RequestShId Integer shId) {
        processService.processRollback(userId, processId, shId);
        return ResponseUtil.ok();
    }


    @GetMapping("/template/list")
    @Operation(summary = "流程模版列表")
    public Object getList(@RequestParam(defaultValue = "1") Integer page, String title, @RequestParam(defaultValue = "10") Integer limit, @RequestShId Integer shId) {
        PageHelper.startPage(page, limit);
        List<XhyProcessTemplate> list = processTemplateService.getTemplateList(shId, title);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getNodesByTemplateId")
    @Operation(summary = "流程模版节点")
    public Object getNodesByTemplateId(@RequestShId Integer shId, @RequestParam Integer templateId, @RequestParam(name = "nodeType",required = false)List<String> nodeType) {
        List<ProcessNodeBo> list = processTemplateService.getNodesByTemplateId(shId, templateId, nodeType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getMemberApplyNodes")
    @Operation(summary = "入会申请流程节点")
    public Object getNodesByTemplateId(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer memberType, @RequestParam Integer applyType) {
        List<ProcessNodeBo> list = processTemplateService.getMemberApplyNodes(shId, memberType, applyType);
        return ResponseUtil.ok(list);
    }

    /**
     * 创建流程模板
     */
    @PostMapping("/addOrUpdateProcessTemplate")
    @Operation(summary = "创建流程模板")
    public Object addOrUpdateProcessTemplate(@RequestBody @Validated XhyProcessTemplate processTemplate,
                                             @RequestShId Integer shId) {
        // 模板归属统一取登录令牌，客户端传入的 shId 不生效
        processTemplate.setShId(shId);
        return ResponseUtil.ok(processTemplateService.addOrUpdateProcessTemplate(processTemplate));
    }

    /**
     * 删除流程模板
     */
    @PostMapping("/delProcessTemplate")
    @Operation(summary = "删除流程模板")
    public Object delProcessTemplate(@RequestShId Integer shId, @RequestParam Integer id) {
        processTemplateService.delProcessTemplate(shId, id);
        return ResponseUtil.ok();
    }

    /**
     * 用户组列表
     */
    @GetMapping("/userGroupList")
    @Operation(summary = "用户组列表")
    public Object userGroupList(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer limit,
                                @RequestShId Integer shId, Integer type,@RequestParam(defaultValue = "false") Boolean isExpert) {
        if(page != null && limit != null) {
            PageHelper.startPage(page, limit);
        }
        List<ProcessUserGroupBo> list = processTemplateService.getUserGroupList(shId, type, isExpert);

        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", list);
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        return ResponseUtil.ok(map);
    }

    /**
     * 流程用户列表
     */
    @GetMapping("/groupUsers")
    @Operation(summary = "流程用户列表")
    public Object groupUsers(@RequestShId Integer shId) {
        return ResponseUtil.ok(processTemplateService.groupUsers(shId));
    }

    /**
     * 流程单位列表
     */
    @GetMapping("/groupCompanyList")
    @Operation(summary = "流程单位列表")
    public Object groupCompanyList(@RequestShId Integer shId) {
        return ResponseUtil.ok(processTemplateService.groupCompanyList(shId));
    }

    /**
     * 分支机构操作人选项（分支机构 → 任职 / 管理员）。
     * <p>只在「审批节点」的操作人下拉里合并，其它节点类型不展示，避免入会/申报流程误配。
     */
    @GetMapping("/branchOperateOptions")
    @Operation(summary = "分支机构操作人选项")
    public Object branchOperateOptions(@RequestShId Integer shId) {
        return ResponseUtil.ok(processTemplateService.branchOperateOptions(shId));
    }

    @GetMapping("/groupDetail")
    @Operation(summary = "流程组详情")
    public Object groupDetail(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(processTemplateService.groupDetail(id, shId));
    }

    @GetMapping("/searchUser")
    @Operation(summary = "搜索用户")
    public Object searchUser(@RequestShId Integer shId, @RequestParam(required = false, defaultValue = "0") Integer type, @RequestParam String searchText) {
        return ResponseUtil.ok(processTemplateService.searchSubject(shId, type, searchText));
    }

    /**
     * 查询审批记录
     */
    @GetMapping("/searchProcessLogs")
    @Operation(summary = "查询审批记录")
    public Object searchProcessLogs(@RequestShId Integer shId,@RequestParam Long processId) {
        return ResponseUtil.ok(processService.findByProcessId(shId, processId, null));
    }

    @GetMapping("/getProcessNodes")
    @Operation(summary = "获取流程节点")
    public Object getProcessNodes(@RequestParam Long processId, @RequestShId Integer shId) {
        return ResponseUtil.ok(processService.getProcessNodes(processId, shId));
    }

    /**
     * 删除流程用户组
     */
    @PostMapping("delGroup")
    @Operation(summary = "删除流程用户组")
    public Object delGroup(Long groupId, @RequestShId Integer shId) {
        processTemplateService.delGroup(groupId, shId);
        return ResponseUtil.ok();
    }

    /**
     * 保存组员信息
     */
    @PostMapping("saveGroupUser")
    @Operation(summary = "保存组员信息")
    public Object saveGroupUser(@RequestBody ProcessGroupDto processGroupDto, @RequestShId Integer shId) {
        // 组员归属统一取登录令牌，避免保存到其他租户
        processGroupDto.setShId(shId);
        processTemplateService.saveGroupUser(processGroupDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/audit")
    @Operation(summary = "流程审批")
    @Idempotent
    public Object audit(@RequestBody @Validated ProcessAuditDto processAuditDto,
                        @LoginInfo XhyPrincipal principal,
                        @RequestShId Integer shId) {
        // 协会与操作人一律取登录身份，不信任请求体中的 shId/userId。
        processAuditDto.setShId(shId);
        processAuditDto.setUserId(principal.getUserId());
        processService.audit(processAuditDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchAudit")
    @Operation(summary = "批量审批")
    @Idempotent
    public Object batchAudit(@RequestBody @Validated ProcessBatchAuditDto processAuditDto,
                             @LoginInfo XhyPrincipal principal,
                             @RequestShId Integer shId) {
        // 协会与操作人一律取登录身份，不信任请求体中的 shId/userId。
        processAuditDto.setShId(shId);
        processAuditDto.setUserId(principal.getUserId());
        processService.batchAudit(processAuditDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchFinish")
    @Operation(summary = "秘书处批量结束流程")
    @Idempotent
    public Object batchFinish(@RequestBody @Validated ProcessBatchAuditDto processAuditDto,
                              @LoginInfo XhyPrincipal principal,
                              @RequestShId Integer shId) {
        // 批量结束的租户与操作人一律取登录身份，不信任客户端提交值
        processAuditDto.setShId(shId);
        processAuditDto.setUserId(principal.getUserId());
        processService.batchFinish(processAuditDto, principal.getUserId());
        return ResponseUtil.ok();
    }


    @PostMapping("/finish")
    @Operation(summary = "秘书处结束流程")
    @Idempotent
    public Object finish(@RequestBody @Validated ProcessAuditDto processAuditDto,
                         @LoginInfo XhyPrincipal principal,
                         @RequestShId Integer shId) {
        // 单条结束同样取登录身份，避免客户端改 shId/userId 越权结束其他租户流程
        processAuditDto.setShId(shId);
        processAuditDto.setUserId(principal.getUserId());
        processService.adminTerminate(processAuditDto, principal.getUserId());
        return ResponseUtil.ok();
    }

    @PostMapping("createForm")
    @Operation(summary = "创建流程表单")
    public Object createForm(@RequestBody @Validated(Valid.Create.class) XhyForm form,
                             @RequestShId Integer shId) {
        // 流程表单归属统一取登录令牌，避免表单写入其他租户
        form.setShId(shId);
        formService.createProcessForm(form);
        return ResponseUtil.ok();
    }

    @PostMapping("updateForm")
    @Operation(summary = "编辑流程表单")
    public Object updateForm(@RequestBody @Validated(Valid.Update.class) XhyForm form,
                             @RequestShId Integer shId) {
        // 编辑时同样用登录租户覆盖，服务层按 id+shId 更新
        form.setShId(shId);
        formService.updateForm(form, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteForm")
    @Operation(summary = "编辑流程表单")
    public Object deleteForm(@RequestParam Long formId, @RequestShId Integer shId){
        formService.deleteForm(formId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("formList")
    @Operation(summary = "流程表单列表")
    public Object formList(@RequestShId Integer shId, String title, @RequestParam Integer page,Integer useTo,
                           @RequestParam Integer size) {
        Map<String, Object> processForms = formService.getProcessForms(shId, title, page, size, useTo);
        return ResponseUtil.ok(processForms);
    }

    @PostMapping("addProcessNode")
    @Operation(summary = "创建流程节点")
    public Object addProcessNode(@RequestBody @Validated(Valid.Create.class) ProcessNodeBo processNodeBo,
                                 @RequestShId Integer shId){
        // 节点归属统一取登录令牌
        processNodeBo.setShId(shId);
        return ResponseUtil.ok(processTemplateService.addProcessNode(processNodeBo));
    }

    @PostMapping("updateProcessNode")
    @AdminOperateLog(AdminOperateEnum.EDIT_PROCESS_NODE)
    @Operation(summary = "编辑流程节点")
    public Object updateProcessNode(@OperateLogParam @RequestBody @Validated(Valid.Update.class) ProcessNodeBo processNodeBo,
                                    @RequestShId Integer shId){
        // 编辑节点时以登录租户为准，避免改到其他租户节点
        processNodeBo.setShId(shId);
        processTemplateService.updateProcessNode(processNodeBo);
        return ResponseUtil.ok();
    }

    @PostMapping("updateProcessCc")
    @Operation(summary = "编辑流程抄送人")
    public Object updateProcessCc(@RequestShId Integer shId, @RequestParam Integer templateId, Long groupId){
        processTemplateService.updateProcessCc(shId, templateId, groupId);
        return ResponseUtil.ok();
    }

    @PostMapping("changeNodeSort")
    @Operation(summary = "交换节点顺序")
    public Object changeNodeSort(@RequestParam Long nodeId, @RequestParam Long nextNodeId,
                                 @RequestShId Integer shId){
        processTemplateService.changeNodeSort(nodeId, nextNodeId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteProcessNode")
    @Operation(summary = "删除流程节点")
    public Object deleteProcessNode(@RequestParam Long processNodeId, @RequestShId Integer shId) {
        processTemplateService.deleteProcessNode(processNodeId, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/templateDetail")
    @Operation(summary = "流程模板详情")
    public Object templateDetail(@RequestParam Integer templateId, @RequestShId Integer shId) {
        return ResponseUtil.ok(processTemplateService.getById(templateId, shId));
    }

    @GetMapping("/getLogById")
    @Operation(summary = "获取单条日志详情")
    public Object getLogById(@RequestParam Long processLogId, @RequestShId Integer shId) {
        return ResponseUtil.ok(processService.getLogById(processLogId, shId));
    }

    @GetMapping("getProcessNodeUsers")
    @Operation(summary = "查询指定流程节点的审核用户")
    public Object getProcessNodeUsers(@RequestShId Integer shId, @RequestParam Long processId, @RequestParam Long nodeId) {
        return ResponseUtil.ok(processService.getProcessNodeUsers(shId, processId, nodeId));
    }

    @GetMapping("exportProcessNodeLogs")
    @Operation(summary = "导出某个节点的审批记录")
    public Object exportProcessNodeLogs(@RequestShId Integer shId, @RequestParam Long processId, String title,
                                        @RequestParam Long nodeId) {
        return ResponseUtil.ok(processService.exportProcessNodeLogs(shId, processId, nodeId, title));
    }

    @GetMapping("/getFirstNode")
    @Operation(summary = "获取开始节点之后的第一个节点")
    public Object getFirstNode(@RequestShId Integer shId, @RequestParam Integer processTemplateId) {
        return ResponseUtil.ok(processTemplateService.getFirstNode(shId, processTemplateId));
    }

}

