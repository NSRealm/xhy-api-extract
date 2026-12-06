package com.shy.wx.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.RegionSelection;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.itfc.ListView;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchResultVO;
import com.shy.common.client.InfoClient;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.wx.service.WxHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx")
public class WxHomeController {

    @Autowired
    private WxHomeService homeService;
    @Autowired
    private PartyMemberService partyMemberService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private MinaBoxService minaBoxService;
    @Autowired
    private AdSpaceService adSpaceService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private HomeIconService homeIconService;
    @Autowired
    private ExpertApplyService expertApplyService;
    @Resource
    private SearchService searchService;

    @GetMapping("search")
    public Object search() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("searchAll")
    public Object searchAll(@RequestParam Integer shId, String keyword, @RequestParam(defaultValue = "6") Integer roleCode) {
        if (StringUtils.isBlank(keyword)) {
            return ResponseUtil.fail(456, "请输入搜索关键字！");
        }
        List<SearchResultVO> result = searchService.minaSearch(shId, keyword, roleCode);
        return ResponseUtil.ok(result);
    }

    @GetMapping("searchActivity")
    public Object searchActivity(@RequestParam Integer shId, String keyword) {
        return ResponseUtil.ok(activityService.searchTitle(shId, keyword));
    }

    @GetMapping("/home_v6")
    @Operation(
            summary = "首页",
            description = "获取小程序首页数据，包含轮播图、图标、活动等"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功，返回首页数据（含轮播列表）")
    })
    public Object getHomeV6(
            @RequestUser(false) Long userId,
            @Parameter(description = "商会ID", required = true) @RequestParam Integer shId,
            @Parameter(description = "主体ID，可选") @RequestParam(required = false) Long subjectId) {
        return ResponseUtil.ok(homeService.getHomeV6(shId, userId, subjectId));
    }

    @GetMapping("home/activity")
    public Object homeActivity(@RequestParam Integer shId) {
        XhyActivity activity = activityService.getHomeActivity(shId);
        return ResponseUtil.ok(activity);
    }

    @GetMapping("partyMembers")
    public Object partyMembers(@RequestParam Integer shId) {
        List<ZpPartyMember> list = partyMemberService.getList(shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("partyMember/detail")
    public Object detail(@RequestParam Integer id) {
        ZpPartyMember detail = partyMemberService.getDetail(id);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("minaBox")
    public Object minaBox(@RequestParam Integer shId, @RequestParam Integer iconId) {
        List<ZpMinaBox> list = minaBoxService.getList(shId, iconId, true, null);
        return ResponseUtil.ok(list);
    }

    @GetMapping("minaBox_v2")
    public Object minaBoxV2(@RequestParam Integer shId, @RequestParam Integer iconId) {
        List<ZpMinaBoxCategory> list = minaBoxService.getAllList(shId, iconId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("adSpace")
    @JsonView(ListView.class)
    public Object adSpace(@RequestParam Integer shId) {
        List<ZpAdSpace> list = adSpaceService.getList(shId, true);
        return ResponseUtil.ok(list);
    }

    @GetMapping("adDetail")
    public Object adDetail(@RequestParam Integer id) {
        ZpAdSpace detail = adSpaceService.getDetail(id);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("iconList")
    public Object iconList(@RequestParam Integer shId, @RequestUser(false) Long userId,
                           @RequestParam(defaultValue = "1") Integer location,
                            @RequestParam(required = false) Long subjectId) {
        List<XhyHomeIcon> iconList = homeService.getHomeIcons(shId, userId, location, subjectId);
        return ResponseUtil.ok(iconList);
    }

    @GetMapping("getToolbarPurview")
    @Operation(summary="获取专家申请工具栏权限")
    public Object getToolbarPurview(@RequestParam(name = "shId") Integer shId,
                                     @RequestUser(false) Long userId) {
        Map<String, Object> map = expertApplyService.getToolbarPurview(shId, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("icon/getBindingCategorySn")
    public Object getBindingCategorySn(@RequestParam Integer boxId){
        Integer bindingCategory = homeIconService.getBindingCategory(boxId);
        return ResponseUtil.ok(bindingCategory);
    }

    @GetMapping("allAreaMobileCode")
    public Object getAllAreaCode(){
        List<RegionSelection> allAreaCode = regionService.getAllAreaCode();
        return ResponseUtil.ok(allAreaCode);
    }

    @GetMapping("branchCatalog/getTagList")
    public Object getTagList(@RequestParam Integer shId) {
        List<XhyClassification> list = classificationService.getListByType(shId, ClassificationTypeEnum.BRANCH.getType(), null);
        return ResponseUtil.ok(list);
    }
}
