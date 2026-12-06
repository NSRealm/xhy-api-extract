package com.shy.superAdmin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ServiceOrderItemExportDto;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.entity.XhyChamberOrderItem;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.ChamberService;
import com.shy.db.service.OrderItemService;
import com.shy.db.service.OrderService;
import com.shy.db.vo.ChamberOrderRespVo;
import com.shy.db.vo.OrderListWithAmountVo;
import com.shy.superAdmin.service.SuperSslConfigService;
import com.shy.superAdmin.xinchacha.SslConfigStatusEnum;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/superAdmin/order")
public class SuperAdminOrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private OrderItemService orderItemService;

    @Resource
    private ChamberService chamberService;

    @Resource
    private SuperSslConfigService superSslConfigService;

    @GetMapping("/list")
    public Object orderList(Integer shId, Integer orderType, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = orderService.getList(shId, orderType, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/listWithInvoice")
    @Operation(summary = "订单列表 携带发票信息")
    public ApiResult<OrderListWithAmountVo> listWithInvoice(@RequestParam(defaultValue = "1") Integer page,
                                                            @RequestParam(defaultValue = "10") Integer size,
                                                            @RequestParam(required = false) Integer orderType,
                                                            @RequestParam(required = false) String orderTypes,
                                                            @RequestParam(required = false) Integer payStatus,
                                                            @RequestParam(required = false) Integer purchaseType,
                                                            @RequestParam(required = false) String chamberName,
                                                            @RequestParam(required = false) String startTime,
                                                            @RequestParam(required = false) String endTime,
                                                            @RequestParam(required = false) String payStartTime,
                                                            @RequestParam(required = false) String payEndTime,
                                                            @RequestParam(required = false) Long adminId,
                                                            @RequestParam(required = false) Boolean onlyInvalid,
                                                            @RequestParam(required = false) Integer sslConfigStatus,
                                                            @LoginInfo XhyPrincipal principal) {
        assertSslConfigStatus(sslConfigStatus);
        Long adminIdFilter = resolveAdminIdFilter(adminId, principal);
        Long salesOwnerUserId = resolveSalesOwnerUserId(principal);
        List<Integer> typeList = parseOrderTypes(orderType, orderTypes);
        List<ChamberOrderRespVo> list = orderService.getOrderListWithInvoice(page, size, typeList, payStatus, purchaseType,
                chamberName, startTime, endTime, payStartTime, payEndTime, adminIdFilter, salesOwnerUserId, onlyInvalid,
                sslConfigStatus);
        int total = (int) PageInfo.of(list).getTotal();
        BigDecimal totalAmount = orderService.sumOrderTotalFee(typeList, payStatus, purchaseType, chamberName, startTime, endTime,
                payStartTime, payEndTime, adminIdFilter, salesOwnerUserId, onlyInvalid, sslConfigStatus);
        OrderListWithAmountVo data = new OrderListWithAmountVo(list, total, totalAmount != null ? totalAmount : BigDecimal.ZERO);
        return ApiResult.ok(data);
    }

    @GetMapping("/sslList")
    @Operation(summary = "SSL 证书订单列表（按购买时间倒序，排序由后端固定）")
    public ApiResult<OrderListWithAmountVo> sslList(@RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer size,
                                                    @RequestParam(required = false) Integer payStatus,
                                                    @RequestParam(required = false) Integer sslConfigStatus,
                                                    @LoginInfo XhyPrincipal principal) {
        assertSslConfigStatus(sslConfigStatus);
        Long salesOwnerUserId = resolveSalesOwnerUserId(principal);
        List<ChamberOrderRespVo> list = orderService.getSslOrderListWithInvoice(page, size, payStatus, sslConfigStatus, null, salesOwnerUserId);
        int total = (int) PageInfo.of(list).getTotal();
        return ApiResult.ok(new OrderListWithAmountVo(list, total, BigDecimal.ZERO));
    }

    @PostMapping("/updateFinanceInfo")
    @Operation(summary = "财务填报支付时间/收款方（服务订单对账用）")
    public ApiResult<Boolean> updateFinanceInfo(@RequestParam Integer orderId,
                                                @RequestParam(required = false) String payTime,
                                                @RequestParam(required = false) Integer payee,
                                                @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.updateFinanceInfo(orderId, payTime, payee));
    }

    @GetMapping("/dealBusiness")
    @Operation(summary = "处理订单业务逻辑")
    public ApiResult<Boolean> dealBusiness(@RequestParam Integer orderId, @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.dealBusiness(orderId));
    }

    @PostMapping("/sslConfig")
    @Operation(summary = "SSL证书一键配置")
    public ApiResult<Boolean> sslConfig(@RequestParam Integer orderId, @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(superSslConfigService.configSsl(orderId));
    }

    @PostMapping("/sslRedeploy")
    @Operation(summary = "SSL证书重新部署（不重新申请，拉取已有证书后部署）")
    public ApiResult<Boolean> sslRedeploy(@RequestParam Integer orderId, @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(superSslConfigService.redeploySsl(orderId));
    }

    @GetMapping("/confirmPayment")
    @Operation(summary = "确认已到账 并执行业务相关逻辑")
    public ApiResult<Boolean> confirmPayment(@RequestParam Integer id,
                                             @RequestParam String proofUrls,
                                             @RequestParam String remark,
                                             @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.confirmPayment(id, proofUrls, remark));
    }

    @GetMapping("/orderItemList")
    @Operation(summary = "查询订单内容明细列表")
    public ApiResult<List<XhyChamberOrderItem>> orderItemList(@RequestParam Integer orderId,
                                                              @LoginInfo XhyPrincipal principal) {
        assertSalesCanAccessOrder(orderId, principal);
        List<XhyChamberOrderItem> list = orderItemService.listByOrderId(orderId);
        return ApiResult.ok(list);
    }

    @PostMapping("/updateOrderNote")
    @Operation(summary = "更新订单备注")
    public ApiResult<Boolean> updateOrderNote(@RequestParam Integer orderId,
                                              @RequestParam(required = false) String note,
                                              @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.updateOrderNote(orderId, note != null ? note : ""));
    }

    @PostMapping("/voidOrder")
    @Operation(summary = "作废订单")
    public ApiResult<Boolean> voidOrder(@RequestParam Integer orderId, @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.voidOrder(orderId));
    }

    @PostMapping("/updatePurchaseType")
    @Operation(summary = "更改购买类型")
    public ApiResult<Boolean> updatePurchaseType(@RequestParam Integer orderId,
                                                 @RequestParam Integer purchaseType,
                                                 @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        return ApiResult.ok(orderService.updatePurchaseType(orderId, purchaseType));
    }

    @GetMapping("/exportServiceOrderItems")
    @Operation(summary = "按购买项导出服务订单，一条订单多个购买项时每个购买项导出为一行")
    public ResponseEntity<byte[]> exportServiceOrderItems(
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(required = false) Integer purchaseType,
            @RequestParam(required = false) String chamberName,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String payStartTime,
            @RequestParam(required = false) String payEndTime,
            @RequestParam(required = false) Long adminId,
            @RequestParam(required = false) Boolean onlyInvalid,
            @LoginInfo XhyPrincipal principal) {
        assertOrderWriteAllowed(principal);
        Long adminIdFilter = resolveAdminIdFilter(adminId, principal);
        Long salesOwnerUserId = resolveSalesOwnerUserId(principal);
        List<ServiceOrderItemExportDto> list = orderService.exportServiceOrderItems(orderType, payStatus, purchaseType,
                chamberName, startTime, endTime, payStartTime, payEndTime, adminIdFilter, salesOwnerUserId, onlyInvalid);
        byte[] bytes = ExcelUtils.writeExcel(list, "服务订单明细", null, ServiceOrderItemExportDto.class, true);
        String filename = "服务订单明细_" + System.currentTimeMillis() + ".xlsx";
        try {
            filename = URLEncoder.encode(filename, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(bytes.length);
        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    private void assertSslConfigStatus(Integer sslConfigStatus) {
        if (sslConfigStatus == null) {
            return;
        }
        AssertUtils.error(!SslConfigStatusEnum.isValid(sslConfigStatus), "配置状态无效");
    }

    /**
     * 超管按提交人筛选；销售不使用此条件（改由 salesOwnerUserId 控制可见范围）。
     */
    private Long resolveAdminIdFilter(Long requestAdminId, XhyPrincipal principal) {
        if (principal != null && principal.getIsAdmin() == AdminTypeEnum.SENIOR_ADMIN.getKey()) {
            return null;
        }
        return requestAdminId;
    }

    /**
     * 销售可见：本人提交的订单，或归属协会 sale_id 为本人的客户订单。
     */
    private Long resolveSalesOwnerUserId(XhyPrincipal principal) {
        if (principal != null && principal.getIsAdmin() == AdminTypeEnum.SENIOR_ADMIN.getKey()) {
            return principal.getUserId();
        }
        return null;
    }

    /** 销售账号禁止修改订单 */
    private void assertOrderWriteAllowed(XhyPrincipal principal) {
        if (principal != null && principal.getIsAdmin() == AdminTypeEnum.SENIOR_ADMIN.getKey()) {
            throw new ValidateException("无操作权限");
        }
    }

    /** 销售查看订单明细时校验订单归属 */
    private void assertSalesCanAccessOrder(Integer orderId, XhyPrincipal principal) {
        if (principal == null || principal.getIsAdmin() != AdminTypeEnum.SENIOR_ADMIN.getKey()) {
            return;
        }
        XhyChamberOrder order = orderService.getById(orderId);
        AssertUtils.error(order == null, "订单不存在！");
        TkChamber chamber = chamberService.findById(order.getShId());
        Long userId = principal.getUserId();
        boolean allowed = Objects.equals(userId, order.getAdminId())
                || (chamber != null && Objects.equals(userId, chamber.getSaleId()));
        AssertUtils.error(!allowed, "无访问权限！");
    }

    /**
     * orderTypes 为逗号分隔的产品类型，优先于单个 orderType。都为空表示不按类型过滤。
     */
    private List<Integer> parseOrderTypes(Integer orderType, String orderTypes) {
        if (orderTypes != null && !orderTypes.trim().isEmpty()) {
            List<Integer> list = new ArrayList<>();
            for (String part : orderTypes.split(",")) {
                if (part == null || part.trim().isEmpty()) {
                    continue;
                }
                list.add(Integer.valueOf(part.trim()));
            }
            return list;
        }
        if (orderType == null) {
            return null;
        }
        return Collections.singletonList(orderType);
    }

}
