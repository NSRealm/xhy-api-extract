package com.shy.db.service;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.db.entity.ZpExpertInfo;

import java.util.List;
import java.util.Map;

/**
 * 专家表单与字段
 */
public interface ExpertFormService {

    ExpertFormInfo expertDetail(Integer shId, Long expertId);

    /**
     * 新增专家用的空白页签（不含答案）：按所选专家类型把「个人信息」页换成该类型的资料字段，
     * 与详情、申请页看到的是同一份字段口径。
     * <p>
     * 秘书处录入时必须先选类型再取字段，否则录入的是别的类型的资料。
     *
     * @param actorTypeId 人员类型id（{@code xhy_actor_type.id}）；空或 0 = 默认专家类型，页签原样返回
     */
    List<FormPageBo> getExpertFormPages(Integer shId, Long actorTypeId);

    void saveExpertInfo(ExpertFormInfo expertFormInfo);

    void batchInsert(List<ExpertFormDto> addExpertInfos, Integer shId);

    void batchUpdate(List<ExpertFormDto> updateExpertInfos, Integer shId);

    Map<Long, Map<Long, List<List<FormFieldBo>>>> getExpertFields(Integer shId, Long expertId);

    Map<Long, List<List<FormFieldBo>>> getExpertFieldMap(Integer shId, Long userId);

    Map<Long, List<FormAnswerItem>> bringFieldAnswers(Integer shId, Long formId, Long userId);

    void updateExpertInfoByForm(ZpExpertInfo expert, List<FormFieldBo> answers);

    Integer updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Long userId);

    void auditField(Long id, Integer auditStatus, String auditRemark);
}
