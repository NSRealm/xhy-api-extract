package com.shy.pcWeb.controller;

import com.shy.db.service.MemberCompanyService;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.CompanyService;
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
 * @Description 官网单位列表
 */
@RestController
@RequestMapping("pcWeb/company")
@Tag(name= "官网单位列表")
public class PcCompanyController {


    private final CompanyService companyService;

    private final MemberCompanyService MemberCompanyService;

    public PcCompanyController(CompanyService companyService, MemberCompanyService MemberCompanyService) {
        this.companyService = companyService;
        this.MemberCompanyService = MemberCompanyService;
    }

    @GetMapping("getJobCompany")
    @Operation(summary="获取对应职务的单位列表 -- 首页模板使用，返回树形结构")
    public Object getJobCompany( @DomainMapping Integer mappingShId, @RequestParam(defaultValue = "10") Integer pageSize, String filterField) {
        return ResponseUtil.ok(MemberCompanyService.getJobCompany(mappingShId, pageSize, filterField));
    }

    @GetMapping("getRoleCompany")
    @Operation(summary="按角色分组的单位列表 -- 首页模板使用，返回树形结构")
    public Object getRoleCompany(@DomainMapping Integer mappingShId, @RequestParam(defaultValue = "10") Integer pageSize, String filterField) {
        return ResponseUtil.ok(MemberCompanyService.getRoleCompany(mappingShId, pageSize, filterField));
    }

    @GetMapping("getIndustryCompany")
    @Operation(summary = "获取行业单位列表 -- 首页模板使用，返回树形结构")
    public Object getIndustryCompany(@DomainMapping Integer mappingShId, @RequestParam(defaultValue = "10") Integer pageSize, String filterField, boolean isMember) {
        return ResponseUtil.ok(MemberCompanyService.getIndustryCompany(mappingShId, pageSize, filterField, isMember));
    }

    @GetMapping("getMemberCompany")
    @Operation(summary = "获取会员单位列表 -- 首页模板使用，返回树形结构")
    public Object getMemberCompany(@DomainMapping Integer mappingShId, @RequestParam(defaultValue = "10") Integer pageSize, String filterField) {
        return ResponseUtil.ok(MemberCompanyService.getMemberCompany(mappingShId, pageSize, filterField));
    }

    @GetMapping("getJobList")
    @Operation(summary="菜单栏--获取有单位数据的职务列表")
    public Object getJobList( @DomainMapping Integer mappingShId) {
        List<TKJob> jobs = MemberCompanyService.getJobList(mappingShId);
        return ResponseUtil.ok(jobs);
    }

    @GetMapping("getIndustryList")
    @Operation(summary="菜单栏--获取行业分类")
    public Object getIndustryList( @DomainMapping Integer mappingShId) {
        List<XhyClassification> tagList = MemberCompanyService.getUsedTags(mappingShId);
        return ResponseUtil.ok(tagList);
    }

    @GetMapping("getMemberIndustry")
    @Operation(summary="菜单栏--获取会员单位的行业列表")
    public Object getMemberIndustry( @DomainMapping Integer mappingShId) {
        return ResponseUtil.ok(MemberCompanyService.getMemberIndustry(mappingShId));
    }

    @GetMapping("getCompanyList")
    @Operation(summary="菜单栏--企业库-包含非会员")
    public Object getCompanyList( @DomainMapping Integer mappingShId,
                                  @RequestParam(defaultValue = "0") Integer industryId,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> map = MemberCompanyService.getCompanyListByIndustryId(mappingShId, industryId, pageNum, pageSize);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getMemberCompanyByIndustry")
    @Operation(summary="菜单栏--获取某个行业的会员单位列表")
    public Object getMemberCompanyByIndustry( @DomainMapping Integer mappingShId,
                                               Integer industryId,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(MemberCompanyService.getMemberCompanyByIndustry(mappingShId, industryId, pageNum, pageSize));
    }


    @GetMapping("getCompanyByJob")
    @Operation(summary="菜单栏--获取某个职务的会员单位列表")
    public Object getCompanyByJob( @DomainMapping Integer mappingShId,
                                              Integer jobId,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(MemberCompanyService.getCompanyByJob(mappingShId, jobId, pageNum, pageSize));
    }

    @GetMapping("getCompanyByRole")
    @Operation(summary="菜单栏--获取某个角色等级的会员单位列表")
    public Object getCompanyByRole( @DomainMapping Integer mappingShId,
                                   Integer roleCode,
                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(MemberCompanyService.getCompanyByRole(mappingShId, roleCode, pageNum, pageSize));
    }


}
