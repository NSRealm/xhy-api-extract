package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpCompanyShow;
import com.shy.db.service.CompanyShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/19
 */
@RestController
@RequestMapping("/admin/companyShow")
@Tag(name = "企业展示管理")
public class AdminCompanyShowController {

    @Autowired
    private CompanyShowService companyShowService;

    @GetMapping("list")
    @Operation(summary = "企业展示列表")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                       String keyword, Integer status, @RequestParam(defaultValue = "1") Integer type, Integer serviceTypeId, Integer classificationId) {
        Map<String, Object> list = companyShowService.getList(shId, keyword, status, page, size, type, serviceTypeId, classificationId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("detail")
    @Operation(summary = "企业展示详情")
    public Object list(@RequestParam Integer id, @RequestShId Integer shId) {
        ZpCompanyShow companyShow = companyShowService.getDetail(id, shId);
        return ResponseUtil.ok(companyShow);
    }

    @PostMapping("create")
    @Operation(summary = "创建企业展示")
    public Object create(@RequestBody @Validated ZpCompanyShow companyShow) {
        companyShow.setPublishStatus(true);
        companyShow.setAuditStatus((byte) 1);
        companyShowService.insert(companyShow);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "更新企业展示")
    public Object update(@RequestBody @Validated ZpCompanyShow companyShow) {
        companyShowService.update(companyShow);
        return ResponseUtil.ok();
    }

    @PostMapping("audit")
    @Operation(summary = "审核企业展示")
    public Object audit(@RequestParam Integer id, @RequestParam(defaultValue = "1") Integer auditStatus,
                        @RequestShId Integer shId) {
        companyShowService.audit(id, auditStatus, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("online")
    @Operation(summary = "上下线企业展示")
    public Object online(@RequestParam Integer id, @RequestParam(defaultValue = "1") Boolean publishStatus,
                         @RequestShId Integer shId) {
        companyShowService.online(id, publishStatus, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除企业展示")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        companyShowService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "移动企业展示")
    public Object move(@RequestParam Integer id, @RequestParam(defaultValue = "1") Integer sortOrder,
                       @RequestShId Integer shId) {
        companyShowService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

}
