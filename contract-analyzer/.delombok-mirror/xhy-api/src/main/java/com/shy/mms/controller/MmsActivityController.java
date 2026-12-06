package com.shy.mms.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhySignUpGroup;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.ActivityService;
import com.shy.db.service.ActivityTagService;
import com.shy.db.service.SignUpInfoService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaoli
 * @Description mms端api（活动接口仅双轨 VO，无老版扁平兼容）
 * @createTime 2024年01月22日 10:40:00
 */
@RestController
@RequestMapping("/mms/activity")
public class MmsActivityController {

    @Resource
    private ActivityService activityService;
    @Resource
    private ActivityTagService activityTagService;
    @Resource
    private SignUpInfoService signUpInfoService;

    @Operation(summary = "活动类别列表")
    @GetMapping("/category_list")
    public Object getNewsCategoryList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(activityService.getClassification(shId, branchId));
    }

    @Operation(summary = "活动列表（双轨 VO）")
    @GetMapping("/list_by_categorySn")
    public Object getList(@RequestParam Integer shId, @RequestParam Long userId, Integer categorySn,
                          @RequestParam(defaultValue = "1") Integer page, Integer branchId,
                          @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "5") Integer roleCode) {
        return ResponseUtil.ok(activityService.getMmsListByCategorySn(shId, userId, categorySn, roleCode, page, limit, branchId));
    }

    @Operation(summary = "活动详情（双轨 VO）")
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId) {
        return ResponseUtil.ok(activityService.getMmsActivityDetailVo(shId, id));
    }

    @Operation(summary = "赛事分组列表")
    @GetMapping("groupList")
    public Object groupList(@RequestParam Long suId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted())
                || !Objects.equals(signUpInfo.getShId(), shId), "未找到当前协会的报名配置！");
        List<XhySignUpGroup> groupList = activityService.getGroupList(suId);
        return ResponseUtil.ok(groupList);
    }

    @Operation(summary = "活动身份/赛事身份列表 type- 2活动身份 3赛事身份")
    @GetMapping("tagList")
    public Object tagList(@RequestParam Integer type, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(activityTagService.getList(requirePrincipalShId(principal), type));
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

}
