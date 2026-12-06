package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpPartyMember;
import com.shy.db.service.ChamberService;
import com.shy.db.service.PartyMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/22
 */
@RestController
@RequestMapping("/admin/partyMember")
@Tag(name = "党组成员api")
public class AdminPartyMemberController {

    @Autowired
    private PartyMemberService partyMemberService;

    @GetMapping("list")
    @Operation(summary = "党组成员列表")
    public Object list(@RequestShId Integer shId) {
        List<ZpPartyMember> list = partyMemberService.getList(shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("detail")
    @Operation(summary = "党组成员详情")
    public Object detail(@RequestParam Integer id, @RequestShId Integer shId) {
        ZpPartyMember detail = partyMemberService.getDetail(id, shId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("create")
    @Operation(summary = "添加党组成员")
    public Object create(@RequestBody ZpPartyMember partyMember) {
        partyMemberService.insert(partyMember);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改党组成员")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpPartyMember member) {
        partyMemberService.update(member);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除党组成员")
    public Object delete(@RequestParam Integer id, @RequestShId Integer shId) {
        partyMemberService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "调整排序")
    public Object move(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        partyMemberService.move(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

}
