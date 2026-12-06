package com.shy.admin.controller;


import com.shy.common.enums.Constants;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpPeriodical;
import com.shy.db.service.PeriodicalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;


/**
 * @author PC
 */
@RestController
@RequestMapping("/admin/periodical")
@Tag(name = "会刊管理")
public class AdminPeriodicalController {

    @Resource
    private PeriodicalService periodicalService;
    @Autowired
    private RedisUtil redisUtil;

    @GetMapping("/getList")
    @Operation(summary = "会刊列表")
    public Object getList(@RequestShId Integer shId, Boolean publishStatus, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, Integer tagId, String title) {
        Map<String, Object> map = periodicalService.getAdminPeriodicalList(shId, publishStatus, page, limit, tagId, title);
        return ResponseUtil.ok(map);
    }

    @PostMapping("toImg")
    @Operation(summary = "生成会刊图片")
    public Object toImg(@RequestShId Integer shId, @RequestParam Long id) {
        if (!redisUtil.tryLock(Constants.PERIODICAL_IMG + shId, 120 * 60 * 1000)) {
            return ResponseUtil.fail(456, "后台处理中，请耐心等待！");
        }
        periodicalService.toImg(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("/addPeriodical")
    @Operation(summary = "添加会刊")
    public Object addPeriodical(ZpPeriodical record, @RequestShId Integer shId) {
        // 管理端创建会刊时租户取登录令牌，忽略表单传入值
        record.setShId(shId);
        record.setConsoleFlag(1);
        Integer result = periodicalService.addRecord(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updatePeriodical")
    @Operation(summary = "编辑会刊")
    public Object updatePeriodical(ZpPeriodical record, @RequestShId Integer shId) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }

        record.setConsoleFlag(1);
        Integer result = periodicalService.updateRecord(record, shId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getDetail")
    @Operation(summary = "会刊详情")
    public Object getDetail(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(periodicalService.getPeriodicalDetailById(shId, id, -1L));
    }

    @PostMapping("/deletePeriodical")
    @Operation(summary = "删除会刊")
    public Object deletePeriodical(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(periodicalService.deleteRecord(id, shId));
    }

}
