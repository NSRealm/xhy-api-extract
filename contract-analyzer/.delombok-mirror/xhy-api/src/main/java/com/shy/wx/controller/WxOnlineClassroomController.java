package com.shy.wx.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpOnlineClassroom;
import com.shy.db.service.LoginService;
import com.shy.db.service.OnlineClassroomService;
import com.shy.db.service.TrainingService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/8/10
 */
@RestController
@RequestMapping("${minaCp.name}/onlineClassroom")
public class WxOnlineClassroomController {

    @Autowired
    private OnlineClassroomService onlineClassroomService;
    @Autowired
    private TrainingService trainingService;

    @GetMapping("list")
    @DesensitizationData
    public Object list(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Long courseId,
                       Integer type, @RequestParam(defaultValue = "10") Integer size, Integer categorySn, String title, @RequestUser(false) Long userId, Long sectionId) {
        Map<String, Object> map = onlineClassroomService.getList(shId, categorySn, title, 1, courseId, userId, page, size, type, sectionId);

        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    public Object detail(@RequestParam Long id, @RequestUser(false) Long userId, Long courseId) {
        // courseId 为当前在学的报名课程：模型 2 下「我的进度」按课程 + 课时区分
        ZpOnlineClassroom detail = trainingService.getOnlineClassroomDetail(id, userId, courseId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("addClassHours")
    @Idempotent
    public Object addClassHours(@RequestParam Long id,@RequestUser(false) Long userId, @RequestParam Long tuId) {
        ZpOnlineClassroom detail = onlineClassroomService.getDetail(id, userId);
        trainingService.addClassHours(tuId, detail, 1);
        return ResponseUtil.ok();
    }
}
