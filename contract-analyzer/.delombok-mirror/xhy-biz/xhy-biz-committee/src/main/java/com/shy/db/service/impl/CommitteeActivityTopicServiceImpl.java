package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.CommitteeActivityTopicSaveBo;
import com.shy.db.dao.XhyCommitteeActivityMapper;
import com.shy.db.dao.XhyCommitteeActivityTopicMapper;
import com.shy.db.entity.XhyCommitteeActivityTopic;
import com.shy.db.enums.ActivityTypeEnum;
import com.shy.db.enums.StageBizTypeEnum;
import com.shy.db.service.ActivitySettingTemplateService;
import com.shy.db.service.CommitteeActivityTopicService;
import com.shy.db.service.StagePermissionChecker;
import com.shy.db.service.StageTemplateService;
import com.shy.db.support.ActivitySettingDefaults;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivitySettingTemplateVo;
import com.shy.db.vo.CommitteeActivityTopicDetailVo;
import com.shy.db.vo.CommitteeActivityTopicPageVo;
import com.shy.db.vo.CommitteeActivityTopicVo;
import com.shy.db.vo.StageTaskVo;
import com.shy.db.vo.StageTemplateListVo;
import com.shy.db.vo.StageTemplateVo;
import com.shy.db.vo.TopicApplyCountVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 专委会活动-申报主题业务层实现。
 * <p>
 * 核心口径（设计说明书 §1）：
 * ① 状态只有两态：0 已下线 / 1 已上线；**下线后分支机构完全看不到**（不看是否有申请记录）；
 * ② 分支机构的在途申请入口是「我的申请」，因此本层对台账详情/提交**不做**上下线校验，
 *    只有台账「发起」会走 {@link #assertTopicApplyable}；
 * ③ 申请表单由"第一个阶段的第一张任务"派生，主题表不存 form_id（避免两份事实来源）；
 * ④ 上线前校验阶段配置与申请表单字段已配好，避免分支点「发起」才报错。
 */
@Service
public class CommitteeActivityTopicServiceImpl implements CommitteeActivityTopicService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CommitteeActivityTopicServiceImpl.class);
    /**
     * 业务类型：1 专委会活动（通用枚举 StageBizTypeEnum）
     */
    private static final Integer BIZ_TYPE = StageBizTypeEnum.COMMITTEE_ACTIVITY.getKey();
    /**
     * 上下线：0 已下线 / 1 已上线（用包装类型，便于 .equals 比较且避免拆箱 NPE）
     */
    private static final Integer STATUS_OFFLINE = 0;
    private static final Integer STATUS_ONLINE = 1;
    @Resource
    private XhyCommitteeActivityTopicMapper topicMapper;
    @Resource
    private XhyCommitteeActivityMapper committeeActivityMapper;
    @Resource
    private StageTemplateService stageTemplateService;
    @Resource
    private StagePermissionChecker permissionChecker;
    @Resource
    private ActivitySettingTemplateService activitySettingTemplateService;

    @Override
    public CommitteeActivityTopicPageVo getTopicPage(Integer shId, String keyword, Integer publishStatus, int page, int size) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        boolean isHq = permissionChecker.isHq(principal);
        // 分支机构只可见已上线主题（下线即不可见，不看是否有申请记录）；总会可按状态筛选
        Integer statusFilter = isHq ? publishStatus : STATUS_ONLINE;
        ZPExample example = new ZPExample(XhyCommitteeActivityTopic.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (statusFilter != null) {
            example.and().andEqualTo("publishStatus", statusFilter);
        }
        if (!CommonUtil.isBlank(keyword)) {
            // 主题名模糊：租户内主题量级几十，知情取舍不走索引
            example.and().andLike("topicName", "%" + keyword.trim() + "%");
        }
        example.setOrderByClause(" create_time desc, id desc ");
        PageHelper.startPage(page, size);
        List<XhyCommitteeActivityTopic> topics = topicMapper.selectByExample(example);
        PageInfo<XhyCommitteeActivityTopic> pageInfo = PageInfo.of(topics);
        CommitteeActivityTopicPageVo vo = new CommitteeActivityTopicPageVo();
        vo.setTotal((int) pageInfo.getTotal());
        vo.setList(toTopicVos(shId, topics, isHq, principal));
        return vo;
    }

    @Override
    public CommitteeActivityTopicDetailVo getTopicDetail(Integer shId, Long topicId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyCommitteeActivityTopic topic = getTopic(shId, topicId, principal);
        boolean isHq = permissionChecker.isHq(principal);
        // 分支机构只能看已上线主题：下线后旧链接也拒绝（在途申请走「我的申请」，不依赖主题详情）
        if (!isHq && !STATUS_ONLINE.equals(topic.getPublishStatus())) {
            log.warn("分支机构访问已下线主题详情被拒：shId={}, topicId={}, branchId={}", shId, topicId, permissionChecker.currentBranchId(principal));
            throw new NoAuthorityException();
        }
        CommitteeActivityTopicDetailVo vo = new CommitteeActivityTopicDetailVo();
        vo.setId(topic.getId());
        vo.setTopicName(topic.getTopicName());
        vo.setPublishStatus(topic.getPublishStatus());
        vo.setPublishTime(topic.getPublishTime());
        vo.setDeadlineTime(topic.getDeadlineTime());
        // 编辑弹窗回显用：空表示未关联模板（发起活动走平台默认）
        vo.setSettingTemplateId(topic.getSettingTemplateId());
        vo.setCanApply(canApply(topic));
        // 申请数量：一次单主题统计（复用批量方法，口径只有一处）
        vo.setApplyCount(countApply(shId, topic.getId(), isHq ? null : permissionChecker.currentBranchId(principal), isHq));
        // 申请表单 = 第一个阶段的第一张任务（未初始化阶段配置时为空，前端据此提示先配阶段）
        StageTemplateListVo template = stageTemplateService.getTemplateList(shId, BIZ_TYPE, topic.getId());
        vo.setStageInitialized(template.isInitialized());
        StageTaskVo applyTask = firstApplyTask(template);
        if (applyTask != null) {
            vo.setApplyFormTaskId(applyTask.getId());
            vo.setApplyFormId(applyTask.getFormId());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(Integer shId, CommitteeActivityTopicSaveBo bo, Long userId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        permissionChecker.assertHq(principal);
        AssertUtils.notNull(bo, "入参");
        String topicName = CommonUtil.isBlank(bo.getTopicName()) ? "" : bo.getTopicName().trim();
        AssertUtils.error(CommonUtil.isBlank(topicName), "主题名称不能为空");
        Date now = new Date();
        // 关联的活动模板先校验：模板可能已被删除/换了类别，保存时就拦住，别等分支发起活动才报错
        assertSettingTemplateUsable(shId, bo.getSettingTemplateId());
        if (bo.getId() == null) {
            // 新增：默认下线，配好阶段与字段后再上线（上线时再校验配置完整性）
            assertTopicNameUnique(shId, topicName, null);
            XhyCommitteeActivityTopic topic = new XhyCommitteeActivityTopic();
            topic.setShId(shId);
            topic.setTopicName(topicName);
            topic.setPublishStatus(STATUS_OFFLINE);
            topic.setDeadlineTime(bo.getDeadlineTime());
            topic.setSettingTemplateId(bo.getSettingTemplateId());
            topic.setCreateUserId(userId);
            topic.setUpdateUserId(userId);
            topic.setDeleted(false);
            topic.setCreateTime(now);
            topic.setUpdateTime(now);
            topicMapper.insertSelective(topic);
            return topic.getId();
        }
        // 编辑：只改名称/截止时间/关联模板；状态走独立上下线接口，避免"保存时顺手发布"绕过上线前置校验
        XhyCommitteeActivityTopic exist = getTopic(shId, bo.getId(), principal);
        assertTopicNameUnique(shId, topicName, exist.getId());
        // 已上线主题的截止时间不能往回改到过去（否则保存完就立刻"已截止"，运营容易误操作）
        boolean deadlineInPast = bo.getDeadlineTime() != null && bo.getDeadlineTime().before(now);
        AssertUtils.error(STATUS_ONLINE.equals(exist.getPublishStatus()) && deadlineInPast, "截止时间不能早于当前时间");
        // 用显式 SET 更新：截止时间、关联模板都可能被**清空**，selective 更新会跳过 null 导致清不掉
        int updated = topicMapper.updateBasic(shId, exist.getId(), topicName, bo.getDeadlineTime(), bo.getSettingTemplateId(), userId, now);
        AssertUtils.error(updated == 0, "主题不存在或已被删除，请刷新后重试");
        return exist.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Integer shId, Long topicId, Integer publishStatus, Long userId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyCommitteeActivityTopic topic = getTopic(shId, topicId, principal);
        permissionChecker.assertHq(principal);
        AssertUtils.error(publishStatus == null || (!STATUS_ONLINE.equals(publishStatus) && !STATUS_OFFLINE.equals(publishStatus)), "上下线状态不合法");
        Date now = new Date();
        if (STATUS_ONLINE.equals(publishStatus)) {
            assertConfigReady(shId, topic);
        }
        XhyCommitteeActivityTopic update = new XhyCommitteeActivityTopic();
        update.setId(topic.getId());
        update.setPublishStatus(publishStatus);
        // 上线自动打点发布时间（重复上线刷新为最近一次上线时间）；下线保留上次发布时间
        if (STATUS_ONLINE.equals(publishStatus)) {
            update.setPublishTime(now);
        }
        update.setUpdateUserId(userId);
        update.setUpdateTime(now);
        topicMapper.updateByPrimaryKeySelective(update);
        log.info("专委会活动主题上下线：shId={}, topicId={}, publishStatus={}", shId, topicId, publishStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long topicId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyCommitteeActivityTopic topic = getTopic(shId, topicId, principal);
        permissionChecker.assertHq(principal);
        // 有申请记录的主题只能下线，不能删除：台账记录与阶段流实例都挂在主题上，删了会留孤儿数据
        // 删除拦截仍把草稿算进去：有未提交申请也不能删主题，避免留下挂在已删配置上的台账
        Integer applyCount = countApply(shId, topic.getId(), null, false);
        AssertUtils.error(applyCount != null && applyCount > 0, "该主题已有申请记录，只能下线");
        Date now = new Date();
        XhyCommitteeActivityTopic update = new XhyCommitteeActivityTopic();
        update.setId(topic.getId());
        update.setDeleted(true);
        update.setUpdateTime(now);
        topicMapper.updateByPrimaryKeySelective(update);
        // 同事务软删该主题的阶段配置（阶段 + 任务 + 任务专属表单）；主题已无申请记录，不会影响在途实例
        stageTemplateService.deleteTemplate(shId, BIZ_TYPE, topic.getId());
        log.info("专委会活动主题删除：shId={}, topicId={}", shId, topicId);
    }

    @Override
    public XhyCommitteeActivityTopic getTopicOfTenant(Integer shId, Long topicId) {
        return getTopic(shId, topicId, permissionChecker.currentPrincipal());
    }

    @Override
    public XhyCommitteeActivityTopic assertTopicApplyable(Integer shId, Long topicId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyCommitteeActivityTopic topic = getTopic(shId, topicId, principal);
        AssertUtils.error(!STATUS_ONLINE.equals(topic.getPublishStatus()), "该主题已下线，不能发起活动");
        AssertUtils.error(topic.getDeadlineTime() != null && topic.getDeadlineTime().before(new Date()), "该主题已过申报截止时间，不能发起活动");
        return topic;
    }

    // ==================== 内部方法 ====================
    /**
     * 取主题并校验：存在、未删除、属于本租户（shId 与登录上下文一致）。
     */
    private XhyCommitteeActivityTopic getTopic(Integer shId, Long topicId, XhyPrincipal principal) {
        AssertUtils.notNull(topicId, "topicId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyCommitteeActivityTopic topic = topicMapper.selectByPrimaryKey(topicId);
        AssertUtils.error(topic == null || Boolean.TRUE.equals(topic.getDeleted()), "主题不存在或已被删除");
        permissionChecker.assertSameShId(shId, topic.getShId());
        return topic;
    }

    /**
     * 主题名称同租户未删除范围内不可重复（editingId 非空时排除自身）。
     */
    private void assertTopicNameUnique(Integer shId, String topicName, Long editingId) {
        ZPExample example = new ZPExample(XhyCommitteeActivityTopic.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("topicName", topicName);
        if (editingId != null) {
            example.and().andNotEqualTo("id", editingId);
        }
        AssertUtils.error(!topicMapper.selectByExample(example).isEmpty(), "主题名称已存在");
    }

    /**
     * 校验主题可关联的活动模板：同协会未删除、属于总会、且不是考级活动。
     * <p>
     * 只允许挂总会模板：主题是总会配给分支机构用的，挂分支模板分支侧看不到也用不了；
     * 考级活动不能从台账发起（创建处会拒），挂上来只会让「发起」失败，故保存时直接拦掉。
     */
    private void assertSettingTemplateUsable(Integer shId, Integer settingTemplateId) {
        if (settingTemplateId == null) {
            // 选填：不关联 = 发起活动时用平台默认设置
            return;
        }
        ActivitySettingTemplateVo template = activitySettingTemplateService.getTemplateSnapshot(settingTemplateId, shId);
        AssertUtils.error(template == null, "关联的活动模板不存在或已删除，请重新选择");
        AssertUtils.error(!Objects.equals(template.getBelongType(), ActivitySettingDefaults.BELONG_HQ), "只能关联总会配置的活动模板");
        AssertUtils.error(Objects.equals(template.getActivityType(), ActivityTypeEnum.LEVEL_EXAMINATION.getType()), "考级活动不支持从台账发起，不能关联考级活动的模板");
    }

    /**
     * 上线前置校验：阶段配置已初始化 + 第一个阶段的第一张任务（= 申请表单）已配置字段。
     * 否则分支点「发起」才会报错，属于可提前拦截的体验问题。
     */
    private void assertConfigReady(Integer shId, XhyCommitteeActivityTopic topic) {
        StageTemplateListVo template = stageTemplateService.getTemplateList(shId, BIZ_TYPE, topic.getId());
        AssertUtils.error(!template.isInitialized(), "请先完成阶段任务与申请表单配置");
        StageTaskVo applyTask = firstApplyTask(template);
        AssertUtils.error(applyTask == null, "请先完成阶段任务与申请表单配置");
        AssertUtils.error(!Boolean.TRUE.equals(applyTask.getFieldConfigured()), "请先为申请表单配置字段");
    }

    /**
     * 申请表单 = 第一个阶段的第一张任务；未初始化/该阶段无任务时返回 null。
     */
    private StageTaskVo firstApplyTask(StageTemplateListVo template) {
        if (template == null || template.getStages() == null || template.getStages().isEmpty()) {
            return null;
        }
        StageTemplateVo firstStage = template.getStages().get(0);
        if (firstStage == null || firstStage.getTasks() == null || firstStage.getTasks().isEmpty()) {
            return null;
        }
        return firstStage.getTasks().get(0);
    }

    /**
     * 主题实体 → 列表 VO：申请数量用本页批量统计回填（禁止循环查库），canApply 后端算。
     */
    private List<CommitteeActivityTopicVo> toTopicVos(Integer shId, List<XhyCommitteeActivityTopic> topics, boolean isHq, XhyPrincipal principal) {
        List<CommitteeActivityTopicVo> list = new ArrayList<>(topics.size());
        if (topics.isEmpty()) {
            return list;
        }
        // 本页主题 id 一次批量统计申请数量：总会全量、分支只看本会
        List<Long> topicIds = topics.stream().map(XhyCommitteeActivityTopic::getId).collect(Collectors.toList());
        Integer scopeBranchId = isHq ? null : permissionChecker.currentBranchId(principal);
        // 总会的申请数量不含还没有任何正式提交的草稿；分支看本会时保留，和「我的申请」一致
        Map<Long, Integer> countMap = countApplyMap(shId, topicIds, scopeBranchId, isHq);
        for (XhyCommitteeActivityTopic topic : topics) {
            CommitteeActivityTopicVo vo = new CommitteeActivityTopicVo();
            vo.setId(topic.getId());
            vo.setTopicName(topic.getTopicName());
            vo.setPublishStatus(topic.getPublishStatus());
            vo.setPublishTime(topic.getPublishTime());
            vo.setDeadlineTime(topic.getDeadlineTime());
            vo.setSettingTemplateId(topic.getSettingTemplateId());
            vo.setApplyCount(countMap.getOrDefault(topic.getId(), 0));
            vo.setCanApply(canApply(topic));
            list.add(vo);
        }
        return list;
    }

    /**
     * 申请数量批量统计（一次查询、内存回填）：topicIds 为空时不发起查询。
     */
    private Map<Long, Integer> countApplyMap(Integer shId, List<Long> topicIds, Integer branchId, boolean excludeUnsubmitted) {
        if (topicIds == null || topicIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<TopicApplyCountVo> counts = committeeActivityMapper.countByTopicIds(shId, topicIds, branchId, excludeUnsubmitted);
        return counts.stream().collect(Collectors.toMap(TopicApplyCountVo::getTopicId, item -> item.getApplyCount() == null ? 0 : item.getApplyCount(), (oldValue, newValue) -> oldValue));
    }

    /**
     * 单个主题的申请数量（详情用；复用批量方法，避免第二套统计口径）。
     * excludeUnsubmitted 为 true 时不含还没有任何正式提交的台账。
     */
    private Integer countApply(Integer shId, Long topicId, Integer branchId, boolean excludeUnsubmitted) {
        return countApplyMap(shId, Collections.singletonList(topicId), branchId, excludeUnsubmitted).getOrDefault(topicId, 0);
    }

    /**
     * 是否可发起：已上线 且（未设截止时间 或 当前时间 ≤ 截止时间）。
     */
    private boolean canApply(XhyCommitteeActivityTopic topic) {
        return STATUS_ONLINE.equals(topic.getPublishStatus()) && (topic.getDeadlineTime() == null || !topic.getDeadlineTime().before(new Date()));
    }
}
