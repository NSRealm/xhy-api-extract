package com.shy.third.fddprint.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.third.fddprint.service.PrintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/admin/fddPrint")
@Tag(name = "打印机接口")
public class FddPrintController {
    @Autowired
    private PrintService printService;

    @GetMapping("/getCaptcha")
    @Operation(summary = "获取验证码")
    public Object getCaptcha(@RequestParam Integer shId) {
        String captcha = printService.getCaptcha(shId);
        return ResponseUtil.ok(captcha);
    }

    @PostMapping("/bindPrinter")
    @Operation(summary = "绑定打印机")
    public Object bindPrinter(@RequestParam Integer shId, @RequestParam String captcha) {
        printService.bindPrinter(shId, captcha);
        return ResponseUtil.ok();
    }

    @GetMapping("/getHasBind")
    @Operation(summary = "获取是否绑定")
    public Object getHasBind(@RequestParam Integer shId) {
        Boolean hasBind = printService.hasBind(shId);
        return ResponseUtil.ok(hasBind);
    }

    @PostMapping("/printImage")
    @Operation(summary = "打印图片")
    public Object printImage(@RequestParam Integer shId, @RequestParam String imagePath) throws IOException {
        printService.printImage(shId, imagePath);
        return ResponseUtil.ok();
    }
}
