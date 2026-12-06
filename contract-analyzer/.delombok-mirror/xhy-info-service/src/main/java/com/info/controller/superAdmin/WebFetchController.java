package com.info.controller.superAdmin;


import com.info.service.WebFetchService;
import com.shy.common.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("superAdmin/${application.prefix}/webFetch")
@RestController
public class WebFetchController {
    @Autowired
    private WebFetchService webFetchService;

    @Value("${xhy.simple.pwd}")
    private String pwd;

    @GetMapping("list")
    public Object getList(@RequestParam Integer page, @RequestParam Integer size, Integer shId, String pwd) {
        if (!this.pwd.equals(pwd)) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(webFetchService.getPage(shId, page, size));
    }

    @GetMapping("getCurNumById")
    public Object getCurNumById(Integer[] ids, String pwd) {
        if (!this.pwd.equals(pwd)) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(webFetchService.getCurNum(ids));
    }

    @GetMapping("stopWebFetch")
    public Object stopWebFetch(Integer id, String pwd) {
        if (!this.pwd.equals(pwd)) {
            return ResponseUtil.ok(1);
        }
        return ResponseUtil.ok(webFetchService.stopWebFetch(id));
    }
}
