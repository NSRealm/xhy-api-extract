package com.shy.db.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.HtmlUtils;
import com.shy.db.bo.CommitteeActivityCreateBo;
import com.shy.db.bo.StageTaskDraftBo;
import com.shy.db.client.AiActivityDraftClient;
import com.shy.db.constant.CommitteeActivityFieldMapping;
import com.shy.db.dao.TkChamberBranchMapper;
import com.shy.db.dao.XhyCommitteeActivityMapper;
import com.shy.db.dto.CommitteeActivityApplyFormDto;
import com.shy.db.dto.CommitteeActivityDraftDto;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyCommitteeActivity;
import com.shy.db.entity.XhyCommitteeActivityTopic;
import com.shy.db.enums.ActivityTypeEnum;
import com.shy.db.enums.StageBizTypeEnum;
import com.shy.db.enums.StageTaskStatusEnum;
import com.shy.db.service.ActivitySettingTemplateService;
import com.shy.db.service.ActivityService;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.CommitteeActivityService;
import com.shy.db.service.CommitteeActivityTopicService;
import com.shy.db.service.FormService;
import com.shy.db.service.StageInstanceService;
import com.shy.db.service.StagePermissionChecker;
import com.shy.db.service.StageTemplateService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivitySettingTemplateVo;
import com.shy.db.vo.CommitteeActivityAddVo;
import com.shy.db.vo.CommitteeActivityDetailVo;
import com.shy.db.vo.CommitteeActivityDraftVo;
import com.shy.db.vo.CommitteeActivityPageVo;
import com.shy.db.vo.CommitteeActivityTopicTemplateVo;
import com.shy.db.vo.CommitteeActivityVo;
import com.shy.db.vo.CommitteeApplyFormVo;
import com.shy.db.vo.StageCountPageVo;
import com.shy.db.vo.StageInstanceDetailVo;
import com.shy.db.vo.StageTaskDraftVo;
import com.shy.db.vo.StageTaskSubmitVo;
import com.shy.db.vo.StageTaskVo;
import com.shy.db.vo.StageTemplateListVo;
import com.shy.db.vo.StageTemplateVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 专委会活动业务层实现（通用阶段任务引擎的第一个接入方）。
 * <p>
 * 核心口径（见设计说明书 §1 业务口径 / §4 实现要点 / §5 数据迁移）：
 * ① 主题是台账的上层分组：一个主题 = 一套阶段配置 + 一张申请表单（表单由"第一阶段第一张任务"派生），
 * 主题 id 同时作为通用引擎的「配置归属」（{@code xhy_stage.config_owner_id}），通用侧不认识任何业务表；
 * ② 发起活动只填该主题的申请表单：答案按 fieldProperty 回填业务列 + 按**该主题的配置归属**建阶段流实例
 * + 落首条提交记录，全部同一事务；
 * ③ 数据范围不信任前端传参：总会看全部、分支机构强制按自身身份的 adminBranch 过滤；
 * ④ **只有「发起」校验主题上下线**；台账详情/阶段提交/申请记录查询不看主题状态，
 * 这样主题下线后在途申请仍可从「我的申请」继续走；
 * ⑤ 删除 = 软删业务主体 + 同事务软删阶段流实例（子表不级联删，通用引擎侧有取舍说明）；
 * ⑥ 台账列表的 branchName 由本层批量回填（分支机构表属 member 域，走其 Mapper 批量查「id + 名称」两列）。
 * <p>
 * 事务边界：写事务只含本地库写（业务表 + 通用引擎 7 张表）；**AI 草稿调用在事务外**（独立接口），
 * 创建活动只用事务包住本地写，事务内不调 HTTP。
 */
