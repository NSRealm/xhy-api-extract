package com.shy.pcWeb.controller;

import com.shy.common.entity.RegionInfo;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkApplyDescribe;
import com.shy.db.entity.XhyMemberApplyType;
import com.shy.db.service.RegionService;
import com.shy.db.service.UserApplyConfigService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lxl
 * @date 2022/9/27
 * @desc
 */
@RestController
@RequestMapping("pcWeb/userApply")
@Tag(name= "官网入会申请api")
public class PcUserApplyController {

    @Resource
    private UserApplyConfigService userApplyConfigService;
    @Autowired
    private RegionService regionService;

    @GetMapping("applyDescription")
    public Object applyDescription(@DomainMapping Integer shIdMapping){
        TkApplyDescribe detail = userApplyConfigService.getApplyDescribeByShId(shIdMapping);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("region/regionList")
    public Object list() {
        List<RegionInfo> list = regionService.getList();
        return ResponseUtil.ok(list);
    }

    @GetMapping("applyTypes")
    @Operation(summary = "获取入会申请类型列表")
    public Object applyTypes(@DomainMapping Integer shId){
        List<XhyMemberApplyType> applyTypes = userApplyConfigService.getApplyTypes(shId, true);
        return ResponseUtil.ok(applyTypes);
    }
}
