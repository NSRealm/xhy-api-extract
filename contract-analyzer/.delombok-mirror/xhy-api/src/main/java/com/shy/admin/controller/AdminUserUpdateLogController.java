package com.shy.admin.controller;


import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpUserLogDetail;
import com.shy.db.entity.ZpUserModifyLog;
import com.shy.db.service.UserUpdateLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/modifyLog")
@Tag(name = "用户修改日志api")
public class AdminUserUpdateLogController {

    @Resource
    private UserUpdateLogService userUpdateLogService;

    @GetMapping("/memberModifyLogs")
    @Operation(summary = "会员修改日列表，包含会员信息，单位信息，人员信息修改")
    public Object getLogList(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = userUpdateLogService.getLogListByMemberId(shId, memberId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("batchRead")
    @Operation(summary = "批量已读")
    public Object batchRead(@RequestParam List<Long> logIds, @RequestShId Integer shId){
        userUpdateLogService.batchRead(shId, logIds);
        return ResponseUtil.ok();
    }

    @GetMapping("userModifyLogs")
    @Operation(summary = "用户修改日志列表")
    public Object userModifyLogs(@RequestShId Integer shId, String keyword,
                                 @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = userUpdateLogService.userModifyLogs(shId, keyword, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/logDetailList")
    @Operation(summary = "日志详情")
    public Object getLogDetailList(@RequestShId Integer shId, @RequestParam Long logId) {
        List<ZpUserLogDetail> demands = userUpdateLogService.findLogDetailListByShId(shId, logId);
        // 已读状态也按租户更新，避免详情不存在时误改其他协会的日志
        userUpdateLogService.updateLogReadStatus(logId, shId);
        return ResponseUtil.ok(demands);
    }

    @PostMapping("/deleteLog")
    @Operation(summary = "删除日志记录")
    public Object deleteLog(@RequestParam Long id, @RequestShId Integer shId) {
        int result = userUpdateLogService.deleteLog(id, shId);
        return ResponseUtil.ok(result);
    }


    @PostMapping("/updateLog")
    @Operation(summary = "修改日志记录")
    public Object updateLog(ZpUserModifyLog log, @RequestShId Integer shId) {
        // 该接口是表单绑定，不经过 RequestBodyAdvice，必须显式覆盖登录租户
        log.setShId(shId);
        if (log.getId() == null) {
            return ResponseUtil.badArgument();
        }

        int result = userUpdateLogService.updateLog(log);
        return ResponseUtil.ok(result);
    }

}
