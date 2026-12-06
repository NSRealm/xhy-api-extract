package com.shy.wx.controller;

import com.shy.common.entity.ApiPageInfo;
import com.shy.common.entity.ApiResult;
import com.shy.db.entity.XhyVoucher;
import com.shy.db.service.VoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${minaCp.name}/wx/voucher")
@Tag(name = "代金券API")
public class WxVoucherController {

    @Autowired
    private VoucherService voucherService;

    @GetMapping("/getAvailableVouchers")
    @Operation(summary = "查询可用代金券列表")
    public ApiResult<ApiPageInfo<XhyVoucher>> getAvailableVouchers(
            @Parameter(description = "商会ID") @RequestParam Integer shId,
            @Parameter(description = "主体类型：0-单位，1-个人") @RequestParam Integer ownerType,
            @Parameter(description = "主体ID") @RequestParam Long ownerId,
            @Parameter(description = "业务类型：0-活动") @RequestParam(required = false) Integer type,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long subjectId,
            @Parameter(description = "单位报名所选单位，传入后可抵扣该单位的代金券") @RequestParam(required = false) Long registerCompanyId,
            @Parameter(description = "是否附带查询人所属单位的单位券，仅我的代金券传 true") @RequestParam(required = false) Boolean includeOwnedCompany,
            @Parameter(description = "修改预报名时传入当前报名人员 id，把这条已占用的券也返回") @RequestParam(required = false) Long holdSignUserId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size) {

        return ApiResult.ok(voucherService.getAvailableVoucherList(shId, page, size, type, subjectId, ownerType, ownerId,
                registerCompanyId, includeOwnedCompany, holdSignUserId));
    }
}
