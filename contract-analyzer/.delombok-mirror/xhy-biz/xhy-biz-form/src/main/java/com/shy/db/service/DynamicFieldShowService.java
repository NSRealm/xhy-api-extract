package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.vo.DynamicFieldShowVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyDynamicFieldShow;
import com.shy.db.vo.DynamicFieldColumnConfigVo;

import javax.annotation.Nullable;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhaoli
 * @date 2024/1/12
 * @desc
 */
public interface DynamicFieldShowService {

    /**
     *location 1 详情 2 名录列表
     */
    List<XhyDynamicFieldShow> getByFormIdAndLocation(Integer shId, Long formId, Integer location);

    /**
     * 获取已配置的字段列表（按 sort 升序），每项带完整字段元数据（fieldName/paramType/fieldProperty 等），
     * 命中虚拟字段（不在 xhy_form_field 表里，只在 StaticFieldPool 里声明）的也能回填元数据。
     *
     * @param shId     协会 id
     * @param formId   表单 id
     * @param location 1 详情 2 名录列表
     */
    List<DynamicFieldShowVo> getSelectedFields(Integer shId, Long formId, Integer location);

    /**
     * 获取指定业务主体下的虚拟字段候选项（不在 xhy_form_field 表中的列），不按已选过滤。
     * 前端用于名录等场景「+」弹窗与表单字段合并。
     * <p>
     * 具体主体由已注册的 {@link com.shy.db.service.virtualfield.VirtualFieldCandidateProvider} 决定；
     * 无匹配 Provider（例如该 {@code subjectType} 尚未实现扩展）时返回空列表。
     *
     * @param shId        协会 id
     * @param formId      表单 id（回填元数据）
     * @param subjectType {@link com.shy.common.enums.SubjectEnum#getSubjectType()}
     */
    List<FormFieldBo> getVirtualCandidates(Integer shId, Long formId, Integer subjectType);

    /**
     * 1 详情 2 名录列表
     */
    void addField(Integer shId, Long fieldId, Long formId, Integer location);

    /**
     *location 1 详情 2 名录列表
     */
    void removeField(Integer shId, Integer id);

    /**
     * @param shId     协会ID
     * @param recordId userId/companyId
     * @param memberId
     */
    List<FormFieldBo> searchDynamicField(Integer shId, Long recordId, Integer type, @Nullable Long memberId);

    /**
     * 按登录租户重新排序配置项，避免仅凭 id 操作他租户配置。
     */
    void sort(Integer id, Integer sort, Integer shId);

    /**
     *location 1 详情 2 名录列表
     */
    List<SearchFieldVo> getShowFields2Search(Integer shId, Long formId, Integer location);

    /**
     *location 1 详情 2 名录列表
     */
    List<FormFieldBo> getShowFields(Integer shId, Long formId, Integer location);

    /**
     *location 1 详情 2 名录列表
     */
    void filterNotShowFieldAndCoverAnswer(Integer shId, Long formId, int location, List<? extends ListColumnItem> items);

    /**
     *location 1 详情 2 名录列表
     */
    List<FormFieldBo> getShowFieldsByType(Integer shId, Integer type, Integer location);

    /**
     *location 1 详情 2 名录列表
     */
    List<SearchFieldVo> getShowFields2SearchByType(Integer shId, Integer type, Integer location);

    /**
     * @param externalDisplay 是否使用数据源的对外显示名称，选项 ID 不变
     */
    List<SearchFieldVo> getShowFields2SearchByType(Integer shId, Integer type, Integer location, boolean externalDisplay);

    /**
     * 按登录租户切换字段脱敏标记。
     */
    void markCover(Integer id, Integer shId);

    /**
     * 按登录租户切换字段过期标记（仅日期字段生效）。
     */
    void markExpired(Integer id, Integer shId);

    /**
     * 批量更新名录已选字段列宽与排序
     */
    void updateColumnConfig(DynamicFieldColumnConfigVo configVo);

    /**
     *location 1 详情 2 名录列表
     */
    List<Long> getShowFieldIds(Integer shId, Long formId, int location);

    void initShowField(Integer shId, Long formId);

    /**
     * 初始化"名片名录设置"默认字段（location=3 名片详情、location=4 名录列表）。
     * 创建从业类型时调用，保证一套开箱可用的默认配置；
     * 与"查询字段设置"的 location=1/2 互不干扰。
     */
    void initDirectoryShowField(Integer shId, Long formId);
}
