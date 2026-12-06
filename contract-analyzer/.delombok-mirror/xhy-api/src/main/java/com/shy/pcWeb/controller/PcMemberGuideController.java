package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkMemberGuide;
import com.shy.db.entity.XhyMinaStyleConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.MemberGuideService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author lxl
 * @Description 会员风采api
 * @createTime 2023年08月16日 18:17:00
 */
@RestController
@RequestMapping("pcWeb/memberGuide")
@Tag(name = "官网会员风采api")
public class PcMemberGuideController {

    @Autowired
    private MemberGuideService memberGuideService;

    @Autowired
    private ChamberConfigService chamberConfigService;

    @GetMapping("list")
    public Object list(@DomainMapping Integer mappingShId,
                       @RequestParam(defaultValue = "0") Integer jobId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "0") Integer memberType,
                       @RequestParam(defaultValue = "0") Integer branchId,
                       @RequestParam(defaultValue = "10") Integer size) {

        // 官网与小程序的租户配置同库，直接走本地配置服务，避免同进程内再发一次 Feign 自调用
        XhyMinaStyleConfig styleConfig = chamberConfigService.getMinaStyleConfig(mappingShId);
        int memberTitle = styleConfig != null && styleConfig.getMemberTitle() != null ? styleConfig.getMemberTitle() : 3;

        Map<String, Object> map;
        if (memberTitle == 2) {
            Integer roleCode = jobId != null && !jobId.equals(0) ? jobId : null;
            map = memberGuideService.getMemberGuidesByRoleCode(mappingShId, roleCode, branchId, page, size, null, null, true);
        } else {
            map = memberGuideService.getMemberGuidesByJobId(mappingShId, jobId, branchId, page, size, memberType);
        }
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    public Object detail(@DomainMapping Integer mappingShId, @RequestParam Integer id) {
        TkMemberGuide memberGuide = memberGuideService.getDetail(mappingShId, id);
        return ResponseUtil.ok(memberGuide);
    }
}
