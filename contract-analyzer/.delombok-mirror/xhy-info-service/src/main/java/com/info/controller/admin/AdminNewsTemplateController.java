package com.info.controller.admin;

import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.service.NewsTemplateService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/22
 */
@RestController
@RequestMapping("/admin/${application.prefix}/newsTemplate")
@Tag(name= "新闻模板api")
public class AdminNewsTemplateController {
    @Autowired
    private NewsTemplateService newsTemplateService;

    @GetMapping("/list")
    @Operation(summary = "模板列表",parameters = {
            @Parameter(name = "type", description = "新闻类型 1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告"),
            @Parameter(name = "isCustom", description = "传1是自定义模板")
    })
    public Object list(@RequestShId Integer shId, Integer type, Integer useType, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer isCustom) {
        return ResponseUtil.ok(newsTemplateService.findByShIdAndType(shId, type, useType, isCustom, page, size));
    }

    @PostMapping("create")
    @Operation(summary = "创建自定义模板",parameters = {
            @Parameter(name = "type", description = "新闻类型 1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告"),
            @Parameter(name = "template", description = "模板内容")
    })
    public Object create(@RequestShId Integer shId, XhyNewsTemplateBo zpNewsTemplate) {
        // 租户取登录态，覆盖请求体里的 shId
        zpNewsTemplate.setShId(shId);
        newsTemplateService.insert(zpNewsTemplate);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改模板",parameters = {
            @Parameter(name = "type", description = "新闻类型 1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告"),
    })
    public Object update(@RequestShId Integer shId, XhyNewsTemplateBo zpNewsTemplate) {
        // 租户取登录态，覆盖请求体里的 shId
        zpNewsTemplate.setShId(shId);
        newsTemplateService.update(zpNewsTemplate);
        return ResponseUtil.ok();
    }

    @PostMapping("delete/{id}")
    @Operation(summary = "删除模板，只能删除自定义模板")
    public Object delete(@RequestShId Integer shId, @PathVariable Integer id) {
        newsTemplateService.logicDelete(shId, id);
        return ResponseUtil.ok();
    }

}
