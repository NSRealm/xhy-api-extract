package com.shy.admin.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.annotation.RequestShId;
import com.shy.db.vo.PrizeItemVo;
import com.shy.db.vo.PrizeResultVo;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityPrize;
import com.shy.db.entity.TkActivityPrizeUser;
import com.shy.db.service.ActivityPrizeService;
import com.shy.db.service.ActivityPrizeUserService;
import com.shy.db.service.ActivityUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/prize_user")
@Tag(name = "活动抽奖api")
public class AdminActivityPrizeUserController {

    @Resource
    private ActivityPrizeUserService activityPrizeUserService;
    @Autowired
    private ActivityPrizeService activityPrizeService;
    @Autowired
    private ActivityUserService signUpUserService;
    @Autowired
    private RedisUtil redisUtil;

    @GetMapping("/list")
    @Operation(summary = "某个奖项的中奖名单")
    public Object getPrizeList(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Integer prizeId) {
        List<TkActivityPrizeUser> list = activityPrizeUserService.getList(shId, activityId, prizeId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/all_list")
    @Operation(summary = "所有奖项的中奖名单")
    public Object getPrizeListAll(@RequestShId Integer shId, @RequestParam Integer activityId) {
        List<TkActivityPrizeUser> list = activityPrizeUserService.getListAll(shId, activityId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/delete")
    @Operation(summary = "删除中奖记录")
    public Object deletePrize(@RequestParam Integer id, @RequestShId Integer shId) {
        int num = activityPrizeUserService.deleteLogic(id, shId);
        return ResponseUtil.ok(num);
    }

    /**
     * 批量抽取
     */
    @GetMapping("/getPrizeUserByCheckListV2")
    @Operation(summary = "批量抽奖")
    public Object getPrizeUserBatchList(@Validated TkActivityPrizeUser prizeUser, @RequestParam Integer reserveNum, String agendaNum, @RequestShId Integer shId) {
        prizeUser.setShId(shId);
        List<TkActivityPrizeUser> list;
        // 只有真正拿到锁的请求才允许释放，避免抢锁失败时误删其他请求的锁。
        boolean locked = false;
        try {
            if (redisUtil.tryLock(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId(), 60000)) {
                locked = true;
                list = activityPrizeUserService.getPrizeUserListBatch(prizeUser, reserveNum, agendaNum);
            } else {
                return ResponseUtil.fail(456, "系统处理中！");
            }
        }finally {
            if (locked) {
                redisUtil.del(Constants.ACTIVITY_PRIZE_LOCK + prizeUser.getPrizeId());
            }
        }
        return ResponseUtil.ok(list);
    }


    @GetMapping("/result")
    @Operation(summary = "中奖结果统计")
    public Object result(@RequestParam Integer activityId, @RequestShId Integer shId) {
        List<TkActivityPrize> prizes = activityPrizeService.getList(shId, activityId);

        List<Map<String, Object>> memMapList = activityPrizeUserService.findPrizeUserNum(true, activityId, shId);
        List<Map<String, Object>> actualNumMapList = activityPrizeUserService.findPrizeUserNum(false, activityId, shId);
        Map<Integer, Map<String, Object>> memMap = memMapList.stream().collect(Collectors.toMap(e -> (Integer) e.get("prizeId"), e -> e));
        Map<Integer, Map<String, Object>> actualNumMap = actualNumMapList.stream().collect(Collectors.toMap(e -> (Integer) e.get("prizeId"), e -> e));

        ArrayList<PrizeResultVo> results = Lists.newArrayList();
        for (TkActivityPrize prize : prizes) {
            Map<String, Object> map = memMap.getOrDefault(prize.getId(), Maps.newHashMap());
            Map<String, Object> actualMap = actualNumMap.getOrDefault(prize.getId(), Maps.newHashMap());

            PrizeResultVo resultVo = new PrizeResultVo();
            BeanUtils.copyProperties(prize, resultVo);
            resultVo.setSettingNum(prize.getPrizeCount());
            resultVo.setMemberNum(Math.toIntExact((Long) map.getOrDefault("num", 0L)));
            resultVo.setActualNum(Math.toIntExact((Long) actualMap.getOrDefault("num", 0L)));
            resultVo.setNonMemNum(resultVo.getActualNum() - resultVo.getMemberNum());

            results.add(resultVo);
        }

        Integer checkedMemNum = signUpUserService.findCheckedUserNum(true, activityId, shId);
        Integer totalCheckNum = signUpUserService.findCheckedUserNum(false, activityId, shId);

        Integer winningMemNum = results.stream().map(PrizeResultVo::getMemberNum).reduce(0, Integer::sum);
        Integer winningNonMemNum = results.stream().map(PrizeResultVo::getNonMemNum).reduce(0, Integer::sum);

        Integer prizeCount = results.stream().map(PrizeResultVo::getSettingNum).reduce(0, Integer::sum);
        int winningNum = winningMemNum + winningNonMemNum;

        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("list", results);
        vo.put("checkedMemNum", checkedMemNum);
        vo.put("checkedNonMemNum", totalCheckNum - checkedMemNum);
        vo.put("winningMemNum", winningMemNum);
        vo.put("winningNonMemNum", winningNonMemNum);
        vo.put("prizeCount", prizeCount);
        vo.put("winningNum", winningNum);

        return ResponseUtil.ok(vo);
    }

    @GetMapping("resultList")
    @Operation(summary = "中奖人员")
    public Object resultList(@RequestShId Integer shId, @RequestParam Integer activityId, String prizeLevel, @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "6") Integer size) {
        HashMap<Object, Object> vo = Maps.newHashMap();
        PageHelper.startPage(page, size);
        List<PrizeItemVo> pUserList = activityPrizeUserService.findPrizeUseList(activityId, prizeLevel, shId);
        vo.put("total", PageInfo.of(pUserList).getTotal());
        vo.put("list", pUserList);
        return ResponseUtil.ok(vo);
    }

    @GetMapping("exportResult")
    @Operation(summary = "中奖人员导出")
    public Object exportResult(@RequestShId Integer shId, @RequestParam Integer activityId, String prizeLevel) {
        String excel = activityPrizeUserService.exportResult(activityId, prizeLevel, shId);
        return ResponseUtil.ok(excel);
    }
}
