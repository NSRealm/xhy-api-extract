package com.shy.server;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.*;
import com.shy.common.dto.*;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.export.excel.exp.FormExportUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.Valid;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.FieldSearchService;
import com.shy.db.service.FormService;
import com.shy.db.service.ListColumnConfigService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/server/form")
public class FormServer {

    @Autowired
    private FormService formService;
    @Resource
    private FieldSearchService fieldSearchService;
    @Resource
    private EntityTrans entityTrans;
    @Resource
    private ListColumnConfigService listColumnConfigService;

    @PostMapping("/fillAutoCalFieldAns")
    public List<FormFieldBo> fillAutoCalFieldAns(@RequestBody AutoCalFieldDto autoCalFieldDto){
        return formService.fillAutoCalFieldAns(autoCalFieldDto);
    }

    @Operation(summary = "根据recordId删除表单答案")
    @PostMapping("/deleteAnswerByRecordId")
    boolean deleteAnswerByRecordId(@RequestParam Integer shId, @RequestParam Long recordId, @RequestParam Long formId){
        formService.deleteAnswer(recordId, formId);
        return true;
    }

    @GetMapping("getGlobalFormPool")
    public GlobalFormPoolDto getGlobalFormPool(@RequestParam Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        GlobalFormPoolDto dto = new GlobalFormPoolDto();
        if (formConfig != null) {
            dto.setCompanyPool(formConfig.getCompanyPool());
            dto.setUserPool(formConfig.getUserPool());
            dto.setMemberPool(formConfig.getMemberPool());
        }
        return dto;
    }

    @PostMapping("updateFieldMapping")
    public void updateFieldMapping(@RequestBody FormFieldBo field) {
        AssertUtils.error(field == null || field.getId() == null, "字段id不能为空");
        XhyFormField update = new XhyFormField();
        update.setId(field.getId());
        update.setFieldProperty(field.getFieldProperty() == null ? "" : field.getFieldProperty());
        update.setRefId(field.getRefId() == null ? -1L : field.getRefId());
        formService.updateField(update);
    }

    @GetMapping("getStatFields")
    public List<FormFieldBo> getStatFields(@RequestParam Integer shId, @RequestParam Long formId){
        return formService.getStatFields(shId, formId);
    }

    @PostMapping("fieldStat")
    public List<FieldStatVo> fieldStat(@RequestBody FieldStatDto statDto){
        return formService.fieldStat(statDto);
    }

    @PostMapping("copyFormAnswer")
    public Boolean copyFormAnswer(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long originRecordId, @RequestParam Long recordId){
        formService.copyFormAnswer(shId, formId, originRecordId, recordId);
        return true;
    }

    /** 复制答案但跳过流程节点页（材料补充等补录内容不随复制带走） */
    @PostMapping("copyFormAnswerWithoutNodePages")
    public Boolean copyFormAnswerWithoutNodePages(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Long originRecordId, @RequestParam Long recordId){
        formService.copyFormAnswerWithoutNodePages(shId, formId, originRecordId, recordId);
        return true;
    }

    @PostMapping("/getApplyDocByForm")
    public String getApplyDocByForm(@RequestBody FormDocExportDto docExportDto) {
        return formService.exportFormDocByTemplate(docExportDto);
    }

    @GetMapping("/getDocTemplate")
    public String getDocTemplate(@RequestParam Long formId) {
        return formService.getDocTemplate(formId);
    }

    @GetMapping("/findAllQuestions")
    public List<FormFieldBo> findAllQuestions(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam(defaultValue = "false") Boolean onShow) {
        List<XhyFormField> questions = formService.getFields(shId, formId, onShow);
        List<XhyFormPage> pageList = formService.getPageList(shId, formId);
        Map<Long, Integer> flagMap = pageList.stream().filter(e -> e.getFlag() != null).collect(Collectors.toMap(XhyFormPage::getId, XhyFormPage::getFlag));
        List<FormFieldBo> list = entityTrans.listTrans(questions, FormFieldBo.class);
        list.forEach(e -> e.setFlag(flagMap.get(e.getPageId())));
        return list;
    }

    @PostMapping("/getFieldListByIds")
    public List<XhyFormField> getFieldListByIds(@RequestBody BigIdsDto dto) {
        return formService.getFieldListByIds(dto.getFieldIds());
    }

