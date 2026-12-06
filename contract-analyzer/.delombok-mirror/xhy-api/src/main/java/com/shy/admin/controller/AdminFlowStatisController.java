package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.CdnFlowStatService;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;


@RestController
@RequestMapping("/admin/shFlowStatis")
public class AdminFlowStatisController {

    @Autowired
    private CdnFlowStatService cdnFlowStatService;

    @GetMapping("/getShFlowsByShId")
    public Object getShFlowsByShId(@RequestShId Integer shId, String startTime, String endTime
            , @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(cdnFlowStatService.getShFlowsByShId(shId, startTime, endTime, page, size));
    }

    @GetMapping("/statShFlowsByShId")
    public Object statShFlowsByShId(@RequestShId Integer shId, @RequestParam String startTime, @RequestParam String endTime) {
        return ResponseUtil.ok(cdnFlowStatService.statShFlowsByShId(shId, startTime, endTime));
    }

    @GetMapping("syncFlowByDate")
    public Object syncFlowByDate(@RequestParam Date statTime) throws TencentCloudSDKException {
        cdnFlowStatService.saveCdnFlowInfo(statTime);
        return ResponseUtil.ok();
    }

}
