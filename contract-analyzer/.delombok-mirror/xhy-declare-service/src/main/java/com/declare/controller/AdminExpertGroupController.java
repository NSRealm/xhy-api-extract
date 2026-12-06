package com.declare.controller;

import cn.hutool.json.JSONUtil;
import com.declare.entity.bo.DeclareExpertSearchBo;
import com.declare.entity.bo.XhyProjectExpertGroupBo;
import com.declare.entity.bo.XhyProjectExpertGroupUserBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.BatchAdjustScoreRequest;
import com.declare.entity.dto.DeclareExpertStatDetailDto;
import com.declare.entity.dto.DeclareExpertStatDto;
import com.declare.entity.dto.ExpertScoreExportDto;
import com.declare.entity.dto.ExpertSignVoteLaunchDto;
import com.declare.entity.dto.ExpertStatExportDto;
import com.declare.entity.vo.ProcessNodeBoWithSubmission;
import com.declare.service.ExpertGroupService;
import com.declare.service.ExpertReviewRoundService;
import com.declare.service.ExpertReviewSubmissionService;
import com.declare.service.ExportTaskService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.AssignExpertGroupDto;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ProcessGroupDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TokenUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 项目申报表 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/admin/declaration/expert")
public class AdminExpertGroupController {

    @Resource
    private ExpertGroupService expertGroupService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private TokenUtils tokenUtils;
    @Autowired
    private ExpertReviewSubmissionService expertReviewSubmissionService;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;

    @GetMapping("expertGroups")
    @Operation(summary = "专家组列表", parameters = {
            @Parameter(name = "recordIds", description = "勾选的申报记录id 用于判断是否评审专家和申报记录处于同一单位")
    })
    public Object expertGroups(@RequestShId Integer shId, @RequestParam Long declareId, Long groupId,
                               @RequestParam(required = false) List<Long> recordIds) {
        List<XhyProjectExpertGroupBo> expertGroups = expertGroupService.getExpertGroups(shId, declareId, groupId, recordIds);
        return ResponseUtil.ok(expertGroups);
    }

    @PostMapping("addGroup")
    @Operation(summary = "添加组")
    public Object addGroup(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam String groupName) {
        expertGroupService.addGroup(shId, declareId, groupName);
        return ResponseUtil.ok();
    }

