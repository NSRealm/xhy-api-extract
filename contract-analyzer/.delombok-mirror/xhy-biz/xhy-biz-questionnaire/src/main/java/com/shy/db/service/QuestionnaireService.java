package com.shy.db.service;

import com.shy.common.dto.QuestionnaireInfoDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.db.bo.QuestionnaireSearchBo;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import com.shy.db.enums.QuestionnaireTypeEnum;
import com.shy.db.vo.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
public interface QuestionnaireService {

    Map<String, Object> getList(int shId, Integer publishStatus, String title, Integer type, Boolean isForWx, int page, int rows);

    List<TkQuestionnaire> selectQuestionnaireList(int shId, Integer publishStatus, String title, Date publishTime, Integer type, int page, int rows, boolean isWxApp, boolean isForImport);

    int deleteLogic(int id, int shId);

    int updateQuestionnaire(TkQuestionnaire record);

    @Transactional(rollbackFor = Exception.class)
    int updateQuestionnaireWithPointRuleId(TkQuestionnaire record);

    @Transactional(rollbackFor = Exception.class)
    void updateQuestionnaireEndTime(TkQuestionnaire record);

    TkQuestionnaire getQuestionnaireDetail(Integer id);

    /**
     * 按当前登录租户读取问卷详情，跨租户直接拒绝。
     */
    TkQuestionnaire getQuestionnaireDetail(Integer id, Integer shId);

    /**
     * 校验问卷归属当前租户。
     */
    void assertQuestionnaireTenant(Integer questionnaireId, Integer shId);

    /**
     * 校验题目归属当前租户。
     */
    void assertQuestionTenant(Integer questionId, Integer shId);

    /**
     * 校验选项归属当前租户。
     */
    void assertOptionTenant(Integer optionId, Integer shId);

    /**
     * 校验提交记录归属当前租户。
     */
    void assertCommitRecordTenant(Long recordId, Integer shId);

    /**
     * 校验指定人员记录归属当前租户。
     */
    void assertQuestionnaireUserTenant(Long id, Integer shId);

    List<TkQuestionnaire> getByIds(List<Integer> ids);

    TkQuestionnaire getQuestionnaireDetailWithPointRule(Integer id);

    int addQuestionnaire(TkQuestionnaire record);

    Map<String, Object> getQuestionsList(Integer questionnaireId, Integer shId, String title, Integer page, Integer size);

    Map<String, Object> getQuestionDetail(Integer questionId, Integer shId, Integer page, Integer size);

    void batchDeleteQuestion(Integer shId, List<Integer> delIds, Integer questionnaireId);

    int addQuestionsAndOptionsList(TkQuestionnaireQuestions question);

    int updateQuestionsAndOptions(TkQuestionnaireQuestions question);

    int publish(TkQuestionnaire questionnaire);

    List<ZpQuestionnaireQuestionsDeatil> getListForPreview(Integer id, Integer shId);

    Map<String, Object> getAnswerUserListV2(QuestionnaireSearchBo searchBo);

    /**
     * 批量删除题目
     * @param shId
     * @param id
     */
    void deleteQuestion(Integer shId, Integer id);

    List<TkQuestionnaireQuestions> getQuestionList(Integer shId, Integer questionnaireId, boolean needOptions, Integer sortType);

    List<TkQuestionnaireQuestions> getQuestionList(Integer shId, List<Integer> questionIds, boolean needOptions);

    void insertQuestion(TkQuestionnaireQuestions questions);

    void insertOption(TkQuestionnaireOptions option);

    void updateQuestionById(TkQuestionnaireQuestions questions);


    Map<Integer, Map<Integer, List<Integer>>> getQuestionsByQuestionnaireIds(Integer shId, List<Integer> questionnaireIds);


    void deleteOption(Integer optionId);

    TkQuestionnaireOptions getOptionDetail(Integer optionId, Boolean needRank);

    Map<String, Object> getStatisticalData(Integer questionnaireId, Integer shId);

    void commitVote(List<Integer> optionIds, Integer questionnaireId, String openId, String clientIp);

    void saveOptionSingle(TkQuestionnaireOptions options);

    void updateOptionSort(Integer optionId, Integer sortOrder);

    void updateQuestionSort(Integer questionId, Integer sort);

    void deleteAnswer(Long recordId, Long requestUser);

    void setOptions(Integer shId, List<TkQuestionnaireQuestions> questions, Integer sortType);

    int getQuestionCountByQuestionnaireIdAndQuestionType(List<Integer> qIds, Integer questionType);

    List<TkQuestionnaireQuestions> getJumpQuestions(Integer questionId, Integer questionnaireId);

    void updateVoteCount(QuestionnaireQuestionsVo questionsVo);

    void moveQuestion(Integer questionId, Integer sortOrder);

    void changeRequireState(Integer id, Integer isRequired);

    void deleteRecord(Long recordId, Long userId);

