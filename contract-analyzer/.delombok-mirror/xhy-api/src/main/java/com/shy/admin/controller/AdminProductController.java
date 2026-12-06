package com.shy.admin.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyProduct;
import com.shy.db.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/7/6
 */
@RestController
@RequestMapping("/admin/product")
@Tag(name= "产品api")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @JsonView(XhyProduct.ListView.class)
    @Operation(summary="产品列表")
    @GetMapping("list")
    public Object list(@RequestShId Integer shId, String companyName, String productName, Integer tagId,
                       Integer audit, Boolean online,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(productService.getPage(shId, companyName, productName, tagId, audit, online, page, size));
    }

    @Operation(summary="创建产品")
    @PostMapping("create")
    public Object create(@RequestBody @Validated(Valid.Create.class) XhyProduct product, @RequestShId Integer shId) {
        //秘书处添加的产品不需要审核，租户取登录令牌
        product.setShId(shId);
        product.setAudit(1);
        productService.insert(product);
        return ResponseUtil.ok(product.getId());
    }

    @Operation(summary="编辑产品")
    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) XhyProduct product, @RequestShId Integer shId) {
        productService.adminUpdate(product, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary="产品详情")
    @GetMapping("detail")
    public Object detail(@RequestParam Long id, @RequestShId Integer shId) {
        return ResponseUtil.ok(productService.getDetail(id, shId));
    }

    @Operation(summary="产品审核")
    @PostMapping("audit")
    public Object audit(@RequestParam Long id, @RequestParam Integer auditStatus, @RequestShId Integer shId) {
        productService.audit(id, auditStatus, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary="产品上下线")
    @PostMapping("online")
    public Object online(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean publishStatus) {
        productService.online(shId, id, publishStatus);
        return ResponseUtil.ok();
    }

    @Operation(summary="产品置顶")
    @PostMapping("onTop")
    public Object onTop(@RequestShId Integer shId, @RequestParam Long id) {
        productService.onTop(shId, id);
        return ResponseUtil.ok();
    }

    @Operation(summary="产品删除")
    @PostMapping("delete")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        productService.delete(id, shId);
        return ResponseUtil.ok();
    }


}
