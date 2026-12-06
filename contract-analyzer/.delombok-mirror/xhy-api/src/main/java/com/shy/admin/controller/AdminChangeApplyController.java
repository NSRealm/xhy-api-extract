package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyChangeApply;
import com.shy.db.entity.XhyChangeApplyConfig;
import com.shy.db.service.ChangeApplyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("admin/changeApply")
@Tag(name= "申请变更api")
public class AdminChangeApplyController {

    @Resource
    private ChangeApplyService changeApplyService;

    @GetMapping("/list")
    @Operation(summary = "申请变更列表")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer auditStatus) {
        return ResponseUtil.ok(changeApplyService.getList(shId, page, size, auditStatus));
    }


    @PostMapping("/config")
    @Operation(summary = "申请变更配置 changeType: 1 变更负责人 2 变更分支机构 3 变更职务")
    public Object config(@RequestBody XhyChangeApplyConfig config, @RequestShId Integer shId) {
        config.setShId(shId);
        changeApplyService.config(config);
        return ResponseUtil.ok();
    }

    /**
     * 配置信息
     * @return
     */
    @PostMapping("/getConfig")
    @Operation(summary = "配置信息")
    public Object getConfig(@RequestShId Integer shId, @RequestParam Integer changeType) {
        XhyChangeApplyConfig config = changeApplyService.getConfig(shId, changeType);
        return ResponseUtil.ok(config);
    }

    @GetMapping("/detail")
    @Operation(summary = "变更申请详情")
    public ApiResult<XhyChangeApply> detail(@RequestShId Integer shId, @RequestParam Integer applyId) {
        return ApiResult.ok(changeApplyService.detail(shId, applyId));
    }

}
