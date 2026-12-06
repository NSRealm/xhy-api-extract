package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpCompanyShow;
import com.shy.db.entity.ZpMemberServiceType;
import com.shy.db.service.CompanyShowService;
import com.shy.db.service.MemberServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/19
 */
@RestController
@RequestMapping("${minaCp.name}/wx/companyShow")
public class WxCompanyShowController {

    @Autowired
    private CompanyShowService companyShowService;

    @Autowired
    private MemberServiceService memberServiceService;

    @GetMapping("serviceTypes")
    public Object serviceTypes(@RequestParam Integer shId, @RequestParam(defaultValue = "2") Integer type) {
        List<ZpMemberServiceType> typeList = memberServiceService.getTypeList(shId, type, true);
        return ResponseUtil.ok(typeList);
    }

    @GetMapping("list")
    public Object list(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page, Integer serviceTypeId,
                       String keyword, @RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "1") Integer type,
                       Integer classificationId) {
        Map<String, Object> list = companyShowService.getList(shId, keyword, 2, page, size, type, serviceTypeId, classificationId);
        return ResponseUtil.ok(list);
    }

    @PostMapping("create")
    @Idempotent
    public Object create(@RequestBody @Validated ZpCompanyShow companyShow) {
        companyShowService.insert(companyShow);
        return ResponseUtil.ok();
    }

    @GetMapping("detail")
    public Object list(@RequestParam Integer id) {
        ZpCompanyShow companyShow = companyShowService.getDetail(id);
        return ResponseUtil.ok(companyShow);
    }

    @GetMapping("getTypeWithUsed")
    public ApiResult<List<XhyClassification>> getTypeWithUsed(@RequestParam Integer shId) {
        return ApiResult.ok(companyShowService.getTypeListWithUsed(shId));
    }
}
