package com.shy.pcWeb.controller;

import com.shy.common.annotation.DesensitizationData;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.PcCertSearchBo;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertClassificationFieldService;
import com.shy.db.service.CertService;
import com.shy.db.service.FieldSearchService;
import com.shy.pcWeb.config.anno.DomainMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 官网证书api
 * @createTime 2023年08月17日 15:16:00
 */
@RestController
@RequestMapping("pcWeb/cert")
@Tag(name= "官网证书api")
public class PcCertController {

    @Autowired
    private CertService certService;
    @Autowired
    private FieldSearchService fieldSearchService;
    @Autowired
    private CertClassificationFieldService certClassificationFieldService;

    /**
     * 官网提供的证书查询接口
     */
    @GetMapping("searchCert")
    @Operation(summary="根据证书编号或者身份证号码获取搜索证书")
    public Object searchCert(@RequestParam(required = false)  String certNo,
                             @RequestParam(required = false)  String idCard,
                             @RequestParam(required = false)  String username,
                             @RequestParam(required = false)  String companyName,
                             @RequestParam(required = false, defaultValue = "2")  Integer searchType,
                             @DomainMapping  Integer mappingShId) {
        return ResponseUtil.ok(certService.searchCert(certNo, idCard, mappingShId, companyName, username, searchType, null));
    }

    /**
     * 根据id查询证书信息
     */
    @GetMapping("certDetail")
    @Operation(summary = "证书详情")
    public Object certDetail(@DomainMapping Integer mappingShId, @RequestParam Long memberCertId) {
        return ResponseUtil.ok(certService.getCertDetail(memberCertId, 0L, true));
    }

    /**
     * 可搜索的证书模版/分类
     */
    @GetMapping("enableSearchList")
    @Operation(summary = "可搜索的证书模版/分类",parameters = {
            @Parameter(name = "subjectType", description = "搜索类型 16证书模板 34证书分类")
    })
    public Object enableSearchList(@DomainMapping Integer mappingShId, @RequestParam Integer subjectType) {
        return ResponseUtil.ok(fieldSearchService.getEnableSearchList(mappingShId, subjectType));
    }

    @GetMapping("cert/conditions")
    @Operation(summary = "获取证书/分类已配置的搜索条件")
    public Object conditions(@DomainMapping Integer mappingShId, @RequestParam Long subjectId,@RequestParam Integer subjectType){
        List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(mappingShId, subjectId, subjectType);
        return ResponseUtil.ok(conditions);
    }

    @PostMapping("searchByCondition")
    @Operation(summary="动态条件搜索证书")
    @DesensitizationData
    public Object searchByCondition(@DomainMapping Integer mappingShId, @RequestBody List<SearchFieldVo> conditions,
                                    @RequestParam Long subjectId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> result = certService.searchCertByConditionReturnFields(mappingShId, conditions, subjectId, page, size, false);
        return ResponseUtil.ok(result);
    }

    @PostMapping("searchByClassification")
    @Operation(summary="根据证书分类配置的动态条件搜索证书", parameters = {
            @Parameter(name = "conditions", description = "字段查询条件"),
            @Parameter(name = "subjectId", description = "分类id"),
            @Parameter(name = "certId", description = "证书模板id")
    })
    @DesensitizationData
    public Object searchByClassification(@DomainMapping Integer mappingShId, @RequestBody List<SearchFieldVo> conditions,
                                         @RequestParam Long subjectId, @RequestParam(required = false) Integer certId,
                                         @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> result = certService.searchByClassification(mappingShId, conditions, subjectId, page, size, certId);
        return ResponseUtil.ok(result);
    }

    @GetMapping("searchTemplateByClassification")
    @Operation(summary="根据证书分类获取证书模板", parameters = {
            @Parameter(name = "classificationId", description = "分类id")
    })
    @DesensitizationData
    public ApiResult<List<ZpCert>> searchByClassification(@DomainMapping Integer mappingShId, @RequestParam Integer classificationId) {
        // 只返回「开启查询」的模板：关闭的模板不应出现在分类查询的证书名称下拉里
        // 租户取自域名映射，不信任前端传入的 shId，避免按别的协会的分类 id 拉到其模板
        List<ZpCert> certList = certService.getQueryableCertByClassification(mappingShId, classificationId);
        return ApiResult.ok(certList);
    }

    @GetMapping("classificationFields")
    @Operation(summary = "证书分类查询的列表列定义", parameters = {
            @Parameter(name = "classificationId", description = "分类id")
    })
    public Object classificationFields(@DomainMapping Integer mappingShId, @RequestParam Integer classificationId) {
        return ResponseUtil.ok(certClassificationFieldService.getColumns(mappingShId, classificationId));
    }

    @GetMapping("getCert")
    @Operation(summary="证书模板详情")
    public Object getCert(@DomainMapping Integer mappingShId, @RequestParam Integer certId){
        ZpCert cert = certService.getCertById(certId);
        return ResponseUtil.ok(cert);
    }

    @GetMapping("getDirectoryShowCert")
    @Operation(summary="获取名录展示的证书模板", parameters = {
            @Parameter(name = "type", description = "证书类型 1单位证书 2个人证书，不传则不过滤")
    })
    @DesensitizationData
    public Object getDirectoryShowCert(@DomainMapping Integer mappingShId,
                                       @RequestParam(required = false) Integer type) {
       List<ZpCert> result = certService.getDirectoryShowCert(mappingShId, type);
        return ResponseUtil.ok(result);
    }

    @GetMapping("certPdf")
    @Operation(summary = "获取证书pdf版")
    public Object certPdf(@DomainMapping Integer mappingShId,@RequestParam Long memberCertId){
        String certPdf = certService.getCertPdf(mappingShId, memberCertId);
        return ResponseUtil.ok(certPdf);
    }

    @GetMapping("showCertFields")
    @Operation(summary = "获取名录表头/详情字段")
    public Object showCertFields(@DomainMapping Integer mappingShId, @RequestParam Integer certId, @RequestParam Integer location) {
        return ResponseUtil.ok(certService.showCertFields(mappingShId, certId, location));
    }

    @GetMapping("searchDirectoryFields")
    @Operation(summary="获取名录搜索条件")
    public Object searchDirectoryFields(@DomainMapping Integer mappingShId, @RequestParam Integer certId) {
        return ResponseUtil.ok(certService.searchDirectoryFields(mappingShId, certId));
    }

    @PostMapping("getDirectory")
    @Operation(summary="获取证书名录")
    @DesensitizationData
    public Object getDirectory(@DomainMapping Integer mappingShId, @RequestBody PcCertSearchBo expertSearchBo) {
        Map<String, Object> result = certService.searchCertByConditionReturnFields(mappingShId, expertSearchBo.getSearchCondition(),
                expertSearchBo.getCertId().longValue(), expertSearchBo.getPage(), expertSearchBo.getSize(), true);
        return ResponseUtil.ok(result);
    }

}
