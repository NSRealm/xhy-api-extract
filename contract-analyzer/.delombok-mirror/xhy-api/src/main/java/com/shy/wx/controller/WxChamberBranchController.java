package com.shy.wx.controller;


import com.shy.common.annotation.DesensitizationData;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ChamberAuditService;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.UserIndustryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("${minaCp.name}/wx/chamberBranch")
@Tag(name= "入驻商会api")
@RestController
public class WxChamberBranchController {
    @Autowired
    private ChamberAuditService auditService;
    @Resource
    private UserIndustryService userIndustryService;

    @Resource
    private ClassificationService classificationService;

    @GetMapping("list")
    @Operation(summary="获取入驻商会列表")
    public Object getSettledInList(Integer parentId, Integer sonId, Integer shId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(auditService.getBranchList(parentId, sonId, shId, page, size));
    }

    @GetMapping("/companyInfoList")
    @DesensitizationData
    public Object companyInfoList(@RequestParam Integer shId, String companyName, String tagName, @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = userIndustryService.companyInfoList(shId, companyName, tagName, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getBranchClassList")
    @Operation(summary="获取入驻商会标签列表")
    public Object getBranchClassList(@RequestParam Integer shId, Integer type, Integer parentId,
                                     @RequestParam(value = "1") Integer page, @RequestParam(defaultValue = "100") Integer limit) {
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
