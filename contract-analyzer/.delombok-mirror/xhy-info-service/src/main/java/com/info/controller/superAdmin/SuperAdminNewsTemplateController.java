package com.info.controller.superAdmin;

import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.service.NewsTemplateService;
import com.shy.common.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/10
 */
@RestController
@RequestMapping("superAdmin/${application.prefix}/newsTemplate")
public class SuperAdminNewsTemplateController {

    @Autowired
    private NewsTemplateService newsTemplateService;

    @PostMapping("create")
    public Object create(XhyNewsTemplateBo zpNewsTemplate) {
        newsTemplateService.insert(zpNewsTemplate);
        return ResponseUtil.ok();
    }

    @GetMapping("/list")
    public Object list(Integer shId, Integer type, Integer useType, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer isCustom) {
        return ResponseUtil.ok(newsTemplateService.findByShIdAndType(shId, type, useType, isCustom, page, size));
    }

    @PostMapping("update")
    public Object update(XhyNewsTemplateBo zpNewsTemplate) {
        newsTemplateService.update(zpNewsTemplate);
        return ResponseUtil.ok();
    }

    @PostMapping("delete/{id}")
    public Object delete(@PathVariable Integer id) {
        newsTemplateService.logicDelete(id);
        return ResponseUtil.ok();
    }

    @GetMapping("detail/{id}")
    public Object getDetail(@PathVariable Integer id) {
        return ResponseUtil.ok(newsTemplateService.findById(id));
    }
}
