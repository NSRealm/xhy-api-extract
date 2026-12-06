package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.DataSpaceService;
import com.shy.db.vo.DataSpaceVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/26
 */
@RestController
@RequestMapping("/admin/dataSpace")
public class AdminDataSpaceController {

    @Autowired
    private DataSpaceService dataSpaceService;

    @GetMapping("data")
    public Object data(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer dateType) {
        DataSpaceVo data = dataSpaceService.getData(shId, dateType);
        return ResponseUtil.ok(data);
    }
}
