package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityPrize;
import com.shy.common.util.Valid;
import com.shy.db.service.ActivityPrizeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/admin/activity_prize")
public class AdminActivityPrizeController {

    @Resource
    private ActivityPrizeService activityPrizeService;

    @GetMapping("/list")
    public Object getPrizeList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<TkActivityPrize> list = activityPrizeService.getList(shId, activityId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/add")
    public Object addPrize(@Validated(Valid.Create.class) TkActivityPrize prize, @RequestShId Integer shId) {
        prize.setShId(shId);
        activityPrizeService.add(prize);
        return ResponseUtil.ok();
    }


    @PostMapping("/update")
    public Object updatePrize(@Validated(Valid.Update.class) TkActivityPrize prize, @RequestShId Integer shId) {
        // 更新不能影响排序
        prize.setSortOrder(null);
        prize.setShId(shId);
        activityPrizeService.update(prize);

        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    public Object deletePrize(@RequestParam Integer id, @RequestShId Integer shId) {
        activityPrizeService.deleteLogic(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    public Object move(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        activityPrizeService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }


}
