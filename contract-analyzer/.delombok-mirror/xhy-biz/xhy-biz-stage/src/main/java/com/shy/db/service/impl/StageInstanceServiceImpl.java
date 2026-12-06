package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.StageTaskDraftBo;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.enums.*;
import com.shy.db.service.FormService;
import com.shy.db.service.StageInstanceService;
import com.shy.db.service.StagePermissionChecker;
import com.shy.db.service.StageQuerySupport;
import com.shy.db.util.StageSyncComparer;
import com.shy.db.vo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用阶段任务引擎-执行层实现。
 * <p>
 * 核心口径（见设计说明书 §1 / §4）：
 * ① 快照：创建实例时把阶段与任务定义复制到实例表（并写溯源 ref_stage_id / ref_task_id），之后配置改动只对新实例生效；
 * ② 任务状态派生：存在待确认 → 待确认；否则存在已退回 → 已退回；否则有已确认 → 已确认；否则未提交；
 * ③ 推进判据只看必填任务：必填任务全部"已确认"才允许正常推进，存在缺口只能特批推进（记 action=5）；
 * ④ 幂等：确认/退回用条件更新（影响 0 行即提示状态已变更），提交前对实例任务行加锁防并发重复提交；
 * ⑤ 「同步未走到阶段」：只把**未来阶段**（sort &gt; 当前阶段 sort）及其快照任务按当前配置对齐（按 ref id，
 *    不做名字匹配），已过阶段与当前阶段绝不动；且只处理"该阶段下全部任务都没有提交记录"的**干净阶段** ——
 *    已有提交记录的未来阶段（典型是回退后重新进入视野）整段跳过并登记到出参 skipped。比对口径统一在
 *    {@link StageSyncComparer}（纯内存，不查库），预览/执行/在途统计三处共用同一套判定，
 *    跳过项不算变更，故"预览说无差异"与"执行不会再改"一致（幂等）。
 * <p>
 * 事务边界：写事务只含本地写（阶段引擎 7 张表 + 本进程内建表单/存答案），无 HTTP / Feign / 消息调用。
 */
