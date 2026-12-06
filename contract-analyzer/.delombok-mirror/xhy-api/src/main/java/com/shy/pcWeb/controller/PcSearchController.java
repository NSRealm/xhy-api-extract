package com.shy.pcWeb.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserPointService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("pcWeb/search")
public class PcSearchController {

    @Resource
    private UserPointService userPointService;
    @Resource
    private MemberService memberService;

    @Operation(summary="积分搜索")
    @GetMapping("/pointList")
    public Object search(@DomainMapping Integer shIdMapping, @RequestParam Integer pointType , @RequestParam String keyword, @RequestParam Integer searchType,
                         @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestParam Integer year) {
        AssertUtils.error(searchType < 0 || searchType > 2, "参数错误");
        // 官网积分查询只查有积分记录的人，不涉及专家状态筛选
        Map<String, Object> map = userPointService.getPointListByShId(shIdMapping, pointType, page, size, keyword, year, searchType, null, null, false);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="积分明细")
    @GetMapping("/pointDetail")
    public Object integralDetail(@DomainMapping Integer shIdMapping, @RequestParam Long memberId, @RequestParam Integer year, @RequestParam Integer pointType,
                                 @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        // 用户端不展示已过期积分
        return ResponseUtil.ok(userPointService.getPointListByUId(shIdMapping, memberId, page, limit, year, pointType, null, true));
    }

    @Operation(summary="会员搜索（限制只返回表头展示的字段）")
    @GetMapping("/searchMemberSimpleInfo")
    @DesensitizationData
    public Object searchMemberSimpleInfo(@DomainMapping Integer shIdMapping, @RequestParam String keyword, @RequestParam Integer searchType,
                                         @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam Integer listType, @RequestParam(defaultValue = "0") Integer subType) {
        AssertUtils.error(searchType < 0 || searchType > 2, "参数错误");
        Map<String, Object> map = memberService.searchMemberSimpleInfo(shIdMapping, keyword, searchType, page, size, listType, subType);
        return ResponseUtil.ok(map);
    }

    @Operation(summary="会员详情")
    @GetMapping("/searchMemberDetail")
    public Object searchMemberDetail(@DomainMapping Integer shIdMapping, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.searchMemberDetail(shIdMapping, memberId));
    }

}
