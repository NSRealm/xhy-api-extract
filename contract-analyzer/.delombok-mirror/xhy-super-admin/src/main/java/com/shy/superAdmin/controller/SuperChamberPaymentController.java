package com.shy.superAdmin.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiPageInfo;
import com.shy.common.entity.ApiResult;
import com.shy.db.enums.GoodsEnum;
import com.shy.db.service.OrderService;
import com.shy.db.vo.ChamberChargeReqVo;
import com.shy.db.vo.ChamberOrderRespVo;
import com.shy.superAdmin.service.SuperChamberPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 超管 协会费用相关接口
 */
@RestController
@RequestMapping("/superAdmin/chamber/payment")
@Tag(name=  "协会费用相关接口")
public class SuperChamberPaymentController {
    private final Log logger = LogFactory.getLog(SuperChamberPaymentController.class);

    @Resource
    private SuperChamberPaymentService paymentService;

    @Resource
    private OrderService orderService;

    @GetMapping("/sslGoodsList")
    @Operation(summary = "SSL证书商品列表")
    public ApiResult<List<GoodsEnum.GoodsInfo>> sslGoodsList() {
        return ApiResult.ok(GoodsEnum.getByType(GoodsEnum.SSL_DV.getType()));
    }

    @GetMapping("/domainGoodsList")
    @Operation(summary = "域名续费商品列表")
    public ApiResult<List<GoodsEnum.GoodsInfo>> domainGoodsList() {
        return ApiResult.ok(GoodsEnum.getByType(GoodsEnum.DOMAIN_COM_5_YEAR.getType()));
    }

    /**
     * 产品缴费 生成待支付的订单 在确认到账后才会处理业务逻辑
     */
    @PostMapping("/productCharge")
    @Operation(summary = "产品缴费")
    public ApiResult<Boolean> productCharge(@RequestBody @Validated ChamberChargeReqVo reqVo, @RequestUser Long optUserId) {
        paymentService.chamberCharge(reqVo, optUserId, false);
        return ApiResult.ok();
    }

    @GetMapping("/productChargeList")
    @Operation(summary = "产品缴费记录列表")
    public ApiResult<ApiPageInfo<ChamberOrderRespVo>> productChargeList(@RequestParam(defaultValue = "1") Integer page,
                                                                        @RequestParam(defaultValue = "10") Integer size) {
        List<ChamberOrderRespVo> list = orderService.getOrderListWithInvoice(page, size, GoodsEnum.PRODUCT_CHARGE_NORMAL.getType(), null, null, null, null, null, null, null, null, null, null, null);
        ApiPageInfo<ChamberOrderRespVo> pageInfo = new ApiPageInfo<>(list, (int) PageInfo.of(list).getTotal());
        return ApiResult.ok(pageInfo);
    }


}
