package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.UserApplyConfigService;
import com.shy.db.service.UserApplyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/17
 */
@RestController
@RequestMapping("minaAdmin/applyAnswer")
@Tag(name= "入会问卷api")
public class MinaApplyAnswerController {

    @Autowired
    private UserApplyService userApplyService;

    @GetMapping("/getAnswerDetail")
    @Operation(summary="获取个人的答案详情")
    public Object getAnswerListByOpenId(@RequestParam Long applyId) {
        return ResponseUtil.ok();
    }
}
