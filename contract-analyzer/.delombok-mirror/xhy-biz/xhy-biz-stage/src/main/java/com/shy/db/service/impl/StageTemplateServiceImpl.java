package com.shy.db.service.impl;

import com.shy.common.annotation.Idempotent;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.AssertUtils;
import com.shy.db.bo.StageBo;
import com.shy.db.bo.StageTaskBo;
import com.shy.db.constant.StageDefaultTemplate;
import com.shy.db.dao.XhyStageMapper;
import com.shy.db.dao.XhyStageTaskMapper;
import com.shy.db.entity.XhyStage;
import com.shy.db.entity.XhyStageTask;
import com.shy.db.entity.XhyStaticFormField;
import com.shy.db.enums.StageBizTypeEnum;
import com.shy.db.service.FormService;
import com.shy.db.service.StagePermissionChecker;
import com.shy.db.service.StageQuerySupport;
import com.shy.db.service.StageTemplateService;
import com.shy.db.vo.StageInitResultVo;
import com.shy.db.vo.StageTaskVo;
import com.shy.db.vo.StageTemplateListVo;
import com.shy.db.vo.StageTemplateVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 通用阶段任务引擎-配置层实现：阶段/任务定义的查询与整单保存（阶段与任务同一事务一次提交）、
 * 初始化默认配置、删除阶段。
 * <p>
 * 事务边界：initDefault / saveStages / deleteStage 均为写事务，只做本地库写
 * （本进程内建表单、预置字段也算本地写），无 HTTP / Feign / 消息调用。
 */
