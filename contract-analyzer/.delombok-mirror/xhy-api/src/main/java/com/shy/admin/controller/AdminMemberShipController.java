package com.shy.admin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.AdminMembershipPaymentAddDto;
import com.shy.db.dto.AdminMembershipPaymentUpdateDto;
import com.shy.db.service.MembershipPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 会费缴纳api
 * @createTime 2023年12月25日 12:06:00
 */
@RestController
@RequestMapping("admin/memberShip")
@Tag(name= "会费缴纳api")
public class AdminMemberShipController {

    @Autowired
    private MembershipPaymentService membershipPaymentService;

    @GetMapping("/list")
    @Operation(summary = "会费缴纳列表", parameters = {
            @Parameter(name = "dateType", description = "日期类型 1：缴费日期（取startTime和endTime的时间范围） 2：会费日期（取startYear、endYear，含首尾）"),
            @Parameter(name = "startYear", description = "会费日期开始年，与endYear成对"),
            @Parameter(name = "endYear", description = "会费日期结束年，与startYear成对"),
            @Parameter(name = "tagIds", description = "会员标签id集合")
    })
    public Object getList(@RequestShId Integer shId,
                          @RequestUser Long userId,
                          @RequestParam(required = false) Integer branchId,
                          @RequestParam(defaultValue = "1") Integer dateType,
                          @RequestParam(required = false) Integer memberType,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) Date startTime,
                          @RequestParam(required = false) Date endTime,
                          @RequestParam(required = false) Integer startYear,
                          @RequestParam(required = false) Integer endYear,
                          @RequestParam(required = false) Integer jobId,
                          @RequestParam(required = false) List<Integer> tagIds) {
        Map<String, Object> map = membershipPaymentService.memberShipList(shId, page, limit, username, branchId, startTime,
                endTime, dateType, memberType, startYear, endYear, jobId, userId, tagIds);
        return ResponseUtil.ok(map);
    }

    /**
     * 导出会员缴费信息
     */
    @GetMapping("/exportRecordList")
    @Operation(summary = "导出会员缴费信息")
    public Object exportRecordList(@RequestShId Integer shId, Integer branchId, @RequestUser Long userId,
                                   @RequestParam(defaultValue = "1")Integer dateType, Integer memberType,
                                   @RequestParam(required = false) Integer startYear,
                                   @RequestParam(required = false) Integer endYear,
                                   @RequestParam(required = false) Date startTime,Integer jobId,
                                   @RequestParam(required = false) Date endTime, @RequestParam String sort,
                                   @RequestParam(required = false) List<Integer> tagIds) {
        String path = membershipPaymentService.exportRecordList(shId, branchId, startYear, endYear, startTime, endTime, sort, dateType, memberType, jobId, userId, tagIds);
        return ResponseUtil.ok(path);
    }

    /**
     * 导出未缴费会员信息
     */
    @GetMapping("/exportExpiredListNew")
    @Operation(summary = "导出未缴费会员信息")
    public Object exportExpiredListNew(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId,@RequestUser Long userId) {
        String path = membershipPaymentService.exportExpiredListNew(shId, branchId, userId);
        return ResponseUtil.ok(path);
    }

    @PostMapping("/importRecordList")
    @Operation(summary = "导入会费缴费记录")
    public Object importRecordList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                                   @RequestParam MultipartFile file) throws IOException {
        Map<String, Object> map = membershipPaymentService.importRecordList(shId, file, branchId);
        return ResponseUtil.ok(map);
    }

    /**
     * 会费缴纳记录
     *
     * @param shId
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/getRecordByMemberId")
    @Operation(summary = "根据会员id获取会费缴纳记录")
    public Object getRecordByMemberId(@RequestParam Long memberId, @RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = membershipPaymentService.getRecordByMemberId(shId, memberId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/update")
    @AdminOperateLog(AdminOperateEnum.EDIT_MEMBER_FEE)
    @Operation(summary = "编辑缴费记录")
    public Object update(@RequestShId Integer shId,
                         @OperateLogParam @Validated AdminMembershipPaymentUpdateDto payment) {
        // 表单绑定不会触发 RequestBodyAdvice，租户必须由 controller 从令牌覆盖
        payment.setShId(shId);
        membershipPaymentService.updateByAdmin(payment);
        return ResponseUtil.ok();
    }

    @GetMapping("/paymentOptions")
    @Operation(summary = "获取后台会费补录套餐")
    public Object getPaymentOptions(@RequestShId Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(membershipPaymentService.getAdminPaymentOptions(shId, memberId));
    }

    @PostMapping("/add")
    @Operation(summary = "添加缴费记录")
    @AdminOperateLog(AdminOperateEnum.EDIT_MEMBER_FEE)
    @Idempotent
    public Object add(@RequestShId Integer shId,
                      @OperateLogParam @Validated AdminMembershipPaymentAddDto payment) {
        // 表单绑定不会触发 RequestBodyAdvice，租户必须由 controller 从令牌覆盖
        payment.setShId(shId);
        membershipPaymentService.addByAdmin(payment);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除缴费记录")
    @AdminOperateLog(AdminOperateEnum.EDIT_MEMBER_FEE)
    public Object delete(@RequestShId Integer shId,
                         @OperateLogParam @RequestParam Integer membershipId) {
        membershipPaymentService.delete(shId, membershipId);
        return ResponseUtil.ok();
    }

}
