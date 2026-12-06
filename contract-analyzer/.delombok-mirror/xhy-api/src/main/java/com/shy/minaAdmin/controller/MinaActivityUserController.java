package com.shy.minaAdmin.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.ActivityUserService;
import com.shy.db.service.UserService;
import com.shy.db.vo.SignUpUserVo;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@RestController
@RequestMapping("minaAdmin/activity/user")
@Tag(name= "活动人员api")
public class MinaActivityUserController {

    @Autowired
    private ActivityUserService activityUserService;

    @Resource
    private UserService userService;

    /**
     * 新增条件过滤
     */
    @GetMapping("/list")
    @Operation(summary="参与人员列表")
    public Object getList(@RequestParam Integer shId, Integer activityId, @RequestParam Long suId,
                          Integer registerStatus, Integer checkStatus,
                           String keyword,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = activityUserService.getWxConsoleUsers(shId, activityId, suId, registerStatus, checkStatus, keyword, page, size);
        return ResponseUtil.ok(map);
    }

    /**
     * 修改签到状态
     */
    @PostMapping("updateCheckStatus")
    @Operation(summary = "修改签到状态")
    public Object updateCheckStatus(@RequestParam  Long id, @RequestUser Long userId,
                                    @RequestParam  Integer checkStatus) {
        activityUserService.updateCheckStatus(id, checkStatus, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCheckTime")
    @Operation(summary = "修改签到时间")
    public Object updateCheckTime(@RequestParam Long id, @RequestParam Date checkTime, @RequestUser Long userId) {
        activityUserService.updateCheckTime(id, checkTime, userId);
        return ResponseUtil.ok();
    }

    /**
     * 修改签到图片
     */
    @PostMapping("signPic")
    @Operation(summary = "修改签到图片")
    public Object signPic(@RequestParam  Long id, @RequestUser Long userId,
                                    @RequestParam  String signPic) {
        activityUserService.updateSignPic(id, signPic, userId);
        return ResponseUtil.ok();
    }

    /**
     * 小程序 console 扫码修改签到状态
     */
    @PostMapping("scanQrCodeCheck")
    @Operation(summary = "小程序 console 扫码修改签到状态")
    public Object scanQrCodeCheck(@RequestParam  String scanCode, @RequestUser Long userId,
                                  @RequestParam  Integer activityId, @LoginInfo XhyPrincipal principal) {
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        XhySignUpUser activityUser = activityUserService.scanCode(scanCode, activityId, userId, adminBranch);
        return ResponseUtil.ok(activityUser);
    }

    @PostMapping("confirmLivePay")
    public Object confirmLivePay(@RequestParam Long signUpUserId, @RequestUser Long userId, String payTicket, BigDecimal changeFee,
                                 @LoginInfo XhyPrincipal principal) {
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        activityUserService.confirmLivePay(signUpUserId, userId, payTicket, changeFee, adminBranch);
        return ResponseUtil.ok();
    }

    @GetMapping("/pass")
    public Object getPass(@RequestParam Long id) {
        return ResponseUtil.ok(activityUserService.getPass(id));
    }

    @GetMapping("/number")
    @Operation(summary="活动人数")
    public Object getNumber(Integer shId, Integer activityId) {
        if (activityId == null || shId == null) {
            return ResponseUtil.badArgument();
        }

        Map<String, Integer> map = activityUserService.getNum(shId, activityId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/checkList")
    @Operation(summary="签到人员列表")
    public Object getCheckUserList(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return ResponseUtil.badArgument();
        }
        return ResponseUtil.ok(activityUserService.getCheckUserList(shId, activityId, null));
    }

    @PostMapping("/update")
    @Operation(summary="编辑活动")
    public Object update(XhySignUpUser recode) {
        if (recode.getId() == null) {
            return ResponseUtil.badArgument();
        }

        activityUserService.update(recode);

        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary="删除活动")
    public Object delete(Integer shId, Long id, @RequestUser Long loginUserId) {
        if (id == null || shId == null) {
            return ResponseUtil.badArgument();
        }

        Integer result = activityUserService.deleteLogic(shId, id, loginUserId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/report")
    @Operation(summary="活动报告")
    public Object getActivityReport(Integer shId, Integer activityId) {
        if (shId == null || activityId == null) {
            return ResponseUtil.badArgument();
        }

        Map<String, Object> map = activityUserService.getActivityReport(shId, activityId);
        return ResponseUtil.ok(map);
    }



}
