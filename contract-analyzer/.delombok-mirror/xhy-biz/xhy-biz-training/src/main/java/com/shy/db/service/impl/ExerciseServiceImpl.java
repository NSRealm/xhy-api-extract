package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.itfc.ExerciseEnable;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyExerciseMapper;
import com.shy.db.dao.XhyExerciseRecordMapper;
import com.shy.db.dao.XhyExerciseWrongQuestionMapper;
import com.shy.db.dao.XhyQuestionExerciseMapper;
import com.shy.db.entity.*;
import com.shy.db.service.ExamPaperService;
import com.shy.db.service.ExerciseService;
import com.shy.db.service.QuestionnaireService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExerciseRecordVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/12/13
 */
@Service
public class ExerciseServiceImpl implements ExerciseService {

    @Resource
    private QuestionnaireService questionnaireService;
    @Resource
    private ExamPaperService examPaperService;
    @Resource
    private XhyQuestionExerciseMapper questionExerciseMapper;
    @Autowired
    private XhyExerciseMapper exerciseMapper;
    @Autowired
    private XhyExerciseRecordMapper recordMapper;
    @Resource
    private XhyExerciseWrongQuestionMapper wrongQuestionMapper;

    @Override
    public Long createExercise(Integer shId, String questionnaireIds, List<Long> paperIds, Integer sourceType, Boolean openOn) {
        Integer normalizedSource = normalizeSourceType(sourceType);
        assertSourceConfigured(normalizedSource, questionnaireIds, paperIds, openOn);
        XhyExercise exercise = new XhyExercise();
        exercise.setId(SequenceUtils.getLongSequence());
        exercise.setShId(shId);
        exercise.setSourceType(normalizedSource);
        exercise.setQuestionnaireIds(questionnaireIds);
        exercise.setPaperIds(joinPaperIds(paperIds));
        exercise.setOpenOn(openOn);
        exercise.setCreateTime(new Date());
        exercise.setUpdateTime(new Date());
        exerciseMapper.insertSelective(exercise);
        return exercise.getId();
    }

    @Override
    public void updateExercise(Long exerciseId, String questionnaireIds, List<Long> paperIds, Integer sourceType, Boolean openOn) {
        Integer normalizedSource = normalizeSourceType(sourceType);
        assertSourceConfigured(normalizedSource, questionnaireIds, paperIds, openOn);
        exerciseMapper.updateExerciseConfig(exerciseId, normalizedSource, questionnaireIds, joinPaperIds(paperIds), openOn);
    }

    @Override
    public List<TkQuestionnaireQuestions> findQuestions(Integer shId, Long exerciseId, Long myUserId, List<Integer> questionIds) {
        XhyExerciseRecord unfinishRecord = unfinishRecord(myUserId, exerciseId);
        if (unfinishRecord == null) {
            throw new ValidateException("未找到练习刷题记录");
        }
        return exerciseQuestions(shId, unfinishRecord.getId(), questionIds);
    }

    @Override
    public void saveExerciseQuestion(XhyQuestionExercise exerciseQuestion) {
        XhyExerciseRecord unfinishedRecord = unfinishRecord(exerciseQuestion.getUserId(), exerciseQuestion.getExerciseId());
        AssertUtils.error(unfinishedRecord == null, "未找到刷题记录！");
        exerciseQuestion.setRecordId(unfinishedRecord.getId());
        saveQuestion(exerciseQuestion);
    }

    @Override
    public Object info(Integer shId, Long exerciseId, Long myUserId) {
        return recordInfo(myUserId, exerciseId, null);
    }

    @Override
    public XhyExercise getExercise(Long exerciseId) {
        return exerciseMapper.selectByPrimaryKey(exerciseId);
    }

