package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyPeriodicalList;
import com.shy.db.entity.ZpPeriodical;
import com.shy.db.service.PeriodicalListService;
import com.shy.db.service.PeriodicalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 期刊
 * @author PC
 */
@RestController
@RequestMapping("/admin/periodicalList")
@Tag(name= "期刊api")
public class AdminPeriodicalListController {

    @Resource
    private PeriodicalListService periodicalListService;

    @PostMapping("/addOrUpdate")
    @Operation(summary = "添加或修改期刊")
    public Object addOrUpdate(@Validated(Valid.Create.class) @RequestBody XhyPeriodicalList periodicalList,
                              @RequestShId Integer shId) {
        // 期刊配置归属只取登录令牌
        periodicalList.setShId(shId);
        periodicalListService.saveOrUpdate(periodicalList);
        return ResponseUtil.ok();
    }

    @GetMapping("/getDetail")
    @Operation(summary = "期刊详情")
    public Object getDetail(@RequestShId Integer shId) {
        return ResponseUtil.ok(periodicalListService.getDetail(shId));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除期刊")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        periodicalListService.delete(id, shId);
        return ResponseUtil.ok();
    }

}
