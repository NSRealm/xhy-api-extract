package com.declare.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.handler.context.SheetWriteHandlerContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.declare.dao.*;
import com.declare.entity.bo.*;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.DeclareRecordInfoDto;
import com.declare.entity.dto.ExpertCommentDetailDto;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordSearchDto;
import com.declare.entity.dto.MmsDeclareRecordExportDto;
import com.declare.entity.po.*;
import com.declare.entity.vo.DeclareDraftRecordVo;
import com.declare.entity.vo.DeclareResultMessageReqVo;
import com.declare.entity.vo.ProjectDeclarationCommitCountVo;
import com.declare.enums.DeclareDocTemplateTypeEnum;
import com.declare.enums.DeclareStaticFieldPool;
import com.declare.enums.MmsDeclareRecordCategoryEnum;
import com.declare.event.DeclareRecordNoGenerateEvent;
import com.declare.mapper.XhyDeclareElectionSubjectRefMapper;
import com.declare.service.*;
import com.declare.service.support.ProjectDeclareRecordQuerySupport;
import com.declare.util.DeclareAttachmentExportUtils;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.shy.common.auth.AuthContext;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.*;
import com.shy.common.client.*;
import com.shy.common.dto.*;
import com.shy.common.dto.export.DeclareApplyExportDto;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.dto.export.TypePageExportContextBo;
import com.shy.common.dto.export.TypePageExtraFieldDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.entity.Pair;
import com.shy.common.enums.*;
import com.shy.common.exception.BizException;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FormExportUtils;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.MaterialRejectFieldMarkDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.*;
import com.shy.common.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import static com.declare.enums.DeclareStaticFieldPool.*;

