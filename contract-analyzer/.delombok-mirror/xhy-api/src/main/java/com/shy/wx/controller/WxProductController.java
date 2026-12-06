package com.shy.wx.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyProduct;
import com.shy.common.util.Valid;
import com.shy.db.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/7
 */
@RestController
@RequestMapping("${minaCp.name}/product")
@Tag(name= "产品小程序api")
public class WxProductController {

    @Resource
    private ProductService productService;

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="产品列表")
    @GetMapping("showlist")
    public Object showlist(@RequestParam Integer shId, String keyword, String productName, Integer tagId,
                           @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {

        // 兼容2026-03-17之前的小程序版本：老版本使用productName参数仅搜索产品名称，新版本使用keyword参数同时搜索产品名称和单位名称
        String searchKey = CommonUtil.isNotBlank(keyword) ? keyword : productName;
        PageHelper.startPage(page, size);
        List<XhyProduct> list = productService.showList(shId, searchKey, tagId);

        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="我的产品列表")
    @GetMapping("mylist")
    public Object mylist(@RequestParam Integer shId, @RequestUser Long myUserId, Long myMemberId, String productName,
                         @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {

        return ResponseUtil.ok(productService.getMyList(shId, myUserId, myMemberId, productName, page, size));
    }

    @Operation(summary = "创建产品")
    @PostMapping("create")
    @Idempotent
    public Object create(@RequestUser Long myUserId, Long myMemberId, @RequestBody @Validated(Valid.Create.class) XhyProduct product) {
        productService.checkProductWriteAuthority();
        productService.create(myUserId, myMemberId, product);
        return ResponseUtil.ok(product.getId());
    }

    @Operation(summary="编辑产品")
    @PostMapping("update")
    public Object update(@RequestUser Long myUserId, @RequestBody @Validated(Valid.Update.class) XhyProduct product) {
        productService.memberUpdate(product);
        return ResponseUtil.ok();
    }

    @Operation(summary="删除产品")
    @PostMapping("delete")
    public Object delete(@RequestParam Long id) {
        productService.delete(id);
        return ResponseUtil.ok();
    }

    @Operation(summary="产品详情")
    @GetMapping("detail")
    public Object detail(@RequestUser(false) Long myUserId, Long myMemberId, @RequestParam Long id) {
        return ResponseUtil.ok(productService.getWxDetail(id, myUserId, myMemberId));
    }

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="获取单位下的产品")
    @GetMapping("getCompanyProducts")
    public Object getCompanyProducts(@RequestParam Integer shId, @RequestParam Long companyId) {
        List<XhyProduct> list = productService.getByCompanyId(shId, companyId);
        return ResponseUtil.ok(list);
    }
}
