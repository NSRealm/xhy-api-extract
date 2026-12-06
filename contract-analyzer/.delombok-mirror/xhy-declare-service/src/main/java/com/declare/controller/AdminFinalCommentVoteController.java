package com.declare.controller;

import com.declare.entity.dto.FinalVoteLaunchDto;
import com.declare.entity.dto.FinalVotePageRequest;
import com.declare.entity.dto.ProjectElectionBatchProcessDto;
import com.declare.service.FinalCommentVoteService;
import com.declare.service.ProjectElectionVoteService;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 终评议事表决聚合
 */
@RestController
@RequestMapping({"/admin/declaration/finalVote", "/admin/declaration/finalComment"})
@Tag(name = "【Admin】终评议事表决")
public class AdminFinalCommentVoteController {

    @Resource
    private FinalCommentVoteService finalCommentVoteService;
    @Resource
    private ProjectElectionVoteService projectElectionVoteService;

    @PostMapping("/page")
    @Operation(summary = "终评筛选下的列表 +（若有）每项表决票数")
    public Object page(@RequestShId Integer shId, @RequestBody @Validated FinalVotePageRequest request) {
        // 列表协会以登录上下文为准，避免请求体携带其他协会的 shId
        request.setShId(shId);
        return ResponseUtil.ok(finalCommentVoteService.votePage(request));
    }

    @PostMapping("/launch")
    @Operation(summary = "发起终评议事表决（每次独立创建新分组，返回新创建的 voteGroupId）")
    public Object launch(@RequestShId Integer shId, @RequestBody @Validated FinalVoteLaunchDto dto) {
        // 发起表决的协会以登录上下文为准
        dto.setShId(shId);
        return ResponseUtil.ok(finalCommentVoteService.launch(dto));
    }

    @PostMapping("/export")
    @Operation(summary = "导出投票评审结果")
    public Object voteExport(@RequestShId Integer shId, @RequestBody @Validated FinalVotePageRequest request) {
        // 导出范围同样按登录协会收敛
        request.setShId(shId);
        return ResponseUtil.ok(finalCommentVoteService.voteExport(request));
    }

    @GetMapping("/finishFinalComment")
    @Operation(summary = "管理员批量通过特殊节点", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "nodeId", description = "节点id"),
            @Parameter(name = "projectTypeId", description = "筛选条件-申报类型id"),
            @Parameter(name = "resultTypeId", description = "筛选条件-申报结果id"),
            @Parameter(name = "keyword", description = "筛选条件-关键字筛选"),
            @Parameter(name = "eventName", description = "评审历史记录-事件名称"),
            @Parameter(name = "fileUrl", description = "评审历史记录-关联的文件")
    })
    public ApiResult<Boolean> finishFinalComment(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Long nodeId,
                                        Long projectTypeId, Long resultTypeId, String keyword, @RequestUser Long optUserId,
                                        String eventName, String fileUrl) {
        return ApiResult.ok(finalCommentVoteService.finishFinalComment(shId, declareId, nodeId, projectTypeId,
                resultTypeId, keyword, optUserId, eventName, fileUrl));
    }

    @GetMapping("/historyList")
    @Operation(summary = "查询申报+节点下所有表决历史")
    public Object historyList(@RequestShId Integer shId, @RequestParam(defaultValue = "0")Long historyId,
                              @RequestParam Long declareId, @RequestParam Long nodeId) {
        return ResponseUtil.ok(finalCommentVoteService.voteHistoryList(shId, declareId, nodeId, historyId));
    }

    @PostMapping("/deleteHistory")
    @Operation(summary = "删除表决历史（级联删除表决模块数据）")
    public Object deleteHistory(@RequestShId Integer shId,
                                @RequestParam Long voteGroupId) {
        finalCommentVoteService.deleteHistory(shId, voteGroupId);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchProcess")
    @Operation(summary = "综合评审批量通过或淘汰")
    public Object batchProcess(@RequestShId Integer shId, @RequestBody @Validated ProjectElectionBatchProcessDto dto,
                               @RequestUser Long userId) {
        // 批量处理的协会以登录上下文为准，防止跨协会处理申报记录
        dto.setShId(shId);
        return ResponseUtil.ok(projectElectionVoteService.batchProcess(dto, userId));
    }
}
