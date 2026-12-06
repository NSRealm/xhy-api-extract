package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TKJob;
import com.shy.db.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("/admin/job")
@Tag(name = "职务管理")
public class AdminJobController {

    @Autowired
    private JobService jobService;

    @GetMapping("/listV2")
    @Operation(summary = "获取职务列表", parameters = {
            @Parameter(name = "type", description = "列表类型 1会员等级职务 2任职职务"),
            @Parameter(name = "branchType", description = "任职机构类型 1 分会 2专委会"),
            @Parameter(name = "memberType", description = "适用会员类型 1个人 2单位（仅会员等级生效，返回该类型+共用）")
    })
    public Object getJobList(@RequestShId Integer shId, Integer roleCode, Integer branchId,
                               @RequestParam(defaultValue = "1") Integer type, Integer branchType,
                               Integer memberType, @RequestParam(required = false) List<Integer> includeJobIds) {
        Map<String, Object> map = jobService.getJobList(shId, roleCode, branchId, type, branchType,
                memberType, includeJobIds);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/branchAllJob")
    @Operation(summary = "获取分支机构的所有职务（包括任职和会员等级）")
    public Object branchAllJob(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<TKJob> jobs = jobService.branchAllJob(shId, branchId);
        return ResponseUtil.ok(jobs);
    }

    @PostMapping("delete")
    @Operation(summary = "删除职务")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer id) {
        jobService.deleteJob(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/forbid")
    @Operation(summary = "禁用职务")
    public Object forbidJob(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "1") Integer isForbid) {
        Integer result = jobService.updateJobForbidden(shId, id, isForbid);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/add")
    @Operation(summary = "添加职务")
    public Object addJob(@RequestShId Integer shId, @Validated TKJob job) {
        // 添加职务以登录租户为准，忽略请求体传入的 shId
        job.setShId(shId);
        jobService.addJobNew(job);
        return ResponseUtil.ok();
    }

    /**
     * @param jobId
     * @param job
     * @return
     * @desc 职务编辑
     */
    @PostMapping("/{id}/update")
    @Operation(summary = "修改职务")
    public Object updateJob(@RequestShId Integer shId, @PathVariable(value = "id") Integer jobId, @Validated TKJob job, @LoginInfo XhyPrincipal principal) {
        job.setShId(shId);
        jobService.updateJob(jobId, job, principal, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "职务上移")
    @Idempotent
    public Object moveUp(@RequestShId Integer shId, @RequestParam Integer id,@RequestParam Integer sortOrder) {
        jobService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }


    @GetMapping("/memberJobs")
    @Operation(summary = "获取会员的职务列表", parameters ={})
    public Object memberJobs(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<TKJob> list = jobService.findByShId(shId, branchId, 1);
        return ResponseUtil.ok(list);
    }

    @GetMapping("applyJobs")
    @Operation(summary = "获取申请职务列表", parameters ={
            @Parameter(name = "shId", description = "协会id", required = true),
            @Parameter(name = "branchId", description = "分支机构id", required = true),
            @Parameter(name = "showType", description = "申请类型，1个人 2单位", required = true),
    })
    public Object applyJobs(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId, @RequestParam(defaultValue = "1") Integer showType) {
        List<TKJob> applyJobs = jobService.getApplyJobs(shId, branchId, showType, 1);
        return ResponseUtil.ok(applyJobs);
    }

    @PostMapping("updateApplyJobs")
    @Operation(summary = "修改申请职务")
    public Object updateApplyJobs(@RequestShId Integer shId, @RequestParam List<Integer> jobIds, @RequestParam Integer showType) {
        jobService.updateApplyJobs(jobIds, showType, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteApplyJob")
    @Operation(summary = "删除申请职务")
    public Object deleteApplyJob(@RequestShId Integer shId, @RequestParam Integer jobId, @RequestParam Integer showType) {
        jobService.deleteApplyJob(jobId, showType, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("needPayJobs")
    @Operation(summary = "获取需要付费的职务列表")
    public Object needPayJobs(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(jobService.getNeedPayJobs(shId, branchId));
    }

    @GetMapping("resetJobSort")
    @Operation(summary = "重置职务排序")
    public Object resetJobSort(@RequestShId Integer shId, @RequestParam Integer branchId){
        jobService.resetJobSort(shId, branchId);
        return ResponseUtil.ok();
    }

}
