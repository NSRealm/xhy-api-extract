package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ProductLibAuditDto;
import com.shy.db.dto.ProductLibOpDto;
import com.shy.db.dto.ProductLibSaveDto;
import com.shy.db.dto.ProductLibSearchDto;
import com.shy.db.service.ProductLibService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 产品库管理端：列表（含状态筛选）、审核、上下线、置顶、删除都在这里，
 * 不单独设「入库审核」页面。
 */
@RestController
@RequestMapping("/admin/productLib")
@Tag(name = "产品库api")
public class AdminProductLibController {

    @Autowired
    private ProductLibService productLibService;

    @Operation(summary = "产品库列表")
    @PostMapping("list")
    public Object list(@RequestBody ProductLibSearchDto searchDto, @RequestShId Integer shId) {
        searchDto.setShId(shId);
        return ResponseUtil.ok(productLibService.getPage(shId, searchDto));
    }

    @Operation(summary = "产品详情")
    @GetMapping("detail")
    public Object detail(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(productLibService.getDetail(shId, id));
    }

    @Operation(summary = "秘书处新增产品（免审）")
    @PostMapping("create")
    public Object create(@RequestUser Long userId, @RequestBody ProductLibSaveDto saveDto,
                         @RequestShId Integer shId) {
        saveDto.setShId(shId);
        return ResponseUtil.ok(productLibService.create(shId, userId, saveDto));
    }

    @Operation(summary = "编辑产品")
    @PostMapping("update")
    public Object update(@RequestUser Long userId, @RequestBody ProductLibSaveDto saveDto,
                         @RequestShId Integer shId) {
        saveDto.setShId(shId);
        productLibService.update(shId, userId, saveDto);
        return ResponseUtil.ok();
    }

    @Operation(summary = "审核：通过需填产品编号，驳回需填原因")
    @PostMapping("audit")
    public Object audit(@RequestUser Long userId, @RequestBody ProductLibAuditDto auditDto,
                        @RequestShId Integer shId) {
        auditDto.setShId(shId);
        productLibService.audit(shId, userId, auditDto.getId(), auditDto.getAuditStatus(),
                auditDto.getProductNo(), auditDto.getReason());
        return ResponseUtil.ok();
    }

    @Operation(summary = "上下线")
    @PostMapping("online")
    public Object online(@RequestBody ProductLibOpDto opDto, @RequestShId Integer shId) {
        opDto.setShId(shId);
        productLibService.online(shId, opDto.getId(), opDto.getOnline());
        return ResponseUtil.ok();
    }

    @Operation(summary = "置顶")
    @PostMapping("onTop")
    public Object onTop(@RequestBody ProductLibOpDto opDto, @RequestShId Integer shId) {
        opDto.setShId(shId);
        productLibService.onTop(shId, opDto.getId(), opDto.getOnTop());
        return ResponseUtil.ok();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Object delete(@RequestBody ProductLibOpDto opDto, @RequestShId Integer shId) {
        opDto.setShId(shId);
        productLibService.delete(shId, opDto.getId());
        return ResponseUtil.ok();
    }
}
