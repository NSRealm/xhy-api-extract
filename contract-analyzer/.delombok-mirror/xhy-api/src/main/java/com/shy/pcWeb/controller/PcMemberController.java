package com.shy.pcWeb.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.MemberService;
import com.shy.db.vo.CompanyListForMap;
import com.shy.db.vo.InternationalMemberCountVo;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description 官网单位列表
 */
@RestController
@RequestMapping("pcWeb/member")
@Tag(name= "官网会员列表")
public class PcMemberController {

    @Resource
    private MemberService memberService;

    @Resource
    private DynamicFieldShowService dynamicFieldShowService;

    @GetMapping("showFields")
    @Operation(summary="获取名录表头")
    public Object showFields(@DomainMapping Integer mappingShId, @RequestParam(defaultValue="1") Integer memberType) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFieldsByType(mappingShId, memberType, 2));
    }

    @GetMapping("searchFields")
    @Operation(summary="获取名录搜索条件")
    public Object searchFields(@DomainMapping Integer mappingShId, @RequestParam(defaultValue="1") Integer memberType) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFields2SearchByType(mappingShId, memberType, 2, true));
    }

    @PostMapping("getMemberList")
    @Operation(summary="获取会员列表")
    public Object getMemberList(@DomainMapping Integer mappingShId, @RequestBody PcMemberSearchBo memberSearchBo) {
        return ResponseUtil.ok(memberService.getMemberListForPc(mappingShId, memberSearchBo));
    }

    /**
     * @param mappingShId             协会ID
     * @param recordId         userId/companyId
     * @param type             1 个人名片  2 单位名片
     */
    @GetMapping("getMemberDetail")
    @Operation(summary="获取会员详情")
    public Object getMemberDetail(@DomainMapping Integer mappingShId, @RequestParam Long recordId,@RequestParam Integer type,@RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.getMemberDetailForPc(mappingShId, recordId, type, memberId));
    }

    @GetMapping("getCompanyMapList")
    @Operation(summary="获取单位地图数据")
    public Object getCompanyMapList(@DomainMapping Integer mappingShId, 
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String companyPhone,
                                  @RequestParam(required = false) String companyType,
                                  @RequestParam(required = false) String workPlace,
                                  @RequestParam(required = false) Integer branchId,
                                  @RequestParam(required = false) List<Integer> industryIds,
                                  @RequestParam(required = false) List<Integer> tagIds,
                                  @RequestParam(required = false) List<Integer> regionCodes) {
        CompanyMapSearchBo searchBo = new CompanyMapSearchBo();
        searchBo.setShId(mappingShId);
        searchBo.setKeyword(keyword);
        searchBo.setCompanyPhone(companyPhone);
        searchBo.setCompanyType(companyType);
        searchBo.setWorkPlace(workPlace);
        searchBo.setBranchId(branchId);
        searchBo.setIndustryIds(industryIds);
        searchBo.setTagIds(tagIds);
        searchBo.setRegionCodes(regionCodes);
        
        List<CompanyListForMap> list = memberService.getCompanyListForMap(searchBo);
        return ResponseUtil.ok(list);
    }

    @GetMapping("getInternationalMemberCount")
    @Operation(summary = "按国际代码统计单位会员数量")
    public Object getInternationalMemberCount(@DomainMapping Integer mappingShId) {
        List<InternationalMemberCountVo> list = memberService.countCompanyMemberByInternationalCode(mappingShId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("getInternationalMemberList")
    @Operation(summary = "按国际代码分页查询单位会员列表")
    public Object getInternationalMemberList(@DomainMapping Integer mappingShId,
                                            @RequestParam String internationalCode,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(memberService.getInternationalMemberListForPc(mappingShId, internationalCode, page, size));
    }

}
