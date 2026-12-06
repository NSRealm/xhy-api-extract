package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpMemberUserRelation;
import com.shy.db.entity.ZpRelation;
import com.shy.db.service.MemberRelationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author lxl
 * @date 2022/4/13
 * @desc
 */
@RestController
@RequestMapping("admin/relation")
@Tag(name= "会员关系管理")
public class AdminMemberRelationController {

    @Autowired
    private MemberRelationService memberRelationService;

    @GetMapping("list")
    @Operation(summary="关系列表")
    public Object list(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> relationList = memberRelationService.getRelationList(shId, page, size);
        return ResponseUtil.ok(relationList);
    }

    @PostMapping("create")
    @Operation(summary="创建关系")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpRelation relation) {
        if (StringUtils.isBlank(relation.getR1()) && StringUtils.isBlank(relation.getR2())) {
            return ResponseUtil.fail(456, "双向关系名称不能全为空！");
        }
        memberRelationService.insertRelation(relation);
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary="编辑关系")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpRelation relation) {
        if (StringUtils.isBlank(relation.getR1()) && StringUtils.isBlank(relation.getR2())) {
            return ResponseUtil.fail(456, "双向关系名称不能全为空！");
        }
        // 请求体已由 TenantBodyShIdAdvice 覆盖为登录租户
        memberRelationService.updateRelation(relation);
        return ResponseUtil.ok();
    }

    @GetMapping("user/relations")
    @Operation(summary="已绑定的会员关系列表")
    public Object userRelations(@RequestShId Integer shId, String keyword, @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> userRelations = memberRelationService.getUserRelations(shId, keyword, page, size);
        return ResponseUtil.ok(userRelations);
    }

    @PostMapping("user/create")
    @Operation(summary="绑定会员关系")
    public Object createUserRelation(@RequestBody ZpMemberUserRelation relation) {
        memberRelationService.createUserRelation(relation);
        return ResponseUtil.ok();
    }

    @PostMapping("user/delete")
    @Operation(summary="删除绑定关系")
    public Object deleteUserRelation(@RequestShId Integer shId, @RequestParam Long id) {
        memberRelationService.deleteUserRelation(id, shId);
        return ResponseUtil.ok();
    }
}
