package com.shy.db.handler;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.ListColumnTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.ExpertApplyTypeService;
import com.shy.db.service.FormService;
import com.shy.db.spi.handler.ListColumnFormHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.shy.common.enums.ListColumnTypeEnum.EXPERT;

/**
 * 专家库列表的列字段池。
 * <p>
 * 专家库按专家类型分 tab，每个 tab 的列各配一份（{@code xhy_list_column_config.subject_id} = 人员类型 id）。
 * 字段池与申请页 / 详情页取字段的口径**完全一致**（同一套「整页替换」）：
 * <ul>
 *   <li>专家属性页等其它页的字段：所有类型共用专家表单上那一套；</li>
 *   <li>「个人信息」页的字段：整页换成该人员类型表单的字段（默认专家类型不替换，就是专家表单原样）。</li>
 * </ul>
 * 这样列池里不会出现"同一列两份字段"（专家表单「个人信息」页那份、与人员类型表单里同 key 那份），
 * 列上的 fieldId 也与详情页展示的字段一一对应。
 */
@Component
public class ExpertListColumnFormHandler implements ListColumnFormHandler {

    @Autowired
    private FormService formService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;

    @Override
    public List<FormFieldBo> getColumnFormFields(Integer shId, Long subjectId, Integer subType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long expertFormId = formConfig == null ? null : formConfig.getExpertForm();
        if (expertFormId == null) {
            return Collections.emptyList();
        }
        List<FormFieldBo> expertFields = toSortedFields(
                formService.getFieldsByFormIdsWithoutMultiPageField(shId, Collections.singletonList(expertFormId), false));

        Long typeFormId = expertApplyTypeService.getTypeFormId(shId, subjectId);
        if (typeFormId == null) {
            // 默认专家类型：列池就是专家表单本身，与改动前完全一致
            return expertFields;
        }

        // 与该类型的申请页 / 详情页同一口径：把「个人信息」页的字段整页换成该人员类型表单的字段
        Set<Long> personPageIds = formService.getPageList(shId, expertFormId).stream()
                .filter(e -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), e.getFlag()))
                .map(XhyFormPage::getId)
                .collect(Collectors.toSet());
        // 与专家表单那一半同样取全部字段（含隐藏字段）：列池两半口径要一致，否则只有一边的隐藏字段能选
        List<FormFieldBo> typeFields = toSortedFields(
                formService.getFieldsByFormIdsWithoutMultiPageField(shId, Collections.singletonList(typeFormId), false));

        List<FormFieldBo> columns = new ArrayList<>(typeFields);
        expertFields.stream()
                .filter(e -> !personPageIds.contains(e.getPageId()))
                .forEach(columns::add);
        return columns;
    }

    /**
     * 列池已经由 {@link #getColumnFormFields} 直接给出（见 {@code ListColumnTypeEnum.EXPERT.needReturnFields()}），
     * 这里只为满足接口；返回值与"专家表单 + 该类型人员类型表单"一致，便于排查时对照。
     */
    @Override
    public List<Long> getColumnFormIds(Integer shId, Long subjectId, Integer subType) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (formConfig == null || formConfig.getExpertForm() == null) {
            return Collections.emptyList();
        }
        Long typeFormId = expertApplyTypeService.getTypeFormId(shId, subjectId);
        return typeFormId == null ? Collections.singletonList(formConfig.getExpertForm())
                : Arrays.asList(formConfig.getExpertForm(), typeFormId);
    }

    @Override
    public List<ListColumnTypeEnum> getListType() {
        return Collections.singletonList(EXPERT);
    }

    /** 按页、页内顺序排一下，列配置弹窗里的展示顺序才稳定 */
    private List<FormFieldBo> toSortedFields(List<XhyFormField> fields) {
        return fields.stream().map(XhyFormField::trans2Bo)
                .sorted(Comparator.comparing(FormFieldBo::getPageId)
                        .thenComparing(FormFieldBo::getSortOrder))
                .collect(Collectors.toList());
    }
}
