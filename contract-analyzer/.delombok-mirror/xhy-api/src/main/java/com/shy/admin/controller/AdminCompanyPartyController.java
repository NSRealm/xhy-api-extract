package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyCompanyParty;
import com.shy.db.service.CompanyPartyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Tag(name= "党支部api")
@RequestMapping("/admin/companyParty")
public class AdminCompanyPartyController {

    @Autowired
    private CompanyPartyService companyPartyService;

    @GetMapping("list")
    @Operation(summary = "党支部列表")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                       String companyName) {
        Map<String, Object> list = companyPartyService.getList(shId, companyName, page, size);
        return ResponseUtil.ok(list);
    }

    @PostMapping("create")
    @Operation(summary = "党支部创建")
    public Object create(@RequestBody @Validated XhyCompanyParty companyParty) {
        companyPartyService.add(companyParty);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "党支部更新")
    public Object update(@RequestBody @Validated XhyCompanyParty companyParty) {
        companyPartyService.update(companyParty);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "党支部删除")
    public Object delete(@RequestParam Long id, @RequestShId Integer shId) {
        companyPartyService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "查看某单位下的党员信息")
    @GetMapping("findPartyUsers")
    public Object findPartyUsers(@RequestShId Integer shId, @RequestParam Long companyId) {
        return ResponseUtil.ok(companyPartyService.findPartyUsers(shId, companyId));
    }

}
