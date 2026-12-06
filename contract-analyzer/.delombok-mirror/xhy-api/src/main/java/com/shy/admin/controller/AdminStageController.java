package com.shy.admin.controller;

import com.shy.admin.bo.StageSaveBo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.StageInstanceService;
import com.shy.db.service.StageTemplateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 通用阶段任务引擎-配置接口（对业务无感，前端 {@code @/api/stage.js} 的 stage* 配置方法）。
 * <p>
 * 薄层：只做参数校验 + 调 Service + 包响应。业务规则（初始化幂等、整单保存、自动建任务表单、软删表单）
 * 全在 {@link StageTemplateService} 内；权限（仅总会）与 shId 校验也在通用服务内完成，
 * 这里只把登录上下文里的 shId 传下去，不接收前端传的 shId。
 */
@RestController
@RequestMapping("/admin/stage")
public class AdminStageController {

    @Resource
    private StageTemplateService stageTemplateService;

    /**
     * 「在途活动未同步数量」由执行层算（要查在途实例与它们的未来阶段快照），配置层只负责配置本身，
     * 故这里注入两个通用服务；本 Controller 仍是"参数校验 + 调 Service + 包响应"的薄层。
     */
    @Resource
    private StageInstanceService stageInstanceService;

    /**
     * 初始化默认配置（一键生成默认阶段 + 任务 + 任务表单与预置字段，仅总会；幂等，同一配置归属已有阶段配置则拒绝）。
     * configOwnerId 为配置归属（专委会活动 = 申报主题 id；选填，null 按 0 处理）。
     */
    @PostMapping("/init")
    public Object init(@RequestParam Integer bizType, Long configOwnerId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageTemplateService.initDefault(principal.getShId(), bizType, configOwnerId));
    }

    /**
     * 查询阶段与任务配置（出参 {@code {initialized, stages}} 由通用 Service 直接产出；
     * 未初始化时 stages 为空、initialized=false，前端据此展示"一键生成"空态）。
     */
    @GetMapping("/list")
    public Object list(@RequestParam Integer bizType, Long configOwnerId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageTemplateService.getTemplateList(principal.getShId(), bizType, configOwnerId));
    }

    /**
     * 保存整张配置（阶段改名/新增/排序 + 每个阶段的任务清单，一次提交、同一事务；只对之后新建的实例生效）。
     * <p>
     * bug8090 二轮验收反馈前是「阶段保存」与「任务保存」两个接口、配置页两个保存入口，管理员配完任务点「保存阶段」
     * 会把任务改动丢掉；现收敛为一个入口：{@code stages[].tasks} 必填（可空数组），字段缺失即报错。
     */
    @PostMapping("/save")
    public Object save(@RequestBody @Validated StageSaveBo stageSaveBo, @LoginInfo XhyPrincipal principal) {
        stageTemplateService.saveStages(principal.getShId(), stageSaveBo.getBizType(),
                stageSaveBo.getConfigOwnerId(), stageSaveBo.getStages());
        return ResponseUtil.ok();
    }

    /**
     * 删除阶段（软删阶段及其任务定义与任务表单；只对之后新建的实例生效）。
     */
    @PostMapping("/delete")
    public Object delete(@RequestParam Long stageId, @LoginInfo XhyPrincipal principal) {
        stageTemplateService.deleteStage(principal.getShId(), stageId);
        return ResponseUtil.ok();
    }

    /**
     * 「在途活动未同步数量」（仅总会；配置保存后的提示用）：出参 {@code {inflightCount, inconsistentCount}}
     * 由通用 Service 直接产出 —— inflightCount 为该租户该业务类型下 state=1 的实例数，inconsistentCount 为其中
     * "未来阶段/任务与当前配置不一致"的实例数（前端只在 &gt; 0 时提示"有 N 个在途活动仍按旧配置推进"）。
     */
    @GetMapping("/inflightDiff")
    public Object inflightDiff(@RequestParam Integer bizType, Long configOwnerId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(stageInstanceService.getInflightDiff(principal.getShId(), bizType, configOwnerId));
    }
}
