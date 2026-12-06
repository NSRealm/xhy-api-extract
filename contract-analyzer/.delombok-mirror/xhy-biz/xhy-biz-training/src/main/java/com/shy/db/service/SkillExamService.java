package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.db.entity.XhySkillExam;
import com.shy.db.entity.XhySkillExamPaper;
import com.shy.db.entity.XhySkillExamScore;
import com.shy.db.entity.XhySkillExamUser;
import com.shy.db.entity.XhySkillExaminer;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 职业技能认定
 */
public interface SkillExamService {

    Map<String, Object> getExamList(Integer shId, Integer page, Integer size, String title);

    /**
     * @param publishedOnly true 时仅返回已上线批次
     * @param examinerUserId 非空时仅返回该考评员关联的批次（MMS 考评员端）
     */
    Map<String, Object> getExamList(Integer shId, Integer page, Integer size, String title, Boolean publishedOnly, Long examinerUserId);

    XhySkillExam getExamDetail(Long id, Integer shId);

    Long addExam(XhySkillExam exam);

    /**
     * 复制批次：复制批次信息 + 报名配置（含报名表单）+ 考卷（含打分表单），不复制考评员与报名考生。
     * 副本名称＝源名称 + "-副本"，状态为下线。
     *
     * @param id   源批次 id
     * @param shId 商会 id
     * @return 新批次 id
     */
    Long copyExam(Long id, Integer shId);

    void updateExam(XhySkillExam exam);

    void deleteExam(Integer shId, Long id);

    void online(Long id, Boolean publishStatus);

    /**
     * 管理端上下线考试批次：按当前登录租户校验批次归属。
     */
    void online(Integer shId, Long id, Boolean publishStatus);

    List<XhySkillExamPaper> getPaperList(Long examId, Integer shId);

    XhySkillExamPaper getPaperDetail(Long paperId, Integer shId);

    Long addPaper(XhySkillExamPaper paper);

    void updatePaper(XhySkillExamPaper paper);

    /**
     * 绑定打分表单到指定认定批次考卷（任务 3990：AI 开放技能用）
     * 校验批次存在、表单存在且为打分表单（useTo=3），写入该批次唯一考卷的 form_id
     */
    void bindingPaperForm(Integer shId, Long examId, Long formId);

    void deletePaper(Integer shId, Long paperId);

    Map<String, Object> getExaminerList(Integer shId, Long examId, Integer page, Integer size);

    /**
     * 添加批次考评员（系统用户，不要求专家身份）
     *
     * @param userIds 系统用户 id 列表
     */
    void addExaminers(Integer shId, Long examId, List<Long> userIds);

    void deleteExaminer(Integer shId, Long id);

    /**
     * 考评员导入模板（姓名、手机号两列）
     *
     * @return 模板文件 url
     */
    String getExaminerImportTemplate(Integer shId);

    /**
     * 导入考评员：按手机号匹配本协会系统用户；不在系统/文件内重复/已在名单的跳过。
     *
     * @return { successCount, failCount, failReasons }
     */
    Map<String, Object> importExaminers(Integer shId, Long examId, MultipartFile file) throws IOException;

    /**
     * 是否为有效考评员（关联了批次，examId 非空；旧全局数据无效）
     */
    boolean isExaminer(Integer shId, Long userId);

    /**
     * 是否为指定批次的考评员
     */
    boolean isExamExaminer(Integer shId, Long examId, Long userId);

    /**
     * 是否为指定考卷所属批次的考评员
     */
    boolean isPaperExaminer(Integer shId, Long paperId, Long userId);

    /**
     * 报名考生列表（sign_up_user），管理端导入/报名管理用
     */
    Map<String, Object> getCandidateList(Integer shId, Long examId, String keyword, Integer page, Integer size);

    /**
     * 考评考生列表（exam_user）；evaluateStatus：null全部，0待考评，2已考评
     */
    Map<String, Object> getExamUserCandidateList(Integer shId, Long examId, Long paperId, String keyword,
                                                 Integer evaluateStatus, Integer page, Integer size);

    /**
     * 打分页字段：带已有答案；他人已评字段标记 disabled
     */
    List<FormFieldBo> getPaperPageFieldsForScore(Integer shId, Long paperId, Long signUserId, Long pageId,
                                                 Long examinerUserId);

    /**
     * 考卷试题：返回各页及页内打分表单字段（试题内容）
     */
    Map<String, Object> getPaperPagesForScore(Integer shId, Long paperId, Long signUserId, Long examinerUserId);

    /**
     * 管理端只读：按 examUserId 拉取考卷试题+答案（全部字段不可编辑）
     */
    Map<String, Object> getPaperPagesForView(Integer shId, Long paperId, Long examUserId);

    /**
     * 导入考生：解析 Excel 创建/更新用户，并写入报名记录与表单答案
     *
     * @return 成功导入人数
     */
    int importCandidates(Integer shId, Long examId, MultipartFile file) throws IOException;

    /**
     * 删除报名考生：同步软删报名记录与考生拓展/评分
     */
    void deleteCandidate(Integer shId, Long examId, Long signUserId, Long optUserId);

    Map<String, Object> getScoreResultList(Integer shId, Long examId, Long paperId, String keyword, Integer scoreStatus,
                                           Integer passStatus, Integer page, Integer size);

    /**
     * 成绩结果导出：按筛选条件（含通过/未通过）导出 Excel，返回文件 URL
     */
    String exportScoreResult(Integer shId, Long examId, Long paperId, String keyword, Integer scoreStatus, Integer passStatus);

    XhySkillExamUser getOrCreateExamUser(Integer shId, Long paperId, Long signUserId, Long examinerUserId);

    List<XhySkillExamScore> getScoresByExamUser(Long examUserId, Integer shId);

    /**
     * 考生某考卷的大题评分明细
     */
    List<XhySkillExamScore> getScoresByExamUser(Long examUserId, Integer shId, Long paperId);

    /**
     * 提交某大题页评分：支持本人重复提交更新；他人已评该页则冲突提示。
     * 评分项可空（允许部分不选）。
     */
    Long submitPageScore(Integer shId, Long paperId, Long signUserId, Long pageId, Long examinerUserId,
                         List<FormFieldBo> answers);

    /**
     * 弃考：本卷全部评分项记 0 分，考生状态改为已弃考。来源仍记考评员提交。
     *
     * @param signUrl 本卷存在手写签名字段时必填
     * @return 考生拓展记录 id
     */
    Long abandonScore(Integer shId, Long paperId, Long signUserId, Long examinerUserId, String signUrl);

    XhySkillExamScore getScoreDetail(Long scoreId, Integer shId);

    /**
     * 秘书处修改某大题页评分：整页激活（评分字段 + 非评分字段），
     * 评分字段已评 UPDATE、未评 INSERT，并写一条修改日志（source_type=2）。
     *
     * @param examUserId     考生拓展记录 id（xhy_skill_exam_user.id）
     * @param operatorUserId 秘书处 user_id
     */
    Long submitScoreModify(Integer shId, Long paperId, Long examUserId, Long pageId, Long operatorUserId,
                           List<FormFieldBo> answers);

    /**
     * 考评记录（评分提交/修改日志）分页查询：按考试批次。
     */
    Map<String, Object> getScoreLogList(Integer shId, Long examId, Long paperId, String keyword,
                                        Integer page, Integer size);

    /**
     * 考评记录详情：试题页总分与各评分项「修改前 / 修改后」对比，首次评分项带标识。
     * 改造前的历史日志无快照，返回 hasSnapshot=false 且 changes 为空。
     */
    Map<String, Object> getScoreLogDetail(Integer shId, Long id);
}
