package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpTencentMeeting;
import com.shy.db.service.TencentMeetingService;
import com.shy.db.vo.PageRespVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @date 2022/4/25
 * @desc
 */
@RestController
@RequestMapping("admin/tencentMeeting")
@Tag(name = "腾讯会议管理")
public class AdminTencentMeetingController {

    @Autowired
    private TencentMeetingService tencentMeetingService;

    @GetMapping("list")
    @Operation(summary = "获取腾讯会议列表", parameters = {
            @Parameter(name = "type", description = "1 培训课程会议 2活动会议"),
            @Parameter(name = "subjectId", description = "1 courseId 2 activityId"),
    })
    public Object list(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer type, Boolean publishStatus,
                       Long sectionId, @RequestParam Integer page, @RequestParam Integer size) {
        PageRespVo<ZpTencentMeeting> map = tencentMeetingService.getList(shId, subjectId, type, publishStatus, sectionId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("bindingSection")
    @Operation(summary="腾讯会议批量绑定章节")
    public Object bindingSection(@RequestParam List<Long> classRoomIds, @RequestParam Long sectionId, @RequestShId Integer shId) {
        tencentMeetingService.bindingSection(classRoomIds, sectionId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary = "创建腾讯会议")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpTencentMeeting meeting, @RequestShId Integer shId) {
        meeting.setShId(shId);
        tencentMeetingService.create(meeting);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "编辑腾讯会议")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpTencentMeeting meeting, @RequestShId Integer shId) {
        meeting.setShId(shId);
        tencentMeetingService.update(meeting, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    @Operation(summary = "腾讯会议详情")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        ZpTencentMeeting detail = tencentMeetingService.getDetail(id, shId);
        return ResponseUtil.ok(detail);
    }
}
