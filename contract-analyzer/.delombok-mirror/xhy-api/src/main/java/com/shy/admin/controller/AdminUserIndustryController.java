package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.UserIndustryService;
import com.shy.db.vo.IndustryStatVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


/**
 * 会员行业统计（秘书处）。
 * 租户 id 统一取自登录令牌，不再接收前端传入的 shId。
 */
@RestController
@RequestMapping("/admin/user/industry")
public class AdminUserIndustryController {

    @Resource
    private UserIndustryService userIndustryService;


    @GetMapping("industryStat")
    @Operation(summary = "会员按行业统计")
    public Object industryStat(@RequestShId Integer shId) {
        List<IndustryStatVo> industryStatList = userIndustryService.statIndustry(shId);
        return ResponseUtil.ok(industryStatList);
    }
}
