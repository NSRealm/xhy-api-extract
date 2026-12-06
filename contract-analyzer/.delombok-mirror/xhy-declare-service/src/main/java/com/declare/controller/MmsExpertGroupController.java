package com.declare.controller;

import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.entity.vo.ProcessNodeBoWithSubmission;
import com.declare.service.ExpertGroupService;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.AssignExpertDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 项目申报表 前端控制器
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/mms/declaration/expertGroup")
public class MmsExpertGroupController {

    @Resource
    private ExpertGroupService expertGroupService;
    @Resource
    private ProjectExpertScoreCategoryService scoreCategoryService;

    @GetMapping("isLeader")
    @Operation(summary = "是否是专家组组长")
    public Object isLeader(@RequestParam Integer shId, @RequestUser Long userId) {
        return ResponseUtil.ok(expertGroupService.getIsLeader(shId, userId));
    }

    @GetMapping("data")
    @Operation(summary = "项目申报专家组组长评审管理面板数据")
    public Object data(@RequestParam Integer shId, @RequestUser Long userId){
        return ResponseUtil.ok(expertGroupService.getAssignData(shId, userId));
    }

    @GetMapping("getDeclareRecords")
    @Operation(summary = "获取分配给专家组的申报记录", parameters = {
            @Parameter(name = "nodeId", description = "流程节点id"),
            @Parameter(name = "userId", description = "当前用户id 根据登录用户获取专家组"),
            @Parameter(name = "projectTypeId", description = "项目类型id"),
            @Parameter(name = "keyword", description = "关键字筛选（项目名称、编号、姓名、手机号）"),
            @Parameter(name = "isAssign", description = "是否已分配 不传nodeId无效"),
            @Parameter(name = "expertName", description = "根据已分配的专家姓名筛选")
    })
    public Object getDeclareRecords(@RequestParam Integer shId, @RequestUser Long userId,
                                    @RequestParam Long declareId, Long nodeId, Long groupId,
                                    @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                    String sortField, String sortType,
                                    Long projectTypeId, String keyword,
                                    Boolean isAssign, String expertName, Long resultTypeId) {
        return ResponseUtil.ok(expertGroupService.getDeclareRecordsWithValid(shId, userId,
                declareId, nodeId, groupId,
                page, size,
                sortField, sortType,
                projectTypeId, keyword,
                isAssign, expertName, resultTypeId));
    }

    @GetMapping("myGroups")
    @Operation(summary = "当前专家在该申报下的工作组")
    public Object myGroups(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long declareId) {
        return ResponseUtil.ok(expertGroupService.listMyGroups(shId, userId, declareId));
    }

    @GetMapping("getDeclareRecordsForAssign")
    @Operation(summary = "获取分配给专家组的申报记录", parameters = {
            @Parameter(name = "nodeId", description = "筛选未分配的节点"),
            @Parameter(name = "groupId", description = "专家组id"),
            @Parameter(name = "projectTypeId", description = "项目类型id"),
            @Parameter(name = "keyword", description = "关键字筛选（项目名称、编号、姓名、手机号）"),
            @Parameter(name = "expertName", description = "根据已分配的专家姓名筛选")
    })
    public Object getDeclareRecordsForAssign(@RequestParam Integer shId, @RequestParam Long declareId, Long nodeId, Long groupId, Boolean isAssign,
                                             @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                             @RequestUser Long userId, Long projectTypeId, String keyword, String expertName) {
        return ResponseUtil.ok(expertGroupService.getDeclareRecordsForAssignWithValid(shId, declareId, userId, nodeId, groupId,
                page, size, projectTypeId, keyword, expertName, isAssign));
    }

    @GetMapping("getGroupExperts")
    @Operation(summary = "获取组内专家", parameters = {
            @Parameter(name = "recordId", description = "当前操作的申报记录id 用于判断是否评审专家和申报记录处于同一单位")
    })
    public Object getGroupExperts(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long declareId,
                                  Long groupId, @RequestParam(required = false) List<Long> recordIds) {
        return ResponseUtil.ok(expertGroupService.getGroupExperts(shId, userId, declareId, groupId, recordIds));
    }

    @PostMapping("assignRoundGroup")
    @Operation(summary = "分配专家")
    @Idempotent
    public Object assignRoundGroup(@RequestBody @Validated AssignExpertDto assignExpertDto) {
        expertGroupService.assignRoundGroup(assignExpertDto);
        return ResponseUtil.ok();
    }

    @PostMapping("/finishExpertComment")
    @Operation(summary = "结束专家评审")
    public Object finishExpertComment(@RequestParam Integer shId, @RequestParam List<Long> processIds, @RequestParam Long nodeId,@RequestUser Long optUser) {
        expertGroupService.finishExpertComment(shId, processIds, nodeId, optUser);
        return ResponseUtil.ok();
    }

    @PostMapping("/finishExpertSign")
    @Operation(summary = "结束专家会审")
    public Object finishExpertSign(@RequestBody @Validated FinishExpertSignDto dto) {
        expertGroupService.finishExpertSign(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("/endReviewShelve")
    @Operation(summary = "会审搁置申报")
    public Object endReviewShelve(@RequestParam Integer shId, @RequestParam Long roundId,@RequestParam Long resultTypeId) {
        expertGroupService.endReviewShelve(shId, roundId, resultTypeId);
        return ResponseUtil.ok();
    }

    @GetMapping("/commentResult")
    @Operation(summary = "评审结果")
    public Object commentResult(@RequestParam Integer shId, @RequestParam Long nodeId, @RequestParam Long recordId) {
        List<ProcessNodeBoWithSubmission> processNodeBos = expertGroupService.commentResult(shId, recordId, nodeId);
        return ResponseUtil.ok(processNodeBos);
    }

    @GetMapping("/scoreCategory")
    @Operation(summary = "申报专家评审类别列表")
    public ApiResult<List<XhyProjectExpertScoreCategoryBo>> scoreCategory(@RequestParam Integer shId, @RequestParam Long declarationId,
                                                                 @RequestParam Long nodeId, Long projectTypeId) {
        return ApiResult.ok(scoreCategoryService.list(shId, declarationId, projectTypeId, nodeId));
    }
}
