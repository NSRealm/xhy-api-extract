package com.shy.db.service;

import com.shy.common.dto.export.BatchExamResultExportDto;
import com.shy.common.vo.DailyAnswerQuestionStatVo;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.DailyAnswerUserDataVo;
import com.shy.common.vo.DailyAnswerUserRankVo;
import com.shy.db.bo.CorrectExamOperatorBo;
import com.shy.db.bo.CorrectExaminationBo;
import com.shy.db.bo.SingleQuestionCommitDto;
import com.shy.db.bo.TrainingExamRegisterCountBo;
import com.shy.db.dto.ExaminationCommitDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.dto.ExaminationSignUserSearchDto;
import com.shy.db.entity.*;
import com.shy.db.spi.order.OrderTitleService;
import com.shy.db.vo.ExaminationResultVo;
import com.shy.db.vo.ExaminationUserVo;
import com.shy.db.vo.MmsExaminationRegistrationDetailVo;
import com.shy.db.vo.RaceExaminationVo;
import com.shy.db.vo.TrainingUserVo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lxl
 * @date 2022/4/1
 * @desc
 */
public interface ExaminationService extends OrderTitleService {

    Map<String, Object> getList(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size);

    Map<String, Object> getList(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size, Long categoryId);

    ZpExamination getById(Long examinationId);

    ZpExamination getExaminationById(Long examinationId);

    List<ZpExamination> getListByIds(List<Long> examinationIdList);

    Map<Long, ZpExamination> getExaminationByIds(List<Long> examinationIdList);

    void updateExamination(ZpExamination examination);

    /**
     * 查询考试成绩，shId 必须来自当前登录主体并用于校验报名事项归属。
     */
    Map<String, Object> getExaminationResultList(Integer shId, Long examinationId, Boolean pass, Integer examType, Integer page,
                                                 Integer size, String keyword, String sortField, String sortType,
                                                 Long userId, Integer correctStatus);

    List<ExaminationResultVo> getExaminationResultByUserId(Long userId, Integer shId, Long examinationId);

    /**
     * 用户考试结果分页；page/size 为空时不分页
     */
    Map<String, Object> getExaminationResultPageByUserId(Long userId, Integer shId, Long examinationId,
                                                         Integer page, Integer size);

    /**
     * MMS「我的考试」：未考试 / 已考试，按人+考试一行。
     * tab：pending / done，默认 pending。
     */
    Map<String, Object> getMmsMyExaminationPage(Long userId, String tab, Long resultId, Integer page, Integer size);

    ZpExaminationResult getExaminationResultById(Long examinationId);

    /**
     * 成绩列表导出
     *
     * @param subjectId 成绩主体id，随页面来源：考试id / 培训课程id / 继续教育id
     * @param subType   报名类型 {@link com.shy.db.enums.SignUpTypeEnum}：考试3 / 培训2 / 继续教育5，为空按考试处理
     * @param correctStatus 批改状态筛选：0 待批改 / 1 已批改 / 2 系统评分，为空不筛
     */
    String exportExamination(Long subjectId, Integer subType, Integer shId, Integer examType, Boolean pass, List<Long> columnIds, Integer correctStatus);

    /**
     * 考试提交记录
     * @param examinationId 考试id
     * @param examType 考试类型 1 正式考试 0 模拟考试
     * @param pass 是否通过
     * @param sortType 排序方式 1 时间倒序 2 分数倒序
     * @return
     */
    List<ZpExaminationResult> getExaminationResults(Long examinationId, Integer examType, Boolean pass, Integer sortType);

    void createExamination(ZpExamination examination);

    void correctExamination(List<CorrectExaminationBo> list, Long examinationResultId, CorrectExamOperatorBo operator);

    List<ZpExamination> getWxList(Integer shId, Integer page, Integer size);

    List<ZpExamination> getWxList(Integer shId, Integer page, Integer size, Long categoryId);

    Set<Long> getWxCategoryIdsWithData(Integer shId);

    /**
     * MMS 考试目录：当前协会已上线、未截止、未删除的独立考试，分页返回。
     */
    Map<String, Object> getMmsExaminationList(Integer shId, Integer page, Integer size, Long categoryId);

    /**
     * MMS 考试目录分类：只返回当前协会独立考试目录中实际有数据的分类。
     */
    List<XhyClassification> getMmsExaminationCategories(Integer shId);

    /**
     * MMS 考试报名详情：安全字段 + 当前协会考试报名配置 id，不返回完整考试配置。
     */
    MmsExaminationRegistrationDetailVo getMmsExaminationRegistrationDetail(Long examinationId, Integer shId);

    /**
     * MMS 考试报名准入：考试归属当前协会、为独立考试、已上线、未删除且未截止。
     */
    ZpExamination getMmsExaminationForRegistration(Long examinationId, Integer shId);

    Map<String, Object> getExaminationUsers(Long examinationId, String keyword, Integer page, Integer size);

