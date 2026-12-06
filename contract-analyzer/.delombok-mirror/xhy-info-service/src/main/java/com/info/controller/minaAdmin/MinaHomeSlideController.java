package com.info.controller.minaAdmin;

import com.info.service.HomeSlideService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("minaAdmin/${application.prefix}/home_slide")
public class MinaHomeSlideController {

    private final Log logger = LogFactory.getLog(MinaHomeSlideController.class);

    @Autowired
    private HomeSlideService homeSlideService;


    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer slideType, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = homeSlideService.getMinaAdminList(shId, slideType, page, limit);
        return ResponseUtil.ok(map);
    }

    // 下线
    @PostMapping("/downline")
    public Object downline(@RequestShId Integer shId, Integer id) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }
        homeSlideService.online(shId, id, 0);
        return ResponseUtil.ok("下线成功");
    }


    // 上线
    @PostMapping("/upline")
    public Object upline(@RequestShId Integer shId, Integer id) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        homeSlideService.online(shId, id, 1);
        return ResponseUtil.ok("上线成功");
    }


}
