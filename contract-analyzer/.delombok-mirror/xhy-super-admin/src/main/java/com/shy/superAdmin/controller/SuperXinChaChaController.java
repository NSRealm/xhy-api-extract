package com.shy.superAdmin.controller;

import com.shy.common.entity.ApiResult;
import com.shy.superAdmin.xinchacha.XinChaChaOpenApiClient;
import com.shy.superAdmin.xinchacha.dto.XinChaChaCertificate;
import com.shy.superAdmin.xinchacha.dto.XinChaChaPageData;
import com.shy.superAdmin.xinchacha.dto.XinChaChaProduct;
import com.shy.superAdmin.xinchacha.dto.XinChaChaSubmitOrderReq;
import com.shy.superAdmin.xinchacha.dto.XinChaChaValidationValue;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/superAdmin/xinchacha")
@Tag(name = "信查查开放平台")
public class SuperXinChaChaController {

    @Resource
    private XinChaChaOpenApiClient xinChaChaOpenApiClient;

    @GetMapping("/getProduct")
    @Operation(summary = "获取用户可提交产品")
    public ApiResult<XinChaChaPageData<XinChaChaProduct>> getProduct(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return ApiResult.ok(xinChaChaOpenApiClient.getProduct(page, size));
    }

    @PostMapping("/submitOrder")
    @Operation(summary = "提交证书订单")
    public ApiResult<String> submitOrder(@RequestBody XinChaChaSubmitOrderReq req) {
        return ApiResult.ok(xinChaChaOpenApiClient.submitOrder(req));
    }

    @GetMapping("/getCertificate")
    @Operation(summary = "获取证书信息")
    public ApiResult<XinChaChaCertificate> getCertificate(
            @RequestParam(required = false) Integer certificateId,
            @RequestParam(required = false) String orderId,
            @RequestParam(value = "san_list", required = false) String sanList) {
        return ApiResult.ok(xinChaChaOpenApiClient.getCertificate(certificateId, orderId, sanList));
    }

    @GetMapping("/getValidationValue")
    @Operation(summary = "获取域名验证值")
    public ApiResult<XinChaChaValidationValue> getValidationValue(@RequestParam String id) {
        return ApiResult.ok(xinChaChaOpenApiClient.getValidationValue(id));
    }
}
