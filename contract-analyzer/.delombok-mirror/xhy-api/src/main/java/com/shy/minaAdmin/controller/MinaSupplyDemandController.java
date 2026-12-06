package com.shy.minaAdmin.controller;

import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SupplyDemandService;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/10
 */
@RestController
@RequestMapping("minaAdmin/supplyDemand")
@Tag(name= "供求api")
public class MinaSupplyDemandController {

    @Autowired
    private SupplyDemandService supplyDemandService;
    @Autowired
    private ClassificationService classificationService;

    @GetMapping("/list")
    @Operation(summary="供求列表")
    public Object list(Integer shId, String keyWord, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size, Integer audit, Integer online, Integer type, Boolean expireStatus, Integer tags) {
        if (shId == null) {
            return ResponseUtil.badArgumentValue();
        }
        List<ZpSupplyDemand> demands = supplyDemandService.findByShId(shId, keyWord, audit, online, type, expireStatus, tags, page, size);
        int supplyCount = supplyDemandService.countByShIdAndType(shId, 1);
        int demandCount = supplyDemandService.countByShIdAndType(shId, 0);

        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("total", PageInfo.of(demands).getTotal());
        vo.put("list", demands);
        vo.put("supplyCount", supplyCount);
        vo.put("demandCount", demandCount);

        return ResponseUtil.ok(vo);
    }

    @GetMapping("detail/{id}")
    @Operation(summary="供求详情")
    public Object detail(@PathVariable("id") Long id) {
        ZpSupplyDemand supplyDemand = supplyDemandService.findById(id);
        return ResponseUtil.ok(supplyDemand);
    }

    @PostMapping("update")
    @Operation(summary="编辑供求")
    @NeedSecCheck
    public Object update(ZpSupplyDemand demand) {
        supplyDemandService.update(demand);
        return ResponseUtil.ok();
    }

    @PostMapping("create")
    @Operation(summary="创建供求")
    @NeedSecCheck
    public Object create(@Validated ZpSupplyDemand dto) {
        supplyDemandService.insert(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("online")
    @Operation(summary="上下线")
    public Object online(Long id, Boolean online) {
        supplyDemandService.online(id, online);
        return ResponseUtil.ok();
    }

    @PostMapping("audit")
    @Operation(summary="审核")
    public Object audit(Long id, Boolean audit) {
        supplyDemandService.audit(id, audit);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary="删除")
    public Object delete(Long id) {
        supplyDemandService.delete(id);
        return ResponseUtil.ok();
    }

    @GetMapping("getTagList")
    public Object getTagList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer type, Integer parentId,
                          @RequestParam Integer page, @RequestParam Integer limit) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        Map<String, Object> map = classificationService.getListWithTotal(shId, storeType,
                parentId == null ? 0 : parentId, page, limit, null, null);

        @SuppressWarnings("unchecked")
        List<XhyClassification> list = (List<XhyClassification>) map.get("list");
        if (list != null) {
            for (XhyClassification c : list) {
                c.setType(SupplyTypeMapper.toClientType(c.getType()));
            }
        }
        // 兼容原 SupplyTagService.getList 字段：list + count
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", map.get("total"));
        return ResponseUtil.ok(result);
    }
}
