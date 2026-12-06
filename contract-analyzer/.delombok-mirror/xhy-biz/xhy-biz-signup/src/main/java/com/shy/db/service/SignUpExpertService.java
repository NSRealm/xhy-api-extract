package com.shy.db.service;

import com.shy.db.dto.ActivityExpertFormSubmitDto;
import com.shy.db.dto.SignUpExpertSaveDto;
import com.shy.db.vo.ActivityExpertFormContextVo;

import java.util.Map;

/**
 * 活动报名专家（xhy_sign_up_expert）
 */
public interface SignUpExpertService {

    /**
     * 管理端：活动关联专家分页列表（校验报名归属）。
     *
     * @return Map：{@code list}；{@code total} 总条数（Long）
     */
    Map<String, Object> pageSignUpExpertsBySuId(Integer shId, Long suId, Integer pageNum, Integer pageSize, String keyword);

    Map<String, Object> pageActivityExpertsPreview(Integer shId, Long suId, Integer pageNum, Integer pageSize);

    void add(Integer shId, Long suId, SignUpExpertSaveDto dto);

    void update(Integer shId, Long suId, Long id, SignUpExpertSaveDto dto);

    void updateFlowConfig(Integer shId, Long suId, Boolean expertContractEnabled, Boolean expertInvoiceEnabled);

    void remove(Integer shId, Long suId, Long id);

    /**
     * 通过报名事项 id（suId，扫码 scene）解析；不在专家名单中提示无权限
     */
    ActivityExpertFormContextVo getActivityExpertFormContextBySuId(Integer shId, Long userId, Long suId);

    /**
     * 小程序：提交活动专家表单答案，并标记该专家记录为已确认
     */
    void submitActivityExpertForm(Integer shId, Long userId, ActivityExpertFormSubmitDto dto);

    String refreshExpertCommitCode(Integer shId, Long suId);

    String exportSignUpExperts(Integer shId, Long suId, Integer page, Integer size, String keyword);
}
