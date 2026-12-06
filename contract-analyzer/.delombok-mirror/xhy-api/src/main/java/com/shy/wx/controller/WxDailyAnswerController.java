package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.DailyAnswerUserDataVo;
import com.shy.db.entity.ZpExamination;
import com.shy.db.service.DailyAnswerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/${minaCp.name}/wx/dailyAnswer")
@Tag(name = "每日答题api")
public class WxDailyAnswerController {

    @Resource
    private DailyAnswerService dailyAnswerService;

    @GetMapping("detail")
    @Operation(summary="当前登录人每日答题详情")
    public Object detail(@RequestParam Integer shId, @RequestParam Long examinationId, @RequestUser(false) Long userId) {
        DailyAnswerUserDataVo detail = dailyAnswerService.userDetail(shId, examinationId, userId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("description")
    @Operation(summary="答题规则")
    public Object description(@RequestParam Long examinationId) {
        ZpExamination detail = dailyAnswerService.getDetail(examinationId);
        return ResponseUtil.ok(detail.getDescription());
    }

    @GetMapping("userRank")
    @Operation(summary="个人排行")
    public Object userRank(@RequestParam Long examinationId, @RequestParam Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = dailyAnswerService.getUserRank(examinationId, shId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("userAnswerRecord")
    @Operation(summary="个人答题记录")
    public Object userAnswerRecord(@RequestParam Long examinationId, @RequestUser Long userId, @RequestParam Integer shId,
                                   @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = dailyAnswerService.userAnswerRecord(userId, shId, examinationId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("regionRank")
    @Operation(summary="地区排行")
    public Object regionRank(@RequestParam Long examinationId, @RequestParam Integer shId) {
        List<DailyAnswerRegionRankVo> regionRank = dailyAnswerService.regionRank(shId, examinationId, null, new Date(), false);
        return ResponseUtil.ok(regionRank);
    }
}
