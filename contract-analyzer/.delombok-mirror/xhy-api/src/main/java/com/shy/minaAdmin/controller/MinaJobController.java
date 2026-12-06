package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.JobService;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@RestController
@RequestMapping("minaAdmin/job")
@Tag(name= "职务api")
public class MinaJobController {

    @Autowired
    private JobService jobService;

    @GetMapping("list")
    @Operation(summary="职务列表")
    public Object list(Integer shId, Integer roleCode, @RequestParam(defaultValue = "0") Integer branchId,
                       Integer memberType, @RequestParam(required = false) List<Integer> includeJobIds) {
        // 小程序审核入会同样按申请人类型过滤会员等级；includeJobIds 保留申请时已选等级用于回显
        Map<String, Object> map = jobService.getJobList(shId, roleCode, branchId, 1, null, memberType, includeJobIds);
        return ResponseUtil.ok(map);
    }
}
