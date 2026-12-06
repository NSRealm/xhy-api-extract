package com.shy.pcWeb.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.SupplyDemandService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 官网供求api
 * @createTime 2023年08月17日 14:23:00
 */
@RestController
@RequestMapping("pcWeb/supply")
@Tag(name= "官网供求api")
public class PcSupplyDemandController {

    @Autowired
    private SupplyDemandService supplyDemandService;

    @Autowired
    private ClassificationService classificationService;


    @GetMapping("list")
    public Object list(@DomainMapping Integer mappingShId,Integer tagId, @RequestParam Integer page, @RequestParam Integer size){
        Map<String, Object> map = supplyDemandService.getListForPc(mappingShId, tagId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    public Object detail(@DomainMapping Integer shId, @RequestParam Long id, @RequestUser(false) Long userId) {
        ZpSupplyDemand supplyDemand = supplyDemandService.readForPc(shId, id, userId);
        return ResponseUtil.ok(supplyDemand);
    }

    @GetMapping("/tagList")
    @Operation(summary = "标签列表")
    public ApiResult<List<XhyClassification>> getTagList(@RequestParam Integer shId, @RequestParam(defaultValue = "3") Integer type) {
        Integer storeType = SupplyTypeMapper.toClassificationType(type);
        List<XhyClassification> list = classificationService.getListByType(shId, storeType, null, null, null, null);
        if (list != null) {
            for (XhyClassification c : list) {
                c.setType(SupplyTypeMapper.toClientType(c.getType()));
            }
        }
        return ApiResult.ok(list);
    }

}
