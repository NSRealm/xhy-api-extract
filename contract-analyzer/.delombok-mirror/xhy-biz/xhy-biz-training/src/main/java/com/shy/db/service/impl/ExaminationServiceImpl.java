package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.dto.export.BatchExamResultExportDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.enums.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.vo.DailyAnswerQuestionStatVo;
import com.shy.common.vo.DailyAnswerRegionRankVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.vo.DailyAnswerUserDataVo;
import com.shy.common.vo.DailyAnswerUserRankVo;
import com.shy.db.bo.*;
import com.shy.db.dao.*;
import com.shy.db.dto.ExaminationAutoCorrectResult;
import com.shy.db.dto.ExaminationCommitDto;
import com.shy.db.dto.ExaminationResultDto;
import com.shy.db.dto.ExaminationSignUserSearchDto;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.SingleUserSignFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.service.*;
import com.shy.db.service.support.MmsExamRegistrationGuard;
import com.shy.db.service.support.TrainingCourseQuerySupport;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.event.WxCodeGenEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/4/1
 * @desc
 */
@Service
public class ExaminationServiceImpl implements ExaminationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExaminationServiceImpl.class);
    private static final int EXAMINATION_SIGN_LIST_SUB_TYPE = 22;
    /**
     * 可人工评分的题型，必须与批改弹窗可编辑题型、correctExamination 的 questionNums 过滤保持一致。
     */
    private static final Set<Integer> GRADABLE_QUESTION_TYPES = new HashSet<>(Arrays.asList(0, 4, 5, 6, 42, 43, 44, 45));
    @Resource
    private ZpExaminationMapper examinationMapper;
    @Autowired
    private ZpExaminationResultMapper examinationResultMapper;
    @Autowired
    private ZpExamPaperQuestionMapper examPaperQuestionMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Resource
    private ZpExaminationSettingMapper examinationSettingMapper;
    @Autowired
    private TkPayNotifyMapper payNotifyMapper;
    // 课程/报名记录查询改走支撑类：原直接注入 TrainingService 会与 TrainingServiceImpl 互注成环
    // （xhy Bean 循环依赖治理 #4049 环6）
    @Autowired
    private TrainingCourseQuerySupport trainingCourseQuerySupport;
    @Autowired
    private OnlineClassroomService onlineClassroomService;
    @Autowired
    private QuestionnaireService questionnaireService;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private UserService userService;
    @Autowired
    private FormService formService;
    @Autowired
    private ListColumnConfigService listColumnConfigService;
    @Resource
    private XhyQuestionnaireAnswerMapper questionnaireAnswerMapper;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private TrainingSignUserService trainingSignUserService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private SignUpCertService signUpCertService;
    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private PayInvoiceSettingService payInvoiceSettingService;
    @Autowired
    private XhyExaminationResitMapper examinationResitMapper;
    @Autowired
    private ExerciseService exerciseService;
    @Resource
    private UserPointService userPointService;
    @Autowired
    private MemberService memberService;
    @Resource
    private UserAttendWriteService userAttendWriteService;
    @Autowired
    private ActivityWxacodeService wxCodeService;
    /**
     * 发布"提交后生成小程序码"事件：微信/COS 是外部调用，不能留在保存事务里（见 WxCodeGenEvent 注释）
     */
    @Autowired
    private ApplicationEventPublisher applicationContext;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Autowired
    private ExamPaperService examPaperService;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Resource
    private SignUpNonActivityListService signUpNonActivityListService;

    @Override
    public Map<String, Object> getList(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size) {
        return getList(shId, title, type, publishStatus, page, size, null);
    }

    @Override
    public Map<String, Object> getList(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size, Long categoryId) {
        Map<String, Object> result = new HashMap<>(2);
        List<ZpExamination> examinations = getExaminations(shId, title, type, publishStatus, page, size, false, categoryId);
        if (examinations.isEmpty()) {
            return result;
        }
        setPartakeAndPassNum(shId, examinations);
        result.put("list", examinations);
        result.put("total", ((int) PageInfo.of(examinations).getTotal()));
        return result;
    }

    private void setPartakeAndPassNum(Integer shId, List<ZpExamination> examinations) {
        List<Long> examIds = examinations.stream().map(ZpExamination::getId).collect(Collectors.toList());
        List<TrainingExamRegisterCountBo> partakes = examinationResultMapper.getPartakeNumGroupByExamIds(shId, examIds);
        List<TrainingExamRegisterCountBo> passes = examinationResultMapper.getPassNumGroupByExamIds(shId, examIds);
        Map<Long, Integer> partakeMap = partakes.stream().collect(Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getPartakeNum));
        Map<Long, Integer> passMap = passes.stream().collect(Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getPartakeNum));
        examinations.forEach(e -> {
            e.setPassNum(passMap.getOrDefault(e.getId(), 0));
            e.setPartakeNum(partakeMap.getOrDefault(e.getId(), 0));
        });
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.EXAMINATION.getType())) {
            return;
        }
        examinationMapper.clearCategoryId(event.getShId(), event.getTagId());
    }

    private List<ZpExamination> getExaminations(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size, Boolean isWxApp) {
        return getExaminations(shId, title, type, publishStatus, page, size, isWxApp, null);
    }

    private List<ZpExamination> getExaminations(Integer shId, String title, Integer type, Boolean publishStatus, Integer page, Integer size, Boolean isWxApp, Long categoryId) {
        PageHelper.startPage(page, size);
        List<ZpExamination> examinations = examinationMapper.selectExaminationList(shId, title, publishStatus, isWxApp, type, categoryId);
        if (!isWxApp) {
            Set<Long> resultExam = getResultedExam(shId);
            Set<Long> reportExam = getReportedExam(shId);
            examinations.forEach(e -> e.setExamDelete(resultExam.contains(e.getId()) || reportExam.contains(e.getId())));
        }
        return examinations;
    }

    /**
     * 根据商会id 查询有人报名的考试id
     *
     * @param shId 商会id
     * @return 有人报名的考试id
     */
    private Set<Long> getReportedExam(Integer shId) {
        return trainingSignUserService.getPartakeSubjectIds(shId, 3);
    }

    /**
     * 根据商会id 查询有考试结果的考试id
     *
     * @param shId 商会id
     * @return 有考试结果的考试id List
     */
    private Set<Long> getResultedExam(Integer shId) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.setDistinct(true);
        example.selectProperties("examinationId");
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return examinationResultMapper.selectByExample(example).stream().map(ZpExaminationResult::getExaminationId).collect(Collectors.toSet());
    }

    @Override
    public ZpExamination getById(Long examinationId) {
        return examinationMapper.selectByPrimaryKey(examinationId);
    }

    @Override
    public ZpExamination getExaminationById(Long examinationId) {
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        if (examination == null) {
            throw new ValidateException("未找到考试信息！");
        }
        exerciseService.setExerciseInfo(examination);
        return examination;
    }

    public List<ZpExaminationSetting> getExaminationSetting(Long examinationId, Integer examinationType) {
        ZPExample example = new ZPExample(ZpExaminationSetting.class);
        example.or().andEqualTo("examinationId", examinationId).andEqualTo("examinationType", examinationType);
        example.setOrderByClause("sort_order,id");
        return examinationSettingMapper.selectByExample(example);
    }

    /**
     * 计分/展示用题型配置：固定试卷(source_type=1)由试卷固定题目构造等价配置；
     * 题库随机抽题(source_type=0)读题型设置表 zp_examination_setting。
     */
    private List<ZpExaminationSetting> getScoringSettings(Long examinationId, Integer examinationType, Long paperId) {
        ZpExamination examination = getExaminationById(examinationId);
        // 答卷已选试卷时始终使用该卷，避免更换考试配置后按另一套卷批改。
        if (paperId != null) {
            return examPaperService.buildScoringSettings(examination, examinationType, paperId);
        }
        if (isPaperSource(examination)) {
            return examPaperService.buildScoringSettings(examination, examinationType);
        }
        return getExaminationSetting(examinationId, examinationType);
    }

    /**
     * 是否使用固定试卷作为题目来源。
     */
    private boolean isPaperSource(ZpExamination examination) {
        return examination != null && examination.getSourceType() != null && examination.getSourceType() == 1;
    }

    /**
     * 试卷来源：将所选试卷的满分/及格分写入考试，沿用考试表原有字段，下游逻辑无需改动。
     * 仅模拟考取首套模拟试卷；含正式考时取正式试卷；所有所选试卷沿用满分/及格分一致的约束。
     */
    private void applyPaperCreditFromSelectedPapers(ZpExamination examination) {
        int bitSwitch = examination.getBitSwitch() == null ? 0 : examination.getBitSwitch();
        List<Long> paperIds = new ArrayList<>(examination.getSimulationPaperIds());
        if ((bitSwitch & 2) != 0) {
            paperIds.add(examination.getPaperId());
        }
        List<Long> distinctIds = paperIds.stream().distinct().collect(Collectors.toList());
        Map<Long, ZpExamPaper> papers = examPaperService.getByIds(distinctIds, examination.getShId()).stream().collect(Collectors.toMap(ZpExamPaper::getId, e -> e));
        AssertUtils.error(papers.size() != distinctIds.size(), "部分所选试卷不存在、已删除或不属于当前商会，请重新选择！");
        ZpExamPaper creditPaper = papers.get(bitSwitch == 1 ? examination.getSimulationPaperId() : examination.getPaperId());
        AssertUtils.error(creditPaper == null, "未找到所选考试试卷，请重新选择！");
        examination.setFullCredit(creditPaper.getFullCredit());
        examination.setPassCredit(creditPaper.getPassCredit());
    }

    private List<Long> getSimulationPaperIds(ZpExamination examination) {
        if (examination.getSimulationPaperIds() != null) {
            return examination.getSimulationPaperIds();
        }
        Long paperId = examination.getSimulationPaperId();
        return paperId == null || paperId <= 0 ? Collections.emptyList() : Collections.singletonList(paperId);
    }

    private void normalizeSimulationPapers(ZpExamination examination) {
        if (!isPaperSource(examination) || !isExamSwitchEnabled(examination.getBitSwitch(), 1)) {
            examination.setSimulationPaperIds(Collections.emptyList());
            examination.setSimulationPaperId(0L);
            return;
        }
        List<Long> paperIds = getSimulationPaperIds(examination);
        AssertUtils.error(paperIds.isEmpty(), "请选择模拟考试试卷！");
        AssertUtils.error(paperIds.stream().anyMatch(id -> id == null || id <= 0), "模拟试卷参数不合法！");
        examination.setSimulationPaperIds(paperIds.stream().distinct().collect(Collectors.toList()));
        // 保留首卷字段，让未传选卷参数的旧客户端继续使用原有单卷契约。
        examination.setSimulationPaperId(examination.getSimulationPaperIds().get(0));
    }

    private Long resolveStartPaperId(ZpExamination examination, Integer examinationType, Long requestedPaperId) {
        AssertUtils.error(requestedPaperId != null && (!isPaperSource(examination) || !Objects.equals(examinationType, 0)), "仅试卷来源的模拟考试支持选卷！");
        if (!isPaperSource(examination)) {
            return null;
        }
        Long paperId = examination.getPaperId();
        if (Objects.equals(examinationType, 0)) {
            List<Long> paperIds = getSimulationPaperIds(examination);
            AssertUtils.error(requestedPaperId != null && !paperIds.contains(requestedPaperId), "所选试卷不属于本次模拟考试！");
            paperId = requestedPaperId != null ? requestedPaperId : paperIds.isEmpty() ? paperId : paperIds.get(0);
        }
        AssertUtils.error(examPaperService.getById(paperId, examination.getShId()) == null, "试卷不存在或已删除，请联系秘书处！");
        return paperId;
    }

    private void fillSimulationPaperOptions(ZpExamination examination, Long userId, Long signUserId) {
        examination.setSimulationPapers(Collections.emptyList());
        examination.setHasUnCommitedSimulationResult(false);
        if (!isPaperSource(examination) || !isExamSwitchEnabled(examination.getBitSwitch(), 1)) {
            return;
        }
        List<Long> paperIds = getSimulationPaperIds(examination);
        Map<Long, ZpExamPaper> papers = examPaperService.getByIds(paperIds, examination.getShId()).stream().collect(Collectors.toMap(ZpExamPaper::getId, e -> e));
        // 选卷页只返回试卷名称和分数信息，不暴露题目、答案或组卷规则。
        examination.setSimulationPapers(paperIds.stream().filter(papers::containsKey).map(id -> {
            ZpExamPaper paper = papers.get(id);
            ExamPaperListVo option = new ExamPaperListVo();
            option.setId(id);
            option.setTitle(paper.getTitle());
            option.setFullCredit(paper.getFullCredit());
            option.setPassCredit(paper.getPassCredit());
            return option;
        }).collect(Collectors.toList()));
        if (userId != null) {
            ZpExaminationResult result = getLastExamResult(examination.getId(), signUserId, userId, 0);
            examination.setHasUnCommitedSimulationResult(result != null && !Boolean.TRUE.equals(result.getCommited()));
        }
    }

    /**
     * 练习为试卷来源时，返回未删除试卷的名称，供学员先选一张再刷。
     */
    private void fillExercisePaperOptions(ZpExamination examination) {
        examination.setExercisePapers(Collections.emptyList());
        if (!Objects.equals(examination.getExerciseSourceType(), 1) || CollUtil.isEmpty(examination.getExercisePaperIds())) {
            return;
        }
        List<Long> paperIds = examination.getExercisePaperIds().stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (paperIds.isEmpty()) {
            return;
        }
        Map<Long, ZpExamPaper> papers = examPaperService.getByIds(paperIds, examination.getShId()).stream().collect(Collectors.toMap(ZpExamPaper::getId, e -> e, (a, b) -> a));
        examination.setExercisePapers(paperIds.stream().filter(papers::containsKey).map(id -> {
            ExamPaperListVo option = new ExamPaperListVo();
            option.setId(id);
            option.setTitle(papers.get(id).getTitle());
            return option;
        }).collect(Collectors.toList()));
    }

    private void preserveLegacyResultPapers(ZpExamination previous, ZpExamination updated) {
        if (!isPaperSource(previous) || (isPaperSource(updated) && Objects.equals(previous.getPaperId(), updated.getPaperId()) && Objects.equals(previous.getSimulationPaperId(), updated.getSimulationPaperId()))) {
            return;
        }
        // 旧答卷没有试卷ID；换卷前在同一事务中固定旧单卷规则，避免按新配置批改。
        // 这里只保留修改前的既有解释，不能还原过去已发生的试卷内容变更。
        for (int examinationType = 0; examinationType <= 1; examinationType++) {
            Long paperId = examinationType == 0 ? previous.getSimulationPaperId() : previous.getPaperId();
            if ((paperId == null || paperId <= 0) && examinationType == 0) {
                paperId = previous.getPaperId();
            }
            if (paperId == null || paperId <= 0) {
                continue;
            }
            ZPExample example = new ZPExample(ZpExaminationResult.class);
            example.and().andEqualTo("shId", previous.getShId()).andEqualTo("examinationId", previous.getId()).andEqualTo("examinationType", examinationType).andEqualTo("deleted", 0).andIsNull("paperId");
            ZpExaminationResult result = new ZpExaminationResult();
            result.setPaperId(paperId);
            examinationResultMapper.updateByExampleSelective(result, example);
        }
    }

    private Integer getResultPassCredit(ZpExaminationResult result, ZpExamination examination) {
        if (result.getPaperId() == null) {
            return examination.getPassCredit();
        }
        ZpExamPaper paper = examPaperService.getById(result.getPaperId(), result.getShId());
        AssertUtils.error(paper == null, "答卷对应试卷不存在，请联系秘书处！");
        return paper.getPassCredit();
    }

    @Override
    public List<ZpExamination> getListByIds(List<Long> examinationIdList) {
        ZPExample example = new ZPExample(ZpExamination.class);
        example.or().andIn("id", examinationIdList).andEqualTo("deleted", 0);
        return examinationMapper.selectByExample(example);
    }

    @Override
    public Map<Long, ZpExamination> getExaminationByIds(List<Long> examinationIdList) {
        ZPExample example = new ZPExample(ZpExamination.class);
        example.or().andIn("id", examinationIdList).andEqualTo("deleted", 0);
        return examinationMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpExamination::getId, e -> e));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExamination(ZpExamination examination) {
        valid(examination);
        ZpExamination dbExam = examinationMapper.selectByPrimaryKey(examination.getId());
        preserveLegacyResultPapers(dbExam, examination);
        examination.setUpdateTime(new Date());
        if (examination.getPreventLeave() == null) {
            examination.setPreventLeave(false);
        }
        if (examination.getSignConfirm() == null) {
            examination.setSignConfirm(false);
        }
        exerciseService.dealExercise(examination);
        examinationMapper.updateByPrimaryKey(examination);
        //保存考试题目设置
        saveExaminationSettings(examination);
        //非正常考试无需后面的配置
        if (dbExam.getType() != 1) {
            return;
        }
        if (examination.getSignUpInfo() != null) {
            XhySignUpInfo signUpInfo = examination.getSignUpInfo();
            signUpInfo.setTitle(examination.getTitle());
            signUpInfo.setCertId(examination.getCertId());
            signUpInfoService.updateById(signUpInfo);
            signUpInfoService.updateTime(signUpInfo.getId(), signUpInfo.getStartTime(), signUpInfo.getEndTime());
            //积分规则
            userPointService.addPointRelation(signUpInfo.getPointRuleId(), examination.getId(), UserPointEnum.EXAM);
        }
        if (examination.getStartTime() != null || examination.getEndTime() != null) {
            if (!Objects.equals(examination.getStartTime(), dbExam.getStartTime()) || !Objects.equals(examination.getEndTime(), dbExam.getEndTime())) {
                userAttendWriteService.updateTime(dbExam.getShId(), UserAttendSubjectTypeEnum.EXAM.getType(), dbExam.getId(), examination.getStartTime(), examination.getEndTime());
            }
        }
    }

    /**
     * 根据考试id 和商会id 查询考试结果记录数量
     *
     * @param shId   商会id
     * @param examId 考试结果表的examinationId
     * @return 某个协会的考试结果数量
     */
    public int resultCountByExaminationId(Integer shId, Long examId) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("commited", 1).andEqualTo("examinationId", examId);
        return examinationResultMapper.selectCountByExample(example);
    }

    private void valid(ZpExamination examination) {
        checkTitleExist(examination);
        //知识竞赛和每日答题考试无需校验
        if (examination.getType() == 2 || examination.getType() == 3) {
            return;
        }
        AssertUtils.error(examination.getBitSwitch() == null, "请设置开启的考试类型！");
        if (!isExamSwitchEnabled(examination.getBitSwitch(), 2)) {
            examination.setSignConfirm(false);
        }
        //题目来源：true 固定试卷 false 题库随机抽题
        boolean paperSource = isPaperSource(examination);
        normalizeSimulationPapers(examination);
        //开启了正式考试
        if (((examination.getBitSwitch() >> 1) & 1) == 1) {
            if (examination.getFormalLimit() == null || examination.getFormalLimit() == 0 || examination.getFormalLimit() > 1000 || examination.getFormalLimit() < -1) {
                throw new ValidateException("请设置正确的考试次数！");
            }
            // 正式考试但是没有设置正确的考试结果公布时间
            AssertUtils.error(examination.getDeployType() == null, "请设置正确的考试结果公布！");
            validateResultPublicationSettings(examination);
            if (paperSource) {
                AssertUtils.error(examination.getPaperId() == null || examination.getPaperId() == 0, "请选择正式考试试卷！");
            } else {
                AssertUtils.error(StringUtils.isBlank(examination.getQuestionnaireId()), "请设置正式考试题库！");
                AssertUtils.error(CollUtil.isEmpty(examination.getFormalSettings()), "请设置正式考试题目数量和分值！");
            }
        }
        //开启了模拟考试
        if ((examination.getBitSwitch() & 1) == 1) {
            if (paperSource) {
                AssertUtils.error(examination.getSimulationPaperId() == null || examination.getSimulationPaperId() == 0, "请选择模拟考试试卷！");
            } else {
                AssertUtils.error(StringUtils.isBlank(examination.getSimulationQuestionnaire()), "请设置模拟考试题库！");
                AssertUtils.error(CollUtil.isEmpty(examination.getSimulationSettings()), "请设置模拟考试题目数量和分值！");
            }
        }
        if (paperSource) {
            applyPaperCreditFromSelectedPapers(examination);
        }
        if (examination.getStartTime() != null || examination.getEndTime() != null) {
            if (examination.getEndTime() == null) {
                throw new ValidateException("请设置考试结束时间！");
            }
            if (examination.getStartTime() == null) {
                throw new ValidateException("请设置考试开始时间！");
            }
            if (examination.getStartTime().after(examination.getEndTime())) {
                throw new ValidateException("考试开始时间不得晚于结束时间！");
            }
        }
    }

    private void validateResultPublicationSettings(ZpExamination examination) {
        if (Objects.equals(examination.getDeployType(), -1)) {
            AssertUtils.error(Objects.equals(examination.getDeployAnswer(), 1), "不公布考试结果时不能公布考试答案！");
            AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()), "不公布考试结果时不能开启签名确认！");
            return;
        }
        AssertUtils.error(Boolean.TRUE.equals(examination.getSignConfirm()) && !Objects.equals(examination.getDeployType(), 0), "仅考完立即公布考试结果时才能开启签名确认！");
    }

    private void checkTitleExist(ZpExamination examination) {
        // 仅独立考试（type=1）校验协会内名称唯一。培训/继续教育考试挂在课程上，
        // 多门课可共用或各自建同名考试；复制课程也会原名拷贝，不能按协会全局拦重。
        Integer type = examination.getType();
        if (type != null && type != 1) {
            return;
        }
        ZPExample example = new ZPExample(ZpExamination.class);
        Example.Criteria criteria = example.and().andEqualTo("title", examination.getTitle()).andEqualTo("deleted", 0).andEqualTo("type", examination.getType()).andEqualTo("shId", examination.getShId());
        if (examination.getId() != null) {
            criteria.andNotEqualTo("id", examination.getId());
        }
        ZpExamination exist = examinationMapper.selectByExampleLimitOne(example);
        AssertUtils.error(exist != null, "考试名称已存在！");
    }

    private void updateExaminationSetting(List<ZpExaminationSetting> examinationSetting, Long examinationId, Integer examinationType) {
        ZpExamination examination = getExaminationById(examinationId);
        String questionnaireId = examinationType == 0 ? examination.getSimulationQuestionnaire() : examination.getQuestionnaireId();
        Integer bankMode = getBankMode(examination, examinationType);
        if (examination.getFullCredit() == null || examination.getFullCredit() == 0) {
            throw new ValidateException("考试总分不合法,请先配置总分！");
        }
        Set<Integer> allType = Arrays.stream(ExaminationQuestionType.values()).map(ExaminationQuestionType::getQuestionType).collect(Collectors.toSet());
        examinationSetting.stream().filter(e -> !allType.contains(e.getQuestionType())).findAny().ifPresent(e -> {
            throw new ValidateException("题目类型值不合法：{}", e.getQuestionType());
        });
        List<Integer> qIds = Arrays.stream(questionnaireId.split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
        // 根据抽题方式规范化 questionnaireId 并按题库分组校验题目数量
        if (bankMode != null && bankMode == 1) {
            // 各题库分开抽题：每条 setting 必须指定 questionnaireId，且在该题库的题型下校验数量
            Set<Integer> qIdSet = new HashSet<>(qIds);
            for (ZpExaminationSetting setting : examinationSetting) {
                if (setting.getQuestionnaireId() == null || setting.getQuestionnaireId() <= 0 || !qIdSet.contains(setting.getQuestionnaireId())) {
                    throw new ValidateException("分开抽题配置缺少合法的题库id，保存失败！");
                }
                int questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(Collections.singletonList(setting.getQuestionnaireId()), setting.getQuestionType());
                if (setting.getNum() != null && setting.getNum() > questionCount) {
                    throw new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！");
                }
            }
        } else {
            // 不限题库统一抽题：所有 setting 统一存 questionnaireId=0，按合并题库数校验
            for (ZpExaminationSetting setting : examinationSetting) {
                setting.setQuestionnaireId(0);
                int questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(qIds, setting.getQuestionType());
                if (setting.getNum() != null && setting.getNum() > questionCount) {
                    throw new ValidateException("设置的" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量大于题库中题型数量，保存失败！");
                }
            }
        }
        // 总分校验：num * score 求和
        double totalScore = 0.0;
        for (ZpExaminationSetting setting : examinationSetting) {
            double score = setting.getScore() == null ? 0.0 : setting.getScore();
            int num = setting.getNum() == null ? 0 : setting.getNum();
            totalScore += score * num;
        }
        if (totalScore != examination.getFullCredit()) {
            throw new ValidateException("当前配置的总分" + totalScore + "分，与考试设置总分" + examination.getFullCredit() + "分不相等，保存失败！");
        }
        // 先删后插：抽题模式、题库、题型组合会随编辑变化，物理删除旧记录再批量插入最干净
        ZPExample deleteExample = new ZPExample(ZpExaminationSetting.class);
        deleteExample.or().andEqualTo("examinationId", examinationId).andEqualTo("examinationType", examinationType);
        examinationSettingMapper.deleteByExample(deleteExample);
        // 重建 id 以避免携带旧 id 导致 batchInsertSelective 行为异常
        examinationSetting.forEach(e -> e.setId(null));
        batchInsertExaminationSettings(examination.getShId(), examinationId, examinationSetting, new Date(), examinationType);
    }

    /**
     * 统一获取指定考试类型对应的抽题方式：0 不限题库统一抽题，1 各题库分开抽题
     */
    private Integer getBankMode(ZpExamination examination, Integer examinationType) {
        if (examination == null) {
            return 0;
        }
        Integer mode = examinationType != null && examinationType == 0 ? examination.getSimulationBankMode() : examination.getFormalBankMode();
        return mode == null ? 0 : mode;
    }

    /**
     * 抽取方法插入考试题目配置
     *
     * @param shId               商会id
     * @param examinationId      考试id
     * @param examinationSetting 考试配置映射
     * @param now                时间
     * @param examinationType
     */
    private void batchInsertExaminationSettings(Integer shId, Long examinationId, List<ZpExaminationSetting> examinationSetting, Date now, Integer examinationType) {
        if (CollUtil.isEmpty(examinationSetting)) {
            return;
        }
        examinationSetting.forEach(setting -> {
            setting.setShId(shId);
            setting.setExaminationId(examinationId);
            setting.setCreateTime(now);
            setting.setExaminationType(examinationType);
            setting.setUpdateTime(now);
        });
        examinationSettingMapper.batchInsertSelective(examinationSetting);
    }

    @Override
    public Map<String, Object> getExaminationResultList(Integer shId, Long examinationId, Boolean pass, Integer examType, Integer page, Integer size, String keyword, String sortField, String sortType, Long userId, Integer correctStatus) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examinationId, 3);
        // 先校验考试报名事项归属当前协会，避免通过 examinationId 跨租户读取成绩。
        AssertUtils.error(signUpInfo == null || !Objects.equals(shId, signUpInfo.getShId()), "未找到报名事项");
        PageHelper.startPage(page, size);
        List<ExaminationResultVo> resultVoList = getExamResultList(signUpInfo.getShId(), signUpInfo.getId(), signUpInfo.getFormId(), pass, keyword, examType, sortField, sortType, userId, correctStatus);
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(resultVoList).getTotal()));
        map.put("list", resultVoList);
        map.put("needCorrectCount", countNeedCorrect(signUpInfo.getShId(), signUpInfo.getId(), examType, userId));
        map.put("showSignColumn", !Objects.equals(examType, 0) && isSignConfirmEnabled(shId, examinationMapper.selectByPrimaryKey(examinationId)));
        return map;
    }

    private List<ExaminationResultVo> setUserInfoToResult(List<ZpExaminationResult> results, XhySignUpInfo signUpInfo) {
        List<Long> userIds = results.stream().map(ZpExaminationResult::getUserId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIdsWithMemberInfo(userIds);
        List<XhySignUpUser> userList = signUpUserService.findByUserIds(signUpInfo.getShId(), signUpInfo.getId(), userIds);
        Map<Long, Integer> map = userList.stream().collect(Collectors.toMap(XhySignUpUser::getUserId, XhySignUpUser::getDrawNo, (a, b) -> b));
        return results.stream().map(e -> {
            ExaminationResultVo result = new ExaminationResultVo();
            BeanUtils.copyProperties(e, result);
            XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
            result.setUsername(user.getUsername());
            result.setCompanyJob(user.getCompanyJob());
            result.setDrawNo(map.get(e.getUserId()));
            result.setCompanyName(user.getCompanyName());
            result.setMobile(user.getMobile());
            result.setMemberId(user.getMemberId());
            result.setJobName(user.getJobName());
            if (result.getJobName() == null) {
                result.setJobName(UserTypeEnum.getDescByUserType(user.getUserType()));
            }
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ExaminationResultVo> getExaminationResultByUserId(Long userId, Integer shId, Long examinationId) {
        Map<String, Object> pageResult = getExaminationResultPageByUserId(userId, shId, examinationId, null, null);
        List<ExaminationResultVo> list = (List<ExaminationResultVo>) pageResult.get("list");
        return CollUtil.isEmpty(list) ? null : list;
    }

    @Override
    public Map<String, Object> getExaminationResultPageByUserId(Long userId, Integer shId, Long examinationId, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", Collections.emptyList());
        map.put("total", 0);
        //查询 考试结果 “立即发布” 或者 “考试结束后发布”的 考试信息id
        List<Long> examinationIds = getUnEndOrNoLimitExaminationIds(shId);
        if (examinationIds.isEmpty()) {
            return map;
        }
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        Example.Criteria criteria = example.or().andEqualTo("userId", userId).andEqualTo("shId", shId).andEqualTo("commited", 1).andEqualTo("deleted", 0);
        if (examinationId != null) {
            if (!examinationIds.contains(examinationId)) {
                return map;
            }
            criteria.andEqualTo("examinationId", examinationId);
        } else {
            criteria.andIn("examinationId", examinationIds);
        }
        example.setOrderByClause("create_time desc");
        if (page != null && size != null) {
            PageHelper.startPage(page, size);
        }
        List<ZpExaminationResult> examinationResults = examinationResultMapper.selectByExample(example);
        if (examinationResults.isEmpty()) {
            return map;
        }
        int total = (int) PageInfo.of(examinationResults).getTotal();
        List<Long> examinationIdList = examinationResults.stream().map(ZpExaminationResult::getExaminationId).distinct().collect(Collectors.toList());
        List<Long> signUserIds = examinationResults.stream().map(ZpExaminationResult::getSignUserId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpUser> signUserMap = CollUtil.isEmpty(signUserIds) ? Collections.emptyMap() : signUpUserService.getByIds(signUserIds).stream().collect(Collectors.toMap(XhySignUpUser::getId, e -> e));
        XhyUser nonRegistrationUser = examinationResults.stream().anyMatch(e -> e.getSignUserId() == null || e.getSignUserId() <= 0) ? userService.getById(userId) : null;
        Map<Long, ZpExamination> examinationMap = getExaminationByIds(examinationIdList);
        List<ExaminationResultVo> resultVoList = examinationResults.stream().map(e -> {
            ExaminationResultVo result = new ExaminationResultVo();
            BeanUtils.copyProperties(e, result);
            result.setQuestionnaireName(examinationMap.getOrDefault(e.getExaminationId(), new ZpExamination()).getTitle());
            result.setDeployAnswer(examinationMap.getOrDefault(e.getExaminationId(), new ZpExamination()).getDeployAnswer());
            XhySignUpUser signUser = signUserMap.get(e.getSignUserId());
            if (e.getSignUserId() != null && e.getSignUserId() > 0) {
                result.setUsername(signUser == null ? null : signUser.getUsername());
            } else {
                result.setUsername(nonRegistrationUser == null ? null : nonRegistrationUser.getUsername());
            }
            return result;
        }).collect(Collectors.toList());
        fillResultPaperTitles(shId, resultVoList);
        fillExpiredStatus(resultVoList);
        map.put("list", resultVoList);
        map.put("total", total);
        return map;
    }

    /**
     * 根据商会id 查询 考试结果 “立即发布” 或者 “考试结束后发布”的 考试信息id
     *
     * @param shId 商会id
     * @return 考试信息的idList
     */
    private List<Long> getUnEndOrNoLimitExaminationIds(Integer shId) {
        ZPExample example = new ZPExample(ZpExamination.class);
        // 筛选正式考试结果可以展示的考试id
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andCondition("(( deploy_type = 0 ) OR (deploy_type = 1 AND (end_time IS NULL OR end_time < now())))");
        return examinationMapper.selectByExample(example).stream().map(ZpExamination::getId).collect(Collectors.toList());
    }

    @Override
    public ZpExaminationResult getExaminationResultById(Long resultId) {
        return examinationResultMapper.selectByPrimaryKey(resultId);
    }

    @Override
    public String exportExamination(Long subjectId, Integer subType, Integer shId, Integer examType, Boolean pass, List<Long> columnIds, Integer correctStatus) {
        // 成绩列表页来源不唯一（考试3/培训课程2/继续教育5），必须按页面来源的报名类型定位报名事项：
        // 课程考试的成绩记录挂在课程报名记录（su_id = 课程报名事项id）下，固定按考试维度查会取不到数据
        int signUpType = subType == null ? SignUpTypeEnum.EXAM.getType() : subType;
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, signUpType);
        AssertUtils.error(signUpInfo == null || !Objects.equals(shId, signUpInfo.getShId()), "未找到报名事项");
        // 成绩列表列配置：静态成绩业务列 + 报名表单字段列（subType 即报名类型，与页面齿轮配置口径一致）
        List<XhyListColumnConfig> columnConfigs = listColumnConfigService.getListColumns(shId, signUpType, ListColumnTypeEnum.EXAM_RESULT.getType(), subjectId, signUpType);
        boolean showSignColumn = signUpType == SignUpTypeEnum.EXAM.getType() ? !Objects.equals(examType, 0) && isSignConfirmEnabled(shId, examinationMapper.selectByPrimaryKey(subjectId)) : hasSignConfirmResult(shId, signUpInfo.getId(), examType, null);
        columnConfigs = columnConfigs.stream().filter(c -> showSignColumn || !"signPic".equals(c.getProp())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(columnIds)) {
            Map<Long, XhyListColumnConfig> colMap = columnConfigs.stream().collect(Collectors.toMap(XhyListColumnConfig::getFieldId, e -> e, (a, b) -> a));
            columnConfigs = columnIds.stream().map(colMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        }
        List<FormFieldBo> showColumns = columnConfigs.stream().filter(c -> c != null && Boolean.TRUE.equals(c.getShow())).map(XhyListColumnConfig::trans2Field).collect(Collectors.toList());
        if (CollUtil.isEmpty(showColumns)) {
            throw new ValidateException("导出表头不能为空！");
        }
        List<ExaminationResultVo> resultVoList = getExamResultList(shId, signUpInfo.getId(), signUpInfo.getFormId(), pass, null, examType, null, null, null, correctStatus);
        if (CollUtil.isEmpty(resultVoList)) {
            throw new ValidateException("暂无数据可导出！");
        }
        List<Long> signUserIds = resultVoList.stream().map(ExaminationResultVo::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<ExamResultExportBo> bizProps = resultVoList.stream().map(e -> {
            ExamResultExportBo bo = new ExamResultExportBo();
            bo.setId(e.getSignUserId());
            bo.setUsername(e.getUsername());
            bo.setIdCard("");
            bo.setJobName(e.getJobName());
            bo.setCreateTime(e.getCreateTime() == null ? "" : DateUtil.format(e.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
            bo.setExaminationType(e.getExaminationType() != null && e.getExaminationType() == 1 ? "正式考试" : "模拟考试");
            bo.setPaperTitle(StringUtils.isNotBlank(e.getPaperTitle()) ? e.getPaperTitle() : e.getPaperId() == null ? "—" : "试卷编号：" + e.getPaperId());
            bo.setScore(e.getScore() == null ? "" : e.getScore().toString());
            bo.setTimeUsed(e.getTimeUsedFormat());
            bo.setPass(Boolean.TRUE.equals(e.getPass()) ? "通过" : "未通过");
            bo.setExpired(Boolean.TRUE.equals(e.getExpired()) ? "过期" : "有效");
            bo.setSignPic(e.getSignPic());
            bo.setCorrectStatus(correctStatusText(e.getCorrectStatus()));
            bo.setCorrectByName(StringUtils.defaultString(e.getCorrectByName()));
            bo.setCorrectTime(e.getCorrectTime() == null ? "" : DateUtil.format(e.getCorrectTime(), DatePattern.NORM_DATETIME_PATTERN));
            return bo;
        }).collect(Collectors.toList());
        FormExportDto formExportDto = 
        // 同一报名记录（signUserId）可能存在多条考试结果（多次考试/补考等），须每条结果各导出一行（与结果列表一致）：
        // 开启后通用导出按 bizProps 逐条成行，score/是否通过等业务列与对应结果正确对齐，不再按人只导一条
        FormExportDto.builder().shId(shId).columnConfigs(showColumns).formId(signUpInfo.getFormId()).recordIds(signUserIds).exportTitle("考试结果导出").needCommitInfo(false).isUpdateAttachmentSize(true).bizProps(bizProps).exportRowsByBizProps(true).build();
        return formService.exportByColumn(formExportDto);
    }

    @Override
    public List<ZpExaminationResult> getExaminationResults(Long examinationId, Integer examType, Boolean pass, Integer sortType) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andEqualTo("examinationId", examinationId).andEqualTo("deleted", 0);
        if (examType != null) {
            example.and().andEqualTo("examinationType", examType);
        }
        if (pass != null) {
            example.and().andEqualTo("pass", pass);
        }
        if (sortType == 1) {
            example.setOrderByClause("create_time desc,id");
        } else {
            example.setOrderByClause("score desc,time_used,create_time desc");
        }
        return examinationResultMapper.selectByExample(example);
    }

    /**
     * 参加考试生成考试结果记录
     *
     * @param correctResult   自动改卷结果
     * @param signUserId
     * @return 考试结果
     */
    private ZpExaminationResult partakeExamination(ExaminationCommitDto commitDto, ExaminationAutoCorrectResult correctResult, Long signUserId) {
        ZpExamination examination = getExaminationById(commitDto.getExaminationId());
        ZpExaminationResult examinationResult = assembleResult(examination, correctResult, commitDto);
        examinationResult.setPaperId(resolveStartPaperId(examination, commitDto.getExaminationType(), null));
        //获取考试的用时
        String key = Constants.RACE_TIME + commitDto.getUserId() + ":" + commitDto.getExaminationId();
        long expire = redisUtil.getExpire(key);
        //需要加上设置时加的30s
        examinationResult.setTimeUsed(examination.getTimeLimit() * 60 - (int) expire + 30);
        redisUtil.del(key);
        if (signUserId != null) {
            //设置当前考试人员的报名记录id
            examinationResult.setSignUserId(signUserId);
            //如果是正式考试，并且已通过需要修改报名记录的考试状态
            if (commitDto.getExaminationType() == 1) {
                updateUserPassStatus(examinationResult.getSignUserId(), examinationResult.getPass() ? 1 : correctResult.isHasInput() ? 0 : -1);
            }
        }
        examinationResultMapper.insertSelective(examinationResult);
        return examinationResult;
    }

    private Long getSignUserId(Integer shId, ZpExamination examination, Long userId, Long signUserId) {
        if (examination.getType() == 4) {
            XhySignUpUser trainingRecord = trainingCourseQuerySupport.getSignUpRecord(examination.getId(), userId, signUserId);
            if (trainingRecord == null) {
                throw new ValidateException("未找到报名记录！");
            }
            return trainingRecord.getId();
        }
        if (signUserId != null) {
            return signUserId;
        }
        XhySignUpUser signUpRecord = null;
        if (examination.getType() == 1) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, examination.getId());
            signUpRecord = signUpUserService.getRegisterBySuIdAndUserId(userId, signUpInfo.getId());
        }
        if (signUpRecord == null) {
            throw new ValidateException("未找到报名记录！");
        }
        return signUpRecord.getId();
    }

    private void updateUserPassStatus(Long signUserId, Integer status) {
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        AssertUtils.error(signUpUser == null, "未找到报名记录！");
        signUpUser.setPassed(status);
        signUpUserService.updateById(signUpUser);
        //如果考试通过，自动发证
        if (status == 1) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
            //培训证只按课程配置发放；独立考试和继续教育保持考试通过即发证
            if (signUpInfo == null || signUpInfo.getType() != SignUpTypeEnum.TRAINING.getType() || signUpInfo.getCertAwardCondition() == null || Objects.equals(signUpInfo.getCertAwardCondition(), 2)) {
                signUpCertService.enqueueCertAward(signUpUser.getId());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createExamination(ZpExamination examination) {
        valid(examination);
        examination.setCreateTime(new Date());
        examination.setUpdateTime(new Date());
        examination.setId(SequenceUtils.getLongSequence());
        if (examination.getPreventLeave() == null) {
            examination.setPreventLeave(false);
        }
        if (examination.getSignConfirm() == null) {
            examination.setSignConfirm(false);
        }
        exerciseService.dealExercise(examination);
        examinationMapper.insertSelective(examination);
        //保存考试题目设置
        saveExaminationSettings(examination);
        //非独立的考试无需后面的配置
        if (examination.getType() != 1) {
            return;
        }
        addSignUpInfo(examination, null);
        //积分规则
        userPointService.addPointRelation(examination.getSignUpInfo().getPointRuleId(), examination.getId(), UserPointEnum.EXAM);
        // 创建报名二维码：发布事件，由监听器在**事务提交后**异步生成
        // （微信生成码 + 上传 COS 是外部调用，放在保存事务里会把事务拖住；2026-09-24 线上 DAS「事务未提交」现场）
        applicationContext.publishEvent(new WxCodeGenEvent(examination.getShId(), WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey(), examination.getId()));
    }

    /**
     * 考试保存/复制时创建报名配置（上提自 SignUpInfoService，避免 signup 域引用 training 实体）。
     */
    public void addSignUpInfo(ZpExamination examination, Long oldId) {
        XhySignUpInfo signUpInfo = SignUpInfoAssembler.assemble(examination.getSignUpInfo(), examination.getShId(), examination.getId(), examination.getTitle(), examination.getCertId());
        signUpInfo.setType(3);
        Long formId;
        if (oldId != null) {
            formId = formService.copyForm(signUpInfo.getFormId(), examination.getTitle());
        } else {
            formId = formService.initForm(examination.getShId(), SubjectEnum.TRAINING_EXAM, 1);
        }
        signUpInfo.setFormId(formId);
        signUpInfoMapper.insertSelective(signUpInfo);
        List<XhySignUpFee> feeList = examination.getFeeList();
        if (feeList == null) {
            feeList = new ArrayList<>();
        }
        XhySignUpFee resitFee = examination.getResitFee();
        if (resitFee != null) {
            resitFee.setFeeType(-1);
            feeList.add(resitFee);
        }
        signUpFeeService.addFeeList(feeList, signUpInfo);
    }

    private void saveExaminationSettings(ZpExamination examination) {
        //固定试卷题目来源：题目固定在试卷中，无需保存按题型抽题设置
        if (isPaperSource(examination)) {
            return;
        }
        //开启了正式考试
        if (((examination.getBitSwitch() >> 1) & 1) == 1) {
            updateExaminationSetting(examination.getFormalSettings(), examination.getId(), 1);
        }
        //开启了模拟考试
        if ((examination.getBitSwitch() & 1) == 1) {
            updateExaminationSetting(examination.getSimulationSettings(), examination.getId(), 0);
        }
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public void correctExamination(List<CorrectExaminationBo> list, Long examinationResultId, CorrectExamOperatorBo operator) {
        ZpExaminationResult result = examinationResultMapper.selectByPrimaryKey(examinationResultId);
        AssertUtils.error(result == null, "未找到考试结果");
        AssertUtils.error(operator == null || operator.getUserId() == null, "未获取到批改人");
        AssertUtils.error(!Objects.equals(result.getShId(), operator.getShId()), "无权批改该考试结果");
        AssertUtils.error(CollUtil.isEmpty(list), "请至少提交一道题的分数");
        ZpExamination examination = getExaminationById(result.getExaminationId());
        AssertUtils.error(examination == null, "未找到考试信息");
        List<ZpExaminationSetting> examinationSetting = getScoringSettings(result.getExaminationId(), result.getExaminationType(), result.getPaperId());
        // 固定卷同时有题库配置和题型兜底配置，只统计后者，避免每道主观题重复计数。
        boolean paperSource = result.getPaperId() != null || isPaperSource(examination);
        Integer questionNums = examinationSetting.stream().filter(e -> !paperSource || Objects.equals(e.getQuestionnaireId(), 0)).filter(e -> GRADABLE_QUESTION_TYPES.contains(e.getQuestionType())).map(ZpExaminationSetting::getNum).reduce(Integer::sum).orElse(0);
        AssertUtils.error(questionNums == 0, "该卷没有可人工批改的题目");
        if (list.size() != questionNums) {
            throw new ValidateException("批改题目数量与考试设置的主观题数量不匹配！");
        }
        //将分数保存到数据库
        Map<Integer, CorrectExaminationBo> correctExaminationBoMap = list.stream().collect(Collectors.toMap(CorrectExaminationBo::getQuestionId, e -> e));
        XhyQuestionnaireAnswer questionnaireAnswer = getExamAnswers(result.getShId(), examinationResultId);
        AssertUtils.error(questionnaireAnswer == null, "考试答案不存在");
        questionnaireAnswer.getAnswer().forEach(e -> {
            if (correctExaminationBoMap.containsKey(e.getQuestionId())) {
                e.setScore(correctExaminationBoMap.get(e.getQuestionId()).getScore());
            }
        });
        questionnaireAnswer.setUpdateTime(new Date());
        questionnaireAnswerMapper.updateByPrimaryKeySelective(questionnaireAnswer);
        Date now = new Date();
        result.setScore(questionnaireAnswer.getTotalScore());
        result.setPass(result.getScore() >= getResultPassCredit(result, examination));
        result.setUpdateTime(now);
        result.setNeedCorrect(false);
        result.setCorrectBy(operator.getUserId());
        result.setCorrectTime(now);
        examinationResultMapper.updateByPrimaryKeySelective(result);
        // 模拟成绩不改变正式考试通过状态，也不能触发自动发证。
        if (result.getSignUserId() != null && Objects.equals(result.getExaminationType(), 1)) {
            updateUserPassStatus(result.getSignUserId(), result.getPass() ? 1 : -1);
        }
    }

    @Override
    public List<ZpExamination> getWxList(Integer shId, Integer page, Integer size) {
        return getWxList(shId, page, size, null);
    }

    @Override
    public List<ZpExamination> getWxList(Integer shId, Integer page, Integer size, Long categoryId) {
        List<ZpExamination> examinations = getExaminations(shId, null, 1, true, page, size, true, categoryId);
        List<Long> examinationIds = examinations.stream().map(ZpExamination::getId).collect(Collectors.toList());
        Map<Long, XhySignUpFee> feeMap = signUpInfoService.getFeeBySubjectIds(examinationIds, 3);
        examinations.forEach(e -> {
            XhySignUpFee signUpFee = feeMap.get(e.getId());
            if (signUpFee != null) {
                e.setMemberFee(signUpFee.getMemberFee());
                e.setNoMemberFee(signUpFee.getNoMemberFee());
            }
        });
        return examinations;
    }

    @Override
    public Set<Long> getWxCategoryIdsWithData(Integer shId) {
        return new HashSet<>(examinationMapper.selectWxCategoryIdsWithData(shId, true, true, 1));
    }

    @Override
    public Map<String, Object> getMmsExaminationList(Integer shId, Integer page, Integer size, Long categoryId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : Math.min(size, 100);
        // 与小程序共用目录筛选。共享的最低价包含补考费，普通报名费用以实际可选票种为准。
        List<ZpExamination> examinations = getExaminations(shId, null, 1, true, pageNum, pageSize, true, categoryId);
        long total = PageInfo.of(examinations).getTotal();
        List<MmsExaminationListVo> list = examinations.stream().map(this::toMmsExaminationListVo).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    private MmsExaminationListVo toMmsExaminationListVo(ZpExamination examination) {
        MmsExaminationListVo vo = new MmsExaminationListVo();
        vo.setId(examination.getId());
        vo.setTitle(examination.getTitle());
        vo.setThumbImg(examination.getThumbImg());
        vo.setEndTime(examination.getEndTime());
        return vo;
    }

    @Override
    public List<XhyClassification> getMmsExaminationCategories(Integer shId) {
        Map<String, Object> categoryMap = classificationService.getListWithTotal(shId, ClassificationTypeEnum.EXAMINATION.getType(), 1, 0);
        Object rows = categoryMap.get("list");
        if (!(rows instanceof List)) {
            return Collections.emptyList();
        }
        // 与小程序 onlyHasData=true 口径一致：只保留当前目录确实有考试的分类。
        Set<Long> categoryIdsWithData = getWxCategoryIdsWithData(shId);
        return ((List<?>) rows).stream().filter(XhyClassification.class::isInstance).map(XhyClassification.class::cast).filter(item -> item.getId() != null && categoryIdsWithData.contains(item.getId().longValue())).collect(Collectors.toList());
    }

    @Override
    public MmsExaminationRegistrationDetailVo getMmsExaminationRegistrationDetail(Long examinationId, Integer shId) {
        // 目录详情与报名写入使用同一准入，离线下架或已截止的分享链接不再暴露报名信息。
        ZpExamination examination = getMmsExaminationForRegistration(examinationId, shId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndTypeAndShId(shId, examinationId, SignUpTypeEnum.EXAM.getType());
        MmsExaminationRegistrationDetailVo vo = new MmsExaminationRegistrationDetailVo();
        vo.setId(examination.getId());
        vo.setShId(examination.getShId());
        vo.setTitle(examination.getTitle());
        vo.setThumbImg(examination.getThumbImg());
        vo.setDescription(examination.getDescription());
        vo.setStartTime(examination.getStartTime());
        vo.setEndTime(examination.getEndTime());
        vo.setPublishStatus(examination.getPublishStatus());
        vo.setSuId(signUpInfo == null ? null : signUpInfo.getId());
        return vo;
    }

    @Override
    public ZpExamination getMmsExaminationForRegistration(Long examinationId, Integer shId) {
        ZpExamination examination = examinationId == null ? null : examinationMapper.selectByPrimaryKey(examinationId);
        // 不按开考权限取详情：目录链接只证明考试 id，归属和状态必须在这里独立校验。
        AssertUtils.error(examination == null || Boolean.TRUE.equals(examination.getDeleted()) || !Objects.equals(examination.getShId(), shId), "未找到该考试！");
        AssertUtils.error(!MmsExamRegistrationGuard.isRegistrationOpen(examination, shId, new Date()), "考试未上线或已结束，暂不可报名！");
        return examination;
    }

    @Override
    public Map<String, Object> getExaminationUsers(Long examinationId, String keyword, Integer page, Integer size) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examinationId, 3);
        PageHelper.startPage(page, size);
        List<ExaminationUserVo> users = trainingSignUserService.getExaminationUsers(signUpInfo.getShId(), signUpInfo.getId(), keyword, examinationId);
        //校验列表是否添加掩码
        checkListCover(signUpInfo.getShId(), users);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", users);
        map.put("total", ((int) PageInfo.of(users).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getExaminationUsers(ExaminationSignUserSearchDto dto) {
        XhySignUpInfo signUpInfo = getExaminationSignUpInfo(dto);
        SignUpSearchBo searchBo = buildExaminationSignUpSearchBo(dto, signUpInfo, true);
        return signUpNonActivityListService.getNonActivitySignUpList(searchBo, true);
    }

    private XhySignUpInfo getExaminationSignUpInfo(ExaminationSignUserSearchDto dto) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(dto.getExaminationId(), SignUpTypeEnum.EXAM.getType());
        AssertUtils.error(!Objects.equals(dto.getShId(), signUpInfo.getShId()), "未找到考试报名信息！");
        return signUpInfo;
    }

    private SignUpSearchBo buildExaminationSignUpSearchBo(ExaminationSignUserSearchDto dto, XhySignUpInfo signUpInfo, boolean withPage) {
        SignUpSearchBo searchBo = new SignUpSearchBo();
        searchBo.setShId(dto.getShId());
        searchBo.setSuId(signUpInfo.getId());
        searchBo.setFormId(signUpInfo.getFormId());
        searchBo.setKeyword(dto.getKeyword());
        searchBo.setSearchCondition(dto.getSearchCondition());
        searchBo.setNonActivitySortType(2);
        searchBo.setExactRegistrationStatus(1);
        if (withPage) {
            searchBo.setPage(dto.getPage() == null ? 1 : dto.getPage());
            searchBo.setSize(dto.getSize() == null ? 10 : dto.getSize());
        }
        // 缺省按报名时间倒序，最新报名在最上面；点表头才改方向。抽签号仍允许显式传入
        String sortField = StringUtils.isBlank(dto.getSortField()) ? "createTime" : dto.getSortField();
        AssertUtils.error(!"createTime".equals(sortField) && !"drawNo".equals(sortField), "排序条件不合法！");
        searchBo.setSortField(sortField);
        searchBo.setSortType("asc".equalsIgnoreCase(dto.getSortType()) ? "asc" : "desc");
        return searchBo;
    }

    /**
     * 校验列表是否添加掩码
     */
    private void checkListCover(Integer shId, List<ExaminationUserVo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        // 根据 chamber 的 列表手机掩码 来决定是否添加掩码
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            for (ExaminationUserVo record : list) {
                if (record != null && record.getMobile() != null) {
                    record.setMobile(DesensitizedUtil.mobilePhone(record.getMobile()));
                }
            }
        }
    }

    @Override
    public List<ExaminationUserVo> getExaminationUsers(Long examinationId, String keyword) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examinationId, 3);
        return trainingSignUserService.getExaminationUsers(signUpInfo.getShId(), signUpInfo.getId(), keyword, examinationId);
    }

    public Long validIfNecessary(Integer shId, Long examinationId, Integer examinationType, Long userId, Long signUserId) {
        ZpExamination examination = getExaminationById(examinationId);
        if (examination == null) {
            throw new ValidateException("未找到考试信息！");
        }
        // 正常考试需要校验 知识竞赛的考试不需要校验更多参数
        if (examination.getType() == 2) {
            return null;
        }
        if (examination.getType() == 3) {
            validDailyAnswer(examination, userId);
            return null;
        }
        signUserId = getSignUserId(shId, examination, userId, signUserId);
        //防止时间差导致不能交卷，将时间推迟两分钟，模拟考试不限制时间
        if (examinationType == 1 && examination.getEndTime() != null && examination.getEndTime().before(DateUtils.addMinutes(new Date(), -2))) {
            throw new ValidateException("考试时间已结束！");
        }
        if (examinationType == 1 && examination.getFormalLimit() > 0) {
            if (getRemainFormalTimes(examination, signUserId, 1) <= 0) {
                throw new ValidateException("您的考试参与次数已达上限，无法参与！");
            }
        }
        if (examinationType == 0 && examination.getSimulationLimit() > 0) {
            int count = getExaminationCountByUserId(examinationId, signUserId, 0);
            if (count >= examination.getSimulationLimit()) {
                throw new ValidateException("您的模拟考试参与次数已达上限，无法参与！");
            }
        }
        return signUserId;
    }

    private void validDailyAnswer(ZpExamination examination, Long userId) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andEqualTo("examinationId", examination.getId()).andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("commited", 1).andBetween("createTime", DateUtil.beginOfDay(new Date()), DateUtil.endOfDay(new Date()));
        int count = examinationResultMapper.selectCountByExample(example);
        if (examination.getFormalLimit() != -1 && count >= examination.getFormalLimit()) {
            throw new ValidateException("您今天参与答题次数已打上限！");
        }
    }

    /**
     * 获取当前报名人剩余可以考试的次数，正式考试次数+购买的补考次数-已考试次数
     *
     * @param examination
     * @param signUserId
     * @param examType
     * @return
     */
    private int getRemainFormalTimes(ZpExamination examination, Long signUserId, Integer examType) {
        ZPExample example = new ZPExample(XhyExaminationResit.class);
        example.and().andEqualTo("signUserId", signUserId).andEqualTo("deleted", 0).andEqualTo("effective", true);
        List<XhyExaminationResit> examinationResits = examinationResitMapper.selectByExample(example);
        Integer resitTimes = examinationResits.stream().map(XhyExaminationResit::getResitTimes).reduce(Integer::sum).orElse(0);
        int usedTimes = getExaminationCountByUserId(examination.getId(), signUserId, examType);
        if (examType == 0) {
            return resolveRemainExamTimes(examination.getSimulationLimit(), usedTimes, 0);
        }
        return resolveRemainExamTimes(examination.getFormalLimit(), usedTimes, resitTimes);
    }

    /**
     * limit < 0 视为不限次，避免 -1 算出负数后把「开始考试」藏掉。
     */
    private int resolveRemainExamTimes(Integer limit, int usedTimes, int extraTimes) {
        int resolvedLimit = limit == null ? 0 : limit;
        if (resolvedLimit < 0) {
            return Integer.MAX_VALUE;
        }
        return resolvedLimit + extraTimes - usedTimes;
    }

    @Override
    public String exportUsers(ExaminationSignUserSearchDto dto, Long taskId) {
        XhySignUpInfo signUpInfo = getExaminationSignUpInfo(dto);
        SignUpSearchBo searchBo = buildExaminationSignUpSearchBo(dto, signUpInfo, false);
        List<XhySignUpUser> users = signUpNonActivityListService.listNonActivitySignUpUsers(searchBo);
        AssertUtils.error(CollUtil.isEmpty(users), "暂无报名人员，无法导出！");
        ZpExamination examination = examinationMapper.selectByPrimaryKey(dto.getExaminationId());
        String exportTitle = StringUtils.isNotBlank(dto.getExportTitle()) ? dto.getExportTitle() : examination.getTitle();
        return signUpNonActivityListService.nonActivitySignUserListForExport(searchBo, users, taskId, EXAMINATION_SIGN_LIST_SUB_TYPE, dto.getExaminationId(), SignUpTypeEnum.EXAM.getType(), dto.getColumnIds(), exportTitle, Boolean.TRUE.equals(dto.getNeedAttachments()));
    }

    @Override
    public String exportUsers(Long examinationId) {
        List<ExaminationUserVo> examinationUsers = getExaminationUsers(examinationId, null);
        if (examinationUsers.isEmpty()) {
            throw new ValidateException("暂无报名人员，无法导出！");
        }
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(examinationId, 3);
        List<XhyFormField> questions = formService.getFields(examination.getShId(), signUpInfo.getFormId(), true);
        if (questions == null || questions.isEmpty()) {
            throw new ValidateException("没有题目，无法导出！");
        }
        List<List<String>> headers = questions.stream().map(e -> Collections.singletonList(e.getFieldName())).collect(Collectors.toList());
        headers.add(Collections.singletonList("考试是否通过"));
        headers.add(Collections.singletonList("报名时间"));
        List<XhyFormAnswer> answers = formService.getAnsByFormId(examination.getShId(), signUpInfo.getFormId());
        Map<Long, XhyFormAnswer> userAnswerMap = answers.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        List<List<String>> data = new ArrayList<>();
        for (ExaminationUserVo vo : examinationUsers) {
            List<String> row = new ArrayList<>();
            XhyFormAnswer userAnswer = userAnswerMap.get(vo.getId());
            Map<Long, String> answerMap = userAnswer != null ? userAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswer)) : null;
            for (XhyFormField question : questions) {
                String answer = "";
                if (answerMap != null) {
                    answer = answerMap.getOrDefault(question.getId(), "");
                } else if (CommonUtil.isNotBlank(question.getFieldProperty())) {
                    row.add(getFieldValue(question.getFieldProperty(), vo));
                }
                //处理链接为不设限域名
                if (FormFieldTypeEnum.needHyperlink(question.getParamType())) {
                    answer = COSClientUtils.dealExportAddress(answer);
                }
                row.add(answer);
            }
            row.add(vo.getExaminationPassed() != null && vo.getExaminationPassed() ? "已通过" : "未通过");
            row.add(DateUtil.format(vo.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            data.add(row);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, examination.getTitle() + "-报名信息表", headers, null);
        return cosClientUtils.uploadFile(bytes, examination.getShId(), examination.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String getFieldValue(String fieldName, ExaminationUserVo examinationUser) {
        try {
            Field field = examinationUser.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (String) field.get(examinationUser);
        } catch (Exception ignored) {
        }
        return "";
    }

    /**
     * 根据考试结果表id 和商会id删除考试结果
     *
     * @param id   考试结果表id
     * @param shId 商会id
     */
    @Override
    public void deleteExamResultById(Long id, Integer shId) {
        examinationResultMapper.logicDeleteById(id);
    }

    @Override
    public ZpExaminationResult getLastExamResult(Long examinationId, Long signUserId, Long userId, Integer examinationType) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        Example.Criteria criteria = example.or().andEqualTo("examinationId", examinationId).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        if (examinationType != null) {
            criteria.andEqualTo("examinationType", examinationType);
        }
        if (signUserId != null) {
            criteria.andEqualTo("signUserId", signUserId);
        }
        example.setOrderByClause("create_time desc");
        return examinationResultMapper.selectByExampleLimitOne(example);
    }

    private Map<Integer, ZpExaminationSetting> getExaminationSettingMap(ZpExaminationResult result) {
        List<ZpExaminationSetting> examinationSettings = getScoringSettings(result.getExaminationId(), result.getExaminationType(), result.getPaperId());
        return examinationSettings.stream().collect(Collectors.toMap(ZpExaminationSetting::getQuestionType, e -> e, FunctionUtils.mapMerge()));
    }

    @Override
    public ZpExamination getExaminationDetail(Long id, Long userId) {
        return getExaminationDetail(id, userId, (Long) null);
    }

    @Override
    public ZpExamination getExaminationDetail(Long id, Long userId, Long signUserId) {
        ZpExamination examination = getExaminationById(id);
        if (!examination.getPublishStatus()) {
            throw new ValidateException(456, "考试已下线！");
        }
        // 知识竞赛的轮次考试直接返回考试详情
        if (examination.getType() != 1) {
            fillSimulationPaperOptions(examination, userId, signUserId);
            fillExercisePaperOptions(examination);
            return examination;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(examination.getShId(), id);
        if (signUserId == null && userId != null) {
            XhySignUpUser registration = signUpUserService.getRegisterBySuIdAndUserId(userId, signUpInfo.getId());
            signUserId = registration == null ? null : registration.getId();
        }
        fillSimulationPaperOptions(examination, userId, signUserId);
        fillExercisePaperOptions(examination);
        //查找最近的考试结果id
        ZpExaminationResult result = getLastExamResult(id, null, userId, null);
        examination.setExamResultId(result == null ? null : result.getId());
        examination.setHasUnCommitedResult(result != null && !result.getCommited());
        int registerCount = signUpRequestService.getSignUpRegisterCount(userId, signUpInfo.getId());
        examination.setRegisterCount(registerCount);
        examination.setSuId(signUpInfo.getId());
        return examination;
    }

    @Override
    public List<ZpExamination> getListByType(Integer shId, String title, Integer type) {
        ZPExample example = new ZPExample(ZpExamination.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", type);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        PageHelper.startPage(1, 10);
        return examinationMapper.selectByExample(example);
    }

    @Override
    public void setExaminationScore(List<TrainingUserVo> users) {
        List<Long> signUserIds = users.stream().map(TrainingUserVo::getId).collect(Collectors.toList());
        List<ZpExaminationResult> resultList = getResultsBySignUserIds(signUserIds);
        Map<Long, Optional<ZpExaminationResult>> map = resultList.stream().filter(e -> e.getExaminationType() == 1).collect(Collectors.groupingBy(ZpExaminationResult::getSignUserId, Collectors.maxBy(Comparator.comparing(ZpExaminationResult::getScore))));
        users.forEach(e -> {
            if (map.containsKey(e.getId())) {
                map.get(e.getId()).ifPresent(er -> e.setScore(er.getScore()));
            }
        });
    }

    @Override
    public void setExaminationScoreForSignUpUsers(List<XhySignUpUser> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        List<Long> signUserIds = users.stream().map(XhySignUpUser::getId).collect(Collectors.toList());
        List<ZpExaminationResult> resultList = getResultsBySignUserIds(signUserIds);
        Map<Long, Optional<ZpExaminationResult>> map = resultList.stream().filter(e -> e.getExaminationType() == 1).collect(Collectors.groupingBy(ZpExaminationResult::getSignUserId, Collectors.maxBy(Comparator.comparing(ZpExaminationResult::getScore))));
        users.forEach(e -> {
            if (map.containsKey(e.getId())) {
                map.get(e.getId()).ifPresent(er -> e.setScore(er.getScore()));
            }
        });
    }

    @Override
    public void setExaminationScoreForSignUsersByExamMap(List<XhySignUpUser> users, Map<Long, Long> signUserIdToExaminationId) {
        if (CollUtil.isEmpty(users) || signUserIdToExaminationId == null || signUserIdToExaminationId.isEmpty()) {
            return;
        }
        List<Long> signUserIds = new ArrayList<>(signUserIdToExaminationId.keySet());
        List<ZpExaminationResult> resultList = getResultsBySignUserIds(signUserIds);
        Map<Long, Optional<ZpExaminationResult>> maxByUser = resultList.stream().filter(e -> Objects.equals(e.getExaminationType(), 1)).filter(e -> {
            Long expectedExamId = signUserIdToExaminationId.get(e.getSignUserId());
            return expectedExamId != null && expectedExamId.equals(e.getExaminationId());
        }).collect(Collectors.groupingBy(ZpExaminationResult::getSignUserId, Collectors.maxBy(Comparator.comparing(ZpExaminationResult::getScore, Comparator.nullsLast(Double::compare)))));
        users.forEach(u -> {
            if (maxByUser.containsKey(u.getId())) {
                maxByUser.get(u.getId()).ifPresent(er -> u.setScore(er.getScore()));
            }
        });
    }

    @Override
    public List<ExaminationResultVo> getExamResultList(Integer shId, Long suId, Long formId, Boolean pass, String keyword, Integer examType, String sortField, String sortType, Long userId, Integer correctStatus) {
        String resolvedSortField = resolveExamResultSortField(sortField);
        String resolvedSortType = resolveExamResultSortType(sortType);
        List<ExaminationResultVo> resultVoList = examinationResultMapper.getExamResultList(shId, suId, pass, StrUtil.trim(keyword), examType, resolvedSortField, resolvedSortType, userId, correctStatus);
        fillResultPaperTitles(shId, resultVoList);
        fillCanCorrect(resultVoList);
        fillExpiredStatus(resultVoList);
        fillResultFieldAnswers(shId, formId, resultVoList);
        // 同一课程或继续教育可关联多场考试，逐行按实际考试开关处理，不能只看当前页第一条。
        if (CollUtil.isNotEmpty(resultVoList)) {
            List<Long> examinationIds = resultVoList.stream().map(ExaminationResultVo::getExaminationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, ZpExamination> examinations = examinationIds.isEmpty() ? Collections.emptyMap() : getExaminationByIds(examinationIds);
            for (ExaminationResultVo result : resultVoList) {
                if (!Objects.equals(result.getExaminationType(), 1) || !isSignConfirmEnabled(shId, examinations.get(result.getExaminationId()))) {
                    result.setSignPic(null);
                }
            }
        }
        fillCorrectStatus(resultVoList);
        return resultVoList;
    }

    @Override
    public boolean hasSignConfirmResult(Integer shId, Long suId, Integer examType, Long userId) {
        return !Objects.equals(examType, 0) && examinationResultMapper.existsSignConfirmResult(shId, suId, userId);
    }

    private boolean isSignConfirmEnabled(Integer shId, ZpExamination examination) {
        return examination != null && !Boolean.TRUE.equals(examination.getDeleted()) && Objects.equals(shId, examination.getShId()) && Arrays.asList(1, 4, 5).contains(examination.getType()) && Objects.equals(examination.getDeployType(), 0) && Boolean.TRUE.equals(examination.getSignConfirm());
    }

    @Override
    public int countNeedCorrect(Integer shId, Long suId, Integer examType, Long userId) {
        return examinationResultMapper.countNeedCorrect(shId, suId, examType, userId);
    }

    /**
     * 批量补「是否存在可人工评分题型」：优先按答卷实际使用的试卷批量查题型，题库卷再按考试+类型查 setting。
     * 历史答卷可能没存 paper_id，此时回退到考试配置的试卷，保持与 correctExamination 的 getScoringSettings 同口径；
     * 否则固定卷的历史待批改成绩会被判成不可批改，前端连批改入口都不会给。
     */
    private void fillCanCorrect(List<ExaminationResultVo> results) {
        if (CollUtil.isEmpty(results)) {
            return;
        }
        Map<Long, ZpExamination> examinationMap = getExaminationPaperInfo(results);
        Map<Long, Long> resultPaperIdMap = new HashMap<>();
        for (ExaminationResultVo vo : results) {
            Long paperId = vo.getPaperId();
            if (paperId == null) {
                ZpExamination examination = examinationMap.get(vo.getExaminationId());
                if (isPaperSource(examination)) {
                    paperId = resolveExamPaperId(examination, vo.getExaminationType());
                }
            }
            if (paperId != null) {
                resultPaperIdMap.put(vo.getId(), paperId);
            }
        }
        List<Long> paperIds = resultPaperIdMap.values().stream().distinct().collect(Collectors.toList());
        Map<Long, Boolean> paperCanCorrect = getPaperCanCorrect(paperIds);
        Map<String, Boolean> settingCanCorrect = getSettingCanCorrect(results, resultPaperIdMap);
        for (ExaminationResultVo vo : results) {
            Long paperId = resultPaperIdMap.get(vo.getId());
            if (paperId != null) {
                vo.setCanCorrect(paperCanCorrect.getOrDefault(paperId, false));
            } else {
                vo.setCanCorrect(settingCanCorrect.getOrDefault(vo.getExaminationId() + ":" + vo.getExaminationType(), false));
            }
        }
    }

    /**
     * 只取判断试卷来源需要的字段，避免把整张考试表读进内存。
     */
    private Map<Long, ZpExamination> getExaminationPaperInfo(List<ExaminationResultVo> results) {
        List<Long> examinationIds = results.stream().map(ExaminationResultVo::getExaminationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(examinationIds)) {
            return new HashMap<>();
        }
        ZPExample example = new ZPExample(ZpExamination.class);
        example.or().andIn("id", examinationIds);
        example.selectProperties("id", "sourceType", "paperId", "simulationPaperId");
        return examinationMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpExamination::getId, e -> e, (a, b) -> a));
    }

    /**
     * 与卷面计分同口径取卷：模拟考未单独配卷时退回正式试卷。
     */
    private Long resolveExamPaperId(ZpExamination examination, Integer examinationType) {
        Long paperId = Objects.equals(examinationType, 0) ? examination.getSimulationPaperId() : examination.getPaperId();
        if ((paperId == null || paperId == 0) && Objects.equals(examinationType, 0)) {
            paperId = examination.getPaperId();
        }
        return paperId != null && paperId > 0 ? paperId : null;
    }

    /**
     * 按试卷批量取题型，只查题型字段，不加载题干/选项。
     */
    private Map<Long, Boolean> getPaperCanCorrect(List<Long> paperIds) {
        Map<Long, Boolean> paperCanCorrect = new HashMap<>();
        if (CollUtil.isEmpty(paperIds)) {
            return paperCanCorrect;
        }
        Map<Long, Boolean> hit = new HashMap<>();
        ZPExample example = new ZPExample(ZpExamPaperQuestion.class);
        example.or().andIn("paperId", paperIds);
        example.selectProperties("paperId", "questionType");
        for (ZpExamPaperQuestion row : examPaperQuestionMapper.selectByExample(example)) {
            if (GRADABLE_QUESTION_TYPES.contains(row.getQuestionType())) {
                hit.put(row.getPaperId(), true);
            }
        }
        for (Long paperId : paperIds) {
            paperCanCorrect.put(paperId, hit.getOrDefault(paperId, false));
        }
        return paperCanCorrect;
    }

    /**
     * 无卷可依的答卷才看题型设置表：按 (考试,考试类型) 汇总是否存在可批题型。
     */
    private Map<String, Boolean> getSettingCanCorrect(List<ExaminationResultVo> results, Map<Long, Long> resultPaperIdMap) {
        Map<String, Boolean> settingCanCorrect = new HashMap<>();
        List<Long> examinationIds = results.stream().filter(e -> resultPaperIdMap.get(e.getId()) == null).map(ExaminationResultVo::getExaminationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(examinationIds)) {
            return settingCanCorrect;
        }
        ZPExample example = new ZPExample(ZpExaminationSetting.class);
        example.or().andIn("examinationId", examinationIds);
        example.selectProperties("examinationId", "examinationType", "questionType", "num");
        for (ZpExaminationSetting setting : examinationSettingMapper.selectByExample(example)) {
            if (setting.getNum() != null && setting.getNum() > 0 && GRADABLE_QUESTION_TYPES.contains(setting.getQuestionType())) {
                settingCanCorrect.put(setting.getExaminationId() + ":" + setting.getExaminationType(), true);
            }
        }
        return settingCanCorrect;
    }

    /**
     * 三态由 need_correct + correct_by 推导，前端不再自己判断。
     */
    private void fillCorrectStatus(List<ExaminationResultVo> results) {
        if (CollUtil.isEmpty(results)) {
            return;
        }
        for (ExaminationResultVo vo : results) {
            if (Boolean.TRUE.equals(vo.getNeedCorrect())) {
                vo.setCorrectStatus(0);
            } else if (vo.getCorrectBy() != null) {
                vo.setCorrectStatus(1);
            } else {
                vo.setCorrectStatus(2);
            }
        }
    }

    private String correctStatusText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
        case 0: 
            return "待批改";
        case 1: 
            return "已批改";
        case 2: 
            return "系统评分";
        default: 
            return "";
        }
    }

    /**
     * 批量按实际答卷补名称，避免历史记录因考试配置换卷而显示另一套试卷。
     */
    private void fillResultPaperTitles(Integer shId, List<ExaminationResultVo> results) {
        if (CollUtil.isEmpty(results)) {
            return;
        }
        List<Long> paperIds = results.stream().map(ExaminationResultVo::getPaperId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (paperIds.isEmpty()) {
            return;
        }
        Map<Long, ZpExamPaper> papers = examPaperService.getByIds(paperIds, shId).stream().collect(Collectors.toMap(ZpExamPaper::getId, paper -> paper));
        for (ExaminationResultVo result : results) {
            ZpExamPaper paper = papers.get(result.getPaperId());
            if (paper != null) {
                result.setPaperTitle(paper.getTitle());
            }
        }
    }

    /**
     * 按 signUserId（报名记录 id）填充报名表单答案，供列表按报名表单字段展示。
     */
    private void fillResultFieldAnswers(Integer shId, Long formId, List<ExaminationResultVo> resultVoList) {
        if (formId == null || CollUtil.isEmpty(resultVoList)) {
            return;
        }
        List<Long> signUserIds = resultVoList.stream().map(ExaminationResultVo::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(signUserIds)) {
            return;
        }
        Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formService.getFieldAnswers(shId, formId, signUserIds);
        resultVoList.forEach(e -> e.setFieldAnswers(fieldAnswers.getOrDefault(e.getSignUserId(), new HashMap<>())));
    }

    private String resolveExamResultSortField(String sortField) {
        return "score".equals(sortField) ? sortField : null;
    }

    private String resolveExamResultSortType(String sortType) {
        if ("asc".equalsIgnoreCase(sortType)) {
            return "asc";
        }
        if ("desc".equalsIgnoreCase(sortType)) {
            return "desc";
        }
        return null;
    }

    @Override
    public ZpExamination getExaminationDetail(Long id, Long userId, String cacheKey) {
        ZpExamination examination = getExaminationById(id);
        if (!examination.getPublishStatus()) {
            throw new ValidateException(456, "考试已下线！");
        }
        if (examination.getTimeLimit() != null && examination.getTimeLimit() > 0) {
            Date startTime = new Date();
            //计算考试截止时间
            Date endTime = DateUtils.addMinutes(startTime, examination.getTimeLimit());
            //看redis的计时缓存是否存在，如果存在根据缓存算出当前考试的结束时间
            String key = Constants.RACE_TIME + userId + ":" + id;
            long expire = redisUtil.getExpire(key);
            if (expire > 0) {
                endTime = DateUtil.offsetSecond(startTime, (int) expire - 30);
            } else if (StringUtils.isNotBlank(cacheKey)) {
                //如果redis的key不存在，有可能是过期了，也有可能没有参与过考试，这个时候根据前端传的考试题目缓存的key去数据库查询
                //如果查到了，说明有参加过考试，且计时已结束，结束时间用题目缓存的添加时间+限时
                XhyCache cache = cacheService.searchCache(examination.getShId(), cacheKey);
                if (cache != null) {
                    endTime = DateUtils.addMinutes(cache.getCreateTime(), examination.getTimeLimit());
                }
            }
            if (examination.getEndTime() != null) {
                examination.setEndTime(endTime.before(examination.getEndTime()) ? endTime : examination.getEndTime());
            } else {
                examination.setEndTime(endTime);
            }
            //计算考试开始时间，注意考试未开始的情况
            if (examination.getStartTime() != null) {
                examination.setStartTime(examination.getStartTime().after(startTime) ? examination.getStartTime() : startTime);
            }
        }
        // 非正常考试直接返回
        if (examination.getType() != 1) {
            return examination;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(examination.getShId(), id);
        XhySignUpUser examinationUser = signUpUserService.getRegisterBySuIdAndUserId(userId, signUpInfo.getId());
        examination.setRegisterStatus(examinationUser != null);
        //查找最近的考试结果id
        if (examinationUser != null) {
            ZpExaminationResult result = getLastExamResult(id, examinationUser.getId(), userId, null);
            examination.setExamResultId(result == null ? null : result.getId());
        }
        int registerCount = signUpRequestService.getSignUpRegisterCount(userId, signUpInfo.getId());
        examination.setRegisterCount(registerCount);
        examination.setSuId(signUpInfo.getId());
        return examination;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyExamination(Integer shId, Long examinationId, String newExaminationName, boolean hasSignInfo) {
        ZpExamination examination = getExaminationById(examinationId);
        if (examination == null || examination.getDeleted()) {
            throw new ValidateException("要复制的考试不存在！");
        }
        if (Arrays.asList(1, 4, 5).contains(examination.getType())) {
            if (!isExamSwitchEnabled(examination.getBitSwitch(), 2) || !Objects.equals(examination.getDeployType(), 0)) {
                examination.setSignConfirm(false);
            }
            validateResultPublicationSettings(examination);
        }
        Date now = new Date();
        // 先复制考试本体
        ZpExamination copyExamination = new ZpExamination();
        BeanUtils.copyProperties(examination, copyExamination);
        // 设置新的id
        copyExamination.setId(SequenceUtils.getLongSequence());
        copyExamination.setTitle(newExaminationName);
        copyExamination.setCreateTime(now);
        copyExamination.setUpdateTime(now);
        // 不复制正式/模拟题库与抽题分值设置，需在复制后重新选择题库并编辑题目设置
        copyExamination.setQuestionnaireId(null);
        copyExamination.setSimulationQuestionnaire(null);
        copyExamination.setFormalBankMode(0);
        copyExamination.setSimulationBankMode(0);
        examinationMapper.insertSelective(copyExamination);
        //是否存在报名信息
        if (hasSignInfo) {
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, examinationId);
            if (signUpInfo == null) {
                throw new ValidateException("要复制的考试报名信息不存在！");
            }
            // 复制票种和报名信息
            List<XhySignUpFee> feeList = signUpInfoService.getFeeList(signUpInfo.getId(), shId);
            if (feeList != null && feeList.size() > 0) {
                feeList.forEach(e -> e.setId(null));
                copyExamination.setFeeList(feeList);
            }
            XhySignUpFee resitFee = signUpInfoService.getResitFee(signUpInfo.getId());
            examination.setResitFee(resitFee);
            copyExamination.setSignUpInfo(signUpInfo);
            addSignUpInfo(copyExamination, examinationId);
            // 复制支付配置
            ZpPayInvoiceSetting payInvoiceSetting = payInvoiceSettingService.getDetail(shId, examinationId, 6);
            if (payInvoiceSetting != null) {
                payInvoiceSetting.setId(null);
                payInvoiceSetting.setSubjectId(copyExamination.getId());
                payInvoiceSettingService.saveSetting(payInvoiceSetting);
            }
        }
        return copyExamination.getId();
    }

    @Override
    public ZpExaminationResult getExistResult(Long examId, List<Long> signUserIds) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.or().andEqualTo("examinationId", examId).andIn("signUserId", signUserIds).andEqualTo("commited", 1).andEqualTo("deleted", 0);
        return examinationResultMapper.selectByExampleLimitOne(example);
    }

    public List<ZpExaminationResult> getByIds(List<Long> ids) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andIn("id", ids).andEqualTo("deleted", 0);
        return examinationResultMapper.selectByExample(example);
    }

    @Override
    public String batchExportResultDetail(BatchExamResultExportDto exportDto, Long taskId) {
        List<ZpExaminationResult> results;
        if (CollUtil.isNotEmpty(exportDto.getResultIds())) {
            results = getByIds(exportDto.getResultIds());
        } else {
            // 未勾选时为导出全部：与成绩列表同口径，按页面来源的报名类型定位报名事项（课程考试的成绩挂在课程报名记录下）
            AssertUtils.error(exportDto.getSubjectId() == null, "参数错误");
            int signUpType = exportDto.getSubType() == null ? SignUpTypeEnum.EXAM.getType() : exportDto.getSubType();
            XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(exportDto.getSubjectId(), signUpType);
            results = examinationResultMapper.getResultsBySuId(exportDto.getShId(), signUpInfo.getId(), exportDto.getExamType(), exportDto.getPass(), exportDto.getKeyword());
        }
        if (CollUtil.isEmpty(results)) {
            throw new ValidateException("没有考试结果");
        }
        List<Long> signUserIds = results.stream().map(ZpExaminationResult::getSignUserId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpUser> signUserMap = CollUtil.isEmpty(signUserIds) ? Collections.emptyMap() : signUpUserService.getByIds(signUserIds).stream().collect(Collectors.toMap(XhySignUpUser::getId, e -> e));
        List<Long> userIds = results.stream().filter(e -> e.getSignUserId() == null || e.getSignUserId() <= 0).map(ZpExaminationResult::getUserId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = CollUtil.isEmpty(userIds) ? Collections.emptyMap() : MemberUserService.getByIds(userIds);
        List<Long> paperIds = results.stream().map(ZpExaminationResult::getPaperId).filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        Map<Long, ZpExamPaper> papers = examPaperService.getByIds(paperIds, exportDto.getShId()).stream().collect(Collectors.toMap(ZpExamPaper::getId, paper -> paper));
        List<FormExportResult> dtoList = new ArrayList<>();
        int index = 0;
        for (ZpExaminationResult result : results) {
            index++;
            XhyUser user;
            if (result.getSignUserId() != null && result.getSignUserId() > 0) {
                XhySignUpUser signUser = signUserMap.get(result.getSignUserId());
                AssertUtils.error(signUser == null, "未找到成绩对应的报名记录");
                user = new XhyUser();
                user.setUsername(signUser.getUsername());
                user.setMobile(signUser.getMobile());
                user.setCompanyName(signUser.getCompanyName());
            } else {
                user = userMap.get(result.getUserId());
            }
            byte[] bytes = exportResult(result, user, exportDto.getExportTitle(), papers.get(result.getPaperId()));
            FormExportResult formExportResult = new FormExportResult();
            formExportResult.setBytes(bytes);
            formExportResult.setTitle(index + "-" + user.getUsername() + "-" + user.getMobile());
            dtoList.add(formExportResult);
        }
        return cosClientUtils.uploadZipCos(exportDto.getShId(), exportDto.getExportTitle(), dtoList, taskId);
    }

    @Override
    public void resitFree(ZpLogin login, Long examinationId, Long signUserId) {
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        if (examination == null) {
            throw new ValidateException("未找到考试信息！");
        }
        if (!examination.getResitEnable()) {
            throw new ValidateException("考试不支持补考！");
        }
        BigDecimal fee = getActResitFee(login, signUserId);
        AssertUtils.error(fee.compareTo(BigDecimal.ZERO) != 0, "补考需缴纳费用！");
        addResit(signUserId, examination);
    }

    @Override
    public Boolean offlinePayCheck(Integer shId, Long signUserId) {
        ZPExample example = new ZPExample(XhyExaminationResit.class);
        example.and().andEqualTo("signUserId", signUserId).andEqualTo("deleted", 0).andEqualTo("effective", false);
        example.setOrderByClause("create_time desc");
        XhyExaminationResit examinationResit = examinationResitMapper.selectByExampleLimitOne(example);
        if (examinationResit != null) {
            TkPayNotify notify = payNotifyMapper.selectByPrimaryKey(examinationResit.getPayId());
            return notify != null && notify.getPayType().equals(PayTypeEnum.OFFLINE_PAY.getPayType());
        }
        return false;
    }

    @Override
    public void deleteExaminationResult(List<Long> examinationIds, Long userId) {
        if (examinationIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.or().andIn("examinationId", examinationIds).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        ZpExaminationResult record = new ZpExaminationResult();
        record.setDeleted(true);
        examinationResultMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<ZpExaminationResult> getResultsBySignUserIds(List<Long> signUserIds) {
        if (signUserIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.or().andIn("signUserId", signUserIds).andEqualTo("deleted", 0);
        return examinationResultMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getExerciseRecords(Long examinationId, Integer page, Integer size) {
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        if (examination == null || examination.getExerciseId() == null) {
            return null;
        }
        PageHelper.startPage(page, size);
        List<ExerciseRecordVo> exerciseRecord = exerciseService.getExerciseRecord(examination);
        Map<String, Object> result = new HashMap<>();
        result.put("exerciseRecord", exerciseRecord);
        result.put("total", ((int) PageInfo.of(exerciseRecord).getTotal()));
        return result;
    }

    @Override
    public String exportExerciseRecords(Long examinationId) {
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        if (examination == null || examination.getExerciseId() == null) {
            throw new ValidateException("未配置刷题练习！");
        }
        List<ExerciseRecordVo> exerciseRecord = exerciseService.getExerciseRecord(examination);
        byte[] bytes = ExcelUtils.writeExcel(exerciseRecord, "刷题练习记录", null, ExerciseRecordVo.class);
        return cosClientUtils.uploadFile(bytes, examination.getShId(), examination.getTitle() + "刷题记录", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExaminationResultDto partakeExamination(Long examinationId, Integer shId, Integer examinationType, Long userId, Long signUserId) {
        return partakeExamination(examinationId, shId, examinationType, userId, signUserId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExaminationResultDto partakeExamination(Long examinationId, Integer shId, Integer examinationType, Long userId, Long signUserId, Long paperId) {
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new ValidateException("未找到个人信息！");
        }
        ZpExamination examination = getExaminationById(examinationId);
        AssertUtils.error(!Objects.equals(user.getShId(), examination.getShId()), "考试不属于当前商会！");
        AssertUtils.error(!Objects.equals(examinationType, 0) && !Objects.equals(examinationType, 1), "考试类型不合法！");
        // 固定试卷必须属于当前已开启的考试分支，不能通过传入任意 paperId 绕过配置。
        if (isPaperSource(examination)) {
            AssertUtils.error(Boolean.TRUE.equals(examination.getDeleted()) || !Boolean.TRUE.equals(examination.getPublishStatus()), "考试已下线！");
            AssertUtils.error(!isExamSwitchEnabled(examination.getBitSwitch(), examinationType == 0 ? 1 : 2), "本次考试暂未开放！");
        }
        shId = user.getShId();
        signUserId = validIfNecessary(user.getShId(), examinationId, examinationType, userId, signUserId);
        ExaminationResultDto examinationResultDto = new ExaminationResultDto();
        //查询最近一次的考试记录
        ZpExaminationResult lastExamResult = getLastExamResult(examinationId, signUserId, userId, examinationType);
        List<TkQuestionnaireQuestions> questionRandom;
        Date endTime = null;
        //如果为空，或者考试已提交，增加新的考试记录
        if (lastExamResult == null || lastExamResult.getCommited()) {
            Long selectedPaperId = resolveStartPaperId(examination, examinationType, paperId);
            questionRandom = selectedPaperId == null ? getQuestionRandom(examinationId, shId, examinationType, userId, false) : examPaperService.getPaperQuestions(shId, selectedPaperId);
            //记录考试
            lastExamResult = addExaminationResult(examinationId, shId, examinationType, userId, signUserId, selectedPaperId);
            //提前写入所有的题目
            addResultQuestions(shId, lastExamResult, questionRandom);
            endTime = getEndTime(examinationId, new Date(), examinationType);
            if (endTime != null) {
                redisUtil.set(Constants.EXAMINATION_RESULT_TIMER + lastExamResult.getId(), 1, DateUtil.between(lastExamResult.getCreateTime(), endTime, DateUnit.SECOND) + 15);
            }
        } else {
            // 续考以原答卷为准，不允许另选试卷替换已经作答的题目。
            Long resultPaperId = lastExamResult.getPaperId();
            if (resultPaperId == null && isPaperSource(examination)) {
                resultPaperId = Objects.equals(examinationType, 0) ? examination.getSimulationPaperId() : examination.getPaperId();
            }
            AssertUtils.error(paperId != null && (!Objects.equals(examinationType, 0) || !Objects.equals(paperId, resultPaperId)), "请先完成当前未交卷的模拟考试，再选择其他试卷！");
            questionRandom = getExaminationQuestionsWithResult(shId, lastExamResult.getId(), false);
            endTime = getEndTime(examinationId, lastExamResult.getCreateTime(), examinationType);
        }
        questionRandom.forEach(e -> e.setCorrectOptions(null));
        examinationResultDto.setResultId(lastExamResult.getId());
        examinationResultDto.setPaperId(lastExamResult.getPaperId());
        ZpExamPaper resultPaper = examPaperService.getById(lastExamResult.getPaperId(), shId);
        examinationResultDto.setPaperTitle(resultPaper == null ? null : resultPaper.getTitle());
        examinationResultDto.setQuestions(questionRandom);
        examinationResultDto.setEndTime(endTime);
        examinationResultDto.setPreventLeave(Boolean.TRUE.equals(examination != null ? examination.getPreventLeave() : null));
        return examinationResultDto;
    }

    /**
     * 答卷截止时间。模拟只走限时，不套考试统一结束时间；
     * 正式考取限时与考试 endTime 的较早者，只配 endTime 时也倒计时。
     */
    private Date getEndTime(Long examinationId, Date startTime, Integer examinationType) {
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationId);
        Date limitEndTime = null;
        if (examination.getTimeLimit() != null && examination.getTimeLimit() > 0) {
            limitEndTime = DateUtils.addMinutes(startTime, examination.getTimeLimit());
        }
        Date examEndTime = Objects.equals(examinationType, 1) ? examination.getEndTime() : null;
        if (limitEndTime == null) {
            return examEndTime;
        }
        if (examEndTime == null || limitEndTime.before(examEndTime)) {
            return limitEndTime;
        }
        return examEndTime;
    }

    @Override
    public void commitQuestion(SingleQuestionCommitDto commitDto) {
        ZpExaminationResult examinationResult = examinationResultMapper.selectByPrimaryKey(commitDto.getResultId());
        AssertUtils.error(examinationResult == null, "未找到考试参与记录！");
        //判断考试剩余时间，如果时间已到，不允许提交
        Date endTime = getEndTime(examinationResult.getExaminationId(), examinationResult.getCreateTime(), examinationResult.getExaminationType());
        AssertUtils.error(endTime != null && DateUtil.offsetSecond(endTime, 15).before(new Date()), "提交失败，考试时间已到！");
        XhyQuestionnaireAnswer examAnswers = getExamAnswers(examinationResult.getShId(), commitDto.getResultId());
        AssertUtils.error(examAnswers == null, "提交失败，考试题目不存在！");
        List<Integer> questionIds = examAnswers.getAnswer().stream().map(AnswerItemBo::getQuestionId).distinct().collect(Collectors.toList());
        int index = questionIds.indexOf(commitDto.getQuestionId());
        AssertUtils.error(index < 0, "提交失败，题目不在本场考试中！");
        examAnswers.getAnswer().removeIf(e -> Objects.equals(e.getQuestionId(), commitDto.getQuestionId()));
        List<SingleQuestionCommitDto.AnswerItem> answers = commitDto.getAnswers();
        if (CollUtil.isEmpty(answers)) {
            AnswerItemBo answerItemBo = new AnswerItemBo();
            answerItemBo.setQuestionId(commitDto.getQuestionId());
            examAnswers.getAnswer().add(index, answerItemBo);
        } else {
            for (SingleQuestionCommitDto.AnswerItem answerItem : answers) {
                AnswerItemBo answerItemBo = new AnswerItemBo();
                answerItemBo.setQuestionId(commitDto.getQuestionId());
                answerItemBo.setOptionId(answerItem.getOptionId());
                answerItemBo.setSortOrder(answerItem.getSortOrder());
                answerItemBo.setOtherOption(answerItem.getOtherOption());
                examAnswers.getAnswer().add(index++, answerItemBo);
            }
        }
        questionnaireAnswerMapper.updateByPrimaryKeySelective(examAnswers);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ZpExaminationResult finishExamination(Long resultId) {
        ZpExaminationResult examinationResult = examinationResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(examinationResult == null, "未找到考试参与记录！");
        //如果考试已提交，直接返回
        if (examinationResult.getCommited()) {
            return examinationResult;
        }
        XhyQuestionnaireAnswer examAnswers = getExamAnswers(examinationResult.getShId(), resultId);
        AssertUtils.error(examAnswers == null, "提交失败，考试题目不存在！");
        ExaminationAutoCorrectResult correctResult = autoCorrect(examinationResult.getShId(), examAnswers.getAnswer(), examinationResult.getExaminationId(), examinationResult.getExaminationType(), examinationResult.getPaperId());
        questionnaireAnswerMapper.updateByPrimaryKeySelective(examAnswers);
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationResult.getExaminationId());
        //获取考试的用时
        int timeUsed = (int) DateUtil.between(examinationResult.getCreateTime(), new Date(), DateUnit.SECOND);
        //如果考试不限时，用时为时间差，考试限时取限时和时间差的最小值，因为时间差有可能超过了限时
        examinationResult.setTimeUsed(examination.getTimeLimit() == -1 ? timeUsed : Math.min(timeUsed, examination.getTimeLimit() * 60));
        examinationResult.setCommited(true);
        examinationResult.setScore(correctResult.getScore());
        Integer passCredit = getResultPassCredit(examinationResult, examination);
        examinationResult.setPass(correctResult.getScore() >= passCredit);
        examinationResult.setNeedCorrect(correctResult.getScore() < passCredit && correctResult.isHasInput());
        examinationResultMapper.updateByPrimaryKeySelective(examinationResult);
        if (examinationResult.getSignUserId() != null) {
            //如果是正式考试，并且已通过需要修改报名记录的考试状态
            if (examinationResult.getExaminationType() == 1) {
                updateUserPassStatus(examinationResult.getSignUserId(), examinationResult.getPass() ? 1 : correctResult.isHasInput() ? 0 : -1);
            }
        }
        userAttendWriteService.updateAttendTime(examinationResult.getShId(), examinationResult.getExaminationId(), UserAttendSubjectTypeEnum.EXAM.getType(), Lists.newArrayList(examinationResult.getUserId()), new Date());
        addExaminationPoint(examinationResult);
        return examinationResult;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> finishWxExamination(Long userId, Long resultId) {
        ZpExaminationResult result = getOwnedResult(userId, resultId);
        ZpExamination examination = getExaminationById(result.getExaminationId());
        AssertUtils.error(!Objects.equals(result.getShId(), examination.getShId()), "无权操作该考试记录！");
        // 外层事务涵盖原交卷流程；签名另起请求，不能让上传或签名失败回滚成绩。
        return buildFinishSignResponse(finishExamination(resultId), examination);
    }

    /**
     * 两端共用公布、批改及签名开关判定，仅返回当场签名所需字段。
     */
    private Map<String, Object> buildFinishSignResponse(ZpExaminationResult result, ZpExamination examination) {
        boolean needSignConfirm = isSignConfirmEnabled(result.getShId(), examination) && Objects.equals(result.getExaminationType(), 1) && !Boolean.TRUE.equals(result.getNeedCorrect()) && getCanViewExamResult(examination) && StrUtil.isBlank(result.getSignPic());
        Map<String, Object> response = new HashMap<>();
        response.put("resultId", result.getId());
        response.put("needSignConfirm", needSignConfirm);
        response.put("needCorrect", Boolean.TRUE.equals(result.getNeedCorrect()));
        if (needSignConfirm) {
            response.put("score", result.getScore());
            response.put("pass", result.getPass());
        }
        return response;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public void confirmResultSign(Long userId, Long resultId, String signPic) {
        ZpExaminationResult result = getOwnedResult(userId, resultId);
        ZpExamination examination = getExaminationById(result.getExaminationId());
        AssertUtils.error(!isSignConfirmEnabled(result.getShId(), examination) || !Objects.equals(result.getExaminationType(), 1), "当前考试无需签名确认！");
        AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()), "考试尚未交卷！");
        AssertUtils.error(Boolean.TRUE.equals(result.getNeedCorrect()) || !getCanViewExamResult(examination), "考试成绩尚未公布！");
        AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(signPic), "签名图片地址不合法！");
        String key = COSClientUtils.getKey(signPic);
        String ownedPrefix = "shy/" + result.getShId() + "/examination/" + userId + "/";
        AssertUtils.error(!key.matches(ownedPrefix + "[a-zA-Z0-9-]+/[a-zA-Z0-9_-]+_signa\\.(?i:png|jpg|jpeg)"), "签名图片不属于当前考生！");
        if (StrUtil.isNotBlank(result.getSignPic())) {
            AssertUtils.error(!Objects.equals(signPic, result.getSignPic()), "考试已签名，不能重复签名！");
            return;
        }
        int updated = examinationResultMapper.confirmResultSign(result.getShId(), userId, resultId, signPic);
        if (updated == 0) {
            // 条件更新竞争失败后用当前读确认幂等，避免可重复读快照看不到另一请求刚保存的同一图片。
            String savedSignPic = examinationResultMapper.getResultSignForUpdate(result.getShId(), userId, resultId);
            AssertUtils.error(!Objects.equals(signPic, savedSignPic), "考试已签名，不能重复签名！");
        }
    }

    private ZpExaminationResult getOwnedResult(Long userId, Long resultId) {
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null, "未找到个人信息！");
        ZpExaminationResult result = examinationResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(result == null || Boolean.TRUE.equals(result.getDeleted()), "未找到考试参与记录！");
        AssertUtils.error(!Objects.equals(result.getUserId(), userId) || !Objects.equals(result.getShId(), user.getShId()), "无权操作该考试记录！");
        return result;
    }

    private void addExaminationPoint(ZpExaminationResult result) {
        Long companyMemberId = null;
        if (result.getSignUserId() != null && result.getSignUserId() > 0) {
            XhySignUpUser signUser = signUpUserService.getById(result.getSignUserId());
            AssertUtils.error(signUser == null || !Objects.equals(signUser.getShId(), result.getShId()) || !Objects.equals(signUser.getUserId(), result.getUserId()), "考试报名信息不匹配！");
            // 培训和继续教育考试复用所属报名，不能按考试 ID 另查当前单位会籍。
            companyMemberId = signUser.getCompanyMemberId();
        }
        userPointAutoGrantService.addUserPoint(result.getShId(), null, result.getUserId(), result.getExaminationId(), UserPointEnum.EXAM, companyMemberId);
    }

    @Override
    public ZpExamination getMmsExaminationDetail(Long examinationId, Long userId, Long signUserId) {
        MmsExamAccess access = getMmsExamAccess(examinationId, userId, signUserId);
        ZpExamination detail = getExaminationDetail(examinationId, userId, access.getSignUser().getId());
        fillMmsExaminationResultState(detail, access);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExaminationResultDto partakeMmsExamination(Long examinationId, Integer examinationType, Long userId, Long signUserId) {
        return partakeMmsExamination(examinationId, examinationType, userId, signUserId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExaminationResultDto partakeMmsExamination(Long examinationId, Integer examinationType, Long userId, Long signUserId, Long paperId) {
        MmsExamAccess access = getMmsExamAccess(examinationId, userId, signUserId);
        validateMmsExamCanStart(access, examinationType);
        return partakeExamination(examinationId, access.getUser().getShId(), examinationType, userId, access.getSignUser().getId(), paperId);
    }

    @Override
    public void commitMmsQuestion(Long userId, SingleQuestionCommitDto commitDto) {
        ZpExaminationResult examinationResult = validateMmsResultAccess(userId, commitDto.getResultId(), false);
        AssertUtils.error(Boolean.TRUE.equals(examinationResult.getCommited()), "考试已提交，不能继续答题！");
        commitQuestion(commitDto);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> finishMmsExamination(Long userId, Long resultId) {
        ZpExaminationResult result = validateMmsResultAccess(userId, resultId, false);
        ZpExamination examination = getExaminationById(result.getExaminationId());
        // 到点/切屏自动交卷与小程序一致，交卷本身不再二次拦截超时。
        return buildFinishSignResponse(finishExamination(resultId), examination);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    @Transactional(rollbackFor = Exception.class)
    public void confirmMmsResultSign(Long userId, Long resultId, String signPic) {
        validateMmsResultAccess(userId, resultId, true);
        // 自调用共用签名保存，事务由 MMS 入口持有，与先前交卷请求隔离。
        confirmResultSign(userId, resultId, signPic);
    }

    @Override
    public int getMmsRemainExamTimes(Long userId, Long signUserId, Long examinationId, Integer examType) {
        MmsExamAccess access = getMmsExamAccess(examinationId, userId, signUserId);
        AssertUtils.error(!Objects.equals(examType, 0) && !Objects.equals(examType, 1), "考试类型不合法！");
        return getRemainFormalTimes(access.getExamination(), access.getSignUser().getId(), examType);
    }

    @Override
    public List<TkQuestionnaireQuestions> getMmsExaminationQuestionsWithResult(Long userId, Long examinationResultId) {
        ZpExaminationResult examinationResult = validateMmsResultAccess(userId, examinationResultId, true);
        ZpExamination examination = getExaminationById(examinationResult.getExaminationId());
        AssertUtils.error(!getCanViewExamResult(examination), "考试成绩尚未公布！");
        AssertUtils.error(Objects.equals(examination.getDeployAnswer(), -1), "考试答案未公布！");
        return getExaminationQuestionsWithResult(examinationResult.getShId(), examinationResultId, true);
    }

    /**
     * MMS 说明页和开考接口共用的报名归属校验，避免仅依赖前端传入的 signUserId。
     */
    private MmsExamAccess getMmsExamAccess(Long examinationId, Long userId, Long requestedSignUserId) {
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null, "未找到个人信息！");
        ZpExamination examination = getExaminationById(examinationId);
        AssertUtils.error(!Objects.equals(user.getShId(), examination.getShId()), "考试不属于当前商会！");
        AssertUtils.error(!Boolean.TRUE.equals(examination.getPublishStatus()), "考试已下线！");
        AssertUtils.error(!Objects.equals(examination.getType(), 1) && !Objects.equals(examination.getType(), 4), "当前考试类型不支持 MMS 开考！");
        XhySignUpInfo signUpInfo;
        XhySignUpUser signUser;
        if (Objects.equals(examination.getType(), 1)) {
            signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(user.getShId(), examinationId);
            AssertUtils.error(signUpInfo == null || !Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()), "未找到考试报名配置！");
            signUser = requestedSignUserId == null ? signUpUserService.getRegisterBySuIdAndUserId(userId, signUpInfo.getId()) : signUpUserService.getById(requestedSignUserId);
        } else {
            signUser = trainingCourseQuerySupport.getSignUpRecord(examinationId, userId, requestedSignUserId);
            signUpInfo = signUser == null ? null : signUpInfoService.getSignUpInfoById(signUser.getSuId());
        }
        AssertUtils.error(!isMmsSignUserOf(signUser, user, signUpInfo, examinationId), "未找到当前用户的有效报名记录！");
        AssertUtils.error(isSignUpExpired(signUser), Objects.equals(examination.getType(), 4) ? "您的课程已过期，请重新报名！" : "报名已过期，无法考试");
        ZpTrainingCourse course = null;
        if (Objects.equals(examination.getType(), 4)) {
            AssertUtils.error(!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()), "未找到培训报名配置！");
            course = trainingCourseQuerySupport.getCourseById(signUpInfo.getSubjectId(), false);
            AssertUtils.error(course == null || !Objects.equals(course.getExaminationId(), examinationId), "培训考试与课程不匹配！");
        }
        return new MmsExamAccess(user, examination, signUpInfo, signUser, course);
    }

    private boolean isMmsSignUserOf(XhySignUpUser signUser, XhyUser user, XhySignUpInfo signUpInfo, Long examinationId) {
        if (signUser == null || user == null || !Objects.equals(signUser.getUserId(), user.getId()) || !Objects.equals(signUser.getShId(), user.getShId()) || Objects.equals(signUser.getDeleted(), 1) || signUser.getRegistrationStatus() == null || signUser.getRegistrationStatus() < 1 || signUpInfo == null || !Objects.equals(signUpInfo.getShId(), user.getShId())) {
            return false;
        }
        if (Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType())) {
            return Objects.equals(signUpInfo.getSubjectId(), examinationId) && Objects.equals(signUser.getSuId(), signUpInfo.getId()) && (Objects.equals(signUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS.getStatus()) || Objects.equals(signUser.getRegistrationStatus(), RegistrationStatusEnum.SUCCESS_LIVE_PAY.getStatus()));
        }
        return Objects.equals(signUpInfo.getType(), SignUpTypeEnum.TRAINING.getType()) && Objects.equals(getTrainingCourseExaminationId(signUpInfo.getSubjectId()), examinationId);
    }

    private Long getTrainingCourseExaminationId(Long courseId) {
        ZpTrainingCourse course = trainingCourseQuerySupport.getCourseById(courseId, false);
        return course == null ? null : course.getExaminationId();
    }

    private void validateMmsExamCanStart(MmsExamAccess access, Integer examinationType) {
        AssertUtils.error(!Objects.equals(examinationType, 0) && !Objects.equals(examinationType, 1), "考试类型不合法！");
        ZpExamination examination = access.getExamination();
        int switchBit = Objects.equals(examinationType, 1) ? 2 : 1;
        AssertUtils.error(!isExamSwitchEnabled(examination.getBitSwitch(), switchBit), examinationType == 1 ? "正式考试暂未开放！" : "模拟考试暂未开放！");
        if (Objects.equals(examinationType, 1)) {
            validateMmsFormalTime(examination);
            AssertUtils.error(Objects.equals(access.getSignUser().getPassed(), 1), "您已通过本次考试！");
            ZpExaminationResult lastFormal = getLastExamResult(examination.getId(), access.getSignUser().getId(), access.getUser().getId(), 1);
            AssertUtils.error(lastFormal != null && Boolean.TRUE.equals(lastFormal.getCommited()) && Boolean.TRUE.equals(lastFormal.getPass()), "您已通过本次考试！");
            AssertUtils.error(lastFormal != null && Boolean.TRUE.equals(lastFormal.getCommited()) && Boolean.TRUE.equals(lastFormal.getNeedCorrect()), "考试结果待批改，暂不能再次考试！");
            AssertUtils.error(getRemainFormalTimes(examination, access.getSignUser().getId(), 1) <= 0, "您的正式考试次数已用完！");
            validateMmsCourseLearning(access);
            return;
        }
        AssertUtils.error(getRemainFormalTimes(examination, access.getSignUser().getId(), 0) <= 0, "您的模拟考试次数已用完！");
    }

    private void validateMmsFormalTime(ZpExamination examination) {
        Date now = new Date();
        AssertUtils.error(examination.getStartTime() != null && now.before(examination.getStartTime()), "考试尚未开始！");
        AssertUtils.error(examination.getEndTime() != null && now.after(examination.getEndTime()), "考试已结束！");
    }

    private void validateMmsCourseLearning(MmsExamAccess access) {
        if (!Objects.equals(access.getExamination().getType(), 4) || !Boolean.TRUE.equals(access.getCourse().getLearnedLimit())) {
            return;
        }
        // 课程已在准入链路校验归属，使用其 shId 同时约束课堂和学时流水。
        Float learnedHours = onlineClassroomService.getPartakeHours(access.getCourse().getShId(), access.getUser().getId(), access.getCourse().getId());
        Float totalHours = onlineClassroomService.getTotalHoursByCourseId(access.getCourse().getShId(), access.getCourse().getId());
        BigDecimal current = BigDecimal.valueOf(learnedHours == null ? 0.0 : learnedHours);
        BigDecimal required = access.getCourse().getNeedClassHours();
        if (required == null || required.compareTo(BigDecimal.ZERO) <= 0) {
            BigDecimal total = BigDecimal.valueOf(totalHours == null ? 0.0 : totalHours);
            AssertUtils.error(current.compareTo(total) < 0, "请先学完全部课程才能开始考试！");
            return;
        }
        AssertUtils.error(current.compareTo(required) < 0, "请先获得至少" + required.stripTrailingZeros().toPlainString() + "学时才能开始考试！");
    }

    private void fillMmsExaminationResultState(ZpExamination detail, MmsExamAccess access) {
        ZpExaminationResult latest = getLastExamResult(detail.getId(), access.getSignUser().getId(), access.getUser().getId(), null);
        ZpExaminationResult formal = getLastExamResult(detail.getId(), access.getSignUser().getId(), access.getUser().getId(), 1);
        boolean passed = Objects.equals(access.getSignUser().getPassed(), 1) || formal != null && Boolean.TRUE.equals(formal.getPass());
        boolean needCorrect = formal != null && Boolean.TRUE.equals(formal.getCommited()) && Boolean.TRUE.equals(formal.getNeedCorrect());
        detail.setMmsPassed(passed);
        detail.setMmsNeedCorrect(needCorrect);
        detail.setExamResultId(passed && formal != null ? formal.getId() : latest == null ? null : latest.getId());
        detail.setHasUnCommitedResult(latest != null && !Boolean.TRUE.equals(latest.getCommited()));
        detail.setSuId(access.getSignUpInfo().getId());
    }

    private ZpExaminationResult validateMmsResultAccess(Long userId, Long resultId, boolean requireCommitted) {
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null, "未找到个人信息！");
        ZpExaminationResult result = examinationResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(result == null || Boolean.TRUE.equals(result.getDeleted()), "未找到考试参与记录！");
        AssertUtils.error(!Objects.equals(result.getUserId(), userId) || !Objects.equals(result.getShId(), user.getShId()), "无权操作该考试记录！");
        ZpExamination examination = getExaminationById(result.getExaminationId());
        AssertUtils.error(!Objects.equals(examination.getShId(), user.getShId()) || (!Objects.equals(examination.getType(), 1) && !Objects.equals(examination.getType(), 4)), "当前考试不支持 MMS 操作！");
        if (requireCommitted) {
            AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()), "考试尚未交卷！");
        }
        return result;
    }

    private void addResultQuestions(Integer shId, ZpExaminationResult examinationResult, List<TkQuestionnaireQuestions> questionRandom) {
        List<AnswerItemBo> questions = questionRandom.stream().map(e -> {
            AnswerItemBo answerItemBo = new AnswerItemBo();
            answerItemBo.setQuestionId(e.getId());
            return answerItemBo;
        }).collect(Collectors.toList());
        XhyQuestionnaireAnswer questionnaireAnswer = new XhyQuestionnaireAnswer();
        questionnaireAnswer.setRecordId(examinationResult.getId());
        questionnaireAnswer.setRecordType(QuestionnaireTypeEnum.EXAMINATION.getType());
        questionnaireAnswer.setId(SequenceUtils.getLongSequence());
        questionnaireAnswer.setShId(shId);
        questionnaireAnswer.setAnswer(questions);
        questionnaireAnswer.setCreateTime(new Date());
        questionnaireAnswer.setUpdateTime(new Date());
        questionnaireAnswer.setDeleted(false);
        questionnaireAnswerMapper.insertSelective(questionnaireAnswer);
    }

    private ZpExaminationResult addExaminationResult(Long examinationId, Integer shId, Integer examinationType, Long userId, Long signUserId, Long paperId) {
        ZpExaminationResult examinationResult = new ZpExaminationResult();
        examinationResult.setCreateTime(new Date());
        examinationResult.setUpdateTime(new Date());
        examinationResult.setUserId(userId);
        examinationResult.setShId(shId);
        examinationResult.setExaminationId(examinationId);
        examinationResult.setPaperId(paperId);
        examinationResult.setSignUserId(signUserId);
        examinationResult.setId(SequenceUtils.getLongSequence());
        examinationResult.setExaminationType(examinationType);
        examinationResult.setCommited(false);
        examinationResultMapper.insertSelective(examinationResult);
        return examinationResult;
    }

    @Override
    public BigDecimal getActResitFee(ZpLogin login, Long signUserId) {
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        if (signUpUser == null) {
            throw new ValidateException("未找到报名记录！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        if (signUpInfo == null) {
            throw new ValidateException("未找到报名配置！");
        }
        // 补考费始终按报名人所属报名配置：培训带考试(type=2)用培训报名上的补考费，不切换到考试报名配置
        XhySignUpFee resitFee = signUpInfoService.getResitFee(signUpInfo.getId());
        if (resitFee == null) {
            return BigDecimal.ZERO;
        }
        AssertUtils.error(!Objects.equals(login.getShId(), signUpUser.getShId()) || !Objects.equals(signUpInfo.getShId(), signUpUser.getShId()), "报名信息不属于当前协会！");
        UserFormDto userInfo = new UserFormDto();
        userInfo.setUserId(signUpUser.getUserId());
        userInfo.setMobile(signUpUser.getMobile());
        userInfo.setIdCard(signUpUser.getIdCard());
        userInfo.setCompanyName(signUpUser.getCompanyName());
        MultiFeeDto feeItem = new MultiFeeDto();
        feeItem.setFeeId(resitFee.getId());
        feeItem.setBuyNum(1);
        SingleUserSignFeeDto feeDto = new SingleUserSignFeeDto();
        feeDto.setShId(signUpInfo.getShId());
        feeDto.setSuId(signUpInfo.getId());
        feeDto.setUserId(login.getUserId());
        feeDto.setMemberId(login.getMemberId());
        feeDto.setUserInfo(userInfo);
        feeDto.setMultiFees(Collections.singletonList(feeItem));
        // 预览与支付校验共用报名算费，会员权益按本次报名单位判断。
        return signUpFeeService.getSingleUserFee(feeDto).getFee();
    }

    private void addResit(Long signUserId, ZpExamination examination) {
        XhyExaminationResit examinationResit = new XhyExaminationResit();
        examinationResit.setShId(examination.getShId());
        examinationResit.setPayId(-1);
        examinationResit.setSignUserId(signUserId);
        examinationResit.setEffective(true);
        examinationResit.setCreateTime(new Date());
        examinationResit.setUpdateTime(new Date());
        examinationResit.setResitTimes(examination.getFormalLimit());
        addResit(examinationResit);
    }

    private byte[] exportResult(ZpExaminationResult examinationResult, XhyUser user, String examTitle, ZpExamPaper paper) {
        List<List<String>> data = new ArrayList<>();
        List<String> row1 = new ArrayList<>();
        row1.add("考生姓名：" + user.getUsername());
        row1.add("手机号：" + user.getMobile());
        row1.add("单位：" + user.getCompanyName());
        data.add(row1);
        List<String> row2 = new ArrayList<>();
        row2.add("考试时间：" + DateUtils.DateToStr(examinationResult.getCreateTime()));
        String paperTitle = paper != null && StringUtils.isNotBlank(paper.getTitle()) ? paper.getTitle() : examinationResult.getPaperId() == null ? "—" : "试卷编号：" + examinationResult.getPaperId();
        row2.add("考试名称：" + examTitle + "；试卷名称：" + paperTitle);
        row2.add("得分：" + examinationResult.getScore());
        data.add(row2);
        List<String> head = new ArrayList<>();
        head.add("类型");
        head.add("题目");
        head.add("正确答案");
        head.add("考生答题");
        head.add("解析");
        head.add("满分");
        head.add("得分");
        data.add(head);
        List<TkQuestionnaireQuestions> list = getExaminationQuestionsWithResult(examinationResult.getShId(), examinationResult.getId(), true);
        if (CommonUtil.collectionIsNotNull(list)) {
            for (TkQuestionnaireQuestions questions : list) {
                // 判断题/问答题没有选项，getList() 可能为 null；选择题才需要构建选项映射
                List<TkQuestionnaireOptions> questionOptions = questions.getList();
                Map<Integer, String> options = questionOptions == null ? Collections.emptyMap() : questionOptions.stream().filter(Objects::nonNull).collect(Collectors.toMap(TkQuestionnaireOptions::getId, TkQuestionnaireOptions::getOption));
                List<String> row = new ArrayList<>();
                row.add(ExaminationQuestionType.getDescByQuestionType(questions.getQuestionType()));
                row.add(questions.getQuestionTitle());
                if (questions.isSelectQuestion()) {
                    if (CommonUtil.isNotBlank(questions.getCorrectOptions())) {
                        row.add(getOptionContent(options, questions.getCorrectOptions()));
                    }
                    if (CommonUtil.isNotBlank(questions.getSelectOption())) {
                        row.add(getOptionContent(options, questions.getSelectOption()));
                    }
                } else if (questions.getQuestionType() == ExaminationQuestionType.JUDGE.getQuestionType()) {
                    row.add("1".equals(questions.getCorrectOptions()) ? "正确" : "错误");
                    row.add("1".equals(questions.getSelectOption()) ? "正确" : "错误");
                } else {
                    row.add(questions.getCorrectOptions());
                    row.add(questions.getSelectOption());
                }
                row.add(questions.getAnalysis());
                row.add(questions.getFullScore() == null ? "0" : questions.getFullScore().toString());
                row.add(questions.getScore() == null ? "0" : questions.getScore().toString());
                data.add(row);
            }
        }
        WriteHandler writeHandler = new RowWriteHandler() {
            @Override
            public void afterRowDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Row row, Integer relativeRowIndex, Boolean isHead) {
                if (relativeRowIndex == 2) {
                    // 假设我们要给第3行（从0开始计数）加底色
                    Workbook workbook = writeSheetHolder.getSheet().getWorkbook();
                    CellStyle cellStyle = workbook.createCellStyle();
                    cellStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex()); // 设置前景填充颜色
                    cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    cellStyle.setAlignment(HorizontalAlignment.CENTER);
                    int cellNum = row.getLastCellNum();
                    for (int i = 0; i < cellNum; i++) {
                        row.getCell(i).setCellStyle(cellStyle);
                    }
                }
            }
        };
        return ExcelUtils.writeExcelWithOutHead(data, examTitle + "-报名信息表", writeHandler);
    }

    @Override
    public String exportResultDetail(Long resultId) {
        ZpExaminationResult examinationResult = examinationResultMapper.selectByPrimaryKey(resultId);
        AssertUtils.error(examinationResult == null, "没有找到考试结果");
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationResult.getExaminationId());
        AssertUtils.error(examination == null, "没有找到考试信息");
        XhyUser user;
        if (examinationResult.getSignUserId() != null && examinationResult.getSignUserId() > 0) {
            XhySignUpUser signUser = signUpUserService.getById(examinationResult.getSignUserId());
            AssertUtils.error(signUser == null, "未找到成绩对应的报名记录");
            user = new XhyUser();
            user.setUsername(signUser.getUsername());
            user.setMobile(signUser.getMobile());
            user.setCompanyName(signUser.getCompanyName());
        } else {
            user = userService.getById(examinationResult.getUserId());
        }
        ZpExamPaper paper = examPaperService.getById(examinationResult.getPaperId(), examinationResult.getShId());
        byte[] bytes = exportResult(examinationResult, user, examination.getTitle(), paper);
        return cosClientUtils.uploadFile(bytes, examination.getShId(), user.getUsername(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String exportResultDetail(Long resultId, Integer shId) {
        // 管理端导出按成绩记录 id + sh_id 取记录，防止跨租户导出他人成绩明细。
        ZpExaminationResult examinationResult = examinationResultMapper.selectByPrimaryKeyWithTenant(resultId, shId);
        AssertUtils.error(examinationResult == null, "没有找到考试结果");
        ZpExamination examination = examinationMapper.selectByPrimaryKey(examinationResult.getExaminationId());
        AssertUtils.error(examination == null, "没有找到考试信息");
        XhyUser user;
        if (examinationResult.getSignUserId() != null && examinationResult.getSignUserId() > 0) {
            XhySignUpUser signUser = signUpUserService.getById(examinationResult.getSignUserId());
            AssertUtils.error(signUser == null, "未找到成绩对应的报名记录");
            user = new XhyUser();
            user.setUsername(signUser.getUsername());
            user.setMobile(signUser.getMobile());
            user.setCompanyName(signUser.getCompanyName());
        } else {
            user = userService.getById(examinationResult.getUserId());
        }
        ZpExamPaper paper = examPaperService.getById(examinationResult.getPaperId(), examinationResult.getShId());
        byte[] bytes = exportResult(examinationResult, user, examination.getTitle(), paper);
        return cosClientUtils.uploadFile(bytes, examination.getShId(), user.getUsername(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public XhySignUpFee getResitFee(Long suId) {
        return signUpInfoService.getResitFee(suId);
    }

    @Override
    public XhySignUpFee getResitFeeBySignUserId(Long signUserId) {
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        if (signUpUser == null) {
            return null;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        if (signUpInfo == null) {
            return null;
        }
        return signUpInfoService.getResitFee(signUpInfo.getId());
    }

    @Override
    public List<TkQuestionnaireQuestions> getQuestionRandom(Long examinationId, Integer shId, Integer examinationType, Long userId, boolean needTimer) {
        ZpExamination examination = getExaminationById(examinationId);
        //固定试卷：所有考生作答试卷中已固定的同一份题目
        if (isPaperSource(examination)) {
            return getPaperQuestionRandom(examination, shId, examinationType, userId, needTimer);
        }
        String questionnaireId = examinationType == 0 ? examination.getSimulationQuestionnaire() : examination.getQuestionnaireId();
        if (StringUtils.isBlank(questionnaireId)) {
            throw new ValidateException("未配置题库，请联系秘书处！");
        }
        List<ZpExaminationSetting> examinationSetting = getExaminationSetting(examinationId, examinationType);
        Integer bankMode = getBankMode(examination, examinationType);
        if (examinationSetting.isEmpty()) {
            //如果没找到题目配置，使用正式考试的题目设置
            examinationSetting = getExaminationSetting(examinationId, 1);
            AssertUtils.error(examinationSetting.isEmpty(), "考试题目未设置，请联系秘书处！");
            // 没配置模拟考试的设置时退回用正式，抽题方式也跟随正式
            bankMode = getBankMode(examination, 1);
        }
        List<Integer> questionnaireIds = Arrays.stream(questionnaireId.split(",")).filter(StringUtils::isNoneBlank).map(Integer::parseInt).collect(Collectors.toList());
        if (questionnaireIds.isEmpty()) {
            throw new ValidateException("考试题库配置错误，请联系秘书处！");
        }
        Map<Integer, Map<Integer, List<Integer>>> questionTypeMap = questionnaireService.getQuestionsByQuestionnaireIds(shId, questionnaireIds);
        //获取随机题目id
        List<Integer> randomIds = new ArrayList<>();
        if (bankMode != null && bankMode == 1) {
            // 各题库分开抽题：每条 setting 有自己的 questionnaireId，在对应题库的题池中独立抽取
            for (ZpExaminationSetting setting : examinationSetting) {
                Integer count = setting.getNum() == null ? 0 : setting.getNum();
                if (count == 0) {
                    continue;
                }
                Integer qId = setting.getQuestionnaireId();
                if (qId == null || qId == 0 || !questionnaireIds.contains(qId)) {
                    // 兼容异常数据：题库id 不合法或不在当前题库范围内时跳过
                    continue;
                }
                List<Integer> pool = new ArrayList<>(questionTypeMap.getOrDefault(setting.getQuestionType(), new HashMap<>(0)).getOrDefault(qId, Collections.emptyList()));
                if (pool.size() < count) {
                    throw new ValidateException("出题失败，" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "题目数量不足，请联系秘书处！");
                }
                // 单题库打乱后取前 count 个，保证不重复
                Collections.shuffle(pool);
                randomIds.addAll(pool.subList(0, count));
            }
        } else {
            // 不限题库统一抽题：保持原有跨题库平均抽题逻辑
            for (ZpExaminationSetting setting : examinationSetting) {
                Integer count = setting.getNum() == null ? 0 : setting.getNum();
                if (count == 0) {
                    continue;
                }
                //当前题型对应的题库题目map
                List<List<Integer>> questionIdStore = new ArrayList<>(questionTypeMap.getOrDefault(setting.getQuestionType(), new HashMap<>(0)).values());
                questionIdStore.removeIf(List::isEmpty);
                Integer questionCount = questionIdStore.stream().map(List::size).reduce(Integer::sum).orElse(0);
                if (count > questionCount) {
                    throw new ValidateException("出题失败，" + ExaminationQuestionType.getDescByQuestionType(setting.getQuestionType()) + "数量不足，请联系秘书处！");
                }
                //每个题库应该抽取题目的平均值
                int avgNum = count / questionIdStore.size();
                //获取题库中题目最小值
                int min = questionIdStore.stream().map(List::size).min(Integer::compareTo).orElse(0);
                //每轮抽取平均值和题目数量最小中的最小值
                int num = Math.min(avgNum, min);
                while (count > 0) {
                    for (List<Integer> ids : questionIdStore) {
                        //每轮抽取平均值和题目数量最小中的最小值
                        for (int i = 0; i < num; i++) {
                            //随机题目id
                            Integer id = RandomUtil.randomEle(ids);
                            randomIds.add(id);
                            //移除已抽取的题目，防止重复
                            ids.remove(id);
                            count--;
                        }
                    }
                    //每轮抽完移除空的题库
                    questionIdStore.removeIf(List::isEmpty);
                    //计算下一轮抽取平均值和题目数量最小中的最小值
                    avgNum = questionIdStore.isEmpty() ? 0 : (count / questionIdStore.size());
                    min = questionIdStore.stream().map(List::size).min(Integer::compareTo).orElse(0);
                    num = Math.min(avgNum, min);
                    //题目不能均摊到每个题库时退出循环
                    if (num == 0) {
                        break;
                    }
                }
                for (int i = 0; i < count; i++) {
                    randomIds.add(RandomUtil.randomEle(questionIdStore.get(i)));
                }
            }
        }
        List<TkQuestionnaireQuestions> questions = questionnaireService.getQuestionList(shId, randomIds, true);
        //知识竞赛无需按照题型排序
        if (examinationType != 2) {
            // 分开抽题模式下同一题型可能有多个 setting（按题库各一条），合并时取最小 sort_order 保证排序稳定
            Map<Integer, Integer> sortMap = examinationSetting.stream().collect(Collectors.toMap(ZpExaminationSetting::getQuestionType, ZpExaminationSetting::getSortOrder, (a, b) -> a == null ? b : (b == null ? a : Math.min(a, b))));
            Map<Integer, List<TkQuestionnaireQuestions>> grouped = questions.stream().peek(e -> e.setExaminationSort(ExaminationQuestionType.getSortByQuestionType(e.getQuestionType(), sortMap.get(e.getQuestionType())))).collect(Collectors.groupingBy(TkQuestionnaireQuestions::getExaminationSort));
            // 按题型排序
            questions = 
            //相同题型题目随机排序
            grouped.entrySet().stream().sorted(Map.Entry.comparingByKey()).flatMap(entry -> {
                List<TkQuestionnaireQuestions> list = entry.getValue();
                Collections.shuffle(list);
                return list.stream();
            }).collect(Collectors.toList());
        }
        //倒计时，记录参与时长--延长30s，防止前端提交的时间差
        if (needTimer) {
            redisUtil.set(Constants.RACE_TIME + userId + ":" + examinationId, 1, examination.getTimeLimit() * 60 + 30);
        }
        return questions;
    }

    /**
     * 固定试卷取题：直接返回试卷中已固定的题目（所有考生一致），不再随机抽取。
     */
    private List<TkQuestionnaireQuestions> getPaperQuestionRandom(ZpExamination examination, Integer shId, Integer examinationType, Long userId, boolean needTimer) {
        Long paperId = examinationType == 0 ? examination.getSimulationPaperId() : examination.getPaperId();
        //模拟考试未单独配置试卷时退回使用正式试卷
        if ((paperId == null || paperId == 0) && examinationType != null && examinationType == 0) {
            paperId = examination.getPaperId();
        }
        AssertUtils.error(paperId == null || paperId == 0, "未配置试卷，请联系秘书处！");
        List<TkQuestionnaireQuestions> questions = examPaperService.getPaperQuestions(shId, paperId);
        //倒计时，记录参与时长--延长30s，防止前端提交的时间差
        if (needTimer) {
            redisUtil.set(Constants.RACE_TIME + userId + ":" + examination.getId(), 1, examination.getTimeLimit() * 60 + 30);
        }
        return questions;
    }

    private XhyQuestionnaireAnswer getExamAnswers(Integer shId, Long recordId) {
        ZPExample example = new ZPExample(XhyQuestionnaireAnswer.class);
        example.or().andEqualTo("recordId", recordId).andEqualTo("shId", shId).andEqualTo("recordType", QuestionnaireTypeEnum.EXAMINATION.getType()).andEqualTo("deleted", 0);
        return questionnaireAnswerMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<RaceExaminationVo> getRaceExaminationList(Integer shId, Long raceId) {
        return examinationMapper.getRaceExaminationList(shId, raceId);
    }

    @Override
    public List<TrainingExamRegisterCountBo> getPartakeNumGroupByExamIds(Integer shId, List<Long> examIds) {
        return examinationResultMapper.getPartakeNumGroupByExamIds(shId, examIds);
    }

    @Override
    public List<TrainingExamRegisterCountBo> getPassNumGroupByExamIds(Integer shId, List<Long> examIds) {
        return examinationResultMapper.getPassNumGroupByExamIds(shId, examIds);
    }

    @Override
    public List<TkQuestionnaireQuestions> getExaminationQuestionsWithResult(Integer shId, Long examinationResultId, boolean needScore) {
        ZpExaminationResult examinationResult = getExaminationResultById(examinationResultId);
        return getExaminationQuestionsWithResult(shId, examinationResult, needScore);
    }

    @Override
    public ExaminationResultDto getExaminationAnswerDetail(Integer shId, Long examinationResultId, Long userId) {
        ZpExaminationResult result = getExaminationResultById(examinationResultId);
        AssertUtils.error(result == null || Boolean.TRUE.equals(result.getDeleted()), "未找到考试参与记录！");
        AssertUtils.error(userId == null || userId <= 0 || !Objects.equals(result.getUserId(), userId) || !Objects.equals(result.getShId(), shId), "无权查看该考试记录！");
        AssertUtils.error(!Boolean.TRUE.equals(result.getCommited()), "考试尚未交卷！");
        ZpExamination examination = getExaminationById(result.getExaminationId());
        AssertUtils.error(!getCanViewExamResult(examination), "考试成绩尚未公布！");
        AssertUtils.error(Objects.equals(examination.getDeployAnswer(), -1), "考试答案未公布！");
        ZpExamPaper paper = examPaperService.getById(result.getPaperId(), result.getShId());
        return ExaminationResultDto.builder().resultId(result.getId()).paperId(result.getPaperId()).paperTitle(paper == null ? null : paper.getTitle()).questions(getExaminationQuestionsWithResult(shId, result, true)).build();
    }

    private List<TkQuestionnaireQuestions> getExaminationQuestionsWithResult(Integer shId, ZpExaminationResult examinationResult, boolean needScore) {
        XhyQuestionnaireAnswer answer = getExamAnswers(shId, examinationResult.getId());
        List<Integer> questionIds = answer.getAnswer().stream().map(AnswerItemBo::getQuestionId).distinct().collect(Collectors.toList());
        Map<Integer, ZpExaminationSetting> examinationSettingMap = needScore ? getExaminationSettingMap(examinationResult) : Collections.emptyMap();
        List<TkQuestionnaireQuestions> questionsList = questionnaireService.getQuestionList(shId, questionIds, true);
        Map<Integer, List<AnswerItemBo>> ansMap = answer.getAnswer().stream().collect(Collectors.groupingBy(AnswerItemBo::getQuestionId));
        questionsList.forEach(e -> {
            List<AnswerItemBo> answerList = ansMap.getOrDefault(e.getId(), new ArrayList<>());
            if (e.isSelectQuestion()) {
                //选择题放选项id
                e.setSelectOption(answerList.stream().map(AnswerItemBo::getOptionId).filter(Objects::nonNull).sorted(Integer::compareTo).map(Object::toString).collect(Collectors.joining(",")));
                Map<Integer, String> otherOptionMap = answerList.stream().filter(item -> item.getOptionId() != null && item.getOtherOption() != null).collect(Collectors.toMap(AnswerItemBo::getOptionId, AnswerItemBo::getOtherOption, (first, second) -> second));
                if (e.getList() != null) {
                    e.getList().forEach(option -> option.setOtherOption(otherOptionMap.get(option.getId())));
                }
            } else {
                if (e.getQuestionType() == ExaminationQuestionType.FILL_TWO.getQuestionType() || e.getQuestionType() == ExaminationQuestionType.FILL_THREE.getQuestionType() || e.getQuestionType() == ExaminationQuestionType.FILL_FOUR.getQuestionType() || e.getQuestionType() == ExaminationQuestionType.FILL_FIVE.getQuestionType()) {
                    e.setSelectOption(answerList.stream().sorted(Comparator.comparing(AnswerItemBo::getSortOrder, Comparator.nullsLast(Integer::compareTo))).map(a -> StrUtil.nullToEmpty(a.getOtherOption())).collect(Collectors.joining("\n")));
                } else {
                    e.setSelectOption(answerList.isEmpty() ? "" : answerList.get(0).getOtherOption());
                }
            }
            if (needScore) {
                e.setFullScore(examinationSettingMap.get(e.getQuestionType()).getScore());
                e.setScore(answerList.isEmpty() || answerList.get(0).getScore() == null ? null : answerList.get(0).getScore());
            }
            e.setQuestionId(e.getId());
        });
        Map<Integer, TkQuestionnaireQuestions> questionsMap = questionsList.stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, e -> e));
        return questionIds.stream().map(questionsMap::get).collect(Collectors.toList());
    }

    @Override
    public ZpExaminationResult commit(ExaminationCommitDto commitDto) {
        if (commitDto.getUserId() == 0) {
            throw new ValidateException("请先登录系统！");
        }
        XhyUser user = userService.getById(commitDto.getUserId());
        if (user == null) {
            throw new ValidateException("未找到个人信息！");
        }
        Long signUserId = validIfNecessary(user.getShId(), commitDto.getExaminationId(), commitDto.getExaminationType(), commitDto.getUserId(), null);
        ExaminationAutoCorrectResult correctResult = autoCorrect(user.getShId(), commitDto.getList(), commitDto.getExaminationId(), commitDto.getExaminationType());
        ZpExaminationResult examinationResult = partakeExamination(commitDto, correctResult, signUserId);
        addResultAnswers(examinationResult.getId(), user.getShId(), commitDto.getList());
        userAttendWriteService.updateAttendTime(user.getShId(), commitDto.getExaminationId(), UserAttendSubjectTypeEnum.EXAM.getType(), Lists.newArrayList(user.getId()), new Date());
        addExaminationPoint(examinationResult);
        return examinationResult;
    }

    @Override
    @DataSource(DataSourceType.READ)
    public int remainExamTimes(Long signUserId, Long examinationId, Integer examType) {
        ZpExamination examination = getExaminationById(examinationId);
        AssertUtils.error(examination == null, "未找到考试信息！");
        return getRemainFormalTimes(examination, signUserId, examType);
    }

    @Override
    public ZpExamination getExaminationBySignUserId(Long signUserId) {
        XhySignUpUser signUpUser = signUpUserService.getById(signUserId);
        AssertUtils.error(signUpUser == null, "未找到报名信息！");
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(signUpUser.getSuId());
        AssertUtils.error(signUpInfo == null, "未找到报名配置信息！");
        Long examId = signUpInfo.getSubjectId();
        if (signUpInfo.getType() == 2) {
            ZpTrainingCourse trainingCourse = trainingCourseQuerySupport.getCourseById(examId, false);
            AssertUtils.error(trainingCourse == null, "未找到课程信息！");
            examId = trainingCourse.getExaminationId();
        }
        ZpExamination examination = getExaminationById(examId);
        AssertUtils.error(examination == null, "未找到考试信息！");
        //获取考试的suId
        XhySignUpInfo info = signUpInfoService.getSignUpInfoBySubjectIdAndShId(examination.getShId(), examId);
        examination.setSuId(info.getId());
        return examination;
    }

    @Override
    public void addResit(XhyExaminationResit examinationResit) {
        examinationResitMapper.insertSelective(examinationResit);
    }

    @Override
    public void updateExaminationResitEffective(Integer shId, Integer payId, boolean effective) {
        ZPExample example = new ZPExample(XhyExaminationResit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("payId", payId);
        XhyExaminationResit resit = new XhyExaminationResit();
        resit.setEffective(effective);
        resit.setUpdateTime(new Date());
        examinationResitMapper.updateByExampleSelective(resit, example);
    }

    @Override
    public Map<Integer, ZpExaminationSetting> getExaminationSetting(Long examinationId, List<Integer> questionnaireIds, Integer examinationType) {
        List<ZpExaminationSetting> examinationSettings = new ArrayList<>();
        if (examinationId != null) {
            examinationSettings = getExaminationSetting(examinationId, examinationType);
        }
        if (CollUtil.isEmpty(questionnaireIds)) {
            throw new ValidateException(456, "请先配置考试使用的题库！");
        }
        Set<Integer> allType = Arrays.stream(ExaminationQuestionType.values()).map(ExaminationQuestionType::getQuestionType).collect(Collectors.toSet());
        // 仅取"不限题库统一抽题"(questionnaireId=0)或历史无 questionnaireId 字段的数据，按题型合并
        Map<Integer, ZpExaminationSetting> settingMap = examinationSettings.stream().filter(e -> e.getQuestionnaireId() == null || e.getQuestionnaireId() == 0).collect(Collectors.toMap(ZpExaminationSetting::getQuestionType, e -> e, (a, b) -> a));
        return allType.stream().map(e -> {
            ZpExaminationSetting setting = new ZpExaminationSetting();
            int questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(questionnaireIds, e);
            setting.setQuestionType(e);
            ZpExaminationSetting exist = settingMap.getOrDefault(e, new ZpExaminationSetting());
            setting.setNum(exist.getNum() == null ? 0 : exist.getNum());
            setting.setScore(exist.getScore() == null ? 0 : exist.getScore());
            setting.setQuestionCount(questionCount);
            setting.setSortOrder(exist.getSortOrder() == null ? 0 : exist.getSortOrder());
            setting.setId(exist.getId());
            return setting;
        }).collect(Collectors.toMap(ZpExaminationSetting::getQuestionType, e -> e));
    }

    @Override
    public Map<Integer, Map<Integer, ZpExaminationSetting>> getExaminationSettingByBank(Long examinationId, List<Integer> questionnaireIds, Integer examinationType, Integer bankMode) {
        if (CollUtil.isEmpty(questionnaireIds)) {
            throw new ValidateException(456, "请先配置考试使用的题库！");
        }
        Integer mode = bankMode == null ? 0 : bankMode;
        // 已保存的 settings：按 questionnaireId 分组，便于快速查找历史值
        List<ZpExaminationSetting> examinationSettings = new ArrayList<>();
        if (examinationId != null) {
            examinationSettings = getExaminationSetting(examinationId, examinationType);
        }
        Map<Integer, Map<Integer, ZpExaminationSetting>> existMap = examinationSettings.stream().collect(Collectors.groupingBy(e -> e.getQuestionnaireId() == null ? 0 : e.getQuestionnaireId(), Collectors.toMap(ZpExaminationSetting::getQuestionType, e -> e, (a, b) -> a)));
        Set<Integer> allType = Arrays.stream(ExaminationQuestionType.values()).map(ExaminationQuestionType::getQuestionType).collect(Collectors.toSet());
        Map<Integer, Map<Integer, ZpExaminationSetting>> result = new LinkedHashMap<>();
        if (mode == 1) {
            // 分开抽题：每个题库单独一个桶，各自返回每种题型在该题库下的题目数
            for (Integer qId : questionnaireIds) {
                Map<Integer, ZpExaminationSetting> existBank = existMap.getOrDefault(qId, Collections.emptyMap());
                Map<Integer, ZpExaminationSetting> bankMap = new LinkedHashMap<>();
                for (Integer qType : allType) {
                    int questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(Collections.singletonList(qId), qType);
                    bankMap.put(qType, buildSetting(qType, qId, questionCount, existBank.get(qType)));
                }
                result.put(qId, bankMap);
            }
        } else {
            // 统一抽题：只有一个 key=0 的桶，题目数为所有题库合并
            Map<Integer, ZpExaminationSetting> existMerged = existMap.getOrDefault(0, Collections.emptyMap());
            Map<Integer, ZpExaminationSetting> bankMap = new LinkedHashMap<>();
            for (Integer qType : allType) {
                int questionCount = questionnaireService.getQuestionCountByQuestionnaireIdAndQuestionType(questionnaireIds, qType);
                bankMap.put(qType, buildSetting(qType, 0, questionCount, existMerged.get(qType)));
            }
            result.put(0, bankMap);
        }
        return result;
    }

    /**
     * 根据历史配置补全返回给前端的 setting（未设置时 num/score 填 0）。
     */
    private ZpExaminationSetting buildSetting(Integer questionType, Integer questionnaireId, int questionCount, ZpExaminationSetting exist) {
        ZpExaminationSetting setting = new ZpExaminationSetting();
        setting.setQuestionType(questionType);
        setting.setQuestionnaireId(questionnaireId);
        setting.setQuestionCount(questionCount);
        if (exist != null) {
            setting.setNum(exist.getNum() == null ? 0 : exist.getNum());
            setting.setScore(exist.getScore() == null ? 0 : exist.getScore());
            setting.setSortOrder(exist.getSortOrder() == null ? 0 : exist.getSortOrder());
            setting.setId(exist.getId());
        } else {
            setting.setNum(0);
            setting.setScore(0.0);
            setting.setSortOrder(0);
        }
        return setting;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExamination(Long examinationId) {
        ZpExamination examination = getExaminationById(examinationId);
        // 携带deleted属性删除时，进入删除（墓被标记）逻辑，判断被删考试下有没有考试结果记录，如果有，则不允许删除
        if (resultCountByExaminationId(examination.getShId(), examination.getId()) > 0) {
            throw new ValidateException("考试已存在提交记录，不允许删除!");
        }
        examinationMapper.logicDeleteById(examinationId);
        //常规考试需删除报名数据
        if (examination.getType() == 1) {
            signUpUserService.deleteBySubjectIdAndType(examination.getShId(), examination.getId());
        }
        signUpInfoService.deleteBySubjectId(examination.getId(), examination.getShId());
        //积分规则
        userPointService.clearPointRelation(examination.getId(), UserPointEnum.EXAM);
        //报名二维码
        wxCodeService.logicDeleteByTypeAndSubjectId(examination.getShId(), WxCodeTypeEnum.WX_CODE_EXAMINATION.getKey(), examination.getId());
    }

    @Override
    public ZpExamination getDetail(Long id) {
        ZpExamination examination = getExaminationById(id);
        //考试题目设置
        List<ZpExaminationSetting> formalSetting = getExaminationSetting(id, 1);
        examination.setFormalSettings(formalSetting);
        List<ZpExaminationSetting> simulationSettings = getExaminationSetting(id, 0);
        examination.setSimulationSettings(simulationSettings);
        return examination;
    }

    @Override
    public ZpExamination getDetail(Long id, Integer shId) {
        // 管理端必须按 id + sh_id 取考试，防止按 id 横向读取其它协会的考试配置。
        ZpExamination examination = examinationMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(examination == null, "考试不存在！");
        // 练习配置（是否开启、来源、题库/试卷）存在 xhy_exercise 里，必须回填，否则 console 练习 tab 开关与选择项全部丢失
        exerciseService.setExerciseInfo(examination);
        List<ZpExaminationSetting> formalSetting = getExaminationSetting(id, 1);
        examination.setFormalSettings(formalSetting);
        List<ZpExaminationSetting> simulationSettings = getExaminationSetting(id, 0);
        examination.setSimulationSettings(simulationSettings);
        return examination;
    }

    @Override
    public void updatePublishStatus(Long examinationId, Boolean publishStatus) {
        ZpExamination examination = new ZpExamination();
        examination.setId(examinationId);
        examination.setPublishStatus(publishStatus);
        examinationMapper.updateByPrimaryKeySelective(examination);
    }

    @Override
    public List<ZpExaminationResult> getExaminationResultsWithRank(Integer shId, Long examinationId, String keyword, Integer rankRule) {
        return examinationResultMapper.getExaminationResultsWithRank(shId, examinationId, keyword, rankRule);
    }

    @Override
    public ZpExaminationResult getScore(Integer shId, List<Long> examIds, Long userId) {
        return examinationResultMapper.getScore(shId, examIds, userId);
    }

    @Override
    public Map<String, Object> getDailyAnswerExaminationList(Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpExamination.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", 3);
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpExamination> examinations = examinationMapper.selectByExample(example);
        if (examinations.isEmpty()) {
            return null;
        }
        List<Long> examIds = examinations.stream().map(ZpExamination::getId).collect(Collectors.toList());
        List<TrainingExamRegisterCountBo> partakes = examinationResultMapper.getPartakeNumGroupByExamIds(shId, examIds);
        List<TrainingExamRegisterCountBo> questionNums = getQuestionNumGroupByExamIds(shId, examIds);
        Map<Long, Integer> partakeMap = partakes.stream().collect(Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getPartakeNum));
        Map<Long, Integer> questionNumMap = questionNums.stream().collect(Collectors.toMap(TrainingExamRegisterCountBo::getSubjectId, TrainingExamRegisterCountBo::getQuestionNum));
        examinations.forEach(e -> {
            e.setPartakeNum(partakeMap.getOrDefault(e.getId(), 0));
            e.setQuestionNum(questionNumMap.getOrDefault(e.getId(), 0));
        });
        List<TkActivityWxacode> wxCodes = wxCodeService.selectByTypeAndSubjectIds(shId, WxCodeTypeEnum.WX_CODE_DAILY_ANSWER.getKey(), examIds);
        Map<Long, String> codeMap = wxCodes.stream().filter(e -> e.getSubjectId() != null && StringUtils.isNotBlank(e.getRegisterCode())).collect(Collectors.toMap(TkActivityWxacode::getSubjectId, TkActivityWxacode::getRegisterCode, (a, b) -> a));
        examinations.forEach(e -> e.setSignUpCode(codeMap.get(e.getId())));
        Map<String, Object> map = new HashMap<>();
        map.put("list", examinations);
        map.put("total", ((int) PageInfo.of(examinations).getTotal()));
        return map;
    }

    @Override
    public List<DailyAnswerUserRankVo> getUserRank(Integer shId, Long examinationId) {
        return examinationResultMapper.getUserRank(shId, examinationId);
    }

    @Override
    public List<ZpExaminationResult> getExaminationResultByUserIdAndExamId(Integer shId, Long userId, Long examinationId) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("commited", 1).andEqualTo("examinationId", examinationId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return examinationResultMapper.selectByExample(example);
    }

    @Override
    public List<DailyAnswerRegionRankVo> regionRank(Integer shId, Long examinationId, Date startTime, Date endTime, boolean periodStat) {
        ZpExamination examination = getExaminationById(examinationId);
        if (examination == null || examination.getRankRegion() == null) {
            return null;
        }
        if (examination.getRankRegion() % 100 != 0) {
            throw new ValidateException("地区排名设置错误");
        }
        int end;
        boolean isProvince = false;
        if (examination.getRankRegion() % 10000 == 0) {
            end = examination.getRankRegion() + 9999;
            isProvince = true;
        } else {
            end = examination.getRankRegion() + 99;
        }
        // 起止都空：全部；仅有截止：累计至截止日（小程序）；都有：按时间段
        Date queryStart = startTime != null ? DateUtil.beginOfDay(startTime) : null;
        Date queryEnd = endTime != null ? DateUtil.endOfDay(endTime) : null;
        if (queryStart != null && queryEnd == null) {
            queryEnd = DateUtil.endOfDay(new Date());
        }
        List<DailyAnswerRegionRankVo> list = examinationResultMapper.regionRank(shId, examinationId, examination.getRankRegion(), end, isProvince, queryStart, queryEnd);
        if (list.isEmpty()) {
            return null;
        }
        boolean finalIsProvince = isProvince;
        list.forEach(e -> {
            BigDecimal totalScore = BigDecimal.valueOf(e.getPartakeNum()).multiply(BigDecimal.valueOf(examination.getFullCredit()));
            e.setPrecision(BigDecimal.valueOf(e.getScore() * 100).divide(totalScore, 1, RoundingMode.HALF_UP));
            String fullRegionName = RegionCache.getFullRegionName(e.getUserRegion().toString());
            if (fullRegionName != null) {
                e.setRegionName(fullRegionName.split(",")[finalIsProvince ? 1 : 2]);
            }
            e.setDailyNum(e.getPartakeNum());
            e.setDailyScore(e.getScore());
            e.setDailyUser(e.getAccountUser());
        });
        if (periodStat) {
            if (queryStart != null && queryEnd != null) {
                List<DailyAnswerRegionRankVo> incStats = examinationResultMapper.getIncreaseUser(shId, examinationId, queryStart, queryEnd, isProvince, examination.getRankRegion(), end);
                Map<Integer, Integer> incMap = incStats.stream().collect(Collectors.toMap(DailyAnswerRegionRankVo::getUserRegion, DailyAnswerRegionRankVo::getIncreaseUser));
                list.forEach(e -> e.setIncreaseUser(incMap.getOrDefault(e.getUserRegion(), 0)));
            } else {
                // 查全部时新增人数等同于人数
                list.forEach(e -> e.setIncreaseUser(e.getAccountUser()));
            }
        }
        return list;
    }

    @Override
    public List<DailyAnswerQuestionStatVo> questionStat(Integer shId, Long examinationId, Date startTime, Date endTime) {
        Date queryStart = startTime != null ? DateUtil.beginOfDay(startTime) : null;
        Date queryEnd = endTime != null ? DateUtil.endOfDay(endTime) : null;
        List<Long> resIds = queryExamResultIds(shId, examinationId, queryStart, queryEnd);
        if (CollUtil.isEmpty(resIds)) {
            return new ArrayList<>();
        }
        // 分块读取 + 内存聚合，避免把所有答卷的 answer 一次性全量加载进内存（大考试会 OOM）
        Map<Integer, Integer> answerTimesMap = new HashMap<>();
        Map<Integer, Integer> rightTimesMap = new HashMap<>();
        for (List<Long> batchIds : Lists.partition(resIds, CallerStackUtil.DEFAULT_BATCH_SIZE)) {
            List<XhyQuestionnaireAnswer> batch = queryAnswersByRecordIds(shId, batchIds);
            if (CollUtil.isEmpty(batch)) {
                continue;
            }
            for (XhyQuestionnaireAnswer answer : batch) {
                List<AnswerItemBo> items = answer.getAnswer();
                if (items == null || items.isEmpty()) {
                    continue;
                }
                // 行内去重：多选题同题多 option 只计一次，等价于 COUNT(DISTINCT record_id)
                Set<Integer> seen = new HashSet<>();
                for (AnswerItemBo item : items) {
                    Integer questionId = item.getQuestionId();
                    if (questionId == null || !seen.add(questionId)) {
                        continue;
                    }
                    answerTimesMap.merge(questionId, 1, Integer::sum);
                    if (item.getScore() != null && item.getScore() > 0) {
                        rightTimesMap.merge(questionId, 1, Integer::sum);
                    }
                }
            }
        }
        if (answerTimesMap.isEmpty()) {
            return new ArrayList<>();
        }
        // 批量取题目标题/题型，并按作答次数倒序、题号升序组装
        Map<Integer, TkQuestionnaireQuestions> questionMap = questionnaireService.getQuestionList(shId, new ArrayList<>(answerTimesMap.keySet()), false).stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, e -> e, (a, b) -> a));
        List<DailyAnswerQuestionStatVo> list = new ArrayList<>(answerTimesMap.size());
        for (Map.Entry<Integer, Integer> entry : answerTimesMap.entrySet()) {
            Integer questionId = entry.getKey();
            DailyAnswerQuestionStatVo vo = new DailyAnswerQuestionStatVo();
            vo.setQuestionId(questionId);
            TkQuestionnaireQuestions question = questionMap.get(questionId);
            vo.setQuestionTitle(question == null ? null : question.getQuestionTitle());
            vo.setQuestionType(question == null ? null : question.getQuestionType());
            vo.setAnswerTimes(entry.getValue());
            vo.setRightTimes(rightTimesMap.getOrDefault(questionId, 0));
            list.add(vo);
        }
        // 与 SQL ORDER BY answerTimes DESC, questionId ASC 保持一致
        list.sort(Comparator.comparing(DailyAnswerQuestionStatVo::getAnswerTimes, Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(DailyAnswerQuestionStatVo::getQuestionId, Comparator.nullsLast(Comparator.naturalOrder())));
        // 计算准确率与题型名
        list.forEach(e -> {
            int answerTimes = e.getAnswerTimes() == null ? 0 : e.getAnswerTimes();
            int rightTimes = e.getRightTimes() == null ? 0 : e.getRightTimes();
            e.setAnswerTimes(answerTimes);
            e.setRightTimes(rightTimes);
            if (e.getQuestionType() != null) {
                e.setQuestionTypeName(ExaminationQuestionType.getDescByQuestionType(e.getQuestionType()));
            }
            if (answerTimes > 0) {
                e.setPrecision(BigDecimal.valueOf(rightTimes * 100.0).divide(BigDecimal.valueOf(answerTimes), 1, RoundingMode.HALF_UP));
            } else {
                e.setPrecision(BigDecimal.ZERO);
            }
        });
        return list;
    }

    /**
     * 查询该考试下已提交的考试结果 id（只取 id 收窄范围，避免从 xhy_questionnaire_answer 全表驱动 + JSON_TABLE 全量展开）。
     */
    private List<Long> queryExamResultIds(Integer shId, Long examinationId, Date queryStart, Date queryEnd) {
        ZPExample resExample = new ZPExample(ZpExaminationResult.class);
        Example.Criteria resCriteria = resExample.and().andEqualTo("shId", shId).andEqualTo("examinationId", examinationId).andEqualTo("deleted", false).andEqualTo("commited", true);
        if (queryStart != null && queryEnd != null) {
            resCriteria.andBetween("createTime", queryStart, queryEnd);
        } else if (queryEnd != null) {
            resCriteria.andLessThan("createTime", queryEnd);
        }
        resExample.selectProperties("id");
        return examinationResultMapper.selectByExample(resExample).stream().map(ZpExaminationResult::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    /**
     * 按 record_id 集合取答卷答案（answer 已由 TypeHandler 解析成 List&lt;AnswerItemBo&gt;），供题目分块聚合。
     */
    private List<XhyQuestionnaireAnswer> queryAnswersByRecordIds(Integer shId, List<Long> recordIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return new ArrayList<>();
        }
        ZPExample ansExample = new ZPExample(XhyQuestionnaireAnswer.class);
        Example.Criteria ansCriteria = ansExample.and().andEqualTo("shId", shId).andEqualTo("recordType", 1).andEqualTo("deleted", false).andIn("recordId", recordIds);
        ansExample.selectProperties("id", "recordId", "answer");
        return questionnaireAnswerMapper.selectByExample(ansExample);
    }

    @Override
    public DailyAnswerUserDataVo dailyAnswerUserDetail(Integer shId, Long examinationId, Long userId) {
        ZpExamination examination = getExaminationById(examinationId);
        List<DailyAnswerUserRankVo> userRank = getUserRank(shId, examinationId);
        DailyAnswerUserRankVo detail = userRank.stream().filter(e -> e.getUserId().equals(userId)).findAny().orElse(null);
        DailyAnswerUserDataVo userDataVo = new DailyAnswerUserDataVo();
        if (detail != null) {
            List<ZpExaminationResult> todayExaminationResult = getUserTodayExaminationResult(shId, examinationId, userId);
            Double todayScore = todayExaminationResult.stream().map(ZpExaminationResult::getScore).reduce(Double::sum).orElse(0.0);
            userDataVo.setRank(detail.getRank());
            userDataVo.setOwnAvatar(detail.getOwnAvatar());
            userDataVo.setNickname(detail.getNickname());
            userDataVo.setTodayPartake(!todayExaminationResult.isEmpty());
            userDataVo.setTodayScore(todayScore);
            userDataVo.setTotalScore(detail.getTotalScore());
            if (detail.getUserRegion() != null) {
                userDataVo.setRegionName(RegionCache.getFullRegionName(detail.getUserRegion()));
            }
            userDataVo.setRemainTimes(examination.getFormalLimit() == -1 ? -1 : examination.getFormalLimit() - todayExaminationResult.size());
        } else {
            XhyUser user = userService.getById(userId);
            userDataVo.setOwnAvatar(user.getOwnAvatar());
            userDataVo.setNickname(user.getNickname());
            userDataVo.setTodayPartake(false);
            userDataVo.setTodayScore(0.0);
            userDataVo.setTotalScore(0.0);
            if (user.getUserRegion() != null) {
                userDataVo.setRegionName(RegionCache.getFullRegionName(user.getUserRegion()));
            }
            userDataVo.setRemainTimes(examination.getFormalLimit());
        }
        return userDataVo;
    }

    @Override
    public List<DailyAnswerUserRankVo> getUserLastAnswerTime(List<Long> userIds, Long examinationId) {
        return examinationResultMapper.getUserLastAnswerTime(examinationId, userIds);
    }

    private List<ZpExaminationResult> getUserTodayExaminationResult(Integer shId, Long examinationId, Long userId) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.and().andEqualTo("shId", shId).andEqualTo("userId", userId).andBetween("createTime", DateUtil.beginOfDay(new Date()), DateUtil.endOfDay(new Date())).andEqualTo("commited", 1).andEqualTo("examinationId", examinationId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return examinationResultMapper.selectByExample(example);
    }

    private List<TrainingExamRegisterCountBo> getQuestionNumGroupByExamIds(Integer shId, List<Long> examIds) {
        ZPExample example = new ZPExample(ZpExaminationSetting.class);
        example.and().andEqualTo("shId", shId).andIn("examinationId", examIds);
        List<ZpExaminationSetting> settings = examinationSettingMapper.selectByExample(example);
        return settings.stream().collect(Collectors.groupingBy(ZpExaminationSetting::getExaminationId)).entrySet().stream().map(e -> {
            TrainingExamRegisterCountBo bo = new TrainingExamRegisterCountBo();
            bo.setSubjectId(e.getKey());
            Integer sum = e.getValue().stream().map(ZpExaminationSetting::getNum).reduce(Integer::sum).orElse(0);
            bo.setQuestionNum(sum);
            return bo;
        }).collect(Collectors.toList());
    }

    private void addResultAnswers(Long examinationResultId, Integer shId, List<AnswerItemBo> answerItemBos) {
        XhyQuestionnaireAnswer questionnaireAnswer = new XhyQuestionnaireAnswer();
        questionnaireAnswer.setRecordId(examinationResultId);
        questionnaireAnswer.setRecordType(QuestionnaireTypeEnum.EXAMINATION.getType());
        questionnaireAnswer.setId(SequenceUtils.getLongSequence());
        questionnaireAnswer.setShId(shId);
        questionnaireAnswer.setAnswer(answerItemBos);
        questionnaireAnswer.setCreateTime(new Date());
        questionnaireAnswer.setUpdateTime(new Date());
        questionnaireAnswer.setDeleted(false);
        questionnaireAnswerMapper.insertSelective(questionnaireAnswer);
    }

    private Double autoCorrectBrief(String[] keywords, String answer, Double score) {
        int rightNum = 0;
        for (String keyword : keywords) {
            keyword = keyword.replace("\\r", "").trim();
            if (answer.contains(keyword)) {
                rightNum++;
            }
        }
        return score * rightNum * 1.0 / keywords.length;
    }

    private ExaminationAutoCorrectResult autoCorrect(Integer shId, List<AnswerItemBo> list, Long examinationId, Integer examinationType) {
        return autoCorrect(shId, list, examinationId, examinationType, null);
    }

    private ExaminationAutoCorrectResult autoCorrect(Integer shId, List<AnswerItemBo> list, Long examinationId, Integer examinationType, Long paperId) {
        // 分开抽题模式下同一题型各题库分值可能不同，构造 (题型,题库) 复合键映射，题库id=0 即统一抽题
        // 固定试卷来源时由试卷题目构造等价配置
        List<ZpExaminationSetting> settings = getScoringSettings(examinationId, examinationType, paperId);
        Map<String, ZpExaminationSetting> compositeSettingMap = settings.stream().collect(Collectors.toMap(this::buildSettingKey, e -> e, (a, b) -> a));
        Map<Integer, List<AnswerItemBo>> answerMap = list.stream().collect(Collectors.groupingBy(AnswerItemBo::getQuestionId));
        Map<Integer, TkQuestionnaireQuestions> questionsMap = questionnaireService.getQuestionList(shId, new ArrayList<>(answerMap.keySet()), true).stream().collect(Collectors.toMap(TkQuestionnaireQuestions::getId, e -> e));
        Double score = 0.0;
        boolean hasInput = false;
        for (Map.Entry<Integer, List<AnswerItemBo>> entry : answerMap.entrySet()) {
            Double questScore = 0.0;
            Integer questionId = entry.getKey();
            TkQuestionnaireQuestions questions = questionsMap.get(questionId);
            if (questions == null) {
                continue;
            }
            ZpExaminationSetting setting = findSettingForQuestion(compositeSettingMap, questions);
            if (questions.getQuestionType() == ExaminationQuestionType.BRIEF.getQuestionType()) {
                //简答题
                hasInput = true;
                if (CommonUtil.isNotBlank(questions.getKeywords())) {
                    String[] keywords = questions.getKeywords().split("\n");
                    String answer = entry.getValue().get(0).getOtherOption();
                    if (CommonUtil.isNotBlank(answer) && keywords.length > 0) {
                        Double correctScore = autoCorrectBrief(keywords, answer, setting.getScore());
                        entry.getValue().get(0).setScore(correctScore);
                        score += correctScore;
                    }
                }
            } else {
                if (questions.getQuestionType() == ExaminationQuestionType.FILL.getQuestionType() || questions.getQuestionType() == ExaminationQuestionType.FILL_TWO.getQuestionType() || questions.getQuestionType() == ExaminationQuestionType.FILL_THREE.getQuestionType() || questions.getQuestionType() == ExaminationQuestionType.FILL_FOUR.getQuestionType() || questions.getQuestionType() == ExaminationQuestionType.FILL_FIVE.getQuestionType()) {
                    String[] correctOptions = questions.getCorrectOptions().split("\n");
                    List<AnswerItemBo> answers = entry.getValue().stream().sorted(Comparator.comparing(AnswerItemBo::getSortOrder, Comparator.nullsLast(Integer::compareTo))).collect(Collectors.toList());
                    if (CommonUtil.collectionIsNotNull(answers)) {
                        for (int i = 0; i < questions.getAnswerNum(); i++) {
                            if (answers.size() > i && correctOptions.length > i && Objects.equals(answers.get(i).getOtherOption(), correctOptions[i])) {
                                score += setting.getItemScore();
                                questScore += setting.getItemScore();
                            } else {
                                hasInput = true;
                            }
                        }
                    }
                    for (AnswerItemBo answer : entry.getValue()) {
                        answer.setScore(questScore);
                    }
                } else if (questions.getQuestionType() == ExaminationQuestionType.JUDGE.getQuestionType()) {
                    //判断题
                    String option = entry.getValue().get(0).getOtherOption();
                    if (option != null && option.equals(questions.getCorrectOptions())) {
                        score += setting.getScore();
                        entry.getValue().get(0).setScore(setting.getScore());
                    } else {
                        entry.getValue().get(0).setScore(0.0);
                    }
                } else {
                    //选择题
                    String ans = entry.getValue().stream().map(AnswerItemBo::getOptionId).filter(Objects::nonNull).sorted(Integer::compareTo).map(String::valueOf).collect(Collectors.joining(","));
                    if (ans.equals(questions.getCorrectOptions())) {
                        score += setting.getScore();
                        for (AnswerItemBo answer : entry.getValue()) {
                            answer.setScore(setting.getScore());
                        }
                    } else {
                        for (AnswerItemBo answer : entry.getValue()) {
                            answer.setScore(0.0);
                        }
                    }
                }
            }
        }
        ExaminationAutoCorrectResult correctResult = new ExaminationAutoCorrectResult();
        correctResult.setScore(score);
        correctResult.setHasInput(hasInput);
        return correctResult;
    }

    private String getOptionContent(Map<Integer, String> optionMap, String options) {
        String[] optionArr = options.split(",");
        StringBuilder sb = new StringBuilder();
        for (String item : optionArr) {
            String content = optionMap.getOrDefault(Integer.valueOf(item), "");
            if (CommonUtil.isNotBlank(sb.toString())) {
                sb.append(",");
            }
            if (CommonUtil.isNotBlank(content)) {
                sb.append(content);
            }
        }
        return sb.toString();
    }

    private int getExaminationCountByUserId(Long examinationId, Long signUserId, Integer examinationType) {
        ZPExample example = new ZPExample(ZpExaminationResult.class);
        example.or().andEqualTo("examinationId", examinationId).andEqualTo("signUserId", signUserId).andEqualTo("commited", 1).andEqualTo("examinationType", examinationType).andEqualTo("deleted", 0);
        List<ZpExaminationResult> results = examinationResultMapper.selectByExample(example);
        if (CollUtil.isEmpty(results)) {
            return 0;
        }
        // 报名已过期则历史考试记录不占用次数（与培训/考试报名有效期同步）
        if (isSignUpExpired(signUpUserService.getById(signUserId))) {
            return 0;
        }
        return results.size();
    }

    /**
     * 报名人是否已过有效期（expireTime 为空表示不过期）
     */
    private boolean isSignUpExpired(XhySignUpUser signUpUser) {
        return signUpUser != null && Boolean.TRUE.equals(signUpUser.expired());
    }

    @Override
    public Map<String, Object> getMmsMyExaminationPage(Long userId, String tab, Long resultId, Integer page, Integer size) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("list", Collections.emptyList());
        map.put("total", 0);
        XhyUser user = userId == null ? null : userService.getById(userId);
        if (user == null || user.getShId() == null) {
            return map;
        }
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : Math.min(size, 100);
        String listTab = "done".equals(tab) ? "done" : "pending";
        if (resultId != null) {
            listTab = "done";
        }
        PageHelper.startPage(pageNum, pageSize);
        List<ExaminationResultVo> pageRows = examinationResultMapper.getMmsMyExaminationPage(userId, user.getShId(), listTab, resultId);
        int total = (int) PageInfo.of(pageRows).getTotal();
        if (CollUtil.isEmpty(pageRows)) {
            map.put("total", total);
            return map;
        }
        List<Long> examinationIds = pageRows.stream().map(ExaminationResultVo::getExaminationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ZpExamination> examinationMap = getExaminationByIds(examinationIds);
        fillResultPaperTitles(user.getShId(), pageRows);
        fillExpiredStatus(pageRows);
        MmsExamTimesContext timesContext = buildMmsExamTimesContext(userId, user.getShId(), pageRows);
        for (ExaminationResultVo row : pageRows) {
            ZpExamination examination = examinationMap.get(row.getExaminationId());
            if ("pending".equals(row.getListType())) {
                row.setStartSignUserId(row.getSignUserId());
                fillMmsPendingStartFlag(row, examination, timesContext);
            } else {
                row.setStartSignUserId(timesContext.activeSignUserIdByExamId.get(row.getExaminationId()));
                fillMmsDoneViewAndStart(row, examination, timesContext);
                fillMmsDonePassStatus(row);
            }
        }
        map.put("list", pageRows);
        map.put("total", total);
        return map;
    }

    private MmsExamTimesContext buildMmsExamTimesContext(Long userId, Integer shId, List<ExaminationResultVo> rows) {
        MmsExamTimesContext context = new MmsExamTimesContext();
        List<Long> examinationIds = rows.stream().map(ExaminationResultVo::getExaminationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> rowSignUserIds = rows.stream().map(ExaminationResultVo::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Long> activeSignUserIdByExamId = new HashMap<>();
        Set<Long> expiredActiveSignUserIds = new HashSet<>();
        if (CollUtil.isNotEmpty(examinationIds)) {
            List<XhySignUpInfo> examInfos = signUpInfoService.getListBySubjectIds(examinationIds, SignUpTypeEnum.EXAM.getType()).stream().filter(info -> Objects.equals(info.getShId(), shId)).collect(Collectors.toList());
            List<Long> suIds = examInfos.stream().map(XhySignUpInfo::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, Long> suIdToExamId = examInfos.stream().filter(info -> info.getId() != null && info.getSubjectId() != null).collect(Collectors.toMap(XhySignUpInfo::getId, XhySignUpInfo::getSubjectId, (a, b) -> a));
            if (CollUtil.isNotEmpty(suIds)) {
                Map<Long, XhySignUpUser> activeByExam = new HashMap<>();
                for (XhySignUpUser signUser : signUpUserService.findByUserIdAndSuIds(shId, userId, suIds)) {
                    if (signUser == null || !Objects.equals(signUser.getRegistrationStatus(), 1)) {
                        continue;
                    }
                    Long examId = suIdToExamId.get(signUser.getSuId());
                    if (examId == null) {
                        continue;
                    }
                    XhySignUpUser previous = activeByExam.get(examId);
                    if (previous == null || compareSignUpCreateTime(signUser, previous) > 0) {
                        activeByExam.put(examId, signUser);
                    }
                }
                for (Map.Entry<Long, XhySignUpUser> entry : activeByExam.entrySet()) {
                    activeSignUserIdByExamId.put(entry.getKey(), entry.getValue().getId());
                    if (isSignUpExpired(entry.getValue())) {
                        expiredActiveSignUserIds.add(entry.getValue().getId());
                    }
                }
            }
        }
        context.activeSignUserIdByExamId = activeSignUserIdByExamId;
        context.expiredActiveSignUserIds = expiredActiveSignUserIds;
        Set<Long> signUserIds = new LinkedHashSet<>(rowSignUserIds);
        signUserIds.addAll(activeSignUserIdByExamId.values());
        if (CollUtil.isEmpty(signUserIds) || CollUtil.isEmpty(examinationIds)) {
            return context;
        }
        ZPExample resultExample = new ZPExample(ZpExaminationResult.class);
        resultExample.and().andEqualTo("userId", userId).andEqualTo("shId", shId).andIn("signUserId", new ArrayList<>(signUserIds)).andIn("examinationId", examinationIds).andEqualTo("commited", 1).andEqualTo("deleted", 0);
        List<ZpExaminationResult> results = examinationResultMapper.selectByExample(resultExample);
        context.usedCountMap = results.stream().collect(Collectors.groupingBy(result -> buildMmsTimesKey(result.getExaminationId(), result.getSignUserId(), result.getExaminationType()), Collectors.summingInt(result -> 1)));
        context.latestFormalByExamAndSign = results.stream().filter(result -> Objects.equals(result.getExaminationType(), 1)).sorted(Comparator.comparing((ZpExaminationResult result) -> result.getUpdateTime() != null ? result.getUpdateTime() : result.getCreateTime(), Comparator.nullsLast(Date::compareTo)).reversed().thenComparing(ZpExaminationResult::getId, Comparator.nullsLast(Long::compareTo).reversed())).collect(Collectors.toMap(result -> buildMmsTimesKey(result.getExaminationId(), result.getSignUserId(), 1), result -> result, (first, ignore) -> first, LinkedHashMap::new));
        ZPExample resitExample = new ZPExample(XhyExaminationResit.class);
        resitExample.and().andEqualTo("shId", shId).andIn("signUserId", new ArrayList<>(signUserIds)).andEqualTo("deleted", 0).andEqualTo("effective", true);
        context.resitTimesMap = examinationResitMapper.selectByExample(resitExample).stream().collect(Collectors.groupingBy(XhyExaminationResit::getSignUserId, Collectors.summingInt(item -> item.getResitTimes() == null ? 0 : item.getResitTimes())));
        return context;
    }

    private int compareSignUpCreateTime(XhySignUpUser left, XhySignUpUser right) {
        Date leftTime = left.getCreateTime();
        Date rightTime = right.getCreateTime();
        if (leftTime == null && rightTime == null) {
            return Long.compare(left.getId() == null ? 0L : left.getId(), right.getId() == null ? 0L : right.getId());
        }
        if (leftTime == null) {
            return -1;
        }
        if (rightTime == null) {
            return 1;
        }
        int compared = leftTime.compareTo(rightTime);
        if (compared != 0) {
            return compared;
        }
        return Long.compare(left.getId() == null ? 0L : left.getId(), right.getId() == null ? 0L : right.getId());
    }

    private String buildMmsTimesKey(Long examinationId, Long signUserId, Integer examinationType) {
        return examinationId + "_" + signUserId + "_" + examinationType;
    }

    private int getMmsRemainExamTimes(ZpExamination examination, Long signUserId, Integer examinationType, MmsExamTimesContext context) {
        int usedTimes = context.usedCountMap.getOrDefault(buildMmsTimesKey(examination.getId(), signUserId, examinationType), 0);
        if (Objects.equals(examinationType, 0)) {
            return resolveRemainExamTimes(examination.getSimulationLimit(), usedTimes, 0);
        }
        int resitTimes = context.resitTimesMap.getOrDefault(signUserId, 0);
        return resolveRemainExamTimes(examination.getFormalLimit(), usedTimes, resitTimes);
    }

    private void fillMmsPendingStartFlag(ExaminationResultVo vo, ZpExamination examination, MmsExamTimesContext timesContext) {
        if (examination == null || !Objects.equals(examination.getType(), 1) || Boolean.TRUE.equals(vo.getExpired()) || !Boolean.TRUE.equals(examination.getPublishStatus())) {
            vo.setCanStart(false);
            return;
        }
        boolean mockEnabled = isExamSwitchEnabled(examination.getBitSwitch(), 1);
        boolean formalEnabled = isExamSwitchEnabled(examination.getBitSwitch(), 2);
        int remainMock = mockEnabled ? getMmsRemainExamTimes(examination, vo.getSignUserId(), 0, timesContext) : 0;
        int remainFormal = formalEnabled ? getMmsRemainExamTimes(examination, vo.getSignUserId(), 1, timesContext) : 0;
        boolean canMock = mockEnabled && remainMock > 0;
        boolean canFormal = formalEnabled && remainFormal > 0 && isFormalExamInTimeWindow(examination);
        vo.setCanStart(canMock || canFormal);
    }

    private void fillMmsDoneViewAndStart(ExaminationResultVo result, ZpExamination examination, MmsExamTimesContext timesContext) {
        if (examination == null || examination.getId() == null) {
            result.setCanViewResult(false);
            result.setCanStart(false);
            result.setScore(null);
            return;
        }
        boolean canView = getCanViewExamResult(examination);
        result.setCanViewResult(canView);
        boolean needCorrect = Boolean.TRUE.equals(result.getNeedCorrect());
        if (!canView || needCorrect) {
            result.setScore(null);
        }
        Long startSignUserId = result.getStartSignUserId();
        ZpExaminationResult latestFormal = startSignUserId == null ? null : timesContext.latestFormalByExamAndSign.get(buildMmsTimesKey(examination.getId(), startSignUserId, 1));
        boolean currentNeedCorrect = latestFormal != null && Boolean.TRUE.equals(latestFormal.getNeedCorrect());
        if (needCorrect || currentNeedCorrect) {
            result.setCanStart(false);
            return;
        }
        boolean currentPassed = latestFormal != null && Boolean.TRUE.equals(latestFormal.getPass());
        boolean mockEnabled = isExamSwitchEnabled(examination.getBitSwitch(), 1);
        boolean formalEnabled = isExamSwitchEnabled(examination.getBitSwitch(), 2);
        int remainMock = startSignUserId == null ? 0 : getMmsRemainExamTimes(examination, startSignUserId, 0, timesContext);
        int remainFormal = startSignUserId == null ? 0 : getMmsRemainExamTimes(examination, startSignUserId, 1, timesContext);
        boolean canMock = mockEnabled && remainMock > 0;
        boolean canFormal = formalEnabled && !currentPassed && remainFormal > 0 && isFormalExamInTimeWindow(examination);
        boolean currentExpired = startSignUserId != null && timesContext.expiredActiveSignUserIds.contains(startSignUserId);
        result.setCanStart(Objects.equals(examination.getType(), 1) && Boolean.TRUE.equals(examination.getPublishStatus()) && !currentExpired && startSignUserId != null && (canMock || canFormal));
    }

    private void fillMmsDonePassStatus(ExaminationResultVo result) {
        if (Boolean.TRUE.equals(result.getNeedCorrect())) {
            result.setPassStatus("pendingCorrect");
            result.setCanViewResult(false);
            result.setCanStart(false);
            return;
        }
        if (!Boolean.TRUE.equals(result.getCanViewResult())) {
            result.setPassStatus("pendingPublish");
            result.setPass(null);
            result.setCanStart(false);
            return;
        }
        result.setPassStatus(Boolean.TRUE.equals(result.getPass()) ? "passed" : "failed");
    }

    private boolean isExamSwitchEnabled(Integer bitSwitch, int bit) {
        if (bitSwitch == null) {
            return true;
        }
        return (bitSwitch & bit) != 0;
    }

    private boolean isFormalExamInTimeWindow(ZpExamination examination) {
        Date now = new Date();
        return (examination.getStartTime() == null || !now.before(examination.getStartTime())) && (examination.getEndTime() == null || !now.after(examination.getEndTime()));
    }

    private boolean getCanViewExamResult(ZpExamination examination) {
        Integer deployType = examination.getDeployType();
        if (deployType == null || deployType == 0) {
            return true;
        }
        if (deployType == -1) {
            return false;
        }
        if (deployType == 1) {
            if (examination.getEndTime() == null) {
                return true;
            }
            return new Date().after(examination.getEndTime());
        }
        return true;
    }

    /**
     * 回填考试结果是否过期：与报名人 expireTime 同步。
     * 培训关联考试对应课程报名；独立考试一般无有效期（expireTime 为空视为不过期）。
     * 先按 signUserId 去重批量查询，再回填，避免按行查库。
     */
    private void fillExpiredStatus(List<ExaminationResultVo> resultVoList) {
        if (CollUtil.isEmpty(resultVoList)) {
            return;
        }
        List<Long> signUserIds = resultVoList.stream().map(ExaminationResultVo::getSignUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhySignUpUser> signUpUserMap = CollUtil.isEmpty(signUserIds) ? Collections.emptyMap() : signUpUserService.getByIds(signUserIds).stream().collect(Collectors.toMap(XhySignUpUser::getId, e -> e, (a, b) -> a));
        for (ExaminationResultVo resultVo : resultVoList) {
            resultVo.setExpired(isSignUpExpired(signUpUserMap.get(resultVo.getSignUserId())));
        }
    }

    private ZpExaminationResult assembleResult(ZpExamination examination, ExaminationAutoCorrectResult correctResult, ExaminationCommitDto commitDto) {
        ZpExaminationResult examinationResult = new ZpExaminationResult();
        examinationResult.setCreateTime(new Date());
        examinationResult.setUpdateTime(new Date());
        examinationResult.setUserId(commitDto.getUserId());
        examinationResult.setShId(examination.getShId());
        examinationResult.setExaminationId(commitDto.getExaminationId());
        examinationResult.setScore(correctResult.getScore());
        examinationResult.setPass(correctResult.getScore() >= examination.getPassCredit());
        examinationResult.setId(SequenceUtils.getLongSequence());
        examinationResult.setNeedCorrect(correctResult.getScore() < examination.getPassCredit() && correctResult.isHasInput());
        examinationResult.setExaminationType(commitDto.getExaminationType());
        return examinationResult;
    }

    @Override
    public Map<String, String> getTitleMapByIds(List<? extends Number> ids, Integer shId) {
        ZPExample example = new ZPExample(ZpExamination.class);
        example.or().andIn("id", ids);
        example.selectProperties("id", "title");
        return examinationMapper.selectByExample(example).stream().collect(Collectors.toMap(e -> e.getId().toString(), ZpExamination::getTitle));
    }

    /**
     * 根据题目查找对应的考试题型配置：优先匹配 (题型,题库)，未命中时退回到 (题型,0) 的统一配置。
     */
    private ZpExaminationSetting findSettingForQuestion(Map<String, ZpExaminationSetting> compositeSettingMap, TkQuestionnaireQuestions questions) {
        if (questions == null) {
            return null;
        }
        Integer qType = questions.getQuestionType();
        Integer qId = questions.getQuestionnaireId() == null ? 0 : questions.getQuestionnaireId();
        ZpExaminationSetting setting = compositeSettingMap.get(qType + ":" + qId);
        if (setting == null) {
            setting = compositeSettingMap.get(qType + ":0");
        }
        return setting;
    }

    private String buildSettingKey(ZpExaminationSetting setting) {
        Integer qId = setting.getQuestionnaireId() == null ? 0 : setting.getQuestionnaireId();
        return setting.getQuestionType() + ":" + qId;
    }


    /**
     * MMS 考试上下文：后续校验统一使用服务端解析出的用户、考试、报名和课程。
     */
    private static final class MmsExamAccess {
        private final XhyUser user;
        private final ZpExamination examination;
        private final XhySignUpInfo signUpInfo;
        private final XhySignUpUser signUser;
        private final ZpTrainingCourse course;

        private MmsExamAccess(XhyUser user, ZpExamination examination, XhySignUpInfo signUpInfo, XhySignUpUser signUser, ZpTrainingCourse course) {
            this.user = user;
            this.examination = examination;
            this.signUpInfo = signUpInfo;
            this.signUser = signUser;
            this.course = course;
        }

        private XhyUser getUser() {
            return user;
        }

        private ZpExamination getExamination() {
            return examination;
        }

        private XhySignUpInfo getSignUpInfo() {
            return signUpInfo;
        }

        private XhySignUpUser getSignUser() {
            return signUser;
        }

        private ZpTrainingCourse getCourse() {
            return course;
        }
    }


    /**
     * 当前分页结果所需的考试次数批量统计，避免逐行查询报名和答卷。
     */
    private static final class MmsExamTimesContext {
        private Map<String, Integer> usedCountMap = Collections.emptyMap();
        private Map<Long, Integer> resitTimesMap = Collections.emptyMap();
        private Map<Long, Long> activeSignUserIdByExamId = Collections.emptyMap();
        private Set<Long> expiredActiveSignUserIds = Collections.emptySet();
        private Map<String, ZpExaminationResult> latestFormalByExamAndSign = Collections.emptyMap();
    }

    @Override
    public List<Integer> getSupportedOrderTypes() {
        return Arrays.asList(OrderTypeEnum.EXAMINATION_FEE.getOrderType(), OrderTypeEnum.EXAMINATION_RESIT.getOrderType());
    }
}