    @PostMapping("/saveAnswers")
    public FormResult saveAnswers(@RequestBody List<FormPageBo> pageBos, @RequestParam Long recordId, @RequestParam Long formId, @RequestParam Long userId) {
        FormBo formBo = new FormBo(pageBos, formId, recordId, userId);
        formService.saveAnswer(formBo);
        return formBo.toResult();
    }

    @PostMapping("saveSimpleAnswers")
    public Integer saveSimpleAnswers(@RequestBody PageFieldBo pageFieldBo){
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        BeanUtils.copyProperties(pageFieldBo, formAnswer);
        formAnswer.setAnswers(pageFieldBo.getFields());
        formService.saveAnswers(formAnswer, false);
        return 1;
    }

    @GetMapping("/findByRecordId")
    public List<FormPageBo> findByRecordId(@RequestParam Integer shId, @RequestParam Long formId, Long recordId, @RequestParam Boolean onlyShow) {
        return formService.getPagesWithAnswer(shId, formId, recordId, onlyShow);
    }

    @PostMapping("/findByRecordIds")
    public List<FormPageBo> findByRecordIds(@RequestParam Integer shId, @RequestParam Long formId,
                                           @RequestBody(required = false) List<Long> recordIds, @RequestParam Boolean onlyShow) {
        return formService.getPagesWithAnswer(shId, formId, recordIds, onlyShow, false);
    }

    @PostMapping("/formExportData")
    public FormExportResult formExportData(@RequestBody FormExportDto requestDto) {
        FormExportResult result = formService.formExportDataByPage(requestDto);
        // data 里的手写签名等图片单元格是 byte[]，跨服务走 Feign 时被 Jackson 序列化成 base64 字符串，
        // 调用方反序列化为 List<List<Object>> 后类型已丢，写进 Excel 就是一串 base64 文本。
        // 这里先在本服务内渲染成 xlsx 字节（bytes 是 byte[] 字段，能被正确还原），调用方直接用 bytes。
        if (CollUtil.isNotEmpty(result.getData()) && !result.isNeedAttachments()
                && result.getData().stream().flatMap(List::stream).anyMatch(cell -> cell instanceof byte[])) {
            byte[] excelBytes = FormExportUtils.writeFormExcel(result);
            if (excelBytes != null && excelBytes.length > 0) {
                result.setBytes(excelBytes);
                result.setData(null);
            }
        }
        return result;
    }

    @PostMapping("/initDeclareForm")
    public Long initDeclareForm(@RequestParam Integer shId, @RequestParam Integer declarationSubject) {
        return formService.initDeclareForm(shId, declarationSubject);
    }

    @PostMapping("/updateDocTemplate")
    public void updateDocTemplate(@RequestParam Long formId, String docTemplate) {
        formService.uploadDocTemplate(formId, docTemplate);
    }

    @PostMapping("/copyDecForm")
    public FormCopyResultDto copyDecForm(@RequestParam Integer shId, @RequestParam Long formId) {
        return formService.copyDecForm(shId, formId);
    }

    @PostMapping("/remapPageScoreCategory")
    public void remapPageScoreCategory(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody Map<Long, Long> categoryIdMap) {
        formService.remapPageScoreCategory(shId, formId, categoryIdMap);
    }

    @GetMapping("/getPageList")
    public List<XhyFormPage> getPageList(@RequestParam Integer shId, @RequestParam Long formId) {
        return formService.getPageList(shId, formId);
    }


    @GetMapping("/findFieldByProperty")
    public XhyFormField findFieldByProperty(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam String fieldProperty) {
        return formService.getFieldByProperty(shId, formId, fieldProperty);
    }

