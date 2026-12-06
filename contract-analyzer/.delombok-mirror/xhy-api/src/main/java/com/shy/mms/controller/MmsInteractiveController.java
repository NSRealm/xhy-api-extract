package com.shy.mms.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mms/interactive")
public class MmsInteractiveController {

    @Autowired
    private TrainingService trainingService;

    @PostMapping("add")
    public Object add(@Validated ZpArticleInteractive records, @RequestUser Long loginUserId) {
        if (records.getArticleId() == null || records.getType() == null || loginUserId == null) {
            return ResponseUtil.badArgument();
        }
        // 身份取登录主体：学习时间事件会写学员表，请求体里的 userId 可被伪造成他人，不能信客户端
        records.setUserId(loginUserId);
        // 课时观看要校验「课程包含该课时 + 用户已报名」，校验逻辑在 Service，Controller 保持薄层
        trainingService.addLessonInteractive(records);

        return ResponseUtil.ok(records.getId());
    }

}
