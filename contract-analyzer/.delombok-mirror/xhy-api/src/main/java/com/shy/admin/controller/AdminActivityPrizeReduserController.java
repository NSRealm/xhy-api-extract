package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityPrizeReduser;
import com.shy.db.service.ActivityPrizeReduserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/activity_prize_red")
public class AdminActivityPrizeReduserController {

    @Resource
    private ActivityPrizeReduserService activityPrizeReduserService;

    @GetMapping("/list")
    public Object getPrizeRedList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<TkActivityPrizeReduser> list = activityPrizeReduserService.getList(shId, activityId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/add")
    public Object addPrize(@Validated TkActivityPrizeReduser prize, @RequestShId Integer shId) {
        prize.setShId(shId);
        activityPrizeReduserService.add(prize);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    public Object deletePrizeRed(@RequestParam Integer id, @RequestShId Integer shId) {
        activityPrizeReduserService.deleteLogic(id, shId);
        return ResponseUtil.ok();
    }


}
