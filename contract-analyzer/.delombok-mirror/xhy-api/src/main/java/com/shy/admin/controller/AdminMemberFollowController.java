package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.MemberFollowByMemberDto;
import com.shy.db.dto.MemberFollowDto;
import com.shy.db.entity.XhyMemberFollowType;
import com.shy.db.entity.ZpMemberFollowUp;
import com.shy.db.service.MemberFollowService;
import com.shy.db.vo.MemberFollowReqVo;
import com.shy.db.vo.MemberFollowRespVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @author lxl
 * @date 2021/12/30
 * @desc
 */
@RestController
@RequestMapping("/admin/memberFollow")
@Tag(name = "个人/单位跟进管理")
public class AdminMemberFollowController {

    @Autowired
    private MemberFollowService memberFollowService;


    @GetMapping("/list")
    @Operation(summary = "个人/单位跟进列表")
    public ApiResult<MemberFollowRespVo> list(@Validated MemberFollowDto memberFollowDto, @RequestShId Integer shId) {
        memberFollowDto.setShId(shId);
        MemberFollowRespVo resp = memberFollowService.getList(memberFollowDto);
        return ApiResult.ok(resp);
    }

    @GetMapping("/listByMember")
    @Operation(summary = "根据会员获取跟进列表")
    public ApiResult<MemberFollowRespVo> listByMember(@Validated MemberFollowByMemberDto memberFollowDto, @RequestShId Integer shId) {
        memberFollowDto.setShId(shId);
        MemberFollowRespVo resp = memberFollowService.getListByMember(memberFollowDto);
        return ApiResult.ok(resp);
    }

    @GetMapping("/export")
    @Operation(summary = "导出跟进列表")
    public ApiResult<String> export(MemberFollowDto memberFollowDto, @RequestShId Integer shId) {
        memberFollowDto.setShId(shId);
        String result = memberFollowService.export(memberFollowDto);
        return ApiResult.ok(result);
    }

    @PostMapping("/import")
    @Operation(summary = "导入跟进记录")
    public Object importMemberFollow(@RequestShId Integer shId, @RequestUser Long optUserId, @RequestParam MultipartFile file) {
        memberFollowService.importMemberFollow(shId, optUserId, file);
        return ResponseUtil.ok();
    }

    @PostMapping("/create")
    @Operation(summary = "创建跟进记录")
    public ApiResult<Object> create(@RequestBody @Validated(Valid.Create.class) ZpMemberFollowUp followUp, @RequestUser Long userId) {
        if (followUp.getSubjectId() == null && (followUp.getSubjectIds() == null || followUp.getSubjectIds().isEmpty())) {
            return ApiResult.badArgument();
        }
        memberFollowService.create(followUp, userId);
        return ApiResult.ok();
    }

    @PostMapping("/createByMember")
    @Operation(summary = "根据会员创建跟进记录")
    public ApiResult<Object> create(@RequestBody @Validated(Valid.Create.class) MemberFollowReqVo req, @RequestUser Long userId) {
        memberFollowService.createByMember(req, userId);
        return ApiResult.ok();
    }

    @PostMapping("/update")
    @Operation(summary = "修改跟进记录")
    public ApiResult<Object> update(@RequestBody @Validated(Valid.Update.class) ZpMemberFollowUp followUp) {
        memberFollowService.update(followUp);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除跟进记录")
    public ApiResult<Object> delete(@RequestParam Long id, @RequestShId Integer shId) {
        memberFollowService.delete(id, shId);
        return ApiResult.ok();
    }

    @GetMapping("/type/list")
    @Operation(summary = "跟进类型列表")
    public Object typeList(@RequestShId Integer shId, Boolean isOpen,
                           @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = memberFollowService.getTypeList(shId, isOpen, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/type/create")
    @Operation(summary = "创建跟进类型")
    public Object typeCreate(@RequestBody @Validated(Valid.Create.class) XhyMemberFollowType followType) {
        memberFollowService.typeCreate(followType);
        return ResponseUtil.ok();
    }

    @PostMapping("/type/update")
    @Operation(summary = "修改跟进类型")
    public Object typeUpdate(@RequestBody @Validated(Valid.Update.class) XhyMemberFollowType followType) {
        memberFollowService.typeUpdate(followType);
        return ResponseUtil.ok();
    }

    @PostMapping("/type/delete")
    @Operation(summary = "删除跟进类型")
    public Object typeDelete(@RequestParam Long typeId, @RequestShId Integer shId) {
        memberFollowService.typeDelete(typeId, shId);
        return ResponseUtil.ok();
    }

}
