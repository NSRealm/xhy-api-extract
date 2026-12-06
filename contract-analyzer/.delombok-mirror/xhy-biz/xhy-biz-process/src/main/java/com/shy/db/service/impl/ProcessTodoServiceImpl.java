package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.bo.UserBo;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.ProcessAuditStatVo;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.process.pipeline.meta.ProcessMetadataRegistry;
import com.shy.db.service.*;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.spi.offer.OfferBranchJobBo;
import com.shy.db.vo.OaTodoListMeta;
import com.shy.db.vo.XhyOaApplyVo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * {@link ProcessTodoService} 默认实现。
 */
@Service
public class ProcessTodoServiceImpl implements ProcessTodoService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private XhyProcessMapper processMapper;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private AdminService adminService;
    @Resource
    private MemberUserSpi memberUserSpi;
    @Resource
    private CompanyService companyService;
    @Resource
    private ProcessOperateUserService processOperateUserService;
    @Resource
    private ProcessLogService processLogService;
    @Resource
    private ProcessMetadataRegistry metadataRegistry;
    @Resource
    private OaApplyService oaApplyService;
    @Resource
    private ProcessInstanceService processInstanceService;

    /** 会员端搜索：可见候选上限（读到上限+1 即判超限，不截断） */
    private static final int MAX_VISIBLE_CANDIDATES = 2000;
    /** 会员端搜索：显示标题命中上限（列表 SQL 的 IN 上限，不截断） */
    private static final int MAX_TITLE_HITS = 1000;
    /** 会员端搜索：关键词最长长度，与小程序 maxlength 一致 */
    private static final int MAX_KEYWORD_LENGTH = 50;
    /** 文章 / 项目申报是跨服务 GET，批大小要小，避免 URL 过长 */
    private static final int CROSS_SERVICE_BATCH_SIZE = 100;

    private static final String MSG_VISIBLE_TOO_LARGE = "可见范围过大，请换更精确的关键词";
    private static final String MSG_HITS_TOO_MANY = "匹配结果过多，请补充关键词";
    private static final String MSG_SEARCH_UNAVAILABLE = "搜索暂不可用，请稍后重试";
    private static final String MSG_NO_PERMISSION = "无权访问或申请不存在";

    /** 任职只读（机构任职节点的待办匹配：分支机构任职 / 理事会任职） */
    @Resource
    private MemberOfferReadSpi memberOfferReadSpi;

    @Override
    public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                         String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
        return getMyTodo(shId, userId, page, limit, processType, isConsole, null,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
    }

    @Override
    public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                         Integer currentAdminBranch, String applyUserCompany, String applySubject,
                                         String remark, String applyUserName, String applyUserMobile) {
        if (userId == 0) {
            return Maps.newHashMap();
        }
        List<ProcessToDoVo> processList = queryMyTodo(shId, userId, page, limit, processType, isConsole, currentAdminBranch,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile, null);
        Map<String, Object> map = Maps.newHashMap();
        map.put("list", processList);
        map.put("count", ((int) PageInfo.of(processList).getTotal()));
        return map;
    }

    @Override
    public ProcessToDoVo getMessageOaTodo(Integer shId, Long userId, Integer adminBranch, Long processId) {
        AssertUtils.error(processId == null || processId <= 0, "消息没有关联有效的 OA 流程！");
        List<ProcessToDoVo> matches = queryMyTodo(shId, userId, null, null, ProcessTypeEnum.OA_APPLY.getType(), true,
                adminBranch, null, null, null, null, null, processId);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private List<ProcessToDoVo> queryMyTodo(Integer shId, Long userId, Integer page, Integer limit,
                                           Integer processType, boolean isConsole, Integer currentAdminBranch,
                                           String applyUserCompany, String applySubject, String remark,
                                           String applyUserName, String applyUserMobile, Long messageProcessId) {
        XhyAdmin admin = adminService.getByUserId(userId);

        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
        Integer adminBranch = null;
        if (admin != null) {
            adminBranch = currentAdminBranch == null ? admin.getAdminBranch() : currentAdminBranch;
        }

        if (!isConsole) {
            assembleCompanyOpUsers(shId, userId, operateUsers);
        }
        // 任职查询必须先完成，避免消费待办主查询的分页上下文。
        List<OfferBranchJobBo> offerBranchJobPairs = resolveOfferBranchJobPairs(shId, userId);
        List<Long> processIds = null;
        if (messageProcessId != null) {
            processIds = Collections.singletonList(messageProcessId);
        } else {
            if (CommonUtil.isNotBlank(applySubject)) {
                if (processType != null || isConsole) {
                    // 控制台 / 管理端：仍需先选类型，走原单类型搜索（未选类型时保持原有断言）
                    processIds = searchApplySubject(shId, processType, applySubject);
                } else {
                    // 会员端跨类型搜索：先取当前用户待办可见候选，再按列表显示标题过滤
                    processIds = filterMemberCandidates(shId, applySubject,
                            processMapper.findMemberTodoCandidates(shId, operateUsers, adminBranch, userId, offerBranchJobPairs));
                    if (processIds.isEmpty()) {
                        return new ArrayList<>();
                    }
                }
            }
            PageHelper.startPage(page, limit);
        }
        List<ProcessToDoVo> processList = processMapper.findByOperateUser(shId, operateUsers, adminBranch, processType, isConsole, userId,
                applyUserCompany, remark, applyUserName, applyUserMobile, processIds,
                offerBranchJobPairs);
        setInfo(shId, processList);
        return processList;
    }

    @Override
    public List<ProcessToDoVo> getMyTodo(XhyAdmin admin) {
        List<Long> operateUsers = processTemplateService.getOperateUsers(admin.getShId(), admin.getUserId());
        Integer adminBranch = admin.getAdminBranch();
        List<OfferBranchJobBo> offerBranchJobPairs = resolveOfferBranchJobPairs(admin.getShId(), admin.getUserId());

        PageHelper.startPage(1, 20);
        List<ProcessToDoVo> processList = processMapper.findByOperateUser(admin.getShId(), operateUsers, adminBranch, null, true, admin.getUserId(),
                null, null, null, null, null,
                offerBranchJobPairs);

        setInfo(admin.getShId(), processList);
        return processList;
    }

    /**
     * 「我在任任职的(机构, 职务)」列表：待办按它匹配任职类节点（分支机构任职 / 理事会任职）。
     * 取不到（无在任任职）返回 null，XML 里用 {@code != null} 判断，不会渲染空 in 语法。
     */
    private List<OfferBranchJobBo> resolveOfferBranchJobPairs(Integer shId, Long userId) {
        List<OfferBranchJobBo> pairs = memberOfferReadSpi.listActiveOfferBranchJobsByUserId(shId, userId);
        return CollUtil.isEmpty(pairs) ? null : pairs;
    }

    @Override
    public Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
                                         String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
        if (userId == 0) {
            return Maps.newHashMap();
        }
        XhyAdmin admin = adminService.getByUserId(userId);
        boolean isAdmin = admin != null;
        List<Long> groupIds = resolveUserGroupIds(shId, userId);
        Map<String, Object> map = Maps.newHashMap();

        List<Long> processIds = null;
        if (CommonUtil.isNotBlank(applySubject)) {
            if (processType != null) {
                processIds = searchApplySubject(shId, processType, applySubject);
            } else {
                // 会员端跨类型搜索：先取已办可见候选（与 getMyDeal 同口径，groupIds 传 null），再按显示标题过滤
                processIds = filterMemberCandidates(shId, applySubject,
                        processMapper.findMemberDealCandidates(shId, userId, isAdmin));
                if (processIds.isEmpty()) {
                    return emptyListResult();
                }
            }
        }
        PageHelper.startPage(page, limit);
        List<ProcessToDoVo> processList = processMapper.getMyDeal(shId, userId, null, processType,
                applyUserCompany, remark, applyUserName, applyUserMobile, processIds, isAdmin);
        setInfo(shId, processList);
        map.put("list", processList);
        map.put("count", ((int) PageInfo.of(processList).getTotal()));
        return map;
    }

    private List<Long> searchApplySubject(Integer shId, Integer processType, String applySubject) {
        List<Long> processIds = null;
        if (CommonUtil.isNotBlank(applySubject)) {
            AssertUtils.error(processType == null, "请选择申请类型！");
            ProcessMetadataProvider provider = metadataRegistry.get(processType);
            if (provider != null) {
                processIds = provider.searchApplySubject(shId, applySubject);
            }
            AssertUtils.error(processIds == null || processIds.isEmpty(), "未找到匹配的申请事项！");
        }

        return processIds;
    }

    @Override
    public Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit) {
        return getMyApply(shId, userId, page, limit, null);
    }

    @Override
    public Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, String applySubject) {
        List<Long> processIds = null;
        if (CommonUtil.isNotBlank(applySubject)) {
            // 会员端跨类型搜索：先取申请可见候选，再按显示标题过滤
            processIds = filterMemberCandidates(shId, applySubject,
                    processMapper.findMemberApplyCandidates(shId, userId));
            if (processIds.isEmpty()) {
                return emptyListResult();
            }
        }
        PageHelper.startPage(page, limit);
        List<ProcessToDoVo> processList = processMapper.getMyApply(shId, userId, processIds);

        setInfo(shId, processList);

        Map<String, Object> map = Maps.newHashMap();
        map.put("list", processList);
        map.put("count", ((int) PageInfo.of(processList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit) {
        return getMyCc(shId, userId, page, limit, null);
    }

    @Override
    public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit, String applySubject) {
        List<Long> processIds = null;
        if (CommonUtil.isNotBlank(applySubject)) {
            // 会员端跨类型搜索：先取抄送可见候选，再按显示标题过滤
            processIds = filterMemberCandidates(shId, applySubject,
                    processMapper.findMemberCcCandidates(shId, userId));
            if (processIds.isEmpty()) {
                return emptyListResult();
            }
        }
        PageHelper.startPage(page, limit);
        List<ProcessToDoVo> processList = processMapper.getMyCc(shId, userId, processIds);
        setInfo(shId, processList);

        Map<String, Object> map = Maps.newHashMap();
        map.put("list", processList);
        map.put("count", ((int) PageInfo.of(processList).getTotal()));
        return map;
    }

    @Override
    public int countMyTodo(Integer shId, Long userId, boolean isConsole) {
        return countMyTodo(shId, userId, isConsole, null);
    }

    @Override
    public int countMyTodo(Integer shId, Long userId, boolean isConsole, Integer currentAdminBranch) {
        if (userId == null || userId == 0) {
            return 0;
        }
        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);

        XhyAdmin admin = adminService.getByUserId(userId);
        Integer adminBranch = admin == null ? 0 : currentAdminBranch == null ? admin.getAdminBranch() : currentAdminBranch;

        if (!isConsole) {
            assembleCompanyOpUsers(shId, userId, operateUsers);
        }

        return processMapper.countByOperateUser(shId, operateUsers, adminBranch, isConsole, userId,
                resolveOfferBranchJobPairs(shId, userId));
    }

    private List<Long> resolveUserGroupIds(Integer shId, Long userId) {
        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
        return operateUsers.stream()
                .filter(id -> !Objects.equals(id, userId))
                .collect(Collectors.toList());
    }

    private void assembleCompanyOpUsers(Integer shId, Long userId, List<Long> operateUsers) {
        List<Long> companyIds = memberUserSpi.getCompanyIdsByUserMemberInfo(userId, 2);
        if (CollUtil.isNotEmpty(companyIds)) {
            operateUsers.addAll(companyIds);
        }
        List<Long> cIds = companyService.getCompanyIdsByAdminIds(shId, Collections.singletonList(userId));
        if (CollUtil.isNotEmpty(cIds)) {
            operateUsers.addAll(cIds);
        }
    }

    private void setInfo(Integer shId, List<ProcessToDoVo> processList) {
        List<Long> processIds = processList.stream().map(ProcessToDoVo::getId).collect(Collectors.toList());
        final Map<Long, ProcessUserBo> processUserBoMap = CollUtil.isNotEmpty(processIds)
                ? processOperateUserService.getCurOperateUserInfo(shId, processIds)
                : new HashMap<>();
        Map<Long, XhyProcessLog> processLogMap = new HashMap<>();
        if (CollUtil.isNotEmpty(processList)) {
            List<XhyProcessLog> processLogs = processLogService.listLatestLogsByProcessIds(shId, processIds);
            processLogMap = processLogs.stream().collect(Collectors.toMap(XhyProcessLog::getProcessId, e -> e, (a, b) -> a));
        }

        List<Long> userIds = processList.stream().map(ProcessToDoVo::getApplyUser).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, UserBo> userMap = CommonUtil.collectionIsNotNull(userIds)
                ? memberUserSpi.getByIds(userIds) : new HashMap<>();
        Map<Long, String> subjectTitleMap = new HashMap<>();
        Map<Long, String> oaTemplateTitleMap = new HashMap<>();
        Map<Integer, List<ProcessToDoVo>> typeMap = processList.stream()
                .filter(item -> item.getProcessType() != null)
                .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType));
        for (Integer processType : typeMap.keySet()) {
            List<Long> subjectIds = typeMap.get(processType).stream()
                    .map(ProcessToDoVo::getSubjectId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (subjectIds.isEmpty()) {
                continue;
            }
            if (Objects.equals(processType, ProcessTypeEnum.OA_APPLY.getType())) {
                OaTodoListMeta oaMeta = oaApplyService.getTodoListMeta(shId, subjectIds);
                subjectTitleMap.putAll(oaMeta.getApplySubjectMap());
                oaTemplateTitleMap.putAll(oaMeta.getTemplateTitleMap());
                continue;
            }
            ProcessMetadataProvider provider = metadataRegistry.get(processType);
            if (provider != null) {
                Map<Long, String> subjectMap = provider.getApplySubject(shId, subjectIds);
                if (subjectMap != null && !subjectMap.isEmpty()) {
                    subjectTitleMap.putAll(subjectMap);
                }
            }
        }

        for (ProcessToDoVo process : processList) {
            UserBo user = userMap.getOrDefault(process.getApplyUser(), new UserBo());
            process.setApplyUserName(user.getUsername());
            process.setApplyUserCompany(user.getCompanyName());
            process.setApplyUserMobile(user.getMobile());
            process.setApplyUserJobName(user.getJobName());
            process.setApplySubject(subjectTitleMap.getOrDefault(process.getSubjectId(), ""));
            if (Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType())) {
                process.setProcessTemplateName(oaTemplateTitleMap.get(process.getSubjectId()));
            }
            XhyProcessLog processLog = processLogMap.get(process.getId());
            if (processLog != null && (processLog.getOperateStatus() == -1 || processLog.getOperateStatus() == -2)) {
                process.setRejectRemark(processLog.getRemark());
            }
        }

        processList.forEach(process -> process.setProcessUserBo(processUserBoMap.get(process.getId())));
    }

    /* ==================== 会员端跨类型搜索（任务 4162） ==================== */

    /**
     * 会员端搜索：把「当前 Tab 可见候选」按列表显示标题过滤成 processId 集合。
     *
     * <p>标题与列表同源：OA 走 {@code getTodoListMeta}（取 apply_reason），其他类型走
     * {@link ProcessMetadataProvider#getApplySubject}，不另写一套组成字段 SQL。
     * 命中为空返回空集合（调用方直接回空列表，不进列表 Mapper、不起 PageHelper）；</p>
     */
    private List<Long> filterMemberCandidates(Integer shId, String applySubject, List<ProcessToDoVo> candidates) {
        long start = System.currentTimeMillis();
        String keyword = normalizeKeyword(applySubject);
        if (StringUtils.isEmpty(keyword) || CollUtil.isEmpty(candidates)) {
            return Collections.emptyList();
        }
        if (candidates.size() > MAX_VISIBLE_CANDIDATES) {
            // 不能用前 2000 条继续搜：截断后的结果会被误当成完整结果
            throw new ValidateException(MSG_VISIBLE_TOO_LARGE);
        }
        Map<Integer, List<Long>> subjectIdsByType = candidates.stream()
                .filter(item -> item.getProcessType() != null && item.getSubjectId() != null)
                .collect(Collectors.groupingBy(ProcessToDoVo::getProcessType,
                        Collectors.mapping(ProcessToDoVo::getSubjectId, Collectors.toList())));
        Map<Long, String> titleMap = new HashMap<>();
        for (Map.Entry<Integer, List<Long>> entry : subjectIdsByType.entrySet()) {
            List<Long> subjectIds = entry.getValue().stream().distinct().collect(Collectors.toList());
            try {
                titleMap.putAll(loadDisplaySubjectMap(shId, entry.getKey(), subjectIds));
            } catch (Exception e) {
                // 某一类型取不到标题就整次失败，禁止返回残缺结果
                logger.error("会员端搜索取显示标题失败，shId={}, processType={}, size={}",
                        shId, entry.getKey(), subjectIds.size(), e);
                throw new ValidateException(MSG_SEARCH_UNAVAILABLE);
            }
        }
        Set<Long> hits = new LinkedHashSet<>();
        for (ProcessToDoVo candidate : candidates) {
            String title = titleMap.get(candidate.getSubjectId());
            if (StringUtils.isNotBlank(title) && title.contains(keyword)) {
                hits.add(candidate.getId());
            }
        }
        if (hits.size() > MAX_TITLE_HITS) {
            throw new ValidateException(MSG_HITS_TOO_MANY);
        }
        logger.info("会员端列表搜索（显示标题过滤）：shId={}, 候选={}, 类型数={}, 命中={}, 耗时={}ms",
                shId, candidates.size(), subjectIdsByType.size(), hits.size(), System.currentTimeMillis() - start);
        return new ArrayList<>(hits);
    }

    /**
     * 按流程类型批量取列表显示标题（与 setInfo 同一来源），跨服务类型用小批大小避免 URL 过长。
     */
    private Map<Long, String> loadDisplaySubjectMap(Integer shId, Integer processType, List<Long> subjectIds) {
        if (CollUtil.isEmpty(subjectIds)) {
            return Collections.emptyMap();
        }
        if (Objects.equals(processType, ProcessTypeEnum.OA_APPLY.getType())) {
            OaTodoListMeta meta = oaApplyService.getTodoListMeta(shId, subjectIds);
            if (meta == null || meta.getApplySubjectMap() == null) {
                return Collections.emptyMap();
            }
            return meta.getApplySubjectMap();
        }
        ProcessMetadataProvider provider = metadataRegistry.get(processType);
        if (provider == null) {
            return Collections.emptyMap();
        }
        if (Objects.equals(processType, ProcessTypeEnum.ARTICLE_AUDIT.getType())
                || Objects.equals(processType, ProcessTypeEnum.PROJECT_APPLY.getType())) {
            return BatchExecutor.batchMap(logger, subjectIds, CROSS_SERVICE_BATCH_SIZE,
                    ids -> provider.getApplySubject(shId, ids));
        }
        return BatchExecutor.batchMap(subjectIds, ids -> provider.getApplySubject(shId, ids));
    }

    /** 关键词归一：去首尾空白，超长截断（小程序 maxlength 已是 50，后端兜底）。 */
    private String normalizeKeyword(String applySubject) {
        if (applySubject == null) {
            return null;
        }
        String keyword = applySubject.trim();
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            keyword = keyword.substring(0, MAX_KEYWORD_LENGTH);
        }
        return keyword;
    }

    private Map<String, Object> emptyListResult() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("list", new ArrayList<>());
        map.put("count", 0);
        return map;
    }

    /* ==================== 会员端详情/日志/节点/导出 可见性与入口（任务 4162） ==================== */

    @Override
    @DataSource(DataSourceType.WRITE)
    public XhyOaApplyVo getMemberOaApplyDetail(Integer shId, Long applyId, Long userId) {
        XhyOaApplyVo detail = oaApplyService.applyDetail(shId, applyId);
        if (detail == null) {
            throw new ValidateException(MSG_NO_PERMISSION);
        }
        if (detail.getProcessId() == null) {
            // 还没起流程的表单只能申请人自己看
            if (!Objects.equals(detail.getApplyUser(), userId)) {
                throw new ValidateException(MSG_NO_PERMISSION);
            }
            return detail;
        }
        assertMemberCanView(shId, requireMemberProcess(shId, detail.getProcessId()), userId);
        return detail;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhyProcessLog> getMemberProcessLogs(Integer shId, Long processId, Long userId) {
        assertMemberCanView(shId, requireMemberProcess(shId, processId), userId);
        return processLogService.findByProcessId(shId, processId, null);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<ProcessNodeAuditBo> getMemberProcessNodes(Integer shId, Long processId, Long userId) {
        assertMemberCanView(shId, requireMemberProcess(shId, processId), userId);
        return processInstanceService.getProcessNodes(processId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String exportMemberProcessDoc(Integer shId, Long processId, Long userId) {
        XhyProcess process = requireMemberProcess(shId, processId);
        // 审批文件只对 OA 流程生成
        AssertUtils.error(!Objects.equals(process.getProcessType(), ProcessTypeEnum.OA_APPLY.getType()), MSG_NO_PERMISSION);
        assertMemberCanView(shId, process, userId);
        return processLogService.exportProcessLog2Doc(processId);
    }

    /**
     * 会员端按流程 id 取内容前的统一可见性判定：申请人、已办审批人、抄送人、当前待办操作人四选一。
     */
    private void assertMemberCanView(Integer shId, XhyProcess process, Long userId) {
        if (process == null || userId == null || userId <= 0) {
            throw new ValidateException(MSG_NO_PERMISSION);
        }
        if (Objects.equals(process.getApplyUser(), userId)) {
            return;
        }
        if (CollUtil.isNotEmpty(processLogService.findByProcessId(shId, process.getId(), userId))) {
            return;
        }
        if (processMapper.existsProcessCc(shId, process.getId(), userId) > 0) {
            return;
        }
        if (existsMemberTodo(shId, process.getId(), userId)) {
            return;
        }
        throw new ValidateException(MSG_NO_PERMISSION);
    }

    /**
     * 子域自己的租户校验：门面的 {@code requireProcess} 是私有方法，跨类调不到；
     * 这里用同一个 {@code selectByPrimaryKeyWithTenant}，语义与文案保持一致。
     */
    private XhyProcess requireMemberProcess(Integer shId, Long processId) {
        if (processId == null) {
            throw new ValidateException("流程不存在！");
        }
        XhyProcess process = processMapper.selectByPrimaryKeyWithTenant(processId, shId);
        if (process == null) {
            throw new ValidateException(MSG_NO_PERMISSION);
        }
        return process;
    }

    /**
     * 当前用户是不是该流程的待办操作人：与待办列表同一口径（用户 / 用户组 / 单位 / 分会管理员 / 任职元组）。
     */
    private boolean existsMemberTodo(Integer shId, Long processId, Long userId) {
        List<Long> operateUsers = processTemplateService.getOperateUsers(shId, userId);
        // 会员端（非 console）才能把单位 id 并进操作人，否则会和列表口径不一致
        assembleCompanyOpUsers(shId, userId, operateUsers);
        XhyAdmin admin = adminService.getByUserId(userId);
        Integer adminBranch = admin == null ? null : admin.getAdminBranch();
        List<OfferBranchJobBo> offerBranchJobPairs = resolveOfferBranchJobPairs(shId, userId);
        return processMapper.existsMemberTodo(shId, processId, operateUsers, adminBranch, userId, offerBranchJobPairs) > 0;
    }
}