    /**
     * 查询在线考试报名列表，包含动态表单答案。
     */
    Map<String, Object> getExaminationUsers(ExaminationSignUserSearchDto dto);

    List<ExaminationUserVo> getExaminationUsers(Long examinationId, String keyword);

    String exportUsers(Long examinationId);

    /**
     * 按指定列异步导出在线考试报名列表。
     */
    String exportUsers(ExaminationSignUserSearchDto dto, Long taskId);

    void deleteExamResultById(Long id, Integer shId);

    ZpExaminationResult getLastExamResult(Long examinationId, Long signUserId, Long userId, Integer examinationType);

    /**
     * 获取考试详情
     *
     * @param id       考试id
     * @param userId   微信openId
     * @param cacheKey
     * @return 考试详情
     */
    ZpExamination getExaminationDetail(Long id, Long userId, String cacheKey);

    /**
     * 考试复制
     *
     * @param shId               商会id
     * @param examinationId      要复制的考试id
     * @param newExaminationName 新考试的名称
     * @param hasSignInfo 是否有报名信息 课程关联的考试没有报名信息
     */
    Long copyExamination(Integer shId, Long examinationId, String newExaminationName, boolean hasSignInfo);

    ZpExaminationResult getExistResult(Long examId, List<Long> signUserIds);

    BigDecimal getActResitFee(ZpLogin login, Long suId);

    String exportResultDetail(Long resultId);

    /**
     * 管理端导出成绩明细时按成绩记录 id + 当前租户查询，避免跨租户导出。
     */
    String exportResultDetail(Long resultId, Integer shId);

    XhySignUpFee getResitFee(Long suId);

    /**
     * 按报名人解析其所属报名配置上的补考费用（与 {@link #getActResitFee} 所用报名配置一致；培训带考试时取培训报名配置，不取考试报名配置）。
     */
    XhySignUpFee getResitFeeBySignUserId(Long signUserId);

    List<TkQuestionnaireQuestions> getQuestionRandom(Long examinationId, Integer shId, Integer examinationType, Long userId, boolean needTimer);

    List<RaceExaminationVo> getRaceExaminationList(Integer shId, Long raceId);

    List<TrainingExamRegisterCountBo> getPartakeNumGroupByExamIds(Integer shId, List<Long> examIds);

    List<TrainingExamRegisterCountBo> getPassNumGroupByExamIds(Integer shId, List<Long> examIds);

    List<TkQuestionnaireQuestions> getExaminationQuestionsWithResult(Integer shId, Long examinationResultId, boolean needScore);

    /** 查询当前用户已交答卷的题目与实际试卷信息，不依赖入口页面传递试卷名称。 */
    ExaminationResultDto getExaminationAnswerDetail(Integer shId, Long examinationResultId, Long userId);

    ZpExaminationResult commit(ExaminationCommitDto commitDto);

    int remainExamTimes(Long signUserId, Long examinationId, Integer examType);

    ZpExamination getExaminationBySignUserId(Long signUserId);

    void addResit(XhyExaminationResit examinationResit);

