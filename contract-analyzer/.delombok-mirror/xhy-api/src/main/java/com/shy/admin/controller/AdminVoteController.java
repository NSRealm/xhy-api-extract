package com.shy.admin.controller;

import com.shy.common.dto.export.VoteExportDto;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.service.ExportTaskService;
import com.shy.db.service.VoteService;
import com.shy.db.vo.StatVoteVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/vote")
@Tag(name= "表决api")
public class AdminVoteController {

    @Resource
    private VoteService voteService;
    @Resource
    private ExportTaskService exportTaskService;

    @Operation(summary = "分组列表")
    @GetMapping("/groupList")
    public Object groupList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, String keyword,
                          @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = voteService.getGroupList(shId, keyword, page, size);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "分组详情")
    @GetMapping("/groupDetail")
    public Object groupDetail(@RequestShId Integer shId, @RequestParam Long groupId) {
        XhyVoteGroup voteGroup = voteService.groupDetail(shId, groupId);
        return ResponseUtil.ok(voteGroup);
    }

    @Operation(summary = "创建分组")
    @PostMapping("/addGroup")
    public Object addGroup(@RequestBody @Validated XhyVoteGroup group){
        // shId 由 TenantBodyShIdAdvice 在校验前写入，服务层据此校验关联组织/分组归属
        voteService.addGroup(group, group.getShId());
        return ResponseUtil.ok();
    }

    @Operation(summary = "修改分组信息")
    @PostMapping("/updateGroup")
    public Object updateGroupName(@RequestBody XhyVoteGroup group) {
        // shId 由 TenantBodyShIdAdvice 在校验前写入，服务层据此校验分组归属
        voteService.updateGroup(group, group.getShId());
        return ResponseUtil.ok();
    }

    @Operation(summary = "修改分组开关（手写签字/禁止弃权/填写反对意见）")
    @PostMapping("/updateGroupSwitch")
    public Object updateGroupSwitch(@RequestBody XhyVoteGroup group, @LoginInfo XhyPrincipal principal) {
        // shId 由 TenantBodyShIdAdvice 写入；显式传给服务层做归属校验
        voteService.updateGroupSwitch(group, principal, group.getShId());
        return ResponseUtil.ok();
    }

    @PostMapping("/freshVoteCode")
    @Operation(summary = "刷新分组表决码")
    public Object freshVoteCode(@RequestParam Long groupId,@RequestShId Integer shId) {
        String code = voteService.freshVoteCode(shId, groupId);
        return ResponseUtil.ok(code);
    }

    @Operation(summary = "删除分组")
    @PostMapping("/deleteGroup")
    public Object deleteGroup(@RequestParam Long groupId, @RequestShId Integer shId) {
        voteService.deleteGroup(groupId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "表决列表")
    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, String keyword, @RequestParam Long groupId,
                          @RequestParam(defaultValue = "10") Integer size, Integer status) {
        Map<String, Object> map = voteService.getVoteList(shId, keyword, groupId, page, size, status);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "表决列表导出")
    @GetMapping("exportList")
    public Object exportList(@RequestShId Integer shId, String keyword, @RequestParam Long groupId, Integer status) {
        String result = voteService.exportList(shId, keyword, groupId, status);
        return ResponseUtil.ok(result);
    }

    @Operation(summary = "生成单个表决小程序码")
    @GetMapping("/genQrCode")
    @Idempotent(uniqSufIdx = {0})
    public Object getQrCode(@RequestParam Long id, @RequestShId Integer shId) {
        String code = voteService.genQrCode(id, shId);
        return ResponseUtil.ok(code);
    }

    @Operation(summary = "表决详情")
    @GetMapping("/{id}/detail")
    public Object detail(@PathVariable(value = "id") Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(voteService.findByUserId(shId, id, null, null));
    }

    @Operation(summary = "创建表决")
    @PostMapping("/add")
    @Idempotent
    public Object add(@RequestBody ZpVote vote) {
        // shId 由 TenantBodyShIdAdvice 写入，服务层据此校验分组归属
        return ResponseUtil.ok(voteService.addVote(vote, vote.getShId()));
    }

    @Operation(summary = "编辑表决")
    @PostMapping("/update")
    @Idempotent
    public Object update(@RequestBody ZpVote vote) {
        // shId 由 TenantBodyShIdAdvice 写入，服务层据此校验表决/分组归属
        voteService.updateVote(vote, vote.getShId());
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "修改分组内表决排序",parameters = {
            @Parameter(name="id",description = "选中数据的id"),
    })
    public Object move(@RequestParam Long id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        voteService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "发送表决消息")
    @PostMapping("/{id}/sendVote")
    @Idempotent
    public Object sendVote(@PathVariable(value = "id") Long id, @RequestParam List<Long> userIds,
                           @RequestShId Integer shId) {
        voteService.sendVote(id, userIds, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "收到表决消息的用户信息")
    @GetMapping("/{id}/messageUsers")
    public Object messageUsers(@PathVariable(value = "id") Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(voteService.getVoteMsgUsers(id, shId));
    }

    @Operation(summary = "投票结果： 2 已通过 -1 未通过")
    @PostMapping("/{id}/submitResult")
    public Object submitResult(@PathVariable(value = "id") Long id, Integer status, @RequestShId Integer shId) {
        voteService.submitResult(id, status, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "上/下线")
    @PostMapping("/{id}/online")
    public Object online(@PathVariable(value = "id") Long id, Boolean online, @RequestShId Integer shId) {
        ZpVote vote = new ZpVote();
        vote.setId(id);
        vote.setShId(shId);
        vote.setOnline(online);
        voteService.updateVote(vote, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "删除表决")
    @PostMapping("/{id}/delete")
    public Object delete(@PathVariable(value = "id") Long id, @RequestShId Integer shId) {
        voteService.deleteVote(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量删除表决")
    @PostMapping("/batchDelete")
    public Object batchDelete(@RequestParam List<Long> ids, @RequestShId Integer shId) {
        voteService.batchDelete(ids, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "公布表决")
    @PostMapping("/{id}/deploy")
    public Object deploy(@PathVariable(value = "id") Long id, @RequestShId Integer shId) {
        voteService.deploy(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "表决结果列表")
    @GetMapping("/voteUserList")
    public Object voteUserList(VoteExportDto exportDto, @RequestShId Integer shId) {
        exportDto.setShId(shId);
        Map<String, Object> map = voteService.getVoteUserList(exportDto);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "删除表决结果")
    @GetMapping("/{id}/deleteVoteUser")
    public Object deleteVoteUser(@PathVariable(value = "id") Long id, @RequestShId Integer shId) {
        voteService.deleteVoteUser(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "表决统计")
    @GetMapping("/statVote")
    public Object statVote(@RequestShId Integer shId, @RequestParam Long voteId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(voteService.statAdminVote(shId, voteId, principal));
    }

    @Operation(summary = "保存监票员签名（首次保存后不可修改）")
    @PostMapping("/{id}/supervisorSign")
    public Object supervisorSign(@PathVariable Long id, @RequestParam String supervisorSignPic,
                                 @LoginInfo XhyPrincipal principal, @RequestShId Integer shId) {
        voteService.saveSupervisorSign(id, supervisorSignPic, principal, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateProceed")
    @Operation(summary ="修改现场表决的进行状态")
    public Object updateProceed(@RequestParam Long id, @RequestShId Integer shId) {
        voteService.updateProceedStatus(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("excelImport")
    @Operation(summary = "导入表决")
    public Object excelImport(@RequestShId Integer shId, @RequestParam MultipartFile file, @RequestParam Long groupId) throws IOException {
        Map<String, Object> ans = voteService.excelImport(shId, file, groupId);
        return ResponseUtil.ok(ans);
    }

    @Operation(summary = "表决导出")
    @GetMapping("export")
    public Object export(@Validated VoteExportDto voteExportDto, HttpServletRequest request, @RequestShId Integer shId) {
        voteExportDto.setShId(shId);
        exportTaskService.addTask(shId, JsonUtils.objectToJson(voteExportDto), voteExportDto.getExportTitle(), TaskTypeEnum.VOTE_EXPORT, request);
        return ResponseUtil.ok();
    }

    @Operation(summary = "议事表决加票")
    @PostMapping("incrTicket")
    public Object incrTicket(@RequestShId Integer shId, @RequestParam Long voteId,
                             @RequestParam(defaultValue = "0") Integer passTicketIncr, @RequestParam(defaultValue = "0") Integer rejectTicketIncr,
                             @RequestParam(defaultValue = "0") Integer dropTicketIncr) {
        StatVoteVo statVoteVo = voteService.incrTicket(shId, voteId, passTicketIncr, rejectTicketIncr, dropTicketIncr);
        return ResponseUtil.ok(statVoteVo);
    }
}
