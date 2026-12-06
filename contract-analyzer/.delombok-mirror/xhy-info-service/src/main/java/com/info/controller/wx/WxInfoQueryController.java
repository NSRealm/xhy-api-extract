package com.info.controller.wx;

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
@RequestMapping("${minaCp.name}/wx/${application.prefix}/infoQuery")
public class WxInfoQueryController {

    @Autowired
    private FormClient formClient;
    @Autowired
    private InfoQueryService infoQueryService;

    @GetMapping("conditions")
    @Operation(summary = "获取已配置的搜索条件")
    public Object conditions(@RequestParam(name = "xh_id") Integer shId, @RequestParam Integer infoId) {
        return ResponseUtil.ok(formClient.getConditions(shId, infoId.longValue(), SubjectEnum.INFO_QUERY.getSubjectType()));
    }

    @GetMapping("infoDetail")
    public Object infoDetail(@RequestParam Integer infoId){
        return ResponseUtil.ok(infoQueryService.getById(infoId));
    }

    @PostMapping("searchByCondition")
    @Operation(summary = "动态条件搜索")
    @DesensitizationData
    public Object searchByCondition(@RequestParam(name = "xh_id") Integer shId, @RequestBody List<SearchFieldVo> conditions,
                                    @RequestParam Integer infoId, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(infoQueryService.searchInfoQueryByCondition(shId, conditions, infoId, page, size, false));
    }
}
