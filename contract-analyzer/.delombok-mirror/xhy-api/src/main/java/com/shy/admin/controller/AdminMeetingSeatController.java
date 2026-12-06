package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyMeetingSeat;
import com.shy.db.entity.XhyMeetingSeatLayout;
import com.shy.db.service.MeetingSeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会议排座管理Controller
 *
 * @author lxl
 */
@RestController
@RequestMapping("/admin/meetingSeat")
@Tag(name = "会议排座api")
public class AdminMeetingSeatController {

    @Autowired
    private MeetingSeatService meetingSeatService;

    @PostMapping("/initLayout")
    @Operation(summary = "初始化或更新座位布局", parameters = {
            @Parameter(name = "shId", description = "协会ID", required = true),
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "rowNum", description = "行数", required = true),
            @Parameter(name = "colNum", description = "列数", required = true),
            @Parameter(name = "colOrderType", description = "座号顺序 1从左到右 2左单右双 3左双右单")
    })
    @Idempotent
    public Object initLayout(@Validated(Valid.Create.class) @RequestBody XhyMeetingSeatLayout layout,
                             @RequestShId Integer shId) {
        Long layoutId = meetingSeatService.initLayout(layout, shId);
        return ResponseUtil.ok(layoutId);
    }

    @GetMapping("/layout")
    @Operation(summary = "获取座位布局", parameters = {
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "shId", description = "协会ID", required = true)
    })
    public Object getLayout(@RequestParam Integer activityId, @RequestShId Integer shId) {
        XhyMeetingSeatLayout layout = meetingSeatService.getLayout(activityId, shId);
        return ResponseUtil.ok(layout);
    }

    @GetMapping("/seatList")
    @Operation(summary = "获取座位列表", parameters = {
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "shId", description = "协会ID", required = true)
    })
    public Object getSeatList(@RequestParam Integer activityId, @RequestShId Integer shId) {
        List<XhyMeetingSeat> seatList = meetingSeatService.getSeatList(activityId, shId);
        return ResponseUtil.ok(seatList);
    }

    @GetMapping("customerList")
    @Operation(summary="宾客列表",parameters = {
            @Parameter(name = "sortFiled", description = "排序字段 1活动身份 2单位名称 3会员身份"),
            @Parameter(name = "sortType", description = "排序方式 0 升序 1 降序"),
            @Parameter(name = "jobId", description = "会员等级id，为空表示不筛选")
    })
    public Object customerList(@RequestParam Integer activityId, @RequestShId Integer shId,
                                @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "1") Integer sortType, @RequestParam(defaultValue = "1") Integer sortFiled,
                               @RequestParam(defaultValue = "10") Integer size, String username, Integer jobId) {
        return ResponseUtil.ok(meetingSeatService.getCustomerList(activityId, shId, page, size, username, sortType, sortFiled, jobId));
    }

    @PostMapping("/assignSeat")
    @Operation(summary = "分配座位（选人入座）")
    @Idempotent
    public Object assignSeat(@RequestParam Long seatId,@RequestParam Long actUserId,
                             @RequestShId Integer shId) {
        meetingSeatService.assignSeat(seatId, actUserId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/moveSeat")
    @Operation(summary = "移动座位（从A座位移动到B座位）", parameters = {
            @Parameter(name = "fromSeatId", description = "A座位ID", required = true),
            @Parameter(name = "toSeatId", description = "B座位ID", required = true),
    })
    @Idempotent
    public Object moveSeat(@RequestParam Long fromSeatId, @RequestParam Long toSeatId,
                           @RequestShId Integer shId) {
        meetingSeatService.moveSeat(fromSeatId, toSeatId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/swapSeat")
    @Operation(summary = "交换座位（两个座位都有人）", parameters = {
            @Parameter(name = "fromSeatId", description = "A座位ID", required = true),
            @Parameter(name = "toSeatId", description = "B座位ID", required = true),
    })
    @Idempotent
    public Object swapSeat(@RequestParam Long fromSeatId, @RequestParam Long toSeatId,
                           @RequestShId Integer shId) {
        meetingSeatService.swapSeat(fromSeatId, toSeatId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/clearSeat")
    @Operation(summary = "清空座位", parameters = {
            @Parameter(name = "id", description = "座位ID", required = true),
    })
    public Object clearSeat(@RequestParam Long id, @RequestShId Integer shId) {
        meetingSeatService.clearSeat(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/setSeatDisabled")
    @Operation(summary = "设置座位禁止/解禁排座", parameters = {
            @Parameter(name = "id", description = "座位ID", required = true),
            @Parameter(name = "disabled", description = "是否禁止排座", required = true),
    })
    public Object setSeatDisabled(@RequestParam Long id, @RequestParam Boolean disabled,
                                  @RequestShId Integer shId) {
        meetingSeatService.setSeatDisabled(id, disabled, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/setCheckInAnchor")
    @Operation(summary = "设置签到自动排座锚点", parameters = {
            @Parameter(name = "shId", description = "协会ID", required = true),
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "rowNum", description = "锚点行号", required = true),
            @Parameter(name = "colNum", description = "锚点列号", required = true),
    })
    @Idempotent
    public Object setCheckInAnchor(@RequestShId Integer shId, @RequestParam Integer activityId,
                                   @RequestParam Integer rowNum, @RequestParam Integer colNum) {
        meetingSeatService.setCheckInAnchor(shId, activityId, rowNum, colNum);
        return ResponseUtil.ok();
    }

    @PostMapping("/clearCheckInAnchor")
    @Operation(summary = "清除签到自动排座锚点", parameters = {
            @Parameter(name = "shId", description = "协会ID", required = true),
            @Parameter(name = "activityId", description = "活动ID", required = true),
    })
    @Idempotent
    public Object clearCheckInAnchor(@RequestShId Integer shId, @RequestParam Integer activityId) {
        meetingSeatService.clearCheckInAnchor(shId, activityId);
        return ResponseUtil.ok();
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取排座统计信息", parameters = {
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "shId", description = "协会ID", required = true)
    })
    public Object getSeatStatistics(@RequestParam Integer activityId, @RequestShId Integer shId) {
        Map<String, Object> statistics = meetingSeatService.getSeatStatistics(activityId, shId);
        return ResponseUtil.ok(statistics);
    }

    @GetMapping("/exportToExcel")
    @Operation(summary = "导出会议排座excel", parameters = {
            @Parameter(name = "activityId", description = "活动ID", required = true),
            @Parameter(name = "shId", description = "协会ID", required = true)
    })
    public Object exportToExcel(@RequestParam Integer activityId, @RequestShId Integer shId) {
        return ResponseUtil.ok(meetingSeatService.export(activityId, shId));
    }
}
