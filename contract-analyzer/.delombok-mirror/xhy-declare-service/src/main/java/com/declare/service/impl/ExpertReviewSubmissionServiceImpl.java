package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyExpertReviewSubmissionDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.bo.XhyExpertReviewSubmissionBo;
import com.declare.entity.bo.XhyProjectDeclarationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.BatchExpertSubmitResult;
import com.declare.entity.dto.ExpertSubmitDto;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.service.ExpertReviewRoundService;
import com.declare.service.ExpertReviewSubmissionService;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.shy.common.bo.*;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.FormClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.UserClient;
import com.shy.common.dto.ExpertReviewSubmitRequest;
import com.shy.common.dto.ExpertReviewSubmitResult;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.enums.ExpertReviewRoundStatus;
import com.shy.common.enums.ExpertReviewSubmitStatus;
import com.shy.common.exception.BizException;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.EmptyItemCorrectFormulaUtil;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.ExpertReviewSubmissionVo;
import com.shy.common.vo.FormAnswerVo;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ExpertReviewSubmissionServiceImpl implements ExpertReviewSubmissionService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertReviewSubmissionServiceImpl.class);
    @Resource
    private XhyExpertReviewSubmissionDao submissionDao;
    @Resource
    private XhyProjectDeclareRecordDao recordDao;
    @Resource
    private XhyProjectDeclarationDao declarationDao;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;
    @Autowired
    private FormClient formClient;
    @Autowired
    private UserClient userClient;
    @Autowired
    private ProcessClient processClient;
    @Autowired
    private ChamberClient chamberClient;
    @Autowired
    private ProjectExpertScoreCategoryService projectExpertScoreCategoryService;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Resource
    private RedisUtil redisUtil;
    /**
     * 专家评审提交锁前缀：同一专家同一轮次串行，防止单条与批量并发插出两条 submission
     */
    private static final String EXPERT_REVIEW_SUBMIT_LOCK = "EXPERT_REVIEW_SUBMIT:";
    /**
     * 等锁时长（秒）：等不到说明同一条正在被另一请求提交，直接提示
     */
    private static final long EXPERT_REVIEW_SUBMIT_LOCK_WAIT_SECONDS = 3L;

    @Override
    public ExpertReviewSubmissionVo getById(Integer shId, Long submissionId) {
        if (shId == null || submissionId == null) {
            throw new BizException("shId/submissionId 不能为空");
        }
        XhyExpertReviewSubmission submission = submissionDao.findById(submissionId);
        if (submission == null || Boolean.TRUE.equals(submission.getDeleted())) {
            throw new BizException("评审提交不存在");
        }
        if (!submission.getShId().equals(shId)) {
            throw new BizException("评审提交不属于当前商会");
        }
        return toVo(submission);
    }

    @Override
    public boolean hasSubmitted(Integer shId, Long processId, Long nodeId, Long expertUserId) {
        if (shId == null || processId == null || nodeId == null || expertUserId == null) {
            return false;
        }
        XhyExpertReviewRound round = expertReviewRoundService.getExpertReviewRoundByProcessIdAndNodeId(shId, processId, nodeId);
        if (round == null) {
            return false;
        }
        XhyExpertReviewSubmission submission = findSubmission(round.getId(), expertUserId);
        return submission != null && submission.getSubmitStatus() == ExpertReviewSubmitStatus.SUBMITTED;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollback(Integer shId, Long submissionId) {
        XhyExpertReviewSubmission submission = submissionDao.findById(submissionId);
        if (submission == null || Boolean.TRUE.equals(submission.getDeleted())) {
            throw new BizException("评审提交不存在");
        }
        if (!submission.getShId().equals(shId)) {
            throw new BizException("评审提交不属于当前商会");
        }
        XhyExpertReviewSubmission update = new XhyExpertReviewSubmission();
        update.setId(submissionId);
        update.setSubmitStatus(ExpertReviewSubmitStatus.CANCELLED);
        update.setUpdateTime(new Date());
        submissionDao.updateById(update);
        XhyExpertReviewRound round = expertReviewRoundService.getById(shId, submission.getRoundId());
        if (round != null && ProcessNodeTypeEnum.isExpertNode(round.getNodeType())) {
            expertReviewRoundService.recalcSummaryScore(shId, round.getId());
        }
        projectExpertScoreCategoryService.removeByLogId(shId, submissionId);
    }

    @Override
    public List<XhyExpertReviewSubmissionBo> getByRoundIds(Integer shId, List<Long> roundIds) {
        if (CollUtil.isEmpty(roundIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getShId, shId).ge(XhyExpertReviewSubmission::getSubmitStatus, 1).in(XhyExpertReviewSubmission::getRoundId, roundIds);
        return submissionDao.selectList(wrapper);
    }

    @Override
    public List<XhyExpertReviewSubmissionBo> getUserSubmissionByRoundIds(Integer shId, List<Long> roundIds, Long userId) {
        if (CollUtil.isEmpty(roundIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getShId, shId).eq(XhyExpertReviewSubmission::getExpertUserId, userId).ge(XhyExpertReviewSubmission::getSubmitStatus, 1).in(XhyExpertReviewSubmission::getRoundId, roundIds);
        return submissionDao.selectList(wrapper);
    }

    @Override
    public XhyExpertReviewSubmissionBo getUserSubmissionByRoundId(Integer shId, Long roundId, Long userId) {
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getShId, shId).eq(XhyExpertReviewSubmission::getExpertUserId, userId).eq(XhyExpertReviewSubmission::getRoundId, roundId);
        return submissionDao.selectLimitOne(wrapper);
    }

    @Override
    public Map<String, Object> getScoreAnswerList(Integer shId, Long roundId, Integer page, Integer size) {
        XhyPage<XhyExpertReviewSubmissionBo> xhyPage = submissionDao.getByRoundIdWithPage(shId, roundId, page, size);
        if (xhyPage.getRecords().isEmpty()) {
            return null;
        }
        XhyExpertReviewRound reviewRound = expertReviewRoundService.getById(shId, roundId);
        List<Long> recordIds = xhyPage.getRecords().stream().map(XhyExpertReviewSubmissionBo::getId).collect(Collectors.toList());
        List<Long> userIds = xhyPage.getRecords().stream().map(XhyExpertReviewSubmissionBo::getExpertUserId).collect(Collectors.toList());
        Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
        Map<Long, Map<Long, List<FormAnswerItem>>> ansMap = formClient.getFieldAnswers(shId, reviewRound.getFormId(), recordIds);
        // 字段定义只查一次：评分结果里的答案展示需要按字段类型把日期「至今」约定值转成展示文案
        Map<Long, FormFieldBo> fieldMap = formClient.getFields(shId, reviewRound.getFormId(), false).stream().collect(Collectors.toMap(FormFieldBo::getId, e -> e, (a, b) -> a));
        List<FormAnswerVo> answerVoList = xhyPage.getRecords().stream().map(e -> {
            FormAnswerVo formAnswerVo = new FormAnswerVo();
            formAnswerVo.setScore(e.getRawScore());
            formAnswerVo.setFinalScore(e.getFinalScore());
            formAnswerVo.setRecordId(e.getId());
            Map<Long, String> ansShow = ansMap.getOrDefault(e.getId(), new HashMap<>()).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, a -> {
                String answer = FormAnswerUtils.getLineSeparatorAnswer(a.getValue());
                FormFieldBo field = fieldMap.get(a.getKey());
                return field == null ? answer : FormDateUtils.displayAnswer(answer, field.getParamType(), field.getFormParamLimit());
            }));
            formAnswerVo.setAnswerShow(ansShow);
            UserBo userBo = userBoMap.getOrDefault(e.getExpertUserId(), new UserBo());
            formAnswerVo.setUsername(userBo.getUsername());
            formAnswerVo.setCompanyName(userBo.getCompanyName());
            formAnswerVo.setCompanyJob(userBo.getCompanyJob());
            return formAnswerVo;
        }).collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>();
        map.put("total", xhyPage.getTotal());
        map.put("list", answerVoList);
        return map;
    }

    @Override
    public ExpertReviewSubmitResult submitExpertReview(ExpertSubmitDto dto) {
        if (dto == null || dto.getShId() == null || dto.getRoundId() == null || dto.getUserId() == null) {
            throw new ValidateException("提交参数不完整");
        }
        // 单条提交和批量提交是两个入口，同一专家同一轮次只能有一个在跑，否则会并发插出两条 submission
        RLock submitLock = redisUtil.getLock(EXPERT_REVIEW_SUBMIT_LOCK + dto.getShId() + ":" + dto.getRoundId() + ":" + dto.getUserId());
        boolean locked = false;
        try {
            locked = submitLock.tryLock(EXPERT_REVIEW_SUBMIT_LOCK_WAIT_SECONDS, TimeUnit.SECONDS);
            if (!locked) {
                throw new BizException("该记录正在提交，请稍后重试！");
            }
            return doSubmitExpertReview(dto);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("提交被中断，请稍后重试！");
        } finally {
            if (locked) {
                submitLock.unlock();
            }
        }
    }

    /**
     * 提交主体。调用方必须已持有「专家 + 轮次」的提交锁。
     */
    private ExpertReviewSubmitResult doSubmitExpertReview(ExpertSubmitDto dto) {
        Integer shId = dto.getShId();
        XhyProjectDeclareRecordBo recordBo = recordDao.findById(dto.getRecordId());
        if (recordBo == null) {
            throw new ValidateException("申报记录不存在");
        }
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(recordBo.getDeclarationId());
        XhyExpertReviewRound round = expertReviewRoundService.getById(shId, dto.getRoundId());
        if (round == null) {
            throw new ValidateException("评审轮次不存在");
        }
        if (round.getStatus() == ExpertReviewRoundStatus.CLOSED) {
            throw new BizException("评审轮次已结束");
        }
        if (round.getStatus() == ExpertReviewRoundStatus.CANCELLED) {
            throw new BizException("评审轮次已取消");
        }
        if (round.getStatus() != ExpertReviewRoundStatus.OPEN) {
            throw new BizException("评审轮次未开始");
        }
        List<ProcessGroupUserDto> groupUsers = processClient.getGroupUsersByGroupId(round.getShId(), round.getGroupId());
        ProcessGroupUserDto self = groupUsers.stream().filter(e -> Objects.equals(dto.getUserId(), e.getUserId())).findAny().orElse(null);
        if (self == null) {
            throw new BizException("无提交权限！");
        }
        // 已有 submission 则更新，无则新建
        XhyExpertReviewSubmissionBo existing = getUserSubmissionByRoundId(shId, dto.getRoundId(), dto.getUserId());
        boolean isNew = existing == null;
        if (existing == null) {
            existing = new XhyExpertReviewSubmissionBo();
            existing.setId(SequenceUtils.getLongSequence());
            existing.setShId(shId);
            existing.setRoundId(dto.getRoundId());
            existing.setExpertUserId(dto.getUserId());
            existing.setIsChecker(Boolean.TRUE.equals(dto.getIsChecker()));
        } else {
            AssertUtils.error(existing.getSubmitStatus() == 1 && !declarationBo.getCommentEditable(), "您已有提交记录，如需修改请联系秘书处");
        }
        existing.setSubmittedAt(new Date());
        existing.setSubmitStatus(1);
        List<FormPageBo> pages = normalizePageAnswers(dto.getPageAnswers());
        ExpertReviewSubmitResult result = new ExpertReviewSubmitResult();
        result.setRoundId(round.getId());
        result.setSubmissionId(existing.getId());
        XhyExpertReviewSubmissionBo finalExisting = existing;
        //使用声明事务，防止流程回调导致锁竞争
        transactionTemplate.execute(tx -> {
            //计算打分
            if (CollUtil.isNotEmpty(pages)) {
                // 检查空项分值字段（在保存前检测，用于前端提示）
                List<String> emptyScoreFields = EmptyItemCorrectFormulaUtil.getEmptyScoreFieldLabels(pages);
                FormResult formResult = formClient.saveAnswers(pages, finalExisting.getId(), round.getFormId(), dto.getUserId());
                BigDecimal rawScore = BigDecimal.valueOf(formResult.getScore());
                BigDecimal correctedEmptyItemScore = projectExpertScoreCategoryService.upsertCategoryScore(formResult.getPageAnswers(), recordBo.getId(), finalExisting.getId(), dto.getRoundId());
                if (correctedEmptyItemScore == null) {
                    correctedEmptyItemScore = rawScore;
                }
                finalExisting.setRemark(formResult.getRemark());
                finalExisting.setAuditResultType(formResult.getAuditResultType());
                finalExisting.setSignUrl(formResult.getSignUrl());
                finalExisting.setRawScore(rawScore);
                finalExisting.setCorrectedScore(correctedEmptyItemScore);
                result.setEmptyScoreFields(emptyScoreFields);
            } else {
                finalExisting.setRemark(dto.getRemark());
                finalExisting.setRawScore(BigDecimal.ZERO);
                finalExisting.setCorrectedScore(BigDecimal.ZERO);
            }
            //会审节点计算最终得分，加上上一轮专家评审的分数
            if (Objects.equals(ProcessNodeTypeEnum.EXPERT_SIGN.getCode(), round.getNodeType())) {
                XhyExpertReviewRoundBo lastCommentRound = expertReviewRoundService.getLastCommentRound(round.getShId(), round.getNodeId(), round.getRecordId(), declarationBo.getProcessTemplateId());
                BigDecimal lastCommentScore = lastCommentRound == null ? BigDecimal.ZERO : lastCommentRound.getSummaryScore();
                finalExisting.setFinalScore(finalExisting.getCorrectedScore().add(lastCommentScore));
            }
            if (isNew) {
                submissionDao.save(finalExisting);
            } else {
                submissionDao.updateById(finalExisting);
            }
            return null;
        });
        // 汇总分放在提交事务提交之后算：聚合语句读到的是最新已提交数据，并发提交不会互相覆盖
        try {
            result.setSummaryScore(expertReviewRoundService.recalcSummaryScore(shId, round.getId()));
        } catch (RuntimeException e) {
            // 提交已落库，重算失败不回退业务（回退会让用户看到失败但评审已提交），后续提交/关闭轮次会重算
            log.error("提交专家评审后重算汇总分失败, roundId={}", round.getId(), e);
        }
        if (Objects.equals(round.getNodeType(), ProcessNodeTypeEnum.EXPERT_AUDIT.getCode())) {
            ProcessAuditDto auditDto = ProcessAuditDto.builder().processId(round.getProcessId()).shId(shId).userId(existing.getExpertUserId()).auditStatus(dto.getAuditStatus()).auditRemark(dto.getRemark()).build();
            processClient.audit(auditDto);
        }
        removeDraftCache(shId, dto.getRecordId(), round.getFormId(), dto.getUserId());
        return result;
    }

    /**
     * 草稿键与前端一致：declaration_申报记录_评审表单_专家。删失败不影响已提交的结果。
     */
    private void removeDraftCache(Integer shId, Long recordId, Long formId, Long userId) {
        if (shId == null || recordId == null || formId == null || userId == null) {
            return;
        }
        String key = "declaration_" + recordId + "_" + formId + "_" + userId;
        try {
            chamberClient.removeCache(shId, key);
        } catch (RuntimeException e) {
            log.warn("删除评审草稿缓存失败, key={}", key, e);
        }
    }

    @Override
    public BatchExpertSubmitResult batchSubmitExpertReview(List<ExpertSubmitDto> items) {
        if (CollUtil.isEmpty(items)) {
            throw new ValidateException("请选择要提交的记录");
        }
        BatchExpertSubmitResult result = new BatchExpertSubmitResult();
        int success = 0;
        for (ExpertSubmitDto item : items) {
            try {
                submitExpertReview(item);
                success++;
            } catch (RuntimeException e) {
                log.warn("批量提交专家评审失败, roundId={}", item == null ? null : item.getRoundId(), e);
                result.setSuccessCount(success);
                result.setFailMessage(e.getMessage());
                return result;
            }
        }
        result.setSuccessCount(success);
        return result;
    }

    /**
     * 过滤前端传入的 null 页（无表单时可能为 [null]）
     */
    private List<FormPageBo> normalizePageAnswers(List<FormPageBo> pageAnswers) {
        if (CollUtil.isEmpty(pageAnswers)) {
            return Collections.emptyList();
        }
        return pageAnswers.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private XhyExpertReviewSubmission findSubmission(Long roundId, Long expertUserId) {
        LambdaQueryWrapper<XhyExpertReviewSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewSubmission::getRoundId, roundId).eq(XhyExpertReviewSubmission::getExpertUserId, expertUserId).eq(XhyExpertReviewSubmission::getDeleted, false);
        return submissionDao.selectLimitOne(wrapper);
    }

    private void insertSubmission(Long submissionId, XhyExpertReviewRound round, ExpertReviewSubmitRequest request, Date now) {
        XhyExpertReviewSubmission submission = XhyExpertReviewSubmissionBo.formRequest(submissionId, request, now);
        submission.setRoundId(round.getId());
        submissionDao.save(submission);
    }

    private void updateSubmission(Long submissionId, ExpertReviewSubmitRequest request, Date now) {
        XhyExpertReviewSubmission update = XhyExpertReviewSubmissionBo.formRequest(submissionId, request, now);
        submissionDao.updateById(update);
    }

    private ExpertReviewSubmissionVo toVo(XhyExpertReviewSubmission submission) {
        ExpertReviewSubmissionVo vo = new ExpertReviewSubmissionVo();
        BeanUtils.copyProperties(submission, vo);
        return vo;
    }
}
