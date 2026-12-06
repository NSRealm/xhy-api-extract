package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.WxCodeTypeEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityWxacode;
import com.shy.db.service.ActivityWxacodeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;

@RestController
@RequestMapping("/admin/activity_checkImg")
public class AdminCheckUtilController {

    @Resource
    private ActivityWxacodeService activityWxacodeService;

    /**
     * 生成/补齐活动二维码
     * <p>checkIn=true 表示管理员正在页面打开「签到打卡」：此时活动可能还没保存（库里 check_in 仍为 false），
     * 需要按调用方要求补生成打卡码，否则二维码区块会一直停在「加载中」；保存活动后的异步出码不传该参数。</p>
     */
    @GetMapping("/getwxacode_preserve")
    public Object getWxaCodePreserve(@RequestShId Integer shId, @RequestParam Integer activityId,
                                     @RequestParam(required = false, defaultValue = "false") Boolean checkIn) {
        TkActivityWxacode code = activityWxacodeService.genCode(shId, WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey(),
                Long.valueOf(activityId), Boolean.TRUE.equals(checkIn));
        return ResponseUtil.ok(code);
    }

    /**
     * 获取活动二维码（只读，不生成）
     * <p>与上面的"生成"接口分开：前端只有在用户真正看到二维码时才调这个接口拿数据，
     * 缺码时由用户点「生成二维码」再调上面的接口，避免"打开页面即生成"与保存后的异步生成并发写入重复码行。</p>
     */
    @GetMapping("/getwxacode")
    public Object getWxaCode(@RequestShId Integer shId, @RequestParam Integer activityId) {
        TkActivityWxacode code = activityWxacodeService.selectByActivityId(shId, activityId);
        return ResponseUtil.ok(code);
    }

    /**
     * 获取活动现场收款码（只读，不生成）：管理员打开活动设置页时调用，没生成过返回 null
     */
    @GetMapping("/getcollectcode")
    public Object getCollectCode(@RequestShId Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.ok(Collections.singletonMap("collectCode",
                activityWxacodeService.getCollectCode(shId, activityId)));
    }

    /**
     * 生成活动现场收款码：收款码永久有效且不可撤销，因此按需生成、落库复用，
     * 不在保存活动时自动生成（避免给从不收现场款的活动白白消耗出码）
     */
    @GetMapping("/getcollectcode_preserve")
    public Object genCollectCode(@RequestShId Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.ok(Collections.singletonMap("collectCode",
                activityWxacodeService.genCollectCode(shId, activityId)));
    }

}
