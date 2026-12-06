package com.shy.wx.controller;

import com.github.pagehelper.PageHelper;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.wx.service.WxSupplyDemandService;
import com.shy.wx.vo.SupplyDemandListVO;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/7/13
 */
@RestController
@RequestMapping("${minaCp.name}/wx/supplyDemand")
@Tag(name = "供求api")
public class WxSupplyDemandController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxSupplyDemandController.class);
    @Autowired
    private WxSupplyDemandService wxSupplyDemandService;

    @GetMapping("list")
    public Object list() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("detail/{id}")
    @Operation(summary = "供求详情", parameters = {@Parameter(name = "id", description = "供求id")})
    public Object detail(@PathVariable Long id) {
        ZpSupplyDemand supplyDemand = wxSupplyDemandService.findById(id, true);
        supplyDemand.setPhone(null);
        return ResponseUtil.ok(supplyDemand);
    }

    @GetMapping("{id}/detail")
    @Operation(summary = "供求详情 --数据脱敏", parameters = {@Parameter(name = "id", description = "供求id")})
    @DesensitizationData
    public Object coverDetail(@PathVariable Long id) {
        ZpSupplyDemand supplyDemand = wxSupplyDemandService.findById(id, true);
        return ResponseUtil.ok(supplyDemand);
    }

    @GetMapping("{id}/mobile")
    @Operation(summary = "供求联系方式 --数据脱敏", parameters = {@Parameter(name = "id", description = "供求id")})
    @DesensitizationData
    public Object mobileDetail(@PathVariable Long id, @RequestParam String openId) {
        String mobile = wxSupplyDemandService.mobileDetail(id, openId);
        return ResponseUtil.ok(mobile);
    }

    @GetMapping("/mySupplyDemand")
    @Operation(summary = "查询用户的供求合作")
    public Object mySupplyDemand(Integer type, @RequestParam Integer shId, @RequestParam Long userId, String keyword, Boolean online, Integer audit, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        PageHelper.startPage(page, size);
        List<ZpSupplyDemand> list = wxSupplyDemandService.findByTypeAndShIdAndUserId(type, shId, userId, keyword, online, audit);
        List<SupplyDemandListVO> vos = list.stream().map(e -> {
            SupplyDemandListVO listVO = new SupplyDemandListVO();
            BeanUtils.copyProperties(e, listVO);
            return listVO;
        }).collect(Collectors.toList());
        return ResponseUtil.ok(vos);
    }

    @PostMapping("addCount")
    public Object addCount(@RequestParam Long id, @RequestParam(defaultValue = "1") Integer type) {
        if (type != 1 && type != 2) {
            return ResponseUtil.badArgumentValue();
        }
        wxSupplyDemandService.addCountByType(id, type);
        return ResponseUtil.ok();
    }

    @Operation(summary = "获取最新供求列表", parameters = {@Parameter(name = "shId", description = "协会id"), @Parameter(name = "limit", description = "限制查询数量(1-10)")})
    @GetMapping("/newList")
    public ApiResult<List<ZpSupplyDemand>> newList(@RequestParam Integer shId, @RequestParam(defaultValue = "10") @Validated @Max(value = 10, message = "最多查询10条最新供求记录") @Min(1) Integer limit) {
        List<ZpSupplyDemand> list = wxSupplyDemandService.newList(shId, limit);
        return ApiResult.ok(list);
    }
}
