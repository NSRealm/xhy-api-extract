package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.ZpMemberService;
import com.shy.db.entity.ZpMemberServiceType;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MemberServiceService;
import com.shy.db.vo.UserManageVo;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/23
 */
@Tag(name= "会员服务api")
@RestController
@RequestMapping("/admin/member/service")
public class AdminMemberServiceController {

    @Autowired
    private MemberServiceService memberServiceService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberService chamberService;

    @Operation(summary = "服务类型列表")
    @GetMapping("type/list")
    public Object typeList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type, Boolean publishStatus) {
        List<ZpMemberServiceType> typeList = memberServiceService.getTypeList(shId, type, publishStatus);
        return ResponseUtil.ok(typeList);
    }

    @Operation(summary = "服务列表")
    @GetMapping("list")
    public Object serviceList(@RequestShId Integer shId, Boolean publishStatus, Integer typeId) {
        List<ZpMemberService> serviceList = memberServiceService.getServiceList(shId, publishStatus, typeId);
        return ResponseUtil.ok(serviceList);
    }

    @GetMapping("wxCode")
    @Operation(summary = "获取服务窗口小程序码，缺失时生成并保存")
    public Object serviceWxCode(@RequestParam Integer shId, @RequestParam Integer serviceId,
                                @LoginInfo XhyPrincipal principal) {
        if (principal == null || !Objects.equals(principal.getPrincipalType(), PrincipalType.ADMIN.getType())
                || principal.getShId() == null || principal.getShId() < 0
                || (principal.getShId() > 0 && !Objects.equals(principal.getShId(), shId))) {
            return ResponseUtil.fail(456, "无操作权限");
        }
        if (principal.getShId() == 0) {
            XhyAdmin admin = adminService.getByUserId(principal.getUserId());
            TkChamber chamber = chamberService.findById(shId);
            if (admin == null || !Objects.equals(admin.getShId(), 0) || admin.getIsAdmin() == null
                    || chamber == null || Objects.equals(chamber.getDeleted(), 1)
                    || !Boolean.TRUE.equals(adminService.checkAdmin(admin, chamber))) {
                return ResponseUtil.fail(456, "无操作权限");
            }
        }
        return ResponseUtil.ok(memberServiceService.getWxCode(shId, serviceId));
    }

    @GetMapping("detail")
    public Object serviceDetail(@RequestShId Integer shId, @RequestParam Integer id) {
        ZpMemberService detail = memberServiceService.getServiceDetail(id, shId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("exportFormAnswer")
    @Operation(summary = "导出咨询表单")
    @Idempotent(ttlSeconds = 600)
    public Object exportFormAnswer(@RequestShId Integer shId,
                                   @RequestParam Integer serviceId,
                                   @RequestParam(required = false) String startTime,
                                   @RequestParam(required = false) String endTime) {
        String url = memberServiceService.exportFormAnswer(shId, serviceId, startTime, endTime);
        return ResponseUtil.ok(url);
    }

    @Operation(summary = "创建服务")
    @PostMapping("create")
    public Object create(@RequestBody @Validated(Valid.Create.class) ZpMemberService service) {
        memberServiceService.createService(service);
        return ResponseUtil.ok(service);
    }

    @Operation(summary = "编辑服务")
    @PostMapping("update")
    public Object update(@RequestBody @Validated(Valid.Update.class) ZpMemberService service) {
        memberServiceService.update(service);
        return ResponseUtil.ok(service);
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
    public Object move(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder) {
        memberServiceService.move(id, sortOrder, shId);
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
    public Object createType(@RequestBody @Validated(Valid.Create.class) ZpMemberServiceType type) {
        memberServiceService.createType(type);
        return ResponseUtil.ok();
    }

    @Operation(summary = "编辑服务类型")
    @PostMapping("type/update")
    public Object updateType(@RequestBody @Validated(Valid.Update.class) ZpMemberServiceType type) {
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
                              @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(defaultValue = "0") Integer type,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String startTime,
                               @RequestParam(required = false) String endTime) {
        Map<String, Object> map = memberServiceService.getConsultList(shId, status, page, size, serviceId, type, keyword, startTime, endTime);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "可改派接待单位列表")
    @GetMapping("receptionCompanyList")
    public Object receptionCompanyList(@RequestShId Integer shId, @RequestParam Long consultId) {
        List<UserManageVo> list = memberServiceService.getReceptionCompanyList(shId, consultId);
        return ResponseUtil.ok(list);
    }

    @Operation(summary = "更换咨询接待单位")
    @PostMapping("changeReceptionCompany")
    public Object changeReceptionCompany(@RequestShId Integer shId,
                                         @RequestParam Long consultId,
                                         @RequestParam Long targetCompanyId) {
        return ResponseUtil.ok(memberServiceService.changeReceptionCompany(shId, consultId, targetCompanyId));
    }

    @PostMapping("reply")
    @Operation(summary = "回复", parameters = {
            @Parameter(name = "reply", description = "回复内容"),
            @Parameter(name = "answerPics", description = "携带的图片地址集合")
    })
    public Object reply(@RequestShId Integer shId, @RequestParam Long id, @RequestParam String reply, @RequestUser Long userId,
                        @RequestParam(required = false) List<String> answerPics) {
        memberServiceService.reply(id, reply, userId, answerPics, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("changeConsultStatus")
    @Operation(summary = "标记咨询处理状态，0待处理、1已处理，支持单条或批量，最多100条")
    public Object changeConsultStatus(@RequestParam Integer shId, @RequestParam List<Long> ids,
                            @RequestParam Integer status,
                            @LoginInfo XhyPrincipal principal) {
        if (principal == null || !Objects.equals(principal.getPrincipalType(), PrincipalType.ADMIN.getType())
                || principal.getShId() == null || principal.getShId() < 0
                || (principal.getShId() > 0 && !Objects.equals(principal.getShId(), shId))) {
            return ResponseUtil.fail(456, "无操作权限");
        }
        if (principal.getShId() == 0) {
            // 平台账号的主体协会为0，目标协会权限沿用登录和身份切换的校验规则。
            XhyAdmin admin = adminService.getByUserId(principal.getUserId());
            TkChamber chamber = chamberService.findById(shId);
            if (admin == null || !Objects.equals(admin.getShId(), 0) || admin.getIsAdmin() == null
                    || chamber == null || Objects.equals(chamber.getDeleted(), 1)
                    || !Boolean.TRUE.equals(adminService.checkAdmin(admin, chamber))) {
                return ResponseUtil.fail(456, "无操作权限");
            }
        }
        return ResponseUtil.ok(memberServiceService.changeConsultStatus(shId, ids, status));
    }

    @Operation(summary = "设置精选问答")
    @PostMapping("/setQuality")
    public ApiResult<String> reply(@RequestShId Integer shId, @RequestParam @Parameter(description = "咨询记录id") Long id,
                           @RequestParam @Parameter(description = "是否精选问答") Boolean isQuality) {
        memberServiceService.setQuality(id, isQuality, shId);
        return ApiResult.ok();
    }

}
