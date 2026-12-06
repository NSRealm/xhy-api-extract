package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ExpertApplyDto;
import com.shy.db.entity.ZpExpertApply;
import com.shy.db.entity.ZpExpertApplyDescribe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface ExpertApplyService {

    void saveApplyDescribe(ZpExpertApplyDescribe desc);

    ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId);

    ZpExpertApplyDescribe getApplyDescribeByShId(Integer shId, Long userId);

    ZpExpertApply findByApplyUser(Integer shId, Long applyUser, List<Integer> applyStatus);

    List<FormPageBo> getApplyPageFields(Integer shId, boolean showAllPage);

    /**
     * 申请页字段（按所选类型出资料）。
     * <p>
     * 老调用方（管理端配置页要看的原始申请字段清单、MMS 本批不改）继续用不带类型的老方法，
     * 行为与改动前完全一致；需要按类型出资料的一端传 {@code actorTypeId}。
     */
    List<FormPageBo> getApplyPageFields(Integer shId, boolean showAllPage, Long actorTypeId);

    void audit(Integer id, Integer shId, Integer applyStatus, String rejectRemark);

    ZpExpertApply findByApplyUserWithProcess(Integer shId, Long applyUser);

    ZpExpertApply findByApplyUserWithProcess(Integer shId, Long applyUser, Integer applyId);

    /**
     * 按主键查询专家申请
     */
    ZpExpertApply getById(Integer id);

    /**
     * 专家申请填写表单答案详情
     *
     * @param shId    商会id
     * @param applyId 申请id
     */
    Map<String, Object> getApplyAnswerDetail(Integer shId, Long applyId);

    /**
     * 客户端按申请 ID 读取，限定所属协会及经办人。
     */
    Map<String, Object> getApplyAnswerDetail(Integer shId, Long applyId, Long userId);

    /**
     * 查询专家申请入库列表
     */
    HashMap<String, Object> getExpertApplyList(ExpertApplyDto expertApplyDto);

    void commitApply(ZpExpertApply answers, Long myUserId, Boolean isDraft);

    Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    Map<Long,List<List<FormFieldBo>>> getApplyFields(Integer shId, Long myUserId);

    List<ZpExpertApply> getByApplyUser(Integer shId, Long userId);

    String exportExpertApplyList(ExpertApplyDto expertApplyDto);

    List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId);

    /**
     * 申请页字段（带已填答案）——按**用户本次选择的专家类型**出资料。
     * <p>
     * 与 {@link #getApplyPageFields(Integer, Long)} 的差别只在「个人信息」页：传了类型就用该人员类型表单的字段替换，
     * 没传类型时退回申请记录上记的类型（回显场景），都没有则与老方法完全一致。
     */
    List<FormPageBo> getApplyPageFields(Integer shId, Long myUserId, Long actorTypeId);

    String genApplyDoc(Integer shId, String username, List<FormPageBo> formAnswers);

    /**
     * 生成专家申请表的扫描件，**模板按专家类型取**（{@code xhy_expert_apply_type.doc_template}）。
     *
     * @param actorTypeId 申请所选的专家类型；为空或默认专家类型时用全局专家表单的模板
     */
    String genApplyDoc(Integer shId, String username, List<FormPageBo> formAnswers, Long actorTypeId);

    void saveApplyDocTemplate(Integer shId, String docTemplate);

    String getApplyDocTemplate(Integer shId);

    /**
     * 根据申请ID导出专家申请扫描件
     *
     * @param shId    商会ID
     * @param applyId 申请ID
     * @return 文档下载链接
     */
    String genApplyDocByApplyId(Integer shId, Long applyId);

    /**
     * 撤回专家申请 申请人和管理员可操作
     */
    void revokeApply(Integer shId, Long applyId, Long userId);

    Map<String, Object> getToolbarPurview(Integer shId, Long userId);
}
