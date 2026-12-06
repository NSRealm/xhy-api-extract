package com.shy.open.ai.mina;

import com.github.pagehelper.PageHelper;
import com.shy.common.annotation.RequestUser;
import com.shy.common.client.InfoClient;
import com.shy.common.dto.ArticleDto;
import com.shy.common.util.*;
import com.shy.common.vo.CategoryVo;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.*;
import com.shy.db.vo.RegistrationItem;
import com.shy.open.util.ArticleImgUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 新闻相关开放接口
 * @createTime 2026年02月27日 09:29:00
 */
@RestController
@RequestMapping("open/agent/activity")
public class MinaActivityController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MinaActivityController.class);
    @Autowired
    private ActivityService activityService;
    @Autowired
    private UserService userService;
    @Autowired
    private SignUpRegistrationService signUpRegistrationService;

    @GetMapping("getActivityList")
    @Operation(summary = "获取活动列表（返回 {list,total}：list 为 DB 层截取的候选，total 为命中总数）")
    public Object getActivityList(@RequestUser Long userId, String title, Date startTime, Date endTime) {
        XhyUser user = userService.getById(userId);
        return activityService.getActivityListForAgent(user.getShId(), title, startTime, endTime);
    }

    @GetMapping("getMyRegistration")
    @Operation(summary = "获取我的报名记录（title=活动名称关键词，服务端过滤）")
    public Object categories(@RequestUser Long userId, String title, Date startTime, Date endTime) {
        XhyUser user = userService.getById(userId);
        if (user == null) {
            return null;
        }
        return signUpRegistrationService.getMyRegistration(user.getShId(), user.getId(), title, startTime, endTime);
    }
}