    @Override
    public void dealExercise(ExerciseEnable exerciseEnable) {
        Integer sourceType = exerciseEnable.getExerciseSourceType();
        List<Long> paperIds = exerciseEnable.getExercisePaperIds();
        if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) {
            updateExercise(exerciseEnable.getExerciseId(), exerciseEnable.getExerciseQuestionnaire(), paperIds, sourceType, exerciseEnable.getOpenExercise());
        } else if (exerciseEnable.getOpenExercise() != null && exerciseEnable.getOpenExercise()) {
            exerciseEnable.setExerciseId(createExercise(exerciseEnable.getShId(), exerciseEnable.getExerciseQuestionnaire(), paperIds, sourceType, exerciseEnable.getOpenExercise()));
        }
    }

    @Override
    public void setExerciseInfo(ExerciseEnable exerciseEnable) {
        if (exerciseEnable.getExerciseId() != null && exerciseEnable.getExerciseId() > 0) {
            XhyExercise exercise = getExercise(exerciseEnable.getExerciseId());
            exerciseEnable.setOpenExercise(exercise.getOpenOn());
            exerciseEnable.setExerciseQuestionnaire(exercise.getQuestionnaireIds());
            exerciseEnable.setExerciseSourceType(exercise.getSourceType() == null ? 0 : exercise.getSourceType());
            exerciseEnable.setExercisePaperIds(parsePaperIds(exercise.getPaperIds()));
        }
    }

    @Override
    public XhyExerciseRecord unfinishRecord(Long userId, Long exerciseId) {
        ZPExample example = new ZPExample(XhyExerciseRecord.class);
        example.or().andEqualTo("userId", userId).andEqualTo("exerciseId", exerciseId)
                .andEqualTo("deleted", 0).andIsNull("finishTime");
        example.setOrderByClause("create_time desc");
        return recordMapper.selectByExampleLimitOne(example);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public Object recordInfo(Long userId, Long exerciseId, Long paperId) {
        XhyExercise exercise = exerciseMapper.selectByPrimaryKey(exerciseId);
        AssertUtils.error(exercise == null, "未找到练习！");
        List<Integer> questionIds = resolveQuestionIds(exercise, paperId);
        XhyExerciseRecord record = unfinishRecord(userId, exerciseId);
        //如果没有未结束的记录，创建一条新的记录
        if (record == null) {
            record = startExercise(userId, exerciseId);
        }

        //3, 查找已经做过的题目ID
        List<Integer> trueQuestionIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), true);
        List<Integer> falseQuestionIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), false);
        List<Integer> unKnowQuestIds = getMyExerciseQuestionIds(record.getShId(), record.getId(), null);

        Map<String, Object> result = new HashMap<>();
        result.put("allQuestionIds", questionIds);
        result.put("trueQuestionIds", trueQuestionIds);
        result.put("falseQuestionIds", falseQuestionIds);
        result.put("unKnowQuestIds", unKnowQuestIds);
        result.put("record", record);

        return result;
    }

    @Override
    public List<TkQuestionnaireQuestions> exerciseQuestions(Integer shId, Long recordId, List<Integer> questionIds) {
        //2, 获取题目
        List<TkQuestionnaireQuestions> questions = questionnaireService.getQuestionList(shId, questionIds, true);
        if(CollUtil.isEmpty(questions)){
            return null;
        }

        //3，设置我上一次填写的答案
        List<Integer> qIds = questions.stream().map(TkQuestionnaireQuestions::getId).collect(Collectors.toList());
        List<XhyQuestionExercise> myExercises = getMyExercises(shId, recordId, qIds);

        Map<Integer, XhyQuestionExercise> exerciseMap = myExercises.stream().collect(Collectors
                .toMap(XhyQuestionExercise::getQuestionId, e -> e, (a, b) -> a));
        for(TkQuestionnaireQuestions item : questions){
            if(exerciseMap.containsKey(item.getId())){
                XhyQuestionExercise exercise = exerciseMap.get(item.getId());
                item.setSelectOption(exercise.getSelectOption());
                item.setOtherOption(exercise.getOtherOption());
            }
        }

        return questions;
    }

    @Override
    public XhyExerciseRecord startExercise(Long userId, Long exerciseId) {
        XhyExerciseRecord unfinished = unfinishRecord(userId, exerciseId);
        AssertUtils.error(unfinished != null, "有未结束的记录，请先结束后开启新的练习！");
        XhyExercise exercise = exerciseMapper.selectByPrimaryKey(exerciseId);
        if (!exercise.getOpenOn()) {
            throw new ValidateException("暂不支持练习！");
        }
        if (isPaperSource(exercise)) {
            if (StringUtils.isBlank(exercise.getPaperIds())) {
                throw new ValidateException("请先配置练习试卷！");
            }
        } else if (StringUtils.isBlank(exercise.getQuestionnaireIds())) {
            throw new ValidateException("未配置刷题题库！");
        }
        XhyExerciseRecord record = new XhyExerciseRecord();
        record.setExerciseId(exerciseId);
        record.setUserId(userId);
        record.setId(SequenceUtils.getLongSequence());
        record.setShId(exercise.getShId());
        record.setCreateTime(new Date());
        recordMapper.insertSelective(record);
        return record;
    }

    @Override
    public void saveQuestion(XhyQuestionExercise exerciseQuestion) {
        if(CommonUtil.isBlank(exerciseQuestion.getSelectOption()) && CommonUtil.isBlank(exerciseQuestion.getOtherOption())){
            throw new ValidateException("答案不能为空");
        }
        XhyExerciseRecord record = recordMapper.selectByPrimaryKey(exerciseQuestion.getRecordId());
        if (record.getFinishTime() != null) {
            throw new ValidateException("练习已结束，无法提交答案！");
        }
        // 按题目类型判断答案是否正确
        TkQuestionnaireQuestions questions = questionnaireService.findQuestionById(exerciseQuestion.getShId(), exerciseQuestion.getQuestionId());
        boolean correct = true;
        if (CommonUtil.isNotBlank(questions.getCorrectOptions())) {
            if (questions.isSelectQuestion()) {
                // 选择题（单选/多选/不定项）：比较 selectOption
                String selectOption = CommonUtil.isNotBlank(exerciseQuestion.getSelectOption()) ? exerciseQuestion.getSelectOption() : "";
                String sortAnswers = StringUtils.join(Arrays.stream(questions.getCorrectOptions().split(",")).sorted().collect(Collectors.toList()));
                String sortOptions = StringUtils.join(Arrays.stream(selectOption.split(",")).sorted().collect(Collectors.toList()));
                correct = sortAnswers.equalsIgnoreCase(sortOptions);
            } else {
                // 非选择题（填空/判断/问答）：比较 otherOption
                String otherOption = CommonUtil.isNotBlank(exerciseQuestion.getOtherOption()) ? exerciseQuestion.getOtherOption() : "";
                correct = otherOption.equalsIgnoreCase(questions.getCorrectOptions());
            }
        }
        exerciseQuestion.setCorrect(correct);

        // 答错时自动加入错题集
        if (!correct && exerciseQuestion.getExaminationId() != null) {
            addWrongQuestion(exerciseQuestion);
        }

        XhyQuestionExercise exist = findByRecordIdAndQuestionId(exerciseQuestion.getShId(), exerciseQuestion.getRecordId(), exerciseQuestion.getQuestionId());

        if(exist == null){
            exerciseQuestion.setId(SequenceUtils.getLongSequence());
            questionExerciseMapper.insertSelective(exerciseQuestion);
        }else{
            exerciseQuestion.setId(exist.getId());
            questionExerciseMapper.updateByPrimaryKeySelective(exerciseQuestion);
        }
    }

    @Override
    public void endExercise(Long recordId) {
        XhyExerciseRecord record = recordMapper.selectByPrimaryKey(recordId);
        AssertUtils.error(record == null, "未找到刷题记录！");
        record.setFinishTime(new Date());
        record.setUpdateTime(new Date());
        recordMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public List<ExerciseRecordVo> getExerciseRecord(ZpExamination examination) {
        return recordMapper.getExerciseRecord(examination);
    }

    public XhyQuestionExercise findByRecordIdAndQuestionId(Integer shId, Long recordId, Integer questionId){
        ZPExample example = new ZPExample(XhyQuestionExercise.class);
        example.and().andEqualTo("shId", shId).andEqualTo("recordId", recordId)
                .andEqualTo("questionId", questionId).andEqualTo("deleted", false);
        return questionExerciseMapper.selectByExampleLimitOne(example);
    }

    public List<Integer> getMyExerciseQuestionIds(Integer shId, Long recordId, Boolean correct){
        ZPExample example = new ZPExample(XhyQuestionExercise.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId)
                .andEqualTo("recordId", recordId)
                .andEqualTo("deleted", false);
        if(correct != null){
            criteria.andEqualTo("correct", correct);
        }else{
            criteria.andIsNull("correct");
        }
        example.selectProperties("questionId");
        example.setDistinct(true);
        List<XhyQuestionExercise> list = questionExerciseMapper.selectByExample(example);
        return list.isEmpty() ? null : list.stream().map(XhyQuestionExercise::getQuestionId).collect(Collectors.toList());
    }

    public List<XhyQuestionExercise> getMyExercises(Integer shId, Long recordId, List<Integer> questionIds){
        ZPExample example = new ZPExample(XhyQuestionExercise.class);
        example.and().andEqualTo("shId", shId).andEqualTo("recordId", recordId)
                .andIn("questionId", questionIds).andEqualTo("deleted", false);
        return questionExerciseMapper.selectByExample(example);
    }

    @Override
    public List<XhyExerciseWrongQuestion> getWrongQuestions(Long userId, Long examinationId) {
        ZPExample example = new ZPExample(XhyExerciseWrongQuestion.class);
        example.and().andEqualTo("userId", userId)
                .andEqualTo("examinationId", examinationId)
                .andEqualTo("deleted", false);
        return wrongQuestionMapper.selectByExample(example);
    }

    @Override
    public void deleteWrongQuestion(Long wrongQuestionId, Long userId) {
        XhyExerciseWrongQuestion wrong = wrongQuestionMapper.selectByPrimaryKey(wrongQuestionId);
        AssertUtils.error(wrong == null || !Objects.equals(wrong.getUserId(), userId), "错题记录不存在！");
        wrongQuestionMapper.logicDeleteById(wrongQuestionId);
    }

    private String joinPaperIds(List<Long> paperIds) {
        if (CollUtil.isEmpty(paperIds)) {
            return null;
        }
        return paperIds.stream().filter(id -> id != null && id > 0).map(String::valueOf).collect(Collectors.joining(","));
    }

    private List<Long> parsePaperIds(String paperIds) {
        if (StringUtils.isBlank(paperIds)) {
            return null;
        }
        return Arrays.stream(paperIds.split(",")).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
    }

    private Integer normalizeSourceType(Integer sourceType) {
        return sourceType != null && sourceType == 1 ? 1 : 0;
    }

    private boolean isPaperSource(XhyExercise exercise) {
        return exercise != null && exercise.getSourceType() != null && exercise.getSourceType() == 1;
    }

    private Long resolveExercisePaperId(XhyExercise exercise, Long paperId) {
        List<Long> configured = parsePaperIds(exercise.getPaperIds());
        AssertUtils.error(CollUtil.isEmpty(configured), "请先配置练习试卷！");
        List<Long> distinctIds = configured.stream().distinct().collect(Collectors.toList());
        Long selected = paperId;
        if (selected == null || selected <= 0) {
            AssertUtils.error(distinctIds.size() != 1, "请选择练习试卷！");
            selected = distinctIds.get(0);
        }
        AssertUtils.error(!distinctIds.contains(selected), "所选试卷不属于本次练习！");
        AssertUtils.error(examPaperService.getById(selected, exercise.getShId()) == null, "试卷不存在或已删除，请联系秘书处！");
        return selected;
    }

    /**
     * 开启练习时，当前来源必须已选题目。关闭时不拦截，避免只关开关也要重选。
     */
    private void assertSourceConfigured(Integer sourceType, String questionnaireIds, List<Long> paperIds, Boolean openOn) {
        if (!Boolean.TRUE.equals(openOn)) {
            return;
        }
        if (sourceType != null && sourceType == 1) {
            AssertUtils.error(CollUtil.isEmpty(paperIds), "请先配置练习试卷！");
            return;
        }
        AssertUtils.error(StringUtils.isBlank(questionnaireIds), "请先配置练习题库！");
    }

    /**
     * 试卷来源只出学员选中的一张卷，卷内顺序保留。未传试卷时，仅配置了一张卷才默认用它。
     */
    private List<Integer> resolveQuestionIds(XhyExercise exercise, Long paperId) {
        if (isPaperSource(exercise)) {
            Long selectedPaperId = resolveExercisePaperId(exercise, paperId);
            List<Integer> questionIds = examPaperService.listQuestionIdsInPaperOrder(exercise.getShId(), Collections.singletonList(selectedPaperId));
            return CollUtil.isEmpty(questionIds) ? null : questionIds;
        }
        if (StringUtils.isBlank(exercise.getQuestionnaireIds())) {
            return null;
        }
        List<Integer> questionnaireIds = Arrays.stream(exercise.getQuestionnaireIds().split(","))
                .filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
        return questionnaireService.findQuestionIdByQuestionnaireIds(exercise.getShId(), questionnaireIds);
    }

    /**
     * 写入错题集：同用户同考试同题目去重（含已软删记录则恢复），已存在则更新记录ID
     */
    private void addWrongQuestion(XhyQuestionExercise exerciseQuestion) {
        // 不限 deleted，避免软删后再做错时唯一键冲突
        ZPExample example = new ZPExample(XhyExerciseWrongQuestion.class);
        example.and().andEqualTo("userId", exerciseQuestion.getUserId())
                .andEqualTo("examinationId", exerciseQuestion.getExaminationId())
                .andEqualTo("questionId", exerciseQuestion.getQuestionId());
        XhyExerciseWrongQuestion exist = wrongQuestionMapper.selectByExampleLimitOne(example);

        Date now = new Date();
        if (exist != null) {
            exist.setRecordId(exerciseQuestion.getRecordId());
            exist.setDeleted(false);
            exist.setUpdateTime(now);
            wrongQuestionMapper.updateByPrimaryKeySelective(exist);
        } else {
            XhyExerciseWrongQuestion wrong = new XhyExerciseWrongQuestion();
            wrong.setId(SequenceUtils.getLongSequence());
            wrong.setShId(exerciseQuestion.getShId());
            wrong.setUserId(exerciseQuestion.getUserId());
            wrong.setExaminationId(exerciseQuestion.getExaminationId());
            wrong.setQuestionId(exerciseQuestion.getQuestionId());
            wrong.setRecordId(exerciseQuestion.getRecordId());
            wrong.setDeleted(false);
            wrong.setCreateTime(now);
            wrong.setUpdateTime(now);
            wrongQuestionMapper.insertSelective(wrong);
        }
    }
}
