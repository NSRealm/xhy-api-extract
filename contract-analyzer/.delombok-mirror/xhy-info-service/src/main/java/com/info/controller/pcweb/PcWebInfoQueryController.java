package com.info.controller.pcweb;

import com.info.config.anno.DomainMapping;
import com.info.service.InfoQueryService;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.client.FormClient;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月28日 11:02:00
 */
@RestController
@RequestMapping("pcWeb/${application.prefix}/infoQuery")
public class PcWebInfoQueryController {

    @Autowired
    private FormClient formClient;
    @Autowired
    private InfoQueryService infoQueryService;

    @GetMapping("infoDetail")
    public Object infoDetail(@DomainMapping Integer mappingShId, @RequestParam Integer infoId){
        return ResponseUtil.ok(infoQueryService.getById(infoId));
    }

    @GetMapping("conditions")
    @Operation(summary = "获取已配置的搜索条件")
    public Object conditions(@DomainMapping Integer mappingShId, @RequestParam Integer infoId){
        return ResponseUtil.ok(formClient.getConditions(mappingShId, infoId.longValue(), SubjectEnum.INFO_QUERY.getSubjectType()));
    }

    @PostMapping("searchByCondition")
    @Operation(summary="动态条件搜索")
    @DesensitizationData
    public Object searchByCondition(@DomainMapping Integer mappingShId,@RequestBody List<SearchFieldVo> conditions,
                                    @RequestParam Integer infoId, @RequestParam Integer page,
                                    @RequestParam Integer size) {
        return ResponseUtil.ok(infoQueryService.searchInfoQueryByCondition(mappingShId, conditions, infoId, page, size, false));
    }
}
