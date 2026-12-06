package com.shy.wx.controller;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.TokenUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ExpertExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
@RestController
@RequestMapping("${minaCp.name}/wx/expertExtract")
public class WxExpertExtractController {

    @Autowired
    private ExpertExtractService expertExtractService;
    @Resource
    private TokenUtils tokenUtils;

    @PostMapping("updateStatus")
    public Object updateStatus(@RequestParam Integer extractId, @RequestParam Integer status, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        expertExtractService.updateStatus(extractId, principal.getUserId(), status);
        return ResponseUtil.ok();
    }

    @GetMapping("getDetail")
    public Object getDetail(@RequestParam Integer extractId, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        return ResponseUtil.ok(expertExtractService.findById(extractId, principal.getUserId()));
    }

}
