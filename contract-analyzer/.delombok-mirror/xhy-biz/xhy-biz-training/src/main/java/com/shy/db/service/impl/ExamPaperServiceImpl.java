package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyExerciseMapper;
import com.shy.db.dao.ZpExamPaperMapper;
import com.shy.db.dao.ZpExamPaperQuestionMapper;
import com.shy.db.dao.ZpExaminationMapper;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.entity.ZpExamPaper;
import com.shy.db.entity.ZpExamPaperQuestion;
import com.shy.db.entity.ZpExamination;
import com.shy.db.entity.ZpExaminationSetting;
import com.shy.db.enums.ExaminationQuestionType;
import com.shy.db.service.ExamPaperService;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.util.ZPExample;
import com.shy.db.bo.ExamPaperSettingBo;
import com.shy.db.bo.ExamPaperTypeScoreBo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 考试试卷服务实现。
 *
 * @author backend
 */
@Service
public class ExamPaperServiceImpl implements ExamPaperService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExamPaperServiceImpl.class);
    @Resource
    private ZpExamPaperMapper examPaperMapper;
    @Resource
    private ZpExamPaperQuestionMapper examPaperQuestionMapper;
    @Resource
    private ZpExaminationMapper examinationMapper;
    @Resource
    private XhyExerciseMapper exerciseMapper;
    @Resource
    private QuestionnaireService questionnaireService;

    @Override
    public Map<String, Object> getList(Integer shId, Integer composeType, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<?> list = examPaperMapper.getList(shId, composeType);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("count", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    public ZpExamPaper getDetail(Long id, Integer shId) {
        ZpExamPaper paper = examPaperMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(paper == null || Boolean.TRUE.equals(paper.getDeleted()), "未找到试卷！");
        List<ZpExamPaperQuestion> questions = getQuestionRowsByPaperId(id);
        paper.setQuestionList(questions);
        // 编辑统一按手动选题：回显已固定题目与题型分值（随机抽取的抽题规则为一次性生成参数，不落库、不回显）
        paper.setTypeScoreList(buildTypeScoreList(questions));
        return paper;
    }

    @Override
    public ZpExamPaper getById(Long paperId, Integer shId) {
        if (paperId == null || paperId == 0) {
            return null;
        }
        ZpExamPaper paper = examPaperMapper.selectByPrimaryKey(paperId);
        if (paper == null || Boolean.TRUE.equals(paper.getDeleted()) || !Objects.equals(paper.getShId(), shId)) {
            return null;
        }
        return paper;
    }

    @Override
    public List<ZpExamPaper> getByIds(List<Long> paperIds, Integer shId) {
        if (CollUtil.isEmpty(paperIds) || shId == null) {
            return new ArrayList<>();
        }
        List<Long> validIds = paperIds.stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        List<ZpExamPaper> papers = new ArrayList<>();
        for (List<Long> batchIds : Lists.partition(validIds, CallerStackUtil.DEFAULT_BATCH_SIZE)) {
            ZPExample example = new ZPExample(ZpExamPaper.class);
            example.and().andIn("id", batchIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
            papers.addAll(examPaperMapper.selectByExample(example));
        }
        return papers;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPaper(ZpExamPaper paper) {
        validateBase(paper);
        if (paper.getComposeType() == null) {
            paper.setComposeType(1);
        }
        Date now = new Date();
        paper.setId(SequenceUtils.getLongSequence());
        paper.setCreateTime(now);
        paper.setUpdateTime(now);
        paper.setDeleted(false);
        examPaperMapper.insertSelective(paper);
        buildAndSaveQuestions(paper);
        return paper.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePaper(ZpExamPaper paper) {
        ZpExamPaper db = paper.getShId() == null ? examPaperMapper.selectByPrimaryKey(paper.getId()) : examPaperMapper.selectByPrimaryKeyWithTenant(paper.getId(), paper.getShId());
        AssertUtils.error(db == null || Boolean.TRUE.equals(db.getDeleted()), "未找到试卷！");
        // 组卷方式标识沿用入库时的方式（随机抽取仅新建时一次性生成，编辑统一按手动选题处理）
        paper.setComposeType(db.getComposeType());
        validateBase(paper);
        paper.setUpdateTime(new Date());
        examPaperMapper.updateByPrimaryKeySelective(paper);
        // 编辑统一按手动选题重建固定题目（随机/手动一致）
        clearPaperContent(paper.getId());
        List<Integer> qIds = parseIds(paper.getQuestionnaireId());
        AssertUtils.error(qIds.isEmpty(), "请选择关联题库！");
        List<ZpExamPaperQuestion> rows = buildManualQuestions(paper, qIds);
        if (!rows.isEmpty()) {
            examPaperQuestionMapper.batchInsertSelectiveWithoutGeneratedKeys(rows);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePaper(Long id, Integer shId) {
        ZpExamPaper paper = examPaperMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(paper == null || Boolean.TRUE.equals(paper.getDeleted()), "未找到试卷！");
        AssertUtils.error(isReferencedByExam(id, shId), "该试卷已被考试引用，无法删除！");
        AssertUtils.error(exerciseMapper.countByPaperId(shId, id) > 0, "该试卷已被练习引用，无法删除！");
        ZpExamPaper update = new ZpExamPaper();
        update.setId(id);
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        examPaperMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public List<TkQuestionnaireQuestions> getPaperQuestionList(Long paperId, Integer shId) {
        List<ZpExamPaperQuestion> rows = getQuestionRowsByPaperId(paperId);
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer, Double> scoreMap = rows.stream().collect(Collectors.toMap(ZpExamPaperQuestion::getQuestionId, ZpExamPaperQuestion::getScore, (a, b) -> a));
        List<TkQuestionnaireQuestions> questions = loadQuestionsInOrder(shId, rows, true);
        questions.forEach(q -> {
            q.setScore(scoreMap.get(q.getId()));
            markCorrectOptions(q);
        });
        return questions;
    }

    @Override
    public List<TkQuestionnaireQuestions> getPaperQuestions(Integer shId, Long paperId) {
        List<ZpExamPaperQuestion> rows = getQuestionRowsByPaperId(paperId);
        AssertUtils.error(rows.isEmpty(), "试卷题目为空，请联系秘书处！");
        return loadQuestionsInOrder(shId, rows, true);
    }

    @Override
    public List<ZpExaminationSetting> buildScoringSettings(ZpExamination examination, Integer examinationType) {
        return buildScoringSettings(examination, examinationType, resolvePaperId(examination, examinationType));
    }

    @Override
    public List<ZpExaminationSetting> buildScoringSettings(ZpExamination examination, Integer examinationType, Long paperId) {
        if (paperId == null || paperId == 0) {
            return new ArrayList<>();
        }
        List<ZpExamPaperQuestion> rows = getQuestionRowsByPaperId(paperId);
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, ZpExaminationSetting> settingMap = new LinkedHashMap<>();
        for (ZpExamPaperQuestion row : rows) {
            int qId = row.getQuestionnaireId() == null ? 0 : row.getQuestionnaireId();
            // (题型,题库) 精确配置 + (题型,0) 兜底，保证自动判分能命中分值
            accumulateSetting(settingMap, row, qId);
            accumulateSetting(settingMap, row, 0);
        }
        return new ArrayList<>(settingMap.values());
    }

    /* ============================ 私有方法 ============================ */
    /**
     * 根据组卷方式构造并落库固定题目（随机抽取按规则抽题，手动选题按所选题目）。
     */
    private void buildAndSaveQuestions(ZpExamPaper paper) {
        List<Integer> qIds = parseIds(paper.getQuestionnaireId());
        AssertUtils.error(qIds.isEmpty(), "请选择关联题库！");
        List<ZpExamPaperQuestion> rows = isManual(paper.getComposeType()) ? buildManualQuestions(paper, qIds) : buildRandomQuestions(paper, qIds);
        if (!rows.isEmpty()) {
            examPaperQuestionMapper.batchInsertSelectiveWithoutGeneratedKeys(rows);
        }
    }

    /**
     * 随机抽取：校验抽题规则与可用题量，按规则从题库抽取一份固定题目（规则仅作参数，不落库）。
     */
    private List<ZpExamPaperQuestion> buildRandomQuestions(ZpExamPaper paper, List<Integer> qIds) {
        List<ExamPaperSettingBo> settings = paper.getSettings();
        AssertUtils.error(CollUtil.isEmpty(settings), "请先设置抽题规则！");
        int bankMode = paper.getBankMode() == null ? 0 : paper.getBankMode();
        validateSettings(paper, settings, qIds, bankMode);
        Map<Integer, Map<Integer, List<Integer>>> pool = questionnaireService.getQuestionsByQuestionnaireIds(paper.getShId(), qIds);
        List<ExamPaperSettingBo> sorted = settings.stream().sorted(Comparator.comparing(s -> s.getSortOrder() == null ? 0 : s.getSortOrder())).collect(Collectors.toList());
        List<ZpExamPaperQuestion> rows = new ArrayList<>();
        Date now = new Date();
        int sort = 0;
        for (ExamPaperSettingBo setting : sorted) {
            int count = setting.getNum() == null ? 0 : setting.getNum();
            if (count == 0) {
                continue;
            }
            List<int[]> candidates = collectCandidates(pool, setting.getQuestionType(), bankMode, setting.getQuestionnaireId());
            AssertUtils.error(candidates.size() < count, "出题失败，" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "题目数量不足！");
            Collections.shuffle(candidates);
            Double score = setting.getScore();
            for (int i = 0; i < count; i++) {
                int[] picked = candidates.get(i);
                rows.add(buildRow(paper, picked[1], picked[0], setting.getQuestionType(), score, sort++, now));
            }
        }
        return rows;
    }

    /**
     * 手动选题：按所选题目与题型分值构造固定题目，并校验总分。
     */
    private List<ZpExamPaperQuestion> buildManualQuestions(ZpExamPaper paper, List<Integer> qIds) {
        List<Integer> questionIds = paper.getQuestionIds() == null ? new ArrayList<>() : paper.getQuestionIds().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        AssertUtils.error(questionIds.isEmpty(), "请先手动选题！");
        AssertUtils.error(CollUtil.isEmpty(paper.getTypeScoreList()), "请设置题型分值！");
        Map<Integer, Double> typeScoreMap = paper.getTypeScoreList().stream().filter(e -> e.getQuestionType() != null).collect(Collectors.toMap(ExamPaperTypeScoreBo::getQuestionType, ExamPaperTypeScoreBo::getScore, (a, b) -> a));
        Map<Integer, TkQuestionnaireQuestions> questionMap = questionnaireService.getQuestionList(paper.getShId(), questionIds, false).stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, e -> e, (a, b) -> a));
        AssertUtils.error(questionMap.size() != questionIds.size(), "部分题目不存在或已删除，请重新选题！");
        List<ZpExamPaperQuestion> rows = new ArrayList<>();
        Date now = new Date();
        double total = 0.0;
        int sort = 0;
        for (Integer questionId : questionIds) {
            TkQuestionnaireQuestions question = questionMap.get(questionId);
            Double score = typeScoreMap.get(question.getQuestionType());
            AssertUtils.error(score == null, "存在未设置分值的题型，请检查选题设置！");
            total += score;
            rows.add(buildRow(paper, question.getQuestionnaireId(), questionId, question.getQuestionType(), score, sort++, now));
        }
        AssertUtils.error(total != (double) paper.getFullCredit(), "题目总分" + total + "分，与试卷满分" + paper.getFullCredit() + "分不相等，保存失败！");
        return rows;
    }

    /**
     * 校验随机抽题规则：题型合法、各题型数量不超过题库可用题量、总分与满分一致。
     */
    private void validateSettings(ZpExamPaper paper, List<ExamPaperSettingBo> settings, List<Integer> qIds, int bankMode) {
        Set<Integer> allTypes = Arrays.stream(ExaminationQuestionType.values()).map(ExaminationQuestionType::getQuestionType).collect(Collectors.toSet());
        double total = 0.0;
        for (ExamPaperSettingBo setting : settings) {
            AssertUtils.error(!allTypes.contains(setting.getQuestionType()), "题目类型值不合法！");
            int num = setting.getNum() == null ? 0 : setting.getNum();
            double score = setting.getScore() == null ? 0.0 : setting.getScore();
            total += num * score;
            int questionCount;
            if (bankMode == 1) {
                AssertUtils.error(setting.getQuestionnaireId() == null || setting.getQuestionnaireId() <= 0 || !qIds.contains(setting.getQuestionnaireId()), "分开抽题配置缺少合法的题库id，保存失败！");
                questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(Collections.singletonList(setting.getQuestionnaireId()), setting.getQuestionType());
            } else {
                questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(qIds, setting.getQuestionType());
            }
            AssertUtils.error(num > questionCount, "设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！");
        }
        AssertUtils.error(total != (double) paper.getFullCredit(), "当前配置的总分" + total + "分，与试卷满分" + paper.getFullCredit() + "分不相等，保存失败！");
    }

    /**
     * 收集指定题型的候选题目，元素为 [题目id, 来源题库id]。
     */
    private List<int[]> collectCandidates(Map<Integer, Map<Integer, List<Integer>>> pool, Integer questionType, int bankMode, Integer bankId) {
        Map<Integer, List<Integer>> bankMap = pool.getOrDefault(questionType, new HashMap<>(0));
        List<int[]> candidates = new ArrayList<>();
        if (bankMode == 1) {
            for (Integer id : bankMap.getOrDefault(bankId, Collections.emptyList())) {
                candidates.add(new int[] {id, bankId});
            }
        } else {
            for (Map.Entry<Integer, List<Integer>> entry : bankMap.entrySet()) {
                for (Integer id : entry.getValue()) {
                    candidates.add(new int[] {id, entry.getKey()});
                }
            }
        }
        return candidates;
    }

    private ZpExamPaperQuestion buildRow(ZpExamPaper paper, Integer bankId, Integer questionId, Integer questionType, Double score, int sort, Date now) {
        ZpExamPaperQuestion row = new ZpExamPaperQuestion();
        row.setId(SequenceUtils.getLongSequence());
        row.setShId(paper.getShId());
        row.setPaperId(paper.getId());
        row.setQuestionnaireId(bankId);
        row.setQuestionId(questionId);
        row.setQuestionType(questionType);
        row.setScore(score);
        row.setSortOrder(sort);
        row.setCreateTime(now);
        return row;
    }

    /**
     * 按 (题型,题库) 累加生成等价的考试题型配置，用于复用考试计分逻辑。
     */
    private void accumulateSetting(Map<String, ZpExaminationSetting> settingMap, ZpExamPaperQuestion row, int qId) {
        String key = row.getQuestionType() + ":" + qId;
        ZpExaminationSetting setting = settingMap.get(key);
        if (setting == null) {
            setting = new ZpExaminationSetting();
            setting.setQuestionType(row.getQuestionType());
            setting.setQuestionnaireId(qId);
            setting.setScore(row.getScore());
            setting.setNum(0);
            settingMap.put(key, setting);
        }
        setting.setNum(setting.getNum() + 1);
    }

    /**
     * 手动选题详情回显：由固定题目按题型归并出每题型分值。
     */
    private List<ExamPaperTypeScoreBo> buildTypeScoreList(List<ZpExamPaperQuestion> questions) {
        Map<Integer, Double> typeScore = new LinkedHashMap<>();
        for (ZpExamPaperQuestion q : questions) {
            typeScore.putIfAbsent(q.getQuestionType(), q.getScore());
        }
        return typeScore.entrySet().stream().map(e -> {
            ExamPaperTypeScoreBo bo = new ExamPaperTypeScoreBo();
            bo.setQuestionType(e.getKey());
            bo.setScore(e.getValue());
            return bo;
        }).collect(Collectors.toList());
    }

    private List<ZpExamPaperQuestion> getQuestionRowsByPaperId(Long paperId) {
        ZPExample example = new ZPExample(ZpExamPaperQuestion.class);
        example.or().andEqualTo("paperId", paperId);
        example.setOrderByClause("sort_order,id");
        return examPaperQuestionMapper.selectByExample(example);
    }

    private void clearPaperContent(Long paperId) {
        ZPExample questionExample = new ZPExample(ZpExamPaperQuestion.class);
        questionExample.or().andEqualTo("paperId", paperId);
        examPaperQuestionMapper.deleteByExample(questionExample);
    }

    private boolean isReferencedByExam(Long paperId, Integer shId) {
        return examinationMapper.countPaperReferences(paperId, shId) > 0;
    }

    @Override
    public List<Integer> listQuestionIdsInPaperOrder(Integer shId, List<Long> paperIds) {
        if (shId == null || CollUtil.isEmpty(paperIds)) {
            return new ArrayList<>();
        }
        List<Long> orderedIds = paperIds.stream().filter(id -> id != null && id > 0).collect(Collectors.toList());
        if (orderedIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> aliveIds = getByIds(orderedIds, shId).stream().map(ZpExamPaper::getId).collect(Collectors.toSet());
        if (aliveIds.isEmpty()) {
            return new ArrayList<>();
        }
        ZPExample example = new ZPExample(ZpExamPaperQuestion.class);
        example.and().andEqualTo("shId", shId).andIn("paperId", new ArrayList<>(aliveIds));
        Map<Long, List<Integer>> questionIdsByPaper = examPaperQuestionMapper.selectByExample(example).stream().filter(row -> row.getQuestionId() != null).collect(Collectors.groupingBy(ZpExamPaperQuestion::getPaperId, Collectors.collectingAndThen(Collectors.toList(), rows -> rows.stream().sorted(Comparator.comparing(ZpExamPaperQuestion::getSortOrder, Comparator.nullsLast(Integer::compareTo)).thenComparing(ZpExamPaperQuestion::getId, Comparator.nullsLast(Long::compareTo))).map(ZpExamPaperQuestion::getQuestionId).collect(Collectors.toList()))));
        return orderedIds.stream().map(questionIdsByPaper::get).filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
    }

    /**
     * 按固定题目顺序加载题目内容。
     */
    private List<TkQuestionnaireQuestions> loadQuestionsInOrder(Integer shId, List<ZpExamPaperQuestion> rows, boolean needOptions) {
        List<Integer> ids = rows.stream().map(ZpExamPaperQuestion::getQuestionId).distinct().collect(Collectors.toList());
        Map<Integer, TkQuestionnaireQuestions> questionMap = questionnaireService.getQuestionList(shId, ids, needOptions).stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, e -> e, (a, b) -> a));
        List<TkQuestionnaireQuestions> result = new ArrayList<>();
        for (ZpExamPaperQuestion row : rows) {
            TkQuestionnaireQuestions question = questionMap.get(row.getQuestionId());
            if (question != null) {
                result.add(question);
            }
        }
        return result;
    }

    /**
     * 为选择题选项标记正确答案，便于后台只读展示。
     */
    private void markCorrectOptions(TkQuestionnaireQuestions question) {
        if (!question.isSelectQuestion() || CollUtil.isEmpty(question.getList()) || StringUtils.isBlank(question.getCorrectOptions())) {
            return;
        }
        List<String> correct = Arrays.asList(question.getCorrectOptions().split(","));
        for (TkQuestionnaireOptions option : question.getList()) {
            option.setCorrect(option.getId() != null && correct.contains(option.getId().toString()));
        }
    }

    private void validateBase(ZpExamPaper paper) {
        AssertUtils.error(StringUtils.isBlank(paper.getTitle()), "请输入试卷名称！");
        AssertUtils.error(paper.getFullCredit() == null || paper.getFullCredit() <= 0, "请设置正确的满分！");
        AssertUtils.error(paper.getPassCredit() == null || paper.getPassCredit() < 0, "请设置正确的及格分！");
        AssertUtils.error(paper.getPassCredit() > paper.getFullCredit(), "及格分不能大于满分！");
        AssertUtils.error(StringUtils.isBlank(paper.getQuestionnaireId()), "请选择关联题库！");
        checkTitleExist(paper);
    }

    private void checkTitleExist(ZpExamPaper paper) {
        ZPExample example = new ZPExample(ZpExamPaper.class);
        Example.Criteria criteria = example.and().andEqualTo("title", paper.getTitle()).andEqualTo("shId", paper.getShId()).andEqualTo("deleted", 0);
        if (paper.getId() != null) {
            criteria.andNotEqualTo("id", paper.getId());
        }
        AssertUtils.error(examPaperMapper.selectCountByExample(example) > 0, "试卷名称已存在！");
    }

    private Long resolvePaperId(ZpExamination examination, Integer examinationType) {
        Long paperId = (examinationType != null && examinationType == 0) ? examination.getSimulationPaperId() : examination.getPaperId();
        // 模拟考试未单独配置试卷时退回使用正式试卷
        if ((paperId == null || paperId == 0) && examinationType != null && examinationType == 0) {
            paperId = examination.getPaperId();
        }
        return paperId;
    }

    private boolean isManual(Integer composeType) {
        return composeType != null && composeType == 2;
    }

    private List<Integer> parseIds(String ids) {
        if (StringUtils.isBlank(ids)) {
            return new ArrayList<>();
        }
        return Arrays.stream(ids.split(",")).filter(StringUtils::isNotBlank).map(String::trim).map(Integer::parseInt).distinct().collect(Collectors.toList());
    }
}
