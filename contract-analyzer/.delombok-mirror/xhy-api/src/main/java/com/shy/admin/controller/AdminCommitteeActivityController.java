package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.CommitteeActivityAddBo;
import com.shy.db.bo.CommitteeActivityCreateBo;
import com.shy.db.service.CommitteeActivityService;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 专委会活动（活动台账）接口（前端 {@code @/api/committeeActivity.js}）。
 * <p>
 * 薄层：只做参数校验 + 调 Service + 包响应。业务字段回填（附录 B 映射）、数据范围（总会/分支机构）、
 * 主题状态校验、发起活动编排、AI 草稿与创建活动关联全在 {@link CommitteeActivityService} 内；
 * shId 与发起人身份（adminBranch / userId / username）取自登录上下文后传入，不接收前端传的租户与身份。
 */
@RestController
@RequestMapping("/admin/committeeActivity")
public class AdminCommitteeActivityController {

    @Resource
    private CommitteeActivityService committeeActivityService;

    /**
     * 主题内申请记录列表（分页）：返回 list + total + stageCounts + totalAll。
     * topicId 必填（阶段节点条与列表都只统计该主题）；branchId 仅总会身份生效，分支机构身份由服务端强制取自身归属。
     * <p>
     * 除 page/size（带默认值）外都是选填参数，故不写 {@code @RequestParam}（本仓约定：该注解只用于必传参数，
     * 缺参直接 400；选填一律裸参数）；日期直接收 {@code Date}，由全局 {@code DateConverter}（xhy-common）
     * 解析 {@code yyyy-MM-dd}，不需要日期格式注解。
     */
    @GetMapping("/list")
    public Object list(@RequestParam Long topicId,
                       Integer branchId,
                       Long stageId,
                       String keyword,
                       Date startTimeBegin,
                       Date startTimeEnd,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.getActivityPage(principal.getShId(), topicId, branchId, stageId,
                keyword, startTimeBegin, startTimeEnd, page, size));
    }

    /**
     * 「我的申请」列表（分支机构专用）：本会跨主题的全部台账记录（含已下线主题），
     * 保证主题下线后仍能继续处理在途申请。不返回阶段节点条。
     */
    @GetMapping("/myList")
    public Object myList(String keyword,
                         Long stageId,
                         Date startTimeBegin,
                         Date startTimeEnd,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.getMyActivityPage(principal.getShId(), keyword, stageId,
                startTimeBegin, startTimeEnd, page, size));
    }

    /**
     * 发起活动（专委会提交申请表单）：出参 activityId + stageInstanceId + recordId。
     * 申请表单由服务端按主题取"第一阶段第一张任务"，发起人身份取登录上下文（仅分支机构身份可发起）。
     */
    @PostMapping("/add")
    public Object add(@RequestBody @Validated CommitteeActivityAddBo committeeActivityAddBo,
                      @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.add(principal.getShId(), committeeActivityAddBo.getTopicId(),
                committeeActivityAddBo.getRemark(), committeeActivityAddBo.getPages(), principal.getAdminBranch(),
                principal.getUserId(), principal.getUsername()));
    }

    /**
     * 保存活动申请草稿（仅专委会）：入参与发起相同。出参为台账 id。
     */
    @PostMapping("/applyDraft/save")
    public Object saveApplyDraft(@RequestBody @Validated CommitteeActivityAddBo committeeActivityAddBo,
                                 @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.saveApplyDraft(principal.getShId(),
                committeeActivityAddBo.getTopicId(), committeeActivityAddBo.getRemark(),
                committeeActivityAddBo.getPages(), principal.getAdminBranch(), principal.getUserId(),
                principal.getUsername()));
    }

    /**
     * 获取某主题的申请表单（发起活动页渲染用）：出参 taskId + taskName + formId + pages；
     * 有未提交申请时另带 activityId、remark，以及带草稿答案的页。
     * 主题未上线/已截止/未初始化时返回明确业务错误。
     */
    @GetMapping("/applyForm")
    public Object applyForm(@RequestParam Long topicId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.getApplyForm(principal.getShId(), topicId));
    }

    /**
     * 活动详情（业务字段 + 通用阶段流实例详情 + 所属主题 + 已关联活动）。
     */
    @GetMapping("/detail")
    public Object detail(@RequestParam Long activityId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.getActivityDetail(principal.getShId(), activityId));
    }

    /**
     * AI 生成活动草稿（仅总会；不落库）：把该申请的表单文本答案交给 agent 生成活动主体字段，
     * 前端弹窗确认/修改后再调 activityCreate。
     */
    @PostMapping("/activityDraft")
    public Object activityDraft(@RequestParam Long activityId, HttpServletRequest request,
                                @LoginInfo XhyPrincipal principal) {
        // 原样转发当前管理员的 Authorization：agent 用它回源校验调用方身份，不在 xhy 侧另造凭据
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        return ResponseUtil.ok(committeeActivityService.buildActivityDraft(principal.getShId(), activityId, authorization));
    }

    /**
     * 按管理员确认后的字段创建活动并回写台账关联（仅总会）：出参新建活动 id。
     */
    @PostMapping("/activityCreate")
    public Object activityCreate(@RequestBody @Validated CommitteeActivityCreateBo bo,
                                 @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(committeeActivityService.createActivity(principal.getShId(), bo,
                principal.getUserId(), principal.getUsername()));
    }

    /**
     * 删除活动（软删活动主体并同事务软删其阶段流实例）。
     */
    @PostMapping("/delete")
    public Object delete(@RequestParam Long activityId, @LoginInfo XhyPrincipal principal) {
        committeeActivityService.delete(principal.getShId(), activityId);
        return ResponseUtil.ok();
    }
}