@Service
public class CommitteeActivityServiceImpl implements CommitteeActivityService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CommitteeActivityServiceImpl.class);
    /**
     * 业务类型：1 专委会活动（通用枚举 StageBizTypeEnum）
     */
    private static final Integer BIZ_TYPE = StageBizTypeEnum.COMMITTEE_ACTIVITY.getKey();
    /**
     * 总会身份：adminBranch == 0
     */
    private static final int HQ_BRANCH_ID = 0;
    /**
     * 申请说明为空时的默认提交说明（通用侧要求提交说明必填）
     */
    private static final String DEFAULT_APPLY_REMARK = "发起活动，提交活动申请表";
    /**
     * 草稿还没填活动名称时写入台账（title 列非空）
     */
    private static final String UNNAMED_ACTIVITY_TITLE = "未命名活动";
    /**
     * 智能创建活动时的活动类别兜底：表单里活动类型字段可被删除，草稿缺省按"现场活动"
     */
    private static final int DEFAULT_ACTIVITY_TYPE = 1;
    /**
     * 活动人数上限（与 console 新增活动页口径一致：1~30000）
     */
    private static final int MAX_REGISTRATION_NUM = 30000;
    /**
     * 申请阶段表单里**不得外发给模型**的身份字段（按字段 property 精确匹配）。
     * 口径：附件/图片/签名不出内网；个人手机号/身份证/邮箱同理。生成活动草稿只需要活动内容，不需要身份信息。
     */
    private static final Set<String> SENSITIVE_FIELD_PROPERTIES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(StaticFieldPool.MOBILE.getFieldProperty(), StaticFieldPool.TELEPHONE.getFieldProperty(), StaticFieldPool.EMAIL.getFieldProperty(), StaticFieldPool.ID_CARD.getFieldProperty(), StaticFieldPool.CORP_MOBILE.getFieldProperty(), StaticFieldPool.CORP_ID_CARD.getFieldProperty(), StaticFieldPool.COMPANY_PHONE.getFieldProperty())));
    /**
     * 自定义字段没有 fieldProperty 时，按字段名关键字兜底过滤（宁可少发，不可发身份信息）
     */
    private static final String[] SENSITIVE_FIELD_NAME_WORDS = {"手机号", "联系电话", "电话", "身份证", "证件号", "邮箱"};
    @Resource
    private XhyCommitteeActivityMapper committeeActivityMapper;
    @Resource
    private CommitteeActivityTopicService topicService;
    @Resource
    private StageTemplateService stageTemplateService;
    @Resource
    private StageInstanceService stageInstanceService;
    @Resource
    private FormService formService;
    @Resource
    private StagePermissionChecker permissionChecker;
    /**
     * 分支机构表（zp_chamber_branch，member 域）Mapper：台账列表回填专委会名称用
     */
    @Resource
    private TkChamberBranchMapper chamberBranchMapper;
    /**
     * AI 活动草稿客户端（调 xhy-ai-agent 内部结构化生成接口）
     */
    @Resource
    private AiActivityDraftClient aiActivityDraftClient;
    /**
     * 活动域服务：创建活动复用既有 addActivityWithAgenda，不另写一套 xhy_activity 写入
     */
    @Resource
    private ActivityService activityService;
    /**
     * 分类字典服务（xhy-db-kernel）：活动分类候选与创建时的分类合法性校验
     */
    @Resource
    private ClassificationService classificationService;
    /**
     * 活动设置模板服务：主题关联了模板时取快照（锁定活动类别、套用设置与报名表单）
     */
    @Resource
    private ActivitySettingTemplateService activitySettingTemplateService;

    @Override
    public CommitteeActivityPageVo getActivityPage(Integer shId, Long topicId, Integer branchId, Long stageId, String keyword, Date startTimeBegin, Date startTimeEnd, int page, int size) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 主题必填且必须属于本租户：主题内申请记录不能跨主题混查（阶段配置与节点条都是按主题的）
        AssertUtils.notNull(topicId, "topicId");
        topicService.getTopicOfTenant(shId, topicId);
        // 数据范围：总会可看全部（可按专委会筛选）；分支机构强制按自身身份的 adminBranch 过滤，
        // 前端传别的 branchId 一律忽略（越权防护不依赖前端）
        Integer ownerBranchId = permissionChecker.isHq(principal) ? branchId : permissionChecker.currentBranchId(principal);
        // 专委会 branch_id 必然 > 0（branch_type = 2），0/负数按"不限"处理，避免误筛出空台账
        if (ownerBranchId != null && ownerBranchId <= HQ_BRANCH_ID) {
            ownerBranchId = null;
        }
        // 分页与业务查询走同一条自定义 SQL（JOIN 通用实例取当前阶段/状态，JOIN 主题取主题名）
        // 总会不看还没有任何正式提交的草稿；分支机构的主题内列表保留，方便回来接着填
        boolean excludeUnsubmitted = permissionChecker.isHq(principal);
        PageHelper.startPage(page, size);
        List<CommitteeActivityVo> list = committeeActivityMapper.selectActivityPage(shId, topicId, ownerBranchId, stageId, trimToNull(keyword), startTimeBegin, startTimeEnd, excludeUnsubmitted);
        PageInfo<CommitteeActivityVo> pageInfo = PageInfo.of(list);
        // 专委会列展示的是名称（前端 prop=branchName 无回退逻辑）：本页取完后批量回填，避免总会视角该列空白
        fillBranchNames(shId, list);
        // 待处理角标：总会 = 待确认份数；分支机构 = 已退回待重提份数（一次批量统计本页实例，见 fillPendingCounts）
        fillPendingCounts(shId, list, permissionChecker.isHq(principal));
        CommitteeActivityPageVo vo = new CommitteeActivityPageVo();
        vo.setList(list);
        vo.setTotal((int) pageInfo.getTotal());
        // 阶段节点条数量：与台账同一数据范围（总会全量或指定专委会、分支机构仅本会），**且只统计本主题的配置归属**
        StageCountPageVo stageCount = stageInstanceService.getStageCount(shId, BIZ_TYPE, topicId, ownerBranchId);
        vo.setStageCounts(stageCount.getList());
        // totalAll 由通用引擎在 Service 内求和（口径：本主题下未删除实例按当前阶段分组后求和，含已归档）
        vo.setTotalAll(stageCount.getTotalAll());
        return vo;
    }

    @Override
    public CommitteeActivityPageVo getMyActivityPage(Integer shId, String keyword, Long stageId, Date startTimeBegin, Date startTimeEnd, int page, int size) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 「我的申请」只服务分支机构：总会看主题内全部申请，不需要"本会"视角
        Integer ownerBranchId = permissionChecker.currentBranchId(principal);
        AssertUtils.error(ownerBranchId == null || ownerBranchId <= HQ_BRANCH_ID, "我的申请仅分支机构可查看");
        // 跨主题列表：不传 topicId（含已下线主题，保证主题下线后仍能继续处理在途申请），branch 强制本会
        PageHelper.startPage(page, size);
        List<CommitteeActivityVo> list = committeeActivityMapper.selectActivityPage(shId, null, ownerBranchId, stageId, trimToNull(keyword), startTimeBegin, startTimeEnd, false);
        PageInfo<CommitteeActivityVo> pageInfo = PageInfo.of(list);
        // 待处理角标：分支机构视角 = 已退回待重提份数
        fillPendingCounts(shId, list, false);
        CommitteeActivityPageVo vo = new CommitteeActivityPageVo();
        vo.setList(list);
        vo.setTotal((int) pageInfo.getTotal());
        // 跨主题没有统一的阶段节点条（不同主题阶段不同，混算没有意义），显式返回空列表而不是 null
        vo.setStageCounts(Collections.emptyList());
        vo.setTotalAll((int) pageInfo.getTotal());
        return vo;
    }

    @Override
    public CommitteeApplyFormVo getApplyForm(Integer shId, Long topicId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 申请表单页只做「发起」入口：必须已上线且未过截止时间
        topicService.assertTopicApplyable(shId, topicId);
        StageTaskVo applyTask = findApplyTask(shId, topicId);
        CommitteeApplyFormVo vo = new CommitteeApplyFormVo();
        vo.setTaskId(applyTask.getId());
        vo.setTaskName(applyTask.getTaskName());
        vo.setFormId(applyTask.getFormId());
        attachUnsubmittedDraft(shId, topicId, permissionChecker.currentBranchId(principal), applyTask.getFormId(), vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveApplyDraft(Integer shId, Long topicId, String remark, List<FormPageBo> pages, Integer applyBranchId, Long applyUserId, String applyUserName) {
        AssertUtils.error(pages == null || pages.isEmpty(), "表单答案不能为空");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        Integer ownerBranchId = assertApplicantBranch(principal, applyBranchId);
        topicService.assertTopicApplyable(shId, topicId);
        // 未初始化阶段配置时与打开发起页相同，直接拒绝，不落台账
        findApplyTask(shId, topicId);
        XhyCommitteeActivity existing = committeeActivityMapper.selectUnsubmittedApply(shId, topicId, ownerBranchId);
        XhyCommitteeActivity activity = buildActivity(shId, topicId, ownerBranchId, pages, applyUserId, applyUserName, false);
        if (existing == null) {
            Long stageInstanceId = stageInstanceService.createInstance(shId, BIZ_TYPE, topicId, ownerBranchId, applyUserId);
            activity.setStageInstanceId(stageInstanceId);
            committeeActivityMapper.insertSelective(activity);
        } else {
            activity.setId(existing.getId());
            activity.setStageInstanceId(existing.getStageInstanceId());
            AssertUtils.error(committeeActivityMapper.updateApplyColumns(activity) == 0, "申请状态已变更，请刷新后重试");
        }
        StageTaskDraftBo draftBo = new StageTaskDraftBo();
        draftBo.setInstanceTaskId(findInstanceApplyTaskId(shId, activity.getStageInstanceId()));
        draftBo.setRemark(remark);
        draftBo.setPages(pages);
        // 一份草稿、不校验必填、不写阶段操作流水，与阶段任务草稿同一套
        stageInstanceService.saveTaskDraft(shId, draftBo, applyUserId, applyUserName);
        log.info("专委会活动申请草稿已保存：shId={}, topicId={}, activityId={}, branchId={}", shId, topicId, activity.getId(), ownerBranchId);
        return activity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommitteeActivityAddVo add(Integer shId, Long topicId, String remark, List<FormPageBo> pages, Integer applyBranchId, Long applyUserId, String applyUserName) {
        AssertUtils.error(pages == null || pages.isEmpty(), "表单答案不能为空");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 发起活动仅限分支机构身份：归属分支取登录身份 adminBranch（不信任前端传参）
        Integer ownerBranchId = assertApplicantBranch(principal, applyBranchId);
        // 主题必须已上线且未过截止：这是唯一校验主题状态的地方（详情/提交不看主题状态）
        topicService.assertTopicApplyable(shId, topicId);
        // 申请表单由服务端判定（该主题第一个阶段的第一张任务）；未初始化时给明确业务错误
        StageTaskVo applyTask = findApplyTask(shId, topicId);
        // 按附录 B 回填业务列：缺必填列/开始时间晚于结束时间 → 抛业务异常，事务内不落任何数据
        XhyCommitteeActivity activity = buildActivity(shId, topicId, ownerBranchId, pages, applyUserId, applyUserName, true);
        XhyCommitteeActivity existing = committeeActivityMapper.selectUnsubmittedApply(shId, topicId, ownerBranchId);
        Long draftRecordId = null;
        if (existing == null) {
            // 先建阶段流实例、再插业务主体：stage_instance_id 非空且无默认值，先插业务主体会失败。
            // 两步同一事务，任一步失败整体回滚。
            Long stageInstanceId = stageInstanceService.createInstance(shId, BIZ_TYPE, topicId, ownerBranchId, applyUserId);
            activity.setStageInstanceId(stageInstanceId);
            committeeActivityMapper.insertSelective(activity);
        } else {
            activity.setId(existing.getId());
            activity.setStageInstanceId(existing.getStageInstanceId());
            AssertUtils.error(committeeActivityMapper.updateApplyColumns(activity) == 0, "申请状态已变更，请刷新后重试");
            draftRecordId = findDraftRecordId(shId, existing.getStageInstanceId());
        }
        return submitApply(shId, topicId, activity, remark, pages, applyUserId, applyUserName, applyTask.getId(), draftRecordId);
    }

    @Override
    public CommitteeActivityDetailVo getActivityDetail(Integer shId, Long activityId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyCommitteeActivity activity = getActivity(shId, activityId, principal);
        // 数据范围：分支机构只能看本会活动（总会可看全部）；**不校验主题上下线**（下线后在途申请仍可打开）
        assertActivityAuthority(principal, activity);
        CommitteeActivityDetailVo vo = new CommitteeActivityDetailVo();
        CommitteeActivityVo activityVo = toActivityVo(activity);
        // 所属主题名称：详情页展示"这条申请属于哪个主题"（主题可能已下线，故走不带状态校验的取法）
        if (activity.getTopicId() != null) {
            XhyCommitteeActivityTopic topic = topicService.getTopicOfTenant(shId, activity.getTopicId());
            activityVo.setTopicName(topic.getTopicName());
            // 主题关联了活动模板时，创建页据此锁定活动类别、置灰模板决定的项；
            // 模板已被删则打失效标记：创建页据此阻断并指引去主题重选，不能静默按平台默认发起
            if (topic.getSettingTemplateId() != null) {
                ActivitySettingTemplateVo template = activitySettingTemplateService.getTemplateSnapshot(topic.getSettingTemplateId(), shId);
                if (template != null) {
                    activityVo.setTopicSettingTemplate(toTopicTemplateVo(template));
                } else {
                    activityVo.setTopicSettingTemplateInvalid(Boolean.TRUE);
                }
            }
        }
        // 已关联活动（创建过活动时）：详情页显示「关联活动」入口，不再提供智能创建
        if (activity.getActivityId() != null) {
            XhyActivity linked = activityService.getById(activity.getActivityId().intValue());
            if (linked != null) {
                activityVo.setActivityTitle(linked.getTitle());
            }
        }
        StageInstanceDetailVo instanceDetail = stageInstanceService.getInstanceDetail(shId, activity.getStageInstanceId());
        // 当前阶段与实例状态来自通用实例详情，阶段名按当前阶段id在阶段条里取（不额外查库）
        if (instanceDetail.getInstance() != null) {
            activityVo.setStageId(instanceDetail.getInstance().getCurrentStageId());
            activityVo.setState(instanceDetail.getInstance().getState());
            activityVo.setStageName(findStageName(instanceDetail, activityVo.getStageId()));
        }
        vo.setActivity(activityVo);
        vo.setStageInstance(instanceDetail);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long activityId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyCommitteeActivity activity = getActivity(shId, activityId, principal);
        // 删除权限：总会可删任意；分支机构只能删本会（branch_id = 自身身份）的活动
        assertActivityAuthority(principal, activity);
        // 已关联活动的记录不能直接删：活动在活动管理里是独立主体，删记录会留下无法从台账追溯的孤儿活动
        AssertUtils.error(activity.getActivityId() != null, "该申请已创建活动，不能删除台账记录；如需撤销请先在活动管理中处理活动");
        Date now = new Date();
        XhyCommitteeActivity update = new XhyCommitteeActivity();
        update.setId(activity.getId());
        update.setDeleted(true);
        update.setUpdateTime(now);
        committeeActivityMapper.updateByPrimaryKeySelective(update);
        // 同事务软删阶段流实例：通用侧只软删主表（子表查询恒带 instance_id，主表软删后整条流不再可见），
        // 这样既保证"活动与阶段流同时消失"，又不放大事务与锁范围
        stageInstanceService.deleteInstance(shId, activity.getStageInstanceId());
        log.info("专委会活动删除：shId={}, activityId={}, stageInstanceId={}", shId, activityId, activity.getStageInstanceId());
    }

    @Override
    public CommitteeActivityDraftVo buildActivityDraft(Integer shId, Long activityId, String authorization) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 智能创建活动是总会的推进期动作
        permissionChecker.assertHq(principal);
        XhyCommitteeActivity activity = getActivity(shId, activityId, principal);
        AssertUtils.error(activity.getActivityId() != null, "该申请已创建活动，不能重复生成");
        // 取该申请所属主题名（提示词上下文）与该实例申请表单的已提交答案
        XhyCommitteeActivityTopic topic = activity.getTopicId() == null ? null : topicService.getTopicOfTenant(shId, activity.getTopicId());
        List<Map<String, Object>> formAnswers = collectApplyFormAnswers(shId, activity);
        AssertUtils.error(formAnswers.isEmpty(), "该申请尚无已提交的表单内容，无法智能生成");
        // 活动分类候选：由租户「活动分类」字典下发，模型只能从中选（activity 创建时也按它校验）
        List<XhyClassification> classifications = listActivityClassifications(shId);
        // 主题关联活动模板时活动类别由模板锁定：候选只给一项，生成结果再强制覆盖，避免模型选到与模板不一致的类别。
        // 模板失效时不阻断 AI 起草（若在此报错会被前端显示成"AI 未能生成"，掩盖真实原因），只降级为不锁类别；
        // 保存时由 createActivity 给出"模板已失效"的明确阻断，创建页也会按 detail 的失效标记提前禁用保存
        ActivitySettingTemplateVo settingTemplate = resolveTopicTemplateOrNull(shId, topic);
        Integer lockedActivityType = settingTemplate == null ? null : settingTemplate.getActivityType();
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("shId", shId);
        request.put("topicName", topic == null ? null : topic.getTopicName());
        request.put("activityTypeOptions", activityTypeOptions(lockedActivityType));
        request.put("classificationOptions", classificationOptions(classifications));
        request.put("formAnswers", formAnswers);
        // 外部调用（独立请求、无事务）：失败由客户端统一转成"智能生成失败"业务提示，不影响已完成的推进
        CommitteeActivityDraftDto draft = aiActivityDraftClient.generate(authorization, request);
        // 活动介绍由模型按"对外口径"改写（方案说明只是素材，内部信息不得写入），故不再用原文覆盖
        return toDraftVo(activity, draft, classifications, lockedActivityType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createActivity(Integer shId, CommitteeActivityCreateBo bo, Long userId, String userName) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        permissionChecker.assertHq(principal);
        AssertUtils.notNull(bo, "入参");
        XhyCommitteeActivity activity = getActivity(shId, bo.getActivityId(), principal);
        // 一条台账记录只允许关联一个活动：已关联直接拒绝（并发场景最后由 linkActivity 的条件更新兜底）
        AssertUtils.error(activity.getActivityId() != null, "该申请已创建活动");
        // 考级活动在活动域里强制要求先配跳转内容（addActivityWithAgenda 内会抛），台账直建无法提供，故明确拒绝
        AssertUtils.error(Objects.equals(bo.getActivityType(), ActivityTypeEnum.LEVEL_EXAMINATION.getType()), "考级活动需在活动管理中单独配置跳转，暂不支持从台账直接创建");
        // 主题关联了活动模板时：活动类别由模板锁定；报名/签到等由模板决定，创建页只读展示，后端再兜一道。
        // 模板按主题上存的 setting_template_id 取，不采信前端传参
        XhyCommitteeActivityTopic topic = activity.getTopicId() == null ? null : topicService.getTopicOfTenant(shId, activity.getTopicId());
        ActivitySettingTemplateVo settingTemplate = resolveTopicTemplate(shId, topic);
        if (settingTemplate != null) {
            AssertUtils.error(!Objects.equals(bo.getActivityType(), settingTemplate.getActivityType()), "该主题已关联活动模板，活动类别须为「" + activityTypeName(settingTemplate.getActivityType()) + "」");
        }
        XhyActivity create = new XhyActivity();
        create.setShId(shId);
        create.setTitle(bo.getTitle() == null ? null : bo.getTitle().trim());
        create.setActivityType(bo.getActivityType());
        create.setActivityStartTime(bo.getActivityStartTime());
        create.setActivityEndTime(bo.getActivityEndTime());
        create.setActivityAddress(bo.getActivityAddress());
        create.setClassificationId(bo.getClassificationId());
        create.setParticipants(bo.getParticipants());
        // 活动介绍：页面给的是纯文本（表单方案说明原文或 AI 草稿），转成最简 HTML 段落再落库
        create.setArticle(toArticleHtml(bo.getArticle()));
        create.setRegistrationNum(bo.getRegistrationNum());
        // 归属到台账记录的专委会；默认未发布，由管理员在活动管理里补充议程/签到后再发布
        create.setBranchId(activity.getBranchId());
        create.setPublishStatus(0);
        // 报名/签到方式由管理员在弹窗里选（默认 报名+签到）；报名时间参与报名配置初始化。
        // 主题关联模板时由模板决定（创建页已置灰）：模板设置快照已叠平台默认，取值不会为空
        Integer needRegistration = bo.getNeedRegistration() == null ? 1 : bo.getNeedRegistration();
        Integer needSign = bo.getNeedSign() == null ? 1 : bo.getNeedSign();
        if (settingTemplate != null) {
            JSONObject settings = settingTemplate.getSettings() == null ? new JSONObject() : settingTemplate.getSettings();
            Integer templateNeedRegistration = settings.getInteger("needRegistration");
            if (templateNeedRegistration != null) {
                needRegistration = templateNeedRegistration;
            }
            Integer templateNeedSign = settings.getInteger("needSign");
            if (templateNeedSign != null) {
                needSign = templateNeedSign;
            }
        }
        create.setNeedRegistration(needRegistration);
        create.setNeedSign(needSign);
        // 不用报名时清掉报名时间，避免报名配置初始化读到无意义的区间
        create.setRegistrationBeginsTime(Objects.equals(needRegistration, 1) ? bo.getRegistrationBeginsTime() : null);
        create.setRegistrationEndTime(Objects.equals(needRegistration, 1) ? bo.getRegistrationEndTime() : null);
        // 以下默认值与 console「新增活动」页保持一致：addActivityWithAgenda 内部会读报名/签到/审核等字段，
        // 不显式给值就可能拿到 null 并 NPE（该链路原本只服务控制台表单，默认值一直在页面里藏着）
        create.setShowRegisters(false);
        create.setShowRegistersType(false);
        create.setNeedAudit(1);
        create.setForbidComment(1);
        create.setCheckRepeat(true);
        create.setCheckIn(false);
        create.setPublicStatus(true);
        create.setCanMultiRegister(true);
        create.setCanSelfRegister(true);
        create.setCanCompanyRegister(false);
        create.setCompanyAuditRequired(false);
        create.setCanCancel(false);
        create.setCanCodeBuy(false);
        create.setAllowDonate(0);
        create.setShowAgenda(true);
        create.setSearchRegisterEnable(false);
        create.setGps(0);
        create.setCheckOutGps(0);
        create.setHandSigned(0);
        create.setCheckRange(100);
        create.setBranchPartake(false);
        create.setPreventionAudit(false);
        create.setLiveAudit(false);
        create.setSignWithCode(false);
        // 报名费默认 0：费用相关逻辑按 BigDecimal 运算，null 会 NPE
        create.setCost(BigDecimal.ZERO);
        create.setDeleted(0);
        if (settingTemplate != null) {
            JSONObject settings = settingTemplate.getSettings() == null ? new JSONObject() : settingTemplate.getSettings();
            // 放在硬编码默认值之后覆盖：addActivityWithAgenda → saveNewActivitySettings 会以活动实体上的值
            // 写回这几项，若不先覆盖，上面的 setPublicStatus(true) 等默认值会把模板设置盖掉
            Boolean templatePublicStatus = settings.getBoolean("publicStatus");
            if (templatePublicStatus != null) {
                create.setPublicStatus(templatePublicStatus);
            }
            if (bo.getRegistrationNum() == null) {
                create.setRegistrationNum(settings.getInteger("registrationNum"));
            }
            Integer templatePointRuleId = settings.getInteger("pointRuleId");
            create.setPointRuleId(templatePointRuleId != null && templatePointRuleId > 0 ? templatePointRuleId : null);
            create.setNote(settings.getString("note"));
            // 让活动域按模板复制设置快照与报名表单（saveNewActivitySettings 内会再按所属/类别校验一次）
            create.setSettingTemplateId(settingTemplate.getId());
        }
        create.setCreateUserId(userId);
        // 必填/时间口径与 console「新增活动」保存校验对齐（分类、标题、类型、起止、地点、报名方式与报名时间）
        assertCreateActivityValid(shId, create);
        // 复用活动域既有建活动能力（含报名配置初始化、议程/直播等空配置、事务提交后生成微信码事件）
        int newActivityId = activityService.addActivityWithAgenda(create, null);
        // 条件回写关联：0 行 = 已被并发请求关联，抛异常让整个事务回滚（不留下无主活动）
        int linked = committeeActivityMapper.linkActivity(shId, activity.getId(), (long) newActivityId);
        AssertUtils.error(linked == 0, "该申请已创建活动");
        log.info("专委会活动-创建活动并关联：shId={}, committeeActivityId={}, activityId={}, operator={}", shId, activity.getId(), newActivityId, userName);
        return (long) newActivityId;
    }

    // ==================== 发起活动编排的私有步骤 ====================
    /**
     * 有未提交申请时带回台账 id、申请说明和草稿答案；没有则仍是空白表。总会身份没有专委会归属，不查草稿。
     */
    private void attachUnsubmittedDraft(Integer shId, Long topicId, Integer branchId, Long formId, CommitteeApplyFormVo vo) {
        Long recordId = null;
        if (branchId != null && branchId > HQ_BRANCH_ID) {
            XhyCommitteeActivity unsubmitted = committeeActivityMapper.selectUnsubmittedApply(shId, topicId, branchId);
            if (unsubmitted != null) {
                vo.setActivityId(unsubmitted.getId());
                StageTaskDraftVo draft = stageInstanceService.getTaskDraft(shId, findInstanceApplyTaskId(shId, unsubmitted.getStageInstanceId()));
                if (draft != null) {
                    vo.setRemark(draft.getRemark());
                    recordId = draft.getDraftId();
                }
            }
        }
        vo.setPages(formService.getPagesWithAnswer(shId, formId, recordId, false));
    }

    /**
     * 取申请表单任务上的草稿记录 id。没有草稿时返回 null，提交会按新增一份处理。
     */
    private Long findDraftRecordId(Integer shId, Long stageInstanceId) {
        StageTaskDraftVo draft = stageInstanceService.getTaskDraft(shId, findInstanceApplyTaskId(shId, stageInstanceId));
        return draft == null ? null : draft.getDraftId();
    }

    /**
     * 把申请表单提交为待确认。draftRecordId 非空时提升已有草稿，不再新建第二条提交记录。
     */
    private CommitteeActivityAddVo submitApply(Integer shId, Long topicId, XhyCommitteeActivity activity, String remark, List<FormPageBo> pages, Long applyUserId, String applyUserName, Long applyTaskId, Long draftRecordId) {
        Long instanceTaskId = findInstanceApplyTaskId(shId, activity.getStageInstanceId());
        String submitRemark = CommonUtil.isBlank(remark) ? DEFAULT_APPLY_REMARK : remark.trim();
        StageTaskSubmitVo submitVo = stageInstanceService.submitTask(shId, instanceTaskId, draftRecordId, submitRemark, pages, applyUserId, applyUserName);
        CommitteeActivityAddVo vo = new CommitteeActivityAddVo();
        vo.setActivityId(activity.getId());
        vo.setStageInstanceId(activity.getStageInstanceId());
        vo.setRecordId(submitVo.getRecordId());
        log.info("专委会活动发起完成：shId={}, topicId={}, activityId={}, stageInstanceId={}, branchId={}, taskId={}", shId, topicId, activity.getId(), activity.getStageInstanceId(), activity.getBranchId(), applyTaskId);
        return vo;
    }

    /**
     * 申请表单 = **该主题**阶段配置里第一个阶段（sort 最小）的第一张任务（sort 最小）；未初始化时给明确业务错误。
     * 阶段与任务列表由通用配置层按 sort 升序返回，取第 0 个即最小 sort。
     */
    private StageTaskVo findApplyTask(Integer shId, Long topicId) {
        StageTemplateListVo template = stageTemplateService.getTemplateList(shId, BIZ_TYPE, topicId);
        List<StageTemplateVo> stages = template.getStages();
        AssertUtils.error(stages == null || stages.isEmpty() || stages.get(0) == null, "该主题尚未初始化阶段配置，请联系总会管理员");
        // 第一个阶段下必须有任务，否则"只填一张申请表单"的入口不存在（配置被删空时命中）
        List<StageTaskVo> applyStageTasks = stages.get(0).getTasks();
        AssertUtils.error(applyStageTasks == null || applyStageTasks.isEmpty(), "该主题的申请表单尚未配置，请联系总会管理员");
        return applyStageTasks.get(0);
    }

    /**
     * 建实例后取"申请表单任务"的实例任务id：实例快照按定义顺序生成，
     * 故第一个实例阶段的第一张实例任务即申请表单任务（详情/清单都走通用接口，不直连通用表）。
     */
    private Long findInstanceApplyTaskId(Integer shId, Long stageInstanceId) {
        StageInstanceDetailVo instanceDetail = stageInstanceService.getInstanceDetail(shId, stageInstanceId);
        AssertUtils.error(instanceDetail.getStages() == null || instanceDetail.getStages().isEmpty(), "阶段流实例快照生成异常，请刷新后重试");
        Long firstStageId = instanceDetail.getStages().get(0).getId();
        List<StageTaskVo> tasks = stageInstanceService.getStageTaskList(shId, stageInstanceId, firstStageId);
        AssertUtils.error(tasks == null || tasks.isEmpty(), "申请表单任务缺失，请联系总会管理员配置");
        return tasks.get(0).getId();
    }

    /**
     * 发起人身份校验：必须是非总会的分支机构身份，且传参分支与登录身份一致（不信任前端传参）。
     */
    private Integer assertApplicantBranch(XhyPrincipal principal, Integer applyBranchId) {
        Integer loginBranchId = permissionChecker.currentBranchId(principal);
        if (loginBranchId == null || loginBranchId <= HQ_BRANCH_ID || !loginBranchId.equals(applyBranchId)) {
            log.warn("专委会活动发起越权：仅分支机构身份可发起，loginBranchId={}, applyBranchId={}", loginBranchId, applyBranchId);
            throw new NoAuthorityException();
        }
        return loginBranchId;
    }

    /**
     * 从申请表单答案回填活动业务列（附录 B）。
     * {@code requireComplete=true} 时校验必填列和时间先后；草稿传 false，不校验，名称没填记「未命名活动」。
     * <p>
     * 回填**复用通用做法** {@code BizFormDtoToFieldAnswer#fillPropertyValues()}：先把答案里的 {@code caXxx}
     * 翻译成 DTO 字段名，再由该接口做"一次索引 + 类型驱动赋值"，最后 copyProperties 到实体；
     * 映射与翻译在业务侧常量 {@link CommitteeActivityFieldMapping}，通用引擎不感知任何业务列。
     * <p>
     * {@code plannedScale} 单独转：DTO 故意用 String 收该字段（普通数值字段会被 fillPropertyValues 静默置空），
     * 见 {@code CommitteeActivityApplyFormDto} 类注释。
     */
    private XhyCommitteeActivity buildActivity(Integer shId, Long topicId, Integer ownerBranchId, List<FormPageBo> pages, Long applyUserId, String applyUserName, boolean requireComplete) {
        // ① 翻译层：pages 里带 caXxx 的约定字段 → DTO 字段名（一次遍历；重复取第一条 + warn；空白视为未填）
        CommitteeActivityApplyFormDto dto = new CommitteeActivityApplyFormDto();
        dto.setFormAnswers(CommitteeActivityFieldMapping.toFormAnswers(pages));
        // ② 复用通用表单回填：一次索引 + 类型驱动赋值（String 字段取第一个答案项的 answer，Date 字段走 parseDate）
        dto.fillPropertyValues();
        XhyCommitteeActivity activity = new XhyCommitteeActivity();
        // ③ 字段同名直拷（DTO 字段与实体的业务列一一对应；formAnswers 已被 @Ignore 排除）
        BeanUtils.copyProperties(dto, activity);
        // ④ 预计规模：业务侧显式转 Integer（非法值 warn + 落 null，与改造前一致）
        activity.setPlannedScale(CommitteeActivityFieldMapping.parseScale(dto.getPlannedScale()));
        // ⑤ 提交才校验必填和时间先后；草稿缺名称时先记「未命名活动」，开始结束时间允许为空
        if (requireComplete) {
            List<String> missing = CommitteeActivityFieldMapping.findMissingLabels(activity);
            AssertUtils.error(!missing.isEmpty(), "申请表单缺少必要字段：{}，请联系总会管理员配置", String.join(" / ", missing));
            AssertUtils.error(activity.getStartTime().after(activity.getEndTime()), "开始时间不能晚于结束时间");
        } else if (activity.getTitle() == null || activity.getTitle().trim().isEmpty()) {
            activity.setTitle(UNNAMED_ACTIVITY_TITLE);
        }
        Date now = new Date();
        activity.setShId(shId);
        activity.setTopicId(topicId);
        activity.setBranchId(ownerBranchId);
        activity.setApplyUserId(applyUserId);
        activity.setApplyUserName(applyUserName);
        activity.setApplyTime(now);
        activity.setDeleted(false);
        activity.setCreateTime(now);
        activity.setUpdateTime(now);
        return activity;
    }

    /**
     * 收集**申请阶段（第一个阶段）所有任务**的文本类答案（给 AI 起草活动用）：
     * 逐个任务按其提交记录取页结构，文件/图片/视频类字段一律排除（设计口径：附件不出内网）。
     * <p>
     * 为什么是"整个申请阶段"而不是只取申请表单：预算表/承诺书/议程等任务里的文本同样能帮模型
     * 理解活动内容（规模、议程、预期成果），且这些任务都还处在申请阶段；后续阶段（执行/归档）
     * 不再外发（合同、金额、汇报等敏感文本与"建活动"无关）。
     * <p>
     * 字段名带上任务名前缀（如"活动申请表 · 活动方案说明"），避免不同任务的同名字段在提示词里混淆。
     */
    private List<Map<String, Object>> collectApplyFormAnswers(Integer shId, XhyCommitteeActivity activity) {
        StageInstanceDetailVo instanceDetail = stageInstanceService.getInstanceDetail(shId, activity.getStageInstanceId());
        if (instanceDetail.getStages() == null || instanceDetail.getStages().isEmpty()) {
            return Collections.emptyList();
        }
        Long firstInstanceStageId = instanceDetail.getStages().get(0).getId();
        List<StageTaskVo> tasks = stageInstanceService.getStageTaskList(shId, activity.getStageInstanceId(), firstInstanceStageId);
        if (tasks == null || tasks.isEmpty()) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        Set<String> seenFields = new LinkedHashSet<>();
        for (StageTaskVo task : tasks) {
            if (task == null || task.getFormId() == null || task.getRecords() == null) {
                continue;
            }
            List<Long> recordIds = task.getRecords().stream().map(StageTaskVo.StageTaskSubmitVo::getId).filter(Objects::nonNull).collect(Collectors.toList());
            if (recordIds.isEmpty()) {
                continue;
            }
            // 每个任务一个表单：按任务批量取页结构，不在记录维度循环查询
            List<FormPageBo> pages = formService.getPagesWithAnswer(shId, task.getFormId(), recordIds, false, false);
            for (Map<String, Object> answer : flattenTextAnswers(pages)) {
                String fieldName = text(answer.get("fieldName"));
                if (fieldName == null) {
                    continue;
                }
                // 同名字段（不同任务里重复出现）只保留第一条，避免提示词出现重复项
                String key = (task.getTaskName() == null ? "" : task.getTaskName() + " · ") + fieldName;
                if (!seenFields.add(key)) {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("fieldName", key);
                item.put("value", answer.get("value"));
                result.add(item);
            }
        }
        return result;
    }

    /**
     * 把表单页结构拍平成「字段名 → 答案」的文本清单：排除上传/签名/身份字段，空答案跳过。
     * 扁平化与取值复用通用工具 {@link FormAnswerUtils#transPage2Field} / {@link FormAnswerUtils#getAnswer}：
     * 前者处理多份（多 idx）答案的拍平，后者处理多选项拼接与"其它"补充项，不在这里手写同样的逻辑。
     * 同一字段在多个表单页重复时保留第一条，避免重复项干扰模型。
     */
    private List<Map<String, Object>> flattenTextAnswers(List<FormPageBo> pages) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (pages == null) {
            return result;
        }
        for (FormPageBo page : pages) {
            if (page == null || page.getPageFieldAnswers() == null) {
                continue;
            }
            // 通用工具按"页内多份答案"拍平字段；先过滤空壳，避免工具内部对 null 字段取值时 NPE
            List<PageFieldBo> pageFields = page.getPageFieldAnswers().stream().filter(pageField -> pageField != null && pageField.getFields() != null).collect(Collectors.toList());
            for (FormFieldBo field : FormAnswerUtils.transPage2Field(pageFields)) {
                if (field == null || FormFieldTypeEnum.needHyperlink(field.getParamType()) || FormFieldTypeEnum.HAND_SIGN.getCode().equals(field.getParamType()) || isSensitiveField(field)) {
                    continue;
                }
                // 通用取值：多个答案项用逗号拼接，带"其它"补充项时拼接为 值:补充
                // 日期「至今」约定值转成展示文案，避免喂给 AI 的提示词里出现 9998-12-31
                String value = FormDateUtils.displayAnswer(FormAnswerUtils.getAnswer(field.getAnswerItems()), field.getParamType(), field.getFormParamLimit());
                // 富文本只发纯文本：html2Text 剥掉标签/图片外链，避免把内嵌资源带出内网
                if (FormFieldTypeEnum.FULL_INPUT.getCode().equals(field.getParamType())) {
                    value = HtmlUtils.html2Text(value);
                }
                if (CommonUtil.isBlank(value)) {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("fieldName", field.getFieldName());
                item.put("value", value.trim());
                result.add(item);
            }
        }
        return result;
    }

    /**
     * 是否身份类字段：优先按 fieldProperty 精确匹配；自定义字段没有 property 时按字段名关键字兜底。
     */
    private boolean isSensitiveField(FormFieldBo field) {
        String property = field.getFieldProperty();
        if (property != null && SENSITIVE_FIELD_PROPERTIES.contains(property)) {
            return true;
        }
        String fieldName = field.getFieldName();
        if (fieldName == null) {
            return false;
        }
        for (String word : SENSITIVE_FIELD_NAME_WORDS) {
            if (fieldName.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 交给模型的活动类别候选（只传 value/label，不传枚举内部字段）。
     */
    private List<Map<String, Object>> activityTypeOptions() {
        return activityTypeOptions(null);
    }

    /**
     * 活动类别候选：lockedActivityType 非空时只给这一项（主题关联模板时类别被模板锁定，
     * 候选收敛后模型没有别的可选，配合生成结果的强制覆盖做双保险）。
     */
    private List<Map<String, Object>> activityTypeOptions(Integer lockedActivityType) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (ActivityTypeEnum item : ActivityTypeEnum.values()) {
            // 考级活动不能从台账创建（活动域强制先配跳转内容），候选里直接不出现，避免模型选出不可用的类型
            if (Objects.equals(item.getType(), ActivityTypeEnum.LEVEL_EXAMINATION.getType())) {
                continue;
            }
            if (lockedActivityType != null && !Objects.equals(item.getType(), lockedActivityType)) {
                continue;
            }
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("value", item.getType());
            option.put("label", item.getTypeName());
            options.add(option);
        }
        return options;
    }

    /**
     * AI 返回 → 草稿 VO：逐字段容错（类型/日期非法就留空由管理员补），标题为空时退回台账的活动主题；
     * 分类 id 必须能在租户分类候选里找到，否则丢弃（防止模型编造 id）。
     */
    private CommitteeActivityDraftVo toDraftVo(XhyCommitteeActivity activity, CommitteeActivityDraftDto draft, List<XhyClassification> classifications, Integer lockedActivityType) {
        CommitteeActivityDraftVo vo = new CommitteeActivityDraftVo();
        vo.setTitle(draft.getTitle());
        if (CommonUtil.isBlank(vo.getTitle())) {
            vo.setTitle(activity.getTitle());
        }
        // 主题关联模板时类别以模板为准（候选已收敛，这里再强制一次，防模型编出别的值）
        vo.setActivityType(lockedActivityType != null ? lockedActivityType : activityType(draft.getActivityType()));
        Integer classificationId = draft.getClassificationId();
        XhyClassification matched = findClassification(classifications, classificationId);
        if (matched != null) {
            vo.setClassificationId(matched.getId());
            vo.setClassificationName(matched.getTagName());
        }
        vo.setActivityStartTime(parseDate(draft.getActivityStartTime()));
        vo.setActivityEndTime(parseDate(draft.getActivityEndTime()));
        vo.setActivityAddress(draft.getActivityAddress());
        vo.setParticipants(draft.getParticipants());
        vo.setArticle(draft.getArticle());
        vo.setRegistrationNum(parsePositiveInt(draft.getRegistrationNum(), MAX_REGISTRATION_NUM));
        return vo;
    }

    /**
     * 本租户「活动分类」字典（tag type=16）：既是给模型的候选，也是创建时校验分类合法性的依据。
     */
    private List<XhyClassification> listActivityClassifications(Integer shId) {
        List<XhyClassification> list = classificationService.getListByType(shId, ClassificationTypeEnum.ACTIVITY.getType(), null);
        return list == null ? Collections.emptyList() : list;
    }

    /**
     * 分类候选（只传 id/name，给模型与前端弹窗共用）。
     */
    private List<Map<String, Object>> classificationOptions(List<XhyClassification> classifications) {
        List<Map<String, Object>> options = new ArrayList<>();
        if (classifications == null) {
            return options;
        }
        for (XhyClassification item : classifications) {
            if (item == null || item.getId() == null) {
                continue;
            }
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("id", item.getId());
            option.put("name", item.getTagName());
            options.add(option);
        }
        return options;
    }

    /**
     * 在分类候选里按 id 找分类（找不到返回 null）。
     */
    private XhyClassification findClassification(List<XhyClassification> classifications, Integer id) {
        if (classifications == null || id == null) {
            return null;
        }
        for (XhyClassification item : classifications) {
            if (item != null && id.equals(item.getId())) {
                return item;
            }
        }
        return null;
    }

    /**
     * 创建活动前的必填/时间校验：口径对齐 console「活动管理 → 新增活动」的保存校验。
     * 分类、标题、类型、活动起止、举办地点必填；选「报名」时报名起止必填，且报名与活动时间需满足先后关系。
     */
    private void assertCreateActivityValid(Integer shId, XhyActivity create) {
        AssertUtils.error(CommonUtil.isBlank(create.getTitle()), "请输入活动标题！");
        AssertUtils.error(create.getActivityType() == null, "请选择活动类型！");
        // 活动分类：至少一个，且每个 id 都必须属于本租户「活动分类」字典（防止选到其它类型的分类）
        List<Integer> classificationIds = CommonUtil.parseCsvIds(create.getClassificationId());
        AssertUtils.error(classificationIds.isEmpty(), "请选择活动分类！");
        Set<Integer> allowedClassificationIds = listActivityClassifications(shId).stream().filter(Objects::nonNull).map(XhyClassification::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        for (Integer classificationId : classificationIds) {
            AssertUtils.error(!allowedClassificationIds.contains(classificationId), "活动分类不存在或已失效，请重新选择");
        }
        // 活动时间与地点
        AssertUtils.error(create.getActivityStartTime() == null || create.getActivityEndTime() == null, "请填写活动起止时间！");
        AssertUtils.error(create.getActivityStartTime().after(create.getActivityEndTime()), "活动开始时间不能晚于结束时间");
        AssertUtils.error(CommonUtil.isBlank(create.getActivityAddress()), "请输入活动举办地点！");
        Integer needReg = create.getNeedRegistration();
        Integer needSign = create.getNeedSign();
        boolean comboValid = (Objects.equals(needReg, 1) && (Objects.equals(needSign, 0) || Objects.equals(needSign, 1))) || (Objects.equals(needReg, 0) && Objects.equals(needSign, 0));
        AssertUtils.error(!comboValid, "报名方式不合法");
        // 抽签/赛事/棋类在 console 侧强制要求报名（报名时间必填），这里同口径
        boolean needRegistrationType = Objects.equals(create.getActivityType(), ActivityTypeEnum.DRAW_LOTS.getType()) || Objects.equals(create.getActivityType(), ActivityTypeEnum.MATCH.getType()) || Objects.equals(create.getActivityType(), ActivityTypeEnum.CHESS_MATCH.getType());
        AssertUtils.error(needRegistrationType && !Objects.equals(needReg, 1), "该活动类型必须开启报名");
        if (Objects.equals(needReg, 1)) {
            Date regStart = create.getRegistrationBeginsTime();
            Date regEnd = create.getRegistrationEndTime();
            AssertUtils.error(regStart == null || regEnd == null, "请填写报名起止时间！");
            AssertUtils.error(regStart.after(regEnd), "报名开始时间不能晚于报名结束时间");
            // 现场活动/线下培训：报名开始 ≤ 活动开始，报名结束 ≤ 活动结束；其他类型：报名结束 ≤ 活动开始
            boolean liveType = Objects.equals(create.getActivityType(), ActivityTypeEnum.LIVE.getType()) || Objects.equals(create.getActivityType(), ActivityTypeEnum.OFFLINE_TRAINING.getType());
            if (liveType) {
                AssertUtils.error(regStart.after(create.getActivityStartTime()), "报名开始时间不能晚于活动开始时间");
                AssertUtils.error(regEnd.after(create.getActivityEndTime()), "报名结束时间不能晚于活动结束时间");
            } else {
                AssertUtils.error(regEnd.after(create.getActivityStartTime()), "报名结束时间不能晚于活动开始时间");
            }
        }
        Integer registrationNum = create.getRegistrationNum();
        AssertUtils.error(registrationNum != null && (registrationNum <= 0 || registrationNum > MAX_REGISTRATION_NUM), "活动人数只能填写 1~" + MAX_REGISTRATION_NUM + " 的正整数");
    }

    /**
     * 活动介绍：纯文本 → 最简 HTML（转义后按空行分段，段内换行用 br）。空文本返回 null（不写空串）。
     */
    private String toArticleHtml(String article) {
        if (CommonUtil.isBlank(article)) {
            return null;
        }
        String escaped = article.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        String[] paragraphs = escaped.split("\\r?\\n\\s*\\r?\\n");
        StringBuilder html = new StringBuilder(escaped.length() + 32);
        for (String paragraph : paragraphs) {
            if (CommonUtil.isBlank(paragraph)) {
                continue;
            }
            html.append("<p>").append(paragraph.replace("\r\n", "\n").replace("\n", "<br/>")).append("</p>");
        }
        return html.length() == 0 ? null : html.toString();
    }

    /**
     * 任意值 → Integer（null/非法返回 null）。
     */
    private Integer parseInteger(Object value) {
        String text = text(value);
        if (text == null) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 任意值 → 正整数（null/非正/超上限返回 null，交给管理员在弹窗里补）。
     */
    private Integer parsePositiveInt(Object value, int max) {
        Integer parsed = parseInteger(value);
        if (parsed == null || parsed <= 0 || parsed > max) {
            return null;
        }
        return parsed;
    }

    /**
     * 文本取值：null 返回 null，其余转字符串并 trim（空串按未填处理）。
     */
    private String text(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    /**
     * 取主题关联的活动模板快照（创建活动用）：未关联返回 null；已关联但模板被删/跨租户时给"已失效"提示。
     * <p>
     * 失效时阻断而不是静默回退平台默认：主题若已按模板配好报名规则与报名表单，静默换默认会让
     * 发起出来的活动与主题预期不一致，必须让管理员先到主题里重新选择模板。
     */
    private ActivitySettingTemplateVo resolveTopicTemplate(Integer shId, XhyCommitteeActivityTopic topic) {
        ActivitySettingTemplateVo template = findTopicTemplate(shId, topic);
        AssertUtils.error(topic != null && topic.getSettingTemplateId() != null && template == null, "该主题关联的活动模板已失效，请到活动台账的主题里重新选择活动模板");
        return template;
    }

    /**
     * 取主题关联的活动模板快照（AI 起草用）：模板失效时返回 null 而不是报错。
     * <p>
     * 起草失败会被前端统一显示成"AI 未能生成"，若把模板失效混在同一异常里，用户会误判成 AI 故障；
     * 故这里降级为"不锁类别"，失效的阻断留给保存（createActivity 仍走严格版）。
     */
    private ActivitySettingTemplateVo resolveTopicTemplateOrNull(Integer shId, XhyCommitteeActivityTopic topic) {
        ActivitySettingTemplateVo template = findTopicTemplate(shId, topic);
        if (template == null && topic != null && topic.getSettingTemplateId() != null) {
            log.warn("主题关联的活动模板已失效，智能生成降级为不锁定类别：shId={}, topicId={}, settingTemplateId={}", shId, topic.getId(), topic.getSettingTemplateId());
        }
        return template;
    }

    /**
     * 按主题上存的模板 id 取快照：未关联返回 null；已关联但取不到也返回 null，由调用方决定阻断还是降级。
     */
    private ActivitySettingTemplateVo findTopicTemplate(Integer shId, XhyCommitteeActivityTopic topic) {
        if (topic == null || topic.getSettingTemplateId() == null) {
            return null;
        }
        return activitySettingTemplateService.getTemplateSnapshot(topic.getSettingTemplateId(), shId);
    }

    /**
     * 活动类别中文名（模板锁定类别的提示语用）；未登记的类型返回空串。
     */
    private String activityTypeName(Integer activityType) {
        if (activityType == null) {
            return "";
        }
        for (ActivityTypeEnum item : ActivityTypeEnum.values()) {
            if (Objects.equals(item.getType(), activityType)) {
                return item.getTypeName();
            }
        }
        return "";
    }

    /**
     * 模板快照 → 详情页摘要：只给锁定类别与置灰需要的字段，不下发设置快照（含免责声明等富文本）。
     */
    private CommitteeActivityTopicTemplateVo toTopicTemplateVo(ActivitySettingTemplateVo template) {
        CommitteeActivityTopicTemplateVo vo = new CommitteeActivityTopicTemplateVo();
        vo.setId(template.getId());
        vo.setName(template.getName());
        vo.setActivityType(template.getActivityType());
        JSONObject settings = template.getSettings() == null ? new JSONObject() : template.getSettings();
        vo.setNeedRegistration(settings.getInteger("needRegistration"));
        vo.setNeedSign(settings.getInteger("needSign"));
        return vo;
    }

    /**
     * 活动类别容错：只接受 ActivityTypeEnum 里登记过、且**可从台账直接创建**的值，其余按默认「现场活动」。
     * 考级活动（2）在活动域强制要求先配跳转内容，台账直建无法提供，故一律落回默认值（前端候选也不给它）。
     */
    private Integer activityType(Object value) {
        String text = text(value);
        if (text == null) {
            return DEFAULT_ACTIVITY_TYPE;
        }
        try {
            int type = Integer.parseInt(text);
            for (ActivityTypeEnum item : ActivityTypeEnum.values()) {
                if (item.getType() == type) {
                    return type == ActivityTypeEnum.LEVEL_EXAMINATION.getType() ? DEFAULT_ACTIVITY_TYPE : type;
                }
            }
            log.warn("AI 草稿活动类别不在枚举内，按默认现场活动处理：value={}", type);
            return DEFAULT_ACTIVITY_TYPE;
        } catch (NumberFormatException e) {
            log.warn("AI 草稿活动类别非法，按默认现场活动处理：value={}", text);
            return DEFAULT_ACTIVITY_TYPE;
        }
    }

    /**
     * 日期容错：AI 输出按 yyyy-MM-dd HH:mm:ss 解析，格式不符留空（管理员在弹窗里补）。
     */
    private Date parseDate(Object value) {
        String text = text(value);
        if (text == null) {
            return null;
        }
        try {
            return DateUtils.parseDate(text);
        } catch (Exception e) {
            log.warn("AI 草稿日期解析失败，留空由管理员补：value={}", text);
            return null;
        }
    }

    // ==================== 数据范围与转换 ====================
    /**
     * 按主键取活动并校验：归属协会与登录一致、未删除。
     */
    private XhyCommitteeActivity getActivity(Integer shId, Long activityId, XhyPrincipal principal) {
        AssertUtils.notNull(activityId, "activityId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyCommitteeActivity activity = committeeActivityMapper.selectByPrimaryKey(activityId);
        AssertUtils.error(activity == null || Boolean.TRUE.equals(activity.getDeleted()), "活动不存在或已被删除");
        permissionChecker.assertSameShId(shId, activity.getShId());
        return activity;
    }

    /**
     * 业务侧数据范围：总会身份可操作全部专委会活动；分支机构身份只能操作 branch_id = 自身身份的活动。
     */
    private void assertActivityAuthority(XhyPrincipal principal, XhyCommitteeActivity activity) {
        if (permissionChecker.isHq(principal)) {
            return;
        }
        if (activity.getBranchId() == null || !activity.getBranchId().equals(principal.getAdminBranch())) {
            log.warn("专委会活动越权访问：activityId={}, branchId={}, adminBranch={}", activity.getId(), activity.getBranchId(), principal.getAdminBranch());
            throw new NoAuthorityException();
        }
    }

    /**
     * 实体 → 台账 VO（业务字段逐一赋值；branchName 不在此处查库 —— 列表由 list() 批量回填，
     * 详情页前端会按 branchId 兜底展示名称）。
     */
    private CommitteeActivityVo toActivityVo(XhyCommitteeActivity activity) {
        CommitteeActivityVo vo = new CommitteeActivityVo();
        vo.setId(activity.getId());
        vo.setTitle(activity.getTitle());
        vo.setTopicId(activity.getTopicId());
        // 已关联活动：详情页要显示「关联活动」入口（列表不需要该字段，列表 VO 由 XML 只填展示列）
        vo.setActivityId(activity.getActivityId());
        vo.setBranchId(activity.getBranchId());
        vo.setActivityTypeName(activity.getActivityTypeName());
        vo.setLeaderName(activity.getLeaderName());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setAddress(activity.getAddress());
        vo.setPlannedScale(activity.getPlannedScale());
        vo.setStageInstanceId(activity.getStageInstanceId());
        vo.setApplyUserId(activity.getApplyUserId());
        vo.setApplyUserName(activity.getApplyUserName());
        vo.setApplyTime(activity.getApplyTime());
        return vo;
    }

    /**
     * 在实例阶段条里按当前阶段id取阶段名（详情展示用，一次遍历，不查库）。
     */
    private String findStageName(StageInstanceDetailVo instanceDetail, Long currentStageId) {
        if (currentStageId == null || instanceDetail.getStages() == null) {
            return null;
        }
        for (StageInstanceDetailVo.StageNode node : instanceDetail.getStages()) {
            if (currentStageId.equals(node.getId())) {
                return node.getStageName();
            }
        }
        return null;
    }

    /**
     * 回填专委会名称（台账「专委会」列读 branchName，前端无回退逻辑，必须由服务端给出）：
     * 先收集本页 branchId，再按 id 批量查名称，最后在内存里按 id 对应回填。
     * <p>
     * 为什么这么写：① 禁止在列表循环里查库，改为「收集 id → 一次批量查」；
     * ② 分支集合规模不可控（本页虽只有几十条，但方法被复用于同一口径查询），统一走 BatchExecutor 分批，
     * 避免单次超长 IN 触发 range_optimizer_max_mem_size 退化为全表扫；
     * ③ 分支机构已删/查不到时留空，前端 el-table 显示 "—"。
     */
    private void fillBranchNames(Integer shId, List<CommitteeActivityVo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        // 归属为总会(0)/空的记录没有专委会名称（0 = 总会不限），不参与查询
        List<Integer> branchIds = list.stream().map(CommitteeActivityVo::getBranchId).filter(branchId -> branchId != null && branchId > HQ_BRANCH_ID).collect(Collectors.toList());
        if (branchIds.isEmpty()) {
            return;
        }
        // batchMap 内部保序去重并分批；传 log 时集合超阈值会打 warn（带来源调用栈）
        Map<Integer, String> branchNameMap = BatchExecutor.batchMap(log, branchIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> listBranchNamesByIds(shId, batch));
        for (CommitteeActivityVo vo : list) {
            vo.setBranchName(vo.getBranchId() == null ? null : branchNameMap.get(vo.getBranchId()));
        }
    }

    /**
     * 回填「待处理」份数（台账列表角标，bug8102 意见一）。
     * <p>
     * 口径按身份分：总会视角看**待确认**（提交记录 status=1，等总会处理）；
     * 分支机构视角看**已退回**（status=3，等专委会重提）。
     * 实现：收集本页实例 id → 一次批量统计 → 内存回填（禁止在列表循环里查库）；
     * 无待处理的实例计数为 0（前端只在 > 0 时显示红点角标）。
     */
    private void fillPendingCounts(Integer shId, List<CommitteeActivityVo> list, boolean isHq) {
        if (list == null || list.isEmpty()) {
            return;
        }
        // 实例可能为空（活动创建时实例异常）：这些行直接置 0，不参与批量查询
        List<Long> instanceIds = list.stream().map(CommitteeActivityVo::getStageInstanceId).filter(Objects::nonNull).collect(Collectors.toList());
        Integer pendingStatus = isHq ? StageTaskStatusEnum.PENDING.getKey() : StageTaskStatusEnum.REJECTED.getKey();
        Map<Long, Integer> pendingMap = instanceIds.isEmpty() ? Collections.emptyMap() : stageInstanceService.countPendingRecords(shId, instanceIds, pendingStatus);
        for (CommitteeActivityVo vo : list) {
            vo.setPendingCount(pendingMap.getOrDefault(vo.getStageInstanceId(), 0));
        }
    }

    /**
     * 按分支机构id集合批量取「分支id → 名称」映射（命名方法：调用点只看方法名就知道在查什么）。
     * 条件单次使用（简单等值），按硬规则 #3 直接内联、不抽 builder；只 select 两列（id + branch_name），
     * 避免把简介/标签等大字段读出来，且恒带 sh_id 与 deleted 条件。
     */
    private Map<Integer, String> listBranchNamesByIds(Integer shId, List<Integer> branchIds) {
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.selectProperties("id", "branchName");
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", branchIds);
        return chamberBranchMapper.selectByExample(example).stream().collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchName, (oldName, newName) -> oldName));
    }

    /**
     * 关键字去空白：空串按不传处理，避免 SQL 里拼出 LIKE '%%' 的全表匹配。
     */
    private String trimToNull(String keyword) {
        return CommonUtil.isBlank(keyword) ? null : keyword.trim();
    }
}
