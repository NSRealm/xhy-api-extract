package com.shy.superAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpOpenAccount;
import com.shy.db.service.OpenAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote : 第三方平台管理
 * @since : 2020/9/10
 */
@RestController
@RequestMapping("/superAdmin/third")
@Tag(name= "第三方平台管理")
public class SuperThirdOpenController {

    @Autowired
    private OpenAccountService openAccountService;

    @PostMapping("create")
    @Operation(summary = "创建第三方平台")
    public Object create(@RequestBody @Validated ZpOpenAccount openAccount) {
        openAccountService.insert(openAccount);
        return ResponseUtil.ok(openAccount);
    }

    @PostMapping("update")
    @Operation(summary = "编辑第三方平台")
    public Object update(@RequestBody @Validated ZpOpenAccount openAccount) {
        openAccountService.update(openAccount);
        return ResponseUtil.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "第三方平台列表")
    public Object list() {
        List<ZpOpenAccount> list = openAccountService.getList();
        return ResponseUtil.ok(list);
    }

    @PostMapping("delete/{id}")
    @Operation(summary = "删除第三方平台")
    public Object delete(@PathVariable Integer id) {
        openAccountService.delete(id);
        return ResponseUtil.ok();
    }

}
