package com.shy.wx.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpPeriodical;
import com.shy.db.service.PeriodicalService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("${minaCp.name}/wx/periodical")
public class WxPeriodicalController {

    @Resource
    private PeriodicalService periodicalService;

    @GetMapping("/list")
    public Object getList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "20") Integer limit, @RequestUser(false) Long userId, Integer tagId, String keyword) {
        Map<String, Object> map = periodicalService.getWxPeriodicalList(shId, page, limit, userId, tagId, keyword);
        return ResponseUtil.ok(map);
    }


    @GetMapping("/detail")
    public Object getDetailById(@RequestParam Long id, @RequestParam Integer shId,@RequestUser(false) Long userId) {
        ZpPeriodical record = periodicalService.getPeriodicalDetailById(shId, id, userId);
        return ResponseUtil.ok(record);
    }

    @GetMapping("getPeriodicalTypeList")
    public Object getPeriodicalTypeList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "0") Integer size) {
        PageHelper.startPage(page, size);
        List<XhyClassification> tagList = periodicalService.getPeriodicalTypeList(shId);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", tagList);
        map.put("total", (int) PageInfo.of(tagList).getTotal());
        return ResponseUtil.ok(map);
    }
}
