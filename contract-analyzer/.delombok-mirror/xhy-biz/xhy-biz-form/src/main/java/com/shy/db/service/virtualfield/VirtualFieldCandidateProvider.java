package com.shy.db.service.virtualfield;

import com.shy.common.bo.FormFieldBo;

import java.util.List;
import java.util.Map;

/**
 * 名录等场景下「+」弹窗可选的虚拟字段（非 {@code xhy_form_field}）来源。
 * 新增业务主体时实现本接口并注册为 Spring Bean 即可接入 {@link com.shy.db.service.DynamicFieldShowService#getVirtualCandidates}。
 */
public interface VirtualFieldCandidateProvider {

    /**
     * @param subjectType {@link com.shy.common.enums.SubjectEnum#getSubjectType()}
     */
    boolean supports(int subjectType);

    /**
     * fieldId -&gt; 模板，用于已选字段解析（getShowFields / getSelectedFields 等），应包含完整元数据，不做「+」弹窗层过滤。
     */
    Map<Long, FormFieldBo> virtualTemplatesByFieldId();

    /**
     * 「+」弹窗候选项（可在此排除不希望用户勾选的列），返回的 BO 应设置 shId、formId。
     */
    List<FormFieldBo> listPickerCandidates(Integer shId, Long formId);
}
