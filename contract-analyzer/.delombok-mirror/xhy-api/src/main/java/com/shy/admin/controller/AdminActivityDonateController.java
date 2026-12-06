package com.shy.admin.controller;


import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityDonate;
import com.shy.db.service.ActivityDonateService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/admin/activity_donate")
public class AdminActivityDonateController {

    @Resource
    private ActivityDonateService activityDonateService;

    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Integer page,
                          @RequestParam Integer limit) {
        Map<String, Object> map = activityDonateService.getDonateList(shId, activityId, page, limit, null);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/delete")
    @AdminOperateLog(AdminOperateEnum.DELETE_ACTIVITY_DONATE)
    public Object delete(@OperateLogParam @RequestParam Integer id, @RequestShId Integer shId) {
        int num = activityDonateService.delete(id, shId);
        return ResponseUtil.ok(num);
    }


    @PostMapping("/update")
    @AdminOperateLog(AdminOperateEnum.EDIT_ACTIVITY_DONATE)
    public Object update(@OperateLogParam TkActivityDonate obj, @RequestShId Integer shId) {
        if (obj.getId() == null) {
            return ResponseUtil.badArgument();
        }
        obj.setShId(shId);
        int num = activityDonateService.update(obj);

        return ResponseUtil.ok(num);
    }


    @PostMapping("/add")
    @AdminOperateLog(AdminOperateEnum.ADD_ACTIVITY_DONATE)
    public Object add(@OperateLogParam @Validated TkActivityDonate donate, @RequestShId Integer shId) {
        if (StringUtils.isBlank(donate.getUsername()) && StringUtils.isBlank(donate.getMobile())) {
            return ResponseUtil.badArgument();
        }
        donate.setShId(shId);

        Integer num = activityDonateService.add(donate);
        return ResponseUtil.ok(num);
    }

    @GetMapping("export")
    public Object export(@RequestParam Integer activityId, @RequestShId Integer shId) {
        String url = activityDonateService.export(shId, activityId);
        return ResponseUtil.ok(url);
    }

}