    @PostMapping("updateSingleFieldAns")
    public XhyFormField updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        return formService.upsertSingleFieldAnswer(fieldAnswer);
    }

    @PostMapping("searchRecord")
    public List<Long> searchRecord(@RequestBody FormSearchBo formSearchBo) {
        return formService.searchRecord(formSearchBo.getShId(), formSearchBo.getFormId(), formSearchBo.getSearchCondition(), formSearchBo.getThrowException());
    }

    @PostMapping("getFieldAnswers")
    public Map<Long, Map<Long, List<FormAnswerItem>>> getFieldAnswers(@RequestParam Integer shId, @RequestParam Long formId, @RequestBody List<Long> recordIds) {
        return formService.getFieldAnswers(shId, formId, recordIds);
    }

    @PostMapping("getMergedSubFormFieldAnswers")
    public Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(@RequestParam Integer shId, @RequestParam Long refFormId, @RequestBody List<Long> recordIds) {
        return formService.getMergedSubFormFieldAnswers(shId, refFormId, recordIds);
    }

    @PostMapping("createForm")
    public Long createForm(@RequestParam Integer shId, @RequestParam Integer pageShowStyle, @RequestParam String title){
        return formService.createForm(shId, pageShowStyle, title);
    }

    @PostMapping("createFormByBo")
    public Long createFormByBo(@RequestBody @Validated(Valid.Create.class) FormBo formBo){
        return formService.createForm(formBo);
    }

    @PostMapping("createPageByBo")
    public Long createPageByBo(@RequestBody @Validated(Valid.Create.class) FormPageBo pageBo){
        return formService.addPage(pageBo);
    }

    @PostMapping("upsertFieldByBo")
    public Long upsertFieldByBo(@RequestBody @Validated(Valid.Create.class) FormFieldBo fieldBo){
        return formService.upsertField(fieldBo);
    }

    @PostMapping("addScoreForm")
    public Long addScoreForm(@RequestParam Integer shId, @RequestParam String title){
        return formService.createProcessForm(shId, 3, title);
    }


    @GetMapping("getFields")
    public List<XhyFormField> getFields(@RequestParam Integer shId, @RequestParam Long formId, @RequestParam Boolean onlyShow){
        return formService.getFields(shId, formId, onlyShow);
    }

    @PostMapping("checkKeyWord")
    public List<SearchFieldVo> checkKeyWord(@RequestParam Integer shId, @RequestBody List<SearchFieldVo> conditions, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        return fieldSearchService.checkKeyWord(shId, conditions, subjectId, subjectType, false);
    }

    @GetMapping("getConditions")
    public List<FieldSearchConditionBo> getConditions(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam Integer subjectType) {
        return fieldSearchService.getConditions(shId, subjectId, subjectType);
    }

    @GetMapping("getListColumns")
    @Operation(summary = "获取列表的列配置")
    public Object getListColumns(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Long subjectId
            , @RequestParam(defaultValue = "1") Integer listType, @RequestParam(defaultValue = "0") Integer subType) {
        return listColumnConfigService.getListColumns(shId, subType, listType, subjectId);
    }

    @GetMapping("findFieldByBzType")
    public List<XhyFormField> findFieldByBzType(@RequestParam Integer shId, @RequestParam List<Long> formIds, @RequestParam List<String> bzType){
        return formService.findFieldByBzType(shId, formIds, bzType);
    }

    @GetMapping("getPageById")
    public XhyFormPage getPageById(@RequestParam Long pageId){
        return formService.getPageById(pageId);
    }

    @PostMapping("getPageByIds")
    public List<XhyFormPage> getPageByIds(@RequestParam List<Long> pageIds){
        return formService.getPageByIds(pageIds);
    }

    @Operation(summary = "复制表单页")
    @GetMapping("copyPage")
    public Long copyPage(@RequestParam Long pageId, @RequestParam Boolean isSubPage){
        return formService.copyPage(pageId, isSubPage);
    }

    @Operation(summary = "开启表单页按类型分页标识")
    @GetMapping("setPageSplitByType")
    public void setPageSplitByType(@RequestParam Long pageId, @RequestParam Boolean splitByType){
        XhyFormPage page = formService.getPageById(pageId);
        AssertUtils.error(page == null, "表单页不存在！");
        page.setSplitByType(splitByType);
        formService.updatePage(page);
    }

    @PostMapping("/addPage")
    @Operation(summary="新增一页的tab配置")
    public void addPageConfig(@Validated(Valid.Create.class) @RequestBody XhyFormPage pageConfig) {
        formService.addPage(pageConfig);
    }

    @PostMapping("/deletePage")
    @Operation(summary="删除一页的tab配置")
    public void deletePageConfig(@RequestParam Long pageId) {
        formService.deletePage(pageId);
    }

    @PostMapping("/updatePage")
    @Operation(summary="修改每页的tab配置")
    public void updatePageConfig(@Validated(Valid.Update.class) @RequestBody XhyFormPage page) {
        formService.updatePage(page);
    }

}
