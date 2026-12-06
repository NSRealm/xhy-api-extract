package com.shy.minaAdmin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.entity.XhyActivity;
import com.shy.db.service.ActivityAgendaService;
import com.shy.db.service.ActivityService;
import com.shy.db.vo.ActivityDetailVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@RestController
@RequestMapping("minaAdmin/activity")
@Tag(name= "活动api")
public class MinaActivityController {
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityAgendaService activityAgendaService;

    @GetMapping("list")
    @Operation(summary = "活动列表")
    public Object getList(@RequestShId Integer shId, Integer branchId, @RequestParam(defaultValue = "1") Integer page, String title, @LoginInfo XhyPrincipal principal,
                          @RequestParam(defaultValue = "10") Integer size, Boolean allowDonate, Integer publishStatus) {
        Map<String, Object> map = activityService.getList(shId, branchId, allowDonate, title, publishStatus, page, size,
                null, null, null, null, principal, null);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/agenda_list")
    public Object getActivityAgendaList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        Map<String, Object> map = activityAgendaService.getList(shId, activityId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/{id}/detailV3")
    @Operation(summary = "活动详情（双轨 VO）")
    public Object getDetailV3(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }
        ActivityDetailVo vo = activityService.getDetailVo(id, shId);
        return ResponseUtil.ok(vo);
    }

    @PostMapping("/{id}/delete")
    @Operation(summary="删除活动")
    public Object delete(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }

        int num = activityService.delete(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary="发布")
    public Object publish(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }

        int num = activityService.publish(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/{id}/notPublish")
    @Operation(summary="取消发布")
    public Object notPublish(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }
        int num = activityService.notPublish(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary="取消活动")
    public Object cancel(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }

        int num = activityService.cancel(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/{id}/notCancel")
    @Operation(summary="恢复活动")
    public Object notCancel(@PathVariable(value = "id") Integer id, Integer shId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }
        int num = activityService.notCancel(id, shId);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/add")
    @Operation(summary="新建活动")
    @NeedSecCheck
    public Object addActivityWithAgendaListNew(@RequestShId Integer shId, XhyActivity zpActivity, String list) {
        ArrayList<TkActivityAgenda> resultAgendaList = JSONArray.parseObject(list, new TypeReference<ArrayList<TkActivityAgenda>>() {
        });

        if (null == zpActivity) {
            return ResponseUtil.badArgument();
        }

        // 租户取自登录上下文，忽略表单里可能伪造的 shId
        zpActivity.setShId(shId);
        // 添加议程列表
        zpActivity.setAgendaList(resultAgendaList);

        if (zpActivity.getPublishStatus() == null) {
            return ResponseUtil.badArgument();
        }

        int id = activityService.addActivityWithAgenda(zpActivity, null);

        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("messageNotice", 0);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/update")
    @Operation(summary="编辑活动")
    @NeedSecCheck
    public Object updateJob(@RequestShId Integer shId, XhyActivity record) {
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }
        // 租户取自登录上下文，禁止通过表单修改其他协会活动
        record.setShId(shId);

        Map<String, Object> map = activityService.update(record);
        if (map == null) {
            return ResponseUtil.fail(447, "活动不存在！");
        }
        return ResponseUtil.ok(map);
    }

    @GetMapping("/categoryList")
    @Operation(summary="活动分类列表")
    public Object getCategoryList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(activityService.getClassification(shId, branchId));
    }

    @PostMapping("liveImg/update")
    @Operation(summary="修改live现场背景图")
    public Object updateLiveImg(@RequestShId Integer shId, Integer activityId, String liveImg) {
        if (activityId == null) {
            return ResponseUtil.badArgumentValue();
        }
        activityService.updateLiveImg(activityId, shId, liveImg);
        return ResponseUtil.ok();
    }

    @GetMapping("getLiveImg")
    @Operation(summary="获取live现场背景图")
    public Object getLiveImg(@RequestShId Integer shId, Integer activityId) {
        if (activityId == null) {
            return ResponseUtil.badArgumentValue();
        }
        XhyActivity activity = activityService.getByIdAndShId(activityId, shId);
        return ResponseUtil.ok(activity == null ? null : activity.getLiveImg());
    }

}
