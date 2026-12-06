package com.shy.wx.controller;

import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MemberGuideService;
import com.shy.db.vo.WxMemberGuide;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/member_guide")
public class WxMemberGuideController {

    @Resource
    private MemberGuideService memberGuideService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    // 获取会员风采
    @GetMapping("/getList")
    @ApiDeprecated(version = "3.2.2")
    public Object getList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer branchId,
                          @RequestParam(defaultValue = "10") Integer limit, Integer type, String keyword, @RequestParam(defaultValue = "1") Integer requestVersion) {
        List<WxMemberGuide> memberList = memberGuideService.getMemberGuides(shId, type, branchId, page, limit, 1, keyword);
        if (requestVersion == 1) {
            memberList.forEach(item -> item.setMemberType(item.getShowType()));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("list", memberList);
        return ResponseUtil.ok(map);
    }

    @GetMapping("tabs")
    @ApiDeprecated(version = "3.2.2")
    public Object tabs(@RequestParam Integer shId) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        if (chamberSetting.getMemberTitle() == 1) {
            return ResponseUtil.ok();
        }
        List<Integer> memberTabs = memberGuideService.getMemberTabs(shId);
        return ResponseUtil.ok(memberTabs);
    }

    @GetMapping("roles")
    @Operation(summary = "获取有风采数据的职级列表")
    public Object roles(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        if (chamberSetting.getMemberTitle() != 2) {
            return ResponseUtil.ok();
        }
        List<ZpRole> memberTabs = memberGuideService.getDataRoles(shId, branchId);
        return ResponseUtil.ok(memberTabs);
    }

    @GetMapping("jobs")
    @Operation(summary = "获取有风采数据的职务列表")
    public Object jobs(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        XhyMinaStyleConfig chamberSetting = chamberConfigService.getMinaStyleConfig(shId);
        if (chamberSetting.getMemberTitle() != 3) {
            return ResponseUtil.ok();
        }
        List<TKJob> memberTabs = memberGuideService.getDataJobs(shId, branchId);
        return ResponseUtil.ok(memberTabs);
    }

    @GetMapping("/memberGuides")
    @Operation(summary = "会员风采列表")
    public Object memberGuides(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer branchId,
                               @RequestParam(defaultValue = "10") Integer limit, Integer roleCode, Integer jobId, String keyword) {
        Map<String, Object> map = memberGuideService.getMemberGuidesByRoleCode(shId, roleCode, branchId, page, limit, keyword, jobId, false);
        return ResponseUtil.ok(map);
    }

    /**
     * @param id
     * @return
     * @desc 【风采】查看详情
     */
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer requestVersion) {
        TkMemberGuide memberGuide = memberGuideService.getDetail(shId, id);
        if (requestVersion == 1) {
            memberGuide.setMemberType(memberGuide.getShowType());
        }
        return ResponseUtil.ok(memberGuide);
    }
}
