package com.shy.db.service;

import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpExamPaper;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationSetting;

import java.util.List;
import java.util.Map;

/**
 * 考试试卷服务：管理“考试 → 试卷 → 题库”中间层的固定试卷。
 *
 * @author backend
 */
public interface ExamPaperService {

    /**
     * 试卷分页列表。
     *
     * @param shId        商会id
     * @param composeType 组卷方式过滤，null 不过滤
     * @param page        页码
     * @param size        每页数量
     * @return {list, count}
     */
    Map<String, Object> getList(Integer shId, Integer composeType, Integer page, Integer size);

    /**
     * 试卷详情：手动选题回显 questionList 与 typeScoreList；
     * 随机抽取的抽题规则为一次性生成参数，不落库、不回显。
     */
    ZpExamPaper getDetail(Long id, Integer shId);

    /**
     * 获取试卷基础信息（含满分/及格分），供考试侧校验复用；不存在/已删除/非本商会返回 null。
     *
     * @param paperId 试卷id
     * @param shId    商会id
     */
    ZpExamPaper getById(Long paperId, Integer shId);

    /**
     * 批量获取本协会未删除试卷的基础信息，空集合返回空列表，不保证与入参顺序一致。
     */
    List<ZpExamPaper> getByIds(List<Long> paperIds, Integer shId);

    /**
     * 创建试卷：随机抽取按规则一次性抽取并固定题目，手动选题保存所选题目，统一落库 zp_exam_paper_question。
     *
     * @return 新试卷id
     */
    Long createPaper(ZpExamPaper paper);

    /**
     * 编辑试卷：统一按手动选题重建固定题目（随机抽取仅新建时一次性生成，编辑时与手动选题一致，可增删改题目）。
     */
    void updatePaper(ZpExamPaper paper);

    /**
     * 删除试卷（软删）。被考试或练习引用时禁止删除。
     */
    void deletePaper(Long id, Integer shId);

    /**
     * 按传入试卷顺序拼接固定题目 id。试卷已删除或没有题目时该卷不贡献题目，重复题目保留。
     */
    List<Integer> listQuestionIdsInPaperOrder(Integer shId, List<Long> paperIds);

    /**
     * 试卷固定题目列表（含选项与正确答案，仅用于后台只读展示）。
     */
    List<TkQuestionnaireQuestions> getPaperQuestionList(Long paperId, Integer shId);

    /**
     * 取试卷固定题目用于考试作答（含选项，保持题目顺序）。
     *
     * @param shId    商会id
     * @param paperId 试卷id
     */
    List<TkQuestionnaireQuestions> getPaperQuestions(Integer shId, Long paperId);

    /**
     * 由试卷固定题目构造与 {@link ZpExaminationSetting} 等价的计分配置，供考试自动判分/展示复用。
     * 同一题型同一题库的题目分值一致，按 (题型,题库) 归并，并补充 (题型,0) 兜底。
     *
     * @param examination     考试（含 source_type、paper_id、simulation_paper_id）
     * @param examinationType 考试类型 1 正式 0 模拟
     */
    List<ZpExaminationSetting> buildScoringSettings(ZpExamination examination, Integer examinationType);

    /**
     * 按答卷实际绑定的试卷构造计分配置，避免模拟考试多卷间串用分值。
     */
    List<ZpExaminationSetting> buildScoringSettings(ZpExamination examination, Integer examinationType, Long paperId);
}
