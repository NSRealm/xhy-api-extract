package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ActivityLiveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/admin/activityLive/")
@Tag(name = "活动现场api")
public class AdminActivityLiveController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminActivityLiveController.class);
    @Autowired
    private ActivityLiveService activityLiveService;

    @Operation(summary = "根据type获取不同的数据 1-签到列表 2-弹幕 3-表决结果 4-表决状态。" + "其中签到列表获取的是上次请求与本次请求之间的增量数据，其他三种获取的为实时的全量数据。", parameters = {@Parameter(name = "voteId", description = "查询表决的时候需要带上这个参数 投票状态：0-未发送 1-未表决 2-已通过 -1-未通过")})
    @GetMapping("getDataByType")
    public Object getDataByType(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Integer type, Long voteId, Date checkTime) {
        Object data = activityLiveService.getDataByType(shId, activityId, type, voteId, checkTime);
        return ResponseUtil.ok(data);
    }
}
