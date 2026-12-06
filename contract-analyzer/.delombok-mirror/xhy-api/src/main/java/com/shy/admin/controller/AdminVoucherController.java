package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiPageInfo;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.Valid;
import com.shy.db.dto.VoucherGivenDto;
import com.shy.db.service.VoucherService;
import com.shy.db.vo.VoucherRespVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 代金券管理Controller
 * @author: system
 */
@RestController
@RequestMapping("/admin/voucher")
@Tag(name = "代金券管理")
public class AdminVoucherController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminVoucherController.class);
    @Autowired
    private VoucherService voucherService;

    @PostMapping("/givenToUser")
    @Operation(summary = "发放代金券（个人或单位）")
    public ApiResult<Boolean> given(@RequestBody @Validated(Valid.Create.class) VoucherGivenDto dto, @RequestUser @Parameter(hidden = true) Long optUserId) {
        voucherService.givenToUser(dto, optUserId);
        return ApiResult.ok();
    }

    @PostMapping("/givenByJob")
    @Operation(summary = "根据职务发放代金券（个人会员发放到个人，单位会员为单位内所有人共享）")
    public ApiResult<Boolean> givenToMember(@RequestBody @Validated(Valid.Create.class) VoucherGivenDto dto, @RequestUser @Parameter(hidden = true) Long optUserId) {
        voucherService.givenByJob(dto, optUserId);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除代金券")
    public ApiResult<Boolean> deleteVoucher(@Parameter(description = "代金券ID") @RequestParam Long voucherId, @RequestUser Long optUserId, @RequestShId Integer shId) {
        voucherService.deleteVoucher(voucherId, optUserId, shId);
        return ApiResult.ok();
    }

    @PostMapping("/changeOwner")
    @Operation(summary = "修改代金券所有人")
    public ApiResult<Boolean> changeVoucherOwner(@Parameter(description = "代金券ID") @RequestParam Long voucherId, @Parameter(description = "新所有人用户ID") @RequestParam Long newOwnerId, @Parameter(description = "新所有人用户类型：0-单位，1-个人") @RequestParam Integer newOwnerType, @RequestUser Long optUserId, @RequestShId Integer shId) {
        voucherService.changeVoucherOwner(voucherId, newOwnerId, newOwnerType, optUserId, shId);
        return ApiResult.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "代金券列表")
    public ApiResult<ApiPageInfo<VoucherRespVo>> getVoucherList(@Parameter(description = "协会ID") @RequestShId Integer shId, @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page, @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size, @Parameter(description = "业务类型") @RequestParam(required = false) Integer type, @Parameter(description = "关联业务ID") @RequestParam(required = false) Long subjectId, @Parameter(description = "持有主体类型") @RequestParam(required = false) Integer ownerType, @Parameter(description = "持有主体ID") @RequestParam(required = false) Long ownerId, @Parameter(description = "搜索条件（用户名称/单位名称）") @RequestParam(required = false) String keyword) {
        return ApiResult.ok(voucherService.getVoucherList(shId, page, size, type, subjectId, ownerType, ownerId, keyword));
    }
}
