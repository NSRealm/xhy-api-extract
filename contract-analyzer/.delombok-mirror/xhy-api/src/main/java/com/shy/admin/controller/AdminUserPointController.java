package com.shy.admin.controller;


import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.PointExpireUpdateDto;
import com.shy.db.dto.ScoreRuleDto;
import com.shy.db.entity.XhyPoint;
import com.shy.db.entity.XhyPointRule;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.service.UserPointService;
import com.shy.db.vo.PointVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/point")
@Tag(name= "积分相关api")
public class AdminUserPointController {

    @Resource
    private UserPointService userPointService;

    @GetMapping("/pointList")
    @Operation(summary = "会员积分汇总记录")
    public Object getList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer pointType,Integer branchId,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit,
                          String username, Integer year, Integer expertStatus) {
        // 控制台列表需要把无积分记录的用户/专家也带出来，便于手动加分（禅道 #4026）；expertStatus 仅专家积分生效
        Map<String, Object> map = userPointService.getPointListByShId(shId, pointType, page, limit, username, year, 0, branchId,
                expertStatus, true);
        return ResponseUtil.ok(map);
    }

    @GetMapping("searchPoint")
    @Operation(summary = "单个会员积分明细记录")
    public Object searchPoint(@RequestShId Integer shId, Long memberId, Long userId, String keyword,
                              @RequestParam Integer type, @RequestParam Integer page, @RequestParam Integer limit, Integer year) {
        Long uId = type == PointTypeEnum.MEMBER_POINT.getType() ? memberId : userId;
        Map<String, Object> map = userPointService.getPointListByUId(shId, uId, page, limit, year, type, keyword);
        return ResponseUtil.ok(map);
    }


    @PostMapping("/addPoint")
    @Operation(summary = "添加积分明细")
    public Object addPoint(@Validated(Valid.Create.class) XhyPoint record, @RequestShId Integer shId) {
        // 该接口是表单绑定，不经过 RequestBodyAdvice，必须显式覆盖登录租户
        record.setShId(shId);
        userPointService.addPoint(record, false);
        return ResponseUtil.ok();
    }

    @PostMapping("/calPoint")
    @Operation(summary = "积分计算")
    public Object calPoint(@Validated(Valid.Create.class) ScoreRuleDto scoreRuleDto, @RequestShId Integer shId) {
        return ResponseUtil.ok(userPointService.calPoint(scoreRuleDto, shId));
    }


    @PostMapping("/deletePoint")
    @Operation(summary = "删除积分明细")
    public Object deletePoint(@RequestBody List<PointVo> pointList, @RequestShId Integer shId) {
        userPointService.deletePoint(pointList, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/updatePointContent")
    @Operation(summary = "编辑积分事项")
    public Object updatePoint(@RequestParam Long id,@RequestParam String content, @RequestShId Integer shId) {
        userPointService.updatePointContent(id, content, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/updatePointExpire")
    @Operation(summary = "批量修改积分有效期")
    public Object updatePointExpire(@RequestBody @Validated(Valid.Update.class) PointExpireUpdateDto dto) {
        userPointService.updatePointExpire(dto.getShId(), dto.getIds(), dto.getExpireTime());
        return ResponseUtil.ok();
    }

    @PostMapping("excelImport")
    @Operation(summary = "导入积分明细")
    public Object excelImport(@RequestShId Integer shId, @RequestParam MultipartFile file, @RequestParam(defaultValue = "1") Integer type) throws IOException {
        Map<String, Object> ans = userPointService.excelImport(shId, file, type);
        return ResponseUtil.ok(ans);
    }

    @GetMapping("excelExport")
    @Operation(summary = "导出积分明细")
    public Object excelExport(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type, Integer year) {
        String path = userPointService.excelExport(shId, type, year);
        return ResponseUtil.ok(path);
    }

    @GetMapping("ruleList")
    @Operation(summary = "积分规则列表")
    public Object ruleList(@RequestShId Integer shId, Integer pointType, String title,
                           @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = userPointService.getRuleList(shId, title, pointType, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("ruleDetail")
    @Operation(summary = "积分规则详情")
    public Object ruleDetail(@RequestParam Integer id, @RequestShId Integer shId) {
        return ResponseUtil.ok(userPointService.getRuleDetail(id, shId));
    }

    @PostMapping("addRule")
    @Operation(summary = "添加积分规则")
    public Object addRule(@RequestBody @Validated XhyPointRule rule) {
        if (rule.getScoreLimit() != null && rule.getLimitType() == null) {
            return ResponseUtil.badArgument();
        }
        userPointService.addRule(rule);
        return ResponseUtil.ok();
    }

    @PostMapping("updateRule")
    @Operation(summary = "编辑积分规则")
    public Object updateRule(@RequestBody XhyPointRule rule) {
        if (rule.getId() == null) {
            return ResponseUtil.badArgument();
        }
        if (rule.getScoreLimit() != null && rule.getLimitType() == null) {
            return ResponseUtil.badArgument();
        }
        userPointService.updateRule(rule);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteRule")
    @Operation(summary = "删除积分规则")
    public Object deleteRule(@RequestParam Integer id, @RequestShId Integer shId) {
        userPointService.deleteRule(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("applyInfo")
    @Operation(summary = "积分申请详情")
    public Object applyInfo(@RequestParam Long applyId, @RequestShId Integer shId){
        return ResponseUtil.ok(userPointService.getApplyInfo(applyId, shId));
    }
}