    void updateExaminationResitEffective(Integer shId, Integer id, boolean effective);

    Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireId, Integer examinationType);

    /**
     * 获取考试题型设置（按题库分组），用于题库分开抽题方式配置页面。
     * 返回结构：外层 key 为题库id，0 表示"不限题库统一抽题"（跨题库合并的桶）；内层 key 为题型。
     *
     * @param examinationId    考试id（新增时为 null）
     * @param questionnaireIds 当前考试选中的题库id集合
     * @param examinationType  考试类型 1 正式 0 模拟
     * @param bankMode         抽题方式 0 不限题库统一抽题 1 各题库分开抽题
     */
    Map<Integer, Map<Integer, ZpExaminationSetting>> getExaminationSettingByBank(Long examinationId,
                                                                                 List<Integer> questionnaireIds,
                                                                                 Integer examinationType,
                                                                                 Integer bankMode);

    void deleteExamination(Long examinationId);

    ZpExamination getDetail(Long id);

    /**
     * 管理端按考试 id + 当前租户查询详情，避免按 id 横向读取其它协会考试。
     */
    ZpExamination getDetail(Long id, Integer shId);

    void updatePublishStatus(Long examinationId, Boolean publishStatus);

    List<ZpExaminationResult> getExaminationResultsWithRank(Integer shId, Long examinationId, String keyword, Integer rankRule);

    ZpExaminationResult getScore(Integer shId, List<Long> examIds, Long userId);

    Map<String, Object> getDailyAnswerExaminationList(Integer shId, Integer page, Integer size);

    List<DailyAnswerUserRankVo> getUserRank(Integer shId, Long examinationId);

    List<ZpExaminationResult> getExaminationResultByUserIdAndExamId(Integer shId, Long userId, Long examinationId);

    List<DailyAnswerRegionRankVo> regionRank(Integer shId, Long examinationId, Date startTime, Date endTime, boolean periodStat);

    /**
     * 每日答题题目准确率统计
     */
    List<DailyAnswerQuestionStatVo> questionStat(Integer shId, Long examinationId, Date startTime, Date endTime);

    DailyAnswerUserDataVo dailyAnswerUserDetail(Integer shId, Long examinationId, Long userId);

    List<DailyAnswerUserRankVo> getUserLastAnswerTime(List<Long> userIds, Long examinationId);

    String batchExportResultDetail(BatchExamResultExportDto exportDto, Long taskId);

    void resitFree(ZpLogin login, Long examinationId, Long signUserId);

    Boolean offlinePayCheck(Integer shId, Long signUserId);

    void deleteExaminationResult(List<Long> examinationIds, Long userId);

    List<ZpExaminationResult> getResultsBySignUserIds(List<Long> signUserIds);

    Map<String, Object> getExerciseRecords(Long examinationId, Integer page, Integer size);

    String exportExerciseRecords(Long examinationId);

    ExaminationResultDto partakeExamination(Long examinationId, Integer shId, Integer examinationType, Long userId, Long signUserId);

    /** 模拟选卷仅接受本场绑定的试卷；未传 paperId 的旧客户端沿用首卷，未交卷时恢复原答卷。 */
    ExaminationResultDto partakeExamination(Long examinationId, Integer shId, Integer examinationType, Long userId,
                                          Long signUserId, Long paperId);

    void commitQuestion(SingleQuestionCommitDto commitDto);

    ZpExaminationResult finishExamination(Long resultId);

    /** 小程序交卷只返回本次签名所需的已公布成绩，不改变原成绩查询规则。 */
    Map<String, Object> finishWxExamination(Long userId, Long resultId);

    /** 交卷后独立确认签名，失败不回滚交卷及成绩。 */
    void confirmResultSign(Long userId, Long resultId, String signPic);

    /** 培训、继续教育按完整报名范围判断签名列，不随分页和成绩筛选变化。 */
    boolean hasSignConfirmResult(Integer shId, Long suId, Integer examType, Long userId);

    /**
     * MMS 专用考试说明：校验当前用户报名归属后返回考试详情。
     */
    ZpExamination getMmsExaminationDetail(Long examinationId, Long userId, Long signUserId);

    /**
     * MMS 专用开考：用户、租户、报名和考试规则均由服务端校验。
     */
    ExaminationResultDto partakeMmsExamination(Long examinationId, Integer examinationType, Long userId, Long signUserId);

    /** MMS 模拟选卷，沿用报名、学习门槛与次数校验。 */
    ExaminationResultDto partakeMmsExamination(Long examinationId, Integer examinationType, Long userId, Long signUserId, Long paperId);

    /**
     * MMS 专用逐题保存：只允许修改当前用户未交卷的答卷。
     */
    void commitMmsQuestion(Long userId, SingleQuestionCommitDto commitDto);

    /**
     * MMS 专用交卷：校验答卷归属，按原公布规则返回当场签名所需的成绩。
     */
    Map<String, Object> finishMmsExamination(Long userId, Long resultId);

    /** MMS 成绩签名沿用该端考试准入范围，独立保存，不改变交卷成绩。 */
    void confirmMmsResultSign(Long userId, Long resultId, String signPic);

    /**
     * MMS 专用剩余次数查询：报名记录必须属于当前用户。
     */
    int getMmsRemainExamTimes(Long userId, Long signUserId, Long examinationId, Integer examType);

    /**
     * MMS 专用成绩详情：服务端校验结果归属和公布状态后返回答题详情。
     */
    List<TkQuestionnaireQuestions> getMmsExaminationQuestionsWithResult(Long userId, Long examinationResultId);

    ZpExamination getExaminationDetail(Long id, Long userId);

    /** 指定报名记录查询模拟续考状态，结果同时限定当前 userId。 */
    ZpExamination getExaminationDetail(Long id, Long userId, Long signUserId);

    List<ZpExamination> getListByType(Integer shId, String title, Integer type);

    void setExaminationScore(List<TrainingUserVo> users);

    /**
     * 为报名列表行填充考试得分（与 {@link #setExaminationScore(List)} 同数据源，写 transient score）
     */
    void setExaminationScoreForSignUpUsers(List<XhySignUpUser> users);

    /**
     * 按报名记录 id 对应的考试 id，取该场考试的正式考试（examinationType=1）最高分写入 {@link XhySignUpUser#setScore(Double)}。
     * 用于继续教育等「套餐决定考试」场景；map 中无记录的报名人不写分。
     */
    void setExaminationScoreForSignUsersByExamMap(List<XhySignUpUser> users, Map<Long, Long> signUserIdToExaminationId);

    List<ExaminationResultVo> getExamResultList(Integer shId, Long suId, Long formId, Boolean pass, String keyword,
                                                Integer examType, String sortField, String sortType, Long userId,
                                                Integer correctStatus);

    /**
     * 当前考试/类型下的待批改份数。
     */
    int countNeedCorrect(Integer shId, Long suId, Integer examType, Long userId);
}
