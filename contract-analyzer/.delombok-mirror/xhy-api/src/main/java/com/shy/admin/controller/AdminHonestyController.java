package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.HonestyUserScoreDto;
import com.shy.db.entity.ZpHonestyAssessIndicator;
import com.shy.db.service.HonestyAssessService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/17
 */
@RestController
@RequestMapping("/admin/honesty")
@Tag(name= "会员诚信api")
public class AdminHonestyController {

    @Autowired
    private HonestyAssessService honestyAssessService;
    @Autowired
    private RedisUtil redisUtil;

    @GetMapping("initIndicators")
    @Operation(summary="初始化模板指标")
    public Object initIndicators(@RequestShId Integer shId) {
        if (redisUtil.tryLock("INIT_INDICATORS:" + shId, 300 * 1000)) {
            honestyAssessService.initIndicators(shId);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("assessRecords")
    @Operation(summary="评审记录")
    public Object assessList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(honestyAssessService.getAssessRecords(shId, page, size));
    }

    @GetMapping("assessResults")
    @Operation(summary="评审结果")
    public Object assessResults(@RequestParam Integer recordId, @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size, @RequestShId Integer shId) {
        return ResponseUtil.ok(honestyAssessService.getAssessResults(recordId, page, size, shId));
    }

    @GetMapping("partakeMembers")
    @Operation(summary="参评人员列表")
    public Object partakeMember(@RequestShId Integer shId, Boolean partake, String key,
                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(honestyAssessService.getPartakeMembers(shId, partake, key, page, size));
    }

    @GetMapping("indicators")
    @Operation(summary="评审指标列表")
    public Object indicators(@RequestShId Integer shId, @RequestParam(defaultValue = "3") Integer level, Integer parentId,
                             @RequestParam(defaultValue = "false") Boolean enabled) {
        if (level == 2 && parentId == null) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(honestyAssessService.getIndicators(shId, level, parentId, enabled));
    }

    @PostMapping("userPartake")
    @Operation(summary="加入或退出公约")
    public Object userPartake(@RequestParam Long[] userIds, @RequestShId Integer shId,
                              @RequestParam(defaultValue = "true") Boolean partake) {
        if (userIds.length == 0) {
            return ResponseUtil.badArgument();
        }
        honestyAssessService.userPartake(shId, Arrays.asList(userIds), partake);
        return ResponseUtil.ok();
    }

    @PostMapping("addIndicator")
    @Operation(summary="添加评审指标")
    public Object addIndicator(@RequestBody ZpHonestyAssessIndicator indicator, @RequestShId Integer shId) {
        if (indicator.getParentId() == null) {
            return ResponseUtil.badArgument();
        }
        // 指标实体未实现 TenantShIdBody，这里显式用登录租户覆盖
        indicator.setShId(shId);
        honestyAssessService.addIndicator(indicator, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("assessUsers")
    @Operation(summary="评审会员数据")
    public Object assessUsers(@RequestShId Integer shId, Integer recordId) {
        BigDecimal totalWeight = honestyAssessService.getTotalWeight(shId);
        if (totalWeight.doubleValue() != 100) {
            return ResponseUtil.fail(456, "评审指标权重总和必须为100， 请先前往配置！");
        }
        return ResponseUtil.ok(honestyAssessService.assessUsers(shId, recordId));
    }

    @PostMapping("updateIndicator")
    @Operation(summary="编辑、删除、启停评审指标")
    public Object updateIndicator(@RequestBody ZpHonestyAssessIndicator indicator, @RequestShId Integer shId) {
        if (indicator.getId() == null) {
            return ResponseUtil.badArgument();
        }
        indicator.setUpdateTime(new Date());
        honestyAssessService.updateIndicator(indicator, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("userScore")
    @Operation(summary="评审界面用户得分详情")
    public Object userScore(@RequestParam Long userId, @RequestParam Integer recordId, @RequestShId Integer shId) {
        return ResponseUtil.ok(honestyAssessService.getUserScore(userId, recordId, shId));
    }

    @PostMapping("submitAssess")
    @Operation(summary="提交会员评审")
    public Object submitAssess(@RequestBody HonestyUserScoreDto userScore, @RequestShId Integer shId) {
        // 评分请求体未实现 TenantShIdBody，租户由令牌覆盖
        userScore.setShId(shId);
        honestyAssessService.submitAssess(userScore, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("finishAssess")
    @Operation(summary="结束评审")
    public Object finishAssess(@RequestParam Integer recordId, @RequestShId Integer shId) {
        honestyAssessService.finishAssess(recordId, shId);
        return ResponseUtil.ok();
    }
}