@Service
public class ProjectDeclarationServiceImpl implements ProjectDeclarationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProjectDeclarationServiceImpl.class);
    /**
     * 申报记录补号幂等锁前缀（按 recordId，对齐会员编号 member:no:fill:）
     */
    private static final String DECLARE_RECORD_NO_FILL_LOCK = "declare:record:no:fill:";
    /**
     * 控制台按编号取/改申报时，不存在、跨协会、跨分支统一用这一句，不区分具体原因。
     */
    private static final String NO_DECLARATION_PERMISSION = "项目申报不存在或无权限";
    @Resource
    private XhyProjectDeclarationDao projectDeclarationDao;
    @Resource
    private XhyProjectExpertAcceptanceDao expertAcceptanceDao;
    @Resource
    private XhyProjectDeclareRecordDao projectDeclareRecordDao;
    @Resource
    private XhyProjectDeclarationTypeDao projectDeclarationTypeDao;
    @Autowired
    private ProjectTypeService projectTypeService;
    @Autowired
    private AsyncService asyncService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Autowired
    private TokenUtils tokenUtil;
    @Resource
    private XhyProjectDeclareRecordCompanyDao projectDeclareRecordCompanyDao;
    @Resource
    private XhyProjectDeclareRecordUserDao projectDeclareRecordUserDao;
    // 申报记录（含关联单位/人员）查询支撑：本类保留对外方法做转发，ExpertGroupServiceImpl 直接用它（解环 #4049 环7）
    @Resource
    private ProjectDeclareRecordQuerySupport projectDeclareRecordQuerySupport;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private ApiClient apiClient;
    @Resource
    private ExportTaskClient exportTaskClient;
    @Resource
    private FormClient formClient;
    @Resource
    private FormDocClient formDocClient;
    @Resource
    private MessagePushClient messagePushClient;
    @Autowired
    private ExpertGroupService expertGroupService;
    @Resource
    private MemberClient memberClient;
    @Autowired
    private UserClient userClient;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private ProcessClient processClient;
    // 部门数据在 shy_dep 库（由 xhy-api 提供），declare-service 不能跨库直读，列表过滤与保存校验都走它
    @Resource
    private AdminClient adminClient;
    @Resource
    private ProjectResultTypeService resultTypeService;
    @Resource
    private ProjectDeclareAuditRoleService declareAuditRoleService;
    @Autowired
    private ProjectDeclarationDocTemplateService docTemplateService;
    @Autowired
    private XhyProjectExpertGroupRecordDao groupRecordDao;
    @Autowired
    private XhyProjectExpertGroupDao expertGroupDao;
    @Autowired
    private DeclarationFormService declarationFormService;
    @Autowired
    private XhyProjectDeclarationResultLogDao declarationResultLogDao;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;
    @Resource
    private ExpertReviewSubmissionService submissionService;
    @Resource
    private ProjectExpertScoreCategoryService projectExpertScoreCategoryService;
    @Resource
    private XhyProjectExpertCategoryScoreRecordDao categoryScoreRecordDao;
    @Resource
    private XhyDeclareVoteRecordRefDao declareVoteRecordRefDao;
    @Resource
    private XhyDeclareElectionSubjectRefMapper electionSubjectRefMapper;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;
    /**
     * 草稿列表单位/人员题 fieldId：写入后 10 分钟过期，最多 256 条
     */
    private final Cache<String, DraftNameFieldIds> draftNameFieldCache = CacheBuilder.newBuilder().expireAfterWrite(10, TimeUnit.MINUTES).maximumSize(256).build();

    @Override
    public XhyPage<XhyProjectDeclarationBo> getList(Integer shId, String title, Boolean publishStatus, Integer page, Integer size, boolean isConsole, Boolean isMember, Integer branchId, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        Long userId = principal.getUserId();
        Integer listBranchId = resolveListBranchId(isConsole, branchId, request);
        // 按登录管理员身份解析部门可见范围：null = 不过滤；集合 = 只看「分支机构 + 不限部门 + 我的部门」。
        // 同一份集合要同时传给列表与下面两处卡片统计，保证列表条数和顶部数字口径一致。
        List<Long> manageDeptIds = resolveManageDeptIds(isConsole, principal, listBranchId, shId);
        XhyPage<XhyProjectDeclarationBo> projectDeclarationBoPage = projectDeclarationDao.getList(shId, title, publishStatus, isMember, listBranchId, manageDeptIds, page, size);
        fillBranchDisplay(shId, projectDeclarationBoPage);
        List<XhyProjectDeclarationBo> declarations = projectDeclarationBoPage.getRecords();
        if (declarations.isEmpty()) {
            // 当前页没有可见主题时，卡片仍按记录列表口径计数，避免已下线主题上的申报和草稿显示为 0。
            if (!isConsole) {
                fillMmsDeclarationCardNum(projectDeclarationBoPage, shId, getMmsUserIds(shId, userId));
            }
            return projectDeclarationBoPage;
        }
        if (isConsole) {
            // 秘书处沿用原统计：草稿和已撤回不计申报数量，也不因存在这两类记录扣减待申报。
            // 卡片统计必须带同一份管理部门条件，否则普通管理员会看到「列表少了、顶部数字还含别的部门」。
            List<Long> allDecIds = projectDeclarationDao.getAllDecIds(shId, null, isMember, listBranchId, manageDeptIds);
            List<ProjectDeclarationCommitCountVo> commitCount = BatchExecutor.batch(allDecIds, batch -> projectDeclareRecordDao.getCommitCount(shId, batch, null));
            Map<Long, Integer> countMap = commitCount.stream().collect(Collectors.toMap(ProjectDeclarationCommitCountVo::getDecId, ProjectDeclarationCommitCountVo::getNumber));
            declarations.forEach(e -> e.setDeclareNum(countMap.getOrDefault(e.getId(), 0)));
            projectDeclarationBoPage.setDoneNum(commitCount.stream().mapToInt(ProjectDeclarationCommitCountVo::getNumber).sum());
            projectDeclarationBoPage.setTodoNum((int) (projectDeclarationBoPage.getTotal() - commitCount.size()));
            projectDeclarationBoPage.setAllNum(projectDeclarationDao.getAllDecIds(shId, publishStatus, isMember, listBranchId, manageDeptIds).size());
            return projectDeclarationBoPage;
        }
        // 行内数量只统计当前可见主题，已下线主题不出现在「我要申报」表格里。
        List<Long> decIds = projectDeclarationDao.getAllDecIds(shId, title, publishStatus, isMember);
        List<Long> countDecIds = decIds;
        List<Long> countUserIds = getMmsUserIds(shId, userId);
        List<ProjectDeclarationCommitCountVo> submittedCount = projectDeclareRecordDao.getSubmittedCount(shId, countDecIds, countUserIds);
        List<ProjectDeclarationCommitCountVo> allRecordCount = projectDeclareRecordDao.getAllRecordCount(shId, countDecIds, countUserIds);
        Map<Long, Integer> submittedMap = submittedCount.stream().collect(Collectors.toMap(ProjectDeclarationCommitCountVo::getDecId, ProjectDeclarationCommitCountVo::getNumber));
        declarations.forEach(e -> e.setDeclareNum(submittedMap.getOrDefault(e.getId(), 0)));
        // 行内入口用含草稿总数，用户才能从这一行进入尚未提交的记录。
        Map<Long, Integer> allRecordMap = allRecordCount.stream().collect(Collectors.toMap(ProjectDeclarationCommitCountVo::getDecId, ProjectDeclarationCommitCountVo::getNumber));
        declarations.forEach(e -> e.setAllRecordNum(allRecordMap.getOrDefault(e.getId(), 0)));
        Set<Long> recordedDecIds = allRecordCount.stream().map(ProjectDeclarationCommitCountVo::getDecId).collect(Collectors.toSet());
        declarations.forEach(e -> e.setHasRecord(recordedDecIds.contains(e.getId())));
        // 顶部卡片不按可见主题截断，已下线主题上的记录仍计入，与点进去的列表总数一致。
        fillMmsDeclarationCardNum(projectDeclarationBoPage, shId, countUserIds);
        int todoNum = Math.max(0, decIds.size() - allRecordCount.size());
        projectDeclarationBoPage.setTodoNum(todoNum);
        projectDeclarationBoPage.setAllNum(decIds.size());
        return projectDeclarationBoPage;
    }

    /**
     * 顶部已申报、草稿与点进去的默认记录列表同一口径，不限当前可见主题。
     */
    private void fillMmsDeclarationCardNum(XhyPage<XhyProjectDeclarationBo> page, Integer shId, List<Long> userIds) {
        // 没有有效用户时不能去掉 user 条件，否则会把整个协会的记录算进来。
        if (CollUtil.isEmpty(userIds)) {
            page.setSubmittedNum(0);
            page.setDraftNum(0);
            page.setDoneNum(0);
            return;
        }
        MmsDeclareRecordSearchDto submittedSearch = new MmsDeclareRecordSearchDto();
        submittedSearch.setRecordCategory(MmsDeclareRecordCategoryEnum.SUBMITTED);
        MmsDeclareRecordSearchDto draftSearch = new MmsDeclareRecordSearchDto();
        draftSearch.setRecordCategory(MmsDeclareRecordCategoryEnum.DRAFT);
        int submittedNum = projectDeclareRecordDao.countMmsUserCommit(shId, userIds, submittedSearch);
        int draftNum = projectDeclareRecordDao.countMmsUserCommit(shId, userIds, draftSearch);
        page.setSubmittedNum(submittedNum);
        page.setDraftNum(draftNum);
        page.setDoneNum(submittedNum + draftNum);
    }

    /**
     * 控制台分支身份忽略前端传入的所属，只看自己的。申报人列表不按所属过滤。
     */
    private Integer resolveListBranchId(boolean isConsole, Integer requestBranchId, HttpServletRequest request) {
        if (!isConsole) {
            return null;
        }
        XhyPrincipal principal = request == null ? tokenUtils.getPrincipal() : tokenUtils.getPrincipal(request);
        if (principal != null && principal.getAdminBranch() != 0) {
            return principal.getAdminBranch();
        }
        return requestBranchId;
    }

    /**
     * 解析列表要按「我的部门」收窄的部门 id 集合：null = 不按部门过滤；集合（可能为空）= 按部门过滤。
     * <p>
     * 只有控制台（console）普通管理员（isAdmin 小于 2）查「全部/总会」时才需要收窄：高管/超管看全部；
     * 分支身份或筛选了具体分支机构时只查该分支的申报（分支申报不参与部门过滤），都无需调部门接口。
     */
    private List<Long> resolveManageDeptIds(boolean isConsole, XhyPrincipal principal, Integer listBranchId, Integer shId) {
        if (!isConsole || principal == null || principal.getIsAdmin() >= 2 || (listBranchId != null && listBranchId > 0)) {
            return null;
        }
        // 登录态没有有效用户 id 时无从判断所属部门：按「无部门」收窄（只看不限部门 + 分支机构），不调远端
        Long userId = principal.getUserId();
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        Integer deptShId = principal.getShId() != null && principal.getShId() > 0 ? principal.getShId() : shId;
        // 协会 id 无效时无从查部门：按「无部门」收窄（只看不限部门 + 分支机构），避免用必传参数发一次必然失败的 RPC
        if (deptShId == null || deptShId <= 0) {
            return Collections.emptyList();
        }
        List<Long> deptIds;
        try {
            // 部门在 shy_dep 库（xhy-api），declare-service 不能跨库直读，只能 Feign；本方法 private 不受数据源切面影响
            deptIds = adminClient.listDeptIdsByUserId(deptShId, userId);
        } catch (Exception e) {
            // 不降级：取不到部门时若静默按「无部门」少看，管理员会以为申报丢了且无从发现，直接报错让用户重试
            log.error("【项目申报】获取管理员所属部门失败,shId:{},userId:{}", deptShId, userId, e);
            throw new BizException("获取管理员所属部门失败，请稍后重试");
        }
        // 「无部门」服务端返回空集合（不会返回 null），能解出 null 说明响应体异常，
        // 同样按取部门失败处理：不能当成「无部门」静默少看，更不能透传给 DAO（DAO 会把 null 当「不加条件」放开看全部）
        if (deptIds == null) {
            log.error("【项目申报】获取管理员所属部门返回为空,shId:{},userId:{}", deptShId, userId);
            throw new BizException("获取管理员所属部门失败，请稍后重试");
        }
        return deptIds;
    }

    /**
     * 校验「管理部门」属于本协会未删除的部门。
     * <p>
     * 部门在 shy_dep 库（xhy-api），declare-service 不能跨库直读；校验放在本地写库之前，
     * 避免先写库再回滚、扩大事务与锁范围。Feign 异常一律拒绝保存（不静默放行），
     * 否则可能把伪造/越权部门写进库，导致该申报对真实部门成员不可见。
     */
    private void assertManageDeptValid(Integer shId, Long manageDeptId) {
        // 协会 id 无效时不可能校验出合法部门：直接按非法部门拒绝，避免发必传参数为空的无效 RPC
        if (shId == null || shId <= 0) {
            throw new BizException("管理部门无效，请重新选择");
        }
        List<Long> deptIds;
        try {
            deptIds = adminClient.listDeptIds(shId);
        } catch (Exception e) {
            log.error("【项目申报】校验管理部门失败,shId:{},manageDeptId:{}", shId, manageDeptId, e);
            throw new BizException("校验管理部门失败，请稍后重试");
        }
        // 部门清单为空说明本协会没有可选部门，传入的 id 一定非法，不能因为「查不到」就放行
        if (deptIds == null || !deptIds.contains(manageDeptId)) {
            throw new BizException("管理部门无效，请重新选择");
        }
    }

    private void applyBranchOnCreate(XhyProjectDeclarationBo declaration) {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        if (principal != null && principal.getAdminBranch() != 0) {
            declaration.setBranchId(principal.getAdminBranch());
            return;
        }
        if (declaration.getBranchId() == null) {
            declaration.setBranchId(0);
        }
    }

    /**
     * 分支身份强制写回自己的所属。总会未传所属时不改原值，避免上下线等局部更新把所属清成总会。
     */
    private void applyBranchOnUpdate(XhyProjectDeclarationBo declaration) {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        if (principal != null && principal.getAdminBranch() != 0) {
            declaration.setBranchId(principal.getAdminBranch());
        }
    }

    private void applyBranchOnCopy(XhyProjectDeclarationBo declaration) {
        XhyPrincipal principal = tokenUtils.getPrincipal();
        if (principal != null && principal.getAdminBranch() != 0) {
            declaration.setBranchId(principal.getAdminBranch());
            return;
        }
        if (declaration.getBranchId() == null) {
            declaration.setBranchId(0);
        }
    }

    private void fillBranchDisplay(Integer shId, XhyPage<XhyProjectDeclarationBo> page) {
        if (page == null || shId == null) {
            return;
        }
        ChamberBo chamber = chamberClient.getById(shId);
        boolean haveBranch = chamber != null && Objects.equals(chamber.getHaveBranch(), 1);
        page.setHaveBranch(haveBranch);
        String chamberName = "";
        if (chamber != null) {
            chamberName = StringUtils.isNotBlank(chamber.getShortName()) ? chamber.getShortName() : StringUtils.defaultString(chamber.getName());
        }
        Map<Integer, String> branchNames = haveBranch ? chamberClient.getBranchName(shId) : Collections.emptyMap();
        if (branchNames == null) {
            branchNames = Collections.emptyMap();
        }
        List<XhyProjectDeclarationBo> records = page.getRecords();
        if (CollUtil.isEmpty(records)) {
            return;
        }
        for (XhyProjectDeclarationBo item : records) {
            Integer ownerBranchId = item.getBranchId() == null ? 0 : item.getBranchId();
            item.setBranchId(ownerBranchId);
            item.setBranchName(ownerBranchId == 0 ? chamberName : branchNames.getOrDefault(ownerBranchId, chamberName));
        }
    }

    @Override
    public XhyProjectDeclarationBo getDetail(Long id) {
        XhyProjectDeclarationBo projectDeclarationBo = projectDeclarationDao.findById(id);
        //获取积分规则
        Integer pointRuleId = apiClient.getPointRuleId(projectDeclarationBo.getShId(), id, UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
        projectDeclarationBo.setPointRuleId(pointRuleId);
        //获取导出模板
        List<XhyProjectDeclarationDocTemplateBo> docTemplates = docTemplateService.getByDeclarationIdAndType(id, DeclareDocTemplateTypeEnum.DECLARE.getKey());
        projectDeclarationBo.setDocTemplates(docTemplates);
        return projectDeclarationBo;
    }

    @Override
    public Long countByManageDept(Integer shId, Long deptId) {
        // 只读计数（com.declare 不在数据源路由切面范围内，实际走主库）：入参缺失直接返回 0；
        // 调用方（部门删除）对接口异常另有保守拒绝逻辑
        if (shId == null || deptId == null) {
            return 0L;
        }
        return projectDeclarationDao.countByManageDept(shId, deptId);
    }

    /**
     * 控制台按申报编号取/改申报前校验所属：不存在、跨协会、不属于当前分支，统一按无权限拒绝。
     * 总会（adminBranch = 0）不限分支；登录协会直接下推到查询条件，不再信任令牌里的平台分支。
     * 小程序、MMS 不调用本方法。
     */
    @Override
    public void checkDeclarationBranch(Long declarationId, XhyPrincipal principal) {
        // 登录协会不合法时视为无权；申报查询同时带 id + sh_id + deleted，避免跨协会命中。
        XhyProjectDeclarationBo declaration = null;
        if (declarationId != null && principal != null && principal.getShId() != null && principal.getShId() > 0) {
            declaration = projectDeclarationDao.selectLimitOne(projectDeclarationDao.getLambdaQueryWrapper().eq(XhyProjectDeclaration::getId, declarationId).eq(XhyProjectDeclaration::getShId, principal.getShId()).eq(XhyProjectDeclaration::getDeleted, false));
        }
        AssertUtils.error(declaration == null, NO_DECLARATION_PERMISSION);
        if (principal.getAdminBranch() == 0) {
            return;
        }
        int ownerBranchId = declaration.getBranchId() == null ? 0 : declaration.getBranchId();
        AssertUtils.error(ownerBranchId != principal.getAdminBranch(), NO_DECLARATION_PERMISSION);
    }

    @Override
    public void create(XhyProjectDeclarationBo declaration) {
        //创建记录
        declaration.create();
        applyBranchOnCreate(declaration);
        // 管理部门：只有所属为总会（branchId=0）的申报可设，分支机构申报强制清空；
        // null / 0 统一落 NULL（0 落库会让该申报对普通管理员全员不可见）；大于 0 校验部门属于本协会。
        // 负值是非法入参必须拒绝：若被归一成「不限制部门」，前端传错数据会被静默吞掉
        Long createManageDeptId = declaration.getManageDeptId();
        if (createManageDeptId != null && createManageDeptId < 0) {
            throw new BizException("管理部门无效，请重新选择");
        }
        // 校验是 Feign，必须放在本地写事务之外（事务内持锁等远端是死锁温床），非法部门也尽早失败
        Integer createBranchId = declaration.getBranchId();
        if (createBranchId != null && createBranchId > 0) {
            declaration.setManageDeptId(null);
        } else if (createManageDeptId != null && createManageDeptId > 0) {
            assertManageDeptValid(declaration.getShId(), createManageDeptId);
        } else {
            declaration.setManageDeptId(null);
        }
        // 其余初始化与保存整体保持原子：用显式事务模板包住，等价于原方法级 @Transactional
        // （其中表单/流程/工作组/积分等跨服务调用是历史实现，本次不调整其事务位置）
        transactionTemplate.executeWithoutResult(status -> {
            if (declaration.getCertId() == null) {
                declaration.setCertId(0);
            }
            //初始化默认tab表单
            Long formId = formClient.initDeclareForm(declaration.getShId(), declaration.getDeclarationSubject());
            declaration.setFormId(formId);
            //初始化流程模板
            Integer template = processClient.addTemplate(declaration.getShId(), declaration.getTitle());
            declaration.setProcessTemplateId(template);
            //初始化专家评审说明表单
            Long acceptanceForm = formClient.createForm(declaration.getShId(), 1, declaration.getTitle() + "-专家评审说明");
            declaration.setExpertAcceptanceForm(acceptanceForm);
            //初始化工作组
            expertGroupService.addGroup(declaration.getShId(), declaration.getId(), null);
            //保存记录
            projectDeclarationDao.save(declaration);
            //创建默认的项目类型
            projectTypeService.initDefaultType(declaration);
            //创建默认的审批结果类型
            resultTypeService.initDefaultType(declaration.getShId(), declaration.getId(), null);
            //创建默认的评审角色权限
            declareAuditRoleService.initDefaultRolePermission(declaration.getShId(), declaration.getId());
            //保存积分规则
            apiClient.addPointRelation(declaration.getPointRuleId(), declaration.getId(), UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
        });
    }

    @Override
    public void update(XhyProjectDeclarationBo declaration) {
        // 所属协会以库里那行为准，忽略入参 shId：否则入口校验通过后仍可把申报搬到别的协会
        XhyProjectDeclarationBo stored = declaration.getId() == null ? null : projectDeclarationDao.findById(declaration.getId());
        AssertUtils.error(stored == null, NO_DECLARATION_PERMISSION);
        declaration.setShId(stored.getShId());
        applyBranchOnUpdate(declaration);
        if (declaration.getDeleted() != null && declaration.getDeleted()) {
            // 删除分支刻意不做部门校验：部门接口不可用或历史脏部门不应阻断申报删除。
            // 多段本地写与跨服务清理保持原有单事务语义：用显式事务模板包住，等价替换原方法级 @Transactional
            transactionTemplate.executeWithoutResult(status -> {
                projectDeclarationDao.removeById(declaration);
                projectDeclareRecordDao.deleteByDeclareId(declaration.getShId(), declaration.getId());
                expertReviewRoundService.deleteRoundByDeclareId(declaration.getShId(), declaration.getId());
                processClient.deleteByParentSubjectId(declaration.getShId(), declaration.getId());
                apiClient.clearPointRelation(declaration.getId(), UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
            });
        } else {
            // 负值管理部门是非法入参，必须拒绝：DAO 三态会把 <=0 统一写 NULL，
            // 静默放行会清掉原有部门、瞬间放大该申报的可见范围
            Long updateManageDeptId = declaration.getManageDeptId();
            if (updateManageDeptId != null && updateManageDeptId < 0) {
                throw new BizException("管理部门无效，请重新选择");
            }
            // 局部更新（如列表上下线）不传 branchId 时沿用库里所属，判断是否分支机构要取最终生效值
            Integer effectiveBranchId = declaration.getBranchId() != null ? declaration.getBranchId() : stored.getBranchId();
            if (effectiveBranchId != null && effectiveBranchId > 0) {
                // 所属为分支机构时管理部门必须为空：传 0 让 DAO 显式写 NULL（禁止 0 落库）
                declaration.setManageDeptId(0L);
            } else if (updateManageDeptId != null && updateManageDeptId > 0 && !updateManageDeptId.equals(stored.getManageDeptId())) {
                // 仅当传入新部门且与库中原值不同才 Feign 校验：列表页上下线会把原 manageDeptId 整行回传，
                // 不变化时多一次 RPC 没有意义；也避免历史异常部门阻断下线/其它编辑。
                // 校验是 Feign，必须在本地写事务之外执行（事务内持锁等远端是死锁温床）
                assertManageDeptValid(declaration.getShId(), updateManageDeptId);
            }
            declaration.update();
            // 本地更新与积分规则同步保持原有单事务语义（积分规则是历史跨服务调用，本次不调整其事务位置）
            transactionTemplate.executeWithoutResult(status -> {
                projectDeclarationDao.updateProjectDeclaration(declaration);
                //保存积分规则
                if (declaration.getPointRuleId() != null) {
                    apiClient.addPointRelation(declaration.getPointRuleId(), declaration.getId(), UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
                }
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Integer shId, Long declarationId, String title) {
        XhyProjectDeclarationBo declaration = getDetail(declarationId);
        // 复制目标一律跟随源申报的协会，忽略入参 shId：否则表单/流程/内容会被复制到别的协会
        shId = declaration.getShId();
        //数据处理
        declaration.copy(title, declaration);
        applyBranchOnCopy(declaration);
        // 复制沿用源申报的管理部门；但复制到分支机构时该字段必须为空（只有总会申报可挂部门）。
        // 落库前同样禁止出现 0：非正值统一归一为 NULL，避免该申报对普通管理员全员不可见
        if (declaration.getBranchId() != null && declaration.getBranchId() > 0) {
            declaration.setManageDeptId(null);
        } else if (declaration.getManageDeptId() != null && declaration.getManageDeptId() <= 0) {
            declaration.setManageDeptId(null);
        }
        String content = declaration.articleContent();
        String url = cosClientUtils.uploadContent(content, shId);
        declaration.setContentUrl(url);
        //复制表单
        Long oldFormId = declaration.getFormId();
        FormCopyResultDto formCopyResult = formClient.copyDecForm(shId, oldFormId);
        declaration.setFormId(formCopyResult.getFormId());
        FormCopyResultDto expertAcceptanceFormCopyResult = formClient.copyDecForm(shId, declaration.getExpertAcceptanceForm());
        declaration.setExpertAcceptanceForm(expertAcceptanceFormCopyResult.getFormId());
        //复制流程
        Integer oldTemplate = declaration.getProcessTemplateId();
        // 节点副本与申报主表使用同一组字段映射，暂存表单也需独立复制。
        ProcessTemplateCopyDto copyDto = new ProcessTemplateCopyDto();
        copyDto.setShId(declaration.getShId());
        copyDto.setTemplateId(oldTemplate);
        copyDto.setFieldIdMap(formCopyResult.getFieldIdMap());
        copyDto.setPageIdMap(formCopyResult.getPageIdMap());
        Integer template = processClient.copyTemplateWithForms(copyDto);
        declaration.setProcessTemplateId(template);
        //新建默认组
        expertGroupService.addGroup(declaration.getShId(), declaration.getId(), null);
        //复制申报类型 以及和表单页关联关系
        Map<Long, Long> pageIdMap = formCopyResult.getPageIdMap();
        Map<Long, Long> typeIdMap = projectTypeService.copy(shId, declarationId, declaration.getId(), pageIdMap);
        //复制申报结果类型
        Map<Long, Long> nodeIdMap = buildCopyNodeIdMap(shId, oldTemplate, template);
        resultTypeService.copy(shId, declarationId, declaration.getId(), nodeIdMap);
        //初始化评审角色权限
        declareAuditRoleService.initDefaultRolePermission(declaration.getShId(), declaration.getId());
        //保存记录
        projectDeclarationDao.save(declaration);
        //复制申报导出模板
        docTemplateService.copy(shId, declarationId, declaration.getId(), formCopyResult.getFieldIdMap(), pageIdMap, typeIdMap, nodeIdMap);
        //复制评分模块，并同步更新复制后表单页的所属评分模块
        Map<Long, Long> categoryIdMap = projectExpertScoreCategoryService.copy(shId, declarationId, declaration.getId());
        remapCopiedFormScoreCategory(shId, template, formCopyResult.getFormId(), expertAcceptanceFormCopyResult.getFormId(), categoryIdMap);
        apiClient.addPointRelation(declaration.getPointRuleId(), declaration.getId(), UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
    }

    /**
     * 更新复制后表单页上的评分模块关联
     */
    private void remapCopiedFormScoreCategory(Integer shId, Integer processTemplateId, Long declareFormId, Long expertAcceptanceFormId, Map<Long, Long> categoryIdMap) {
        if (CollUtil.isEmpty(categoryIdMap)) {
            return;
        }
        formClient.remapPageScoreCategory(shId, declareFormId, categoryIdMap);
        if (expertAcceptanceFormId != null) {
            formClient.remapPageScoreCategory(shId, expertAcceptanceFormId, categoryIdMap);
        }
        List<ProcessNodeBo> newNodes = processClient.getNodesByTemplateId(shId, processTemplateId, null);
        if (CollUtil.isEmpty(newNodes)) {
            return;
        }
        newNodes.stream().filter(node -> ProcessNodeTypeEnum.isExpertNode(node.getType()) && node.getFormId() != null).map(ProcessNodeBo::getFormId).distinct().forEach(formId -> formClient.remapPageScoreCategory(shId, formId, categoryIdMap));
    }

    /**
     * 构造复制后的流程节点映射map
     */
    private Map<Long, Long> buildCopyNodeIdMap(Integer shId, Integer oldTemplate, Integer newTemplate) {
        List<ProcessNodeBo> oldNodes = processClient.getNodesByTemplateId(shId, oldTemplate, null);
        List<ProcessNodeBo> newNodes = processClient.getNodesByTemplateId(shId, newTemplate, null);
        if (CollUtil.isEmpty(oldNodes) || CollUtil.isEmpty(newNodes) || oldNodes.size() != newNodes.size()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> nodeIdMap = new HashMap<>();
        for (int i = 0; i < oldNodes.size(); i++) {
            nodeIdMap.put(oldNodes.get(i).getId(), newNodes.get(i).getId());
        }
        return nodeIdMap;
    }

    @Override
    public Long commitDraft(Integer shId, XhyProjectDeclareRecordBo record) {
        // 管理端保存草稿先校验申报归属，再用登录协会覆盖记录 shId
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(record.getDeclarationId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId), "项目申报不存在或无操作权限");
        record.setShId(shId);
        return commitDraft(record);
    }

    @Override
    public Long commitDraft(XhyProjectDeclareRecordBo record) {
        UserBo user = userClient.findById(record.getUserId());
        AssertUtils.notNull(user, "提交人信息");
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(record.getDeclarationId());
        AssertUtils.notNull(declaration, "项目申报信息");
        validateProjectTypeStatus(record, declaration, true);
        validDeclareRecord(declaration, record);
        //将表单的数据映射写入record
        injectRecordFieldValue(record, declaration.getDeclarationSubject());
        //草稿同样受材料补充节点时间窗约束：新增草稿尚未启动流程，processId 为空时不做校验
        XhyProjectDeclareRecordBo draftRecord = record.getId() == null ? null : projectDeclareRecordDao.findById(record.getId());
        assertNodeFillWindow(draftRecord == null ? null : draftRecord.getProcessId());
        transactionTemplate.execute(e -> {
            if (record.getId() == null) {
                doAddRecord(user, declaration, record, true);
            } else {
                doUpdateRecord(user, declaration, record, true);
            }
            return null;
        });
        return record.getId();
    }

    /**
     * 校验当前流程节点是否处于填报时间窗内。
     * 只有材料补充节点会配置填报时间；窗口外连草稿也不允许保存，避免先存后提交绕过限制。
     * 写库前预校验：流程 audit 抛出的时间窗异常在 commitRecord 中被 catch 吞掉，不能依赖它兜底。
     *
     * @param processId 流程实例 id，未启动流程时为空
     */
    private void assertNodeFillWindow(Long processId) {
        if (processId == null) {
            return;
        }
        ProcessBo process = processClient.getProcessWithCurNode(processId);
        if (process == null || process.getCurrentNode() == null) {
            return;
        }
        ProcessNodeBo currentNode = process.getCurrentNode();
        if (!ProcessNodeTypeEnum.MATERIAL_ADD.getCode().equals(currentNode.getType())) {
            return;
        }
        Date startTime = currentNode.getStartTime();
        Date endTime = currentNode.getEndTime();
        // 未配置时间视为不限填报时间
        if (startTime == null || endTime == null) {
            return;
        }
        Date now = new Date();
        if (now.before(startTime) || now.after(endTime)) {
            throw new ValidateException(String.format("当前不在填报时间内（%s 至 %s），无法提交！", DateUtil.formatDateTime(startTime), DateUtil.formatDateTime(endTime)));
        }
    }

    private void validateProjectTypeStatus(XhyProjectDeclareRecordBo record, XhyProjectDeclarationBo declaration, boolean allowOfflineTypeForExistingDraft) {
        if (record.getProjectTypeId() == null) {
            return;
        }
        XhyProjectDeclarationTypeBo projectTypeBo = projectDeclarationTypeDao.findById(record.getProjectTypeId());
        AssertUtils.notNull(projectTypeBo, "申报类型不存在！");
        AssertUtils.error(!Objects.equals(projectTypeBo.getDeclarationId(), declaration.getId()), "申报类型与当前项目不匹配！");
        if (!Boolean.FALSE.equals(projectTypeBo.getPublishStatus())) {
            return;
        }
        if (!allowOfflineTypeForExistingDraft || record.getId() == null) {
            throw new ValidateException("当前申报类型已下线，无法选择！");
        }
        XhyProjectDeclareRecordBo dbRecord = projectDeclareRecordDao.findById(record.getId());
        if (dbRecord == null || !Objects.equals(dbRecord.getDeclarationId(), declaration.getId()) || !Objects.equals(dbRecord.getProjectTypeId(), record.getProjectTypeId())) {
            throw new ValidateException("当前申报类型已下线，无法选择！");
        }
    }

    @Override
    public void deleteDraft(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        AssertUtils.notNull(record, "申报记录信息");
        if (record.getStatus() == DeclareRecordStageStatusEnum.DRAFT.getValue()) {
            projectDeclareRecordDao.removeById(recordId);
        } else {
            throw new ValidateException("当前项目申报记录已提交，不能删除！");
        }
    }

    @Override
    public ProcessUserBo commitRecord(XhyProjectDeclareRecordBo record, XhyPrincipal principal) {
        UserBo user = userClient.findById(record.getUserId());
        AssertUtils.notNull(user, "提交人信息");
        XhyProjectDeclarationBo declaration = projectDeclarationDao.findById(record.getDeclarationId());
        AssertUtils.notNull(declaration, "项目申报信息");
        validateProjectTypeStatus(record, declaration, false);
        XhyProjectDeclareRecordBo dbRecord;
        if (record.getId() != null) {
            dbRecord = projectDeclareRecordDao.findById(record.getId());
            if (dbRecord == null) {
                throw new ValidateException("参数错误，未找到已提交的申报记录！");
            }
            if (dbRecord.getStatus() == DeclareRecordStageStatusEnum.DECLINED.getValue()) {
                throw new ValidateException("当前项目申报已被拒绝申报，不能再次申报！");
            }
            //校验驳回重填是否超过时限
            if (dbRecord.getStatus() == DeclareRecordStageStatusEnum.REJECTED.getValue() && declaration.getResubmitDeadlineTime() != null && DateUtil.compare(declaration.getResubmitDeadlineTime(), new Date()) < 0) {
                throw new ValidateException("驳回重填已超过时限！");
            }
            record.setProcessId(dbRecord.getProcessId());
        }
        //初次提交需要校验申报时限
        Long processId = record.getProcessId();
        AssertUtils.error(processId == null && declaration.getEndTime() != null && declaration.getEndTime().before(new Date()), "已超过申报截止时间，无法提交！");
        List<FormPageBo> formAnswerMap = record.getFormPages();
        AssertUtils.error(CollUtil.isEmpty(formAnswerMap), "未上传表单信息！");
        //材料补充节点必须在填报时间窗内提交；放在写库前校验，避免流程 audit 异常被 catch 后仍留下脏数据
        assertNodeFillWindow(processId);
        //将表单的数据映射写入record
        injectRecordFieldValue(record, declaration.getDeclarationSubject());
        //校验申报人员是否有重复的情况
        if (declaration.getIsDistinctUser()) {
            //获取所有申报人员的手机号/身份证
            List<String> mobiles = record.getAllUsers().stream().map(UserVo::getMobile).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            List<String> idCards = record.getAllUsers().stream().map(UserVo::getIdCard).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            batchCheckDeclarerDistinctWithThrow(declaration.getId(), mobiles, idCards);
        }
        //校验是否为会员， 如果允许非会员申报，则跳过校验
        boolean isAdmin = Objects.equals(principal.getPrincipalType(), PrincipalType.ADMIN.getType());
        if (!isAdmin) {
            validDeclareRecord(declaration, record);
        }
        //校验项目名称
        if (CommonUtil.isNotBlank(record.getProjectName()) && declaration.getIsCheckRepeat() != null && declaration.getIsCheckRepeat()) {
            checkProjectName(record.getId(), user.getShId(), declaration.getId(), record.getProjectName());
        }
        transactionTemplate.execute(e -> {
            if (record.getId() == null) {
                doAddRecord(user, declaration, record, false);
            } else {
                // 查询当前提交记录
                doUpdateRecord(user, declaration, record, false);
            }
            // 主事务内只发事件：取号放 AFTER_COMMIT，避免 Feign 进提交写事务
            publishRecordNoGenerateIfAbsent(record);
            return null;
        });
        //添加积分
        try {
            if (!isAdmin && record.getMemberId() != null && record.getMemberId() > 0 && processId == null) {
                apiClient.addUserPoint(user.getShId(), record.getMemberId(), record.getUserId(), declaration.getId(), UserPointEnum.PROJECT_DEC_PARTAKE.getAutoType());
            }
        } catch (Exception e) {
            log.error("==========提交项目申报添加积分失败,recordId：{}", record.getId());
        }
        //启动流程
        try {
            if (record.getProcessId() == null) {
                startProcess(user, declaration, record);
            } else {
                ProcessAuditDto processAuditDto = new ProcessAuditDto();
                processAuditDto.setAuditRemark("重新提交材料");
                processAuditDto.setAuditStatus(1);
                processAuditDto.setProcessId(record.getProcessId());
                processAuditDto.setAuditCompany(record.getAuditCompany());
                processAuditDto.setShId(record.getShId());
                processAuditDto.setUserId(user.getId());
                processClient.audit(processAuditDto);
            }
        } catch (Exception e) {
            log.error("==========提交项目申报添加启动流程失败,recordId：{}", record.getId());
        }
        //若该项目申报只有一个工作组 则自动分配申报记录到该工作组
        try {
            List<XhyProjectExpertGroupBo> groupBos = expertGroupDao.getByDeclareId(record.getShId(), record.getDeclarationId(), null);
            if (CollUtil.isNotEmpty(groupBos) && groupBos.size() == 1) {
                expertGroupService.assignExpertGroup(new AssignExpertGroupDto(record.getShId(), Collections.singletonList(record.getId()), groupBos.get(0).getId()), false);
            }
        } catch (ValidateException ignored) {
        } catch (Exception e) {
            log.error("【项目申报】提交记录时自动分配工作组失败！declareId:{},recordId:{},错误信息：", record.getDeclarationId(), record.getId(), e);
        }
        if (record.getProcessId() != null) {
            return processClient.getCurOperateUserInfoByProcessId(record.getShId(), record.getProcessId(), ProcessTypeEnum.PROJECT_APPLY.getType());
        }
        return null;
    }

    public void doUpdateRecord(UserBo user, XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record, boolean isDraft) {
        XhyProjectDeclareRecordBo dbRecord = projectDeclareRecordDao.findById(record.getId());
        setRecordJobName(record);
        //申请人
        record.setProcessId(dbRecord.getProcessId());
        // 编号不跟表单走：重提请求可能带空字符串，整包 updateById 会把已有号清掉，随后被当成空号再领一次
        record.setRecordNo(dbRecord.getRecordNo());
        //重置提交人
        record.setSubmitUsername(user.getUsername());
        record.setSubmitMobile(user.getMobile());
        record.setRejectReason("");
        record.setRejectFieldMarks("");
        //保存表单信息
        saveForm(record.getFormPages(), record.getId(), declaration.getFormId(), user.getId());
        if (!isDraft) {
            //撤回重提
            //材料驳回重提和撤回重提后将状态重置为待审核
            if (dbRecord.getStatus() == -4 || dbRecord.getStatus() == -1) {
                record.setStatus(DeclareRecordStageStatusEnum.PENDING_REVIEW.getValue());
            }
            //保存recordUser和recordCompany信息
            saveRecordExtInfo(record, declaration);
        }
        record.setUpdateTime(new Date());
        //是草稿并且没有开启流程，说明一直没有正式提交过，此时的状态可以置为草稿状态
        //驳回重填保存（非提交）调用的草稿接口，此时有流程了，所以状态不能置为草稿
        if (isDraft && record.getProcessId() == null) {
            record.setStatus(DeclareRecordStageStatusEnum.DRAFT.getValue());
        } else if (dbRecord.getStatus() == DeclareRecordStageStatusEnum.DRAFT.getValue()) {
            //记录申报时间
            record.setDeclareTime(new Date());
            //将草稿变成审核中
            record.setStatus(DeclareRecordStageStatusEnum.PENDING_REVIEW.getValue());
        }
        projectDeclareRecordDao.updateById(record);
    }

    private void startProcess(UserBo user, XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record) {
        if (declaration.getProcessTemplateId() != null) {
            StartProcessRequest request = StartProcessRequest.builder().shId(record.getShId()).subjectId(record.getId()).processType(ProcessTypeEnum.PROJECT_APPLY.getType()).parentSubjectId(declaration.getId()).processTemplateId(declaration.getProcessTemplateId()).applyUserId(user.getId()).auditCompany(record.getAuditCompany()).build();
            ProcessBo processBo = processClient.start(request);
            AssertUtils.error(processBo == null, "流程启动报错，请检查流程配置!");
            record.setProcessId(processBo.getId());
            projectDeclareRecordDao.updateById(record);
        }
    }

    void injectRecordFieldValue(XhyProjectDeclareRecordBo record, Integer declarationSubject) {
        List<FormPageBo> pages = record.getFormPages();
        List<String> allCompany = new ArrayList<>();
        List<UserVo> allUsers = new ArrayList<>();
        for (FormPageBo page : pages) {
            for (PageFieldBo formAnswersBo : page.getPageFieldAnswers()) {
                Map<String, String> answerMap = formAnswersBo.getFields().stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswer, (a, b) -> a));
                if (CollUtil.isEmpty(answerMap)) {
                    continue;
                }
                //保存申报记录属性
                if (Objects.equals(page.getFlag(), SubjectEnum.PROJECT_DECL_MATERIAL.getSubjectType()) || Objects.equals(page.getFlag(), SubjectEnum.DECLARE_PERSON_FORM.getSubjectType()) || Objects.equals(page.getFlag(), SubjectEnum.DECLARE_COMPANY_FORM.getSubjectType())) {
                    ReflectUtils.setProps(answerMap, record);
                }
                if (answerMap.containsKey(companyName.getFieldProperty()) && CommonUtil.isNotBlank(answerMap.get(companyName.getFieldProperty()))) {
                    allCompany.add(answerMap.get(companyName.getFieldProperty()));
                }
                buildUserVo(allUsers, answerMap, record);
            }
        }
        record.setAllCompany(allCompany);
        record.setAllUsers(allUsers);
        if (declarationSubject.equals(DeclarationSubjectEnum.COMPANY.getType())) {
            record.setDeclarer(record.getCompanyName());
        } else if (declarationSubject.equals(DeclarationSubjectEnum.PERSON.getType())) {
            record.setDeclarer(record.getUsername());
        } else if (declarationSubject.equals(DeclarationSubjectEnum.PROJECT.getType())) {
            record.setDeclarer(record.getProjectName());
        }
    }

    private void saveForm(List<FormPageBo> pageBos, Long recordId, Long formId, Long userId) {
        formClient.saveAnswers(pageBos, recordId, formId, userId);
    }

    private void buildUserVo(List<UserVo> allUsers, Map<String, String> answerMap, XhyProjectDeclareRecordBo record) {
        if (StrUtil.isNotBlank(answerMap.get(username.getFieldProperty())) || StrUtil.isNotBlank(answerMap.get(mobile.getFieldProperty())) || StrUtil.isNotBlank(answerMap.get(idCard.getFieldProperty()))) {
            UserVo userVo = new UserVo();
            userVo.setUsername(answerMap.get(username.getFieldProperty()));
            userVo.setMobile(answerMap.get(mobile.getFieldProperty()));
            userVo.setIdCard(answerMap.get(idCard.getFieldProperty()));
            allUsers.add(userVo);
            record.setDeclarerMobile(userVo.getMobile());
        }
    }

    public void doAddRecord(UserBo user, XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record, boolean isDraft) {
        Date now = new Date();
        setRecordJobName(record);
        //提交人
        record.setSubmitUsername(user.getUsername());
        record.setSubmitMobile(user.getMobile());
        if (record.getId() == null) {
            record.setId(SequenceUtils.getLongSequence());
        }
        record.setCreateTime(now);
        record.setUpdateTime(now);
        saveForm(record.getFormPages(), record.getId(), declaration.getFormId(), user.getId());
        if (isDraft) {
            record.setStatus(DeclareRecordStageStatusEnum.DRAFT.getValue());
        } else {
            if (record.getDeclareTime() == null) {
                record.setDeclareTime(new Date());
            }
            record.setStatus(DeclareRecordStageStatusEnum.PENDING_REVIEW.getValue());
        }
        if (!isDraft) {
            //如果没有申报人手机号，则将提交人作为申报人
            if (CommonUtil.isBlank(record.getDeclarerMobile())) {
                record.setDeclarerMobile(user.getMobile());
            }
            addNewCompany(record);
            //保存recordUser和recordCompany信息
            saveRecordExtInfo(record, declaration);
        }
        projectDeclareRecordDao.save(record);
    }

    /**
     * 保存完成单位和完成人员信息。
     * 投影规则不再依赖「页面类型」：客户删掉默认申报单位页后新建的自定义页 flag 为空，
     * 只要字段在设计器里映射到业务属性（如单位名称），提交后也应写入关联表，否则列表与合并弹窗取不到单位名称。
     */
    private void saveRecordExtInfo(XhyProjectDeclareRecordBo record, XhyProjectDeclarationBo declare) {
        // 完成单位/完成人员关联表只服务项目类申报，团体类、人才类保持不写（既有消费方也不读）
        if (!DeclarationSubjectEnum.PROJECT.getType().equals(declare.getDeclarationSubject())) {
            return;
        }
        List<FormFieldBo> questions = formClient.findAllQuestions(record.getShId(), declare.getFormId(), null);
        Map<String, String> questionFieldMap = questions.stream().filter(e -> e.getFieldProperty() != null).collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getFieldProperty));
        List<DeclareFormPageBo> pageAnswersBos = declarationFormService.pageWithAnswer(declare.getShId(), declare.getFormId(), record.getId(), declare.getId(), record.getProjectTypeId());
        if (CollUtil.isEmpty(pageAnswersBos)) {
            return;
        }
        List<FormPageBo> pageList = formClient.getPageList(record.getShId(), declare.getFormId());
        Map<Long, Integer> flagMap = pageList.stream().filter(e -> e.getFlag() != null).collect(Collectors.toMap(FormPageBo::getId, FormPageBo::getFlag, (a, b) -> a));
        // 同一业务属性只认一个来源页（flag 优先级：单位 4 / 人员 5 > 申报信息页 29/30 > 其它页），
        // 历史脏配置在两处都绑了 companyName 时也只投影一次，避免列表里出现重复单位
        DeclareFormPageBo companyPage = selectPropertySourcePage(pageAnswersBos, flagMap, questionFieldMap, companyName.getFieldProperty(), SubjectEnum.PROJECT_DECL_COMPANY.getSubjectType());
        if (companyPage != null) {
            List<XhyProjectDeclareRecordCompanyBo> companyBos = record.genRecordCompany(record.getId(), companyPage.getPageFieldAnswers(), questionFieldMap, 1);
            List<XhyProjectDeclareRecordCompanyBo> distinctCompanyBos = distinctCompanies(companyBos);
            if (CollUtil.isNotEmpty(distinctCompanyBos)) {
                updateRecordCompany(record.getId(), distinctCompanyBos);
            }
        }
        DeclareFormPageBo userPage = selectPropertySourcePage(pageAnswersBos, flagMap, questionFieldMap, username.getFieldProperty(), SubjectEnum.PROJECT_DECL_PERSON.getSubjectType());
        if (userPage != null) {
            List<XhyProjectDeclareRecordUserBo> userBos = record.genRecordUser(record.getId(), userPage.getPageFieldAnswers(), questionFieldMap, 1);
            List<XhyProjectDeclareRecordUserBo> distinctUserBos = distinctUsers(userBos);
            if (CollUtil.isNotEmpty(distinctUserBos)) {
                updateRecordUser(record.getId(), distinctUserBos);
            }
        }
    }

    /**
     * 选出某个业务属性的唯一来源页：优先指定的页面类型（申报单位页 4 / 申报人员页 5），
     * 其次申报信息页（29/30），最后才用第一个含该属性的其它页面。
     */
    private DeclareFormPageBo selectPropertySourcePage(List<DeclareFormPageBo> pages, Map<Long, Integer> flagMap, Map<String, String> questionFieldMap, String fieldProperty, Integer primaryFlag) {
        DeclareFormPageBo primary = null;
        DeclareFormPageBo infoPage = null;
        DeclareFormPageBo fallback = null;
        for (DeclareFormPageBo page : pages) {
            if (!pageHasAnswerProperty(page, questionFieldMap, fieldProperty)) {
                continue;
            }
            Integer flag = flagMap.get(page.getId());
            if (Objects.equals(flag, primaryFlag)) {
                if (primary == null) {
                    primary = page;
                }
            } else if (Objects.equals(flag, SubjectEnum.DECLARE_PERSON_FORM.getSubjectType()) || Objects.equals(flag, SubjectEnum.DECLARE_COMPANY_FORM.getSubjectType())) {
                if (infoPage == null) {
                    infoPage = page;
                }
            } else if (fallback == null) {
                fallback = page;
            }
        }
        if (primary != null) {
            return primary;
        }
        return infoPage != null ? infoPage : fallback;
    }

    /**
     * 页面里是否存在「已映射到指定业务属性且有答案」的字段；只有答案非空才认为该页可以作为来源页
     */
    private boolean pageHasAnswerProperty(DeclareFormPageBo page, Map<String, String> questionFieldMap, String fieldProperty) {
        if (page == null || CollUtil.isEmpty(page.getPageFieldAnswers())) {
            return false;
        }
        for (PageFieldBo answerRow : page.getPageFieldAnswers()) {
            if (CollUtil.isEmpty(answerRow.getFields())) {
                continue;
            }
            for (FormFieldBo field : answerRow.getFields()) {
                if (field.getId() == null || !StringUtils.equals(questionFieldMap.get(String.valueOf(field.getId())), fieldProperty)) {
                    continue;
                }
                if (StringUtils.isNotBlank(field.getAnswer())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 同一单位在多行答案里重复出现时只保留第一条，避免 updateRecordCompany 按名称匹配时重复插入
     */
    private List<XhyProjectDeclareRecordCompanyBo> distinctCompanies(List<XhyProjectDeclareRecordCompanyBo> companyBos) {
        Map<String, XhyProjectDeclareRecordCompanyBo> distinctMap = new LinkedHashMap<>();
        for (XhyProjectDeclareRecordCompanyBo companyBo : companyBos) {
            if (StringUtils.isBlank(companyBo.getCompanyName())) {
                continue;
            }
            distinctMap.putIfAbsent(companyBo.getCompanyName(), companyBo);
        }
        return new ArrayList<>(distinctMap.values());
    }

    /**
     * 完成人员按姓名+手机号去重；两者都为空的投影行没有业务含义，直接丢弃
     */
    private List<XhyProjectDeclareRecordUserBo> distinctUsers(List<XhyProjectDeclareRecordUserBo> userBos) {
        Map<String, XhyProjectDeclareRecordUserBo> distinctMap = new LinkedHashMap<>();
        for (XhyProjectDeclareRecordUserBo userBo : userBos) {
            String uniqueKey = userBo.uniqueKey();
            if (StringUtils.isBlank(uniqueKey)) {
                continue;
            }
            distinctMap.putIfAbsent(uniqueKey, userBo);
        }
        return new ArrayList<>(distinctMap.values());
    }

    private void updateRecordUser(Long recordId, List<XhyProjectDeclareRecordUserBo> userBos) {
        List<String> keys = userBos.stream().map(XhyProjectDeclareRecordUserBo::uniqueKey).collect(Collectors.toList());
        List<XhyProjectDeclareRecordUserBo> dbRecordUserBos = projectDeclareRecordUserDao.findByFormAnswer(recordId, 1);
        Map<String, Long> dbMap = dbRecordUserBos.stream().collect(Collectors.toMap(XhyProjectDeclareRecordUserBo::uniqueKey, XhyProjectDeclareRecordUser::getId, (a, b) -> b));
        List<XhyProjectDeclareRecordUserBo> addList = new ArrayList<>();
        List<XhyProjectDeclareRecordUserBo> updateList = new ArrayList<>();
        for (XhyProjectDeclareRecordUserBo userBo : userBos) {
            String uniqueKey = userBo.uniqueKey();
            if (dbMap.containsKey(uniqueKey)) {
                userBo.setId(dbMap.get(uniqueKey));
                updateList.add(userBo);
            } else {
                addList.add(userBo);
            }
        }
        List<XhyProjectDeclareRecordUserBo> delList = dbRecordUserBos.stream().filter(e -> !keys.contains(e.uniqueKey())).peek(e -> e.setDeleted(true)).collect(Collectors.toList());
        projectDeclareRecordUserDao.batchInsert(addList);
        projectDeclareRecordUserDao.batchUpdate(updateList);
        projectDeclareRecordUserDao.batchDelete(delList);
    }

    private void updateRecordCompany(Long recordId, List<XhyProjectDeclareRecordCompanyBo> companyBos) {
        List<String> companyNames = companyBos.stream().map(XhyProjectDeclareRecordCompany::getCompanyName).distinct().collect(Collectors.toList());
        List<XhyProjectDeclareRecordCompanyBo> dbRecordCompanyBos = projectDeclareRecordCompanyDao.findByFormAnswer(recordId, 1);
        Map<String, Long> dbMap = dbRecordCompanyBos.stream().collect(Collectors.toMap(XhyProjectDeclareRecordCompany::getCompanyName, XhyProjectDeclareRecordCompany::getId, (a, b) -> b));
        List<XhyProjectDeclareRecordCompanyBo> addList = new ArrayList<>();
        List<XhyProjectDeclareRecordCompanyBo> updateList = new ArrayList<>();
        for (XhyProjectDeclareRecordCompanyBo companyBo : companyBos) {
            if (!dbMap.containsKey(companyBo.getCompanyName())) {
                addList.add(companyBo);
            } else {
                companyBo.setId(dbMap.get(companyBo.getCompanyName()));
                updateList.add(companyBo);
            }
        }
        List<XhyProjectDeclareRecordCompanyBo> deleteRecords = dbRecordCompanyBos.stream().filter(e -> !companyNames.contains(e.getCompanyName())).peek(e -> e.setDeleted(true)).collect(Collectors.toList());
        projectDeclareRecordCompanyDao.batchInsert(addList);
        projectDeclareRecordCompanyDao.batchUpdate(updateList);
        projectDeclareRecordCompanyDao.batchDelete(deleteRecords);
    }

    private void setRecordJobName(XhyProjectDeclareRecordBo record) {
        if (record.getMemberId() != null && record.getMemberId() > 0) {
            MemberBo memberBo = memberClient.findByMemberId(record.getMemberId());
            if (memberBo != null) {
                record.setJobName(memberBo.getJobName());
            } else {
                memberBo = memberClient.getOfferById(record.getMemberId());
                record.setJobName(memberBo.getJobName());
            }
        }
    }

    private void addNewCompany(XhyProjectDeclareRecordBo record) {
        String companyName = record.getCompanyName();
        Integer declarationSubject = record.getDeclarationSubject();
        Date now = new Date();
        if (StringUtils.isNotBlank(companyName) && declarationSubject.equals(DeclarationSubjectEnum.COMPANY.getType())) {
            Boolean companyIsExist = apiClient.checkCompanyIsExist(record.getShId(), companyName);
            if (!companyIsExist) {
                CompanyBo newCompany = new CompanyBo();
                newCompany.setId(SequenceUtils.getLongSequence());
                newCompany.setShId(record.getShId());
                newCompany.setAdminId(record.getUserId());
                newCompany.setCompanyName(companyName);
                newCompany.setCreateTime(now);
                newCompany.setUpdateTime(now);
                newCompany.setDeleted(false);
                apiClient.insert(newCompany);
            }
        }
    }

    /**
     * 校验申请人是否是会员
     */
    public void validDeclareRecord(XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record) {
        //校验申报次数，如果是员工，返回单位的memberId
        Long memberId = checkRepeatSubmit(declaration.getId(), record.getUserId(), record.getMemberId(), record.getId());
        record.setMemberId(memberId);
        if (memberId != null && memberId > 0) {
            MemberBo memberBo = memberClient.findByMemberId(memberId);
            record.setCompanyId(memberBo.getCompanyId());
        }
        //校验提交人是否是会员
        checkSubmit(declaration, record);
        //校验申报单位是否为会员
        checkCompany(declaration, record);
        //校验申报人员是否为会员
        checkUser(declaration, record);
    }

    /**
     * 校验单位是否为会员单位
     */
    private void checkCompany(XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record) {
        if (declaration.getApplyCompanyCheck() != null && declaration.getApplyCompanyCheck() == 0) {
            return;
        }
        if (CommonUtil.collectionIsNotNull(record.getAllCompany())) {
            for (String companyName : record.getAllCompany()) {
                Long memberId = memberClient.checkCompanyIsMember(record.getShId(), companyName);
                AssertUtils.error(memberId == 0, "申报单位：" + companyName + "不是会员，不能申报！");
            }
        }
    }

    /**
     * 校验个人是否为会员
     */
    private void checkUser(XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record) {
        if (declaration.getApplyUserCheck() != null && declaration.getApplyUserCheck() == 0) {
            return;
        }
        if (CommonUtil.collectionIsNotNull(record.getAllUsers())) {
            List<String> mobiles = record.getAllUsers().stream().map(UserVo::getMobile).filter(CommonUtil::isNotBlank).collect(Collectors.toList());
            for (String mobile : mobiles) {
                Boolean isMember = memberClient.checkMobileIsMember(record.getShId(), mobile);
                AssertUtils.error(isMember == null || !isMember, "申报人员：" + mobile + "不是会员，不能申报！");
            }
            List<UserBo> userBos = userClient.findByMobiles(declaration.getShId(), mobiles);
            if (CommonUtil.collectionIsNotNull(userBos)) {
                Map<String, String> mobileMap = userBos.stream().collect(Collectors.toMap(UserBo::getMobile, UserBo::getUsername, (a, b) -> a));
                //校验手机号和姓名都有的数据
                List<UserVo> userVos = record.getAllUsers().stream().filter(e -> StrUtil.isNotBlank(e.getMobile()) && StrUtil.isNotBlank(e.getUsername())).collect(Collectors.toList());
                for (UserVo userVo : userVos) {
                    //如果手机号存在数据库中，则进行校验
                    if (mobileMap.containsKey(userVo.getMobile())) {
                        AssertUtils.error(!userVo.getUsername().equals(mobileMap.get(userVo.getMobile())), "手机号为" + userVo.getMobile() + "的姓名和会员信息不匹配");
                    }
                }
            }
        }
    }

    /**
     * 校验提交人
     */
    private void checkSubmit(XhyProjectDeclarationBo declaration, XhyProjectDeclareRecordBo record) {
        if (declaration.getApplySubmitCheck() == null || declaration.getApplySubmitCheck() == 0) {
            return;
        }
        AssertUtils.error(record.getMemberId() == null || record.getMemberId() == 0, "提交失败，申报仅限会员提交！");
        if (declaration.getApplySubmitCheck() == 2) {
            MemberBo memberBo = memberClient.findByMemberId(record.getMemberId());
            AssertUtils.error(memberBo == null || memberBo.getMemberType() != 2, "提交失败，申报仅限会员提交！");
        }
    }

    /**
     * 校验项目名称是否存在
     */
    void checkProjectName(Long recordId, Integer shId, Long declarationId, String projectName) {
        if (CommonUtil.isNotBlank(projectName)) {
            boolean exist = projectDeclareRecordDao.checkProjectName(shId, declarationId, projectName, recordId);
            AssertUtils.error(exist, "申请失败！项目名称已经申报过");
        }
    }

    @Override
    public List<XhyProjectDeclareRecordBo> getRecordList(RecordSearchDto recordSearchDto) {
        //先构造查询条件
        boolean isContinue = buildSearchCondition(recordSearchDto);
        if (!isContinue) {
            return Collections.emptyList();
        }
        List<XhyProjectDeclareRecordBo> records = projectDeclareRecordDao.getRecordList(recordSearchDto);
        // 简易列表不走分页回填，项目类完成单位需单独补齐，否则多单位只剩 SQL 里 sort_order=1 的那一条
        fillProjectFinishCompany(recordSearchDto, records);
        return records;
    }

    /**
     * 项目类申报与 recordList 对齐：完成单位取关联表全部单位名，按 sort_order 逗号拼接写入 finishCompany。
     * 非项目类不回填，避免把单位主体的单个单位写成完成单位全集。
     */
    private void fillProjectFinishCompany(RecordSearchDto recordSearchDto, List<XhyProjectDeclareRecordBo> records) {
        if (CollUtil.isEmpty(records) || recordSearchDto.getDeclarationId() == null) {
            return;
        }
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(recordSearchDto.getDeclarationId());
        if (declaration == null || !DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return;
        }
        // 与 getRecordPage 同一套拼接口径，保证合并申报下拉和申报记录列表看到的单位一致
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(recordSearchDto.getShId(), recordIds);
        records.forEach(record -> record.setFinishCompany(companyNameMap.getOrDefault(record.getId(), "")));
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getRecordPage(RecordSearchDto recordSearchDto) {
        Integer shId = recordSearchDto.getShId();
        //先构造查询条件
        boolean isContinue = buildSearchCondition(recordSearchDto);
        if (!isContinue) {
            return XhyPage.empty();
        }
        XhyProjectDeclaration projectDeclaration = projectDeclarationDao.findById(recordSearchDto.getDeclarationId());
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getRecordPage(recordSearchDto);
        if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) {
            // 收集这些申报记录的id
            List<Long> recordIds = recordPage.getRecords().stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
            List<Long> auditCompanyIds = recordPage.getRecords().stream().map(XhyProjectDeclareRecord::getAuditCompany).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(auditCompanyIds)) {
                List<CompanyBo> auditCompanys = apiClient.getCompanyByIds(shId, auditCompanyIds);
                Map<Long, CompanyBo> companyMap = auditCompanys.stream().collect(Collectors.toMap(CompanyBo::getId, e -> e, (a, b) -> a));
                recordPage.getRecords().forEach(e -> e.setAuditCompanyShow(companyMap.getOrDefault(e.getAuditCompany(), new CompanyBo()).getCompanyName()));
            }
            List<Long> processIds = recordPage.getRecords().stream().map(XhyProjectDeclareRecordBo::getProcessId).collect(Collectors.toList());
            List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIdsWithDetail(shId, recordIds);
            Map<Long, List<XhyExpertReviewRoundBo>> roundMap = roundBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId));
            //填充表单信息
            Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(shId, projectDeclaration.getFormId(), recordIds);
            recordPage.getRecords().forEach(e -> {
                //填充表单信息
                e.setFieldAnswers(fieldAnswers.getOrDefault(e.getId(), new HashMap<>(0)));
                e.setProcessTemplateId(projectDeclaration.getProcessTemplateId());
                e.setRoundInfos(roundMap.get(e.getProcessId()));
                //填充申报信息
                e.setIsTrimMean(projectDeclaration.getIsTrimMean());
            });
            //展示完成单位和完成人员
            if (DeclarationSubjectEnum.PROJECT.getType().equals(projectDeclaration.getDeclarationSubject())) {
                Map<Long, String> userNameMap = projectDeclareRecordUserDao.getNameMapByRecordIds(shId, recordIds);
                Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, recordIds);
                recordPage.getRecords().forEach(e -> {
                    e.setFinishCompany(companyNameMap.getOrDefault(e.getId(), ""));
                    e.setFinishUsers(userNameMap.getOrDefault(e.getId(), ""));
                });
                // 开启申报合并后，主申报行一次带上已合并的辅申报，列表可直接展示合并明细，避免前端逐条查详情
                if (Boolean.TRUE.equals(projectDeclaration.getEnableMerge())) {
                    fillRefSubRecords(shId, recordPage.getRecords());
                    // 历史数据可能残留指向已删除主申报的 ref_id，列表按未合并展示，避免「已合并」但点开为空
                    clearDanglingRefId(shId, recordPage.getRecords());
                }
            }
            if (CommonUtil.collectionIsNotNull(processIds) && projectDeclaration.getProcessTemplateId() != null) {
                setProcessUser(shId, recordPage.getRecords());
            }
            //填充工作组名称
            fillGroupName(recordPage.getRecords());
        }
        return recordPage;
    }

    /**
     * 回填主申报记录下已合并的辅申报明细。
     * 列表只需要「角色 + 项目名称 + 申报单位」，因此在这里裁剪成精简对象，避免把整行记录带出去。
     */
    private void fillRefSubRecords(Integer shId, List<XhyProjectDeclareRecordBo> records) {
        if (CommonUtil.collectionIsNull(records)) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        List<XhyProjectDeclareRecordBo> subRecords = projectDeclareRecordDao.getByRefIds(shId, recordIds);
        if (CommonUtil.collectionIsNull(subRecords)) {
            return;
        }
        // 辅申报的单位名称同样取完成单位关联表，与主申报展示口径保持一致
        List<Long> subRecordIds = subRecords.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, subRecordIds);
        Map<Long, List<XhyProjectDeclareRecordBo>> subRecordMap = subRecords.stream().collect(Collectors.groupingBy(XhyProjectDeclareRecord::getRefId, Collectors.mapping(sub -> {
            XhyProjectDeclareRecordBo item = new XhyProjectDeclareRecordBo();
            item.setId(sub.getId());
            item.setProjectName(sub.getProjectName());
            item.setFinishCompany(companyNameMap.getOrDefault(sub.getId(), ""));
            return item;
        }, Collectors.toList())));
        records.forEach(record -> record.setRefSubRecords(subRecordMap.get(record.getId())));
    }

    /**
     * 清理响应里的悬空关联：历史数据可能残留指向已删除主申报的 ref_id，
     * 这类记录在列表里按「未合并」展示，避免出现点开合并弹窗却没有任何关系的空状态。
     */
    private void clearDanglingRefId(Integer shId, List<XhyProjectDeclareRecordBo> records) {
        if (CommonUtil.collectionIsNull(records)) {
            return;
        }
        List<Long> refIds = records.stream().map(XhyProjectDeclareRecord::getRefId).filter(refId -> !isNoneRefId(refId)).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(refIds)) {
            return;
        }
        // 只查一次存在性：主申报可能不在当前页，但 id 仍能查到
        Set<Long> existingIds = projectDeclareRecordDao.findByRecordIds(shId, refIds).stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toSet());
        records.forEach(record -> {
            if (!isNoneRefId(record.getRefId()) && !existingIds.contains(record.getRefId())) {
                record.setRefId(0L);
            }
        });
    }

    /**
     * 构造查询条件
     * @param recordSearchDto
     * @return 是否可以继续查询
     */
    private boolean buildSearchCondition(RecordSearchDto recordSearchDto) {
        // 申报记录的列表/导出/附件编号都走这里，排序参数统一在此校验并转成下划线列名，供 ORDER BY 片段比较
        recordSearchDto.checkSortField();
        Integer shId = recordSearchDto.getShId();
        List<Long> filterProcessIds = null;
        if (recordSearchDto.getSearchNodeId() != null) {
            //根据流程节点类型进行查询
            filterProcessIds = processClient.getProcessIdsByNodeId(shId, recordSearchDto.getSearchNodeId(), recordSearchDto.getDeclarationId());
            if (CollUtil.isEmpty(filterProcessIds)) {
                return false;
            }
        }
        recordSearchDto.setProcessIds(filterProcessIds);
        XhyProjectDeclaration projectDeclaration = projectDeclarationDao.findById(recordSearchDto.getDeclarationId());
        // 业务字段处理
        List<Long> recordIds = null;
        if (StringUtils.isNotBlank(recordSearchDto.getFinishCompany())) {
            List<Long> recordIdsByCompanyKeyword = projectDeclareRecordCompanyDao.findRecordIdsByCompanyKeyword(shId, recordSearchDto.getFinishCompany());
            if (!recordIdsByCompanyKeyword.isEmpty()) {
                recordIds = recordIdsByCompanyKeyword;
            } else {
                // 业务字段有搜索条件但未匹配到任何记录
                return false;
            }
        }
        if (StringUtils.isNotBlank(recordSearchDto.getFinishUsers())) {
            List<Long> recordIdsByUserKeyword = projectDeclareRecordUserDao.findRecordIdsByUserKeyword(shId, recordSearchDto.getFinishUsers());
            if (CollUtil.isEmpty(recordIdsByUserKeyword)) {
                return false;
            }
            if (CollUtil.isNotEmpty(recordIds)) {
                // 与 biz 字段结果取交集
                recordIds.retainAll(recordIdsByUserKeyword);
                if (recordIds.isEmpty()) {
                    return false;
                }
            } else {
                recordIds = recordIdsByUserKeyword;
            }
        }
        //专家工作组筛选：工作组 -> 申报记录id 集合，与其他条件取交集
        if (recordSearchDto.getExpertGroupId() != null) {
            List<Long> recordIdsByGroup = groupRecordDao.getRecordByGroupIds(shId, Collections.singletonList(recordSearchDto.getExpertGroupId()));
            if (CollUtil.isEmpty(recordIdsByGroup)) {
                return false;
            }
            if (CollUtil.isNotEmpty(recordIds)) {
                recordIds.retainAll(recordIdsByGroup);
                if (recordIds.isEmpty()) {
                    return false;
                }
            } else {
                recordIds = recordIdsByGroup;
            }
        }
        //查询表单字段
        if (CollUtil.isNotEmpty(recordSearchDto.getSearchCondition())) {
            try {
                FormSearchBo formSearchBo = new FormSearchBo();
                formSearchBo.setShId(recordSearchDto.getShId());
                formSearchBo.setFormId(projectDeclaration.getFormId());
                formSearchBo.setSearchCondition(recordSearchDto.getSearchCondition());
                List<Long> formRecordIds = formClient.searchRecord(formSearchBo);
                if (CollUtil.isEmpty(formRecordIds)) {
                    return false;
                }
                if (CollUtil.isNotEmpty(recordIds)) {
                    // 与 biz 字段结果取交集
                    recordIds.retainAll(formRecordIds);
                    if (recordIds.isEmpty()) {
                        return false;
                    }
                } else {
                    recordIds = formRecordIds;
                }
            } catch (Exception e) {
                return false;
            }
        }
        if (recordSearchDto.getRecordIds() != null) {
            if (CollUtil.isNotEmpty(recordIds)) {
                // 与已有 recordIds 取交集（如评审历史关联记录 + 表单搜索条件）
                recordSearchDto.getRecordIds().retainAll(recordIds);
                if (recordSearchDto.getRecordIds().isEmpty()) {
                    return false;
                }
            }
        } else {
            recordSearchDto.setRecordIds(recordIds);
        }
        return true;
    }

    /**
     * 填充工作组名称
     * @param records
     */
    private void fillGroupName(List<XhyProjectDeclareRecordBo> records) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        Map<Long, String> groupNameMap = groupRecordDao.getGroupNameByRecordIds(records.get(0).getShId(), recordIds);
        for (XhyProjectDeclareRecordBo record : records) {
            record.setGroupName(groupNameMap.get(record.getId()));
        }
    }

    private void setProcessUser(Integer shId, List<XhyProjectDeclareRecordBo> recordBos) {
        List<Long> processIds = recordBos.stream().map(XhyProjectDeclareRecord::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CommonUtil.collectionIsNotNull(processIds)) {
            Map<Long, ProcessUserBo> processUserBoMap = processClient.getCurOperateUserInfo(ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).processType(ProcessTypeEnum.PROJECT_APPLY.getType()).build());
            if (processUserBoMap != null) {
                for (XhyProjectDeclareRecordBo item : recordBos) {
                    item.setProcessUserBo(processUserBoMap.get(item.getProcessId()));
                }
            }
        }
    }

    @Override
    public XhyProjectDeclareRecordBo getLatestUserRecord(Integer shId, Long declarationId, Long userId) {
        if (shId == null || declarationId == null || userId == null || userId <= 0L) {
            return null;
        }
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findLatestUserRecord(shId, declarationId, userId);
        if (record == null) {
            return null;
        }
        // 详情页要按「是否停在缴费节点」提示待缴费，这里补当前节点信息（与申报记录列表同一口径）；
        // 流程服务异常时只丢节点信息，不能让整个申报详情失败（前端可用记录自身的状态文案兜底）
        try {
            setProcessUser(shId, Collections.singletonList(record));
        } catch (Exception e) {
            log.error("【项目申报】查询申报当前节点失败,shId:{},declarationId:{},recordId:{}", shId, declarationId, record.getId(), e);
        }
        return record;
    }

    @Override
    public XhyProjectDeclareRecordBo getRecordDetail(Integer shId, Long recordId) {
        // 管理端按登录协会校验记录归属，避免凭 recordId 读其他协会的申报详情
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(record == null || !Objects.equals(record.getShId(), shId), "申报记录不存在或无操作权限");
        return getRecordDetail(recordId);
    }

    @Override
    public XhyProjectDeclareRecordBo getRecordDetail(Long recordId) {
        XhyProjectDeclareRecordBo declareRecord = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(declareRecord == null, "未找到申报记录！");
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareRecord.getDeclarationId());
        AssertUtils.error(declaration == null, "未找到申报主题信息！");
        //查询材料信息
        List<FormPageBo> pageAnswersBos = declarationFormService.pageWithAnswer(declareRecord.getShId(), declaration.getFormId(), recordId, declaration.getId(), declareRecord.getProjectTypeId()).stream().map(e -> (FormPageBo) e).collect(Collectors.toList());
        ;
        if (CollUtil.isEmpty(pageAnswersBos)) {
            throw new ValidateException("未找到申报材料！");
        }
        declareRecord.setFormPages(pageAnswersBos);
        if (declaration.getProcessTemplateId() != null) {
            setProcessUser(declareRecord.getShId(), Collections.singletonList(declareRecord));
        }
        //移除绑定了节点的表单页
        if (declareRecord.getProcessUserBo() != null && declareRecord.getProcessUserBo().getNodeId() != null) {
            List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(declaration.getShId(), declaration.getProcessTemplateId(), null);
            Map<Long, Integer> nodeSortMap = nodes.stream().collect(Collectors.toMap(ProcessNodeBo::getId, ProcessNodeBo::getSortOrder));
            //当前节点的顺序在页绑定的节点之前，此时不显示，等到了这个节点，或者过了这个节点再显示
            pageAnswersBos.removeIf(e -> {
                if (e.getNodeId() == null) {
                    return false;
                }
                return nodeSortMap.getOrDefault(declareRecord.getProcessUserBo().getNodeId(), Integer.MIN_VALUE) < nodeSortMap.getOrDefault(e.getNodeId(), Integer.MIN_VALUE);
            });
        }
        //如果状态为拒绝申报 获取拒绝理由
        if (declareRecord.getStatus() == -2) {
            declareRecord.setRejectReason(processClient.getRefuseReasonByProcessId(declareRecord.getShId(), declareRecord.getProcessId()));
        }
        //获取关联的子申报记录
        declareRecord.setRefSubRecords(projectDeclareRecordDao.getRefSubRecordList(declareRecord.getShId(), declareRecord.getId()));
        return declareRecord;
    }

    /**
     * 发证预填：查库组装与列表一致的完成单位/人员、评审结果，并回填提交人单位名
     */
    @Override
    public XhyProjectDeclareRecordBo getCertFillInfo(Long recordId) {
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(record == null, "未找到申报记录！");
        setFinishInfo(record.getShId(), Collections.singletonList(record));
        setDeclareResult(Collections.singletonList(record));
        // 提交人单位名称（单位证书所属用）
        if (record.getCompanyId() != null && record.getCompanyId() > 0) {
            List<CompanyBo> companies = apiClient.getCompanyByIds(record.getShId(), Collections.singletonList(record.getCompanyId()));
            if (CollUtil.isNotEmpty(companies) && companies.get(0) != null) {
                record.setCompanyName(companies.get(0).getCompanyName());
            }
        }
        return record;
    }

    @Override
    public com.shy.common.dto.DeclareCertFillDto getCertFillDto(Integer shId, Long recordId) {
        // 管理端取发证预填信息前先校验记录归属
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(record == null || !Objects.equals(record.getShId(), shId), "申报记录不存在或无操作权限");
        return getCertFillDto(recordId);
    }

    @Override
    public com.shy.common.dto.DeclareCertFillDto getCertFillDto(Long recordId) {
        XhyProjectDeclareRecordBo record = getCertFillInfo(recordId);
        com.shy.common.dto.DeclareCertFillDto dto = new com.shy.common.dto.DeclareCertFillDto();
        dto.setRecordId(record.getId());
        dto.setShId(record.getShId());
        dto.setDeclarationSubject(record.getDeclarationSubject());
        dto.setProjectName(record.getProjectName());
        dto.setDeclarer(record.getDeclarer());
        dto.setFinishCompany(record.getFinishCompany());
        dto.setFinishUsers(record.getFinishUsers());
        dto.setDeclareResult(record.getDeclareResult());
        dto.setRecordNo(record.getRecordNo());
        dto.setUserId(record.getUserId());
        dto.setMemberId(record.getMemberId());
        dto.setCompanyId(record.getCompanyId());
        dto.setCompanyName(record.getCompanyName());
        dto.setSubmitUsername(record.getSubmitUsername());
        dto.setSubmitMobile(record.getSubmitMobile());
        return dto;
    }

    /**
     * 批量获取申报记录 并携带关联申报单位/人员信息
     * @return
     */
    @Override
    public List<XhyProjectDeclareRecordBo> batchGetRecordWithRelation(Integer shId, List<Long> recordIds) {
        // 实现已下沉到 ProjectDeclareRecordQuerySupport（只依赖 3 个 DAO），此处保留对外方法做转发：
        // 既保持签名不变，也让 ExpertGroupServiceImpl 不必再注入本 Service（解环 #4049 环7）
        return projectDeclareRecordQuerySupport.batchGetRecordWithRelation(shId, recordIds);
    }

    @Override
    public void materialVerify(ProcessAuditDto processAuditDto) {
        XhyProjectDeclareRecordBo declareRecord = projectDeclareRecordDao.findById(processAuditDto.getSubjectId());
        // 所有材料审核都校验登录协会和记录所属流程，不能靠是否上传文件决定数据隔离。
        AssertUtils.error(declareRecord == null || !Objects.equals(declareRecord.getShId(), processAuditDto.getShId()) || !Objects.equals(declareRecord.getProcessId(), processAuditDto.getProcessId()), "申报记录与审核流程不匹配，请刷新后重试");
        declareRecord.materialVerify(processAuditDto.getAuditRemark(), processAuditDto.getAuditStatus());
        applyMaterialRejectFieldMarks(declareRecord, processAuditDto);
        if (processAuditDto.getAuditCompany() == null) {
            processAuditDto.setAuditCompany(declareRecord.getAuditCompany());
        }
        //执行流程
        XhyProjectDeclareRecordBo finalDeclareRecord = declareRecord;
        transactionTemplate.execute(t -> {
            if (finalDeclareRecord.getProcessId() != null) {
                if (finalDeclareRecord.getStatus() == DeclareRecordStageStatusEnum.DECLINED.getValue()) {
                    processClient.stop(processAuditDto);
                } else {
                    processClient.audit(processAuditDto);
                }
            }
            //特殊处理 防止材料审核在最后一个节点时 又错误的将申报状态从结束变成待评审
            updateRecordDealWithStatus(finalDeclareRecord);
            return null;
        });
        //重新获取最新状态的申报记录
        declareRecord = projectDeclareRecordDao.findById(processAuditDto.getSubjectId());
        //审核通过给所有材料加水印
        if (processAuditDto.getAuditStatus() == 1) {
            XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareRecord.getDeclarationId());
            //如果开启水印
            if (declarationBo.getOpenWaterMark()) {
                //如果没有自定义水印文字则取协会名
                String waterMark = Optional.ofNullable(declarationBo.getWaterMark()).orElse(getChamberName(declareRecord.getShId()));
                //异步添加水印
                asyncService.addWaterMark(declareRecord, waterMark);
            }
        }
        //拒绝或者驳回发送消息通知
        asyncService.sendMsg(declareRecord);
    }

    /**
     * 材料审核：根据 auditStatus 写入或清空「有问题字段」JSON
     */
    private void applyMaterialRejectFieldMarks(XhyProjectDeclareRecordBo declareRecord, ProcessAuditDto processAuditDto) {
        Integer auditStatus = processAuditDto.getAuditStatus();
        if (auditStatus == null) {
            return;
        }
        if (Objects.equals(auditStatus, DeclareRecordStageStatusEnum.REJECTED.getValue())) {
            List<MaterialRejectFieldMarkDto> marks = processAuditDto.getRejectFieldMarks();
            if (CollUtil.isNotEmpty(marks)) {
                for (MaterialRejectFieldMarkDto m : marks) {
                    AssertUtils.error(m == null || m.getFieldId() == null, "字段标记缺少 fieldId");
                }
                declareRecord.setRejectFieldMarks(JsonUtils.objectToJson(marks));
            } else {
                declareRecord.setRejectFieldMarks("");
            }
        } else {
            declareRecord.setRejectFieldMarks("");
        }
    }

    /**
     * 特殊处理 防止材料审核在最后一个节点时 又错误的将申报状态从结束变成待评审
     * @param declareRecord
     */
    private void updateRecordDealWithStatus(XhyProjectDeclareRecordBo declareRecord) {
        //如果状态为2通过、-3未通过 则不去更新状态
        projectDeclareRecordDao.updateStatusWhenNotFinish(declareRecord.getId(), declareRecord.getStatus());
        //更新其它字段
        declareRecord.setStatus(null);
        projectDeclareRecordDao.updateById(declareRecord);
    }

    /**
     * 无号才发补号事件；已有号的重提不再取号。
     */
    private void publishRecordNoGenerateIfAbsent(XhyProjectDeclareRecordBo record) {
        if (record.getId() == null) {
            return;
        }
        XhyProjectDeclareRecordBo dbRecord = projectDeclareRecordDao.findById(record.getId());
        if (dbRecord == null || CommonUtil.isNotBlank(dbRecord.getRecordNo())) {
            return;
        }
        eventPublisher.publishEvent(new DeclareRecordNoGenerateEvent(dbRecord.getShId(), dbRecord.getId()));
    }

    @Override
    public String updateRecordNoIfAbsent(Integer shId, Long recordId, boolean throwIfNoRule) {
        XhyProjectDeclareRecordBo record = getRecordForNoFill(shId, recordId);
        // 已有编号不换号（重提、重复点生成都走这里）
        if (CommonUtil.isNotBlank(record.getRecordNo())) {
            return record.getRecordNo();
        }
        // 对齐会员编号 fillMemberNoAfterCreate：同一记录补号串行，拿锁后再读一次库
        RLock noLock = redisUtil.getLock(DECLARE_RECORD_NO_FILL_LOCK + recordId);
        boolean locked = false;
        try {
            locked = noLock.tryLock(3, TimeUnit.SECONDS);
            if (!locked) {
                return resolveRecordNoWhenLockBusy(recordId, throwIfNoRule);
            }
            // 拿锁后再读并核协会，避免等锁期间记录被改归属仍去领号
            record = getRecordForNoFill(shId, recordId);
            if (CommonUtil.isNotBlank(record.getRecordNo())) {
                return record.getRecordNo();
            }
            String recordNo = genRecordNo(record, throwIfNoRule);
            if (CommonUtil.isBlank(recordNo)) {
                return null;
            }
            XhyProjectDeclareRecordBo update = new XhyProjectDeclareRecordBo();
            update.setId(record.getId());
            update.setRecordNo(recordNo);
            projectDeclareRecordDao.updateById(update);
            return recordNo;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return resolveRecordNoWhenLockBusy(recordId, throwIfNoRule);
        } finally {
            if (locked) {
                noLock.unlock();
            }
        }
    }

    /**
     * 按 id 取记录并核协会：对不上当不存在，避免猜 recordId 跨租户耗号。
     * 登录协会有值时按协会校验；平台账号（登录 shId≤0）按 recordId 直接补号。
     */
    private XhyProjectDeclareRecordBo getRecordForNoFill(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        boolean tenantMismatch = shId != null && shId > 0 && record != null && !Objects.equals(shId, record.getShId());
        AssertUtils.error(record == null || tenantMismatch, "未找到申报记录！");
        return record;
    }

    /**
     * 拿不到补号锁时对方正在写号。再读库：已有号直接返回；详情点生成仍空则提示稍后。
     */
    private String resolveRecordNoWhenLockBusy(Long recordId, boolean throwIfNoRule) {
        XhyProjectDeclareRecordBo again = projectDeclareRecordDao.findById(recordId);
        if (again != null && CommonUtil.isNotBlank(again.getRecordNo())) {
            return again.getRecordNo();
        }
        if (throwIfNoRule) {
            throw new ValidateException("编号生成中，请稍后重试！");
        }
        log.info("申报编号补齐跳过：补号处理中, recordId={}", recordId);
        return null;
    }

    private String genRecordNo(XhyProjectDeclareRecordBo recordBo, boolean throwIfNoRule) {
        if (CommonUtil.isBlank(recordBo.getRecordNo())) {
            JudgDeclareNoDto declareNoDto = new JudgDeclareNoDto();
            declareNoDto.setShId(recordBo.getShId());
            declareNoDto.setSubjectId(recordBo.getDeclarationId());
            declareNoDto.setTagId(recordBo.getProjectTypeId() == null ? 0 : recordBo.getProjectTypeId());
            declareNoDto.setThrowIfNoRule(throwIfNoRule);
            List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordDao.findHasRecordNos(recordBo.getShId(), recordBo.getDeclarationId());
            Set<String> allRecordNos = recordBos.stream().map(XhyProjectDeclareRecordBo::getRecordNo).filter(CommonUtil::isNotBlank).collect(Collectors.toSet());
            declareNoDto.setAllRecordNos(allRecordNos);
            String recordNo = apiClient.genRecordNo(declareNoDto);
            if (CommonUtil.isNotBlank(recordNo) && !"null".equalsIgnoreCase(recordNo)) {
                return recordNo;
            }
        }
        return null;
    }

    private String getChamberName(Integer shId) {
        ChamberBo chamberBo = userClient.getChamber(shId);
        return chamberBo.getName();
    }

    @Override
    public void declarationReview(Long recordId, String reviewOpinion, Integer status) {
        XhyProjectDeclareRecordBo declareRecord = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(declareRecord == null, "未找到申报记录！");
        // 流程淘汰已是终态，其终止流程触发的回调不应再覆盖评审状态
        if (Boolean.TRUE.equals(declareRecord.getFlowEliminated())) {
            return;
        }
        declareRecord.declarationReview(reviewOpinion, status);
        projectDeclareRecordDao.updateById(declareRecord);
    }

    /**
     * 导出项目申报审批记录
     * @param exportMetaDto
     * @param taskId
     * @return
     */
    @Override
    public String exportProcessRecords(ExportMetaDto exportMetaDto, Long taskId) {
        List<Long> recordIds = exportMetaDto.getRecordId();
        Integer shId = exportMetaDto.getShId();
        Long declarationId = exportMetaDto.getSubjectId();
        //获取项目申报记录
        List<XhyProjectDeclareRecordBo> declareRecords = projectDeclareRecordDao.findByRecordIds(shId, recordIds);
        declareRecords.sort(Comparator.comparing(XhyProjectDeclareRecord::getDeclareTime).reversed());
        AssertUtils.error(declareRecords.isEmpty(), "暂无数据！");
        //按processId构造map
        Map<Long, XhyProjectDeclareRecordBo> recordBoMap = declareRecords.stream().collect(Collectors.toMap(XhyProjectDeclareRecordBo::getProcessId, e -> e, (o1, o2) -> o1));
        //获取项目申报详情
        XhyProjectDeclarationBo detail = getDetail(declarationId);
        //获取流程审批记录
        List<Long> processIds = declareRecords.stream().map(XhyProjectDeclareRecordBo::getProcessId).distinct().collect(Collectors.toList());
        ProcessIdsQueryDto queryDto = ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).build();
        Map<Long, List<ProcessLogVo>> processLogMap = processClient.batchSearchProcessLogs(queryDto);
        //遍历每个流程 一个流程生成一个excel
        int index = 1;
        List<FormExportResult> list = new ArrayList<>();
        for (Long processId : processIds) {
            List<ProcessLogVo> processLogVos = processLogMap.get(processId);
            if (CollectionUtils.isEmpty(processLogVos)) {
                continue;
            }
            //生成待导出的excel对象
            List<ProcessLogExcelBo> processLogExcelBos = processLogVos.stream().map(ProcessLogExcelBo::new).collect(Collectors.toList());
            //构造文件名称
            String projectName = recordBoMap.getOrDefault(processId, new XhyProjectDeclareRecordBo()).getProjectName();
            String fileTitle = index++ + "_" + (StringUtils.isBlank(projectName) ? "项目申报审批记录" : projectName);
            //生成excel
            byte[] bytes = ExcelUtils.writeExcel(processLogExcelBos, fileTitle, null, ProcessLogExcelBo.class);
            //生成导出信息
            FormExportResult exportDataDto = new FormExportResult();
            exportDataDto.setBytes(bytes);
            exportDataDto.setTitle(fileTitle);
            list.add(exportDataDto);
        }
        //打包上传
        String result = cosClientUtils.uploadZipCos(shId, detail.getTitle(), list, taskId);
        log.info("项目申报审批记录导出cosUrl:{}", result);
        ExportTaskBo exportTaskDto = new ExportTaskBo();
        exportTaskDto.setId(taskId);
        exportTaskDto.setResult(result);
        exportTaskDto.setExportType(2);
        exportTaskDto.setTaskStatus(ExportTaskStatusEnum.DEALING.getStatus());
        exportTaskClient.updateTask(exportTaskDto);
        return result;
    }

    @Override
    public XhyPage<XhyExpertReviewRoundBo> getExpertRecords(Integer shId, Long userId, Integer pageNum, Integer pageSize, String title, Long declarationId, Integer reviewStatus, String auditResult) {
        return getExpertRecords(shId, userId, pageNum, pageSize, title, declarationId, reviewStatus, auditResult, null, null, null, null, null);
    }

    @Override
    public XhyPage<XhyExpertReviewRoundBo> getExpertRecords(Integer shId, Long userId, Integer pageNum, Integer pageSize, String title, Long declarationId, Integer reviewStatus, String auditResult, Long groupId, String sortField, String sortOrder, Integer history, Integer publishStatus) {
        XhyPage<XhyExpertReviewRoundBo> reviewRounds = expertReviewRoundService.getExpertUserReviewRound(shId, userId, declarationId, auditResult, reviewStatus, pageNum, pageSize, title, groupId, sortField, sortOrder, history, publishStatus);
        if (CollUtil.isEmpty(reviewRounds.getRecords())) {
            return reviewRounds;
        }
        // 全部页和已评审页都要带上该专家自己的提交，待评审页保持不填
        boolean fillSubmission = reviewStatus == null || Objects.equals(reviewStatus, 1);
        if (fillSubmission) {
            List<Long> roundIds = reviewRounds.getRecords().stream().map(XhyExpertReviewRound::getId).collect(Collectors.toList());
            List<XhyExpertReviewSubmissionBo> reviewSubmissionBoList = submissionService.getUserSubmissionByRoundIds(shId, roundIds, userId);
            Map<Long, XhyExpertReviewSubmissionBo> reviewSubmissionBoMap = reviewSubmissionBoList.stream().collect(Collectors.toMap(XhyExpertReviewSubmission::getRoundId, e -> e, (a, b) -> a));
            reviewRounds.getRecords().forEach(e -> {
                XhyExpertReviewSubmissionBo submissionBo = reviewSubmissionBoMap.get(e.getId());
                e.setSubmissionBo(submissionBo);
                e.setReviewed(submissionBo != null);
            });
        } else {
            reviewRounds.getRecords().forEach(e -> e.setReviewed(false));
        }
        List<Long> nodeIds = reviewRounds.getRecords().stream().map(XhyExpertReviewRound::getNodeId).distinct().collect(Collectors.toList());
        List<ProcessNodeBo> nodes = processClient.getNodeByNodeIds(shId, nodeIds);
        Map<Long, String> nodeNameMap = nodes.stream().collect(Collectors.toMap(ProcessNodeBo::getId, ProcessNodeBo::getName));
        //根据recordId查询申报记录
        //获取申报信息
        List<Long> declareIds = reviewRounds.getRecords().stream().map(XhyExpertReviewRoundBo::getDeclareId).collect(Collectors.toList());
        Map<Long, XhyProjectDeclarationBo> declarationBoMap = projectDeclarationDao.findByIds(declareIds).stream().collect(Collectors.toMap(XhyProjectDeclarationBo::getId, e -> e, (a, b) -> a));
        //获取全局评审结果
        List<Long> recordIds = reviewRounds.getRecords().stream().map(XhyExpertReviewRoundBo::getRecordId).collect(Collectors.toList());
        List<XhyProjectDeclareRecordBo> recordBoList = projectDeclareRecordDao.findByIds(recordIds);
        Map<Long, XhyProjectDeclareRecordBo> recordBoMap = recordBoList.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getId, e -> e));
        //记录的流程信息
        List<Long> processIds = reviewRounds.getRecords().stream().map(XhyExpertReviewRoundBo::getProcessId).collect(Collectors.toList());
        Map<Long, ProcessUserBo> curOperateUserInfo = processClient.getCurOperateUserInfo(ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).processType(ProcessTypeEnum.PROJECT_APPLY.getType()).build());
        List<Integer> processTemplateIds = declarationBoMap.values().stream().map(XhyProjectDeclaration::getProcessTemplateId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, Boolean> showProcessMap = CollUtil.isEmpty(processTemplateIds) ? Collections.emptyMap() : processClient.getTemplateShowProcessByIds(processTemplateIds);
        for (XhyExpertReviewRoundBo roundBo : reviewRounds.getRecords()) {
            XhyProjectDeclareRecordBo recordBo = recordBoMap.get(roundBo.getRecordId());
            recordBo.setProcessUserBo(curOperateUserInfo.get(roundBo.getProcessId()));
            XhyProjectDeclarationBo declaration = declarationBoMap.get(roundBo.getDeclareId());
            recordBo.setDecTitle(declaration.getTitle());
            recordBo.setProcessTemplateId(declaration.getProcessTemplateId());
            recordBo.setShowProcess(showProcessMap.get(recordBo.getProcessTemplateId()));
            roundBo.setRecordBo(recordBo);
            roundBo.setNodeName(nodeNameMap.get(roundBo.getNodeId()));
        }
        if (declarationId != null) {
            fillExpertViewColumns(shId, declarationId, reviewRounds.getRecords());
        }
        return reviewRounds;
    }

    /**
     * MMS 专家列表选了主题后，按 listType=22 已勾选列补申报字段。expertShow=false 的表单字段不返回。
     */
    private void fillExpertViewColumns(Integer shId, Long declarationId, List<XhyExpertReviewRoundBo> rounds) {
        List<XhyProjectDeclareRecordBo> records = rounds.stream().map(XhyExpertReviewRoundBo::getRecordBo).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(records)) {
            return;
        }
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(declarationId);
        if (declaration == null) {
            return;
        }
        List<ListColumnBo> columns = formClient.getListColumns(shId, 0, ListColumnTypeEnum.EXPERT_SCORE_MMS.getType(), declarationId);
        if (CollUtil.isEmpty(columns)) {
            return;
        }
        Set<String> staticProps = new HashSet<>(Arrays.asList("recordNo", "projectType", "projectName", "finishCompany", "finishUsers", "expertScore", "declareResult", "groupName", "auditCompanyShow"));
        Set<String> shownStatic = columns.stream().filter(e -> Boolean.TRUE.equals(e.getShow()) && staticProps.contains(e.getProp())).map(ListColumnBo::getProp).collect(Collectors.toSet());
        fillRecordStaticColumns(shId, records, declaration, shownStatic);
        if (declaration.getFormId() == null) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Set<Long> showFieldIds = columns.stream().filter(e -> Boolean.TRUE.equals(e.getShow()) && e.getFieldId() != null && !staticProps.contains(e.getProp())).map(ListColumnBo::getFieldId).collect(Collectors.toSet());
        if (showFieldIds.isEmpty()) {
            return;
        }
        List<FormFieldBo> formFields = formClient.getFields(shId, declaration.getFormId(), false);
        Set<Long> hiddenFromExpert = formFields == null ? Collections.emptySet() : formFields.stream().filter(e -> Boolean.FALSE.equals(e.getExpertShow())).map(FormFieldBo::getId).collect(Collectors.toSet());
        showFieldIds.removeAll(hiddenFromExpert);
        if (showFieldIds.isEmpty()) {
            return;
        }
        Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(shId, declaration.getFormId(), recordIds);
        records.forEach(record -> {
            Map<Long, List<FormAnswerItem>> answers = fieldAnswers.getOrDefault(record.getId(), Collections.emptyMap());
            Map<Long, List<FormAnswerItem>> kept = new HashMap<>();
            showFieldIds.forEach(fieldId -> {
                if (answers.containsKey(fieldId)) {
                    kept.put(fieldId, answers.get(fieldId));
                }
            });
            record.setFieldAnswers(kept);
        });
    }

    /**
     * 只补已勾选的静态列。申报编号、类型、名称在记录上，不用再查。
     */
    private void fillRecordStaticColumns(Integer shId, List<XhyProjectDeclareRecordBo> records, XhyProjectDeclaration declaration, Set<String> shownProps) {
        if (CollUtil.isEmpty(shownProps)) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        boolean needCompany = shownProps.contains("finishCompany");
        boolean needUsers = shownProps.contains("finishUsers");
        if (DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject()) && (needCompany || needUsers)) {
            Map<Long, String> companyNameMap = needCompany ? projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, recordIds) : Collections.emptyMap();
            Map<Long, String> userNameMap = needUsers ? projectDeclareRecordUserDao.getNameMapByRecordIds(shId, recordIds) : Collections.emptyMap();
            records.forEach(e -> {
                if (needCompany) {
                    e.setFinishCompany(companyNameMap.getOrDefault(e.getId(), ""));
                }
                if (needUsers) {
                    e.setFinishUsers(userNameMap.getOrDefault(e.getId(), ""));
                }
            });
        }
        if (shownProps.contains("auditCompanyShow")) {
            fillAuditCompanyShow(shId, records);
        }
        if (shownProps.contains("declareResult")) {
            setDeclareResult(records);
        }
        if (shownProps.contains("groupName")) {
            Map<Long, XhyProjectExpertGroupRecordBo> groupMap = expertGroupService.getExpertGroupByRecordIds(shId, recordIds);
            records.forEach(e -> {
                XhyProjectExpertGroupRecordBo group = groupMap.get(e.getId());
                if (group != null) {
                    e.setGroupName(group.getGroupName());
                }
            });
        }
        if (shownProps.contains("expertScore")) {
            List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIdsWithDetail(shId, recordIds);
            Map<Long, List<XhyExpertReviewRoundBo>> roundMap = roundBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId));
            records.forEach(e -> e.setRoundInfos(roundMap.get(e.getProcessId())));
        }
    }

    private void setDecTitle(XhyPage<XhyProjectDeclareRecordBo> page) {
        if (page.getRecords().isEmpty()) {
            return;
        }
        List<Long> decIds = page.getRecords().stream().map(XhyProjectDeclareRecordBo::getDeclarationId).distinct().collect(Collectors.toList());
        List<XhyProjectDeclarationBo> declarationBoList = projectDeclarationDao.findByIds(decIds);
        Map<Long, XhyProjectDeclarationBo> decTitleMap = declarationBoList.stream().collect(Collectors.toMap(XhyProjectDeclaration::getId, e -> e));
        List<Integer> processTemplateIds = declarationBoList.stream().map(XhyProjectDeclaration::getProcessTemplateId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, Boolean> showProcessMap = CollUtil.isEmpty(processTemplateIds) ? Collections.emptyMap() : processClient.getTemplateShowProcessByIds(processTemplateIds);
        page.getRecords().forEach(e -> {
            XhyProjectDeclarationBo declarationBo = decTitleMap.getOrDefault(e.getDeclarationId(), new XhyProjectDeclarationBo());
            e.setDecTitle(declarationBo.getTitle());
            e.setShowProcess(showProcessMap.get(declarationBo.getProcessTemplateId()));
        });
    }

    /**
     * 合并同一申报记录下多条单位审核日志，已审取 createTime 最新一条。
     */
    private List<ProcessRecordVo> mergeCompanyProcessRecordsBySubject(List<ProcessRecordVo> raw) {
        if (CollUtil.isEmpty(raw)) {
            return Collections.emptyList();
        }
        Map<Long, ProcessRecordVo> pending = new HashMap<>();
        Map<Long, ProcessRecordVo> reviewed = new HashMap<>();
        for (ProcessRecordVo vo : raw) {
            if (vo.getSubjectId() == null) {
                continue;
            }
            if (Objects.equals(vo.getReviewed(), 0)) {
                pending.putIfAbsent(vo.getSubjectId(), vo);
            } else {
                reviewed.merge(vo.getSubjectId(), vo, (a, b) -> {
                    Date ta = a.getCreateTime();
                    Date tb = b.getCreateTime();
                    if (ta == null) {
                        return b;
                    }
                    if (tb == null) {
                        return a;
                    }
                    return tb.after(ta) ? b : a;
                });
            }
        }
        List<ProcessRecordVo> merged = new ArrayList<>(pending.size() + reviewed.size());
        merged.addAll(pending.values());
        merged.addAll(reviewed.values());
        return merged;
    }

    private boolean matchCompanyAuditFilter(ProcessRecordVo vo, Integer reviewStatus, Integer auditedStatus) {
        if (reviewStatus == null) {
            return true;
        }
        if (Objects.equals(reviewStatus, 0)) {
            return Objects.equals(vo.getReviewed(), 0);
        }
        if (Objects.equals(reviewStatus, 1)) {
            if (!Objects.equals(vo.getReviewed(), 1)) {
                return false;
            }
            if (auditedStatus == null) {
                return true;
            }
            if (Objects.equals(auditedStatus, 1)) {
                return Objects.equals(vo.getOperateStatus(), 1);
            }
            if (Objects.equals(auditedStatus, 2)) {
                Integer os = vo.getOperateStatus();
                return os != null && (os == -1 || os == -2);
            }
        }
        return true;
    }

    private void fillCompanyAuditProcessInfo(Integer shId, List<Long> decIds, Map<Long, ProcessRecordVo> voByRecordId, XhyPage<XhyProjectDeclareRecordBo> recordPage) {
        if (CollUtil.isEmpty(recordPage.getRecords())) {
            return;
        }
        List<XhyProjectDeclarationBo> projectDeclaration = projectDeclarationDao.findByIds(decIds);
        Map<Long, XhyProjectDeclarationBo> declarationBoMap = projectDeclaration.stream().collect(Collectors.toMap(XhyProjectDeclaration::getId, e -> e, (o1, o2) -> o1));
        List<Long> userIds = recordPage.getRecords().stream().map(e -> {
            ProcessRecordVo v = voByRecordId.get(e.getId());
            return v != null ? v.getOperateUser() : null;
        }).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserBo> userMap = CollUtil.isEmpty(userIds) ? Collections.emptyMap() : userClient.getByIds(shId, userIds);
        recordPage.getRecords().forEach(e -> {
            ProcessRecordVo vo = voByRecordId.get(e.getId());
            e.setProcessTemplateId(declarationBoMap.getOrDefault(e.getDeclarationId(), new XhyProjectDeclarationBo()).getProcessTemplateId());
            if (vo == null) {
                return;
            }
            e.setReviewed(vo.getReviewed());
            e.setCanRollback(vo.getCanRollback());
            e.setProcessLogId(vo.getProcessLogId());
            if (Objects.equals(vo.getReviewed(), 0)) {
                e.setOperateStatus(0);
                e.setReviewOpinion("");
            } else {
                e.setOperateStatus(vo.getOperateStatus());
                String remark = vo.getRemark();
                e.setReviewOpinion(remark != null ? remark : "");
                e.setAuditTime(vo.getCreateTime());
                e.setAuditUserId(vo.getOperateUser());
                UserBo ub = userMap.get(vo.getOperateUser());
                e.setAuditUserName(ub != null ? ub.getUsername() : null);
            }
            ProcessUserBo processUserBo = new ProcessUserBo();
            processUserBo.setNodeName(vo.getNodeName());
            processUserBo.setNodeId(vo.getNodeId());
            processUserBo.setNodeType(vo.getNodeType());
            processUserBo.setFormId(vo.getNodeFormId());
            processUserBo.setAuditResultType(vo.getAuditResultType());
            if (e.getAuditUserId() != null) {
                processUserBo.setId(e.getAuditUserId());
                if (StringUtils.isNotBlank(e.getAuditUserName())) {
                    processUserBo.setName(e.getAuditUserName());
                }
            }
            e.setProcessUserBo(processUserBo);
        });
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> companyAuditDeclares(Integer shId, Long companyId, String keyword, Long declarationId, Integer reviewStatus, Integer auditedStatus, Integer pageNum, Integer pageSize) {
        List<Long> allDecList = projectDeclarationDao.getAllDecIds(shId, true, true);
        List<ProcessRecordVo> raw = processClient.getCompanyProcessRecords(shId, companyId, allDecList);
        List<ProcessRecordVo> merged = mergeCompanyProcessRecordsBySubject(raw);
        List<ProcessRecordVo> filtered = merged.stream().filter(v -> matchCompanyAuditFilter(v, reviewStatus, auditedStatus)).collect(Collectors.toList());
        List<Long> recordIds = filtered.stream().map(ProcessRecordVo::getSubjectId).distinct().collect(Collectors.toList());
        Map<Long, ProcessRecordVo> voByRecordId = filtered.stream().collect(Collectors.toMap(ProcessRecordVo::getSubjectId, v -> v, (a, b) -> a));
        if (recordIds.isEmpty()) {
            XhyPage<XhyProjectDeclareRecordBo> empty = new XhyPage<>(pageNum, pageSize);
            empty.setTotal(0);
            return empty;
        }
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getRecordPage(shId, recordIds, declarationId, keyword, pageNum, pageSize);
        fillCompanyAuditProcessInfo(shId, allDecList, voByRecordId, recordPage);
        setFinishInfo(shId, recordPage.getRecords());
        setDecTitle(recordPage);
        return recordPage;
    }

    @Override
    public List<Long> getCompanyAuditFilteredRecordIds(Integer shId, Long companyId, Integer reviewStatus, Integer auditedStatus) {
        List<Long> allDecList = projectDeclarationDao.getAllDecIds(shId, true, true);
        if (CollUtil.isEmpty(allDecList)) {
            return Collections.emptyList();
        }
        // 审核状态不在申报记录表上：取流程日志后按列表同一口径（合并多条日志 → matchCompanyAuditFilter）筛选
        List<ProcessRecordVo> merged = mergeCompanyProcessRecordsBySubject(processClient.getCompanyProcessRecords(shId, companyId, allDecList));
        return merged.stream().filter(v -> matchCompanyAuditFilter(v, reviewStatus, auditedStatus)).map(ProcessRecordVo::getSubjectId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo == null) {
            throw new BizException("申报记录不存在");
        }
        // 记录归属必须与登录租户一致，避免凭一个 recordId 删除别家的申报数据
        if (!shId.equals(recordBo.getShId())) {
            throw new NoAuthorityException();
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        // 删除主申报前先解绑它下面的辅申报，避免留下指向已删除记录的悬空 ref_id
        projectDeclareRecordDao.clearRefIdByRefIds(shId, recordId);
        //删除申报记录
        projectDeclareRecordDao.removeById(recordId);
        //删除申报人
        projectDeclareRecordUserDao.deleteRecordUsers(shId, recordId);
        //删除申报单位
        projectDeclareRecordCompanyDao.deleteRecordCompany(shId, recordId);
        //删除对应流程
        if (recordBo.getProcessId() != null) {
            processClient.delete(recordBo.getProcessId());
        }
        //如已分配专家组 删除分组记录
        expertGroupService.deleteGroupRecord(recordBo.getId());
        //删除提交的表单
        formClient.deleteAnswerByRecordId(shId, recordId, declarationBo.getFormId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Integer shId, Long recordId, Long userId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        AssertUtils.error(!recordBo.canWithDraw(declarationBo), "当前状态不能撤回");
        recordBo.setStatus(DeclareRecordStageStatusEnum.REVOKE.getValue());
        projectDeclareRecordDao.updateById(recordBo);
        //撤销流程
        processClient.processRollback(userId, recordBo.getProcessId());
    }

    @Override
    public XhyPage<PcSearchDeclareVo> searchDeclare(Integer shId, String projectName, Integer type, Integer page, Integer size) {
        XhyPage<PcSearchDeclareVo> searchPage = new XhyPage<>();
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.findByProjectName(shId, projectName, type, page, size);
        searchPage.setTotal(recordPage.getTotal());
        if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) {
            List<PcSearchDeclareVo> searchDeclareVos = new ArrayList<>();
            for (XhyProjectDeclareRecordBo recordBo : recordPage.getRecords()) {
                PcSearchDeclareVo searchDeclareVo = new PcSearchDeclareVo();
                searchDeclareVo.setDeclarer(recordBo.getDeclarer());
                searchDeclareVo.setApplyTime(recordBo.getDeclareTime());
                searchDeclareVo.setProjectName(recordBo.getProjectName());
                searchDeclareVos.add(searchDeclareVo);
            }
            searchPage.setRecords(searchDeclareVos);
        }
        return searchPage;
    }

    @Override
    public List<DeclareRecordVo> getRecordInfo(Integer shId, List<Long> declareRecordIds) {
        //获取申报记录
        List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordDao.findByRecordIds(shId, declareRecordIds);
        //获取申报信息
        List<Long> declareIds = recordBos.stream().map(XhyProjectDeclareRecordBo::getDeclarationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyProjectDeclarationBo> declarationBoMap = projectDeclarationDao.findByIds(declareIds).stream().collect(Collectors.toMap(XhyProjectDeclarationBo::getId, e -> e, (a, b) -> a));
        List<DeclareRecordVo> result = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(recordBos)) {
            for (XhyProjectDeclareRecordBo recordBo : recordBos) {
                DeclareRecordVo recordVo = new DeclareRecordVo();
                BeanUtils.copyProperties(recordBo, recordVo);
                recordVo.setRecordId(recordBo.getId());
                XhyProjectDeclarationBo declarationBo = declarationBoMap.getOrDefault(recordBo.getDeclarationId(), new XhyProjectDeclarationBo());
                recordVo.setTitle(declarationBo.getTitle());
                result.add(recordVo);
            }
        }
        return result;
    }

    @Override
    public void updatePay(Long recordId, Integer payNotifyId, Integer payStatus) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo != null) {
            recordBo.setPayStatus(payStatus);
            recordBo.setUpdateTime(new Date());
            projectDeclareRecordDao.updateById(recordBo);
        }
    }

    @Override
    public DeclareRecordVo getRecordById(Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo == null) {
            return null;
        }
        DeclareRecordVo recordVo = new DeclareRecordVo();
        BeanUtils.copyProperties(recordBo, recordVo);
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        recordVo.setRecordId(recordBo.getId());
        recordVo.setTitle(declarationBo.getTitle());
        return recordVo;
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> recordIds) {
        Map<Long, String> result = new HashMap<>();
        List<XhyProjectDeclareRecordBo> declareRecordBos = projectDeclareRecordDao.findByRecordIds(shId, recordIds);
        if (CommonUtil.collectionIsNotNull(declareRecordBos)) {
            //查询申报主题
            List<Long> declareIds = declareRecordBos.stream().map(XhyProjectDeclareRecordBo::getDeclarationId).collect(Collectors.toList());
            List<XhyProjectDeclarationBo> declarationBos = projectDeclarationDao.findByIds(declareIds);
            Map<Long, String> declareMap = declarationBos.stream().collect(Collectors.toMap(XhyProjectDeclarationBo::getId, XhyProjectDeclarationBo::getTitle));
            for (XhyProjectDeclareRecordBo item : declareRecordBos) {
                result.put(item.getId(), declareMap.getOrDefault(item.getDeclarationId(), "") + (CommonUtil.isBlank(item.getContactName()) ? "" : ("(" + item.getContactName() + ")")) + "-" + item.getProjectName());
            }
        }
        return result;
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return projectDeclareRecordDao.searchProcessIdsByApplySubject(shId, applySubject);
    }

    @Override
    public Long getDeclareId(Integer shId, Long recordId) {
        // 管理端按登录协会校验记录归属后再返回申报 id
        XhyProjectDeclareRecordBo declareRecordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(declareRecordBo == null || !Objects.equals(declareRecordBo.getShId(), shId), "申报记录不存在或无操作权限");
        return declareRecordBo.getDeclarationId();
    }

    @Override
    public Long getDeclareId(Long recordId) {
        XhyProjectDeclareRecordBo declareRecordBo = projectDeclareRecordDao.findById(recordId);
        return declareRecordBo == null ? null : declareRecordBo.getDeclarationId();
    }

    @Override
    public void noticeExpertComment(Integer shId, Long roundId) {
        List<Long> expertUserIds = expertReviewRoundService.getUnCommitExpertUserIds(shId, roundId);
        if (CollUtil.isEmpty(expertUserIds)) {
            throw new BizException("暂无可通知的专家");
        }
        messagePushClient.pushSubscribeTemplateBatch(shId, expertUserIds, null, SystemMessageTypeEnum.EXPERT_COMMENT.getType(), null);
    }

    @Override
    public String getExpertReviewApplyDoc(Integer shId, Long recordId, Long templateId) {
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        if (record == null) {
            throw new ValidateException("参数错误，未找到申报记录");
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(record.getDeclarationId());
        if (declarationBo == null) {
            throw new ValidateException("参数错误，未找到申报信息");
        }
        // 盲评模式下不允许导出申报表
        if (Boolean.TRUE.equals(declarationBo.getBlindReviewEnabled())) {
            throw new BizException("盲评模式下不支持查看申报表");
        }
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getById(templateId, record.getProjectTypeId());
        if (templateBo == null) {
            throw new ValidateException("参数错误，未找到模板信息");
        }
        XhyProjectDeclarationDocTemplateTypeBo curDocTemplateType = templateBo.getCurDocTemplateType();
        if (curDocTemplateType == null) {
            throw new ValidateException("【{}】模板配置错误，请检查模板信息！", templateBo.getDocName());
        }
        setFinishInfo(shId, Collections.singletonList(record));
        //构造专家评审表单和申报信息表单
        Map<Long, List<FormPageBo>> pageDataMap = buildPageData(Collections.singletonList(record), declarationBo);
        List<FormPageBo> formPageBos = pageDataMap.get(record.getId());
        FormDocExportDto exportDto = FormDocExportDto.builder().formPages(formPageBos).shId(shId).formId(declarationBo.getFormId()).docTemplate(curDocTemplateType.getDocUrl()).exportType(curDocTemplateType.getExportType()).finishCompany(record.getFinishCompany()).finishUser(record.getFinishUsers()).declare(record.resolveVoteTargetName()).build();
        return formDocClient.getApplyDocByForm(exportDto);
    }

    /**
     * 构造专家评审表单和申报信息表单 用于导出
     * @return Map<recordId, 表单信息集合>
     */
    private Map<Long, List<FormPageBo>> buildPageData(List<XhyProjectDeclareRecordBo> records, XhyProjectDeclarationBo declaration) {
        Integer shId = declaration.getShId();
        //获取所有专家评审流程记录
        List<Long> processIds = records.stream().map(XhyProjectDeclareRecordBo::getProcessId).collect(Collectors.toList());
        List<XhyExpertReviewRoundBo> reviewRoundBoList = expertReviewRoundService.getRoundWithSubmissionByProcessIds(declaration.getShId(), processIds);
        //构造记录id和操作人姓名的映射
        Map<Long, String> optUserNameMap = reviewRoundBoList.stream().flatMap(e -> e.getSubmissions().stream()).collect(Collectors.toMap(XhyExpertReviewSubmissionBo::getId, XhyExpertReviewSubmissionBo::getOperateUserName, (a, b) -> a));
        //获取所有专家评审表单数据 组装成page数据方便导出
        Map<Long, List<FormPageBo>> formPageMap = new HashMap<>();
        //遍历每个专家评审表单
        for (XhyExpertReviewRoundBo roundBo : reviewRoundBoList) {
            Long formId = roundBo.getFormId();
            List<Long> submissionIds = roundBo.getSubmissions().stream().map(XhyExpertReviewSubmission::getId).collect(Collectors.toList());
            //获取表单数据
            List<FormPageBo> formPages = formClient.findByRecordIds(shId, formId, submissionIds, false);
            Map<Long, FormPageBo> pageIdMap = formPages.stream().collect(Collectors.toMap(FormPageBo::getId, e -> e, (a, b) -> a));
            //根据流程id划分对应的字段答案 Map<processId, Map<pageId, 表单页>>
            Map<Long, FormPageBo> processPageBoMap = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream()).filter(e -> e.getRecordId() != null).collect(Collectors.groupingBy(PageFieldBo::getPageId, Collectors.collectingAndThen(Collectors.toList(), list -> {
                FormPageBo newPageBo = new FormPageBo();
                FormPageBo pageBo = pageIdMap.get(list.get(0).getPageId());
                BeanUtil.copyProperties(pageBo, newPageBo);
                newPageBo.setPageFieldAnswers(list);
                return newPageBo;
            })));
            //遍历每个流程的表单内容 并组装
            for (Map.Entry<Long, FormPageBo> pageEntry : processPageBoMap.entrySet()) {
                Long recordId = roundBo.getRecordId();
                List<FormPageBo> pageBos = formPageMap.getOrDefault(recordId, new ArrayList<>());
                pageBos.add(pageEntry.getValue());
                formPageMap.put(recordId, buildPageData(pageBos, optUserNameMap));
            }
        }
        //也要添加申报表单数据
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        List<FormPageBo> formPages = formClient.findByRecordIds(shId, declaration.getFormId(), recordIds, false);
        Map<Long, FormPageBo> pageIdMap = formPages.stream().collect(Collectors.toMap(FormPageBo::getId, e -> e, (a, b) -> a));
        //构造申报记录id和答案的映射
        Map<Long, FormPageBo> recordPageMap = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream()).filter(e -> e.getRecordId() != null).collect(Collectors.groupingBy(PageFieldBo::getRecordId, Collectors.collectingAndThen(Collectors.toList(), list -> {
            FormPageBo newPageBo = new FormPageBo();
            FormPageBo pageBo = pageIdMap.get(list.get(0).getPageId());
            BeanUtil.copyProperties(pageBo, newPageBo);
            newPageBo.setPageFieldAnswers(list);
            return newPageBo;
        })));
        for (Map.Entry<Long, FormPageBo> pageEntry : recordPageMap.entrySet()) {
            Long recordId = pageEntry.getKey();
            FormPageBo pageBo = pageEntry.getValue();
            List<FormPageBo> pages = formPageMap.getOrDefault(recordId, new ArrayList<>());
            pages.add(pageBo);
            formPageMap.put(recordId, pages);
        }
        return formPageMap;
    }

    /**
     * 组装page导出数据 pages中可能存在多个record 按以下规则处理
     * 1. 同一字段存在多个答案，按该方式分隔 姓名1：答案1 \n 姓名2：答案2
     * 2. 只存在一个答案，则直接显示答案
     */
    private List<FormPageBo> buildPageData(List<FormPageBo> formPages, Map<Long, String> optUserNameMap) {
        return formPages.stream().peek(page -> {
            List<PageFieldBo> pageFieldBos = page.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).filter(e -> StrUtil.isNotBlank(e.getAnswer())).collect(Collectors.groupingBy(FormFieldBo::getId)).values().stream().map(fields -> {
                PageFieldBo answerBo = new PageFieldBo();
                if (fields.size() > 1) {
                    String ans = fields.stream().map(field -> optUserNameMap.getOrDefault(field.getRecordId(), "") + ":" + field.getAnswer()).collect(Collectors.joining(System.lineSeparator()));
                    FormFieldBo newFiled = fields.get(0);
                    newFiled.setAnswerItems(Collections.singletonList(new FormAnswerItem(ans)));
                    answerBo.setFields(Collections.singletonList(newFiled));
                } else {
                    answerBo.setFields(fields);
                }
                return answerBo;
            }).collect(Collectors.toList());
            page.setPageFieldAnswers(pageFieldBos);
        }).collect(Collectors.toList());
    }

    @Override
    public String getApplyDoc(Integer shId, Long recordId, Long templateId) {
        XhyProjectDeclareRecordBo record = projectDeclareRecordDao.findById(recordId);
        if (record == null) {
            throw new BizException("参数错误，未找到申报记录");
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(record.getDeclarationId());
        if (declarationBo == null) {
            throw new BizException("参数错误，未找到申报信息");
        }
        //有模板id则直接获取 没有则尝试查找当前流程节点绑定的模板
        XhyProjectDeclarationDocTemplateBo templateBo;
        if (templateId != null) {
            templateBo = docTemplateService.getById(templateId, record.getProjectTypeId());
        } else {
            templateBo = findCurNodeTemplate(record.getProcessId(), record.getProjectTypeId());
        }
        if (templateBo == null) {
            throw new BizException("未找到申报表模版");
        }
        if (templateBo.getCurDocTemplateType() == null) {
            throw new BizException("【{}】模板配置错误，请检查模板信息！", templateBo.getDocName());
        }
        setFinishInfo(shId, Collections.singletonList(record));
        FormDocExportDto exportDto = FormDocExportDto.builder().recordId(recordId).shId(shId).formId(declarationBo.getFormId()).docTemplate(templateBo.getDocUrl()).exportType(templateBo.getExportType()).finishCompany(record.getFinishCompany()).finishUser(record.getFinishUsers()).declare(record.resolveVoteTargetName()).build();
        return formDocClient.getApplyDocByForm(exportDto);
    }

    @Override
    public String getApplyDoc(Long declareId, List<FormPageBo> formPages, Long templateId, Long projectTypeId) {
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareId);
        if (declarationBo == null) {
            throw new ValidateException("参数错误，未找到申报信息");
        }
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getById(templateId, projectTypeId);
        if (templateBo == null) {
            throw new ValidateException("参数错误，未找到模板信息");
        }
        FormDocExportDto exportDto = FormDocExportDto.builder().formPages(formPages).shId(declarationBo.getShId()).formId(declarationBo.getFormId()).docTemplate(templateBo.getDocUrl()).exportType(templateBo.getExportType()).build();
        return formDocClient.getApplyDocByForm(exportDto);
    }

    /**
     * 批量导出申报表
     */
    @Override
    public String batchGetApplyDoc(DeclareApplyExportDto dto) {
        //获取申报信息和模板信息
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(dto.getDeclareId());
        if (declarationBo == null) {
            throw new ValidateException("参数错误，未找到申报信息");
        }
        List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordDao.findByDeclarationId(dto.getShId(), dto.getDeclareId(), dto.getRecordIds());
        if (CollUtil.isEmpty(recordBos)) {
            throw new ValidateException("参数错误，未找到申报记录");
        }
        XhyProjectDeclarationDocTemplateBo templateBo = docTemplateService.getById(dto.getTemplateId(), null);
        if (templateBo == null || CollUtil.isEmpty(templateBo.getTemplateTypeBoList())) {
            throw new ValidateException("参数错误，未找到模板信息");
        }
        List<Long> processIds = recordBos.stream().map(XhyProjectDeclareRecord::getProcessId).collect(Collectors.toList());
        //获取各流程分配的专家名称
        List<XhyExpertReviewRoundBo> reviewRoundBos = expertReviewRoundService.getRoundWithSubmissionByProcessIds(dto.getShId(), processIds);
        //取第一个审批节点的前5名专家
        Map<Long, String> expertNameMap = reviewRoundBos.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId, Collectors.collectingAndThen(Collectors.toList(), list -> {
            List<XhyExpertReviewSubmissionBo> submissionBoList = list.stream().flatMap(e -> e.getSubmissions().stream()).collect(Collectors.toList());
            StringBuilder builder = new StringBuilder();
            int index = 0;
            for (XhyExpertReviewSubmissionBo bo : submissionBoList) {
                if (index > 4) {
                    //最多展示5个专家名称
                    break;
                }
                builder.append(bo.getOperateUserName());
                if (index++ < list.size() - 1) {
                    builder.append(",");
                }
            }
            return builder.toString();
        })));
        //获取工作组信息
        Map<Long, XhyProjectExpertGroupRecordBo> expertGroupMap = expertGroupService.getExpertGroupByRecordIds(dto.getShId(), dto.getRecordIds());
        //构造专家评审表单和申报信息表单 用于导出
        Map<Long, List<FormPageBo>> pageDataMap = buildPageData(recordBos, declarationBo);
        //遍历所有申报记录 生成申报表
        Long taskId = dto.getTaskId();
        String baseKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + dto.getShId();
        String tempKey = baseKey + "/zipTemp/" + taskId + "/";
        String saveKey = baseKey + "/zip/declareExpertReviewApplyExport/" + taskId + "/专家评审申报表导出.zip";
        setFinishInfo(dto.getShId(), recordBos);
        for (XhyProjectDeclareRecordBo record : recordBos) {
            //获取模板类型
            XhyProjectDeclarationDocTemplateTypeBo curDocTemplateType = templateBo.findCurDocTemplateType(record.getProjectTypeId());
            //获取申报信息表单
            List<FormPageBo> formPageBos = pageDataMap.get(record.getId());
            if (CollUtil.isEmpty(formPageBos)) {
                continue;
            }
            //生成申报表
            FormDocExportDto exportDto = FormDocExportDto.builder().formPages(formPageBos).shId(declarationBo.getShId()).formId(declarationBo.getFormId()).docTemplate(curDocTemplateType.getDocUrl()).exportType(curDocTemplateType.getExportType()).finishUser(record.getFinishUsers()).finishCompany(record.getFinishCompany()).declare(record.resolveVoteTargetName()).build();
            String url = formDocClient.getApplyDocByForm(exportDto);
            //复制申报表到指定目录
            //文件名称：申报名称+当前专家组+主评专家辅评专家
            StringBuilder builder = new StringBuilder(record.getDeclarer());
            String groupName = expertGroupMap.getOrDefault(record.getId(), new XhyProjectExpertGroupRecordBo()).getGroupName();
            if (StrUtil.isNotBlank(groupName)) {
                builder.append("-").append(groupName);
            }
            String expertNames = expertNameMap.get(record.getProcessId());
            if (StrUtil.isNotBlank(expertNames)) {
                builder.append("-").append(expertNames);
            }
            builder.append(".").append(ExportTypeEnum.getByKey(curDocTemplateType.getExportType()).getFileSuffix().getSuffix());
            cosClientUtils.copyFile(COSClientUtils.getKey(url), tempKey + builder);
        }
        //调用cos打包
        return cosClientUtils.fileCompress(saveKey, tempKey, taskId);
    }

    /**
     * 获取当前流程节点绑定的模板
     */
    private XhyProjectDeclarationDocTemplateBo findCurNodeTemplate(Long processId, Long projectTypeId) {
        if (processId == null) {
            return null;
        }
        ProcessBo processBo = processClient.getProcessWithCurNode(processId);
        if (processBo == null || processBo.getCurrentNode() == null) {
            return null;
        }
        return docTemplateService.getByNodeId(processBo.getCurrentNode().getId(), projectTypeId);
    }

    @Transactional
    @Override
    public void updateSingleFieldAns(Integer shId, SingleFieldAnswer fieldAnswer) {
        // 先按记录 id 校验归属，再调用表单服务改答案，避免改其他协会的申报
        XhyProjectDeclareRecordBo declareRecord = projectDeclareRecordDao.findById(fieldAnswer.getRecordId());
        AssertUtils.error(declareRecord == null || !Objects.equals(declareRecord.getShId(), shId), "申报记录不存在或无操作权限");
        //修改表单字段
        FormFieldBo formFieldBo = formClient.updateSingleFieldAns(fieldAnswer);
        //修改业务字段
        DeclareStaticFieldPool staticField = PROPERTY_MAP.get(formFieldBo.getFieldProperty());
        //如果字段没有属性值说明是自定义字段
        if (staticField == null) {
            return;
        }
        //修改实体表数据
        String answer = null;
        if (!fieldAnswer.getAnswers().isEmpty()) {
            FormAnswerItem answerItem = fieldAnswer.getAnswers().get(0);
            answer = StringUtils.isNotBlank(answerItem.getBizValue()) ? answerItem.getBizValue() : answerItem.getAnswer();
        }
        if (Objects.equals(formFieldBo.getFieldProperty(), companyName.getFieldProperty()) || Objects.equals(formFieldBo.getFieldProperty(), username.getFieldProperty()) || Objects.equals(formFieldBo.getFieldProperty(), mobile.getFieldProperty()) || Objects.equals(formFieldBo.getFieldProperty(), projectName.getFieldProperty())) {
            XhyProjectDeclareRecordBo declareRecordBo = projectDeclareRecordDao.findById(fieldAnswer.getRecordId());
            XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareRecordBo.getDeclarationId());
            boolean isUpdate = false;
            if (Objects.equals(formFieldBo.getFieldProperty(), companyName.getFieldProperty())) {
                projectDeclareRecordCompanyDao.updateCompanyName(declareRecordBo.getId(), fieldAnswer.getAnswerId(), FormAnswerUtils.getAnswer(fieldAnswer.getAnswers()));
            }
            if (Objects.equals(formFieldBo.getFieldProperty(), username.getFieldProperty())) {
                projectDeclareRecordUserDao.updateUsername(declareRecordBo.getId(), fieldAnswer.getAnswerId(), FormAnswerUtils.getAnswer(fieldAnswer.getAnswers()));
            }
            if (Objects.equals(formFieldBo.getFieldProperty(), mobile.getFieldProperty())) {
                declareRecordBo.setDeclarerMobile(answer);
                isUpdate = true;
            } else {
                if (declarationBo.getDeclarationSubject().equals(DeclarationSubjectEnum.COMPANY.getType()) && Objects.equals(formFieldBo.getFieldProperty(), companyName.getFieldProperty())) {
                    declareRecordBo.setDeclarer(answer);
                    isUpdate = true;
                } else if (declarationBo.getDeclarationSubject().equals(DeclarationSubjectEnum.PERSON.getType()) && Objects.equals(formFieldBo.getFieldProperty(), username.getFieldProperty())) {
                    declareRecordBo.setDeclarer(answer);
                    isUpdate = true;
                } else if (declarationBo.getDeclarationSubject().equals(DeclarationSubjectEnum.PROJECT.getType()) && Objects.equals(formFieldBo.getFieldProperty(), projectName.getFieldProperty())) {
                    declareRecordBo.setDeclarer(answer);
                    declareRecordBo.setProjectName(answer);
                    isUpdate = true;
                }
            }
            if (isUpdate) {
                projectDeclareRecordDao.updateById(declareRecordBo);
            }
        } else if (Objects.equals(formFieldBo.getFieldProperty(), projectType.getFieldProperty()) && FormFieldTypeEnum.hasOption(formFieldBo.getParamType())) {
            String projectType = fieldAnswer.getAnswers().get(0).getAnswer();
            projectDeclareRecordDao.updateSingleColumnById(formFieldBo.getShId(), staticField.getTableName(), "project_type", fieldAnswer.getRecordId(), projectType);
            projectDeclareRecordDao.updateSingleColumnById(formFieldBo.getShId(), staticField.getTableName(), "project_type_id", fieldAnswer.getRecordId(), answer);
        } else {
            projectDeclareRecordDao.updateSingleColumnById(formFieldBo.getShId(), staticField.getTableName(), staticField.getColumnName(), fieldAnswer.getRecordId(), answer);
        }
    }

    @Override
    public Long getDeclareFormId(Integer shId, Long declareId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(declareId);
        // 跨服务读取申报表前校验租户归属，并把不存在场景转换为明确业务异常，避免 NPE 500。
        AssertUtils.error(declaration == null || !Objects.equals(shId, declaration.getShId()), "项目申报不存在或无权限");
        return declaration.getFormId();
    }

    @Override
    public String exportExpertRecords(Integer shId, Long userId, Long declarationId, Integer reviewStatus, String keyword, String auditResult, Long groupId, Integer history, Integer publishStatus) {
        if (declarationId == null) {
            throw new BizException("请选择申报主题");
        }
        // 导出跟随当前列表：已评审导当前节点的已评审，历史记录导已离开节点的已评审，
        // 名称、评审结果关键词、工作组筛选、上下线口径都与列表一致
        XhyPage<XhyExpertReviewRoundBo> recordPages = getExpertRecords(shId, userId, 1, 10000, keyword, declarationId, 1, auditResult, groupId, null, null, history, publishStatus);
        if (CollUtil.isEmpty(recordPages.getRecords())) {
            throw new ValidateException("暂无可导出数据");
        }
        XhyExpertReviewRoundBo reviewRoundBo = recordPages.getRecords().get(0);
        XhyProjectDeclareRecordBo declareRecordBo = projectDeclareRecordDao.findById(reviewRoundBo.getRecordId());
        List<XhyProjectExpertScoreCategoryBo> categoryBoList = projectExpertScoreCategoryService.list(shId, declarationId, declareRecordBo.getProjectTypeId(), reviewRoundBo.getNodeId());
        //获取表头
        List<List<String>> heads = new ArrayList<>();
        heads.add(Collections.singletonList("项目类型"));
        heads.add(Collections.singletonList("申报名称"));
        heads.add(Collections.singletonList("申报日期"));
        for (XhyProjectExpertScoreCategoryBo scoreCategoryBo : categoryBoList) {
            heads.add(Collections.singletonList(scoreCategoryBo.getName()));
        }
        heads.add(Collections.singletonList("评审分数"));
        heads.add(Collections.singletonList("评审结果"));
        heads.add(Collections.singletonList("评审意见"));
        List<XhyExpertReviewRoundBo> reviewRoundBos = recordPages.getRecords();
        List<Long> submissionIds = reviewRoundBos.stream().map(e -> e.getSubmissionBo().getId()).collect(Collectors.toList());
        Map<Long, List<XhyProjectExpertCategoryScoreRecordBo>> categoryScoreMap = projectExpertScoreCategoryService.getCategoryScoreRecordBySubmissionIds(shId, submissionIds);
        //获取数据
        List<List<Object>> data = new ArrayList<>();
        for (XhyExpertReviewRoundBo roundBo : reviewRoundBos) {
            XhyProjectDeclareRecordBo recordBo = roundBo.getRecordBo();
            List<Object> columnData = new ArrayList<>();
            columnData.add(recordBo.getProjectType());
            columnData.add(StringUtils.isNotBlank(recordBo.getProjectName()) ? recordBo.getProjectName() : recordBo.getDeclarer());
            columnData.add(recordBo.getDeclareTime());
            XhyExpertReviewSubmissionBo submissionBo = roundBo.getSubmissionBo();
            List<XhyProjectExpertCategoryScoreRecordBo> scoreRecordBoList = categoryScoreMap.getOrDefault(submissionBo.getId(), new ArrayList<>(0));
            Map<Long, BigDecimal> scoreMap = scoreRecordBoList.stream().collect(Collectors.toMap(XhyProjectExpertCategoryScoreRecord::getCategoryId, e -> e.getFinalScore()));
            for (XhyProjectExpertScoreCategoryBo scoreCategoryBo : categoryBoList) {
                columnData.add(scoreMap.getOrDefault(scoreCategoryBo.getId(), BigDecimal.ZERO));
            }
            columnData.add(submissionBo.finalScore());
            columnData.add(submissionBo.getAuditResultType());
            columnData.add(submissionBo.getRemark());
            data.add(columnData);
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "评审列表", heads, null);
        return cosClientUtils.uploadFile(bytes, shId, "评审列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public ProjectDeclarationDashboard getDashboardData(HttpServletRequest request) {
        XhyPrincipal principal = tokenUtil.getPrincipal(request);
        Long userId = principal.getUserId();
        ProjectDeclarationDashboard dashboard = new ProjectDeclarationDashboard();
        dashboard.setExpertReviewNum(-1);
        dashboard.setCompanyAuditNum(-1);
        dashboard.setDeclareNum(-1);
        if (principal.getPrincipalType() == 5) {
            return dashboard;
        }
        //专家待评审数量
        ExpertInfoBo expertInfoBo = userClient.getExpertInfoByUserId(userId);
        if (expertInfoBo == null) {
            return dashboard;
        }
        Integer expertUserTodoNum = expertReviewRoundService.getExpertUserTodoNum(expertInfoBo.getShId(), userId, 1);
        //查询审批状态数量
        dashboard.setExpertReviewNum(expertUserTodoNum);
        return dashboard;
    }

    @Override
    public DeclareRecordInfoDto declareRecordDetail(Long recordId) {
        XhyProjectDeclareRecordBo record = getRecordDetail(recordId);
        XhyProjectDeclarationBo declaration = getDetail(record.getDeclarationId());
        // 盲评过滤：开启盲评时从申报记录表单中移除 expertShow=false 的字段
        if (Boolean.TRUE.equals(declaration.getBlindReviewEnabled()) && CollUtil.isNotEmpty(record.getFormPages())) {
            record.getFormPages().forEach(page -> {
                if (CollUtil.isNotEmpty(page.getPageFieldAnswers())) {
                    page.getPageFieldAnswers().forEach(answer -> {
                        if (CollUtil.isNotEmpty(answer.getFields())) {
                            answer.setFields(answer.getFields().stream().filter(f -> !Boolean.FALSE.equals(f.getExpertShow())).collect(Collectors.toList()));
                        }
                    });
                    page.getPageFieldAnswers().removeIf(e -> CollUtil.isEmpty(e.getFields()));
                }
            });
            record.getFormPages().removeIf(e -> CollUtil.isEmpty(e.getPageFieldAnswers()));
        }
        DeclareRecordInfoDto res = new DeclareRecordInfoDto();
        res.setDeclaration(declaration);
        res.setRecord(record);
        return res;
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getUserCommitList(Integer shId, Long userId, Long declareId, String keyword, Integer page, Integer size) {
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        //校验当前用户是否为单位会员的管理员 管理员允许查看单位内所有人的提交记录
        CompanyBo companyBo = userClient.checkIsCompanyAdmin(userId);
        if (companyBo != null) {
            List<Long> userIdList = userClient.getByCompanyId(shId, companyBo.getId()).stream().map(UserBo::getId).collect(Collectors.toList());
            userIds.addAll(userIdList);
        }
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getUserCommitList(shId, userIds, declareId, keyword, page, size);
        enrichMmsRecordPage(shId, recordPage, null);
        return recordPage;
    }

    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getMmsUserCommitList(Integer shId, Long userId, MmsDeclareRecordSearchDto searchDto, Integer page, Integer size) {
        normalizeMmsSearch(searchDto);
        validateMmsDeclaration(shId, searchDto.getDeclarationId());
        normalizeMmsSearchTime(searchDto);
        List<Long> userIds = getMmsUserIds(shId, userId);
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getMmsUserCommitList(shId, userIds, searchDto, page, size);
        XhyProjectDeclaration declaration = searchDto.getDeclarationId() == null ? null : projectDeclarationDao.findById(searchDto.getDeclarationId());
        enrichMmsRecordPage(shId, recordPage, declaration == null ? null : declaration.getFormId());
        return recordPage;
    }

    @Override
    public List<Long> getMmsUserCommitRecordIds(Integer shId, Long userId, MmsDeclareRecordSearchDto searchDto) {
        normalizeMmsSearch(searchDto);
        validateMmsDeclaration(shId, searchDto.getDeclarationId());
        normalizeMmsSearchTime(searchDto);
        return projectDeclareRecordDao.getMmsUserCommitRecordIds(shId, getMmsUserIds(shId, userId), searchDto);
    }

    private List<Long> getMmsUserIds(Integer shId, Long userId) {
        List<Long> userIds = new ArrayList<>();
        userIds.add(userId);
        // 单位管理员的列表范围包含单位成员，统计和导出必须复用同一身份展开规则。
        CompanyBo companyBo = userClient.checkIsCompanyAdmin(userId);
        if (companyBo != null) {
            userIds.addAll(userClient.getByCompanyId(shId, companyBo.getId()).stream().map(UserBo::getId).collect(Collectors.toList()));
        }
        return userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    @Override
    public String getMmsRecordExportTitle(Integer shId, MmsDeclareRecordExportDto dto) {
        // 创建任务前校验登录协会归属，避免把无效项目推迟到 Worker 才报错。
        AssertUtils.error(dto.getDeclarationId() == null, "请先选择项目申报后再导出");
        validateMmsDeclaration(shId, dto.getDeclarationId());
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(dto.getDeclarationId());
        return StrUtil.isBlank(dto.getExportTitle()) ? declaration.getTitle() + "-MMS申报记录导出" : dto.getExportTitle();
    }

    /**
     * 旧参数 declareId 回落到 declarationId，分类缺省为全部。
     */
    private void normalizeMmsSearch(MmsDeclareRecordSearchDto searchDto) {
        if (searchDto.getDeclarationId() == null) {
            searchDto.setDeclarationId(searchDto.getDeclareId());
        }
        if (searchDto.getRecordCategory() == null) {
            searchDto.setRecordCategory(MmsDeclareRecordCategoryEnum.ALL);
        }
    }

    private void validateMmsDeclaration(Integer shId, Long declarationId) {
        if (declarationId == null) {
            return;
        }
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(declarationId);
        AssertUtils.error(declaration == null || !Objects.equals(shId, declaration.getShId()), "项目申报不存在或无权限");
    }

    private void normalizeMmsSearchTime(MmsDeclareRecordSearchDto searchDto) {
        if (searchDto.getRecordCategory() == MmsDeclareRecordCategoryEnum.DRAFT) {
            // 草稿没有正式申报时间，服务端必须忽略客户端残留的日期条件。
            searchDto.setYear(null);
            searchDto.setStartTime(null);
            searchDto.setEndTime(null);
            return;
        }
        if (searchDto.getYear() != null) {
            // 年份和精确日期不能同时生效，直接拒绝冲突参数，避免导出范围被静默覆盖。
            AssertUtils.error(searchDto.getStartTime() != null || searchDto.getEndTime() != null, "年份与申报时间不能同时筛选");
            // 统一使用日期工具计算年度边界，避免手工操作 Calendar 时残留当前时间字段。
            Date yearDate = DateUtil.parse(String.valueOf(searchDto.getYear()), "yyyy");
            Date start = DateUtil.beginOfYear(yearDate);
            Date end = DateUtil.offsetYear(start, 1);
            searchDto.setStartTime(start);
            searchDto.setEndTime(end);
            return;
        }
        if (searchDto.getEndTime() != null) {
            // 结束时间按前端日期条件采用右开区间，向后偏移一天以包含整日数据。
            searchDto.setEndTime(DateUtil.offsetDay(searchDto.getEndTime(), 1));
        }
    }

    /**
     * MMS 列表补齐流程、单位、主题、结果和已配置动态字段，避免前端额外逐条请求。
     */
    private void enrichMmsRecordPage(Integer shId, XhyPage<XhyProjectDeclareRecordBo> recordPage, Long formId) {
        if (CommonUtil.collectionIsNotNull(recordPage.getRecords())) {
            // 收集这些申报记录的id
            List<Long> processIds = recordPage.getRecords().stream().map(XhyProjectDeclareRecord::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
            if (CommonUtil.collectionIsNotNull(processIds)) {
                setProcessUser(shId, recordPage.getRecords());
            }
            //展示完成单位和完成人员
            setFinishInfo(shId, recordPage.getRecords());
            List<Long> recordIds = recordPage.getRecords().stream().map(XhyProjectDeclareRecord::getId).filter(Objects::nonNull).collect(Collectors.toList());
            if (formId != null && !recordIds.isEmpty()) {
                Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(shId, formId, recordIds);
                recordPage.getRecords().forEach(record -> record.setFieldAnswers(fieldAnswers.getOrDefault(record.getId(), new HashMap<>(0))));
            }
            // 静态列与秘书处同一套，会员端只补展示值，不提供评分、分组等操作入口。
            fillGroupName(recordPage.getRecords());
            fillAuditCompanyShow(shId, recordPage.getRecords());
            if (!recordIds.isEmpty()) {
                List<XhyExpertReviewRoundBo> roundBoList = expertReviewRoundService.getByRecordIdsWithDetail(shId, recordIds);
                Map<Long, List<XhyExpertReviewRoundBo>> roundMap = roundBoList.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId));
                recordPage.getRecords().forEach(record -> record.setRoundInfos(roundMap.get(record.getProcessId())));
            }
        }
        setDecTitle(recordPage);
        setDeclareResult(recordPage.getRecords());
    }

    private void setDeclareResult(List<XhyProjectDeclareRecordBo> records) {
        List<Long> resultTypeIds = records.stream().map(XhyProjectDeclareRecord::getResultTypeId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> reslutNameMap = resultTypeService.getByIds(resultTypeIds);
        records.forEach(e -> e.setDeclareResult(reslutNameMap.get(e.getResultTypeId())));
    }

    /**
     * 审核单位存的是单位 id，列表展示用单位名称。
     */
    private void fillAuditCompanyShow(Integer shId, List<XhyProjectDeclareRecordBo> records) {
        List<Long> auditCompanyIds = records.stream().map(XhyProjectDeclareRecord::getAuditCompany).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(auditCompanyIds)) {
            return;
        }
        Map<Long, CompanyBo> companyMap = apiClient.getCompanyByIds(shId, auditCompanyIds).stream().collect(Collectors.toMap(CompanyBo::getId, company -> company, (left, right) -> left));
        records.forEach(record -> record.setAuditCompanyShow(companyMap.getOrDefault(record.getAuditCompany(), new CompanyBo()).getCompanyName()));
    }

    private void setFinishInfo(Integer shId, List<XhyProjectDeclareRecordBo> records) {
        if (records.isEmpty()) {
            return;
        }
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> userNameMap = projectDeclareRecordUserDao.getNameMapByRecordIds(shId, recordIds);
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getNameMapByRecordIds(shId, recordIds);
        records.forEach(e -> {
            e.setFinishCompany(companyNameMap.getOrDefault(e.getId(), ""));
            e.setFinishUsers(userNameMap.getOrDefault(e.getId(), ""));
        });
    }

    /**
     * 导出评审记录-默认导出
     */
    @Override
    public String expertCommentExportDefault(RecordSearchDto recordSearchDto, Long taskId) {
        //获取申报信息
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(recordSearchDto.getDeclarationId());
        AssertUtils.error(declaration == null, "申报信息不存在，请检查提交信息！");
        //获取导出记录
        recordSearchDto.setPage(1);
        recordSearchDto.setSize(Integer.MAX_VALUE);
        XhyPage<XhyProjectDeclareRecordBo> recordPages = getRecordPage(recordSearchDto);
        if (recordPages == null || CollUtil.isEmpty(recordPages.getRecords())) {
            throw new ValidateException("没有可导出记录");
        }
        List<Long> processIds = recordPages.getRecords().stream().map(XhyProjectDeclareRecordBo::getProcessId).collect(Collectors.toList());
        List<XhyExpertReviewRoundBo> reviewRounds = expertReviewRoundService.getRoundWithSubmissionByProcessIds(declaration.getShId(), processIds);
        List<Long> recordIds = recordPages.getRecords().stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        //完成人员信息
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getFirstNameMapByRecordIds(declaration.getShId(), recordIds);
        //获取打分类别（模块）列表
        List<XhyProjectExpertScoreCategoryBo> scoreCategories = projectExpertScoreCategoryService.list(declaration.getShId(), declaration.getId(), null, null);
        scoreCategories = scoreCategories.stream().sorted(Comparator.comparing(XhyProjectExpertScoreCategoryBo::safeSortOrder)).collect(Collectors.toList());
        //获取各专家提交的分类得分记录  Map<logId, Map<categoryId, finalScore>>
        List<XhyProjectExpertCategoryScoreRecordBo> allCategoryScoreRecords = categoryScoreRecordDao.getCategoryScoreRecordByRecordIds(declaration.getShId(), recordIds);
        Map<Long, Map<Long, BigDecimal>> logCategoryScoreMap = allCategoryScoreRecords.stream().collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecordBo::getLogId, Collectors.toMap(XhyProjectExpertCategoryScoreRecordBo::getCategoryId, r -> r.getFinalScore() != null ? r.getFinalScore() : BigDecimal.ZERO, (a, b) -> a)));
        //获取自定义表头
        List<ListColumnBo> columnConfigs = formClient.getListColumns(recordSearchDto.getShId(), 0, ListColumnTypeEnum.DECLARE.getType(), recordSearchDto.getDeclarationId());
        List<ListColumnBo> showColumns = columnConfigs.stream().filter(ListColumnBo::getShow).filter(e -> !Objects.equals(e.getProp(), "expertScore")).collect(Collectors.toList());
        //获取子表单和子表单字段的映射关系
        List<Long> subFormFieldIds = showColumns.stream().filter(e -> FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getFieldType())).map(ListColumnBo::getFieldId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, List<FormFieldBo>> subFormMap = new HashMap<>();
        List<FormFieldBo> subFormFields = new ArrayList<>();
        if (CollUtil.isNotEmpty(subFormFieldIds)) {
            subFormFields = formClient.getFieldListByIds(new BigIdsDto(subFormFieldIds));
            subFormMap = subFormFields.stream().collect(Collectors.toMap(FormFieldBo::getId, e -> formClient.getFields(declaration.getShId(), e.getRefForm(), false), (a, b) -> a)).entrySet().stream().filter(e -> CollUtil.isNotEmpty(e.getValue())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }
        //是否存在子表单字段
        boolean hasSubForm = CollUtil.isNotEmpty(subFormMap);
        //按类型分页字段映射：列表列配置使用原页字段id，实际答案存储在子页字段id中
        Map<Long, Map<Long, Long>> typePageFieldIdMap = declarationFormService.buildTypePageFieldIdMap(declaration.getShId(), recordSearchDto.getDeclarationId(), declaration.getFormId());
        //构造基本信息表头（子表单会按子字段展开为多列）
        List<List<String>> headers = new ArrayList<>();
        for (ListColumnBo showColumn : showColumns) {
            if (!hasSubForm) {
                headers.add(new ArrayList<>(Arrays.asList("基本信息", showColumn.getLabel())));
            } else {
                if (FormFieldTypeEnum.SUB_FORM.getCode().equals(showColumn.getFieldType())) {
                    List<FormFieldBo> subFields = subFormMap.get(showColumn.getFieldId());
                    if (CollUtil.isNotEmpty(subFields)) {
                        for (FormFieldBo subField : subFields) {
                            headers.add(new ArrayList<>(Arrays.asList("基本信息", showColumn.getLabel(), subField.getFieldName())));
                        }
                    } else {
                        headers.add(new ArrayList<>(Arrays.asList("基本信息", showColumn.getLabel(), showColumn.getLabel())));
                    }
                } else {
                    headers.add(new ArrayList<>(Arrays.asList("基本信息", showColumn.getLabel(), showColumn.getLabel())));
                }
            }
        }
        // 基本信息实际列数（含子表单展开），后续合并/节点列偏移必须用此值，不能用 showColumns.size()
        int basicColCount = headers.size();
        List<ProcessNodeBo> nodeBoList = processClient.getNodesByTemplateId(declaration.getShId(), declaration.getProcessTemplateId(), Arrays.asList(ProcessNodeTypeEnum.EXPERT_SIGN.getCode(), ProcessNodeTypeEnum.EXPERT_COMMENT.getCode(), ProcessNodeTypeEnum.EXPERT_AUDIT.getCode()));
        Map<Long, ProcessNodeBo> nodeMap = nodeBoList.stream().collect(Collectors.toMap(ProcessNodeBo::getId, e -> e));
        //设置轮次节点信息，移除没有节点信息的轮次
        reviewRounds.forEach(e -> {
            ProcessNodeBo nodeBo = nodeMap.getOrDefault(e.getNodeId(), new ProcessNodeBo());
            e.setNodeName(nodeBo.getName());
            e.setNodeSort(nodeBo.getSortOrder());
        });
        reviewRounds.removeIf(e -> e.getNodeSort() == null);
        List<Long> resultIds = reviewRounds.stream().filter(e -> e.getResultTypeId() != null && e.getResultTypeId() > 0).map(XhyExpertReviewRound::getResultTypeId).distinct().collect(Collectors.toList());
        List<XhyProjectDeclarationResultTypeBo> resultTypeBoList = resultTypeService.findByIds(resultIds);
        Map<Long, String> resultTypeNameMap = resultTypeBoList.stream().collect(Collectors.toMap(XhyProjectDeclarationResultType::getId, XhyProjectDeclarationResultType::getName));
        // 记录每个节点的起始列索引和列数（签审/非签审列宽不同，不能统一用固定值）
        Map<Long, Integer> nodeStartColMap = new LinkedHashMap<>();
        Map<Long, Integer> nodeColCountMap = new LinkedHashMap<>();
        for (ProcessNodeBo nodeBo : nodeBoList) {
            int nodeStartCol = headers.size();
            String nodeName = nodeBo.getName();
            if (!hasSubForm) {
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "专家")));
                if (!Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                    for (XhyProjectExpertScoreCategoryBo cat : scoreCategories) {
                        headers.add(new ArrayList<>(Arrays.asList(nodeName, cat.getName() + "分")));
                    }
                }
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评分")));
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评审结果")));
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评审意见")));
                if (!Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                    headers.add(new ArrayList<>(Arrays.asList(nodeName, "平均分")));
                }
            } else {
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "专家", "专家")));
                if (!Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                    for (XhyProjectExpertScoreCategoryBo cat : scoreCategories) {
                        headers.add(new ArrayList<>(Arrays.asList(nodeName, cat.getName() + "分", cat.getName() + "分")));
                    }
                }
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评分", "评分")));
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评审结果", "评审结果")));
                headers.add(new ArrayList<>(Arrays.asList(nodeName, "评审意见", "评审意见")));
                if (!Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                    headers.add(new ArrayList<>(Arrays.asList(nodeName, "平均分")));
                }
            }
            nodeStartColMap.put(nodeBo.getId(), nodeStartCol);
            nodeColCountMap.put(nodeBo.getId(), headers.size() - nodeStartCol);
        }
        //专家评审轮次信息
        Map<Long, List<XhyExpertReviewRoundBo>> processRoundMap = reviewRounds.stream().collect(Collectors.groupingBy(XhyExpertReviewRoundBo::getProcessId));
        //获取子表单答案 Map<子表单字段id, Map<申报记录id, Map<子表单表单字段id, List<表单答案>>>>
        Map<Long, Map<Long, Map<Long, List<FormAnswerItem>>>> subFormAnswers = new HashMap<>();
        if (hasSubForm) {
            for (FormFieldBo subField : subFormFields) {
                Long formId = subField.getRefForm();
                if (formId == null) {
                    continue;
                }
                Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getMergedSubFormFieldAnswers(subField.getShId(), formId, recordIds);
                subFormAnswers.put(subField.getId(), fieldAnswers);
            }
        }
        //存放数据行
        List<List<Object>> data = new ArrayList<>();
        // 合并起始行：无子表单为2级表头(数据从第3行/index=2起)，有子表单为3级表头(数据从第4行/index=3起)
        // 若起始行偏小，会与 EasyExcel 自动合并的表头区域重叠，导致表头错乱
        int row = hasSubForm ? 3 : 2;
        //需要合并的列索引集合：展开后的基本信息列 + 各节点的平均分列（非签审）/ 全部列（签审）
        List<Integer> columns = new ArrayList<>();
        for (int i = 0; i < basicColCount; i++) {
            columns.add(i);
        }
        for (ProcessNodeBo nodeBo : nodeBoList) {
            Integer startCol = nodeStartColMap.get(nodeBo.getId());
            Integer colCount = nodeColCountMap.get(nodeBo.getId());
            if (startCol == null || colCount == null) {
                continue;
            }
            if (Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                // 签审节点：全部列合并（数据都是轮次级，每行内容相同）
                for (int c = startCol; c < startCol + colCount; c++) {
                    columns.add(c);
                }
            } else {
                // 非签审节点：仅合并平均分列（最后一列）
                columns.add(startCol + colCount - 1);
            }
        }
        List<CellRangeAddress> regions = new ArrayList<>();
        Map<String, String> attachments = new HashMap<>();
        //组装输出数据（每条审批记录一行：每个节点对应一个专家）
        for (XhyProjectDeclareRecordBo record : recordPages.getRecords()) {
            Map<String, String> fieldValueMap = ReflectUtils.getFieldValueMap(record);
            Map<Long, List<FormAnswerItem>> formAnswerMap = record.getFieldAnswers();
            Long processId = record.getProcessId();
            List<XhyExpertReviewRoundBo> roundBos = processRoundMap.getOrDefault(processId, new ArrayList<>(0));
            // 计算该申报记录下，所有节点中最大的专家评审数量
            int maxExpertCount = roundBos.stream().map(XhyExpertReviewRoundBo::getSubmissions).filter(Objects::nonNull).mapToInt(List::size).max().orElse(1);
            maxExpertCount = maxExpertCount == 0 ? 1 : maxExpertCount;
            String directoryName = record.declarerName(companyNameMap);
            // 构建行：一条审批记录（节点+专家）一行，行数为 maxExpertCount
            for (int idx = 0; idx < maxExpertCount; idx++) {
                List<Object> columnData = new ArrayList<>();
                // 申报记录基本信息
                for (ListColumnBo listColumnBo : showColumns) {
                    if (FormFieldTypeEnum.SUB_FORM.getCode().equals(listColumnBo.getFieldType())) {
                        //获取子表单关联字段
                        List<FormFieldBo> subFields = subFormMap.get(listColumnBo.getFieldId());
                        if (CollUtil.isEmpty(subFields)) {
                            columnData.add("");
                            continue;
                        }
                        //处理子表单字段答案
                        Map<Long, List<FormAnswerItem>> subFieldAnswerMap = subFormAnswers.getOrDefault(listColumnBo.getFieldId(), new HashMap<>()).getOrDefault(record.getId(), new HashMap<>());
                        for (FormFieldBo subField : subFields) {
                            List<FormAnswerItem> answerItems = subFieldAnswerMap.get(subField.getId());
                            // 子表单日期列同样要把「至今」约定值输出为展示文案，与主表列口径一致
                            columnData.add(FormDateUtils.displayAnswer(FormAnswerUtils.getLineSeparatorAnswer(answerItems), subField.getParamType(), subField.getFormParamLimit()));
                        }
                    } else if (listColumnBo.getFieldId() < 10000) {
                        columnData.add(fieldValueMap.get(listColumnBo.getProp()));
                    } else {
                        Long answerFieldId = declarationFormService.resolveAnswerFieldId(listColumnBo.getFieldId(), record.getProjectTypeId(), typePageFieldIdMap);
                        List<FormAnswerItem> answerItems = formAnswerMap.get(answerFieldId);
                        if (CollUtil.isEmpty(answerItems) && !Objects.equals(answerFieldId, listColumnBo.getFieldId())) {
                            answerItems = formAnswerMap.get(listColumnBo.getFieldId());
                        }
                        FormFieldBo ans = new FormFieldBo();
                        ans.setParamType(listColumnBo.getFieldType());
                        ans.setAnswerItems(answerItems);
                        ans.setFieldName(listColumnBo.getLabel());
                        FormAnswerUtils.dealRowData(attachments, columnData, ans, directoryName, true);
                    }
                }
                // 各节点的专家评审信息
                Map<Long, XhyExpertReviewRoundBo> nodeSubmissionMap = roundBos.stream().collect(Collectors.toMap(XhyExpertReviewRound::getNodeId, e -> e));
                for (ProcessNodeBo nodeBo : nodeBoList) {
                    Long nodeId = nodeBo.getId();
                    XhyExpertReviewRoundBo roundBo = nodeSubmissionMap.getOrDefault(nodeId, new XhyExpertReviewRoundBo());
                    List<XhyExpertReviewSubmissionBo> submissions = roundBo.safeSubmissions();
                    // 按专家姓名排序，确保多行之间顺序稳定
                    submissions.sort(Comparator.comparing(XhyExpertReviewSubmissionBo::getOperateUserName, Comparator.nullsLast(String::compareTo)));
                    XhyExpertReviewSubmissionBo submissionBo = idx < submissions.size() ? submissions.get(idx) : null;
                    // 专家
                    columnData.add(submissionBo == null ? "" : submissionBo.getOperateFullInfo());
                    // 各模块得分
                    if (!Objects.equals(nodeBo.getType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
                        Map<Long, BigDecimal> catScoreMap = submissionBo != null ? logCategoryScoreMap.getOrDefault(submissionBo.getId(), Collections.emptyMap()) : Collections.emptyMap();
                        for (XhyProjectExpertScoreCategoryBo cat : scoreCategories) {
                            columnData.add(catScoreMap.getOrDefault(cat.getId(), BigDecimal.ZERO));
                        }
                        // 评分 / 评审结果 / 评审意见
                        columnData.add(submissionBo == null ? "" : submissionBo.finalScore());
                        columnData.add(submissionBo == null ? "" : submissionBo.getAuditResultType());
                        columnData.add(submissionBo == null ? "" : submissionBo.getRemark());
                        // 平均分 （评审轮次汇总分）
                        columnData.add(roundBo.getSummaryScore());
                    } else {
                        columnData.add(roundBo.getSummaryScore());
                        columnData.add(resultTypeNameMap.get(roundBo.getResultTypeId()));
                        columnData.add(roundBo.getCloseRemark());
                    }
                }
                data.add(columnData);
            }
            // 计算需要合并单元格的范围（同一申报记录的多行，合并基本信息列和各节点的平均分/总分列）
            if (maxExpertCount > 1) {
                for (int column : columns) {
                    regions.add(new CellRangeAddress(row, row + maxExpertCount - 1, column, column));
                }
            }
            row += maxExpertCount;
        }
        byte[] bytes = ExcelUtils.writeExcel(data, "申报列表信息", headers, null, new CustomMergeStrategy(regions));
        String result = cosClientUtils.uploadFile(bytes, recordSearchDto.getShId(), declaration.getTitle() + "-申报记录导出", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        ExportTaskBo exportTaskDto = new ExportTaskBo();
        exportTaskDto.setId(taskId);
        exportTaskDto.setResult(result);
        exportTaskDto.setTaskStatus(2);
        exportTaskClient.updateTask(exportTaskDto);
        return result;
    }


    /**
     * 自定义单元格合并规则（跳过与已有合并区域重叠的区间，避免表头错乱）
     */
    private static class CustomMergeStrategy implements SheetWriteHandler {
        private List<CellRangeAddress> regions;

        @Override
        public void afterSheetCreate(SheetWriteHandlerContext context) {
            Sheet sheet = context.getWriteSheetHolder().getSheet();
            if (CollUtil.isEmpty(regions)) {
                return;
            }
            for (CellRangeAddress region : regions) {
                if (region.getNumberOfCells() <= 1) {
                    continue;
                }
                boolean overlap = false;
                for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
                    if (region.intersects(sheet.getMergedRegion(i))) {
                        overlap = true;
                        break;
                    }
                }
                if (!overlap) {
                    sheet.addMergedRegion(region);
                }
            }
        }

        public CustomMergeStrategy(final List<CellRangeAddress> regions) {
            this.regions = regions;
        }
    }

    @Override
    public ExpertCommentDetailDto expertCommentDetailWithRound(Long recordId, Long roundId, Long userId) {
        // 1. 查申报记录 + 申报主题
        XhyProjectDeclareRecordBo recordBo = getRecordDetail(recordId);
        if (recordBo == null) {
            throw new ValidateException("申报记录不存在");
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        Integer shId = recordBo.getShId();
        // 2. 通过 round 直接获取轮次信息
        XhyExpertReviewRound round = expertReviewRoundService.getById(shId, roundId);
        if (round == null || !Objects.equals(recordId, round.getRecordId())) {
            throw new BizException("评审轮次不存在");
        }
        ExpertCommentDetailDto dto = new ExpertCommentDetailDto();
        dto.setRecord(recordBo);
        dto.setDeclaration(declarationBo);
        dto.setNodeType(round.getNodeType());
        dto.setRoundStatus(round.getStatus());
        dto.setRoundId(round.getId());
        dto.setNodeId(round.getNodeId());
        dto.setCommentEditable(declarationBo.getCommentEditable());
        // 3. 查当前用户是否已提交
        XhyExpertReviewSubmissionBo submission = submissionService.getUserSubmissionByRoundId(shId, roundId, userId);
        dto.setSubmitStatus(submission == null ? 0 : submission.getSubmitStatus());
        // 4. 获取评审表单
        Long formId = round.getFormId();
        if (submission == null) {
            // ----- 待评审：用 round.formId 获取表单结构 -----
            if (formId != null) {
                dto.setFormId(formId);
                List<FormPageBo> list = formClient.findByRecordId(recordBo.getShId(), formId, null, true);
                dto.setFormPages(list);
                fillAutoCalFieldAns(recordBo, list);
            }
        } else {
            // ----- 已评审：从 submission 获取表单 -----
            dto.setProcessLogId(submission.getId());
            dto.setFormId(round.getFormId());
            dto.setRemark(submission.getRemark());
            dto.setSubmissionId(submission.getId());
            if (round.getFormId() != null) {
                List<FormPageBo> list = formClient.findByRecordId(recordBo.getShId(), round.getFormId(), submission.getId(), true);
                dto.setFormPages(list);
            }
        }
        // 如果当前轮次处于会审节点且未提交，获取上一轮专家评审的得分
        if (Objects.equals(round.getNodeType(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
            XhyExpertReviewRoundBo lastCommentRound = expertReviewRoundService.getLastCommentRound(shId, round.getNodeId(), recordId, declarationBo.getProcessTemplateId());
            dto.setLastCommentScore(lastCommentRound == null ? BigDecimal.ZERO : lastCommentRound.getSummaryScore());
        }
        // 盲评过滤：开启盲评时从申报记录中移除 expertShow=false 的字段（过滤申报记录展示字段，不影响评审表单）
        dto.setBlindReviewEnabled(Boolean.TRUE.equals(declarationBo.getBlindReviewEnabled()));
        if (Boolean.TRUE.equals(dto.getBlindReviewEnabled()) && dto.getRecord() != null && CollUtil.isNotEmpty(dto.getRecord().getFormPages())) {
            dto.getRecord().getFormPages().forEach(page -> {
                if (CollUtil.isNotEmpty(page.getPageFieldAnswers())) {
                    page.getPageFieldAnswers().forEach(answer -> {
                        if (CollUtil.isNotEmpty(answer.getFields())) {
                            answer.setFields(answer.getFields().stream().filter(f -> !Boolean.FALSE.equals(f.getExpertShow())).collect(Collectors.toList()));
                        }
                    });
                    //移除空页，针对整页都专家不可见
                    page.getPageFieldAnswers().removeIf(fa -> CollUtil.isEmpty(fa.getFields()));
                }
            });
            //移除空页，针对整页都专家不可见
            dto.getRecord().getFormPages().removeIf(e -> CollUtil.isEmpty(e.getPageFieldAnswers()));
        }
        return dto;
    }

    private void fillAutoCalFieldAns(XhyProjectDeclareRecordBo recordBo, List<FormPageBo> list) {
        List<FormFieldBo> autoCalFields = list.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).filter(e -> Objects.equals(e.getParamType(), FormFieldTypeEnum.AUTO_CALC.getCode())).collect(Collectors.toList());
        if (autoCalFields.isEmpty()) {
            return;
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        List<FormFieldBo> filledFields = formClient.fillAutoCalFieldAns(new AutoCalFieldDto(recordBo.getShId(), recordBo.getId(), declarationBo.getFormId(), autoCalFields));
        Map<Long, List<FormAnswerItem>> map = filledFields.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems));
        autoCalFields.forEach(e -> e.setAnswerItems(map.get(e.getId())));
    }

    @Override
    public Long checkRepeatSubmit(Long declareId, Long userId, Long memberId, Long recordId) {
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareId);
        MemberBo memberBo = memberClient.getMemberInfoWithStaff(declarationBo.getShId(), userId, memberId);
        int jobId;
        if (memberBo != null) {
            memberId = memberBo.getId();
            jobId = memberBo.getBranchId() > 0 ? 0 : memberBo.getJobId();
        } else {
            jobId = 0;
        }
        if (declarationBo.getCommitLimit() == null) {
            return memberId;
        }
        Integer limit = declarationBo.commitLimitJson().stream().filter(e -> Objects.equals(jobId, e.getId())).map(JobItemSetting::getDecCommitLimit).findAny().orElse(0);
        Long count = projectDeclareRecordDao.checkUserSubmit(declarationBo.getShId(), declareId, userId, recordId, memberId);
        if (count >= limit) {
            throw new ValidateException("剩余申报次数不足！");
        }
        return memberId;
    }

    @Override
    public Long copyRecord(Long recordId) {
        XhyProjectDeclareRecord record = projectDeclareRecordDao.getById(recordId);
        AssertUtils.error(record == null, "未找到申报记录信息！");
        //校验提交次数
        checkRepeatSubmit(record.getDeclarationId(), record.getUserId(), record.getMemberId(), recordId);
        //保存申报记录（草稿态，不沿用原记录的申报编号，正式提交后再生成）
        record.setId(SequenceUtils.getLongSequence());
        record.setStatus(DeclareRecordStageStatusEnum.DRAFT.getValue());
        record.setProcessId(null);
        record.setRecordNo(null);
        record.setCreateTime(new Date());
        record.setApplyDoc("");
        record.setAuditCompany(null);
        record.setPayId(null);
        record.setPayStatus(null);
        record.setReviewOpinion("");
        record.setRejectReason("");
        record.setRejectFieldMarks("");
        projectDeclareRecordDao.save(record);
        //复制表单：只带走申报本身的答案，材料补充等流程节点页上的补录内容不复制
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(record.getDeclarationId());
        formClient.copyFormAnswerWithoutNodePages(record.getShId(), declaration.getFormId(), recordId, record.getId());
        return record.getId();
    }

    @Override
    public Long getExpertAcceptance(Long declareId, Long userId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "未找到申报主题");
        if (declaration.getExpertAcceptanceForm() == null || declaration.getExpertAcceptanceForm() == 0) {
            return 0L;
        }
        XhyProjectExpertAcceptance expertAcceptance = expertAcceptanceDao.getByDeclareIdAndUserId(declareId, userId);
        if (expertAcceptance != null) {
            return 0L;
        }
        return declaration.getExpertAcceptanceForm();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void expertAcceptanceCommit(XhyProjectExpertAcceptanceBo expertAcceptanceBo) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(expertAcceptanceBo.getDeclareId());
        AssertUtils.error(declaration == null, "未找到申报主题");
        expertAcceptanceBo.setFormId(declaration.getExpertAcceptanceForm());
        expertAcceptanceBo.setId(SequenceUtils.getLongSequence());
        expertAcceptanceDao.save(expertAcceptanceBo);
        List<FormFieldBo> fields = expertAcceptanceBo.getFields();
        PageFieldBo pageFieldBo = new PageFieldBo();
        pageFieldBo.setFields(fields);
        pageFieldBo.setFormId(expertAcceptanceBo.getFormId());
        pageFieldBo.setRecordId(expertAcceptanceBo.getId());
        pageFieldBo.setShId(declaration.getShId());
        pageFieldBo.setUserId(expertAcceptanceBo.getUserId());
        formClient.saveSimpleAnswers(pageFieldBo);
    }

    @Override
    public List<XhyProjectExpertAcceptanceBo> expertAcceptanceList(Integer shId, Long declarationId, Long groupId) {
        List<XhyProjectExpertAcceptanceBo> acceptanceBoList = expertAcceptanceDao.getByDeclareId(declarationId, groupId);
        if (acceptanceBoList.isEmpty()) {
            return acceptanceBoList;
        }
        List<Long> userIds = acceptanceBoList.stream().map(XhyProjectExpertAcceptance::getUserId).collect(Collectors.toList());
        Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
        acceptanceBoList.forEach(e -> e.setUsername(userBoMap.getOrDefault(e.getUserId(), new UserBo()).getUsername()));
        return acceptanceBoList;
    }

    @Override
    public DeclareDataVo getDeclareData(Integer shId, Long declareId) {
        DeclareDataVo dataVo = new DeclareDataVo();
        int draftCount = projectDeclareRecordDao.countDraftRecords(shId, declareId);
        List<XhyProjectDeclareRecordBo> effectiveRecords = projectDeclareRecordDao.getEffectiveRecords(shId, declareId);
        if (effectiveRecords.isEmpty()) {
            dataVo.setDraftCount(draftCount);
            dataVo.setTotal(0);
            return dataVo;
        }
        long passed = effectiveRecords.stream().filter(e -> Objects.equals(e.getStatus(), DeclareRecordStageStatusEnum.APPROVED.getValue()) || Objects.equals(e.getStatus(), DeclareRecordStageStatusEnum.REVIEW_FAILED.getValue()) || Objects.equals(e.getStatus(), DeclareRecordStageStatusEnum.STOP.getValue()) || Objects.equals(e.getStatus(), DeclareRecordStageStatusEnum.DECLINED.getValue())).count();
        List<Long> processIds = effectiveRecords.stream().map(XhyProjectDeclareRecord::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        dataVo.setProcessIds(processIds);
        DeclareDataVo filledDeclareData = processClient.fillDeclareData(dataVo);
        filledDeclareData.setTotal(effectiveRecords.size());
        filledDeclareData.setDraftCount(draftCount);
        filledDeclareData.setPassed(((int) passed));
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(declareId);
        if (declaration != null && declaration.getProcessTemplateId() != null) {
            List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, declaration.getProcessTemplateId(), null);
            if (CollUtil.isNotEmpty(nodes) && CollUtil.isNotEmpty(processIds)) {
                // 复用现有接口获取流程当前节点分布
                Map<Long, ProcessUserBo> processInfoMap = processClient.getCurOperateUserInfo(ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).processType(ProcessTypeEnum.PROJECT_APPLY.getType()).build());
                Map<Long, Integer> nodeCountMap = new HashMap<>();
                if (CollUtil.isNotEmpty(processInfoMap)) {
                    processInfoMap.values().stream().filter(v -> v.getNodeId() != null).forEach(v -> nodeCountMap.merge(v.getNodeId(), 1, Integer::sum));
                }
                List<NodeStatVo> nodeStatVos = nodes.stream().map(node -> new NodeStatVo(node.getId(), node.getName(), nodeCountMap.getOrDefault(node.getId(), 0))).collect(Collectors.toList());
                filledDeclareData.setNodes(nodeStatVos);
            }
        }
        return filledDeclareData;
    }

    @Override
    public XhyPage<DeclareDraftRecordVo> getDraftRecordPage(Integer shId, Long declareId, Integer page, Integer size) {
        int pageNum = page == null || page < 1 ? 1 : page;
        // 草稿列表还要按页打表单答案，size 封顶避免一次拉太多
        int pageSize = size == null || size < 1 ? 10 : Math.min(size, 50);
        if (shId == null || declareId == null) {
            return new XhyPage<>(pageNum, pageSize);
        }
        // 先校验申报活动属于当前协会，避免跨租户用错 formId 去拉表单
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(declareId);
        if (declaration == null || !Objects.equals(shId, declaration.getShId())) {
            return new XhyPage<>(pageNum, pageSize);
        }
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getDraftRecordPage(shId, declareId, pageNum, pageSize);
        List<XhyProjectDeclareRecordBo> records = recordPage.getList();
        if (CollUtil.isEmpty(records)) {
            XhyPage<DeclareDraftRecordVo> emptyPage = new XhyPage<>(pageNum, pageSize);
            emptyPage.setTotal(recordPage.getTotal());
            return emptyPage;
        }
        List<DeclareDraftRecordVo> vos = records.stream().map(this::toDraftRecordVo).collect(Collectors.toList());
        // 草稿不写单位/人员关联表，申报单位和申报人员从已保存的表单答案回填
        fillDraftCompanyAndUsers(shId, declaration.getFormId(), vos);
        return new XhyPage<>(recordPage, vos);
    }

    /**
     * 草稿列表回填展示字段：联系人保持表单原值，提交人单独列方便秘书处联系。
     */
    private DeclareDraftRecordVo toDraftRecordVo(XhyProjectDeclareRecordBo record) {
        DeclareDraftRecordVo vo = new DeclareDraftRecordVo();
        vo.setId(record.getId());
        vo.setProjectName(record.getProjectName());
        vo.setProjectType(record.getProjectType());
        vo.setContactName(record.getContactName());
        vo.setContactMobile(record.getContactMobile());
        vo.setSubmitUsername(record.getSubmitUsername());
        vo.setSubmitMobile(record.getSubmitMobile());
        // 草稿没有正式申报时间，列表「提交时间」用最近保存时间
        vo.setSubmitTime(record.getUpdateTime() != null ? record.getUpdateTime() : record.getCreateTime());
        return vo;
    }

    /**
     * 按当前页草稿批量取表单答案，回填申报单位、申报人员，避免循环 Feign。
     */
    private void fillDraftCompanyAndUsers(Integer shId, Long formId, List<DeclareDraftRecordVo> vos) {
        if (shId == null || formId == null || CollUtil.isEmpty(vos)) {
            return;
        }
        // 字段定义按 formId 短缓存，翻页只补当前页答案
        DraftNameFieldIds nameFields = getDraftNameFieldIds(shId, formId);
        if (nameFields.companyFieldIds.isEmpty() && nameFields.userFieldIds.isEmpty()) {
            return;
        }
        List<Long> recordIds = vos.stream().map(DeclareDraftRecordVo::getId).collect(Collectors.toList());
        Map<Long, Map<Long, List<FormAnswerItem>>> answers = formClient.getFieldAnswers(shId, formId, recordIds);
        if (CollUtil.isEmpty(answers)) {
            return;
        }
        for (DeclareDraftRecordVo vo : vos) {
            Map<Long, List<FormAnswerItem>> recordAns = answers.getOrDefault(vo.getId(), Collections.emptyMap());
            vo.setDeclareCompany(joinDraftFieldAnswers(recordAns, nameFields.companyFieldIds));
            vo.setDeclareUsers(joinDraftFieldAnswers(recordAns, nameFields.userFieldIds));
        }
    }

    /**
     * 取单位/人员题 fieldId。同一表单翻页会反复打 getFields，这里按协会+表单缓存 10 分钟。
     */
    private DraftNameFieldIds getDraftNameFieldIds(Integer shId, Long formId) {
        String cacheKey = shId + ":" + formId;
        DraftNameFieldIds cached = draftNameFieldCache.getIfPresent(cacheKey);
        if (cached != null) {
            return cached;
        }
        List<FormFieldBo> fields = formClient.getFields(shId, formId, false);
        Set<Long> companyFieldIds = Collections.emptySet();
        Set<Long> userFieldIds = Collections.emptySet();
        if (CollUtil.isNotEmpty(fields)) {
            companyFieldIds = fields.stream().filter(field -> companyName.getFieldProperty().equals(field.getFieldProperty())).map(FormFieldBo::getId).collect(Collectors.toSet());
            userFieldIds = fields.stream().filter(field -> username.getFieldProperty().equals(field.getFieldProperty())).map(FormFieldBo::getId).collect(Collectors.toSet());
        }
        DraftNameFieldIds fresh = new DraftNameFieldIds(companyFieldIds, userFieldIds);
        draftNameFieldCache.put(cacheKey, fresh);
        return fresh;
    }


    /**
     * 草稿列表单位/人员题 fieldId 缓存项。过期和容量由 Guava Cache 管理。
     */
    private static final class DraftNameFieldIds {
        private final Set<Long> companyFieldIds;
        private final Set<Long> userFieldIds;

        private DraftNameFieldIds(Set<Long> companyFieldIds, Set<Long> userFieldIds) {
            this.companyFieldIds = companyFieldIds;
            this.userFieldIds = userFieldIds;
        }
    }

    /**
     * 同一记录下多个单位/人员字段答案去重后拼接，供列表一列展示。
     */
    private String joinDraftFieldAnswers(Map<Long, List<FormAnswerItem>> recordAns, Set<Long> fieldIds) {
        if (CollUtil.isEmpty(recordAns) || CollUtil.isEmpty(fieldIds)) {
            return null;
        }
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (Long fieldId : fieldIds) {
            String ans = FormAnswerUtils.getAnswer(recordAns.get(fieldId));
            if (StrUtil.isNotBlank(ans)) {
                names.add(ans);
            }
        }
        return names.isEmpty() ? null : String.join(",", names);
    }

    @Override
    public List<FormFieldBo> getStatFields(Integer shId, Long declareId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        return formClient.getStatFields(shId, declaration.getFormId());
    }

    @Override
    public List<FieldStatVo> fieldStat(Integer shId, Long declareId, Long fieldId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        List<XhyProjectDeclareRecordBo> effectiveRecords = projectDeclareRecordDao.getEffectiveRecords(shId, declareId);
        if (effectiveRecords.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> recordIds = effectiveRecords.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        FieldStatDto statDto = new FieldStatDto();
        statDto.setRecordIds(recordIds);
        statDto.setFieldId(fieldId);
        statDto.setFormId(declaration.getFormId());
        statDto.setShId(declaration.getShId());
        return formClient.fieldStat(statDto);
    }

    @Override
    public PageResult<ProcessLogVo> declareProcessLogs(Integer shId, Long declareId, Integer page, Integer size) {
        List<XhyProjectDeclareRecordBo> effectiveRecords = projectDeclareRecordDao.getEffectiveRecords(shId, declareId);
        if (effectiveRecords.isEmpty()) {
            return null;
        }
        List<Long> processIds = effectiveRecords.stream().map(XhyProjectDeclareRecord::getProcessId).collect(Collectors.toList());
        ProcessIdsQueryDto queryDto = ProcessIdsQueryDto.builder().shId(shId).processIds(processIds).build();
        PageResult<ProcessLogVo> pageResult = processClient.declareProcessLogs(queryDto, page, size);
        Map<Long, String> declareMap = effectiveRecords.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getProcessId, XhyProjectDeclareRecord::getDeclarer));
        pageResult.getList().forEach(e -> e.setSubjectName(declareMap.get(e.getProcessId())));
        return pageResult;
    }

    /**
     * 设置评审结果
     * @param recordIds 评审记录id
     * @param typeId 评审结果类型id
     * @param nodeId 关联的节点id 为空则设置全局的评审结果
     */
    @Override
    public boolean setDeclareResult(Integer shId, List<Long> recordIds, Long typeId, Long nodeId) {
        if (CollUtil.isEmpty(recordIds) || typeId == null) {
            return false;
        }
        // 批量设置前逐条校验记录归属，避免把其他协会的记录改成当前协会的结果
        List<XhyProjectDeclareRecordBo> records = projectDeclareRecordDao.findByIds(recordIds);
        AssertUtils.error(records.size() != recordIds.size() || records.stream().anyMatch(record -> !Objects.equals(record.getShId(), shId)), "申报记录不存在或无操作权限");
        XhyProjectDeclarationResultTypeBo typeBo = resultTypeService.findById(typeId);
        AssertUtils.error(typeBo == null || !Objects.equals(typeBo.getShId(), shId), "评审结果类型不存在或无操作权限");
        return setDeclareResult(recordIds, typeId, nodeId);
    }

    @Override
    public boolean setDeclareResult(List<Long> recordIds, Long typeId, Long nodeId) {
        if (CollUtil.isEmpty(recordIds) || typeId == null) {
            return false;
        }
        Integer shId = projectDeclareRecordDao.findByIds(recordIds).stream().map(XhyProjectDeclareRecordBo::getShId).filter(Objects::nonNull).findFirst().orElse(null);
        Map<Long, XhyProjectDeclarationResultTypeBo> currentResults = loadCurrentVoteResults(recordIds, nodeId);
        boolean updated;
        if (nodeId == null) {
            updated = projectDeclareRecordDao.updateResultType(recordIds, typeId);
        } else {
            updated = declarationResultLogDao.setDeclareResult(recordIds, typeId, nodeId);
        }
        if (updated && shId != null) {
            markVoteResultsModified(shId, recordIds, currentResults, nodeId);
        }
        return updated;
    }

    private Map<Long, XhyProjectDeclarationResultTypeBo> loadCurrentVoteResults(List<Long> recordIds, Long nodeId) {
        Map<Long, XhyProjectDeclarationResultTypeBo> currentResults = new HashMap<>();
        if (nodeId != null) {
            currentResults.putAll(resultTypeService.getRelResultType(recordIds, nodeId));
        }
        resultTypeService.getRelResultType(recordIds, null).forEach(currentResults::putIfAbsent);
        return currentResults;
    }

    private void markVoteResultsModified(Integer shId, List<Long> recordIds, Map<Long, XhyProjectDeclarationResultTypeBo> currentResults, Long nodeId) {
        List<Long> voteGroupIds = null;
        List<Long> electionIds = null;
        if (nodeId != null) {
            List<XhyProjectNodeVoteBo> nodeVotes = getNodeVotes(shId, nodeId);
            voteGroupIds = nodeVotes.stream().filter(item -> Objects.equals(item.getVoteType(), 1)).map(XhyProjectNodeVote::getVoteGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            electionIds = nodeVotes.stream().filter(item -> Objects.equals(item.getVoteType(), 2)).map(XhyProjectNodeVote::getElectionId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        }
        declareVoteRecordRefDao.markResultModified(shId, recordIds, currentResults, voteGroupIds);
        if (CollUtil.isEmpty(recordIds) || (nodeId != null && CollUtil.isEmpty(electionIds))) {
            return;
        }
        XhyDeclareElectionSubjectRef update = new XhyDeclareElectionSubjectRef();
        update.setResultModified(true);
        LambdaUpdateWrapper<XhyDeclareElectionSubjectRef> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyDeclareElectionSubjectRef::getShId, shId).in(XhyDeclareElectionSubjectRef::getRecordId, recordIds).eq(XhyDeclareElectionSubjectRef::getDeleted, false);
        if (nodeId != null) {
            wrapper.in(XhyDeclareElectionSubjectRef::getElectionId, electionIds);
        }
        electionSubjectRefMapper.update(update, wrapper);
    }

    private List<XhyProjectNodeVoteBo> getNodeVotes(Integer shId, Long nodeId) {
        LambdaQueryWrapper<XhyProjectNodeVote> wrapper = nodeVoteDao.getLambdaQueryWrapper();
        wrapper.eq(XhyProjectNodeVote::getShId, shId).eq(XhyProjectNodeVote::getNodeId, nodeId).eq(XhyProjectNodeVote::getDeleted, false);
        return nodeVoteDao.selectList(wrapper);
    }

    /**
     * 根据流程id设置全局评审结果
     * @param processId 流程id
     * @param typeId 评审结果类型id
     */
    @Override
    public boolean setDeclareResultByProcessId(Integer shId, Long processId, Long typeId) {
        //获取processId对应的申报记录id
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.getByProcessId(shId, processId);
        if (recordBo == null) {
            return false;
        }
        Map<Long, XhyProjectDeclarationResultTypeBo> currentResults = new HashMap<>();
        if (recordBo.getResultTypeId() != null) {
            currentResults.put(recordBo.getId(), resultTypeService.findById(recordBo.getResultTypeId()));
        }
        recordBo.setResultTypeId(typeId);
        boolean updated = projectDeclareRecordDao.updateById(recordBo);
        if (updated) {
            markVoteResultsModified(shId, Collections.singletonList(recordBo.getId()), currentResults, null);
        }
        return updated;
    }

    @Override
    public boolean bindRecordMcId(Integer shId, Long recordId, Long mcId) {
        AssertUtils.error(shId == null || recordId == null || mcId == null, "参数不能为空！");
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null || !Objects.equals(recordBo.getShId(), shId), "申报记录不存在！");
        recordBo.setMcId(mcId);
        recordBo.setUpdateTime(new Date());
        return projectDeclareRecordDao.updateById(recordBo);
    }

    @Override
    public boolean clearRecordMcId(Integer shId, List<Long> mcIds) {
        if (shId == null || CollUtil.isEmpty(mcIds)) {
            return false;
        }
        LambdaUpdateWrapper<XhyProjectDeclareRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, shId).in(XhyProjectDeclareRecord::getMcId, mcIds).set(XhyProjectDeclareRecord::getMcId, 0L).set(XhyProjectDeclareRecord::getUpdateTime, new Date());
        return projectDeclareRecordDao.update(wrapper);
    }

    /**
     * 批量校验申报人员是否重复（手机号/身份证）并抛出异常
     * @return true不重复 false重复
     */
    @Override
    public boolean batchCheckDeclarerDistinctWithThrow(Long declareId, List<String> mobiles, List<String> idCards) {
        boolean isDistinct = true;
        //获取申报配置
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "申报信息不存在!");
        //获取所有申报记录
        RecordSearchDto searchDto = new RecordSearchDto();
        searchDto.setShId(declaration.getShId());
        searchDto.setDeclarationId(declaration.getId());
        List<Integer> excludeStatusList = Lists.newArrayList(DeclareRecordStageStatusEnum.DRAFT.getValue(), DeclareRecordStageStatusEnum.REVOKE.getValue(), DeclareRecordStageStatusEnum.DECLINED.getValue(), DeclareRecordStageStatusEnum.REJECTED.getValue());
        searchDto.setStatusExcludeList(excludeStatusList);
        List<XhyProjectDeclareRecordBo> recordList = projectDeclareRecordDao.getRecordList(searchDto);
        List<Long> recordIds = recordList.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return isDistinct;
        }
        //校验手机号 取申报表数据即可
        if (CollUtil.isNotEmpty(mobiles)) {
            List<String> existMobiles = new ArrayList<>();
            if (DeclarationSubjectEnum.PERSON.getType().equals(declaration.getDeclarationSubject())) {
                //个人类申报 取记录表申报主体联系方式
                existMobiles = recordList.stream().map(XhyProjectDeclareRecordBo::getDeclarerMobile).collect(Collectors.toList());
            } else if (DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
                //项目类申报 取申报人员关联表
                existMobiles = projectDeclareRecordUserDao.findByRecordIds(recordIds, 1).values().stream().flatMap(Collection::stream).map(XhyProjectDeclareRecordUserBo::getMobile).collect(Collectors.toList());
            }
            //校验是否重复
            String repeatMobile = mobiles.stream().filter(existMobiles::contains).findFirst().orElse(null);
            AssertUtils.error(repeatMobile != null, StrUtil.format("该手机号码【{}】已申报其他项目，请勿重复提交！", repeatMobile));
        }
        //校验身份证 需要查表单
        if (CollUtil.isNotEmpty(idCards)) {
            if (!DeclarationSubjectEnum.PERSON.getType().equals(declaration.getDeclarationSubject()) && !DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
                return isDistinct;
            }
            //获取申报人员表单页
            List<FormPageBo> pageList = formClient.getPageList(declaration.getShId(), declaration.getFormId());
            List<FormPageBo> userPages = pageList.stream().filter(e -> e.getFlag() == SubjectEnum.PROJECT_DECL_COMPANY.getSubjectType()).collect(Collectors.toList());
            if (CollUtil.isEmpty(userPages)) {
                return isDistinct;
            }
            //获取身份证字段
            List<FormFieldBo> fields = formClient.getFields(declaration.getShId(), declaration.getFormId(), false);
            List<Long> idCardFields = fields.stream().filter(e -> StaticFieldPool.ID_CARD.getFieldProperty().equals(e.getFieldProperty())).map(FormFieldBo::getId).collect(Collectors.toList());
            if (CollUtil.isEmpty(idCardFields)) {
                return isDistinct;
            }
            //获取所有身份证字段的表单答案
            Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(declaration.getShId(), declaration.getFormId(), recordIds);
            List<String> answers = fieldAnswers.entrySet().stream().flatMap(e -> e.getValue().entrySet().stream()).filter(e -> idCardFields.contains(e.getKey())).flatMap(e -> e.getValue().stream()).map(FormAnswerItem::getAnswer).collect(Collectors.toList());
            //校验是否重复
            for (String idCard : idCards) {
                AssertUtils.error(answers.contains(idCard), StrUtil.format("该身份证号码【{}】已申报其他项目，请勿重复提交！", idCard));
            }
        }
        return isDistinct;
    }

    /**
     * 校验申报人员是否重复（手机号/身份证）
     * @return true不重复 false重复
     */
    @Override
    public boolean checkDeclarerDistinct(Long declareId, String mobile, String idCard) {
        boolean isDistinct = true;
        //获取申报配置
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null, "申报信息不存在!");
        //获取所有申报记录
        RecordSearchDto searchDto = new RecordSearchDto();
        searchDto.setShId(declaration.getShId());
        searchDto.setDeclarationId(declaration.getId());
        List<XhyProjectDeclareRecordBo> recordList = projectDeclareRecordDao.getRecordList(searchDto);
        List<Long> recordIds = recordList.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(recordIds)) {
            return isDistinct;
        }
        //校验手机号 取申报表数据即可
        if (StrUtil.isNotBlank(mobile)) {
            List<String> mobiles = new ArrayList<>();
            if (DeclarationSubjectEnum.PERSON.getType().equals(declaration.getDeclarationSubject())) {
                //个人类申报 取记录表申报主体联系方式
                mobiles = recordList.stream().map(XhyProjectDeclareRecordBo::getDeclarerMobile).collect(Collectors.toList());
            } else if (DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
                //项目类申报 取申报人员关联表
                mobiles = projectDeclareRecordUserDao.findByRecordIds(recordIds, 1).values().stream().flatMap(Collection::stream).map(XhyProjectDeclareRecordUserBo::getMobile).collect(Collectors.toList());
            }
            //校验是否重复
            isDistinct = !mobiles.contains(mobile);
        }
        //校验身份证 需要查表单
        if (isDistinct && StrUtil.isNotBlank(idCard)) {
            if (!DeclarationSubjectEnum.PERSON.getType().equals(declaration.getDeclarationSubject()) && !DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
                return isDistinct;
            }
            //获取申报人员表单页
            List<FormPageBo> pageList = formClient.getPageList(declaration.getShId(), declaration.getFormId());
            List<FormPageBo> userPages = pageList.stream().filter(e -> e.getFlag() == SubjectEnum.PROJECT_DECL_COMPANY.getSubjectType()).collect(Collectors.toList());
            if (CollUtil.isEmpty(userPages)) {
                return isDistinct;
            }
            //获取身份证字段
            List<FormFieldBo> fields = formClient.getFields(declaration.getShId(), declaration.getFormId(), false);
            List<Long> idCardFields = fields.stream().filter(e -> StaticFieldPool.ID_CARD.getFieldProperty().equals(e.getFieldProperty())).map(FormFieldBo::getId).collect(Collectors.toList());
            if (CollUtil.isEmpty(idCardFields)) {
                return isDistinct;
            }
            //获取所有身份证字段的表单答案
            Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = formClient.getFieldAnswers(declaration.getShId(), declaration.getFormId(), recordIds);
            List<String> answers = fieldAnswers.entrySet().stream().flatMap(e -> e.getValue().entrySet().stream()).filter(e -> idCardFields.contains(e.getKey())).flatMap(e -> e.getValue().stream()).map(FormAnswerItem::getAnswer).collect(Collectors.toList());
            //校验是否重复
            isDistinct = !answers.contains(idCard);
        }
        return isDistinct;
    }

    /**
     * 获取流程中的申报表数据
     */
    @Override
    public List<ProcessLogBo> getUploadApplyProcess(Integer shId, Long recordId) {
        // 管理端按登录协会校验归属，避免凭 recordId 读其他协会的流程表单
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null || !Objects.equals(recordBo.getShId(), shId), "申报记录不存在或无操作权限");
        return getUploadApplyProcess(recordId);
    }

    @Override
    public List<ProcessLogBo> getUploadApplyProcess(Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null, "申报记录不存在！");
        //每个节点的表单答案取最新的一条 避免驳回重填产生多条记录
        return new ArrayList<>(processClient.getProcessLogWithFormByProcessId(recordBo.getShId(), recordBo.getProcessId(), ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode()).stream().collect(Collectors.toMap(ProcessLogBo::getNodeId, e -> e, (a, b) -> a.getCreateTime().getTime() > b.getCreateTime().getTime() ? a : b)).values());
    }

    /**
     * 获取流程中的问询节点数据
     */
    @Override
    public List<InquiryNodeDto> getInquiryProcess(Integer shId, Long recordId) {
        // 管理端按登录协会校验归属，避免凭 recordId 读其他协会的问询节点
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null || !Objects.equals(recordBo.getShId(), shId), "申报记录不存在或无操作权限");
        return getInquiryProcess(recordId);
    }

    @Override
    public List<InquiryNodeDto> getInquiryProcess(Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        AssertUtils.error(recordBo == null, "申报记录不存在！");
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        AssertUtils.error(declarationBo == null, "项目申报不存在！");
        // 1. 获取所有问询节点 构造对应关系
        List<InquiryNodeDto> inquiryNodeDtoList = new ArrayList<>();
        List<ProcessNodeBo> inquiryNodes = processClient.getNodesByTemplateId(declarationBo.getShId(), declarationBo.getProcessTemplateId(), new ArrayList<>(Arrays.asList(ProcessNodeTypeEnum.INQUIRY_ASK.getCode(), ProcessNodeTypeEnum.INQUIRY_ANSWER.getCode())));
        Long askNode = null;
        for (ProcessNodeBo node : inquiryNodes) {
            if (ProcessNodeTypeEnum.INQUIRY_ASK.getCode().equals(node.getType())) {
                askNode = node.getId();
            } else if (ProcessNodeTypeEnum.INQUIRY_ANSWER.getCode().equals(node.getType()) && askNode != null) {
                inquiryNodeDtoList.add(new InquiryNodeDto(askNode, node.getId()));
                askNode = null;
            }
        }
        //获取问询节点记录
        List<ProcessLogBo> askLogBos = processClient.getProcessLogWithFormByProcessId(recordBo.getShId(), recordBo.getProcessId(), ProcessNodeTypeEnum.INQUIRY_ASK.getCode());
        //获取回复节点记录
        List<ProcessLogBo> answerLogBos = processClient.getProcessLogWithFormByProcessId(recordBo.getShId(), recordBo.getProcessId(), ProcessNodeTypeEnum.INQUIRY_ANSWER.getCode());
        // 2. 构造节点和流程记录的映射关系
        askLogBos.addAll(answerLogBos);
        Map<Long, ProcessLogBo> nodeIdLogMap = askLogBos.stream().collect(Collectors.toMap(ProcessLogBo::getNodeId, e -> e, (a, b) -> {
            if (a.getCreateTime() != null && b.getCreateTime() != null && a.getCreateTime().before(b.getCreateTime())) {
                return b;
            }
            return a;
        }));
        // 3. 填充对应的流程记录
        for (InquiryNodeDto dto : inquiryNodeDtoList) {
            dto.setAskLogBo(nodeIdLogMap.get(dto.getAskNodeId()));
            dto.setAnswerLogBo(nodeIdLogMap.get(dto.getAnswerNodeId()));
        }
        return inquiryNodeDtoList;
    }

    /**
     * 根据流程id获取评审结果
     */
    @Override
    public List<XhyProjectDeclarationResultLogBo> getResultTypeByProcessIds(Integer shId, List<Long> processIds, Long nodeId) {
        //获取申报记录
        List<XhyProjectDeclareRecordBo> recordBos = projectDeclareRecordDao.getByProcessIds(shId, processIds);
        if (CollUtil.isEmpty(recordBos)) {
            return Collections.emptyList();
        }
        //获取审批结果
        List<Long> recordIds = recordBos.stream().map(XhyProjectDeclareRecordBo::getId).collect(Collectors.toList());
        List<XhyProjectDeclarationResultLogBo> resultLogs = declarationResultLogDao.getResultLogs(recordIds, nodeId);
        //构造额外信息
        Map<Long, Long> processIdMap = recordBos.stream().collect(Collectors.toMap(XhyProjectDeclareRecordBo::getId, XhyProjectDeclareRecordBo::getProcessId, (a, b) -> a));
        for (XhyProjectDeclarationResultLogBo resultLog : resultLogs) {
            resultLog.setProcessId(processIdMap.get(resultLog.getRecordId()));
        }
        return resultLogs;
    }

    @Override
    public List<XhyProjectDeclarationBo> getDeclareByTitle(Integer shId, String title) {
        Integer branchId = resolveListBranchId(true, null, null);
        XhyPage<XhyProjectDeclarationBo> page = projectDeclarationDao.getList(shId, title, true, true, branchId, 1, 10);
        fillBranchDisplay(shId, page);
        return page.getRecords();
    }

    /**
     * 设置关联的申报记录（把当前记录挂到一条主申报下，成为辅申报）
     */
    @Override
    public void setRefDeclareRecord(Integer shId, Long recordId, Long refId) {
        //设置关联关系
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        XhyProjectDeclareRecordBo refRecordBo = projectDeclareRecordDao.findById(refId);
        if (recordBo == null || refRecordBo == null) {
            throw new ValidateException("申报记录不存在！请检查提交数据");
        }
        // 两条记录都必须属于登录租户，避免凭 id 合并别家的申报
        if (!shId.equals(recordBo.getShId()) || !shId.equals(refRecordBo.getShId())) {
            throw new NoAuthorityException();
        }
        // 不允许关联自身
        if (recordId.equals(refId)) {
            throw new ValidateException("不能关联自身！");
        }
        // 申报合并是小众能力，主题未开启时入口隐藏，接口也必须拒绝，避免绕过页面直接调用
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(recordBo.getDeclarationId());
        if (declaration == null || !Boolean.TRUE.equals(declaration.getEnableMerge())) {
            throw new ValidateException("该申报未开启申报合并，不能合并申报记录");
        }
        // 申报合并只对项目类申报开放：团体类、人才类没有「完成单位」聚合口径，即使主题误开了开关也不允许合并
        if (!DeclarationSubjectEnum.PROJECT.getType().equals(declaration.getDeclarationSubject())) {
            throw new ValidateException("仅项目类申报支持申报合并");
        }
        // 主/辅只能在同一个申报主题内挂接，避免跨主题串数据
        if (!Objects.equals(recordBo.getDeclarationId(), refRecordBo.getDeclarationId())) {
            throw new ValidateException("只能合并同一申报主题下的申报记录");
        }
        // 被选中的主申报必须自身尚未合并，且不能已经是别人的辅申报
        if (!isNoneRefId(refRecordBo.getRefId())) {
            throw new ValidateException("所选申报记录已合并到其他申报，不能作为主申报");
        }
        if (!isNoneRefId(recordBo.getRefId())) {
            throw new ValidateException("该申报记录已合并，请先取消合并");
        }
        // 已经有辅申报的记录不能再挂在别人下面，避免出现 A→B→C 的二级挂接
        if (CommonUtil.collectionIsNotNull(projectDeclareRecordDao.getRefSubRecordList(recordBo.getShId(), recordId))) {
            throw new ValidateException("该申报记录下已有合并的申报，不能作为辅申报");
        }
        // 并发下两个请求可能同时把同一条记录合并到不同主申报，条件更新只允许 ref_id 为空时写入
        boolean updated = projectDeclareRecordDao.setRefIdIfEmpty(recordBo.getShId(), recordId, refId);
        if (!updated) {
            throw new ValidateException("该申报记录已合并，请先取消合并");
        }
    }

    /**
     * 取消关联的申报记录（辅申报解除挂接）
     */
    @Override
    public void clearRefDeclareRecord(Integer shId, Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo == null) {
            throw new ValidateException("申报记录不存在！请检查提交数据");
        }
        // 记录归属必须与登录租户一致，避免凭 recordId 改动别家申报
        if (!shId.equals(recordBo.getShId())) {
            throw new NoAuthorityException();
        }
        // 未合并的记录没有可取消的关系，直接提示，避免无意义更新
        if (isNoneRefId(recordBo.getRefId())) {
            throw new ValidateException("该申报记录未合并，无需取消合并");
        }
        // 只清 ref_id，避免整行回写覆盖并发提交的审核状态等字段
        projectDeclareRecordDao.clearRefId(shId, recordId);
    }

    /**
     * 历史数据里 ref_id 存在 NULL 与 0 两种「未合并」表示，统一按同一种语义判断
     */
    private boolean isNoneRefId(Long refId) {
        return refId == null || refId <= 0L;
    }

    @Override
    public String attachmentExport(RecordSearchDto recordSearchDto, Long taskId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.findById(recordSearchDto.getDeclarationId());
        AssertUtils.error(declaration == null, "申报信息不存在，请检查提交信息！");
        Map<Long, Integer> recordIndexMap = buildAttachmentExportRecordIndexMap(recordSearchDto);
        // 管理端导出始终走项目及状态筛选，不接受客户端开关切换为裸 ID 查询。
        recordSearchDto.setPage(1);
        recordSearchDto.setSize(Integer.MAX_VALUE);
        XhyPage<XhyProjectDeclareRecordBo> recordPages = getRecordPage(recordSearchDto);
        if (recordPages == null || CollUtil.isEmpty(recordPages.getRecords())) {
            throw new ValidateException("没有可导出记录");
        }
        List<Long> attachmentFieldIds = recordSearchDto.getAttachmentFieldIds();
        boolean exportApplyDoc = DeclareAttachmentExportUtils.containsApplyDocField(attachmentFieldIds);
        List<Long> formAttachmentFieldIds = DeclareAttachmentExportUtils.filterFormAttachmentFieldIds(attachmentFieldIds);
        Map<String, String> attachments = new LinkedHashMap<>();
        if (CollUtil.isNotEmpty(formAttachmentFieldIds)) {
            attachments.putAll(collectDeclarationFormAttachments(declaration.getShId(), declaration.getFormId(), recordPages.getRecords(), recordIndexMap, declaration.getDeclarationSubject(), formAttachmentFieldIds, recordSearchDto.getAttachmentGroupType()));
        }
        if (exportApplyDoc) {
            collectApplyDocAttachments(attachments, declaration.getShId(), recordPages.getRecords(), recordIndexMap, declaration.getDeclarationSubject(), DeclareAttachmentExportUtils.APPLY_DOC_FIELD_NAME, recordSearchDto.getAttachmentGroupType());
        }
        if (attachments.isEmpty()) {
            throw new ValidateException("没有可导出的附件");
        }
        return cosClientUtils.uploadZipCos(declaration.getShId(), declaration.getTitle(), attachments, taskId);
    }

    @Override
    public String exportMmsRecordPackage(RecordSearchDto recordSearchDto, Long taskId) {
        XhyProjectDeclarationBo declaration = getDetail(recordSearchDto.getDeclarationId());
        List<Long> selectedRecordIds = recordSearchDto.getRecordIds();
        AssertUtils.error(CollUtil.isEmpty(selectedRecordIds), "没有可导出记录");
        List<XhyProjectDeclareRecordBo> queriedRecords = projectDeclareRecordDao.findByRecordIds(recordSearchDto.getShId(), selectedRecordIds);
        Map<Long, XhyProjectDeclareRecordBo> recordMap = queriedRecords.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getId, record -> record, (a, b) -> a));
        // 按 MMS 列表返回的 ID 顺序重排，保证 Excel、附件目录和页面筛选结果顺序一致。
        List<XhyProjectDeclareRecordBo> records = selectedRecordIds.stream().map(recordMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(records), "没有可导出记录");
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Map<Long, Integer> recordIndexMap = DeclareAttachmentExportUtils.buildRecordIndexMapFromIds(recordIds);
        // MMS 的“带附件导出”固定收集当前项目全部表单附件及流程申报表，不受列表列配置裁剪。
        Map<String, String> attachments = collectDeclarationFormAttachments(recordSearchDto.getShId(), declaration.getFormId(), records, recordIndexMap, declaration.getDeclarationSubject(), null, DeclareAttachmentExportUtils.GROUP_BY_PROJECT);
        collectApplyDocAttachments(attachments, recordSearchDto.getShId(), records, recordIndexMap, declaration.getDeclarationSubject(), null, DeclareAttachmentExportUtils.GROUP_BY_PROJECT);
        byte[] excelBytes = buildRecordFormAnswerExcel(recordSearchDto, declaration, recordIds, records);
        return uploadRecordExportPackage(declaration, excelBytes, attachments, taskId);
    }

    /**
     * MMS 与单位审核共用 COS 上传和异步压缩，保持附件命名与任务清理机制一致。
     */
    private String uploadRecordExportPackage(XhyProjectDeclarationBo declaration, byte[] excelBytes, Map<String, String> attachments, Long taskId) {
        // 先把 XLSX 与附件放入任务临时目录，再由 COS 异步压缩，避免在应用内构建大 ZIP。
        String baseKey = "shy/" + DateUtils.formatDate(new Date(), "yyyy-MM") + "/" + declaration.getShId();
        String tempDir = baseKey + "/zipTemp/" + taskId + "/";
        String safeTitle = CommonUtil.disposeFileName(declaration.getTitle());
        cosClientUtils.uploadFile(excelBytes, tempDir + safeTitle + "-申报汇总.xlsx");
        for (Map.Entry<String, String> entry : attachments.entrySet()) {
            String targetKey = tempDir + StrUtil.removePrefix(entry.getKey(), "/");
            String fileUrl = entry.getValue();
            if (fileUrl.startsWith("http") && fileUrl.contains("/shy/")) {
                // COS 内部文件直接复制，避免重复下载占用 Worker 内存和网络。
                cosClientUtils.copyFile(URLUtil.decode(COSClientUtils.getKey(fileUrl)), targetKey);
                continue;
            }
            byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(fileUrl);
            if (fileBytes != null && fileBytes.length > 0) {
                cosClientUtils.uploadFile(fileBytes, targetKey);
            }
        }
        String zipKey = "shy/" + declaration.getShId() + "/zip/" + safeTitle + "导出-" + System.currentTimeMillis() + ".zip";
        return cosClientUtils.fileCompress(zipKey, tempDir, taskId);
    }

    /**
     * 按当前列表筛选与排序规则，构建申报记录在列表中的全局序号（轻量 id 查询，不含表单/流程回填）
     */
    private Map<Long, Integer> buildAttachmentExportRecordIndexMap(RecordSearchDto recordSearchDto) {
        RecordSearchDto indexSearch = new RecordSearchDto();
        BeanUtil.copyProperties(recordSearchDto, indexSearch);
        indexSearch.setRecordIds(null);
        if (!buildSearchCondition(indexSearch)) {
            return Collections.emptyMap();
        }
        List<Long> orderedRecordIds = projectDeclareRecordDao.selectRecordIdsInListOrder(indexSearch);
        return DeclareAttachmentExportUtils.buildRecordIndexMapFromIds(orderedRecordIds);
    }

    /**
     * 收集申报记录表单附件，Console/MMS 共用同一套目录与命名规则
     */
    private Map<String, String> collectDeclarationFormAttachments(Integer shId, Long formId, List<XhyProjectDeclareRecordBo> records, Map<Long, Integer> recordIndexMap, Integer declarationSubject, List<Long> attachmentFieldIds, int attachmentGroupType) {
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getFirstNameMapByRecordIds(shId, recordIds);
        List<FormPageBo> allAnswers = BatchExecutor.batch(log, recordIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> formClient.findByRecordIds(shId, formId, batch, false));
        Map<Long, List<PageFieldBo>> recordAnsMap = allAnswers.stream().flatMap(e -> e.getPageFieldAnswers().stream()).filter(e -> e.getRecordId() != null).collect(Collectors.groupingBy(PageFieldBo::getRecordId));
        return DeclareAttachmentExportUtils.collectRecordsFormAttachments(records, recordAnsMap, recordIndexMap, companyNameMap, declarationSubject, attachmentFieldIds, attachmentGroupType);
    }

    /**
     * 批量收集流程上传的申报表附件
     */
    private void collectApplyDocAttachments(Map<String, String> attachments, Integer shId, List<XhyProjectDeclareRecordBo> records, Map<Long, Integer> recordIndexMap, Integer declarationSubject, String exportFieldName, int attachmentGroupType) {
        List<Long> recordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Map<Long, String> companyNameMap = projectDeclareRecordCompanyDao.getFirstNameMapByRecordIds(shId, recordIds);
        Map<Long, XhyProjectDeclareRecordBo> declareRecordBoMap = records.stream().filter(record -> record.getProcessId() != null).collect(Collectors.toMap(XhyProjectDeclareRecord::getProcessId, e -> e, (a, b) -> a));
        if (declareRecordBoMap.isEmpty()) {
            return;
        }
        ProcessIdsQueryDto queryDto = ProcessIdsQueryDto.builder().shId(shId).processIds(new ArrayList<>(declareRecordBoMap.keySet())).build();
        List<ProcessLogBo> processLogWithForm = processClient.getProcessLogWithForm(queryDto, ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode());
        for (ProcessLogBo processLogBo : processLogWithForm) {
            XhyProjectDeclareRecordBo recordBo = declareRecordBoMap.get(processLogBo.getProcessId());
            if (recordBo == null) {
                continue;
            }
            FormFieldBo applyDocField = asyncService.getApplyDoc(processLogBo);
            int listSeq = recordIndexMap.getOrDefault(recordBo.getId(), 0);
            DeclareAttachmentExportUtils.putApplyDocAttachment(attachments, recordBo, listSeq, companyNameMap, declarationSubject, applyDocField, exportFieldName, attachmentGroupType);
        }
    }

    private boolean hasApplyDocUploadNode(XhyProjectDeclarationBo declarationBo) {
        if (declarationBo == null || declarationBo.getProcessTemplateId() == null) {
            return false;
        }
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(declarationBo.getShId(), declarationBo.getProcessTemplateId(), null);
        return CollUtil.isNotEmpty(nodes) && nodes.stream().anyMatch(node -> ProcessNodeTypeEnum.UPLOAD_DECLARE_APPLY_DOC.getCode().equals(node.getType()));
    }

    @Override
    public List<FormFieldBo> attachmentFields(Integer shId, Long declareId) {
        // 管理端按登录协会校验申报归属后再取附件字段
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareId);
        AssertUtils.error(declarationBo == null || !Objects.equals(declarationBo.getShId(), shId), "项目申报不存在或无操作权限");
        return attachmentFields(declareId);
    }

    @Override
    public List<FormFieldBo> attachmentFields(Long declareId) {
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declareId);
        List<FormFieldBo> fields = formClient.getFields(declarationBo.getShId(), declarationBo.getFormId(), false);
        List<FormFieldBo> attachmentFields = fields.stream().filter(e -> FormFieldTypeEnum.needHyperlink(e.getParamType())).collect(Collectors.toList());
        if (hasApplyDocUploadNode(declarationBo)) {
            List<FormFieldBo> result = new ArrayList<>();
            result.add(DeclareAttachmentExportUtils.buildApplyDocFieldOption());
            result.addAll(attachmentFields);
            return result;
        }
        return attachmentFields;
    }

    @Override
    public String exportRecordFormAnswer(RecordSearchDto recordSearchDto) {
        XhyProjectDeclarationBo detail = getDetail(recordSearchDto.getDeclarationId());
        List<Long> recordIds = recordSearchDto.getRecordIds();
        if (CollUtil.isEmpty(recordIds)) {
            //获取导出记录
            recordSearchDto.setPage(1);
            recordSearchDto.setSize(Integer.MAX_VALUE);
            XhyPage<XhyProjectDeclareRecordBo> recordPages = getRecordPage(recordSearchDto);
            if (recordPages == null || CollUtil.isEmpty(recordPages.getRecords())) {
                throw new ValidateException("没有可导出记录");
            }
            recordIds = recordPages.getRecords().stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
            recordSearchDto.setRecordIds(recordIds);
        }
        // 获取申报记录，用于导出申报时间和项目编号
        List<XhyProjectDeclareRecordBo> declareRecords = projectDeclareRecordDao.findByRecordIds(recordSearchDto.getShId(), recordIds);
        byte[] bytes = buildRecordFormAnswerExcel(recordSearchDto, detail, recordIds, declareRecords);
        return cosClientUtils.uploadFile(bytes, detail.getShId(), detail.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private byte[] buildRecordFormAnswerExcel(RecordSearchDto recordSearchDto, XhyProjectDeclarationBo detail, List<Long> recordIds, List<XhyProjectDeclareRecordBo> declareRecords) {
        Map<Long, List<Object>> customerData = new HashMap<>();
        Map<Long, XhyProjectDeclareRecordBo> recordMap = declareRecords.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getId, e -> e, (a, b) -> a));
        for (Long recordId : recordIds) {
            XhyProjectDeclareRecordBo record = recordMap.get(recordId);
            String declareTimeStr = record != null && record.getDeclareTime() != null ? DateUtil.format(record.getDeclareTime(), "yyyy-MM-dd HH:mm:ss") : "";
            String recordNo = record != null && record.getRecordNo() != null ? record.getRecordNo() : "";
            customerData.put(recordId, new ArrayList<>(Arrays.asList(declareTimeStr, recordNo)));
        }
        List<String> customerHeaders = new ArrayList<>(Arrays.asList("申报时间", "项目编号"));
        //获取表单导出信息
        FormExportDto requestDto = FormExportDto.builder().formId(detail.getFormId()).shId(recordSearchDto.getShId()).exportTitle(detail.getTitle()).needAttachments(false).isUpdateAttachmentSize(false).recordIds(recordIds).customerHeaders(customerHeaders).customerData(customerData).splitAnswerByCopy(true).build();
        fillTypePageExportContext(requestDto, detail, declareRecords);
        FormExportResult formExportResult = formDocClient.formExportData(requestDto);
        return FormExportUtils.writeFormExcel(formExportResult);
    }

    /**
     * 发送申报记录结果通知给申请人
     */
    @Override
    public void sendResultMessage(Integer shId, DeclareResultMessageReqVo reqVo) {
        //获取申报信息
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(reqVo.getDeclareId());
        AssertUtils.error(declaration == null, "申报信息不存在!");
        // 管理端发通知前校验申报属于登录协会，避免给其他协会的申报发通知
        AssertUtils.error(!Objects.equals(declaration.getShId(), shId), "项目申报不存在或无操作权限");
        //获取有效的申报记录信息（仅评审通过的记录）
        RecordSearchDto searchDto = new RecordSearchDto();
        searchDto.setShId(shId);
        searchDto.setDeclarationId(reqVo.getDeclareId());
        searchDto.setRecordIds(reqVo.getRecordIds());
        // recordStatus：0-未通过 1-已通过，这里仅允许已通过的记录发送结果通知
        searchDto.setRecordStatus(1L);
        List<XhyProjectDeclareRecordBo> recordList = projectDeclareRecordDao.getRecordList(searchDto);
        AssertUtils.error(CollUtil.isEmpty(recordList), "无有效的申报记录！仅评审通过的记录可发送通知");
        //获取申报记录对应的全局评审结果
        Map<Long, XhyProjectDeclarationResultLogBo> resultLogBoMap = declarationResultLogDao.getResultLogs(reqVo.getRecordIds(), null).stream().collect(Collectors.toMap(XhyProjectDeclarationResultLogBo::getRecordId, e -> e, (a, b) -> a));
        //逐条发送消息给申请人
        for (XhyProjectDeclareRecordBo recordBo : recordList) {
            //确定接收人：优先使用申报联系人手机号映射的userId，其次使用提交人userId
            Long receiver = recordBo.getUserId();
            if (StringUtils.isNotBlank(recordBo.getContactMobile())) {
                receiver = userClient.addUserIfNotPresent(recordBo.getShId(), recordBo.getContactName(), recordBo.getContactMobile());
            }
            if (receiver == null) {
                continue;
            }
            StringBuilder content = new StringBuilder(StrUtil.format("您的项目申报【{}】已通过！", recordBo.getProjectName()));
            XhyProjectDeclarationResultLogBo resultLogBo = resultLogBoMap.get(recordBo.getId());
            if (resultLogBo != null && StrUtil.isNotBlank(resultLogBo.getResultTypeName())) {
                content.append("评审结果为：").append(resultLogBo.getResultTypeName());
            }
            //使用项目申报评审通过模板发送订阅消息
            messagePushClient.pushSubscribeTemplate(shId, receiver, recordBo.getId(), SystemMessageTypeEnum.DECLARE_RESULT_NOTICE.getType(), content.toString());
        }
    }

    @Override
    public void bindingForm(Integer shId, String decTitle, Long formId) {
        XhyProjectDeclarationBo declaration = projectDeclarationDao.getByTitle(shId, decTitle);
        AssertUtils.error(declaration == null, "未找到标题为「" + decTitle + "」的申报活动");
        List<FormFieldBo> fields = formClient.getFields(shId, formId, false);
        AssertUtils.error(CollUtil.isEmpty(fields), "绑定失败，表单字段为空！");
        XhyProjectDeclaration patch = new XhyProjectDeclaration();
        patch.setId(declaration.getId());
        patch.setFormId(formId);
        projectDeclarationDao.updateProjectDeclaration(patch);
    }

    @Override
    public void bindingExpertCommonForm(Integer shId, String decTitle, String nodeName, Long formId) {
        XhyProjectDeclarationBo declaration = projectDeclarationDao.getByTitle(shId, decTitle);
        AssertUtils.error(declaration == null, "未找到标题为「" + decTitle + "」的申报活动");
        AssertUtils.error(declaration.getProcessTemplateId() == null, "当前申报活动未配置流程模板");
        List<FormFieldBo> fields = formClient.getFields(shId, formId, false);
        AssertUtils.error(CollUtil.isEmpty(fields), "绑定失败，表单字段为空！");
        List<String> expertTypes = new ArrayList<>(Arrays.asList(ProcessNodeTypeEnum.EXPERT_COMMENT.getCode(), ProcessNodeTypeEnum.EXPERT_SIGN.getCode(), ProcessNodeTypeEnum.EXPERT_AUDIT.getCode()));
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, declaration.getProcessTemplateId(), expertTypes);
        AssertUtils.error(CollUtil.isEmpty(nodes), "流程中未配置专家评审类节点");
        String targetName = nodeName.trim();
        List<ProcessNodeBo> matched = nodes.stream().filter(n -> targetName.equals(n.getName())).collect(Collectors.toList());
        AssertUtils.error(CollUtil.isEmpty(matched), "未找到名称为「" + targetName + "」的专家评审节点，请确认与流程配置中的节点名称一致");
        AssertUtils.error(matched.size() > 1, "存在多个名称为「" + targetName + "」的评审节点，请将流程节点名称改为唯一后再绑定");
        ProcessNodeBo target = matched.get(0);
        target.setFormId(formId);
        processClient.updateProcessNode(target);
    }

    @Override
    public String exportCompanyAuditDeclares(Integer shId, Long companyId, String keyword, Long declarationId, Integer reviewStatus, Integer auditedStatus, List<Long> selectedRecordIds, Long taskId) {
        List<Long> allDecList = projectDeclarationDao.getAllDecIds(shId, true, true);
        List<ProcessRecordVo> raw = processClient.getCompanyProcessRecords(shId, companyId, allDecList);
        List<ProcessRecordVo> merged = mergeCompanyProcessRecordsBySubject(raw);
        List<Long> recordIds;
        if (CollUtil.isNotEmpty(selectedRecordIds)) {
            // 勾选导出：单位可见范围 ∩ 指定 ID（不再套审核状态/关键字）
            Set<Long> visibleIds = merged.stream().map(ProcessRecordVo::getSubjectId).filter(Objects::nonNull).collect(Collectors.toSet());
            recordIds = selectedRecordIds.stream().filter(Objects::nonNull).filter(visibleIds::contains).distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(recordIds)) {
                throw new BizException("勾选记录不在可导出范围内或已失效，请刷新后重试");
            }
            keyword = null;
        } else {
            recordIds = merged.stream().filter(v -> matchCompanyAuditFilter(v, reviewStatus, auditedStatus)).map(ProcessRecordVo::getSubjectId).distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(recordIds)) {
                throw new BizException("暂无数据可导出！");
            }
        }
        XhyPage<XhyProjectDeclareRecordBo> recordPage = projectDeclareRecordDao.getRecordPage(shId, recordIds, declarationId, keyword, 1, Integer.MAX_VALUE);
        if (recordPage.getRecords().isEmpty()) {
            throw new BizException("暂无数据可导出！");
        }
        List<XhyProjectDeclareRecordBo> records = recordPage.getRecords();
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(declarationId);
        Map<Long, Integer> recordIndexMap = DeclareAttachmentExportUtils.buildRecordIndexMap(records);
        List<Long> exportRecordIds = records.stream().map(XhyProjectDeclareRecord::getId).collect(Collectors.toList());
        Integer declarationSubject = declarationBo.getDeclarationSubject();
        Map<String, String> docAttachments = collectDeclarationFormAttachments(shId, declarationBo.getFormId(), records, recordIndexMap, declarationSubject, null, DeclareAttachmentExportUtils.GROUP_BY_PROJECT);
        collectApplyDocAttachments(docAttachments, shId, records, recordIndexMap, declarationSubject, null, DeclareAttachmentExportUtils.GROUP_BY_PROJECT);
        FormExportDto formExportDto = FormExportDto.builder().formId(declarationBo.getFormId()).recordIds(exportRecordIds).needAttachments(false).exportTitle(declarationBo.getTitle()).shId(shId).build();
        fillTypePageExportContext(formExportDto, declarationBo, records);
        FormExportResult formExportResult = formDocClient.formExportData(formExportDto);
        byte[] bytes = FormExportUtils.writeFormExcel(formExportResult);
        // 与 MMS 共用打包实现，防止两条链路的附件复制和 COS 任务行为逐渐分叉。
        return uploadRecordExportPackage(declarationBo, bytes, docAttachments, taskId);
    }

    @Override
    public Map<Long, String> getDeclareByIds(Integer shId, List<Long> decIds) {
        List<XhyProjectDeclarationBo> declarationBoList = projectDeclarationDao.findByIds(decIds);
        return declarationBoList.stream().collect(Collectors.toMap(XhyProjectDeclaration::getId, XhyProjectDeclaration::getTitle));
    }

    @Override
    public Boolean getNeedTrimMin(Long recordId) {
        XhyProjectDeclareRecordBo recordBo = projectDeclareRecordDao.findById(recordId);
        if (recordBo == null) {
            return false;
        }
        XhyProjectDeclarationBo declarationBo = projectDeclarationDao.findById(recordBo.getDeclarationId());
        return declarationBo != null && declarationBo.getIsTrimMean();
    }

    @Override
    public Map<Long, Boolean> getNeedTrimMinByShId(Integer shId) {
        List<XhyProjectDeclarationBo> declarationBoList = projectDeclarationDao.getByShId(shId);
        return declarationBoList.stream().collect(Collectors.toMap(XhyProjectDeclaration::getId, XhyProjectDeclaration::getIsTrimMean));
    }

    /**
     * 填充申报按类型分页导出所需的字段映射上下文
     */
    private void fillTypePageExportContext(FormExportDto formExportDto, XhyProjectDeclarationBo declaration, List<XhyProjectDeclareRecordBo> records) {
        TypePageExportContextBo exportContext = declarationFormService.buildTypePageExportContext(declaration.getShId(), declaration.getId(), declaration.getFormId());
        if (CollUtil.isEmpty(exportContext.getTypePageFieldIdMap()) && CollUtil.isEmpty(exportContext.getTypePageExtraFields())) {
            return;
        }
        formExportDto.setTypePageFieldIdMap(exportContext.getTypePageFieldIdMap());
        formExportDto.setRecordProjectTypeMap(records.stream().filter(e -> e.getProjectTypeId() != null).collect(Collectors.toMap(XhyProjectDeclareRecord::getId, XhyProjectDeclareRecord::getProjectTypeId, (a, b) -> a)));
        // 子页独有字段需要补成额外列，并记录列的归属类型，供导出时按记录类型取值
        List<TypePageExtraFieldDto> extraFields = exportContext.getTypePageExtraFields().values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        formExportDto.setTypePageExtraFields(extraFields);
        formExportDto.setTypePageExtraFieldTypeMap(extraFields.stream().filter(e -> e.getField() != null && e.getField().getId() != null).collect(Collectors.toMap(e -> e.getField().getId(), TypePageExtraFieldDto::getTypeId, (a, b) -> a)));
    }
}