    @PostMapping("updateGroupName")
    @Operation(summary = "修改组名")
    public Object updateGroupName(@RequestShId Integer shId, @RequestParam Long groupId, @RequestParam String groupName) {
        expertGroupService.updateGroupName(shId, groupId, groupName);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteGroup")
    @Operation(summary = "删除组")
    public Object deleteGroup(@RequestShId Integer shId, @RequestParam Long groupId) {
        expertGroupService.deleteGroup(shId, groupId);
        return ResponseUtil.ok();
    }

    @PostMapping("addExpert")
    @Operation(summary = "往组内添加专家")
    public Object addExpert(@RequestShId Integer shId, @RequestBody @Validated XhyProjectExpertGroupUserBo groupUserBo) {
        // 组内专家的协会以登录上下文为准，避免请求体携带其他协会的 shId
        groupUserBo.setShId(shId);
        expertGroupService.addExpert(groupUserBo);
        return ResponseUtil.ok();
    }

    @PostMapping("removeExpert")
    @Operation(summary = "移除组内专家")
    public Object removeExpert(@RequestShId Integer shId, @RequestParam Long id) {
        expertGroupService.removeExpert(shId, id);
        return ResponseUtil.ok();
    }

    @GetMapping("markLeader")
    @Operation(summary = "设置/取消组长")
    public Object markLeader(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean isLeader) {
        expertGroupService.markLeader(shId, id, isLeader);
        return ResponseUtil.ok();
    }

    @GetMapping("existExpertTeams")
    @Operation(summary = "获取专家工作组已有的评审小组")
    public Object existExpertGroups(@RequestShId Integer shId, @RequestParam Long expertGroupId) {
        return ResponseUtil.ok(expertGroupService.existExpertTeams(shId, expertGroupId));
    }

    @PostMapping("saveTeam")
    @Operation(summary = "保存评审小组")
    public Object addTeam(@RequestShId Integer shId, @RequestBody ProcessGroupDto processGroupDto) {
        // 小组归属协会取登录上下文，请求体里的 shId 不作为租户来源
        processGroupDto.setShId(shId);
        expertGroupService.saveTeam(processGroupDto);
        return ResponseUtil.ok();
    }

    @PostMapping("delTeam")
    @Operation(summary = "删除评审小组")
    @Idempotent
    public Object delTeam(@RequestShId Integer shId, @RequestParam Long groupId, @LoginInfo XhyPrincipal principal) {
        expertGroupService.delTeam(shId, groupId, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("assignGroup")
    @Operation(summary = "分配工作组")
    @Idempotent
    public Object assignGroup(@RequestShId Integer shId, @RequestBody @Validated AssignExpertGroupDto assignExpertGroupDto) {
        // 分配的申报记录必须属于当前登录协会
        assignExpertGroupDto.setShId(shId);
        expertGroupService.assignExpertGroup(assignExpertGroupDto, true);
        return ResponseUtil.ok();
    }

    @GetMapping("getDeclareRecords")
    @Operation(summary = "获取工作组专家打分情况", parameters = {
            @Parameter(name = "nodeId", description = "流程节点id"),
            @Parameter(name = "groupId", description = "专家组id"),
            @Parameter(name = "projectTypeId", description = "项目类型id"),
            @Parameter(name = "keyword", description = "关键字筛选（项目名称、编号、姓名、手机号）"),
            @Parameter(name = "isAssign", description = "是否已分配 不传nodeId无效"),
            @Parameter(name = "expertName", description = "根据已分配的专家姓名筛选")
    })
    public Object getDeclareRecords(@RequestShId Integer shId, @RequestParam Long declareId,
                                    @RequestParam Long nodeId, Long groupId,
                                    @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                    String sortField, String sortType,
                                    Long projectTypeId, String keyword, Long resultTypeId) {
        return ResponseUtil.ok(expertGroupService.getDeclareRecords(shId, declareId, nodeId, groupId, page, size, sortField,
                sortType, projectTypeId, keyword, resultTypeId));
    }

    @GetMapping("getDeclareRecordsForAssign")
    @Operation(summary = "获取分配给专家组的申报记录", parameters = {
            @Parameter(name = "nodeId", description = "筛选的节点"),
            @Parameter(name = "groupId", description = "专家组id"),
            @Parameter(name = "projectTypeId", description = "项目类型id"),
            @Parameter(name = "keyword", description = "关键字筛选（项目名称、编号、姓名、手机号）"),
            @Parameter(name = "expertName", description = "根据已分配的专家姓名筛选")
    })
    public Object getDeclareRecordsForAssign(@RequestShId Integer shId, @RequestParam Long declareId, Long nodeId, Long groupId, Boolean isAssign,
                                    @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                    Long projectTypeId, String keyword, String expertName) {
        return ResponseUtil.ok(expertGroupService.getDeclareRecordsForAssign(shId, declareId, nodeId, groupId, isAssign,
                page, size, projectTypeId, keyword, expertName));
    }

    @PostMapping("/rollbackSubmission")
    @Operation(summary = "退回专家重新评审")
    public Object rollbackExpertReviewSubmission(@RequestShId Integer shId,
                                               @RequestParam Long submissionId) {
        expertReviewSubmissionService.rollback(shId, submissionId);
        return ResponseUtil.ok();
    }

    @PostMapping("/finishExpertComment")
    @Operation(summary = "结束专家评审")
    public Object finishExpertComment(@RequestShId Integer shId, @RequestParam List<Long> processIds, @RequestParam Long nodeId,@RequestUser Long optUser) {
        expertGroupService.finishExpertComment(shId, processIds, nodeId, optUser);
        return ResponseUtil.ok();
    }

    @GetMapping("/getRoundsByRecordId")
    @Operation(summary = "获取申报记录的所有评审轮次（含专家提交详情、组员信息）")
    public Object getRoundsByRecordId(@RequestShId Integer shId, @RequestParam Long recordId) {
        return ResponseUtil.ok(expertReviewRoundService.getByRecordIdWithDetail(shId, recordId));
    }

    @GetMapping("/commentResult")
    @Operation(summary = "评审结果")
    public Object commentResult(@RequestShId Integer shId, @RequestParam Long recordId,@RequestParam Long nodeId) {
        List<ProcessNodeBoWithSubmission> processNodeBos = expertGroupService.commentResult(shId, recordId, nodeId);
        return ResponseUtil.ok(processNodeBos);
    }

    @GetMapping("/expertStat")
    @Operation(summary = "专家评审工作汇总", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "groupId", description = "工作组id")
    })
    public ApiResult<XhyPage<DeclareExpertStatDto>> expertStat(@RequestShId Integer shId, @RequestParam Long declareId,
                                                               @RequestParam(required = false) Long groupId,
                                                               @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ApiResult.ok(expertGroupService.expertStat(shId, declareId, groupId, page, size));
    }

    @GetMapping("/expertStatDetail")
    @Operation(summary = "专家评审工作汇总 专家详情", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "userId", description = "专家id")
    })
    public ApiResult<DeclareExpertStatDetailDto> expertStatDetail(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Long userId) {
        return ApiResult.ok(expertGroupService.expertStatDetail(shId, declareId, userId));
    }

    @GetMapping("/isAssignedGroup")
    @Operation(summary = "判断某一项目申报是否分配了工作组（用于区分不使用工作组的情况）", parameters = {
            @Parameter(name = "declareId", description = "申报id")
    })
    public ApiResult<Boolean> isAssignedGroup(@RequestShId Integer shId, @RequestParam Long declareId) {
        return ApiResult.ok(expertGroupService.isAssignedGroup(shId, declareId));
    }

    @GetMapping("/expertStatExport")
    @Operation(summary = "专家评审工作汇总导出", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
    })
    public ApiResult<Boolean> expertStatExport(@RequestShId Integer shId, @RequestParam Long declareId,
                                               @RequestParam(required = false) Long groupId, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        return ApiResult.ok(exportTaskService.addExportTask(shId, TaskTypeEnum.DECLARE_EXPERT_STAT_EXPORT, "专家评审工作汇总导出", JSONUtil.toJsonStr(new ExpertStatExportDto(shId, declareId, groupId)), principal));
    }

    @GetMapping("/expertScoreExport")
    @Operation(summary = "专家评分导出", parameters = {
            @Parameter(name = "declareId", description = "申报id"),
            @Parameter(name = "nodeId", description = "流程节点id"),
            @Parameter(name = "groupId", description = "工作组id"),
            @Parameter(name = "projectTypeId", description = "项目申报类型id"),
            @Parameter(name = "keyword", description = "关键字筛选"),
            @Parameter(name = "resultTypeId", description = "评审结果id")
    })
    public ApiResult<Boolean> expertScoreExport(@RequestShId Integer shId,
                                                @RequestParam Long declareId,
                                                @RequestParam Long nodeId,
                                                @RequestParam(required = false) Long groupId,
                                                @RequestParam(required = false) Long projectTypeId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long resultTypeId,
                                                HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        ExpertScoreExportDto exportDto = new ExpertScoreExportDto(shId, declareId, nodeId, groupId, projectTypeId, keyword, resultTypeId);
        return ApiResult.ok(exportTaskService.addExportTask(shId, TaskTypeEnum.DECLARE_EXPERT_SCORE_EXPORT,
                "专家评分导出", JSONUtil.toJsonStr(exportDto), principal));
    }

    @PostMapping("assignRoundGroup")
    @Operation(summary = "分配专家")
    @Idempotent
    public ApiResult<Boolean> assignRoundGroup(@RequestShId Integer shId, @RequestBody @Validated AssignExpertDto assignExpertDto) {
        // 分配的申报记录/专家组必须属于当前登录协会
        assignExpertDto.setShId(shId);
        expertGroupService.assignRoundGroup(assignExpertDto);
        return ApiResult.ok();
    }

    @PostMapping("list")
    @Operation(summary = "专家库列表，增强原接口，标识出已分配的专家")
    public ApiResult<Map<String, Object>> list(@RequestShId Integer shId, @RequestBody DeclareExpertSearchBo expertSearchBo, @RequestUser Long userId) {
        // 专家库按登录协会查询，覆盖客户端传入的 shId
        expertSearchBo.setShId(shId);
        Map<String, Object> map = expertGroupService.expertList(expertSearchBo, userId);
        return ApiResult.ok(map);
    }

    @GetMapping("scoreAnswerList")
    @Operation(summary="获取评分结果")
    public Object scoreAnswerList(@RequestParam Long roundId, @RequestShId Integer shId,
                                  @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "6") Integer size) {
        return ResponseUtil.ok(expertReviewSubmissionService.getScoreAnswerList(shId, roundId, page, size));
    }

    @GetMapping("randomAssignExperts")
    @Operation(summary = "自动随机分配专家", parameters = {
            @Parameter(name = "groupId", description = "工作组ID"),
            @Parameter(name = "nodeId", description = "当前节点ID"),
            @Parameter(name = "declareId", description = "申报ID"),
            @Parameter(name = "count", description = "随机数量，默认3"),
            @Parameter(name = "excludeUserIds", description = "排除的专家用户ID列表")
    })
    public Object randomAssignExperts(@RequestShId Integer shId, @RequestParam Long groupId,
                                      @RequestParam Long nodeId, @RequestParam Long declareId,
                                      @RequestParam(defaultValue = "3") Integer count,
                                      @RequestParam(required = false) List<Long> excludeUserIds) {
        return ResponseUtil.ok(expertGroupService.randomAssignExperts(shId, groupId, nodeId, declareId, count, excludeUserIds));
    }

    @PostMapping("/expertReview/updateRoundResult")
    @Operation(summary = "更新专家会审轮次评审结果（不关闭轮次）")
    public Object updateRoundResult(@RequestShId Integer shId,
                                  @RequestParam List<Long> roundIds,
                                  @RequestParam Long resultTypeId) {
        expertReviewRoundService.updateRoundResultType(shId, roundIds, resultTypeId);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchAdjustScore")
    @Operation(summary = "批量调整专家会审修正分")
    public Object batchAdjustScore(@RequestShId Integer shId, @RequestBody BatchAdjustScoreRequest request) {
        // 修正分操作的协会以登录上下文为准，防止通过请求体跨协会操作
        request.setShId(shId);
        expertReviewRoundService.batchAdjustScore(request.getShId(), request.getRoundIds(),
                request.getAdjustType(), request.getFormula(), request.getCategoryFormulas());
        return ResponseUtil.ok();
    }

    @PostMapping("/batchFinishExpertSign")
    @Operation(summary = "批量结束专家会审（通过/淘汰）")
    public Object batchFinishExpertSign(@RequestShId Integer shId,
                                        @RequestParam List<Long> processIds,
                                        @RequestParam Long nodeId,
                                        @RequestParam Long userId,
                                        @RequestParam Integer auditStatus) {
        expertGroupService.batchFinishExpertSign(shId, processIds, nodeId, userId, auditStatus);
        return ResponseUtil.ok();
    }

    // ==================== 专家会审投票评选 ====================

    @GetMapping("/expertSignVote/page")
    @Operation(summary = "专家会审投票评选列表（含投票统计）")
    public Object expertSignVotePage(@RequestShId Integer shId, @RequestParam Long declareId,
                                      @RequestParam Long nodeId, Long groupId,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(expertGroupService.expertSignVotePage(shId, declareId, nodeId, groupId, page, size));
    }

    @PostMapping("/expertSignVote/launch")
    @Operation(summary = "发起/重新发起专家会审投票表决（投票人自动取专家组全体专家）")
    public Object expertSignVoteLaunch(@RequestShId Integer shId, @RequestBody @Validated ExpertSignVoteLaunchDto dto) {
        // 投票发起的协会以登录上下文为准，请求体 shId 不作为租户来源
        dto.setShId(shId);
        expertGroupService.expertSignVoteLaunch(dto);
        return ResponseUtil.ok();
    }

    @GetMapping("/expertSignVote/export")
    @Operation(summary = "导出专家会审投票评审结果（按专家展示投票明细）")
    public Object expertSignVoteExport(@RequestShId Integer shId, @RequestParam Long declareId,
                                                    @RequestParam Long nodeId, Long groupId) {
        return ResponseUtil.ok(expertGroupService.expertSignVoteExport(shId, declareId, nodeId, groupId));
    }

}
