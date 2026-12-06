package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.CommitteeActivityTopicSaveBo;
import com.shy.db.service.CommitteeActivityTopicService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 专委会活动-申报主题接口（前端 {@code @/api/committeeActivity.js} 的 topic* 方法）。
 * <p>
 * 薄层：只做参数校验 + 调 Service + 包响应。权限（写操作仅总会）、可见性（分支机构只看已上线）、
 * 上线前置校验、名称唯一、申请数量统计全在 {@link CommitteeActivityTopicService} 内；
 * shId 一律取登录上下文，不接收前端传的租户。
 */
@RestController
@RequestMapping("/admin/committeeActivityTopic")
public class AdminCommitteeActivityTopicController {

    @Resource
    private CommitteeActivityTopicService topicService;

    /**
     * 主题分页列表：总会可按上下线筛选；分支机构只返回已上线主题（忽略 publishStatus）。
     */
    @GetMapping("/list")
    public Object list(String keyword, Integer publishStatus,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(topicService.getTopicPage(principal.getShId(), keyword, publishStatus, page, size));
    }

    /**
     * 主题详情：基础信息 + 申请表单定位（供「表单字段设置」tab）+ 申请数量 + 配置状态。
     */
    @GetMapping("/detail")
    public Object detail(@RequestParam Long topicId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(topicService.getTopicDetail(principal.getShId(), topicId));
    }

    /**
     * 新增/编辑主题（仅总会）：id 为空 = 新增（默认下线）；只改名称与截止时间，状态走 publish 接口。
     */
    @PostMapping("/save")
    public Object save(@RequestBody @Validated CommitteeActivityTopicSaveBo bo, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(topicService.save(principal.getShId(), bo, principal.getUserId()));
    }

    /**
     * 上下线（仅总会）：publishStatus 1 上线 / 0 下线；上线前校验阶段配置与申请表单字段已配好。
     */
    @PostMapping("/publish")
    public Object publish(@RequestParam Long topicId, @RequestParam Integer publishStatus,
                          @LoginInfo XhyPrincipal principal) {
        topicService.publish(principal.getShId(), topicId, publishStatus, principal.getUserId());
        return ResponseUtil.ok();
    }

    /**
     * 删除主题（仅总会）：有申请记录时拒绝（只能下线）；空主题删除时同事务软删其阶段配置。
     */
    @PostMapping("/delete")
    public Object delete(@RequestParam Long topicId, @LoginInfo XhyPrincipal principal) {
        topicService.delete(principal.getShId(), topicId);
        return ResponseUtil.ok();
    }
}
