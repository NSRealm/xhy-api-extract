package com.declare.service;

import com.declare.entity.bo.DeclareFormPageBo;
import com.declare.entity.bo.DeclareProcessTemplateBo;
import com.declare.entity.dto.DeclareFieldMapDto;
import com.declare.entity.vo.DeclareFieldMappingOptionsVo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.export.TypePageExportContextBo;
import com.shy.common.enums.FormFieldTypeEnum;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 申报相关的表单操作
 * @author ：ZhaoYuhao
 * @date   ：2025/11/18 11:32
 */
public interface DeclarationFormService {
    /**
     * 创建表单
     */
    Long createForm(Integer shId, Integer useTo, String title);

    /**
     * 创建表单页
     */
    Long createFormPage(Integer shId, Long formId, String name);

    /**
     * 创建字段
     */
    void createFormField(Integer shId, Long formId, Long pageId, String fieldName, String fieldProperty,
                                String paramType, FormFieldBo fieldInfo);

    /**
     * 创建/更新只有一个字段的表单
     * @param shId 协会id
     * @param formId 表单id 为空则新建表单
     * @param formName 表单名称
     * @param fieldProperty 字段属性名称
     * @param fieldName 字段名称
     * @param fieldTypeEnum 字段类型
     * @param fieldInfo 额外的字段信息
     * @return
     */
    Long upsertSingleFieldForm(Integer shId, Long formId, String formName, String fieldProperty, String fieldName,
                               FormFieldTypeEnum fieldTypeEnum, FormFieldBo fieldInfo);

    /**
     * 获取表单结构及答案
     * @param shId 协会id
     * @param formId 表单id
     * @param recordId 记录id
     * @param declareId 申报id
     * @param projectTypeId 申报类型id 不填则取所有类型 将类型分页的页处理成多级结构
     * @return
     */
    List<DeclareFormPageBo> pageWithAnswer(Integer shId, Long formId, Long recordId, Long declareId, Long projectTypeId);

    /**
     * 新增一页的tab配置
     * @param canMapFlag 是否允许设置页类型 flag（仅超管/技术支持）
     */
    void addPageConfig(DeclareFormPageBo page, boolean canMapFlag);

    /**
     * 修改每页的tab配置
     * @param canMapFlag 是否允许修改页类型 flag（仅超管/技术支持）
     */
    void updatePageConfig(DeclareFormPageBo page, boolean canMapFlag);

    /**
     * 申报字段映射可选项
     */
    DeclareFieldMappingOptionsVo mappingOptions(Integer shId, Long pageId, Long fieldId);

    /**
     * 映射申报字段业务属性 / 字段池
     */
    void mapField(Integer shId, DeclareFieldMapDto mapDto);

    /**
     * 删除一页的tab配置
     */
    void deletePageConfig(Integer shId, Long pageId, Long declareId);

    /**
     * 构建按类型分页字段映射：原页字段id -> (申报类型id -> 子页字段id)
     */
    Map<Long, Map<Long, Long>> buildTypePageFieldIdMap(Integer shId, Long declareId, Long formId);

    /**
     * 构建按类型分页的导出上下文：取数映射 + 子页独有字段（需作为父页的额外列导出）
     */
    TypePageExportContextBo buildTypePageExportContext(Integer shId, Long declareId, Long formId);

    /**
     * 解析表单答案实际字段id；开启按类型分页时取对应申报类型子页中的字段id
     */
    Long resolveAnswerFieldId(Long columnFieldId, Long projectTypeId, Map<Long, Map<Long, Long>> typePageFieldIdMap);

}