@Service
public class StageInstanceServiceImpl implements StageInstanceService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StageInstanceServiceImpl.class);
    /**
     * 总会/不限归属
     */
    private static final int HQ_OWNER_BRANCH_ID = 0;
    /**
     * 同步留痕 content 的上限（xhy_stage_log.content 为 varchar(255)），超长截断防入库失败
     */
    private static final int SYNC_LOG_CONTENT_MAX_LENGTH = 255;
    /**
     * 差异预览的不可同步原因：实例已归档（前端只展示不提示，故不做异常）
     */
    private static final String SYNC_REASON_ARCHIVED = "已归档";
    /**
     * 差异预览的不可同步原因：未来阶段与当前配置无差异
     */
    private static final String SYNC_REASON_NO_DIFF = "无差异";
    /**
     * 差异预览的不可同步原因：无差异，但有阶段因已有提交记录被整段冻结（排障时区分"真没差异"与"被冻结"）
     */
    private static final String SYNC_REASON_NO_DIFF_FROZEN = "无差异（部分阶段已有提交记录，已冻结）";
    /**
     * 自动建表单时的展示样式（值 1 = **无页表单**，与阶段配置侧 {@code StageTemplateServiceImpl} 建任务表单同一口径）：
     * 任务表单没有"页管理"入口，建了页也无处维护，字段与答案的 page_id 统一按 0。
     */
    private static final int TASK_FORM_PAGE_SHOW_STYLE = 1;
    /**
     * 补充材料名称的最大长度（与 xhy_stage_instance_task_snapshot.task_name 列宽 64 一致，先拦在应用层而不是等入库报错）
     */
    private static final int SUPPLEMENT_TASK_NAME_MAX_LENGTH = 64;
    /**
     * 草稿记录的份号固定为 0：草稿不占「份」，只有提升为正式提交时才在任务行锁内分配真实份号（submit_count + 1）。
     * 用 0 而不是复用 1，是为了让"有几份已提交"从数据上就与草稿无关（份数永远看正式记录）。
     */
    private static final int DRAFT_SEQ = 0;
    @Resource
    private XhyStageInstanceMapper instanceMapper;
    @Resource
    private XhyStageInstanceStageSnapshotMapper instanceStageMapper;
    @Resource
    private XhyStageInstanceTaskSnapshotMapper instanceTaskMapper;
    @Resource
    private XhyStageTaskSubmitMapper taskSubmitMapper;
    @Resource
    private XhyStageLogMapper stageLogMapper;
    @Resource
    private FormService formService;
    @Resource
    private StagePermissionChecker permissionChecker;
    /**
     * 命名查询/条件更新小方法集中处（配置层与执行层共用；本类不再自己拼查询条件）
     */
    @Resource
    private StageQuerySupport stageQuery;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createInstance(Integer shId, Integer bizType, Long configOwnerId, Integer ownerBranchId, Long createUserId) {
        AssertUtils.notNull(shId, "shId");
        AssertUtils.notNull(bizType, "bizType");
        // 阶段定义按 sort 决定推进顺序；没有配置时直接拒绝，避免落一个跑不动的空实例。
        // 必须按配置归属取：同一 bizType 下每个主题一套配置，取错了快照就是别人家的阶段
        List<XhyStage> stages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        AssertUtils.error(stages.isEmpty(), "尚未初始化阶段配置，请联系总会管理员");
        Map<Long, List<XhyStageTask>> taskMap = stageQuery.getTasksByStageIds(shId, stages.stream().map(XhyStage::getId).collect(Collectors.toList()));
        Date now = new Date();
        XhyStageInstance instance = buildInstance(shId, bizType, configOwnerId, ownerBranchId, createUserId, now);
        // 实例与"当前阶段"互相引用（实例.current_stage_id → 阶段快照.id；阶段快照.instance_id → 实例.id），
        // 两列都是 NOT NULL，所以只能**先给实例预分配 id**，才能按"① 阶段快照 → ② 实例本体 → ③ 任务快照"一次到位；
        // 若先插实例，会直接报 Field 'current_stage_id' doesn't have a default value（发起活动联调踩过）。
        // 另：id 由应用预分配，故最后 return 用局部变量而不是 instance.getId()，不依赖驱动 generatedKeys 回填。
        Long instanceId = SequenceUtils.getLongSequence();
        instance.setId(instanceId);
        // ① 先按定义顺序生成阶段快照（第一个阶段进行中），instance_id 用上面预分配的实例 id
        List<XhyStageInstanceStageSnapshot> instanceStages = new ArrayList<>(stages.size());
        for (int i = 0; i < stages.size(); i++) {
            XhyStage stage = stages.get(i);
            XhyStageInstanceStageSnapshot instanceStage = buildInstanceStage(instance, stage, i == 0, now);
            instanceStages.add(instanceStage);
            instanceStageMapper.insertSelective(instanceStage);
        }
        // ② 再插实例本体：current_stage_id / current_sort 与实例一次落库，不再回写（回写需要该列可空）
        XhyStageInstanceStageSnapshot first = instanceStages.get(0);
        instance.setCurrentStageId(first.getId());
        instance.setCurrentSort(first.getSort());
        instanceMapper.insertSelective(instance);
        // ③ 任务快照依赖阶段快照 id，最后批量落库
        List<XhyStageInstanceTaskSnapshot> instanceTasks = buildInstanceTasks(instance, instanceStages, stages, taskMap, now);
        if (!instanceTasks.isEmpty()) {
            instanceTaskMapper.batchInsertSelective(instanceTasks);
        }
        return instanceId;
    }

    @Override
    public StageInstanceDetailVo getInstanceDetail(Integer shId, Long instanceId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        List<XhyStageInstanceStageSnapshot> stages = stageQuery.getInstanceStageSnapshots(shId, instanceId);
        Map<Long, List<XhyStageInstanceTaskSnapshot>> taskMap = stageQuery.getInstanceTasks(shId, instanceId, null).stream().collect(Collectors.groupingBy(XhyStageInstanceTaskSnapshot::getInstanceStageId));
        StageInstanceDetailVo vo = new StageInstanceDetailVo();
        vo.setInstance(toInstanceVo(instance));
        List<StageInstanceDetailVo.StageNode> nodes = new ArrayList<>(stages.size());
        for (XhyStageInstanceStageSnapshot stage : stages) {
            nodes.add(toStageNode(stage, taskMap.getOrDefault(stage.getId(), Collections.emptyList())));
        }
        vo.setStages(nodes);
        return vo;
    }

    @Override
    public List<StageTaskVo> getStageTaskList(Integer shId, Long instanceId, Long instanceStageId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        getInstance(shId, instanceId, principal);
        AssertUtils.notNull(instanceStageId, "instanceStageId");
        List<XhyStageInstanceTaskSnapshot> tasks = stageQuery.getInstanceTasks(shId, instanceId, instanceStageId);
        if (tasks.isEmpty()) {
            return Collections.emptyList();
        }
        // 一次取回该阶段全部提交记录与草稿并按任务分组，避免循环里逐任务查库
        List<Long> taskIds = tasks.stream().map(XhyStageInstanceTaskSnapshot::getId).collect(Collectors.toList());
        Map<Long, List<XhyStageTaskSubmit>> recordMap = stageQuery.getSubmitRecordsByInstanceTasks(shId, instanceId, taskIds);
        Map<Long, XhyStageTaskSubmit> draftMap = stageQuery.getDraftRecordsByInstanceTasks(shId, instanceId, taskIds);
        return toInstanceTaskVos(tasks, recordMap, draftMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StageTaskSubmitVo submitTask(Integer shId, Long instanceTaskId, Long recordId, String remark, List<FormPageBo> pages, Long userId, String userName) {
        AssertUtils.notNull(instanceTaskId, "instanceTaskId");
        // 提交说明改为选填：为空落 NULL（列表处按表格空值展示），非空去首尾空格
        String submitRemark = trimToNull(remark);
        AssertUtils.error(pages == null || pages.isEmpty(), "表单答案不能为空");
        LockedTask locked = lockTaskForWrite(shId, instanceTaskId);
        XhyStageInstanceTaskSnapshot task = locked.getTask();
        XhyStageInstance instance = locked.getInstance();
        Date now = new Date();
        // 前置校验（租户/在途/权限/当前阶段/阶段进行中/流程任务）全部共用，只有"写记录"这段按入参分三种：
        // ① recordId 为空 = 新增一份（原路径，写记录行为一字未改）；
        // ② recordId 指向草稿(status=-1) = 把草稿提升为正式提交（占一份，seq = 已交份数 + 1）；
        // ③ recordId 指向被退回的份(status=3) = 重提，复用原记录、seq 与 submit_count 都不变 ——
        //    否则单份任务被退回后再交会新增第 2 份（任务显示"已提交 2 份"，还永久留一条已退回的僵尸份）。
        XhyStageTaskSubmit record = loadSubmitRecordForWrite(shId, task, recordId);
        boolean resubmit = record != null && StageTaskStatusEnum.REJECTED.getKey().equals(record.getStatus());
        boolean promoteDraft = record != null && StageTaskStatusEnum.DRAFT.getKey().equals(record.getStatus());
        if (record != null) {
            // 已提交(待确认/已确认)的份不能从这里再写，避免把别人的记录改个状态就"重交"
            AssertUtils.error(!resubmit && !promoteDraft, "该提交记录状态已变更，请刷新后重试");
        }
        // 提交前校验（重提传 resubmit=true：复用被退回的那一份、不产生新份，故跳过"单份已确认"这条）
        assertTaskSubmitAble(task, resubmit);
        Long writtenRecordId;
        Integer seq;
        String actionText;
        if (record == null) {
            XhyStageTaskSubmit created = submitNewRecord(shId, task, submitRemark, userId, userName, now);
            writtenRecordId = created.getId();
            seq = created.getSeq();
            actionText = "提交";
        } else if (promoteDraft) {
            seq = (task.getSubmitCount() == null ? 0 : task.getSubmitCount()) + 1;
            // 条件更新 -1 → 1：并发/重复点击影响 0 行，由调用方提示刷新重试
            AssertUtils.error(stageQuery.updateDraftToSubmitted(shId, record.getId(), seq, submitRemark, userId, userName, now) == 0, "该草稿状态已变更，请刷新后重试");
            writtenRecordId = record.getId();
            actionText = "提交";
        } else {
            XhyStageTaskSubmit resubmitted = resubmitRejectedRecord(shId, task, record.getId(), submitRemark, userId, userName, now);
            writtenRecordId = resubmitted.getId();
            seq = resubmitted.getSeq();
            actionText = "重提";
        }
        // 答案按"任务表单 formId + 记录 id"落库：与任务/份数天然隔离，不会互相覆盖。
        // 草稿期间可能删过字段或份，提升前必须按 (recordId, formId) 先清旧答案，否则新旧答案行会混在一起；
        // 重提的清理由 resubmitRejectedRecord 内部完成；新增一份没有旧答案，不必清。
        if (promoteDraft) {
            formService.deleteAnswer(writtenRecordId, task.getFormId());
        }
        saveFormAnswers(shId, task, writtenRecordId, pages, userId);
        // 新增一份与草稿提升都会让份数 +1；重提复用原份，submit_count 保持不变（不能碰）
        if (!resubmit) {
            task.setSubmitCount(seq);
        }
        task.setUpdateTime(now);
        task.setStatus(deriveTaskStatus(shId, task));
        instanceTaskMapper.updateByPrimaryKeySelective(task);
        // 留痕动作沿用 action=1 提交任务（重提也是"交任务"），内容区分"提交/重提"
        String content = String.format("%s《%s》第%d份", actionText, task.getTaskName(), seq);
        insertLog(instance, task.getInstanceStageId(), StageActionEnum.SUBMIT_TASK, content, submitRemark, userId, userName, now);
        StageTaskSubmitVo result = new StageTaskSubmitVo();
        result.setRecordId(writtenRecordId);
        result.setSeq(seq);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveTaskDraft(Integer shId, StageTaskDraftBo bo, Long userId, String userName) {
        AssertUtils.notNull(bo.getInstanceTaskId(), "instanceTaskId");
        AssertUtils.error(bo.getPages() == null || bo.getPages().isEmpty(), "表单答案不能为空");
        // 与提交共用同一套前置校验 + 同一把任务行锁：保证"存草稿 / 提交"在同一任务上串行
        XhyStageInstanceTaskSnapshot task = lockTaskForWrite(shId, bo.getInstanceTaskId()).getTask();
        Date now = new Date();
        String remark = trimToNull(bo.getRemark());
        // 每个表单只有一份草稿：有则覆盖、无则新建（覆盖式保存，后保存者为准）
        XhyStageTaskSubmit draft = stageQuery.getDraftRecord(shId, task.getId());
        if (draft == null) {
            draft = new XhyStageTaskSubmit();
            draft.setShId(shId);
            draft.setInstanceId(task.getInstanceId());
            draft.setInstanceTaskId(task.getId());
            // seq 固定 0：草稿不占份，提升为正式提交时才分配真实份号
            draft.setSeq(DRAFT_SEQ);
            draft.setRemark(remark);
            draft.setSubmitUserId(userId);
            draft.setSubmitUserName(userName);
            // 草稿没有"提交时间"，保存时间统一看 update_time
            draft.setSubmitTime(null);
            draft.setStatus(StageTaskStatusEnum.DRAFT.getKey());
            draft.setDeleted(false);
            draft.setCreateTime(now);
            draft.setUpdateTime(now);
            taskSubmitMapper.insertSelective(draft);
        } else {
            // 覆盖保存：刷新提交说明、保存人与保存时间（保存人同步为本次操作人，与"最后保存者为准"一致）
            draft.setRemark(remark);
            draft.setSubmitUserId(userId);
            draft.setSubmitUserName(userName);
            draft.setUpdateTime(now);
            taskSubmitMapper.updateByPrimaryKeySelective(draft);
        }
        // 答案先清后落：草稿反复保存时用户可能删掉字段/份，只覆写会残留旧答案行
        formService.deleteAnswer(draft.getId(), task.getFormId());
        saveFormAnswers(shId, task, draft.getId(), bo.getPages(), userId);
        return draft.getId();
    }

    @Override
    public StageTaskDraftVo getTaskDraft(Integer shId, Long instanceTaskId) {
        AssertUtils.notNull(instanceTaskId, "instanceTaskId");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyStageInstanceTaskSnapshot task = getInstanceTask(shId, instanceTaskId);
        // 归属校验：草稿跟随实例，只能看自己有权查看的实例下的草稿
        getInstance(shId, task.getInstanceId(), principal);
        XhyStageTaskSubmit draft = stageQuery.getDraftRecord(shId, instanceTaskId);
        return draft == null ? null : toDraftVo(draft);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTaskDraft(Integer shId, Long instanceTaskId) {
        AssertUtils.notNull(instanceTaskId, "instanceTaskId");
        XhyStageInstanceTaskSnapshot task = lockTaskForWrite(shId, instanceTaskId).getTask();
        XhyStageTaskSubmit draft = stageQuery.getDraftRecord(shId, instanceTaskId);
        if (draft == null) {
            // 幂等：没有草稿直接返回，不报错（前端"清空重填"连点不会失败）
            return;
        }
        AssertUtils.error(stageQuery.softDeleteDraft(shId, draft.getId()) == 0, "草稿状态已变更，请刷新后重试");
        formService.deleteAnswer(draft.getId(), task.getFormId());
    }

    /**
     * 新增一份提交记录（recordId 为空时的原路径，行为与改动前完全一致）：
     * seq = 已提交份数 + 1（实例任务行已加锁，取值与写入在同一事务内一致），状态落"待确认"。
     */
    private XhyStageTaskSubmit submitNewRecord(Integer shId, XhyStageInstanceTaskSnapshot task, String remark, Long userId, String userName, Date now) {
        XhyStageTaskSubmit record = new XhyStageTaskSubmit();
        record.setShId(shId);
        record.setInstanceId(task.getInstanceId());
        record.setInstanceTaskId(task.getId());
        record.setSeq((task.getSubmitCount() == null ? 0 : task.getSubmitCount()) + 1);
        record.setRemark(remark);
        record.setSubmitUserId(userId);
        record.setSubmitUserName(userName);
        record.setSubmitTime(now);
        record.setStatus(StageTaskStatusEnum.PENDING.getKey());
        record.setDeleted(false);
        record.setCreateTime(now);
        record.setUpdateTime(now);
        taskSubmitMapper.insertSelective(record);
        return record;
    }

    /**
     * 重提被退回的那一份：复用原记录（**不新增行、seq 与 submit_count 都不变**），
     * 把该份从"已退回"改回"待确认"，并清空上一轮的确认人/确认时间/确认意见
     * （否则新提交上还挂着上一次的退回原因，客户会看糊涂）。
     * <p>
     * 答案**先清后落**：旧答案必须按 (recordId, formId) 先清掉，否则新答案会与旧答案行混在一起
     * （改过的字段出现两份、删掉的字段仍留着）；FormService.deleteAnswer 会一并处理子表单答案并恢复选项计数。
     */
    private XhyStageTaskSubmit resubmitRejectedRecord(Integer shId, XhyStageInstanceTaskSnapshot task, Long recordId, String remark, Long userId, String userName, Date now) {
        // 归属校验：记录必须存在、未删除，且 sh_id 与 instance_task_id 都属于本次提交的这个任务（防越权重提别人的份）
        XhyStageTaskSubmit record = taskSubmitMapper.selectByPrimaryKey(recordId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()) || !shId.equals(record.getShId()) || !task.getId().equals(record.getInstanceTaskId()), "提交记录不存在，请刷新后重试");
        // 只有"已退回"的份可以重提：待确认（重复点击）与已确认（应先走退回）都不允许
        AssertUtils.error(!StageTaskStatusEnum.REJECTED.getKey().equals(record.getStatus()), "只有被退回的份可以重提");
        // 条件更新 status=3 → 1，同时写新提交说明/提交时间/提交人并清空确认信息：并发/重复点击时 0 行，提示刷新重试
        AssertUtils.error(stageQuery.updateRecordResubmitted(shId, record.getId(), remark, userId, userName, now) == 0, "该任务状态已变更，请刷新后重试");
        // 答案先清后落：清掉旧答案（含子表单答案、选项计数恢复），随后由调用方统一 saveFormAnswers 落新答案
        formService.deleteAnswer(record.getId(), task.getFormId());
        // 回填内存对象供留痕/返回值使用（状态与时间已由上面的条件更新落库，不再重复写库）
        record.setRemark(remark);
        record.setSubmitUserId(userId);
        record.setSubmitUserName(userName);
        record.setSubmitTime(now);
        record.setStatus(StageTaskStatusEnum.PENDING.getKey());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmTask(Integer shId, Long recordId, String confirmRemark, Long userId, String userName) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        // 确认/退回是总会的动作
        permissionChecker.assertHq(principal);
        XhyStageTaskSubmit record = getRecordForConfirm(shId, recordId, principal);
        Date now = new Date();
        // 条件更新 status=1 → 2：重复点击/并发时影响 0 行，提示刷新重试，保证幂等
        AssertUtils.error(stageQuery.updateRecordConfirmed(shId, record.getId(), userId, userName, now, confirmRemark) == 0, "该任务状态已变更，请刷新后重试");
        refreshTaskStatus(shId, record, now);
        XhyStageInstanceTaskSnapshot task = getInstanceTask(shId, record.getInstanceTaskId());
        insertLog(getInstance(shId, record.getInstanceId(), principal), task.getInstanceStageId(), StageActionEnum.CONFIRM_TASK, String.format("确认《%s》第%d份", task.getTaskName(), record.getSeq()), confirmRemark, userId, userName, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTask(Integer shId, Long recordId, String confirmRemark, Long userId, String userName) {
        AssertUtils.notBlank(confirmRemark, "退回原因");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertHq(principal);
        XhyStageTaskSubmit record = getRecordForConfirm(shId, recordId, principal);
        Date now = new Date();
        // 条件更新 status=1 → 3：语义同确认（0 行即"状态已变更"），退回原因必填
        AssertUtils.error(stageQuery.updateRecordRejected(shId, record.getId(), userId, userName, now, confirmRemark) == 0, "该任务状态已变更，请刷新后重试");
        refreshTaskStatus(shId, record, now);
        XhyStageInstanceTaskSnapshot task = getInstanceTask(shId, record.getInstanceTaskId());
        insertLog(getInstance(shId, record.getInstanceId(), principal), task.getInstanceStageId(), StageActionEnum.REJECT_TASK, String.format("退回《%s》第%d份", task.getTaskName(), record.getSeq()), confirmRemark, userId, userName, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void advanceStage(Integer shId, Long instanceId, Integer advanceType, String remark, Long userId, String userName) {
        AssertUtils.notBlank(remark, "推进说明");
        StageAdvanceTypeEnum advance = StageAdvanceTypeEnum.getByKey(advanceType);
        AssertUtils.error(advance == null, "推进方式不合法");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertHq(principal);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        permissionChecker.assertInstanceRunning(instance.getState());
        // 推进判据只在后端算：必填任务全部"已确认"才允许正常推进，有缺口只能特批推进
        List<XhyStageInstanceStageSnapshot> stages = stageQuery.getInstanceStageSnapshots(shId, instanceId);
        int currentIndex = indexOfStage(stages, instance.getCurrentStageId());
        AssertUtils.error(currentIndex < 0, "当前阶段异常，请刷新后重试");
        boolean requiredAllDone = isRequiredAllConfirmed(shId, instanceId, instance.getCurrentStageId());
        if (StageAdvanceTypeEnum.NORMAL.equals(advance)) {
            AssertUtils.error(!requiredAllDone, "必填任务未齐，请走特批推进");
        } else {
            // 特批推进只用于有缺口的场景，缺口已补时不允许再走特批（保证流水语义准确）
            AssertUtils.error(requiredAllDone, "必填任务已齐，请走正常推进");
        }
        AssertUtils.error(currentIndex >= stages.size() - 1, "已是最后一个阶段，请点击完成");
        Date now = new Date();
        XhyStageInstanceStageSnapshot current = stages.get(currentIndex);
        current.setStatus(StageStageStatusEnum.FINISHED.getKey());
        current.setEndTime(now);
        current.setUpdateTime(now);
        XhyStageInstanceStageSnapshot next = stages.get(currentIndex + 1);
        next.setStatus(StageStageStatusEnum.RUNNING.getKey());
        next.setStartTime(now);
        next.setUpdateTime(now);
        instanceStageMapper.batchUpdateSelective(Arrays.asList(current, next));
        instance.setCurrentStageId(next.getId());
        instance.setCurrentSort(next.getSort());
        instance.setUpdateTime(now);
        instanceMapper.updateByPrimaryKeySelective(instance);
        // 正常推进记 action=4，特批推进记 action=5（推进说明必填，留痕可追溯）
        StageActionEnum action = StageAdvanceTypeEnum.SPECIAL.equals(advance) ? StageActionEnum.SPECIAL_ADVANCE_STAGE : StageActionEnum.ADVANCE_STAGE;
        insertLog(instance, next.getId(), action, String.format("%s：%s → %s", action.getDesc(), current.getStageName(), next.getStageName()), remark, userId, userName, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackStage(Integer shId, Long instanceId, String remark, Long userId, String userName) {
        AssertUtils.notBlank(remark, "回退说明");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertHq(principal);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        permissionChecker.assertInstanceRunning(instance.getState());
        List<XhyStageInstanceStageSnapshot> stages = stageQuery.getInstanceStageSnapshots(shId, instanceId);
        int currentIndex = indexOfStage(stages, instance.getCurrentStageId());
        AssertUtils.error(currentIndex <= 0, "已在第一个阶段，无法回退");
        Date now = new Date();
        XhyStageInstanceStageSnapshot current = stages.get(currentIndex);
        // 当前阶段回到"未开始"并清掉进入时间：必须用 updateByPrimaryKeySelective 逐条更新，
        // 因为 batchUpdateSelective 会跳过 null 列（组装的 set 子句忽略空值），置空 start_time 只有这条路径能落库
        current.setStatus(StageStageStatusEnum.NOT_STARTED.getKey());
        current.setStartTime(null);
        current.setUpdateTime(now);
        instanceStageMapper.updateByPrimaryKeySelective(current);
        XhyStageInstanceStageSnapshot previous = stages.get(currentIndex - 1);
        previous.setStatus(StageStageStatusEnum.RUNNING.getKey());
        previous.setEndTime(null);
        previous.setUpdateTime(now);
        instanceStageMapper.updateByPrimaryKeySelective(previous);
        instance.setCurrentStageId(previous.getId());
        instance.setCurrentSort(previous.getSort());
        instance.setUpdateTime(now);
        instanceMapper.updateByPrimaryKeySelective(instance);
        // 任务状态不重置：已确认/待确认的记录保持原样，重新进入上一阶段后可直接继续
        insertLog(instance, previous.getId(), StageActionEnum.ROLLBACK_STAGE, String.format("回退阶段：%s → %s", current.getStageName(), previous.getStageName()), remark, userId, userName, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishInstance(Integer shId, Long instanceId, String remark, Long userId, String userName) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertHq(principal);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        permissionChecker.assertInstanceRunning(instance.getState());
        List<XhyStageInstanceStageSnapshot> stages = stageQuery.getInstanceStageSnapshots(shId, instanceId);
        int currentIndex = indexOfStage(stages, instance.getCurrentStageId());
        AssertUtils.error(currentIndex < 0, "当前阶段异常，请刷新后重试");
        // 只有最后一个阶段才能完成归档
        AssertUtils.error(currentIndex != stages.size() - 1, "当前不是最后一个阶段，不能完成归档");
        Date now = new Date();
        XhyStageInstanceStageSnapshot last = stages.get(currentIndex);
        last.setStatus(StageStageStatusEnum.FINISHED.getKey());
        last.setEndTime(now);
        last.setUpdateTime(now);
        instanceStageMapper.updateByPrimaryKeySelective(last);
        // state=2 后所有提交/推进都会被拒绝（业务侧即"已归档"）
        instance.setState(StageInstanceStateEnum.FINISHED.getKey());
        instance.setEndTime(now);
        instance.setUpdateTime(now);
        instanceMapper.updateByPrimaryKeySelective(instance);
        insertLog(instance, last.getId(), StageActionEnum.FINISH, String.format("完成归档：%s", last.getStageName()), remark, userId, userName, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInstance(Integer shId, Long instanceId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        // 归属校验：分支机构身份只能删自己归属的实例（owner_branch_id 与登录身份一致）；总会身份可删任意
        if (!permissionChecker.isHq(principal)) {
            boolean owned = instance.getOwnerBranchId() != null && instance.getOwnerBranchId() > HQ_OWNER_BRANCH_ID && instance.getOwnerBranchId().equals(principal.getAdminBranch());
            if (!owned) {
                log.warn("阶段任务引擎越权删除实例：instanceId={}, ownerBranchId={}, adminBranch={}", instanceId, instance.getOwnerBranchId(), principal.getAdminBranch());
                throw new NoAuthorityException();
            }
        }
        // 只软删主表：子表（阶段/任务/记录/留痕）不级联删，查询恒带 instance_id，主表软删后不再可见
        Date now = new Date();
        XhyStageInstance update = new XhyStageInstance();
        update.setId(instance.getId());
        update.setDeleted(true);
        update.setUpdateTime(now);
        instanceMapper.updateByPrimaryKeySelective(update);
        log.info("阶段任务引擎删除实例：shId={}, instanceId={}", shId, instanceId);
    }

    // ==================== 补充材料（分支机构自建的实例级临时任务，设计说明书 §12） ====================
    @Override
    @Transactional(rollbackFor = Exception.class)
    public StageSupplementTaskVo createSupplementTask(Integer shId, Long instanceId, String taskName, Long userId, String userName) {
        AssertUtils.notNull(instanceId, "instanceId");
        // 材料名称必填：先 trim 再判空（避免一串空格当名字落库，名字同时是表单标题）；
        // 长度先按列宽 64 拦在应用层，不让它跑到 SQL 才报错。
        // 这里用 error + 完整文案（不用 notBlank：notBlank 会拼成"xx不能为空"），文案按设计说明书定稿
        String name = taskName == null ? "" : taskName.trim();
        AssertUtils.error(name.isEmpty(), "请填写材料名称");
        AssertUtils.error(name.length() > SUPPLEMENT_TASK_NAME_MAX_LENGTH, "材料名称过长");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        // 前置①实例在途；②创建人必须是该实例的归属方（与提交任务同一套归属判定）
        permissionChecker.assertInstanceRunning(instance.getState());
        permissionChecker.assertSubmitAuthority(principal, instance.getOwnerBranchId());
        // 前置③仅分支机构可建：§12.1 —— 入口只给归属分支机构，总会**不提供创建能力**（需求方口径：总会只看/审核，
        // 不需要自己建）。assertSubmitAuthority 对总会一律放行（那是"提交任务/代录"的口径），故必须再硬拦一道，
        // 否则总会身份能在分支机构归属的实例上自建材料，与"仅该实例归属分支机构可创建"不一致。
        // 位置放在归属校验之后：非归属分支机构先得到统一的越权响应，只有总会才走到这条明确文案。
        AssertUtils.error(permissionChecker.isHq(principal), "补充材料由分支机构自行补充");
        // 前置④挂在"创建时所在阶段"= 实例当前阶段，且该阶段进行中（未开始/已完成的阶段不允许再建材料）
        XhyStageInstanceStageSnapshot instanceStage = getInstanceStage(shId, instance.getCurrentStageId());
        permissionChecker.assertStageRunning(instanceStage.getStatus());
        Date now = new Date();
        // 两步交互的第一步：先建任务 + 一张空表单（标题 = 材料名称），字段由客户随后在字段配置页自配
        Long formId = formService.createForm(shId, TASK_FORM_PAGE_SHOW_STYLE, name);
        XhyStageInstanceTaskSnapshot task = buildSupplementTask(shId, instance, instanceStage, formId, name, now);
        instanceTaskMapper.insertSelective(task);
        // 留痕（与建任务同事务）：action=9 新增补充材料，content 用文档定稿文案「新增补充材料《X》」
        insertLog(instance, instanceStage.getId(), StageActionEnum.ADD_SUPPLEMENT_TASK, String.format("新增补充材料《%s》", name), null, userId, userName, now);
        log.info("阶段任务引擎新增补充材料：shId={}, instanceId={}, instanceStageId={}, taskId={}, formId={}", shId, instanceId, instanceStage.getId(), task.getId(), formId);
        StageSupplementTaskVo vo = new StageSupplementTaskVo();
        vo.setTaskId(task.getId());
        vo.setFormId(formId);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSupplementTask(Integer shId, Long taskId, Long userId, String userName) {
        AssertUtils.notNull(taskId, "taskId");
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        // 按主键取任务（内部校验 sh_id 一致且未删除）
        XhyStageInstanceTaskSnapshot task = getInstanceTask(shId, taskId);
        // 只认实例级补充材料：配置来源的任务（ref_task_id 非空）不从这里删 —— 删了它下次同步会按配置补回来，
        // 反而制造不一致，配置任务的增删只能走阶段配置页
        AssertUtils.error(task.getRefTaskId() != null, "该任务不是补充材料，不能删除");
        // 实例必须还在（未软删）：实例整体不可见时其下材料也不允许再操作
        XhyStageInstance instance = getInstance(shId, task.getInstanceId(), principal);
        // 归属分支机构与总会都可删（assertSubmitAuthority 对 owner_branch_id>0 放行"该分支 + 总会"）
        permissionChecker.assertSubmitAuthority(principal, instance.getOwnerBranchId());
        // 已提交过的补充材料不能删：提交记录是总会确认的依据，删了任务会让记录悬空（任何状态都算"提交过"）
        AssertUtils.error(stageQuery.countSubmitRecordsByInstanceTask(shId, task.getInstanceId(), task.getId()) > 0, "该补充材料已提交，不能删除");
        Date now = new Date();
        // 草稿随材料一起软删：草稿不算"已提交"，本来就不该挡住删除；留一条已删的草稿行会被任务清单过滤掉
        XhyStageTaskSubmit supplementDraft = stageQuery.getDraftRecord(shId, task.getId());
        if (supplementDraft != null) {
            stageQuery.softDeleteDraft(shId, supplementDraft.getId());
        }
        // 只软删、不物理删（与"整单保存删除任务"同一口径）：表单答案与提交记录保留线索，误删可查
        task.setDeleted(true);
        task.setUpdateTime(now);
        instanceTaskMapper.updateByPrimaryKeySelective(task);
        if (task.getFormId() != null) {
            formService.deleteForm(task.getFormId());
        }
        insertLog(instance, task.getInstanceStageId(), StageActionEnum.DELETE_SUPPLEMENT_TASK, String.format("删除补充材料《%s》", task.getTaskName()), null, userId, userName, now);
        log.info("阶段任务引擎删除补充材料：shId={}, instanceId={}, taskId={}, formId={}", shId, task.getInstanceId(), task.getId(), task.getFormId());
    }

    /**
     * 组装补充材料快照行（落库取值见设计说明书 §12.2）：
     * <ul>
     *   <li>{@code ref_task_id} **不写**（保持 NULL）—— 这是"补充材料 vs 配置来源任务"的唯一判据，
     *       也是「同步未走到阶段」识别并跳过它的依据，绝不能顺手给它补一个值；</li>
     *   <li>{@code required=false} —— 使其天然不进"必填 x/y"与推进判据（{@code getRequiredTasksOfStage}
     *       只取 required=1 的行），建了不交也不阻断推进；</li>
     *   <li>{@code multi_able=true} —— 可多份提交（份数不限，前端"再提交一份"直接复用）；</li>
     *   <li>{@code sort} = 该阶段现有任务最大值 + 1 —— 排在配置任务之后，不插队打乱既有顺序。</li>
     * </ul>
     */
    private XhyStageInstanceTaskSnapshot buildSupplementTask(Integer shId, XhyStageInstance instance, XhyStageInstanceStageSnapshot instanceStage, Long formId, String taskName, Date now) {
        XhyStageInstanceTaskSnapshot task = new XhyStageInstanceTaskSnapshot();
        task.setShId(shId);
        task.setInstanceId(instance.getId());
        task.setInstanceStageId(instanceStage.getId());
        // 注意：**不给 ref_task_id 赋值**（保持 NULL）—— 这是"补充材料"的唯一判据，
        // 一旦写上配置任务id，本行就会被当成配置来源任务、被「同步未走到阶段」按配置改名/删除
        task.setTaskName(taskName);
        task.setFormId(formId);
        // 补充材料不是流程任务（提交端会拦 processTemplateId 非空的行），显式留空
        task.setProcessTemplateId(null);
        task.setRequired(false);
        task.setMultiAble(true);
        task.setSubmitCount(0);
        task.setStatus(StageTaskStatusEnum.NOT_SUBMIT.getKey());
        task.setSort(stageQuery.getMaxTaskSort(shId, instance.getId(), instanceStage.getId()) + 1);
        task.setDeleted(false);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        return task;
    }

    @Override
    public Map<Long, Integer> countPendingRecords(Integer shId, List<Long> instanceIds, Integer status) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        AssertUtils.notNull(shId, "shId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        AssertUtils.notNull(status, "status");
        // 只读聚合：数据范围由调用方保证（它已按自身身份取到实例id集合），这里只按 sh_id + 实例id集合批量统计
        return stageQuery.countPendingByInstanceIds(shId, instanceIds, status);
    }

    @Override
    public StageCountPageVo getStageCount(Integer shId, Integer bizType, Long configOwnerId, Integer ownerBranchId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        AssertUtils.notNull(shId, "shId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        AssertUtils.notNull(bizType, "bizType");
        // 数据范围在本层解析（调用方只按语义传参，不做身份判定）：分支机构身份忽略入参、强制用自身归属；
        // 总会身份用入参（null = 租户全量含已归档，非空 = 只看该专委会），防前端传参越权
        Integer scopeBranchId = permissionChecker.isHq(principal) ? ownerBranchId : permissionChecker.currentBranchId(principal);
        // 计数按"配置阶段"归并：实例当前阶段是其快照行，快照行的 ref_stage_id 指回配置阶段，
        // 因此同一配置阶段下的实例会合并计数（不再按快照id分组出框）——bug8102 意见三。
        // configOwnerId 必须下推到 SQL：同 bizType 下多套配置，不按它过滤会把别的主题的实例算进来；
        // 传 null 时归一成 0（与表默认值/查询口径一致，避免拼出 config_owner_id = NULL 查不到任何行）
        Long scopeConfigOwnerId = configOwnerId == null ? 0L : configOwnerId;
        // 专委会活动的草稿会先建实例。总会的阶段数量只算已有正式提交的实例，不限第一张任务；
        // 分支机构仍要看见自己没提交的申请，节点条与「我的申请」保持一致。
        boolean requireFirstSubmitted = permissionChecker.isHq(principal) && StageBizTypeEnum.COMMITTEE_ACTIVITY.getKey().equals(bizType);
        List<StageCountVo> counts = instanceMapper.stageCountByRefStage(shId, bizType, scopeConfigOwnerId, scopeBranchId, null, requireFirstSubmitted);
        Map<Long, Integer> countMap = new HashMap<>();
        int totalAll = 0;
        for (StageCountVo count : counts) {
            int num = count.getCount() == null ? 0 : count.getCount();
            totalAll += num;
            // ref_stage_id 为空 = 实例当前阶段对应的配置阶段已被删除，只计入"全部活动"、不落到任何框
            if (count.getStageId() != null) {
                countMap.merge(count.getStageId(), num, Integer::sum);
            }
        }
        // 节点条 = 配置里的阶段：顺序/名称/数量一律以配置为准，配置里有几个阶段就出几个框，无实例显示 0
        // （配置为空时只有"全部活动"一框，历史实例仍被 totalAll 统计到，避免合计丢数）
        List<XhyStage> stages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        List<StageCountVo> list = new ArrayList<>(stages.size());
        for (XhyStage stage : stages) {
            StageCountVo item = new StageCountVo();
            item.setStageId(stage.getId());
            item.setStageName(stage.getStageName());
            item.setSort(stage.getSort());
            item.setCount(countMap.getOrDefault(stage.getId(), 0));
            list.add(item);
        }
        StageCountPageVo vo = new StageCountPageVo();
        vo.setList(list);
        // totalAll = 全部活动 = 未删除实例总数（含当前阶段已不在配置里的历史实例）
        vo.setTotalAll(totalAll);
        return vo;
    }

    @Override
    public List<StageRecordVo> listInstanceRecords(Integer shId, Long instanceId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        // 归属校验复用 getInstance：sh_id 一致 + 分支机构身份只能看自身归属的实例（防越权看别家专委会）
        getInstance(shId, instanceId, principal);
        return stageQuery.getInstanceRecords(shId, instanceId);
    }

    @Override
    public StageLogPageVo getLogList(Integer shId, Long instanceId, int page, int size) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        getInstance(shId, instanceId, principal);
        PageHelper.startPage(page, size);
        List<XhyStageLog> logs = stageQuery.getLogsByInstanceId(shId, instanceId);
        PageInfo<XhyStageLog> pageInfo = PageInfo.of(logs);
        Map<Long, String> stageNameMap = mapInstanceStageNames(shId, instanceId, logs);
        StageLogPageVo vo = new StageLogPageVo();
        // 字段名 total 对齐前端读取口径（前端 stageLogList 读 data.total），调用方不再改名
        vo.setTotal((int) pageInfo.getTotal());
        vo.setList(logs.stream().map(e -> toLogVo(e, stageNameMap)).collect(Collectors.toList()));
        return vo;
    }

    // ==================== 同步未走到阶段（未来阶段快照按当前配置对齐） ====================
    @Override
    public StageSyncPreviewVo getSyncPreview(Integer shId, Long instanceId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        // 同步是总会的动作（分支机构只能提交任务，不能改阶段配置）
        permissionChecker.assertHq(principal);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        StageSyncPreviewVo vo = new StageSyncPreviewVo();
        // 已归档实例不给同步入口：按前端约定只回 syncable=false + reason，不抛异常（前端不展示提示条）
        if (!StageInstanceStateEnum.RUNNING.getKey().equals(instance.getState())) {
            vo.setReason(SYNC_REASON_ARCHIVED);
            return vo;
        }
        // 配置与快照各批量查一次（共 5 次查询），差异全在内存比对，不在循环里查库
        SyncContext context = loadSyncContext(shId, instance);
        StageSyncComparer.Plan plan = compareSyncPlan(instance, context);
        // 跳过项无论有没有"变更"都要回给出参：sync 的 skippedCount 与这里 skipped 的长度必须逐条对齐
        fillSyncSkipped(vo, plan);
        if (!plan.hasChange()) {
            // 有冻结阶段时把原因写细：排障一眼看出"不是真的没有配置差异，而是相关阶段已被历史冻结"
            vo.setReason(plan.getSkipped().isEmpty() ? SYNC_REASON_NO_DIFF : SYNC_REASON_NO_DIFF_FROZEN);
            return vo;
        }
        vo.setSyncable(true);
        fillSyncPreviewVo(vo, plan);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StageSyncResultVo sync(Integer shId, Long instanceId, Long userId, String userName) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertHq(principal);
        XhyStageInstance instance = getInstance(shId, instanceId, principal);
        // 已归档（state=2）拒绝同步：阶段流已走完，不允许再改快照；文案按设计说明书 §6.1
        AssertUtils.error(!StageInstanceStateEnum.RUNNING.getKey().equals(instance.getState()), "活动已归档，不能同步阶段配置");
        SyncContext context = loadSyncContext(shId, instance);
        StageSyncComparer.Plan plan = compareSyncPlan(instance, context);
        StageSyncResultVo result = new StageSyncResultVo();
        // 幂等：无差异直接返回，既不写库也不写流水（重复点击第二次必然走到这一步）；
        // 跳过项不算变更，但仍要把 skippedCount 回给前端（与预览的 skipped 长度一致，用于"另有 N 项未同步"文案）
        if (!plan.hasChange()) {
            result.setSkippedCount(plan.getSkipped().size());
            return result;
        }
        Date now = new Date();
        applySyncPlan(context, plan, now);
        // 留痕：action=8 同步未走到阶段，content 汇总本次变更（remark 为空）
        insertLog(instance, null, StageActionEnum.SYNC_FUTURE_STAGE, buildSyncLogContent(plan), null, userId, userName, now);
        countSyncResult(result, plan);
        log.info("同步未走到阶段完成：shId={}, instanceId={}, 阶段(新增{}/移除{}/更新{})，任务(新增{}/移除{}/更新{})", shId, instanceId, result.getAddedStages(), result.getRemovedStages(), result.getUpdatedStages(), result.getAddedTasks(), result.getRemovedTasks(), result.getUpdatedTasks());
        return result;
    }

    @Override
    public StageInflightDiffVo getInflightDiff(Integer shId, Integer bizType, Long configOwnerId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        AssertUtils.notNull(shId, "shId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        AssertUtils.notNull(bizType, "bizType");
        // 在途提示只服务阶段任务配置页（总会），故同样只放行总会
        permissionChecker.assertHq(principal);
        StageInflightDiffVo vo = new StageInflightDiffVo();
        // 在途实例：本租户 + 该业务类型 + 该配置归属 + 未删除 + state=1（进行中），一次查询（无 IN，不受集合规模限制）
        List<XhyStageInstance> instances = stageQuery.getInflightInstancesByBizType(shId, bizType, configOwnerId);
        vo.setInflightCount(instances.size());
        if (instances.isEmpty()) {
            return vo;
        }
        // 取数只有 5 组查询：配置阶段、配置任务、分批查这些实例的未来阶段快照、分批查这些阶段的任务、
        // 分批查这些实例"已有提交记录的实例任务"；之后逐实例在内存比对（StageSyncComparer），
        // 不做"每个实例查一次库"的 N+1
        List<XhyStage> configStages = stageQuery.getStagesByBizType(shId, bizType, configOwnerId);
        Map<Long, List<XhyStageTask>> configTaskMap = stageQuery.getTasksByStageIds(shId, configStages.stream().map(XhyStage::getId).collect(Collectors.toList()));
        List<Long> instanceIds = instances.stream().map(XhyStageInstance::getId).collect(Collectors.toList());
        List<XhyStageInstanceStageSnapshot> futureStages = BatchExecutor.batch(log, instanceIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> instanceStageMapper.selectFutureByInstanceIds(shId, batch));
        Map<Long, List<XhyStageInstanceStageSnapshot>> futureStageMap = futureStages.stream().collect(Collectors.groupingBy(XhyStageInstanceStageSnapshot::getInstanceId));
        List<Long> futureStageIds = futureStages.stream().map(XhyStageInstanceStageSnapshot::getId).collect(Collectors.toList());
        Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap = stageQuery.getInstanceTasksByStageIds(shId, futureStageIds);
        // "干净阶段"判定数据：一次分批取回这些实例里已有提交记录的实例任务，再按实例分组（内存分组，不逐实例查库）
        Map<Long, Set<Long>> submittedTaskMap = stageQuery.getSubmittedTaskIdsMap(shId, instanceIds);
        int inconsistentCount = 0;
        for (XhyStageInstance instance : instances) {
            StageSyncComparer.Plan plan = StageSyncComparer.compare(configStages, configTaskMap, instance.getCurrentSort(), futureStageMap.getOrDefault(instance.getId(), Collections.emptyList()), snapshotTaskMap, submittedTaskMap.getOrDefault(instance.getId(), Collections.emptySet()));
            if (plan.hasChange()) {
                inconsistentCount++;
            }
        }
        vo.setInconsistentCount(inconsistentCount);
        return vo;
    }

    /**
     * 取同步比对所需的五份数据（各一次查询）：配置阶段、配置任务、本实例阶段快照、本实例任务快照，
     * 以及本实例"已有提交记录的实例任务id"（"干净阶段"判定用）。
     * 快照任务按"实例阶段id"分组、配置任务按"阶段定义id"分组，后续比对与落地全在内存（禁止循环内调 Mapper）。
     */
    private SyncContext loadSyncContext(Integer shId, XhyStageInstance instance) {
        // 配置侧必须按**实例建的时候那套配置**取（实例上存了 config_owner_id）：
        // 同一 bizType 下每个主题各一套阶段配置，只按 bizType 取会把别的主题的阶段当成本实例的配置
        List<XhyStage> configStages = stageQuery.getStagesByBizType(shId, instance.getBizType(), instance.getConfigOwnerId());
        Map<Long, List<XhyStageTask>> configTaskMap = stageQuery.getTasksByStageIds(shId, configStages.stream().map(XhyStage::getId).collect(Collectors.toList()));
        List<XhyStageInstanceStageSnapshot> snapshotStages = stageQuery.getInstanceStageSnapshots(shId, instance.getId());
        Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap = stageQuery.getInstanceTasks(shId, instance.getId(), null).stream().collect(Collectors.groupingBy(XhyStageInstanceTaskSnapshot::getInstanceStageId));
        // 已有提交记录的任务：回退阶段后重新进入"未来阶段"视野、且已承载历史提交的阶段要整段跳过同步
        Set<Long> submittedTaskIds = stageQuery.getSubmittedTaskIdsOfInstance(shId, instance.getId());
        return new SyncContext(shId, instance.getId(), configStages, configTaskMap, snapshotStages, snapshotTaskMap, submittedTaskIds);
    }

    /**
     * 比对差异（口径统一在 StageSyncComparer：未来阶段 = 快照 sort &gt; 当前阶段 sort、按 ref id 对齐，
     * 且只处理"该阶段下全部任务都没有提交记录"的干净阶段）。
     */
    private StageSyncComparer.Plan compareSyncPlan(XhyStageInstance instance, SyncContext context) {
        return StageSyncComparer.compare(context.getConfigStages(), context.getConfigTaskMap(), instance.getCurrentSort(), context.getSnapshotStages(), context.getSnapshotTaskMap(), context.getSubmittedTaskIds());
    }

    /**
     * 差异清单 → 出参 VO 的 stages/tasks：changeType 直接用 StageSyncChangeTypeEnum 的字符串 key
     * （前端已按 add/remove/update 判读）；newStageName / newTaskName 只在"确实改名"时给值，
     * 避免前端把仅排序变化误显示成改名。跳过项由 {@link #fillSyncSkipped} 单独填。
     */
    private void fillSyncPreviewVo(StageSyncPreviewVo vo, StageSyncComparer.Plan plan) {
        for (StageSyncComparer.StageChange change : plan.getStages()) {
            StageSyncPreviewVo.StageChange item = new StageSyncPreviewVo.StageChange();
            item.setChangeType(change.getChangeType().getKey());
            item.setStageName(change.displayStageName());
            item.setNewStageName(change.displayNewStageName());
            item.setSort(change.displaySort());
            vo.getStages().add(item);
        }
        for (StageSyncComparer.TaskChange change : plan.getTasks()) {
            StageSyncPreviewVo.TaskChange item = new StageSyncPreviewVo.TaskChange();
            item.setChangeType(change.getChangeType().getKey());
            item.setStageName(change.displayStageName());
            item.setTaskName(change.displayTaskName());
            item.setNewTaskName(change.displayNewTaskName());
            vo.getTasks().add(item);
        }
    }

    /**
     * 差异清单 → 出参 VO 的 skipped：与 {@code StageSyncResultVo.skippedCount} **同源**（都取 plan.getSkipped()），
     * 保证"条数 = 明细长度"；"无差异"分支也必须填，否则 sync 的 skippedCount 会比预览明细多。
     */
    private void fillSyncSkipped(StageSyncPreviewVo vo, StageSyncComparer.Plan plan) {
        for (StageSyncComparer.SkipItem skip : plan.getSkipped()) {
            StageSyncPreviewVo.Skipped item = new StageSyncPreviewVo.Skipped();
            item.setTarget(skip.getTarget());
            item.setStageName(skip.getStageName());
            item.setTaskName(skip.getTaskName());
            item.setReason(skip.getReason());
            vo.getSkipped().add(item);
        }
    }

    /**
     * 落地差异清单（全部批量写，无循环内单条 Mapper 调用）：
     * ① 软删被移除的未来阶段及其任务；② 更新改名/排序的阶段与改名/必填/份数/表单变更的任务；
     * ③ 插入配置新增的阶段（回填自增 id）及其下新增的任务（status=0 未提交、submit_count=0）。
     * <p>
     * 只改快照上的"配置类"列，绝不重置 status / submit_count 与时间线列；
     * 清单里**不会出现已有提交记录的阶段**（比对阶段已整段跳过），故软删只作用于"零提交"的干净阶段。
     */
    private void applySyncPlan(SyncContext context, StageSyncComparer.Plan plan, Date now) {
        List<XhyStageInstanceStageSnapshot> stageInserts = new ArrayList<>();
        List<XhyStageInstanceStageSnapshot> stageUpdates = new ArrayList<>();
        List<XhyStageInstanceStageSnapshot> stageRemoves = new ArrayList<>();
        List<XhyStageInstanceTaskSnapshot> taskInserts = new ArrayList<>();
        List<XhyStageInstanceTaskSnapshot> taskUpdates = new ArrayList<>();
        List<XhyStageInstanceTaskSnapshot> taskRemoves = new ArrayList<>();
        // 先归集阶段差异（新增的先建好实体，插入后回填自增 id 供其任务挂靠）
        for (StageSyncComparer.StageChange change : plan.getStages()) {
            if (StageSyncChangeTypeEnum.ADD.equals(change.getChangeType())) {
                stageInserts.add(buildSyncedStageSnapshot(context, change.getConfig(), now));
            } else if (StageSyncChangeTypeEnum.UPDATE.equals(change.getChangeType())) {
                applyStageConfig(change.getSnapshot(), change.getConfig(), now);
                stageUpdates.add(change.getSnapshot());
            } else {
                stageRemoves.add(change.getSnapshot());
            }
        }
        // 被移除阶段的任务随阶段一起软删（未来阶段任务尚未提交，删的是空的快照行）
        for (XhyStageInstanceStageSnapshot removedStage : stageRemoves) {
            for (XhyStageInstanceTaskSnapshot task : context.getSnapshotTaskMap().getOrDefault(removedStage.getId(), Collections.emptyList())) {
                task.setDeleted(true);
                task.setUpdateTime(now);
                taskRemoves.add(task);
            }
            removedStage.setDeleted(true);
            removedStage.setUpdateTime(now);
        }
        // 写库顺序：先移除阶段与更新阶段，再插入新增阶段（回填自增 id 供其任务挂靠），最后统一写任务
        if (!stageRemoves.isEmpty()) {
            instanceStageMapper.batchUpdateSelective(stageRemoves);
        }
        if (!stageUpdates.isEmpty()) {
            instanceStageMapper.batchUpdateSelective(stageUpdates);
        }
        Map<Long, Long> addedStageIdMap = insertSyncedStages(context, stageInserts);
        // 任务差异在阶段插入之后处理：新增任务需要挂到（可能是刚插入的）快照阶段上
        for (StageSyncComparer.TaskChange change : plan.getTasks()) {
            if (StageSyncChangeTypeEnum.ADD.equals(change.getChangeType())) {
                Long instanceStageId = change.getSnapshotStage() == null ? addedStageIdMap.get(change.getConfigStage().getId()) : change.getSnapshotStage().getId();
                if (instanceStageId == null) {
                    // 理论上不会发生（新增任务必挂在"已有未来阶段"或"本次新增阶段"上）；防御性跳过而不是落一条脏任务
                    log.warn("同步未走到阶段：新增任务找不到所属快照阶段，已跳过，instanceId={}, refTaskId={}", context.getInstanceId(), change.getConfig().getId());
                    continue;
                }
                taskInserts.add(buildSyncedTaskSnapshot(context, instanceStageId, change.getConfig(), now));
            } else if (StageSyncChangeTypeEnum.UPDATE.equals(change.getChangeType())) {
                applyTaskConfig(change.getSnapshot(), change.getConfig(), now);
                taskUpdates.add(change.getSnapshot());
            } else {
                change.getSnapshot().setDeleted(true);
                change.getSnapshot().setUpdateTime(now);
                taskRemoves.add(change.getSnapshot());
            }
        }
        // 移除批次统一一次提交：含"被删阶段下的任务"与"配置里被删的任务"，不在循环里调 Mapper
        if (!taskRemoves.isEmpty()) {
            instanceTaskMapper.batchUpdateSelective(taskRemoves);
        }
        if (!taskUpdates.isEmpty()) {
            // 任务更新必须能"写空"：流程模板（processTemplateId）可能由有变无，
            // batchUpdateSelective 跳过 null 列会让这两列永远残留旧值 → 预览永远显示有差异（破坏幂等）
            instanceTaskMapper.batchUpdate(taskUpdates);
        }
        if (!taskInserts.isEmpty()) {
            instanceTaskMapper.batchInsertSelective(taskInserts);
        }
    }

    /**
     * 分批插入新增的阶段快照并回填自增 id，返回"配置阶段id → 新快照阶段id"映射（新增任务挂靠用）。
     * 依赖 batchInsertSelective 的 getGeneratedKeys 回填（与建实例时的任务快照插入同一口径，见实施记录 #14）。
     */
    private Map<Long, Long> insertSyncedStages(SyncContext context, List<XhyStageInstanceStageSnapshot> stageInserts) {
        if (stageInserts.isEmpty()) {
            return Collections.emptyMap();
        }
        instanceStageMapper.batchInsertSelective(stageInserts);
        Map<Long, Long> addedStageIdMap = new HashMap<>(stageInserts.size());
        for (XhyStageInstanceStageSnapshot stage : stageInserts) {
            if (stage.getId() == null) {
                log.warn("同步未走到阶段：批次插入未回填阶段快照id，其新增任务将跳过，instanceId={}, refStageId={}", context.getInstanceId(), stage.getRefStageId());
                continue;
            }
            addedStageIdMap.put(stage.getRefStageId(), stage.getId());
        }
        return addedStageIdMap;
    }

    /**
     * 配置新增的阶段 → 新快照行：status=0 未开始（未来阶段不允许提交任务），其它配置列照当前配置。
     */
    private XhyStageInstanceStageSnapshot buildSyncedStageSnapshot(SyncContext context, XhyStage configStage, Date now) {
        XhyStageInstanceStageSnapshot snapshot = new XhyStageInstanceStageSnapshot();
        snapshot.setShId(context.getShId());
        snapshot.setInstanceId(context.getInstanceId());
        snapshot.setRefStageId(configStage.getId());
        snapshot.setStageName(configStage.getStageName());
        snapshot.setSort(configStage.getSort());
        snapshot.setStatus(StageStageStatusEnum.NOT_STARTED.getKey());
        snapshot.setDeleted(false);
        snapshot.setCreateTime(now);
        snapshot.setUpdateTime(now);
        return snapshot;
    }

    /**
     * 配置新增的任务 → 新快照行：status=0 未提交、submit_count=0（未来阶段还没有任何提交）。
     */
    private XhyStageInstanceTaskSnapshot buildSyncedTaskSnapshot(SyncContext context, Long instanceStageId, XhyStageTask configTask, Date now) {
        XhyStageInstanceTaskSnapshot snapshot = new XhyStageInstanceTaskSnapshot();
        snapshot.setShId(context.getShId());
        snapshot.setInstanceId(context.getInstanceId());
        snapshot.setInstanceStageId(instanceStageId);
        snapshot.setRefTaskId(configTask.getId());
        snapshot.setTaskName(configTask.getTaskName());
        snapshot.setFormId(configTask.getFormId());
        snapshot.setProcessTemplateId(configTask.getProcessTemplateId());
        snapshot.setRequired(configTask.getRequired());
        snapshot.setMultiAble(configTask.getMultiAble());
        snapshot.setSubmitCount(0);
        snapshot.setStatus(StageTaskStatusEnum.NOT_SUBMIT.getKey());
        snapshot.setSort(configTask.getSort());
        snapshot.setDeleted(false);
        snapshot.setCreateTime(now);
        snapshot.setUpdateTime(now);
        return snapshot;
    }

    /**
     * 把配置的阶段名/排序同步到快照行：只改这两列，status 与时间线列保持快照自己的真实。
     */
    private void applyStageConfig(XhyStageInstanceStageSnapshot snapshot, XhyStage configStage, Date now) {
        snapshot.setStageName(configStage.getStageName());
        snapshot.setSort(configStage.getSort());
        snapshot.setUpdateTime(now);
    }

    /**
     * 把任务定义的配置列同步到快照行：名称/表单/流程模板/必填/可多份/排序。
     * **不碰** status 与 submit_count：任务状态由提交记录派生，同步配置不应改写执行态。
     */
    private void applyTaskConfig(XhyStageInstanceTaskSnapshot snapshot, XhyStageTask configTask, Date now) {
        snapshot.setTaskName(configTask.getTaskName());
        snapshot.setFormId(configTask.getFormId());
        snapshot.setProcessTemplateId(configTask.getProcessTemplateId());
        snapshot.setRequired(configTask.getRequired());
        snapshot.setMultiAble(configTask.getMultiAble());
        snapshot.setSort(configTask.getSort());
        snapshot.setUpdateTime(now);
    }

    /**
     * 留痕汇总文案，形如"同步未走到阶段：新增《评审中》；改名《筹备中》→《筹备阶段》；移除《XX》；
     * 跳过《收尾中》（已有提交记录）"。跳过摘要只列阶段（每个被跳过的阶段 1 条，不逐任务列，避免流水被刷长）。
     * content 列只有 varchar(255)，超长按字符截断，避免同步成功却因流水文案过长报错。
     */
    private String buildSyncLogContent(StageSyncComparer.Plan plan) {
        List<String> parts = new ArrayList<>(plan.getStages().size() + plan.getTasks().size());
        for (StageSyncComparer.StageChange change : plan.getStages()) {
            parts.add(describeSyncChange(change.getChangeType(), "", change.displayStageName(), change.displayNewStageName()));
        }
        for (StageSyncComparer.TaskChange change : plan.getTasks()) {
            parts.add(describeSyncChange(change.getChangeType(), "任务", change.displayTaskName(), change.displayNewTaskName()));
        }
        // 跳过摘要放末尾：只取阶段级条目（任务级条目是其明细，不重复进流水）
        for (StageSyncComparer.SkipItem skip : plan.getSkipped()) {
            if (StageSyncComparer.TARGET_STAGE.equals(skip.getTarget())) {
                parts.add("跳过《" + skip.getStageName() + "》（已有提交记录）");
            }
        }
        String content = StageActionEnum.SYNC_FUTURE_STAGE.getDesc() + "：" + String.join("；", parts);
        return content.length() > SYNC_LOG_CONTENT_MAX_LENGTH ? content.substring(0, SYNC_LOG_CONTENT_MAX_LENGTH - 1) + "…" : content;
    }

    /**
     * 单条差异的描述：新增/移除；更新分"改名"（有新名）与"调整"（仅排序/必填/份数/表单等变化）。
     */
    private String describeSyncChange(StageSyncChangeTypeEnum changeType, String prefix, String name, String newName) {
        switch (changeType) {
        case ADD: 
            return "新增" + prefix + "《" + name + "》";
        case REMOVE: 
            return "移除" + prefix + "《" + name + "》";
        default: 
            return newName == null ? "调整" + prefix + "《" + name + "》" : "改名" + prefix + "《" + name + "》→《" + newName + "》";
        }
    }

    /**
     * 统计本次落地的条数（出参 {addedStages, removedStages, updatedStages, addedTasks, removedTasks, updatedTasks}）。
     */
    private void countSyncResult(StageSyncResultVo result, StageSyncComparer.Plan plan) {
        for (StageSyncComparer.StageChange change : plan.getStages()) {
            switch (change.getChangeType()) {
            case ADD: 
                result.setAddedStages(result.getAddedStages() + 1);
                break;
            case REMOVE: 
                result.setRemovedStages(result.getRemovedStages() + 1);
                break;
            default: 
                result.setUpdatedStages(result.getUpdatedStages() + 1);
            }
        }
        for (StageSyncComparer.TaskChange change : plan.getTasks()) {
            switch (change.getChangeType()) {
            case ADD: 
                result.setAddedTasks(result.getAddedTasks() + 1);
                break;
            case REMOVE: 
                result.setRemovedTasks(result.getRemovedTasks() + 1);
                break;
            default: 
                result.setUpdatedTasks(result.getUpdatedTasks() + 1);
            }
        }
        // 跳过条数 = 预览出参 skipped 的长度（同源 plan.getSkipped()）：跳过的阶段 1 条 + 其被跳过的任务各 1 条
        result.setSkippedCount(plan.getSkipped().size());
    }

    // ==================== 快照生成 ====================
    private XhyStageInstance buildInstance(Integer shId, Integer bizType, Long configOwnerId, Integer ownerBranchId, Long createUserId, Date now) {
        XhyStageInstance instance = new XhyStageInstance();
        instance.setShId(shId);
        instance.setBizType(bizType);
        // 配置归属快照：在途实例的同步/计数都按它取配置，不随主题配置被改而漂移（null 归一成 0）
        instance.setConfigOwnerId(configOwnerId == null ? 0L : configOwnerId);
        instance.setOwnerBranchId(ownerBranchId == null ? HQ_OWNER_BRANCH_ID : ownerBranchId);
        instance.setCreateUserId(createUserId);
        instance.setState(StageInstanceStateEnum.RUNNING.getKey());
        instance.setCurrentSort(0);
        instance.setStartTime(now);
        instance.setDeleted(false);
        instance.setCreateTime(now);
        instance.setUpdateTime(now);
        return instance;
    }

    private XhyStageInstanceStageSnapshot buildInstanceStage(XhyStageInstance instance, XhyStage stage, boolean running, Date now) {
        XhyStageInstanceStageSnapshot instanceStage = new XhyStageInstanceStageSnapshot();
        instanceStage.setShId(instance.getShId());
        instanceStage.setInstanceId(instance.getId());
        // 溯源：记录来自哪条阶段定义，供「同步未走到阶段」按 ref_stage_id 对齐配置（不做名字匹配）
        instanceStage.setRefStageId(stage.getId());
        instanceStage.setStageName(stage.getStageName());
        instanceStage.setSort(stage.getSort());
        instanceStage.setStatus(running ? StageStageStatusEnum.RUNNING.getKey() : StageStageStatusEnum.NOT_STARTED.getKey());
        instanceStage.setStartTime(running ? now : null);
        instanceStage.setDeleted(false);
        instanceStage.setCreateTime(now);
        instanceStage.setUpdateTime(now);
        return instanceStage;
    }

    /**
     * 按阶段快照批量生成任务快照（含必填/份数/表单id/流程模板id），状态一律"未提交"。
     */
    private List<XhyStageInstanceTaskSnapshot> buildInstanceTasks(XhyStageInstance instance, List<XhyStageInstanceStageSnapshot> instanceStages, List<XhyStage> stages, Map<Long, List<XhyStageTask>> taskMap, Date now) {
        Map<Long, Long> stageIdMap = new HashMap<>(stages.size());
        for (int i = 0; i < stages.size(); i++) {
            stageIdMap.put(stages.get(i).getId(), instanceStages.get(i).getId());
        }
        List<XhyStageInstanceTaskSnapshot> tasks = new ArrayList<>();
        for (XhyStage stage : stages) {
            Long instanceStageId = stageIdMap.get(stage.getId());
            for (XhyStageTask task : taskMap.getOrDefault(stage.getId(), Collections.emptyList())) {
                XhyStageInstanceTaskSnapshot instanceTask = new XhyStageInstanceTaskSnapshot();
                instanceTask.setShId(instance.getShId());
                instanceTask.setInstanceId(instance.getId());
                instanceTask.setInstanceStageId(instanceStageId);
                // 溯源：记录来自哪条任务定义，供「同步未走到阶段」按 ref_task_id 对齐配置（不做名字匹配）
                instanceTask.setRefTaskId(task.getId());
                instanceTask.setTaskName(task.getTaskName());
                instanceTask.setFormId(task.getFormId());
                instanceTask.setProcessTemplateId(task.getProcessTemplateId());
                instanceTask.setRequired(task.getRequired());
                instanceTask.setMultiAble(task.getMultiAble());
                instanceTask.setSubmitCount(0);
                instanceTask.setStatus(StageTaskStatusEnum.NOT_SUBMIT.getKey());
                instanceTask.setSort(task.getSort());
                instanceTask.setDeleted(false);
                instanceTask.setCreateTime(now);
                instanceTask.setUpdateTime(now);
                tasks.add(instanceTask);
            }
        }
        return tasks;
    }

    // ==================== 任务状态派生与提交校验 ====================
    /**
     * 提交/存草稿共用的前置校验 + 实例任务行加锁。
     * <p>
     * 为什么先加行锁：同一任务的"存草稿 / 提交"必须串行，否则会出现"草稿刚存完又被旧提交覆盖"
     * 或并发提交算出同一个份号；锁顺序统一为「实例任务行 → 提交记录表」，与确认/退回一致。
     * <p>
     * 校验口径完全沿用原提交入口：租户一致 → 实例在途 → 归属分支 → 任务必须在**当前阶段**且阶段进行中 → 非流程任务
     * （草稿也不允许存流程任务，否则会存下一份永远提交不了的草稿）。
     */
    private LockedTask lockTaskForWrite(Integer shId, Long instanceTaskId) {
        XhyPrincipal principal = permissionChecker.currentPrincipal();
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyStageInstanceTaskSnapshot task = instanceTaskMapper.selectByIdForUpdate(shId, instanceTaskId);
        AssertUtils.error(task == null, "任务不存在，请刷新后重试");
        XhyStageInstance instance = getInstance(shId, task.getInstanceId(), principal);
        permissionChecker.assertInstanceRunning(instance.getState());
        permissionChecker.assertSubmitAuthority(principal, instance.getOwnerBranchId());
        XhyStageInstanceStageSnapshot instanceStage = getInstanceStage(shId, task.getInstanceStageId());
        // 只有当前阶段的任务可提交/存草稿，已完成/未开始阶段只可查看
        AssertUtils.error(!instanceStage.getId().equals(instance.getCurrentStageId()), "该任务不在当前阶段，仅可查看");
        permissionChecker.assertStageRunning(instanceStage.getStatus());
        AssertUtils.error(task.getProcessTemplateId() != null, "流程任务暂不支持提交");
        // 实例一起带出：提交要写操作留痕（需要实例 id 与 shId），避免调用方再按主键查一遍实例
        return new LockedTask(task, instance);
    }


    /**
     * {@link #lockTaskForWrite} 的结果载体：已加锁的实例任务行 + 它的所属实例。
     */
    private static class LockedTask {
        private final XhyStageInstanceTaskSnapshot task;
        private final XhyStageInstance instance;

        public XhyStageInstanceTaskSnapshot getTask() {
            return this.task;
        }

        public XhyStageInstance getInstance() {
            return this.instance;
        }

        public LockedTask(final XhyStageInstanceTaskSnapshot task, final XhyStageInstance instance) {
            this.task = task;
            this.instance = instance;
        }
    }

    /**
     * 取本次提交要写入的那条记录（recordId 为空表示"新增一份"，返回 null）。
     * <p>
     * 归属校验：记录必须存在、未删除，且 sh_id 与 instance_task_id 都属于本次提交的这个任务 ——
     * 防止传别人任务的记录 id 来改动他人的份（越权重提/越权提升草稿）。
     */
    private XhyStageTaskSubmit loadSubmitRecordForWrite(Integer shId, XhyStageInstanceTaskSnapshot task, Long recordId) {
        if (recordId == null) {
            return null;
        }
        XhyStageTaskSubmit record = taskSubmitMapper.selectByPrimaryKey(recordId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()) || !shId.equals(record.getShId()) || !task.getId().equals(record.getInstanceTaskId()), "提交记录不存在，请刷新后重试");
        return record;
    }

    /**
     * 去首尾空格；空串归 NULL。
     * 用途：提交说明改为选填后，"没填"与"故意填空格"应当落成同一种值（NULL），列表才能统一按空值展示。
     */
    private String trimToNull(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 任务状态派生：存在待确认 → 待确认；否则存在已退回 → 已退回；否则有已确认 → 已确认；否则未提交。
     * 多份任务不要求每一份都被确认，只要没有未处理的待确认/已退回即视为该任务已确认。
     */
    private Integer deriveTaskStatus(Integer shId, XhyStageInstanceTaskSnapshot task) {
        Set<Long> pending = countTaskRecordsByStatus(shId, task.getInstanceId(), StageTaskStatusEnum.PENDING.getKey());
        if (pending.contains(task.getId())) {
            return StageTaskStatusEnum.PENDING.getKey();
        }
        Set<Long> rejected = countTaskRecordsByStatus(shId, task.getInstanceId(), StageTaskStatusEnum.REJECTED.getKey());
        if (rejected.contains(task.getId())) {
            return StageTaskStatusEnum.REJECTED.getKey();
        }
        Set<Long> confirmed = countTaskRecordsByStatus(shId, task.getInstanceId(), StageTaskStatusEnum.CONFIRMED.getKey());
        return confirmed.contains(task.getId()) ? StageTaskStatusEnum.CONFIRMED.getKey() : StageTaskStatusEnum.NOT_SUBMIT.getKey();
    }

    /**
     * 一次取回该实例下某提交状态对应的实例任务id集合（SQL 分组统计，避免逐任务查库）。
     */
    private Set<Long> countTaskRecordsByStatus(Integer shId, Long instanceId, Integer recordStatus) {
        List<Map<String, Object>> rows = taskSubmitMapper.countByInstanceAndStatus(shId, instanceId, recordStatus);
        if (rows == null || rows.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> taskIds = new LinkedHashSet<>(rows.size());
        for (Map<String, Object> row : rows) {
            Object taskId = row.get("task_id");
            if (taskId != null) {
                taskIds.add(Long.valueOf(taskId.toString()));
            }
        }
        return taskIds;
    }

    /**
     * 提交前校验：流程任务本期不支持；单份任务（multiAble=0）已确认后不可再提交。
     * <p>
     * 「份数上限」能力已下线（原型没有这个能力、交互也不可靠），故这里不再有"多份已达上限"这条校验：
     * 多份任务只受 multiAble 控制，可多份即可反复提交。
     * <p>
     * {@code resubmit = true}（重提）时跳过"单份已确认不可重复提交"这条：重提复用被退回的那一份、
     * 不产生新份，其合法性由"status 必须为已退回(3)"的硬校验保证，比这条更严。
     */
    private void assertTaskSubmitAble(XhyStageInstanceTaskSnapshot task, boolean resubmit) {
        AssertUtils.error(task.getProcessTemplateId() != null, "流程任务暂不支持提交");
        if (resubmit) {
            // 重提不产生新份：跳过"单份已确认不可重复提交"
            return;
        }
        int submitCount = task.getSubmitCount() == null ? 0 : task.getSubmitCount();
        if (submitCount > 0 && !Boolean.TRUE.equals(task.getMultiAble())) {
            AssertUtils.error(StageTaskStatusEnum.CONFIRMED.getKey().equals(task.getStatus()), "该任务已确认，不能重复提交");
        }
    }

    /**
     * 汇总各页字段答案并按任务表单落库（formId = 任务表单，recordId = 提交记录id）。
     * 逐页调 FormService.saveAnswer 会产生多次独立提交，故这里合并成一次 saveAnswers，保持单事务原子。
     */
    private void saveFormAnswers(Integer shId, XhyStageInstanceTaskSnapshot task, Long recordId, List<FormPageBo> pages, Long userId) {
        FormBo formAnswer = new FormBo();
        formAnswer.setShId(shId);
        formAnswer.setFormId(task.getFormId());
        formAnswer.setRecordId(recordId);
        formAnswer.setUserId(userId);
        formAnswer.setPageAnswers(pages);
        formService.saveAnswer(formAnswer);
    }

    // ==================== 推进判据 ====================
    /**
     * 阶段必填任务是否全部"已确认"（推进判据只算必填任务，选填不阻断推进）。
     */
    private boolean isRequiredAllConfirmed(Integer shId, Long instanceId, Long instanceStageId) {
        List<XhyStageInstanceTaskSnapshot> requiredTasks = stageQuery.getRequiredTasksOfStage(shId, instanceId, instanceStageId);
        if (requiredTasks.isEmpty()) {
            return true;
        }
        Set<Long> confirmed = countTaskRecordsByStatus(shId, instanceId, StageTaskStatusEnum.CONFIRMED.getKey());
        Set<Long> pending = countTaskRecordsByStatus(shId, instanceId, StageTaskStatusEnum.PENDING.getKey());
        Set<Long> rejected = countTaskRecordsByStatus(shId, instanceId, StageTaskStatusEnum.REJECTED.getKey());
        for (XhyStageInstanceTaskSnapshot task : requiredTasks) {
            // 与派生口径一致：有已确认且无待确认/已退回才算该必填任务完成
            if (!confirmed.contains(task.getId()) || pending.contains(task.getId()) || rejected.contains(task.getId())) {
                return false;
            }
        }
        return true;
    }

    // ==================== 私有查询与转换 ====================
    private XhyStageInstance getInstance(Integer shId, Long instanceId, XhyPrincipal principal) {
        AssertUtils.notNull(instanceId, "instanceId");
        AssertUtils.notNull(shId, "shId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyStageInstance instance = instanceMapper.selectByPrimaryKey(instanceId);
        AssertUtils.error(instance == null || Boolean.TRUE.equals(instance.getDeleted()), "阶段流实例不存在");
        permissionChecker.assertSameShId(shId, instance.getShId());
        return instance;
    }

    private XhyStageInstanceStageSnapshot getInstanceStage(Integer shId, Long instanceStageId) {
        XhyStageInstanceStageSnapshot stage = instanceStageMapper.selectByPrimaryKey(instanceStageId);
        AssertUtils.error(stage == null || Boolean.TRUE.equals(stage.getDeleted()), "阶段不存在，请刷新后重试");
        permissionChecker.assertSameShId(shId, stage.getShId());
        return stage;
    }

    private XhyStageInstanceTaskSnapshot getInstanceTask(Integer shId, Long instanceTaskId) {
        XhyStageInstanceTaskSnapshot task = instanceTaskMapper.selectByPrimaryKey(instanceTaskId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "任务不存在，请刷新后重试");
        permissionChecker.assertSameShId(shId, task.getShId());
        return task;
    }

    /**
     * 确认/退回前取提交记录并校验：归属协会一致、实例未归档、仅总会（调用方已校验）可操作。
     */
    private XhyStageTaskSubmit getRecordForConfirm(Integer shId, Long recordId, XhyPrincipal principal) {
        AssertUtils.notNull(recordId, "recordId");
        permissionChecker.assertSameShId(permissionChecker.currentShId(principal), shId);
        XhyStageTaskSubmit record = taskSubmitMapper.selectByPrimaryKey(recordId);
        AssertUtils.error(record == null || Boolean.TRUE.equals(record.getDeleted()), "提交记录不存在，请刷新后重试");
        permissionChecker.assertSameShId(shId, record.getShId());
        permissionChecker.assertInstanceRunning(getInstance(shId, record.getInstanceId(), principal).getState());
        return record;
    }

    /**
     * 确认/退回后重算任务聚合状态并落库。
     */
    private void refreshTaskStatus(Integer shId, XhyStageTaskSubmit record, Date now) {
        XhyStageInstanceTaskSnapshot task = getInstanceTask(shId, record.getInstanceTaskId());
        task.setStatus(deriveTaskStatus(shId, task));
        task.setUpdateTime(now);
        instanceTaskMapper.updateByPrimaryKeySelective(task);
    }

    private int indexOfStage(List<XhyStageInstanceStageSnapshot> stages, Long currentStageId) {
        for (int i = 0; i < stages.size(); i++) {
            if (Objects.equals(stages.get(i).getId(), currentStageId)) {
                return i;
            }
        }
        return -1;
    }

    private StageInstanceDetailVo.Instance toInstanceVo(XhyStageInstance instance) {
        StageInstanceDetailVo.Instance vo = new StageInstanceDetailVo.Instance();
        vo.setId(instance.getId());
        vo.setBizType(instance.getBizType());
        vo.setOwnerBranchId(instance.getOwnerBranchId());
        vo.setCurrentStageId(instance.getCurrentStageId());
        vo.setCurrentSort(instance.getCurrentSort());
        vo.setState(instance.getState());
        vo.setStartTime(instance.getStartTime());
        vo.setEndTime(instance.getEndTime());
        return vo;
    }

    /**
     * 阶段节点 VO：必填 x/y = 该阶段必填任务中状态为"已确认"的数量 / 必填任务总数。
     */
    private StageInstanceDetailVo.StageNode toStageNode(XhyStageInstanceStageSnapshot stage, List<XhyStageInstanceTaskSnapshot> tasks) {
        StageInstanceDetailVo.StageNode node = new StageInstanceDetailVo.StageNode();
        node.setId(stage.getId());
        node.setStageName(stage.getStageName());
        node.setSort(stage.getSort());
        node.setStatus(stage.getStatus());
        node.setStartTime(stage.getStartTime());
        node.setEndTime(stage.getEndTime());
        int requiredTotal = 0;
        int requiredDone = 0;
        for (XhyStageInstanceTaskSnapshot task : tasks) {
            if (!Boolean.TRUE.equals(task.getRequired())) {
                continue;
            }
            requiredTotal++;
            if (StageTaskStatusEnum.CONFIRMED.getKey().equals(task.getStatus())) {
                requiredDone++;
            }
        }
        node.setRequiredTotal(requiredTotal);
        node.setRequiredDone(requiredDone);
        return node;
    }

    private List<StageTaskVo> toInstanceTaskVos(List<XhyStageInstanceTaskSnapshot> tasks, Map<Long, List<XhyStageTaskSubmit>> recordMap, Map<Long, XhyStageTaskSubmit> draftMap) {
        List<StageTaskVo> vos = new ArrayList<>(tasks.size());
        for (XhyStageInstanceTaskSnapshot task : tasks) {
            StageTaskVo vo = new StageTaskVo();
            vo.setId(task.getId());
            vo.setTaskName(task.getTaskName());
            vo.setFormId(task.getFormId());
            vo.setProcessTemplateId(task.getProcessTemplateId());
            vo.setRequired(task.getRequired());
            vo.setMultiAble(task.getMultiAble());
            vo.setSubmitCount(task.getSubmitCount());
            vo.setStatus(task.getStatus());
            vo.setSort(task.getSort());
            // 判据回填：非空=配置来源任务，空=实例级补充材料（前端据此打「补充材料」标签与配置/删除入口）
            vo.setRefTaskId(task.getRefTaskId());
            List<XhyStageTaskSubmit> records = recordMap.getOrDefault(task.getId(), Collections.emptyList());
            vo.setRecords(records.stream().map(this::toSubmitVo).collect(Collectors.toList()));
            // 草稿单独下发（不进 records、不计入份数），前端据此显示「继续填写 / 草稿 · 保存时间」
            XhyStageTaskSubmit draft = draftMap.get(task.getId());
            vo.setDraft(draft == null ? null : toDraftVo(draft));
            vos.add(vo);
        }
        return vos;
    }

    /**
     * 草稿 → VO：保存时间取 update_time（每次覆盖保存都会刷新），保存人取 submit_user_name（最后保存者）。
     */
    private StageTaskDraftVo toDraftVo(XhyStageTaskSubmit draft) {
        StageTaskDraftVo vo = new StageTaskDraftVo();
        vo.setDraftId(draft.getId());
        vo.setRemark(draft.getRemark());
        vo.setSaveUserName(draft.getSubmitUserName());
        vo.setSaveTime(draft.getUpdateTime());
        return vo;
    }

    private StageTaskVo.StageTaskSubmitVo toSubmitVo(XhyStageTaskSubmit record) {
        StageTaskVo.StageTaskSubmitVo vo = new StageTaskVo.StageTaskSubmitVo();
        vo.setId(record.getId());
        vo.setSeq(record.getSeq());
        vo.setRemark(record.getRemark());
        vo.setSubmitUserName(record.getSubmitUserName());
        vo.setSubmitTime(record.getSubmitTime());
        vo.setStatus(record.getStatus());
        vo.setConfirmUserName(record.getConfirmUserName());
        vo.setConfirmTime(record.getConfirmTime());
        vo.setConfirmRemark(record.getConfirmRemark());
        return vo;
    }

    private StageLogVo toLogVo(XhyStageLog log, Map<Long, String> stageNameMap) {
        StageLogVo vo = new StageLogVo();
        vo.setInstanceStageId(log.getInstanceStageId());
        vo.setStageName(log.getInstanceStageId() == null ? null : stageNameMap.get(log.getInstanceStageId()));
        vo.setAction(log.getAction());
        StageActionEnum action = StageActionEnum.getByKey(log.getAction());
        vo.setActionName(action == null ? null : action.getDesc());
        vo.setContent(log.getContent());
        vo.setRemark(log.getRemark());
        vo.setOperUserName(log.getOperUserName());
        vo.setOperTime(log.getOperTime());
        return vo;
    }

    /**
     * 操作流水里的阶段名回填：一次取回本实例的阶段快照，避免逐条流水查库。
     */
    private Map<Long, String> mapInstanceStageNames(Integer shId, Long instanceId, List<XhyStageLog> logs) {
        if (logs.isEmpty()) {
            return Collections.emptyMap();
        }
        return stageQuery.getInstanceStageSnapshots(shId, instanceId).stream().collect(Collectors.toMap(XhyStageInstanceStageSnapshot::getId, XhyStageInstanceStageSnapshot::getStageName, (a, b) -> a));
    }

    /**
     * 写操作留痕（与业务写同事务，保证"做了什么/谁做的/什么时候"可追溯）。
     */
    private void insertLog(XhyStageInstance instance, Long instanceStageId, StageActionEnum action, String content, String remark, Long userId, String userName, Date now) {
        XhyStageLog log = new XhyStageLog();
        log.setShId(instance.getShId());
        log.setInstanceId(instance.getId());
        log.setInstanceStageId(instanceStageId);
        log.setAction(action.getKey());
        log.setContent(content);
        log.setRemark(remark);
        log.setOperUserId(userId);
        log.setOperUserName(userName);
        log.setOperTime(now);
        log.setDeleted(false);
        log.setCreateTime(now);
        log.setUpdateTime(now);
        stageLogMapper.insertSelective(log);
    }


    /**
     * 同步比对的取数结果（各一次批量查询）：配置阶段与配置任务、本实例阶段快照与任务快照、
     * 本实例"已有提交记录的实例任务id"（"干净阶段"判定）。
     * 让"取数"与"比对/落地"分离，避免在比对过程中反复查库（禁止循环内调 Mapper）。
     */
    private static final class SyncContext {
        /** 协会id（新建快照行时落库用） */
        private final Integer shId;
        /** 阶段流实例id（新建快照行时落库用） */
        private final Long instanceId;
        /** 当前配置阶段（xhy_stage，deleted=0，按 sort 升序） */
        private final List<XhyStage> configStages;
        /** 配置任务按阶段定义id分组 */
        private final Map<Long, List<XhyStageTask>> configTaskMap;
        /** 本实例全部阶段快照（未来阶段由比对器按 sort 自行筛选） */
        private final List<XhyStageInstanceStageSnapshot> snapshotStages;
        /** 本实例任务快照按实例阶段id分组 */
        private final Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap;
        /** 本实例"已有提交记录"的实例任务id集合（xhy_stage_task_submit，deleted=0） */
        private final Set<Long> submittedTaskIds;

        public Integer getShId() {
            return this.shId;
        }

        public Long getInstanceId() {
            return this.instanceId;
        }

        public List<XhyStage> getConfigStages() {
            return this.configStages;
        }

        public Map<Long, List<XhyStageTask>> getConfigTaskMap() {
            return this.configTaskMap;
        }

        public List<XhyStageInstanceStageSnapshot> getSnapshotStages() {
            return this.snapshotStages;
        }

        public Map<Long, List<XhyStageInstanceTaskSnapshot>> getSnapshotTaskMap() {
            return this.snapshotTaskMap;
        }

        public Set<Long> getSubmittedTaskIds() {
            return this.submittedTaskIds;
        }

        public SyncContext(final Integer shId, final Long instanceId, final List<XhyStage> configStages, final Map<Long, List<XhyStageTask>> configTaskMap, final List<XhyStageInstanceStageSnapshot> snapshotStages, final Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap, final Set<Long> submittedTaskIds) {
            this.shId = shId;
            this.instanceId = instanceId;
            this.configStages = configStages;
            this.configTaskMap = configTaskMap;
            this.snapshotStages = snapshotStages;
            this.snapshotTaskMap = snapshotTaskMap;
            this.submittedTaskIds = submittedTaskIds;
        }
    }
}