    /**
     * C 端修改已提交记录前校验：非问卷表单直接放行；关闭开关则拒绝。
     */
    void checkRecordModifiable(Integer shId, Long formId, Long recordId);

    /**
     * 改值接口保存答案时回写本次填写用时。cover 仍走 saveAnswers，不能依赖 questionnaireCommit。
     */
    void updateCommitTimeUsed(Integer shId, Long formId, Long recordId, Integer timeUsed);

    /**
     * 导入问卷的题目和选项
     *
     * @param file            要导入的文件
     * @param shId            shId
     * @param questionnaireId 问卷id
     */
    void importQuestionnaire(MultipartFile file, Integer shId, Integer questionnaireId) throws IOException;

    List<StatSignUpUser> countByQuestionIds(Integer shId, List<Long> questionIds);

    List<ZpQuestionnaireCommitRecord> getCommitRecordByQuestionnaireId(Integer shId, Integer questionnaireId, Long userId, String openId);

    List<ZpQuestionnaireCommitRecord> getCommitRecordByIds(Integer shId, List<Long> recordIds);

    Object batchAdd(BatchAddQuestionVo batchAddQuestionVo);

    /**
     * 复制问卷
     *
     * @param shId                 shId
     * @param questionnaireId      问卷id
     * @param type
     * @param newQuestionnaireName 新的问卷名
     */
    void copyQuestionnaire(Integer shId, Integer questionnaireId, Integer type, String newQuestionnaireName);

    List<Integer> findQuestionIdByQuestionnaireIds(Integer shId, List<Integer> questionnaireIds);

    TkQuestionnaireQuestions findQuestionById(Integer shId, Integer questionId);

    String exportQuestions(Integer questionnaireId, Integer shId);

    TkQuestionnaire getByFormId(Integer shId, Long formId);

    void questionnaireCommit(ZpQuestionnaireCommitRecord record, Long userId, String wxOpenId, Long memberId);

    List<TkQuestionnaire> getByTitle(Integer shId, List<String> titles);

    void addQuestionnaireUser(Integer shId, Integer questionnaireId, Long userId);

    void removeQuestionnaireUser(Long id);

    Map<String, Object> questionnaireUserList(Integer shId, Integer questionnaireId, Integer page, Integer limit);

    /**
     * 根据条件查询问卷提交记录
     * @param searchBo
     * @return
     */
    List<ZpQuestionnaireCommitRecord> getCommitRecordBySearchBo(QuestionnaireSearchBo searchBo);

    /**
     * 导出参与记录（带条件）
     * @return
     */
    String exportCommitRecordWithSearch(QuestionnaireSearchBo searchBo, Long taskId);

    /**
     * 按列表表头导出问卷提交记录
     */
    String exportCommitRecordByColumn(FormExportDto formExportDto);

    List<QuestionnaireUserVo> getNotCommit(QuestionnaireSearchBo searchBo);

    /**
     * 获取最新一条提交记录
     * @return
     */
    QuestionnaireCommitRecordVo getLatestCommit(QuestionnaireSearchBo searchBo);

    String exportNotCommit(QuestionnaireSearchBo searchBo);

    /**
     * 导入问卷
     * @param isAdminOpt 是否管理员操作 管理员则不校验问卷发布状态
     */
    void importAnswer(Integer questionnaireId, Long userId, Long memberId, MultipartFile file, boolean isAdminOpt) throws IOException;

    String getImportTemplate(Integer questionnaireId);

    /**
     * 根据时间范围、问卷类型查询
     * @param shId
     * @param type
     * @return
     */
    Map<Long, List<QuestionnaireInfoDto>> getByTypeAndPublishTime(Integer shId, Integer type, Date startTime, Date endTime);

    /**
     * 根据时间范围、问卷类型计数
     * @param shId
     * @param type
     * @return
     */
    int countByTypeAndPublishTime(Integer shId, Integer type, Date startTime, Date endTime);

    /**
     * 批量导出表单数据 不带压缩包 直接将数据导出到目标路径
     * @param shId 协会id
     * @param startTime 时间范围
     * @param endTime 时间范围
     * @param taskId 任务id
     * @param saveKey 保存路径
     * @param type 问卷类型
     */
    void exportWithNoZip(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey, QuestionnaireTypeEnum type);

    /**
     * 标识题目是否有问题
     * @param id 题目id
     * @param isProblem
     */
    void markProblem(Integer id, Boolean isProblem);

    TkQuestionnaire getById(Integer id);

    TkQuestionnaire getByIdWithoutCheck(Integer id);

    /**
     * 更新指定人员状态（启用/禁用、备注）
     */
    void updateQuestionnaireUser(Integer shId, Integer questionnaireId, Long userId, Boolean enable, String remark);

    void bindingForm(TkQuestionnaire questionnaireDb);

    void batchAddQuestion(List<TkQuestionnaireQuestions> questionsList);

    void batchAddOptions(List<TkQuestionnaireOptions> options);

    void batchUpdateQuestion(List<TkQuestionnaireQuestions> needUpdate);
}
