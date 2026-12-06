package com.shy.server;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyUser;
import com.shy.db.pay.context.PayHandlerContext;
import com.shy.db.pay.handler.AbstractPayHandler;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.Objects;

/**
 * 超管支持工具的内部执行入口。
 * 超管服务只装配部分业务模块，活动报名/培训等支付处理器不在其容器内；
 * 这些订单的修复必须回到装配完整的 xhy-api 执行。
 */
@RestController
@RequestMapping("/server/support")
public class SupportToolServer {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SupportToolServer.class);
    @Resource
    private UserService userService;
    @Resource
    private PayNotifyService payNotifyService;
    @Resource
    private PayHandlerContext payHandlerContext;

    @PostMapping("/fixPayStatus")
    @Operation(summary = "内部支持工具：按订单类型修复支付状态")
    @Transactional(rollbackFor = Exception.class)
    public Object fixPayStatus(@RequestParam Integer payId, @RequestParam(value = "outTradeNo", required = false) String outTradeNo, @RequestParam Long userId) {
        XhyUser user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getShId(), 0) || !Objects.equals(user.getId(), 9999L)) {
            throw new ValidateException("无操作权限");
        }
        TkPayNotify notify = payNotifyService.getById(payId);
        if (notify == null) {
            throw new ValidateException("未找到订单信息");
        }
        if (StringUtils.isNotBlank(outTradeNo)) {
            notify.setOutTradeNo(outTradeNo);
            payNotifyService.updateById(notify);
        }
        AbstractPayHandler payHandler = payHandlerContext.getPayHandler(notify.getOrderType());
        if (payHandler == null) {
            throw new ValidateException("当前服务不支持修复该订单类型：" + notify.getOrderType());
        }
        payHandler.handlerAfterNotify(notify);
        return ResponseUtil.ok();
    }
}
