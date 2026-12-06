package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpAdSpace;
import com.shy.common.util.Valid;
import com.shy.db.service.AdSpaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/17
 */
@RestController
@RequestMapping("/admin/adSpace")
public class AdminAdSpaceController {

    @Autowired
    private AdSpaceService adSpaceService;

    @GetMapping("list")
    public Object list(@RequestShId Integer shId) {
        List<ZpAdSpace> list = adSpaceService.getList(shId, null);
        return ResponseUtil.ok(list);
    }

    @PostMapping("create")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpAdSpace adSpace) {
        adSpaceService.create(adSpace);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpAdSpace adSpace) {
        adSpaceService.update(adSpace);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    public Object detail(@RequestParam Integer id, @RequestShId Integer shId) {
        ZpAdSpace detail = adSpaceService.getDetail(id, shId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("move")
    public Object move(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        adSpaceService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }
}
