package com.shy.minaAdmin.controller;

import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.ZpMemberConsult;
import com.shy.db.entity.ZpMemberService;
import com.shy.db.entity.ZpMemberServiceType;
import com.shy.db.service.MemberServiceService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/18
 */
@Tag(name= "会员服务api")
@RestController
@RequestMapping("minaAdmin/member/service")
public class MinaMemberServiceController {

    @Autowired
    private MemberServiceService memberServiceService;

    @Operation(summary = "服务类型列表")
    @GetMapping("type/list")
    public Object typeList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type) {
        List<ZpMemberServiceType> typeList = memberServiceService.getTypeList(shId, type, null);
        return ResponseUtil.ok(typeList);
    }

    @Operation(summary = "服务列表")
    @GetMapping("list")
    public Object serviceList(@RequestShId Integer shId, Boolean publishStatus) {
        List<ZpMemberService> serviceList = memberServiceService.getServiceList(shId, publishStatus, null);
        return ResponseUtil.ok(serviceList);
    }

    @GetMapping("detail")
    public Object serviceDetail(@RequestShId Integer shId, @RequestParam Integer id) {
        ZpMemberService detail = memberServiceService.getServiceDetail(id, shId);
        return ResponseUtil.ok(detail);
    }

    @Operation(summary = "创建服务")
    @PostMapping("create")
    @NeedSecCheck
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpMemberService service) {
        memberServiceService.createService(service);
        return ResponseUtil.ok();
    }

    @Operation(summary = "编辑服务")
    @PostMapping("update")
    @NeedSecCheck
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpMemberService service) {
        memberServiceService.update(service);
        return ResponseUtil.ok();
    }

    @Operation(summary = "服务上下线")
    @PostMapping("online")
    public Object online(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "true") Boolean publishStatus) {
        memberServiceService.onlineService(id, shId, publishStatus);
        return ResponseUtil.ok();
    }

    @Operation(summary = "服务删除")
    @PostMapping("delete")
    public Object delete(@RequestShId Integer shId, @RequestParam Integer id) {
        memberServiceService.delete(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "服务移动排序")
    @PostMapping("move")
    public Object move(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam(defaultValue = "1") Integer upDown) {
        memberServiceService.move(id, upDown, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "删除服务类型")
    @PostMapping("type/delete")
    public Object deleteType(@RequestShId Integer shId, @RequestParam Integer id) {
        memberServiceService.deleteType(id, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "增加服务类型")
    @PostMapping("type/create")
    public Object createType(@RequestBody @Validated ZpMemberServiceType type) {
        memberServiceService.createType(type);
        return ResponseUtil.ok();
    }

    @Operation(summary = "增加服务类型")
    @PostMapping("type/update")
    public Object updateType(@RequestBody @Validated ZpMemberServiceType type) {
        memberServiceService.updateType(type);
        return ResponseUtil.ok();
    }

    @Operation(summary = "服务类型详情，用于还原设置")
    @GetMapping("type/detail")
    public Object typeDetail(@RequestShId Integer shId, @RequestParam Integer id) {
        ZpMemberServiceType typeDetail = memberServiceService.getTypeDetail(id, shId);
        return ResponseUtil.ok(typeDetail);
    }

    @Operation(summary = "会员咨询列表")
    @GetMapping("consultList")
    public Object consultList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, Integer status, Integer serviceId,
                              @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = memberServiceService.getConsultList(shId, status, page, size, serviceId, null, null, null, null);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "会员咨询详情")
    @GetMapping("consultDetail")
    public Object consultDetail(@RequestShId Integer shId, @RequestParam Long id, @RequestUser Long userId) {
        ZpMemberConsult detail = memberServiceService.getConsultDetail(id, userId, shId);
        return ResponseUtil.ok(detail);
    }

    @Operation(summary = "回复", parameters = {
            @Parameter(name = "reply", description = "回复内容"),
            @Parameter(name = "answerPics", description = "携带的图片地址集合")
    })
    @PostMapping("reply")
    public Object reply(@RequestShId Integer shId, @RequestParam Long id, @RequestParam String reply, @RequestUser Long userId,
                        @RequestParam(required = false) List<String> answerPics) {
        memberServiceService.reply(id, reply, userId, answerPics, shId);
        return ResponseUtil.ok();
    }
}
