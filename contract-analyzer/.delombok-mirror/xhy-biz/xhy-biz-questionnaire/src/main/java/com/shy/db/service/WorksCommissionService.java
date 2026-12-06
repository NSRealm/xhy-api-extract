package com.shy.db.service;

import com.shy.common.dto.export.WorkCommissionExportDto;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.XhyWorksCommission;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 作品投稿
 * @createTime 2023年04月03日 16:56:00
 */
public interface WorksCommissionService {

    Map<String, Object> getCommissionList(Integer shId, Integer type, Integer auditStatus, Integer page, Integer size,
                                          Long userId, boolean isMina, Integer questionnaireId, String prizeResult);

    void delete(Long id, Long userId);

    /**
     * 管理端按登录租户删除投稿，避免只凭 id 跨租户删除。
     */
    void delete(Long id, Long userId, Integer shId);

    void audit(Long id, Integer auditStatus, String prizeResult, String remark);

    /**
     * 管理端按登录租户审核投稿，避免只凭 id 跨租户审核。
     */
    void audit(Long id, Integer auditStatus, String prizeResult, String remark, Integer shId);

    XhyWorksCommission getCommissionDetail(Integer shId, Long id);

    void commit(XhyWorksCommission worksCommission);

    XhyWorksCommission getById(Long id);

    List<XhyWorksCommission> getCommissionListByUserId(Long userId, Long subjectId);

    /**
     * 导出作品投稿列表记录
     *
     * @return 导出excel的url
     */
    String exportWorkCommissions(WorkCommissionExportDto workCommissionExportDto, Long taskId);

    void deleteRecordByFormId(Integer shId, Long formId, Long recordId, Long requestUser);

    Map<String, Object> getFormDetail(Integer shId, Long subjectId, Integer type);

    void deleteRecord(Long recordId, Long userId, Integer questionnaireId);

    List<XhyWorksCommission> getByIds(List<Long> subjectIds);

    TkQuestionnaire questionnaireDetail(Integer questionnaireId);
}