@Service
public class StageTemplateServiceImpl implements StageTemplateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StageTemplateServiceImpl.class);
    /**
     * 任务表单的页面展现形式：1 常规排列（与既有表单创建口径一致；任务表单为"无页表单"，见 StageFormConstants）
     */
    private static final int PAGE_SHOW_STYLE = 1;
    @Resource
    private XhyStageMapper stageMapper;
    @Resource
    private XhyStageTaskMapper stageTaskMapper;
    @Resource
    private FormService formService;
    @Resource
    private StagePermissionChecker permissionChecker;
    /**
     * 命名查询小方法集中处（与执行层 StageInstanceServiceImpl 共用同一份实现）
     */
    @Resource
    private StageQuerySupport stageQuery;

    @Override
    public StageTemplateListVo getTemplateList(Integer shId, Integer bizType, Long configOwnerId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        assertShIdAndBizType(shId, bizType, principal);
        // 只读接口：不校验总会身份 —— 分支机构发起活动时要读配置定位申请表单
        StageTemplateListVo result = new StageTemplateListVo();
        List<XhyStage> stages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        if (stages.isEmpty()) {
            // 未初始化：stages 空 + initialized=false，前端据此展示"一键生成默认阶段与任务"空态
            return result;
        }
        // 一次取回全部阶段的任务，避免在阶段循环里查库
        Map<Long, List<XhyStageTask>> taskMap = stageQuery.getTasksByStageIds(shId, stages.stream().map(XhyStage::getId).collect(Collectors.toList()));
        // 一次取回全部任务表单的已配字段，判断"字段未配置"弱提示，避免逐任务查库
        Set<Long> configuredFormIds = findConfiguredFormIds(shId, taskMap);
        List<StageTemplateVo> stageVos = new ArrayList<>(stages.size());
        for (int i = 0; i < stages.size(); i++) {
            XhyStage stage = stages.get(i);
            StageTemplateVo vo = new StageTemplateVo();
            vo.setId(stage.getId());
            vo.setStageName(stage.getStageName());
            vo.setSort(stage.getSort());
            // 第一个阶段（sort 最小）即申请表单所在阶段
            vo.setApplyStage(i == 0);
            vo.setTasks(toTaskVos(stage.getId(), taskMap.getOrDefault(stage.getId(), Collections.emptyList()), configuredFormIds, i == 0));
            stageVos.add(vo);
        }
        result.setInitialized(true);
        result.setStages(stageVos);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Idempotent(uniqSufIdx = {0})
    public StageInitResultVo initDefault(Integer shId, Integer bizType, Long configOwnerId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        assertShIdAndBizType(shId, bizType, principal);
        // 初始化是总会的一次性配置动作
        permissionChecker.assertHq(principal);
        // 幂等：该配置归属下已有任何未删除阶段即拒绝，不做补齐、不做覆盖，避免半覆盖出脏数据
        AssertUtils.error(!stageQuery.getStagesByBizType(shId, bizType, configOwnerId).isEmpty(), "已存在阶段配置，不能重复初始化");
        List<StageDefaultTemplate.StageTemplate> templates = StageDefaultTemplate.of(bizType);
        AssertUtils.error(templates.isEmpty(), "该业务类型暂无默认模板，请联系系统管理员");
        StageInitResultVo result = new StageInitResultVo();
        Date now = new Date();
        for (StageDefaultTemplate.StageTemplate template : templates) {
            XhyStage stage = insertStage(shId, bizType, configOwnerId, template.getStageName(), template.getSort(), now);
            result.setStageCount(result.getStageCount() + 1);
            for (StageDefaultTemplate.StageTaskTemplate taskTemplate : template.getTasks()) {
                // 每个任务调 FormService 建一张专属表单，并把模板字段一起预置（手工新增任务不预置字段）
                Long formId = formService.initFormWithFields(shId, PAGE_SHOW_STYLE, taskTemplate.getTaskName(), taskTemplate.getFields());
                insertTask(shId, stage.getId(), formId, taskTemplate.getTaskName(), taskTemplate.getSort(), taskTemplate.isRequired(), taskTemplate.isMultiAble(), null, now);
                result.setTaskCount(result.getTaskCount() + 1);
                result.setFormCount(result.getFormCount() + 1);
                result.setFieldCount(result.getFieldCount() + countTemplateFields(taskTemplate.getFields()));
            }
        }
        log.info("通用阶段任务引擎初始化默认配置完成：shId={}, bizType={}, stageCount={}, taskCount={}, fieldCount={}", shId, bizType, result.getStageCount(), result.getTaskCount(), result.getFieldCount());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveStages(Integer shId, Integer bizType, Long configOwnerId, List<StageBo> stages) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        assertShIdAndBizType(shId, bizType, principal);
        permissionChecker.assertHq(principal);
        AssertUtils.error(stages == null || stages.isEmpty(), "阶段配置不能为空");
        // 任务清单校验放在落库之前：整单保存会连任务一起写，先校验避免"前面的阶段存了、后面的阶段校验失败"
        assertStageTasks(stages);
        // 整单保存只对账"本配置归属"下的旧阶段：同 bizType 下别的主题的阶段不能被本次保存误杀
        List<XhyStage> existStages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        Map<Long, XhyStage> existMap = existStages.stream().collect(Collectors.toMap(XhyStage::getId, e -> e));
        assertStageNameUnique(stages);
        Date now = new Date();
        // ordered 与入参 stages 同下标：阶段落库后按它对位取 id 保存任务（新增阶段此刻才拿到主键）
        List<XhyStage> ordered = new ArrayList<>(stages.size());
        List<XhyStage> updates = new ArrayList<>(stages.size());
        List<XhyStage> inserts = new ArrayList<>(3);
        for (int i = 0; i < stages.size(); i++) {
            StageBo bo = stages.get(i);
            // sort 缺省时按入参顺序补全，保证推进顺序稳定
            int sort = bo.getSort() == null ? i + 1 : bo.getSort();
            if (bo.getId() == null) {
                XhyStage created = buildStage(shId, bizType, configOwnerId, bo.getStageName(), sort, now);
                inserts.add(created);
                ordered.add(created);
                continue;
            }
            XhyStage exist = existMap.get(bo.getId());
            AssertUtils.error(exist == null, "阶段不存在或已被删除，请刷新后重试");
            exist.setStageName(bo.getStageName());
            exist.setSort(sort);
            exist.setUpdateTime(now);
            updates.add(exist);
            ordered.add(exist);
        }
        // 批量写：更新与新增分开一次提交，避免循环内逐条操作
        if (!updates.isEmpty()) {
            stageMapper.batchUpdateSelective(updates);
        }
        if (!inserts.isEmpty()) {
            inserts.forEach(stageMapper::insertSelective);
        }
        // 阶段与任务整单保存（配置页「保存配置」一个入口）：阶段先落库，再按对位 id 整单保存其任务清单。
        // 两段在同一事务里，既不会出现"阶段存了、任务丢了"，也不会有中途回读冲掉本地改动的机会。
        for (int i = 0; i < stages.size(); i++) {
            saveStageTasks(shId, ordered.get(i).getId(), stages.get(i).getTasks(), now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStage(Integer shId, Long stageId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        AssertUtils.notNull(stageId, "stageId");
        XhyStage stage = stageMapper.selectByPrimaryKey(stageId);
        assertStageOwned(stage, shId, principal);
        permissionChecker.assertHq(principal);
        // 一次取回阶段下全部任务，收集表单id后统一软删，避免循环里查库
        List<XhyStageTask> tasks = stageQuery.getTasksByStageId(shId, stageId);
        List<Long> formIds = tasks.stream().map(XhyStageTask::getFormId).filter(Objects::nonNull).collect(Collectors.toList());
        Date now = new Date();
        tasks.forEach(task -> {
            task.setDeleted(true);
            task.setUpdateTime(now);
        });
        if (!tasks.isEmpty()) {
            stageTaskMapper.batchUpdateSelective(tasks);
        }
        // 任务表单同事务软删（FormService.deleteForm 走 xhy_form 的逻辑删除；表单管理列表按 use_to in (2,3) 过滤，不会展示任务表单）
        formIds.forEach(formService::deleteForm);
        stage.setDeleted(true);
        stage.setUpdateTime(now);
        stageMapper.updateByPrimaryKeySelective(stage);
        log.info("通用阶段任务引擎删除阶段：shId={}, stageId={}, taskCount={}", shId, stageId, tasks.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Integer shId, Integer bizType, Long configOwnerId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        assertShIdAndBizType(shId, bizType, principal);
        permissionChecker.assertHq(principal);
        // 一次取回本配置归属下的全部阶段与任务（配置量级 ≤ 数十条），再分两批软删，避免循环里逐条写库
        List<XhyStage> stages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        if (stages.isEmpty()) {
            return;
        }
        List<Long> stageIds = stages.stream().map(XhyStage::getId).collect(Collectors.toList());
        Map<Long, List<XhyStageTask>> taskMap = stageQuery.getTasksByStageIds(shId, stageIds);
        List<XhyStageTask> tasks = taskMap.values().stream().flatMap(List::stream).collect(Collectors.toList());
        List<Long> formIds = tasks.stream().map(XhyStageTask::getFormId).filter(Objects::nonNull).collect(Collectors.toList());
        Date now = new Date();
        tasks.forEach(task -> {
            task.setDeleted(true);
            task.setUpdateTime(now);
        });
        if (!tasks.isEmpty()) {
            stageTaskMapper.batchUpdateSelective(tasks);
        }
        // 任务专属表单同事务软删（与 deleteStage 口径一致；FormService.deleteForm 走 xhy_form 逻辑删除）
        formIds.forEach(formService::deleteForm);
        stages.forEach(stage -> {
            stage.setDeleted(true);
            stage.setUpdateTime(now);
        });
        stageMapper.batchUpdateSelective(stages);
        log.info("通用阶段任务引擎删除整份配置：shId={}, bizType={}, configOwnerId={}, stageCount={}, taskCount={}", shId, bizType, configOwnerId, stages.size(), tasks.size());
    }

    /**
     * 整单保存某阶段的任务清单（私有实现，仅由「整单保存整张配置」{@link #saveStages} 调用）：
     * id 为空即新增任务（后端自动建一张专属空表单），入参未出现的旧任务连同其表单同事务软删。
     * <p>
     * 入参只有任务清单：阶段归属、租户与总会权限校验由调用方完成（整单保存里阶段刚由本方法所在事务写入，
     * 归属必然正确，故不再重复查库校验）。
     */
    private void saveStageTasks(Integer shId, Long stageId, List<StageTaskBo> tasks, Date now) {
        Map<Long, XhyStageTask> existMap = stageQuery.getTasksByStageId(shId, stageId).stream().collect(Collectors.toMap(XhyStageTask::getId, e -> e));
        List<XhyStageTask> updates = new ArrayList<>(tasks.size());
        List<XhyStageTask> inserts = new ArrayList<>(3);
        for (int i = 0; i < tasks.size(); i++) {
            StageTaskBo bo = tasks.get(i);
            // sort 缺省时按入参顺序补全
            int sort = bo.getSort() == null ? i + 1 : bo.getSort();
            if (bo.getId() == null) {
                // 新增任务时后端自动创建一张专属空表单（标题 = 任务名），字段由客户在字段配置页自配。
                // 与"一键初始化"口径一致：**不建页**（无页表单）—— 字段配置页是 with-page=false、没有页管理入口，
                // 建了页也无处维护；字段与答案的 page_id 统一按 0（读取端虚拟默认页 id 也是 0）。
                Long formId = formService.createForm(shId, PAGE_SHOW_STYLE, bo.getTaskName());
                inserts.add(buildTask(shId, stageId, formId, bo.getTaskName(), sort, bo.getRequired(), bo.getMultiAble(), bo.getProcessTemplateId(), now));
                continue;
            }
            XhyStageTask exist = existMap.get(bo.getId());
            AssertUtils.error(exist == null, "任务不存在或已被删除，请刷新后重试");
            exist.setTaskName(bo.getTaskName());
            exist.setProcessTemplateId(bo.getProcessTemplateId());
            exist.setRequired(bo.getRequired() == null || bo.getRequired());
            exist.setMultiAble(bo.getMultiAble() != null && bo.getMultiAble());
            exist.setSort(sort);
            exist.setUpdateTime(now);
            updates.add(exist);
        }
        if (!updates.isEmpty()) {
            stageTaskMapper.batchUpdateSelective(updates);
        }
        inserts.forEach(stageTaskMapper::insertSelective);
        softDeleteRemovedTasks(shId, existMap.keySet(), tasks, now);
    }

    /**
     * 整单保存语义：入参未出现的旧任务视为被删除 —— 同事务软删任务定义及其专属表单。
     */
    private void softDeleteRemovedTasks(Integer shId, Set<Long> existIds, List<StageTaskBo> tasks, Date now) {
        Set<Long> submittedIds = tasks.stream().map(StageTaskBo::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Long> removedIds = existIds.stream().filter(id -> !submittedIds.contains(id)).collect(Collectors.toList());
        if (removedIds.isEmpty()) {
            return;
        }
        // 一次按 id 集合取回待删任务，避免循环里逐条查库
        List<XhyStageTask> removed = stageQuery.getTasksByIds(shId, removedIds);
        if (removed.isEmpty()) {
            return;
        }
        removed.forEach(task -> {
            task.setDeleted(true);
            task.setUpdateTime(now);
        });
        stageTaskMapper.batchUpdateSelective(removed);
        removed.stream().map(XhyStageTask::getFormId).filter(Objects::nonNull).forEach(formService::deleteForm);
        log.info("通用阶段任务引擎整单保存删除任务：shId={}, removedCount={}", shId, removed.size());
    }

    // ==================== 私有工具方法 ====================
    /**
     * 多租户与业务类型校验：shId 必须与登录上下文一致，bizType 必须是已知枚举。
     */
    private void assertShIdAndBizType(Integer shId, Integer bizType, XhyPrincipal principal) {
        AssertUtils.notNull(shId, "shId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        AssertUtils.error(StageBizTypeEnum.getByKey(bizType) == null, "业务类型不合法");
    }

    /**
     * 阶段归属校验：按主键取到的阶段必须属于本协会且未删除。
     */
    private void assertStageOwned(XhyStage stage, Integer shId, XhyPrincipal principal) {
        AssertUtils.error(stage == null || Boolean.TRUE.equals(stage.getDeleted()), "阶段不存在或已被删除");
        permissionChecker.assertSameShId(shId, stage.getShId());
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), stage.getShId());
    }

    /**
     * 整单保存入参的任务校验（在落库之前调用，避免"前面的阶段已写入、后面的阶段才校验失败"）：
     * ① **每个阶段都必须带 tasks 字段**（可空数组 = 该阶段暂无任务；字段缺失直接报错，不静默跳过 ——
     *    否则调用方以为自己存了任务、实际后端什么都没做）；
     * ② 任务名必填。
     */
    private void assertStageTasks(List<StageBo> stages) {
        for (StageBo bo : stages) {
            AssertUtils.error(bo.getTasks() == null, "阶段【" + bo.getStageName() + "】的任务清单缺失，请刷新页面后重试");
            for (StageTaskBo task : bo.getTasks()) {
                AssertUtils.error(task == null || task.getTaskName() == null || task.getTaskName().trim().isEmpty(), "任务名称不能为空");
            }
        }
    }

    /**
     * 阶段名称在同一 shId + bizType 下不可重复（含本次提交内部的重名）。
     */
    private void assertStageNameUnique(List<StageBo> stages) {
        Set<String> names = new HashSet<>(stages.size());
        for (StageBo bo : stages) {
            AssertUtils.error(!names.add(bo.getStageName()), "阶段名称重复：" + bo.getStageName());
        }
    }

    /**
     * 取"已有启用字段"的表单 id 集合（一次批量查库），用于任务行的"字段未配置"弱提示。
     */
    private Set<Long> findConfiguredFormIds(Integer shId, Map<Long, List<XhyStageTask>> taskMap) {
        Set<Long> formIds = taskMap.values().stream().flatMap(List::stream).map(XhyStageTask::getFormId).filter(Objects::nonNull).collect(Collectors.toCollection(LinkedHashSet::new));
        if (formIds.isEmpty()) {
            return Collections.emptySet();
        }
        return formService.getFieldsByFormIds(shId, new ArrayList<>(formIds), true).stream().map(e -> e.getFormId()).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 任务定义 → 任务 VO（配置页形态：records 为空、标记申请表单）。
     */
    private List<StageTaskVo> toTaskVos(Long stageId, List<XhyStageTask> tasks, Set<Long> configuredFormIds, boolean firstStage) {
        List<StageTaskVo> vos = new ArrayList<>(tasks.size());
        for (int i = 0; i < tasks.size(); i++) {
            XhyStageTask task = tasks.get(i);
            StageTaskVo vo = new StageTaskVo();
            vo.setId(task.getId());
            vo.setTaskName(task.getTaskName());
            vo.setFormId(task.getFormId());
            vo.setProcessTemplateId(task.getProcessTemplateId());
            vo.setRequired(task.getRequired());
            vo.setMultiAble(task.getMultiAble());
            vo.setSubmitCount(0);
            vo.setSort(task.getSort());
            vo.setFieldConfigured(configuredFormIds.contains(task.getFormId()));
            // 申请表单 = 第一个阶段的第一张任务（本次查出的阶段/任务已按 sort 升序，取第 0 条即最小 sort）
            vo.setApplyTask(firstStage && i == 0);
            vos.add(vo);
        }
        return vos;
    }

    /**
     * 模板字段数统计（只统计有字段名的条目）。
     */
    private int countTemplateFields(List<XhyStaticFormField> fields) {
        if (fields == null) {
            return 0;
        }
        int count = 0;
        for (XhyStaticFormField field : fields) {
            if (field.getFieldName() != null && !field.getFieldName().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private XhyStage insertStage(Integer shId, Integer bizType, Long configOwnerId, String stageName, Integer sort, Date now) {
        XhyStage stage = buildStage(shId, bizType, configOwnerId, stageName, sort, now);
        stageMapper.insertSelective(stage);
        return stage;
    }

    private XhyStage buildStage(Integer shId, Integer bizType, Long configOwnerId, String stageName, Integer sort, Date now) {
        XhyStage stage = new XhyStage();
        stage.setShId(shId);
        stage.setBizType(bizType);
        // 配置归属落库：同 bizType 下多套配置靠它区分（null 归一成 0，与表默认值一致）
        stage.setConfigOwnerId(configOwnerId == null ? 0L : configOwnerId);
        stage.setStageName(stageName);
        stage.setSort(sort);
        stage.setDeleted(false);
        stage.setCreateTime(now);
        stage.setUpdateTime(now);
        return stage;
    }

    private void insertTask(Integer shId, Long stageId, Long formId, String taskName, Integer sort, boolean required, boolean multiAble, Long processTemplateId, Date now) {
        stageTaskMapper.insertSelective(buildTask(shId, stageId, formId, taskName, sort, required, multiAble, processTemplateId, now));
    }

    private XhyStageTask buildTask(Integer shId, Long stageId, Long formId, String taskName, Integer sort, Boolean required, Boolean multiAble, Long processTemplateId, Date now) {
        XhyStageTask task = new XhyStageTask();
        task.setShId(shId);
        task.setStageId(stageId);
        task.setTaskName(taskName);
        task.setFormId(formId);
        task.setProcessTemplateId(processTemplateId);
        // 必填默认 true（与表默认值一致）
        task.setRequired(required == null || required);
        task.setMultiAble(multiAble != null && multiAble);
        task.setSort(sort);
        task.setDeleted(false);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        return task;
    }
}
