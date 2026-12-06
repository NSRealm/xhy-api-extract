package com.shy.db.service;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.bo.*;
import com.shy.common.dto.*;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.vo.CalculatedFieldVo;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.FormStatSearchBo;
import com.shy.db.entity.*;
import com.shy.db.vo.FormStatRespVo;
import com.shy.db.vo.FormStatSearchVo;
import com.shy.db.vo.QuestionVo;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lxl
 * @Description
 * @createTime 2024年04月29日 09:42:00
 */
public interface FormService {

    Long createForm(Integer shId, Integer pageShowStyle, String title);

    Long createForm(FormBo formBo);

    void batchInsertField(List<XhyFormField> fieldList);

    void batchInsertPage(List<XhyFormPage> pageList);

    void batchInsertForm(List<XhyForm> formList);

    List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow);

    List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign);

    Long initForm(Integer shId, SubjectEnum subjectType, Integer pageShowStyle);

    /**
     * 只读地取产品库表单 id，不触发初始化；列表、列设置、筛选配置等读接口用它。
     *
     * @param shId 协会id
     * @return 未初始化时返回 null
     */
    Long getProductFormId(Integer shId);

    List<XhyStaticFormField> getStaticField(SubjectEnum subjectType);

    XhyForm getForm(Long formId);

    /**
     * 管理端按主键操作表单前，先按 id + sh_id 校验归属，避免跨协会改删。
     */
    void assertFormTenant(Long formId, Integer shId);

    void assertFieldTenant(Long fieldId, Integer shId);

    void assertPageTenant(Long pageId, Integer shId);

    void assertAnswerTenant(Long answerId, Integer shId);

    void assertApplyFieldTenant(Long fieldId, Integer shId);

    void assertFormStatTenant(Integer id, Integer shId);

    Long copyForm(Long formId, String title);

    /**
     * 复制表单，并且替换特殊页的字段为指定表单
     * @param formId 原表单
     * @param title 表单名
     * @param flag 特殊页标识
     * @param replaceForm 需要塞到特殊页的表单id
     * @return
     */
    Long copyForm(Long formId, String title, Integer flag, Long replaceForm);

    Long initDeclareForm(Integer shId, Integer declarationSubject);

    List<XhyFormField> getJumpFields(Integer shId, Long fieldId);

    /**
     * 根据当前作答，算出未触发（前端不展示）的跳题字段 id。
     * 未出现在任何选项跳题配置上的字段视为始终展示。
     */
    Set<Long> getUntriggeredJumpFieldIds(Collection<XhyFormField> fields, Map<Long, FormFieldBo> answerByFieldId);

    void upsertField(XhyFormField formField);

    Long upsertField(FormFieldBo fieldBo);

    void deleteField(Long id);

    List<XhyFormPage> getPageList(Integer shId, Long formId);

    void addPage(XhyFormPage pageConfig);

    Long addPage(FormPageBo pageBo);

    void deletePage(Long pageId);

    void updatePage(XhyFormPage page);

    FormCopyResultDto copyDecForm(Integer shId, Long formId);

    /**
     * 按映射关系更新表单页所属评分模块
     */
    void remapPageScoreCategory(Integer shId, Long formId, Map<Long, Long> categoryIdMap);

    Map<Long, List<XhyFormAnswer>> getAnsByRecordId(Integer shId, Long formId, Long recordId);

    /**
     * 按传入的原始表单ID查询答案，不转换为主体字段池表单。
     */
    List<XhyFormAnswer> getAnsByRecordIdExact(Integer shId, Long formId, Long recordId);

    void deleteAnswer(Long recordId, Long formId);

    List<QuestionVo> answerStat(Integer shId, Long formId);

    XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId);

    Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers);

    Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers, Map<Long, XhyFormField> fieldMap);

    void deleteAnswerByRecordIds(Integer shId, Long formId, List<Long> recordIds);

    List<PageFieldBo> getPageWithFields(Integer shId, Long formId);

    List<XhyFormField> getFieldsByFormIds(Integer shId, List<Long> formIds, Boolean onShow);

    List<XhyFormField> getFieldsByFormIdsWithoutMultiPageField(Integer shId, List<Long> formIds, Boolean onShow);

    List<XhyFormAnswer> getAnsByFormId(Integer shId, Long formId);

    @Transactional(rollbackFor = Exception.class)
    Long savePageAnswers(PageFieldBo pageAnswers);

    /**
     * 按 answerIds 顺序重排同一页多份答案的 idx（份序即展示/导出顺序）。
     */
    void reorderPageAnswers(FormAnswerReorderDto dto);

    void saveAnswers(XhyFormAnswer formAnswers, boolean updateUserInfo);

    String exportExcel(FormExportDto formExportDto);

    FormExportResult formExportDataByPage(FormExportDto formExportData);

    /**
     * 根据动态表头导出excel
     * @return excel
     */
    String exportByColumn(FormExportDto formExportDto);

    List<XhyFormAnswer> getAnsByRecordIds(Integer shId, Long formId, List<Long> recordId);

    List<JSONArray> answerReport(Integer shId, Long formId, List<Long> registeredUserIds);

    void movePage(Integer shId, Long formId, Long pageId, Integer sortOrder);

    void deleteFieldByFieldName(Long formId, Long pageId, String fieldName);

    Long createProcessForm(XhyForm form);

    @Transactional(rollbackFor = Exception.class)
    Long createProcessForm(Integer shId, Integer useTo, String title);

    Map<String,Object> getProcessForms(Integer shId, String title, Integer page, Integer size, Integer useTo);

    void updateForm(XhyForm form);

    /**
     * 管理端编辑表单：按当前登录租户校验表单归属。
     */
    void updateForm(XhyForm form, Integer shId);

    void deleteForm(Long formId);

    /**
     * 管理端删除表单：按当前登录租户校验表单归属。
     */
    void deleteForm(Long formId, Integer shId);

    void updateFieldSort(Long id, Integer sortOrder);

    /**
     * 按 paramsList 一次更新多页字段的 {@code sort_order} 与 {@code width}（同一 shId、formId）；
     * 字段 id 为十进制字符串；整段在同一事务中提交。width 语义见 {@link FormFieldLayoutParamsRowDto}。
     */
    void batchUpdateFieldLayoutByParamsList(List<FormFieldLayoutParamsRowDto> paramsList);

    void recoverOptionCounter(Integer shId, List<Long> recordIds, Long formId);

    Map<Long, XhyFormField> getFieldByIds(List<Long> fieldIds);

    Object getImproveFieldConfig(Integer shId);

    XhyGlobalFormConfig getGlobalFormConfig(Integer shId);

    XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty);

    /**
     * 按 fieldProperty 批量查询表单字段（未删除）
     */
    List<XhyFormField> listFieldsByProperties(Integer shId, Long formId, Collection<String> fieldProperties);

    List<XhyFormField> getImportFields(Integer shId, List<Long> formIds, Boolean onlyShow, List<String> filterPro);

    Map<Long, List<List<FormFieldBo>>> getFieldsWithAnswer(Integer shId, Long formId, Long recordId, Boolean onlyShow);

    XhyFormPage getPageById(Long pageId);

    List<XhyFormPage> getPageByIds(List<Long> pageIds);

    void saveAnswer(FormBo formBo);

    /**
     * 计算单个评分字段得分（加分/减分等规则与表单保存时一致）
     */
    Double calcFieldScore(FormFieldBo field);

    void updateFieldAns(Integer shId, Long formId, Long recordId, Long pageId, String ans, String fieldProperty);

    /**
     * 批量更新字段答案
     */
    void updateFieldAns(Integer shId, Long formId, List<Long> recordIds, Long pageId, String ans, String fieldProperty);

    /**
     * 获取会员的表单字段信息
     * @param shId shId
     * @param memberType 0仅会员字段 1 个人会员字段 2 单位会员字段
     * @return 会员的表单字段信息
     */
    List<PageFieldBo> getMemberPageFields(Integer shId, Integer memberType);

    void batchInsertAnswer(List<XhyFormAnswer> answers);


    Map<String, String> getFieldIdAnswerMap(Integer shId, Long formId, Long recordId);

    XhyFormField getFieldById(Long fieldId);

    /**
     * 按 id + 租户查表单字段；shId 非空时用于管理端单字段更新，避免跨租户改答案。
     */
    XhyFormField getFieldById(Long fieldId, Integer shId);

    /**
     * 按 id + 租户查根字段（引用字段递归到根）。
     */
    XhyFormField getRootField(Long fieldId, Integer shId);

    void batchUpdateAnswer(List<XhyFormAnswer> updateList);

    void updateField(XhyFormField formField);

    void batchUpsertAnswer(List<XhyFormAnswer> answers, boolean ignoreEmpty);

    List<XhyFormField> getUserFields(Integer shId);

    /**
     * 修改会员/主体单个字段答案
     *
     * @param shId          shId
     * @param fieldPool 属性名称
     * @param subjectEnum   对应会员/主体枚举
     * @param recordId      对应会员/主体id
     * @param answer
     */
    void upsertSingleFieldAnswer(Integer shId, StaticFieldPool fieldPool, SubjectEnum subjectEnum, Long recordId, FormAnswerItem answer);

    /**
     * 批量修改会员/主体单个字段答案
     *
     * @param shId          shId
     * @param fieldPool 属性名称
     * @param subjectEnum   对应会员/主体枚举
     * @param recordIds      对应会员/主体id
     */
    void upsertSingleFieldAnswerByRecordIds(Integer shId, StaticFieldPool fieldPool, SubjectEnum subjectEnum, List<Long> recordIds, List<FormAnswerItem> answers);

    Map<Long, XhyForm> getByFormIds(Integer shId, List<Long> formIds);

    List<XhyFormField> getFieldListByIds(List<Long> fieldIds);

    List<XhyFormPage> getDefaultPagesDeleted(Integer shId, Long formId);

    List<XhyFormField> getStaticFields(Integer shId, Long formId);

    void openDefaultPages(Long pageId);

    void addApplyField(XhyApplyField formField);

    void saveUserFieldAnswer(XhyFormAnswer formAnswer);

    List<XhyFormField> getChosenAbleUserFields(Integer shId, Long formId, Long pageId);

    /**
     * 将入会申请表单中个人信息页或单位信息页的字段池字段，追加到目标页。
     * 目标页已有的同字段会跳过，不删除目标页多出来的字段。
     *
     * @param sourcePageFlag 来源页标识，25 单位信息，26 个人信息
     * @param targetPageId   目标页 id，个人字段/单位字段这类无分页表单传 0
     * @return 新增字段数量
     */
    int syncApplyInfoFields(Integer shId, Long sourceFormId, Integer sourcePageFlag, Long targetFormId, Long targetPageId);

    Map<Long, Map<Long, List<FormAnswerItem>>> getFieldAnswers(Integer shId, Long formId, List<Long> recordIds);

    /**
     * 获取子表单字段答案（合并多份 idx），与表单导出逻辑一致
     */
    Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(Integer shId, Long refFormId, List<Long> recordIds);

    void upsertStaticFieldAnswer(Integer shId, Long formId, Long recordId, StaticFieldPool staticField, List<FormAnswerItem> answer);

    void upsertSingleFieldAnswer(XhyFormField formField,SingleFieldAnswer singleFieldAnswer);

    void upsertSingleFieldAnswerByRecordIds(Integer shId, Long formId, List<Long> recordIds, StaticFieldPool staticField, String answer);

    List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions);

    List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions, List<String> resultProperties);

    List<XhyFormAnswer> getByConditions(Integer shId, Long formId, Long userId,  List<SearchFieldVo> conditions, List<String> resultProperties);

    /**
     * 通用方法，设置动态表头字段答案
     */
    void setListColumnFormAnswers(Integer shId, Long formId, List<? extends ListColumnItem> columnItems, boolean refIdAsKey);

    List<XhyFormField> chosenAbleCompanyFields(Integer shId, Long formId);

    Boolean checkUniqueField(Integer shId, Long formId, Long userId, List<FormFieldBo> answers, Long answerId);

    void saveFormStat(XhyFormStat formStat);

    List<Map<String, Object>> getFormStat(FormStatSearchBo searchBo);

    XhyFormStat getFormStatById(Integer formStatId);

    List<XhyFormStat> formStatList(Integer shId, Long formId);

    void updateSingleFieldAnsWithoutBiz(SingleFieldAnswer fieldAnswer);

    XhyFormField upsertSingleFieldAnswer(SingleFieldAnswer fieldAnswer);

    List<XhyFormAnswer> getByConditionsWithRecordIds(Integer shId, Long formId, List<SearchFieldVo> conditions, List<Long> recordIds);

    void removeFormStat(Integer id);

    List<XhyFormField> getEditableFields(Integer shId, Long formId);

    void setFieldRefId(Long formId, Integer shId, SubjectEnum subjectEnum);

    /**
     * 修改单个字段表单答案，包含实体表的字段结果
     * @param fieldAnswer 字段答案
     * @param outerModify 是否是外部调用，如果是外部调用，则不允许更新含业务逻辑的字段
     * @param isUserEdit 是否是用户编辑，如果是用户编辑，则部分会员的字段不允许修改
     */
    void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify);

    /**
     * 管理端单字段更新：按 shId 校验字段归属后再写答案。
     */
    void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify, Integer shId);

    List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow);

    List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow, boolean isApply);

    List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, List<Long> recordIds, boolean onlyShow, boolean isApply);

    List<XhyFormField> getChosenAbleFields(Integer shId, Long formId, Long pageId);

    String exportFormDoc(Integer shId, Long formId, List<FormFieldBo> answers, String fileName);

    String exportFormDoc(Integer shId, Long formId, List<FormPageBo> formPages);

    String exportFormDoc(Integer shId, Long formId, Long recordId);

    String exportFormDocByTemplate(FormDocExportDto docExportDto);

    /**
     * 按库里的页配置补全传入页签的 {@code formId / flag / multiAble / docTemplate}。
     * <p>
     * 导出用的页签如果是前端构造/回传的（例如小程序传上来的申请页签），这些属性可能不全；
     * 少了 {@code multiAble} 与页级 {@code docTemplate}，多份页的子模板就导不出来。
     */
    void fillDocPageBos(Integer shId, Long formId, List<FormPageBo> formPages);

    void uploadDocTemplate(Long formId, String docTemplate);

    String getDocTemplate(Long formId);

    /**
     * 校验模板里的字段占位符：同一个占位符对应到多个字段（别名歧义）时抛可读异常。
     * <p>
     * 用于"上传模板"这类配置动作——模板本身没有被导出的场景，只能靠这里提前发现问题。
     *
     * @param pages        该模板会覆盖到的页签（含字段，可带答案）
     * @param mainTemplate 主模板地址
     */
    void validateDocTemplateAliases(List<FormPageBo> pages, String mainTemplate);

    /**
     * 校验模板里的占位符是否都能在给定页签的字段里找到（上传模板时用）。
     * <p>
     * 与 {@link #validateDocTemplateAliases} 互补：那个查"同一别名落到多个字段"的歧义，这个查"模板引用了不存在的字段"。
     * 找不到对应字段的占位符在导出时只会留下空白，所以保存模板时就该拦下来。
     *
     * @param pages        该模板会覆盖到的页签（含字段）
     * @param mainTemplate 主模板地址
     */
    void validateDocTemplatePlaceholders(List<FormPageBo> pages, String mainTemplate);

    List<FormPageBo> getApplyPageFields(Integer shId, Long formId, boolean showAllPage);

    List<XhyApplyField> getApplyFields(Long formId);

    void updateApplyFieldName(Long fieldId, String fieldName);

    void updateApplyFieldRequired(Long fieldId, Boolean required);

    void deleteApplyField(Long fieldId);

    List<XhyFormField> getChosenAbleApplyFields(Integer shId, Long formId, Long pageId);

    List<FormPageBo> getApplyAnswers(Integer shId, Long formId, Long recordId);

    void upsertSingleFieldAnswerByAnsId(SingleFieldAnswer answers);

    void deleteAnswerById(Long answerId);

    List<FormPageBo> getUserPagesWithAnswer(Integer shId, Long userId, boolean onlyShow);

    List<FormPageBo> getCompanyPagesWithAnswer(Integer shId, Long companyId, boolean onlyShow);

    List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long recordId, Integer memberType, boolean onlyShow);

    void updateOnshow(Long id, Integer onShow);

    void updateEditable(Long id, Boolean editable);

    /**
     * 生成导入模板（返回模板文件的 COS 地址）。
     *
     * @param extraColumnNames 表单页之外的额外列（排在最前、两行表头同名、按必填标红）；没有额外列时传空
     */
    String genImportTemplate(Integer shId, Long expertForm, String sheetName, List<String> extraColumnNames);

    /**
     * 按给定的页面/字段集合生成导入模板（用于“专家类型各自一套字段”的导入场景）。
     */
    String genImportTemplateByPages(Integer shId, List<FormPageBo> pages, String sheetName, List<String> extraColumnNames);

    void simpleSaveAnswers(XhyFormAnswer formAnswer);

    Long initApplyForm(Integer shId, Integer memberType, String typeName);

    /**
     * 查询表单 获取recordIds
     * @param shId 协会id
     * @param formId 表单id
     * @param searchCondition 查询条件
     * @param throwException 结果为空是否抛出异常
     * @return
     */
    List<Long> searchRecord(Integer shId,Long formId, List<SearchFieldVo> searchCondition, Boolean throwException);

    /**
     * 多条件 OR 查询表单 recordId（用于综合搜索等场景；与 searchRecord 的 AND 语义不同）
     */
    List<Long> searchRecordOr(Integer shId, Long formId, List<SearchFieldVo> searchCondition, Boolean throwException);

    List<XhyFormAnswer> importAnswerByFile(Integer shId, Long formId, InputStream fileInputStream, Long userId);

    String getImportExcelTemplate(Integer shId, List<Long> formIds, String sheetName, List<String> filterProp, Boolean onlyShow);

    List<XhyFormField> chosenAbleMemberFields(Integer shId, Long formId);

    void updateModifyAudit(Long id, Boolean modifyAudit);

    List<XhyFormField> findFieldByBzType(Integer shId, List<Long> expertFormIds, List<String> bzType);

    void modifyExpertShow(Long id, Boolean expertShow);

    /**
     * @param fieldId 字段id
     * @return  查找字段信息，如果有引用字段，则返回引用字段，没有则返回字段本身
     */
    XhyFormField getRootField(Long fieldId);


    List<FormPageBo> getBizFormAnswers(BizFormRecordIdComposite recordIdComposite);

    XhyFormAnswer getAnswerById(Long answerId);

    /**
     * 表单统计结果（数据看板）
     * @return
     */
    FormStatRespVo formStatDashboard(Integer formStatId, List<FormStatSearchVo> searchVos);

    Long createFormWithPage(Integer shId, Integer pageShowStyle, String title);

    /**
     * 按调用方直接传入的模板字段建表单：建表单 + 建"第一页" + 模板字段转表单字段（落 pageId）+ 批量入库，返回 formId。
     * <p>
     * 与 {@link #initForm(Integer, SubjectEnum, Integer)} 的区别：字段来源不由 subjectType 决定，而是由调用方给定，
     * 因此可承载"一个业务多套表单模板"的场景（如通用阶段任务引擎的 16 张任务表单，每张模板字段各不相同）。
     * 模板字段至少需要 fieldName / paramType；带 sortOrder 时按倒序生成以兼容跳题映射，required / fixed / option 等原样落库。
     */
    Long initFormWithFields(Integer shId, Integer pageShowStyle, String title, List<XhyStaticFormField> templateFields);

    void batchInsertAnswerWithDealOptionCounter(Integer shId, Long formId, List<XhyFormAnswer> results);

    List<FormPageBo> getSubFormAnswers(Integer shId, List<Long> formIds, Long recordId, boolean onlyShow);

    void copyFormAnswer(Integer shId, Long formId, Long originRecordId, Long recordId);

    /**
     * 复制答案，但跳过绑定流程节点的表单页（材料补充等节点补录的内容不随复制带走）。
     */
    void copyFormAnswerWithoutNodePages(Integer shId, Long formId, Long originRecordId, Long recordId);

    List<FormFieldBo> getStatFields(Integer shId, Long formId);

    List<FieldStatVo> fieldStat(FieldStatDto statDto);

    Long initSignForm(Integer shId, SubjectEnum subjectType);

    /**
     * 复制表单页
     */
    Long copyPage(Long pageId, Boolean isSubPage);

    Long getContactPageId(Integer shId, Long companyMemberForm);
    /**
     * 获取自动计算字段
     * @param shId 协会id
     * @param formId 表单id
     * @return 自动计算字段
     */
    List<XhyFormField> getAutoCalcFields(Integer shId, Long formId);

    List<FormFieldBo> fillAutoCalFieldAns(AutoCalFieldDto autoCalFieldDto);

    /**
     * 预览统计字段计算结果（不落库）。
     */
    List<CalculatedFieldVo> previewStatFields(PageFieldBo preview);

    Long saveForm(SimpleFormInfo formInfo, Integer shId);

    List<XhyFormField> chosenAbleExpertFields(Integer shId, Long formId);
}
