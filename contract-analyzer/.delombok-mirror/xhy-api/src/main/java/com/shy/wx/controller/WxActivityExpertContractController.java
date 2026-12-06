package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivityExpertContractSignDto;
import com.shy.db.service.ActivityExpertContractService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("${minaCp.name}/wx/signUp")
public class WxActivityExpertContractController {

    @Resource
    private ActivityExpertContractService activityExpertContractService;

    @GetMapping("activityExpertContractContext")
    @Operation(summary = "获取活动专家劳务合同")
    public Object activityExpertContractContext(@RequestParam(name = "xh_id") Integer shId,
                                                @RequestParam Long id,
                                                @RequestUser Long userId) {
        return ResponseUtil.ok(activityExpertContractService.getContext(shId, userId, id));
    }

    @PostMapping("signActivityExpertContract")
    @Operation(summary = "签署活动专家劳务合同")
    public Object signActivityExpertContract(@RequestParam(name = "xh_id") Integer shId,
                                             @RequestUser Long userId,
                                             @RequestBody @Validated ActivityExpertContractSignDto signDto) {
        return ResponseUtil.ok(activityExpertContractService.sign(shId, userId, signDto));
    }
}
