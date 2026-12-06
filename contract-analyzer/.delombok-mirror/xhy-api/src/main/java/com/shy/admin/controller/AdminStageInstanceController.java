package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.StageTaskDraftBo;
import com.shy.db.bo.StageTaskSubmitBo;
import com.shy.db.service.StageInstanceService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 通用阶段任务引擎-执行接口（对业务无感，前端 {@code @/api/stage.js} 的 stage* 执行方法）。
 * <p>
 * 薄层：只做参数校验 + 调 Service + 包响应。任务状态派生、推进判据、快照与留痕全在
 * {@link StageInstanceService} 内；权限（确认/退回/推进/回退/完成 = 仅总会，提交 = 实例归属方）
 * 与 shId 校验也在通用服务内完成，这里只把登录上下文里的 shId / 操作人传给 Service。
 */
@RestController
@RequestMapping("/admin/stage/instance")
public class AdminStageInstanceController {

    @Resource
    private StageInstanceService stageInstanceService;

    /**
     * 实例详情（实例 + 阶段条，每阶段带必填完成度 requiredDone / requiredTotal）。
     */
    @GetMapping("/detail")
    public Object detail(@RequestParam Long instanceId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getInstanceDetail(principal.getShId(), instanceId));
    }

    /**
     * 某实例阶段下的任务清单（任务 + 各次提交记录）。
     */
    @GetMapping("/stageTaskList")
    public Object stageTaskList(@RequestParam Long instanceId, @RequestParam Long instanceStageId,
                                @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getStageTaskList(principal.getShId(), instanceId, instanceStageId));
    }

    /**
     * 活动总览「表单记录 / 申请汇总」：实例下的全部提交记录（含阶段/任务快照名与确认信息）。
     */
    @GetMapping("/records")
    public Object records(@RequestParam Long instanceId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.listInstanceRecords(principal.getShId(), instanceId));
    }

    /**
     * 提交任务（专委会提交一份表单答案）。
     * <p>
     * 入参 recordId 可选：为空 = 新增一份；非空 = 只接受本任务下的"草稿"（提升为正式提交）或"已退回的份"（重提，
     * 复用原记录、份数与 seq 都不变）—— 判定与校验全在通用服务内，Controller 只透传。
     * <p>
     * 出参 `{recordId, seq}`：seq 供前端提示「已提交第 N 份」并在多份任务里连续填下一份。
     */
    @PostMapping("/task/submit")
    public Object taskSubmit(@RequestBody @Validated StageTaskSubmitBo stageTaskSubmitBo,
                             @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.submitTask(principal.getShId(), stageTaskSubmitBo.getInstanceTaskId(),
                stageTaskSubmitBo.getRecordId(), stageTaskSubmitBo.getRemark(), stageTaskSubmitBo.getPages(),
                principal.getUserId(), principal.getUsername()));
    }

    /**
     * 保存任务草稿（覆盖式：每个任务只有一份草稿，后保存者为准）。
     * <p>
     * 草稿不占份、不做必填校验，答案与正式提交共用同一条存储链路；出参为草稿记录id（也是答案的 recordId）。
     */
    @PostMapping("/task/draft/save")
    public Object taskDraftSave(@RequestBody @Validated StageTaskDraftBo stageTaskDraftBo,
                                @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.saveTaskDraft(principal.getShId(), stageTaskDraftBo,
                principal.getUserId(), principal.getUsername()));
    }

    /**
     * 读取任务草稿信息（谁、什么时候存的、提交说明）；无草稿返回 null。
     * 答案结构由前端按 formId + draftId 走既有 pageWithAnswer 取。
     */
    @GetMapping("/task/draft")
    public Object taskDraft(@RequestParam Long instanceTaskId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getTaskDraft(principal.getShId(), instanceTaskId));
    }

    /**
     * 删除任务草稿（软删记录 + 清答案），用于「清空重填」；无草稿时幂等返回成功。
     */
    @PostMapping("/task/draft/delete")
    public Object taskDraftDelete(@RequestParam Long instanceTaskId, @LoginInfo XhyPrincipal principal) {
        stageInstanceService.deleteTaskDraft(principal.getShId(), instanceTaskId);
        return ResponseUtil.ok();
    }

    /**
     * 确认任务（总会确认某一份答案，条件更新 status 1→2；状态已变更时由通用服务提示刷新重试）。
     */
    @PostMapping("/task/confirm")
    public Object taskConfirm(@RequestParam Long recordId, String confirmRemark,
                              @LoginInfo XhyPrincipal principal) {
        stageInstanceService.confirmTask(principal.getShId(), recordId, confirmRemark, principal.getUserId(),
                principal.getUsername());
        return ResponseUtil.ok();
    }

    /**
     * 退回任务（总会退回某一份答案，条件更新 status 1→3；退回原因必填，由通用服务校验）。
     */
    @PostMapping("/task/reject")
    public Object taskReject(@RequestParam Long recordId, @RequestParam String confirmRemark,
                             @LoginInfo XhyPrincipal principal) {
        stageInstanceService.rejectTask(principal.getShId(), recordId, confirmRemark, principal.getUserId(),
                principal.getUsername());
        return ResponseUtil.ok();
    }

    /**
     * 推进阶段（advanceType：1 正常 / 2 特批；必填任务齐备度与 advanceType 是否相符由后端判定）。
     */
    @PostMapping("/stage/advance")
    public Object advance(@RequestParam Long instanceId, @RequestParam Integer advanceType,
                          @RequestParam String remark, @LoginInfo XhyPrincipal principal) {
        stageInstanceService.advanceStage(principal.getShId(), instanceId, advanceType, remark,
                principal.getUserId(), principal.getUsername());
        return ResponseUtil.ok();
    }

    /**
     * 回退阶段（回到上一阶段，任务状态不重置；回退说明必填）。
     */
    @PostMapping("/stage/rollback")
    public Object rollback(@RequestParam Long instanceId, @RequestParam String remark,
                           @LoginInfo XhyPrincipal principal) {
        stageInstanceService.rollbackStage(principal.getShId(), instanceId, remark, principal.getUserId(),
                principal.getUsername());
        return ResponseUtil.ok();
    }

    /**
     * 完成归档（仅当前阶段为最后一个阶段时可调用，实例 state=2；完成说明选填）。
     */
    @PostMapping("/finish")
    public Object finish(@RequestParam Long instanceId, String remark,
                         @LoginInfo XhyPrincipal principal) {
        stageInstanceService.finishInstance(principal.getShId(), instanceId, remark, principal.getUserId(),
                principal.getUsername());
        return ResponseUtil.ok();
    }

    /**
     * 阶段分布统计（节点条数量口径：未删除实例按当前阶段分组计数）。
     * <p>
     * 纯透传：ownerBranchId 只按语义转发，身份判定（分支机构忽略入参、强制用自身归属）与 totalAll 求和
     * 都在通用 Service 内完成，出参 {@code {list, totalAll}} 亦由 Service 直接产出。
     */
    @GetMapping("/stageCount")
    public Object stageCount(@RequestParam Integer bizType, Long configOwnerId, Integer ownerBranchId,
                             @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getStageCount(principal.getShId(), bizType, configOwnerId,
                ownerBranchId));
    }

    /**
     * 操作流水（分页；出参 {@code {list, total}} 由通用 Service 直接产出，与前端读取口径一致）。
     */
    @GetMapping("/log")
    public Object log(@RequestParam Long instanceId, @RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getLogList(principal.getShId(), instanceId, page, size));
    }

    /**
     * 「同步未走到阶段」差异预览（仅总会）：只比 sort &gt; 当前阶段 sort 的未来阶段及其任务与当前配置的差异，
     * 出参 {@code {syncable, reason, stages, tasks}} 由通用 Service 直接产出；无差异/已归档只回 syncable=false + reason，
     * 不抛异常（前端据此不展示提示条）。
     */
    @GetMapping("/syncPreview")
    public Object syncPreview(@RequestParam Long instanceId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getSyncPreview(principal.getShId(), instanceId));
    }

    /**
     * 执行「同步未走到阶段」（仅总会；表单编码入参）：把未来阶段与其任务快照按当前配置对齐（按 ref id，不做名字匹配），
     * 已过阶段与当前阶段不动；出参 {@code {addedStages, removedStages, updatedStages, addedTasks, removedTasks,
     * updatedTasks}} 由通用 Service 产出。幂等（无差异时全 0），实例已归档由通用服务抛出业务异常「活动已归档，不能同步阶段配置」。
     */
    @PostMapping("/sync")
    public Object sync(@RequestParam Long instanceId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.sync(principal.getShId(), instanceId, principal.getUserId(),
                principal.getUsername()));
    }

    /**
     * 新增「补充材料」（分支机构自建的实例级临时任务，见设计说明书 §12）：后端同时建一张空表单，
     * 出参 {@code {taskId, formId}} —— formId 供前端跳现有字段配置页，字段配好后即可像普通任务一样提交。
     * <p>
     * 入参 {@code taskName} 必填（材料名称 = 表单标题）；权限（实例归属分支机构）、实例在途、当前阶段进行中
     * 与名称非空/长度校验全在通用服务内完成，这里只透传登录身份。
     */
    @PostMapping("/supplement/add")
    public Object supplementAdd(@RequestParam Long instanceId, @RequestParam String taskName,
                                @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.createSupplementTask(principal.getShId(), instanceId, taskName,
                principal.getUserId(), principal.getUsername()));
    }

    /**
     * 删除「补充材料」（仅限"实例级补充材料且无任何提交记录"的行：软删任务行 + 同事务软删其表单）；
     * 已提交过由通用服务拒绝并提示「该补充材料已提交，不能删除」。权限校验同样在通用服务内，Controller 只透传。
     */
    @PostMapping("/supplement/delete")
    public Object supplementDelete(@RequestParam Long taskId, @LoginInfo XhyPrincipal principal) {
        stageInstanceService.deleteSupplementTask(principal.getShId(), taskId, principal.getUserId(),
                principal.getUsername());
        return ResponseUtil.ok();
    }
}
