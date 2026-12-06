package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyHomeIcon;
import com.shy.db.service.HomeIconService;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping("minaAdmin/homeIcon")
public class MinaHomeIconControlller {

    private final Log logger = LogFactory.getLog(MinaHomeIconControlller.class);

    @Resource
    private HomeIconService homeIconService;

    @GetMapping("/list")
    public Object getList(Integer shId, @RequestParam(defaultValue = "1") Integer location,
                           @RequestParam(required = false) Long subjectId) {
        if (shId == null) {
            return ResponseUtil.badArgument();
        }

        List<XhyHomeIcon> list = homeIconService.getList(shId, location, subjectId);
        return ResponseUtil.ok(list);
    }


    @PostMapping("/submit")
    public Object submit(@RequestBody List<XhyHomeIcon> record) {
        if (record == null || record.isEmpty()) {
            logger.info("==============>首页icon的submit接口接受数据为空");
            return ResponseUtil.ok();
        }

        homeIconService.submit(record);
        return ResponseUtil.ok();
    }


    @PostMapping("move")
    public Object move(@RequestParam Integer id, @RequestParam(defaultValue = "1") Integer upDown) {
        homeIconService.move(id, upDown);
        return ResponseUtil.ok();
    }
}
