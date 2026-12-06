package com.shy.pcWeb.controller;

import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.PcExpertSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.entity.XhyFieldSearchCondition;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.ExpertService;
import com.shy.db.service.FieldSearchService;
import com.shy.db.vo.ExpertGuideInfo;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 官网专家api
 * @createTime 2023年08月17日 11:54:00
 */
@RestController
@RequestMapping("pcWeb/expert")
@Tag(name= "官网专家api")
public class PcExpertController {

    @Autowired
    private ExpertService expertService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;

    @GetMapping("guideList")
    public Object guideList(@DomainMapping Integer mappingShId,Integer tagId,
                             @RequestParam(required = false) String keyword,
                            @RequestParam Integer page, @RequestParam Integer size){
        Map<String, Object> map = expertService.getGuideListForPc(mappingShId, tagId, keyword, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("detail")
    public Object detail(@RequestParam Integer id,@DomainMapping Integer shId){
        ExpertGuideInfo detail = expertService.getGuideDetail(id);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("showDirectoryFields")
    @Operation(summary="获取名录表头/详情字段")
    public Object showDirectoryFields(@DomainMapping Integer mappingShId,@RequestParam Integer location) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFieldsByType(mappingShId, 3, location));
    }

    @GetMapping("searchDirectoryFields")
    @Operation(summary="获取名录搜索条件")
    public Object searchDirectoryFields(@DomainMapping Integer mappingShId) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFields2SearchByType(mappingShId, 3, 2));
    }

    @PostMapping("getExpertDirectory")
    @Operation(summary="获取专家名录")
    public Object getExpertDirectory(@DomainMapping Integer mappingShId, @RequestBody PcExpertSearchBo expertSearchBo) {
        return ResponseUtil.ok(expertService.getExpertListForPc(mappingShId, expertSearchBo));
    }

    @GetMapping("expertDirectoryDetail")
    @Operation(summary="专家名录详情")
    public Object expertDirectoryDetail(@DomainMapping Integer mappingShId, @RequestParam Long expertId) {
        return ResponseUtil.ok(expertService.expertDetailForPc(mappingShId, expertId));
    }

}
