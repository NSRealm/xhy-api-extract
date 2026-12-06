package com.shy.open.ai.mina;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ActivityService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.UserService;
import com.shy.db.vo.PayNotifyItem;
import com.shy.db.vo.RegistrationItem;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 新闻相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/agent/order")
public class MinaOrderController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MinaOrderController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private PayNotifyService payNotifyService;

    @GetMapping("orderList")
    @Operation(summary = "获取订单列表（title=缴费项目名称关键词，服务端过滤）")
    public Object orderList(@RequestUser Long userId, String title, Date startTime, Date endTime) {
        XhyUser user = userService.getById(userId);
        return payNotifyService.getNotifyList(user.getShId(), userId, title, startTime, endTime);
    }

    @GetMapping("pendingProofList")
    @Operation(summary = "对公转账待补凭证订单（title=缴费项目名称、startTime/endTime=时间范围，均可选）")
    public Object pendingProofList(@RequestUser Long userId, String title, Date startTime, Date endTime) {
        XhyUser user = userService.getById(userId);
        return payNotifyService.getPendingProofList(user.getShId(), userId, title, startTime, endTime);
    }
}
