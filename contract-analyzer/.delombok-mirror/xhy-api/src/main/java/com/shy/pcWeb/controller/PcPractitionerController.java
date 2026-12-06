package com.shy.pcWeb.controller;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyFieldSearchCondition;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.service.FieldSearchService;
import com.shy.db.service.PractitionerService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 18:04:00
 */
@RestController
@RequestMapping("pcWeb/practitioner")
@Tag(name= "从业人员api-pc")
public class PcPractitionerController {

    @Autowired
    private PractitionerService practitionerService;
    @Autowired
    private FieldSearchService fieldSearchService;

    @GetMapping("typeList")
    @Operation(summary = "从业类型列表")
    public Object typeList(@DomainMapping Integer shId, @RequestParam(defaultValue = "1")Integer subjectType){
        List<ActorTypeResp> typeList = practitionerService.getTypeList(shId, subjectType);
        return ResponseUtil.ok(typeList);
    }

    @GetMapping("registrationTypes")
    @Operation(summary = "登记类别列表")
    public Object registrationTypes(@DomainMapping Integer shId, @RequestParam Long practitionerType) {
        List<FormOption> registrationTypes = practitionerService.getRegistrationTypes(shId, practitionerType);
        return ResponseUtil.ok(registrationTypes);
    }

    @GetMapping("showRegistrationNo")
    @Operation(summary = "是否展示登记编号字段")
    public Object showRegistrationNo(@DomainMapping Integer shId, @RequestParam Long practitionerType) {
        Boolean showRegistrationNo = practitionerService.showRegistrationNo(shId, practitionerType);
        return ResponseUtil.ok(showRegistrationNo);
    }

    @GetMapping("conditions")
    @Operation(summary = "获取已配置的搜索条件")
    public Object conditions(@DomainMapping Integer shId,@RequestParam Long practitionerType){
        List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(shId, practitionerType, SubjectEnum.PRACTITIONER_USER.getSubjectType());
        return ResponseUtil.ok(conditions);
    }

    @PostMapping("searchByCondition")
    @Operation(summary = "从业人员动态条件查询")
    public Object searchByCondition(@RequestBody(required = false) List<SearchFieldVo> conditions, @RequestParam Long practitionerType, @RequestParam Integer page,
                                    @RequestParam Integer size, @DomainMapping Integer shId){
        return ResponseUtil.ok(practitionerService.searchPractitionerByCondition(shId, practitionerType, conditions, page, size, true));
    }

    @GetMapping("searchResultDetail")
    @Operation(summary = "某条搜索结果详情")
    public Object searchResultDetail(@RequestParam Long practitionerId, @DomainMapping Integer shId){
        return ResponseUtil.ok(practitionerService.getPractitionerRegistrationDetail(shId, practitionerId));
    }

    @GetMapping("getRegistrationByPractitionerId")
    @Operation(summary = "查询从业人员的登记记录")
    public Object getRegistrationByPractitionerId(@DomainMapping Integer shId, @RequestParam Long practitionerId){
        return ResponseUtil.ok(practitionerService.getRegistrationByPractitionerId(shId, practitionerId));
    }


    @GetMapping("searchCompanyPractitioner")
    @Operation(summary = "从业机构查询")
    public Object searchCompanyPractitioner(@RequestParam String companyName,@DomainMapping Integer shId){
        List<PractitionerInfo> practitionerInfos = practitionerService.searchCompanyPractitioner(shId, companyName);
        return ResponseUtil.ok(practitionerInfos);
    }

    @GetMapping("directorySearchFields")
    @Operation(summary = "从业名录-对外搜索字段配置（来自\"名片名录设置-名录设置\"location=4）")
    public Object directorySearchFields(@DomainMapping Integer shId,
                                        @RequestParam Long practitionerType,
                                        @RequestParam(required = false) Integer subjectType) {
        // subjectType 入参仅做路由兼容保留，实际以"名片名录设置-名录设置"（location=4）数据为准
        List<SearchFieldVo> fields = practitionerService.getPractitionerDirectorySearchFields(shId, practitionerType);
        return ResponseUtil.ok(fields);
    }

    @PostMapping("directoryList")
    @Operation(summary = "从业名录-列表查询（location=4 输出 formAnswers，支持空条件）")
    public Object directoryList(@RequestBody(required = false) List<SearchFieldVo> conditions,
                                @RequestParam Long practitionerType,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size,
                                @DomainMapping Integer shId) {
        return ResponseUtil.ok(practitionerService.searchPractitionerDirectory(shId, practitionerType, conditions, page, size));
    }

    @GetMapping("directoryDetail")
    @Operation(summary = "从业名录-名片详情（字段按\"名片名录设置-名片详情\"location=3 过滤）")
    public Object directoryDetail(@DomainMapping Integer shId, @RequestParam Long practitionerId) {
        PractitionerFormDto detail = practitionerService.getPractitionerCardDetail(shId, practitionerId);
        return ResponseUtil.ok(detail);
    }

}
