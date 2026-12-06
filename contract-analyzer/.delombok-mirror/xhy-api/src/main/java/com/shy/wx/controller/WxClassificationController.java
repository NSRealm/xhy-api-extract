package com.shy.wx.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ClassificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/${minaCp.name}/wx/classification/")
@Tag(name = "分支机构分类标签")
public class WxClassificationController {

    @Autowired
    private ClassificationService classificationService;


    @Operation(summary = "获取分支机构分类标签",parameters = {
            @Parameter(name = "shId", description = "商会id"),
            @Parameter(name = "page", description = "分页起始页"),
            @Parameter(name = "type", description = "标签类型 1专家 2分支机构 3相册 4会刊 5文件库 6培训 8行业标签  9文章标签 11 会员编号"),
            @Parameter(name = "size", description = "分页页数，查询全部时置为0")
    })
    @GetMapping("getList")
    public Object getList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size, Integer type) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, type, page, size);
        return ResponseUtil.ok(map);
    }

}
