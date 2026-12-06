package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyFee;
import com.shy.db.entity.XhyFeeType;
import com.shy.common.util.Valid;
import com.shy.db.service.XhyFeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 服务费用api
 * @createTime 2023年08月29日 14:11:00
 */
@RestController()
@RequestMapping("/admin/fee")
@Tag(name= "服务费用api")
public class AdminFeeController {

    @Autowired
    private XhyFeeService feeService;

    @GetMapping("feeList")
    @Operation(summary = "服务费用列表")
    public Object feeList(@RequestShId Integer shId, Integer feeType, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = feeService.getFeeList(shId, feeType, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("feeTypes")
    @Operation(summary = "费用类型列表")
    public Object feeTypes(@RequestShId Integer shId){
        List<XhyFeeType> feeTypes = feeService.getFeeTypes(shId);
        return ResponseUtil.ok(feeTypes);
    }

    @PostMapping("deleteFee")
    @Operation(summary = "删除费用")
    public Object deleteFee(@RequestParam Integer feeId, @RequestShId Integer shId){
        feeService.deleteFee(feeId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("createFee")
    @Operation(summary = "创建费用")
    @Idempotent
    public Object createFee(@RequestBody @Validated(Valid.Create.class) XhyFee fee, @RequestShId Integer shId){
        fee.setShId(shId);
        feeService.createFee(fee);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFee")
    @Operation(summary = "编辑费用")
    public Object updateFee(@RequestBody @Validated(Valid.Update.class) XhyFee fee, @RequestShId Integer shId){
        feeService.updateFee(fee, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteFeeType")
    @Operation(summary = "删除费用类型")
    public Object deleteFeeType(@RequestParam Integer feeTypeId, @RequestShId Integer shId){
        feeService.deleteFeeType(feeTypeId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("createFeeType")
    @Operation(summary = "创建费用类型")
    @Idempotent
    public Object createFeeType(@RequestBody @Validated(Valid.Create.class) XhyFeeType feeType, @RequestShId Integer shId){
        feeType.setShId(shId);
        feeService.createFeeType(feeType);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFeeType")
    @Operation(summary = "编辑费用类型")
    public Object updateFeeType(@RequestBody @Validated(Valid.Update.class) XhyFeeType feeType, @RequestShId Integer shId){
        feeService.updateFeeType(feeType, shId);
        return ResponseUtil.ok();
    }
}
