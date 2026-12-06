package com.shy.pcWeb.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.ZpPartyMember;
import com.shy.db.enums.CategoryEnum;
import com.shy.db.service.ActivityService;
import com.shy.db.service.PartyMemberService;
import com.shy.common.vo.HomeModuleItem;
import com.shy.db.vo.HomeModuleItemSupport2;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 党建中心api
 * @createTime 2023年08月17日 11:33:00
 */
@RestController
@RequestMapping("pcWeb/partyCenter")
@Tag(name= "官网党建中心api")
public class PcPartyCenterController {

    @Autowired
    private PartyMemberService partyMemberService;
    @Autowired
    private ActivityService activityService;

    @GetMapping("members")
    @Operation(summary = "党组成员")
    public Object partyMember(@DomainMapping Integer mappingShId){
        List<ZpPartyMember> list = partyMemberService.getList(mappingShId);
        List<HomeModuleItem> itemList = list.stream()
                .map(HomeModuleItemSupport2::fromPartyMember)
                .collect(Collectors.toList());

        return ResponseUtil.ok(itemList);
    }

    @GetMapping("memberDetail")
    @Operation(summary = "党组成员详情")
    public Object memberDetail(@DomainMapping Integer mappingShId, @RequestParam Integer id) {
        ZpPartyMember partyMember = partyMemberService.getDetail(id);
        if (!partyMember.getShId().equals(mappingShId)) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(partyMember);
    }

    @GetMapping("activity")
    public Object methodName(@DomainMapping Integer mappingShId, @RequestParam Integer page, @RequestParam Integer size){
        List<XhyActivity> partyActivity = activityService.partyActivity(mappingShId, page, size);
        List<HomeModuleItem> list = partyActivity.stream()
                .map(e -> HomeModuleItemSupport2.fromActivity(e, CategoryEnum.PARTY_BUILD.getCategorySn()))
                .collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", (int) PageInfo.of(partyActivity).getTotal());
        return ResponseUtil.ok(map);
    }


}
