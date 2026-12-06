package com.shy.pcWeb.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyProduct;
import com.shy.db.service.ArticleInteractiveService;
import com.shy.db.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 官网产品 controller
 * @author ：ZhaoYuhao
 * @date   ：2025/3/27 16:02
 */
@RestController
@RequestMapping("/pcWeb/product")
@Tag(name = "官网产品api")
public class PcProductController {

    @Resource
    private ProductService productService;

    @Resource
    private ArticleInteractiveService interactiveService;

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="产品列表")
    @GetMapping("/showlist")
    public Object showlist(@RequestParam Integer shId,
                             @RequestParam(required = false) String productName,
                             @RequestParam(required = false) Integer tagId,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {

        PageHelper.startPage(page, size);
        List<XhyProduct> list = productService.showList(shId, productName, tagId);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="产品详情")
    @GetMapping("/detail")
    public ApiResult<XhyProduct> detail(@RequestParam @Parameter(description = "产品id") Long id, @RequestUser(value = false) Long userId) {
        XhyProduct detail = productService.getPublicDetail(id);
        if(detail != null) {
            //增加浏览量
            interactiveService.addOrUpdateInteractive(detail.getShId(), detail.getId(), userId, 10);
        }
        return ApiResult.ok(detail);
    }

}
