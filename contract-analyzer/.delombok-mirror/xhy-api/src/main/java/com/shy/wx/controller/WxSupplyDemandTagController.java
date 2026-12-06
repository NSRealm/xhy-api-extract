package com.shy.wx.controller;


import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.dto.AddSupplyDemandDTO;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SupplyDemandService;
import com.shy.wx.service.WxSupplyDemandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("${minaCp.name}/wx/supply")
@Tag(name= "供求")
@RestController
public class WxSupplyDemandTagController {

    @Autowired
    private SupplyDemandService supplyDemandService;
    @Autowired
    private WxSupplyDemandService wxSupplyDemandService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ClassificationService classificationService;

    @PostMapping("checkReleaseAuth")
    public Object checkReleaseAuth(@RequestParam Integer type){
        if (type == 1) {
            wxSupplyDemandService.checkSupplyWriteAuthority();
        } else {
            wxSupplyDemandService.checkDemandWriteAuthority();
        }
        return ResponseUtil.ok();
    }

    @PostMapping("release")
    @Operation(summary="发布供需")
    @Idempotent
    public Object releaseSupplyOrDemand(@RequestBody AddSupplyDemandDTO demandDto) {
        checkReleaseAuth(demandDto.getType());
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(demandDto.getShId());
        if (config.getSupplyLimit() != null && demandDto.getType() == 1 && config.getSupplyLimit() != -1) {
            int count = wxSupplyDemandService.getCountByUserIdToday(demandDto.getUserId(), demandDto.getType());
            if (config.getSupplyLimit() <= count) {
                return ResponseUtil.fail(456, "今日可发布次数已达上限！");
            }
        }
        if (config.getDemandLimit() != null && demandDto.getType() == 0 && config.getDemandLimit() != -1) {
            int count = wxSupplyDemandService.getCountByUserIdToday(demandDto.getUserId(), demandDto.getType());
            if (config.getDemandLimit() <= count) {
                return ResponseUtil.fail(456, "今日可发布次数已达上限！");
            }
        }
        supplyDemandService.releaseSupplyOrDemand(demandDto);
        return ResponseUtil.ok();
    }

    @PostMapping("checkSupplyDemandWriteAuthority")
    @Operation(summary="校验当前用户是否有可编写供求的权限")
    public Object checkSupplyDemandWriteAuthority(@RequestParam Integer type) {
        if (type == 1) {
            wxSupplyDemandService.checkSupplyWriteAuthority();
        } else {
            wxSupplyDemandService.checkDemandWriteAuthority();
        }
        return ResponseUtil.ok();
    }

    @PostMapping("update")
    @Operation(summary="修改供需")
    public Object updateSupplyOrDemand(@RequestBody AddSupplyDemandDTO demandDto) {
        supplyDemandService.updateSupplyOrDemand(demandDto);
        return ResponseUtil.ok();
    }

    @GetMapping("delete")
    @Operation(summary="删除供需")
    public Object delSupplyOrDemandById(Long id) {
        supplyDemandService.delete(id);
        return ResponseUtil.ok();
    }

    @GetMapping("supplyOrDemand/branchList")
    @Operation(summary="获取分会发布的供需列表")
    @DesensitizationData
    public Object getSupplyOrDemandList(Integer branchId, String keyword, Integer type, @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(supplyDemandService.getSupplyOrDemandListByBranchId(branchId, keyword, type, page, size));
    }

    @GetMapping("supplyOrDemand/AllList")
    @Operation(summary="获取所有的供需列表")
    @DesensitizationData
    public Object getAllSupplyOrDemandList(Integer shId, String keyword, String tagName, Integer type, @RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "false") Boolean merge) {
        return ResponseUtil.ok(supplyDemandService.getAllSupplyOrDemandList(shId, keyword, tagName, type, merge, page, size));
    }

    @GetMapping("supplyOrDemand/info")
    @Operation(summary="获取供需详情信息")
    public Object getSupplyDemandInfo(Long id) {
        return ResponseUtil.ok(supplyDemandService.findById(id));
    }

    @PostMapping("online")
    @Operation(summary="上下线online false-下线 true-上线")
    public Object online(Long id, Boolean online) {
        supplyDemandService.online(id, online);
        return ResponseUtil.ok();
    }

    @GetMapping("tagList")
    @Operation(summary = "标签列表")
    public Object getTagList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer type) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        List<XhyClassification> list = classificationService.getListByType(shId, storeType, null, null, null, null);
        toClientView(list);
        return ResponseUtil.ok(list);
    }

    @GetMapping("tagTree")
    @Operation(summary = "标签树形结构")
    public Object getTagTree(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer type) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        List<XhyClassification> tree = classificationService.getTagTree(shId, storeType);
        toClientView(tree);
        return ResponseUtil.ok(tree);
    }

    /**
     * 递归把存储 type (19/20/21/22) 还原为客户端 type (0/1/2/3)
     */
    private void toClientView(List<XhyClassification> list) {
        if (list == null) {
            return;
        }
        for (XhyClassification c : list) {
            c.setType(SupplyTypeMapper.toClientType(c.getType()));
            if (c.getChildTags() != null && !c.getChildTags().isEmpty()) {
                toClientView(c.getChildTags());
            }
        }
    }

}
