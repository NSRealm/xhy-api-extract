package com.shy.common.client;

import com.shy.common.bo.*;
import com.shy.common.dto.*;
import com.shy.common.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-api", contextId = "formClient",path = "/server/form")
public interface FormClient {


    @PostMapping("createForm")
    Long createForm(@RequestParam Integer shId, @RequestParam Integer pageShowStyle, @RequestParam String title);

    @PostMapping("createFormByBo")
    Long createFormByBo(@RequestBody FormBo formBo);

    @PostMapping("createPageByBo")
    Long createPageByBo(@RequestBody FormPageBo pageBo);

    @PostMapping("upsertFieldByBo")
    Long upsertFieldByBo(@RequestBody FormFieldBo fieldBo);

    @PostMapping("addScoreForm")
    Long addScoreForm(@RequestParam Integer shId, @RequestParam String title);

    @GetMapping("getFields")
    List<FormFieldBo> getFields(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Boolean onlyShow);

    @PostMapping("checkKeyWord")
    List<SearchFieldVo> checkKeyWord(@RequestParam Integer shId, @RequestBody List<SearchFieldVo> conditions, @RequestParam Long subjectId, @RequestParam Integer subjectType);

    @GetMapping("getConditions")
    List<FieldSearchConditionBo> getConditions(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType);

    @GetMapping("findAllQuestions")
    List<FormFieldBo> findAllQuestions(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam(required = false) Boolean onShow);

    @PostMapping("getFieldListByIds")
    List<FormFieldBo> getFieldListByIds(@RequestBody BigIdsDto fieldIds);

    @PostMapping("saveAnswers")
    FormResult saveAnswers(@RequestBody List<FormPageBo> pageBos, @RequestParam Long recordId, @RequestParam Long formId, @RequestParam Long userId);

    @PostMapping("saveSimpleAnswers")
    Integer saveSimpleAnswers(@RequestBody PageFieldBo pageFieldBo);

    /**
     * 拿申报信息表单不要使用此方法！！！
     * 4.10.0新增了表单根据申报类型分类，使用com.declare.service.impl.DeclarationFormServiceImpl#pageWithAnswer获取对应类型的表单
     */
    @GetMapping("findByRecordId")
    List<FormPageBo> findByRecordId(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long recordId, @RequestParam Boolean onlyShow);

    @PostMapping("findByRecordIds")
    List<FormPageBo> findByRecordIds(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody List<Long> recordIds, @RequestParam Boolean onlyShow);

    @PostMapping("initDeclareForm")
    Long initDeclareForm(@RequestParam Integer shId, @RequestParam Integer declarationSubject);

    @PostMapping("copyDecForm")
    FormCopyResultDto copyDecForm(@RequestParam Integer shId, @RequestParam Long formId);

    @PostMapping("remapPageScoreCategory")
    void remapPageScoreCategory(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody Map<Long, Long> categoryIdMap);

    @GetMapping("getPageList")
    List<FormPageBo> getPageList(@RequestParam Integer shId, @RequestParam Long formId);


    @PostMapping("updatePageDeleted")
    void updatePageDeleted(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Boolean deleted);

    @GetMapping("findFieldByProperty")
    FormFieldBo findFieldByProperty(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam String fieldProperty);

    @PostMapping("updateDocTemplate")
    void updateDocTemplate(@RequestParam Long formId, @RequestParam(required = false) String docTemplate);

    @GetMapping("getDocTemplate")
    String getDocTemplate(@RequestParam Long formId);

    @PostMapping("updateSingleFieldAns")
    FormFieldBo updateSingleFieldAns(@RequestBody SingleFieldAnswer fieldAnswer);

    @PostMapping("upsertSingleFieldAns")
    FormFieldBo upsertSingleFieldAns(@RequestBody SingleFieldAnswer fieldAnswer);

    @PostMapping("searchRecord")
    List<Long> searchRecord(@RequestBody FormSearchBo formSearchBo);

    @PostMapping("getFieldAnswers")
    Map<Long, Map<Long, List<FormAnswerItem>>> getFieldAnswers(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody List<Long> recordIds);

    @PostMapping("getMergedSubFormFieldAnswers")
    Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(@RequestParam Integer shId, @RequestParam Long refFormId, @RequestBody List<Long> recordIds);

    @GetMapping("getListColumns")
    List<ListColumnBo> getListColumns(@RequestParam Integer shId, @RequestParam Integer subType, @RequestParam Integer listType, @RequestParam Long subjectId);

    @GetMapping("findFieldByBzType")
    List<FormFieldBo> findFieldByBzType(@RequestParam Integer shId, @RequestParam List<Long> formIds, @RequestParam List<String> bzType);

    @PostMapping("copyFormAnswer")
    Boolean copyFormAnswer(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long originRecordId, @RequestParam Long recordId);

    /** 复制答案但跳过流程节点页（材料补充等补录内容不随复制带走） */
    @PostMapping("copyFormAnswerWithoutNodePages")
    Boolean copyFormAnswerWithoutNodePages(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long originRecordId, @RequestParam Long recordId);

    @GetMapping("getStatFields")
    List<FormFieldBo> getStatFields(@RequestParam Integer shId, @RequestParam Long formId);

    @PostMapping("fieldStat")
    List<FieldStatVo> fieldStat(@RequestBody FieldStatDto statDto);

    @GetMapping("getPageById")
    FormPageBo getPageById(@RequestParam Long pageId);

    @PostMapping("getPageByIds")
    List<FormPageBo> getPageByIds(@RequestParam List<Long> pageIds);

    @Operation(summary = "复制表单页")
    @GetMapping("copyPage")
    Long copyPage(@RequestParam Long pageId, @RequestParam Boolean isSubPage);

    @Operation(summary = "开启表单页按类型分页标识")
    @GetMapping("setPageSplitByType")
    Object setPageSplitByType(@RequestParam Long pageId, @RequestParam Boolean splitByType);

    @PostMapping("/deletePage")
    @Operation(summary="删除一页的tab配置")
    Object deletePageConfig(@RequestParam Long pageId);

    @PostMapping("/updatePage")
    @Operation(summary="修改每页的tab配置")
    Object updatePageConfig(@RequestBody FormPageBo page);

    @Operation(summary = "填充自动计算字段答案")
    @PostMapping("/fillAutoCalFieldAns")
    List<FormFieldBo> fillAutoCalFieldAns(@RequestBody AutoCalFieldDto autoCalFieldDto);

    @Operation(summary = "根据recordId删除表单答案")
    @PostMapping("/deleteAnswerByRecordId")
    boolean deleteAnswerByRecordId(@RequestParam Integer shId, @RequestParam Long recordId, @RequestParam Long formId);

    @GetMapping("getGlobalFormPool")
    GlobalFormPoolDto getGlobalFormPool(@RequestParam Integer shId);

    @PostMapping("updateFieldMapping")
    void updateFieldMapping(@RequestBody FormFieldBo field);
}
