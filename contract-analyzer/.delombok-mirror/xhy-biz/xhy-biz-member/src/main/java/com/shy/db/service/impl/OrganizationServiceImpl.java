package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.alibaba.excel.EasyExcel;
import com.shy.db.dao.*;
import com.shy.db.dto.OrganizationCountDto;
import com.shy.db.dto.SessionMemberImportDto;
import com.shy.db.entity.*;
import com.shy.db.enums.BranchChangeoverStatusEnum;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.*;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class OrganizationServiceImpl implements OrganizationService, SortDragEnable {

    @Autowired
    private TkOrganizationMapper organizationMapper;
    @Autowired
    private TkOrganizationJobMapper organizationJobMapper;
    @Autowired
    private XhyOrgSessionMapper orgSessionMapper;
    @Autowired
    private XhyOrgSessionMemberMapper sessionMemberMapper;
    @Autowired
    private ZpStaticOrganizationMapper staticOrganizationMapper;
    @Autowired
    private ZpStaticOrganizationJobMapper staticOrganizationJobMapper;
    // 组织岗位读查询集中到 OrganizationJobQueryService（只依赖 mapper）：
    // 原先 MemberUserServiceImpl 直接复制本类 getOrgJobs 的查询条件，条件调整会漂移（#4049 环1）
    @Autowired
    private OrganizationJobQueryService organizationJobQueryService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    @Autowired
    private MemberOfferWriteService memberOfferWriteService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private XhyBranchProgressMapper branchProgressMapper;
    @Autowired
    private MemberOfferCandidateService memberOfferCandidateService;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;


    @Override
    public Map<String, Object> getOne(Integer shId, Integer orgId) {
        List<Integer> orgJobs = getOrgJobs(shId, orgId);

        Map<String, Object> map = new HashMap<>();
        map.put("jobs", jobService.getByIds(orgJobs).values());
        // 组织主体也必须按 id + shId 取回，避免详情读取他租户组织
        TkOrganization organization = organizationMapper.selectByPrimaryKeyWithTenant(orgId, shId);
        AssertUtils.error(organization == null, "未找到组织架构信息！");
        map.put("organization", organization);
        return map;
    }

    @Override
    public TkOrganization getById(Integer orgId) {
        ZPExample example = new ZPExample(TkOrganization.class);
        example.or().andEqualTo("id", orgId).andEqualTo("deleted", 0);
        return organizationMapper.selectOneByExample(example);
    }

    @Override
    public List<TkOrganization> getList(Integer shId, Integer branchId, Integer jobType, Boolean needCount) {
        ZPExample example = new ZPExample(TkOrganization.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("branchId", branchId)
                .andEqualTo("deleted", 0);
        if (jobType != null) {
            criteria.andEqualTo("jobType", jobType);
        }
        example.setOrderByClause("sort_order");
        List<TkOrganization> organizations = organizationMapper.selectByExample(example);

        if(needCount != null && needCount){
            List<OrganizationCountDto> dtos = organizationMapper.countOrganization(shId);
            Map<Integer, Integer> countMap = dtos.stream()
                    .collect(Collectors.toMap(OrganizationCountDto::getOrganizationId, OrganizationCountDto::getCount, (a, b) -> a));
            for (TkOrganization organization : organizations) {
                organization.setCount(countMap.getOrDefault(organization.getId(), 0));
            }
        }

        return organizations;

    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer id, Integer shId) {
        TkOrganization org = organizationMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(org == null, "组织架构不存在！");
        // 机构相关写操作按机构收口：分会管理员不能删别的机构的组织架构
        branchScopeGuard.assertBranch(org.getBranchId());

        Integer sortOrder = org.getSortOrder();
        org.setDeleted(1);
        organizationMapper.updateByPrimaryKeySelective(org);
        organizationMapper.updateDeleteSort(shId, sortOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(TkOrganization organization) {
        branchScopeGuard.assertBranch(organization.getBranchId());
        validOrgName(organization);

        Integer shId = organization.getShId();
        Integer sortOrder = organizationMapper.selectMaxOrgCode(shId, organization.getBranchId(), organization.getJobType());
        organization.setSortOrder(1 + sortOrder);

        organizationMapper.insertSelective(organization);
        if (CollUtil.isEmpty(organization.getJobIds())) {
            return;
        }

        // 获取主键id
        Integer orgId = organization.getId();

        List<TkOrganizationJob> orgJobList = new ArrayList<>();
        for (int jobId : organization.getJobIds()) {
            TkOrganizationJob orgJob = new TkOrganizationJob();
            orgJob.setShId(shId);
            orgJob.setOrgId(orgId);
            orgJob.setJobId(jobId);
            orgJob.setDeleted(0);

            orgJobList.add(orgJob);
        }

        organizationJobMapper.batchInsertSelective(orgJobList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(TkOrganization organization, Integer shId) {
        // 新增组织的租户只认登录态，避免请求体伪造 shId 写入其它协会
        organization.setShId(shId);
        add(organization);
    }

    private void validOrgName(TkOrganization organization) {
        ZPExample example = new ZPExample(TkOrganization.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", organization.getShId()).andEqualTo("branchId", organization.getBranchId())
                .andEqualTo("orgName", organization.getOrgName())
                .andEqualTo("jobType", organization.getJobType())
                .andEqualTo("deleted", 0);
        if (organization.getId() != null) {
            criteria.andNotEqualTo("id", organization.getId());
        }

        TkOrganization exist = organizationMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new ValidateException("组织架构名称已存在！");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateNew(TkOrganization organization) {
        validOrgName(organization);

        organizationMapper.updateByPrimaryKeySelective(organization);

        int shId = organization.getShId();
        int orgId = organization.getId();

        List<Integer> oldJobIdsList = getOrgJobs(shId, orgId);

        List<TkOrganizationJob> addOrgJobs = organization.getJobIds().stream().filter(e -> !oldJobIdsList.contains(e)).map(e -> {
            TkOrganizationJob orgJob = new TkOrganizationJob();
            orgJob.setShId(shId);
            orgJob.setOrgId(orgId);
            orgJob.setJobId(e);
            orgJob.setDeleted(0);
            return orgJob;
        }).collect(Collectors.toList());
        if (!addOrgJobs.isEmpty()) {
            organizationJobMapper.batchInsertSelective(addOrgJobs);
        }
        // 删除旧的数据
        List<Integer> deleteJobIds = oldJobIdsList.stream().filter(e -> !organization.getJobIds().contains(e)).collect(Collectors.toList());
        if (!deleteJobIds.isEmpty()) {
            deleteOrgJobByIds(orgId, deleteJobIds);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateNew(TkOrganization organization, Integer shId) {
        // 编辑前先按 id + shId 取回，防止改到其它协会的组织架构
        TkOrganization exist = organizationMapper.selectByPrimaryKeyWithTenant(organization.getId(), shId);
        AssertUtils.error(exist == null, "组织架构不存在！");
        // 按记录归属机构校验，分会管理员只能改本机构的组织架构
        branchScopeGuard.assertBranch(exist.getBranchId());
        organization.setShId(shId);
        updateNew(organization);
    }

    private void deleteOrgJobByIds(Integer orgId, List<Integer> orgJobIds) {
        ZPExample example = new ZPExample(TkOrganizationJob.class);
        example.or().andEqualTo("orgId", orgId)
                .andIn("jobId", orgJobIds)
                .andEqualTo("deleted", false);
        TkOrganizationJob record = new TkOrganizationJob();
        record.setDeleted(1);
        organizationJobMapper.updateByExampleSelective(record, example);
    }

    @EventListener(ChamberInitEvent.class)
    public void initOrganizationJob(ChamberInitEvent event) {
        List<XhyStaticOrganization> staticOrganizationList = staticOrganizationMapper.selectAll();
        Integer chamberType = event.getChamberBo().getChamberType();
        Integer shId = event.getChamberBo().getId();
        List<TkOrganization> organizationList = staticOrganizationList.stream().map(e -> {
            TkOrganization organization = new TkOrganization();
            BeanUtils.copyProperties(e, organization);
            organization.setShId(shId);
            organization.setId(null);
            if (event.getChamberBo().getChamberType() != ChamberTypeEnum.COMMERCE.getType()) {
                organization.setOrgName(organization.getOrgName().replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberType)));
                organization.setDesc(organization.getOrgName().replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberType)));
            }
            return organization;
        }).collect(Collectors.toList());
        organizationMapper.batchInsertSelective(organizationList);

        List<XhyStaticOrganizationJob> staticOrganizationJobs = staticOrganizationJobMapper.selectAll();
        List<TKJob> jobList = jobService.findByShId(shId, null, null);
        Map<String, Integer> jobMap = jobList.stream().collect(Collectors.toMap(TKJob::getJobName, TKJob::getId));
        List<TkOrganization> organizations = getList(shId, 0, null, false);
        Map<String, Integer> orgMap = organizations.stream().collect(Collectors.toMap(TkOrganization::getOrgName, TkOrganization::getId));
        List<TkOrganizationJob> organizationJobs = staticOrganizationJobs.stream()
                .filter(e -> jobMap.containsKey(e.getJobName()))
                .map(e -> {
            TkOrganizationJob organizationJob = new TkOrganizationJob();
            BeanUtils.copyProperties(e, organizationJob);
            organizationJob.setId(null);
            organizationJob.setShId(shId);
            organizationJob.setOrgId(orgMap.get(e.getOrgName()));
            organizationJob.setJobId(jobMap.get(e.getJobName()));
            return organizationJob;
        }).collect(Collectors.toList());
        organizationJobMapper.batchInsertSelective(organizationJobs);
    }

    @Override
    public void move(Integer id, Integer sortOrder) {
        TkOrganization organization = organizationMapper.selectByPrimaryKey(id);
        AssertUtils.error(organization == null, "未找到组织架构信息！");
        List<TkOrganization> organizations = getList(organization.getShId(), organization.getBranchId(), organization.getJobType(), false);
        arrangeSort(organizations, sortOrder, id);
        organizationMapper.batchUpdateSelective(organizations);
    }

    @Override
    public void move(Integer id, Integer sortOrder, Integer shId) {
        // 排序前先校验组织属于当前租户
        TkOrganization organization = organizationMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(organization == null, "未找到组织架构信息！");
        branchScopeGuard.assertBranch(organization.getBranchId());
        move(id, sortOrder);
    }

    @Override
    public List<XhyMember> getMemberList(Integer shId, Integer orgId) {
        List<Integer> orgJobs = getOrgJobs(shId, orgId);
        return memberQueryService.getByJobIds(shId, orgJobs);
    }

    @Override
    public List<XhyMemberOffer> getMemberOfferList(Integer shId, Integer orgId) {
        List<Integer> orgJobs = getOrgJobs(shId, orgId);
        return memberOfferQueryService.getByJobIds(shId, orgJobs);
    }

    @Override
    public List<Integer> getOrgJobs(Integer shId, Integer orgId) {
        // 实现已迁至 OrganizationJobQueryService，此处保留对外方法做转发（#4049 环1）
        return organizationJobQueryService.getOrgJobs(shId, orgId);
    }

    public Map<Integer,List<Integer>> getOrgJobsByShId(Integer shId,Integer branchId) {
        List<TkOrganization> organizations = getList(shId, branchId, 2, false);
        if (CollUtil.isEmpty(organizations)) {
            return Collections.emptyMap();
        }
        List<Integer> orgIds = organizations.stream().map(TkOrganization::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(TkOrganizationJob.class);
        example.or().andIn("orgId", orgIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return organizationJobMapper.selectByExample(example).stream()
                .collect(Collectors.groupingBy(TkOrganizationJob::getJobId, Collectors.mapping(TkOrganizationJob::getOrgId, Collectors.toList())));
    }

    @Override
    public List<XhyOrgSession> getSessions(Integer shId, Integer branchId) {
        ZPExample example = buildOrgSessionExample(shId, branchId);
        example.setOrderByClause("session_num ASC");
        List<XhyOrgSession> sessions = orgSessionMapper.selectByExample(example);
        // 每条都回填 true/false，前端把缺失 current 视为 false，不再回退到最后一届
        fillCurrentFlag(sessions, getCurrentOrgSession(shId, branchId));
        return sessions;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addSession(XhyOrgSession session) {
        // 届次属机构级写操作：分会管理员只能给本机构加届
        branchScopeGuard.assertBranch(session.getBranchId());
        // 届的开始时间和结束时间不能为空，且开始时间必须早于结束时间
        AssertUtils.error(session.getStartTime() == null, "届的开始时间不能为空");
        AssertUtils.error(session.getEndTime() == null, "届的结束时间不能为空");
        AssertUtils.error(!session.getStartTime().before(session.getEndTime()), "届的开始时间不能晚于结束时间，请检查时间设置");
        // 届号可指定且允许跳号（历史届可能不完整）；未指定时沿用“现有最大届号 + 1”，供换届弹窗新增使用
        List<XhyOrgSession> existSessions = getSessions(session.getShId(), session.getBranchId());
        session.setSessionNum(resolveSessionNum(session.getSessionNum(), existSessions));
        // 届期只能落在前后邻届之间的空档，兼容补录中间的届
        assertSessionTimeNotOverlap(session, existSessions);
        session.setId(SequenceUtils.getLongSequence());
        orgSessionMapper.insertSelective(session);
        // 首个届自动置为当前届，避免后续换届/有效期计算找不到当前届
        if (existSessions.isEmpty()) {
            updateCurrentSessionId(session.getShId(), session.getBranchId(), session.getId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addSession(XhyOrgSession session, Integer shId) {
        // 新增届数的租户只认登录态
        session.setShId(shId);
        addSession(session);
    }

    /**
     * 解析新增届的届号：入参为空时取“现有最大届号 + 1”；传入时校验为正整数且该机构内未被占用。
     */
    private int resolveSessionNum(Integer inputSessionNum, List<XhyOrgSession> existSessions) {
        int maxSessionNum = existSessions.stream()
                .map(XhyOrgSession::getSessionNum)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
        if (inputSessionNum == null) {
            return maxSessionNum + 1;
        }
        AssertUtils.error(inputSessionNum <= 0, "届数必须为大于 0 的整数");
        // 同机构内届号唯一：重号会让前后邻届时间校验与换届归档失去唯一参照
        AssertUtils.error(existSessions.stream().anyMatch(e -> Objects.equals(e.getSessionNum(), inputSessionNum)),
                "第" + inputSessionNum + "届已存在，请检查届数");
        return inputSessionNum;
    }

    /**
     * 届期不能与前后邻届重叠：开始时间不早于前一届结束，结束时间不晚于后一届开始。
     * 按届号取相邻届（而非只看最大届），这样补录中间届、跳号新增都能正确校验。
     */
    private void assertSessionTimeNotOverlap(XhyOrgSession session, List<XhyOrgSession> existSessions) {
        XhyOrgSession prevSession = existSessions.stream()
                .filter(e -> e.getSessionNum() != null && e.getSessionNum() < session.getSessionNum())
                .max(Comparator.comparing(XhyOrgSession::getSessionNum))
                .orElse(null);
        XhyOrgSession nextSession = existSessions.stream()
                .filter(e -> e.getSessionNum() != null && e.getSessionNum() > session.getSessionNum())
                .min(Comparator.comparing(XhyOrgSession::getSessionNum))
                .orElse(null);
        if (prevSession != null && prevSession.getEndTime() != null) {
            AssertUtils.error(session.getStartTime().before(prevSession.getEndTime()),
                    "新一届开始时间不能早于上一届结束时间，请检查时间设置");
        }
        if (nextSession != null && nextSession.getStartTime() != null) {
            AssertUtils.error(session.getEndTime().after(nextSession.getStartTime()),
                    "新一届结束时间不能晚于下一届开始时间，请检查时间设置");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSession(XhyOrgSession session) {
        session.setUpdateTime(new Date());
        orgSessionMapper.updateByPrimaryKeySelective(session);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSession(XhyOrgSession session, Integer shId) {
        // 编辑前先按 id + shId 取回，防止改到其它协会的届数
        XhyOrgSession exist = orgSessionMapper.selectByPrimaryKeyWithTenant(session.getId(), shId);
        AssertUtils.error(exist == null, "届数不存在！");
        branchScopeGuard.assertBranch(exist.getBranchId());
        session.setShId(shId);
        updateSession(session);
    }

    @Override
    public Map<String, Object> sessionMembers(Integer shId, Long sessionId, Integer orgId, Integer page, Integer size) {
        XhyOrgSession orgSession = orgSessionMapper.selectByPrimaryKeyWithTenant(sessionId, shId);
        AssertUtils.error(orgSession == null, "届数不存在！");
        PageHelper.startPage(page, size);
        List<XhyOrgSessionMember> list = getSessionMembers(shId, sessionId, orgId, orgSession.getBranchId());
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", (int) PageInfo.of(list).getTotal());
        map.put("list", list);
        return map;
    }

    private List<XhyOrgSessionMember> getSessionMembers(Integer shId, Long sessionId, Integer orgId, Integer branchId) {
        ZPExample example = new ZPExample(XhyOrgSessionMember.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("sessionId", sessionId)
                .andEqualTo("branchId", branchId)
                .andEqualTo("deleted", false);
        if (orgId != null) {
            criteria.andEqualTo("orgId", orgId);
        }
        example.setOrderByClause("sort_order DESC");
        return sessionMemberMapper.selectByExample(example);
    }

    @Override
    public List<XhyOrgSessionMember> getCurrentSessionMembers(Integer shId, Integer branchId, Integer orgId) {
        XhyOrgSession currentSession = getCurrentOrgSession(shId, branchId);
        if (currentSession == null) {
            return Collections.emptyList();
        }
        return getSessionMembers(shId, currentSession.getId(), orgId, currentSession.getBranchId());
    }

    @Override
    public Map<String, Object> branchList(Integer shId, Integer branchType, String keyword, Integer page, Integer size,
                                          Boolean onlyWithCurrentSessionMembers) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        boolean includeHeadquarters = shouldIncludeHeadquarters(chamber, branchType, keyword);
        int pageNo = page == null || page < 1 ? 1 : page;
        List<TkChamberBranch> paged = queryBranchPage(shId, branchType, keyword, pageNo, size, includeHeadquarters);
        long branchTotal = new PageInfo<>(paged).getTotal();
        List<TkChamberBranch> chamberBranches = new ArrayList<>(paged);
        if (includeHeadquarters && pageNo == 1) {
            chamberBranches.add(0, buildHeadquartersBranch(chamber));
        }
        List<Integer> branchIds = chamberBranches.stream().map(TkChamberBranch::getId).collect(Collectors.toList());
        Map<Integer, XhyOrgSession> sessionMap = getCurrentSessionsByBranches(shId, chamberBranches);
        Map<Integer, Integer> candidateCountMap = memberOfferCandidateService.countPendingByBranchIds(shId, branchIds);
        chamberBranches.forEach(e -> {
            e.setSession(sessionMap.get(e.getId()));
            e.setCandidateCount(candidateCountMap.getOrDefault(e.getId(), 0));
        });
        if (Boolean.TRUE.equals(onlyWithCurrentSessionMembers)) {
            Set<Integer> branchIdsWithMembers = getBranchIdsWithCurrentSessionMembers(shId, sessionMap);
            if (includeHeadquarters && !branchIdsWithMembers.contains(0)) {
                includeHeadquarters = false;
            }
            chamberBranches = chamberBranches.stream()
                    .filter(e -> branchIdsWithMembers.contains(e.getId()))
                    .collect(Collectors.toList());
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", (int) branchTotal + (includeHeadquarters ? 1 : 0));
        map.put("list", chamberBranches);
        return map;
    }

    /**
     * 总会不是分支表记录。类型未筛选、且关键字为空或命中总会名称时，列表第一页最前面补一行。
     */
    private boolean shouldIncludeHeadquarters(TkChamber chamber, Integer branchType, String keyword) {
        if (branchType != null || chamber == null) {
            return false;
        }
        String text = keyword == null ? "" : keyword.trim();
        if (text.isEmpty()) {
            return true;
        }
        return headquartersName(chamber).contains(text) || "总会".contains(text);
    }

    private String headquartersName(TkChamber chamber) {
        if (chamber.getShortName() != null && !chamber.getShortName().trim().isEmpty()) {
            return chamber.getShortName().trim();
        }
        if (chamber.getName() != null && !chamber.getName().trim().isEmpty()) {
            return chamber.getName().trim();
        }
        return "总会";
    }

    private TkChamberBranch buildHeadquartersBranch(TkChamber chamber) {
        TkChamberBranch row = new TkChamberBranch();
        row.setId(0);
        row.setShId(chamber.getId());
        row.setBranchName(headquartersName(chamber));
        row.setUpline(1);
        row.setChangeoverStatus(chamber.getChangeoverStatus() == null
                ? BranchChangeoverStatusEnum.NORMAL.getStatus() : chamber.getChangeoverStatus());
        row.setCurrentSessionId(chamber.getCurrentSessionId());
        return row;
    }

    /**
     * 总会占第一页的一个名额，后面的页从真实分支里继续取，避免第一页多出一行后页码对不齐。
     */
    private List<TkChamberBranch> queryBranchPage(Integer shId, Integer branchType, String keyword,
                                                   int pageNo, Integer size, boolean includeHeadquarters) {
        if (!includeHeadquarters || size == null || size <= 0) {
            PageHelper.startPage(pageNo, size);
            return chamberBranchService.getChamberBranches(shId, branchType, keyword);
        }
        int branchOffset = pageNo <= 1 ? 0 : (pageNo - 1) * size - 1;
        int branchLimit = pageNo <= 1 ? size - 1 : size;
        if (branchLimit <= 0) {
            PageHelper.startPage(1, 1);
            List<TkChamberBranch> counted = chamberBranchService.getChamberBranches(shId, branchType, keyword);
            PageInfo<TkChamberBranch> pageInfo = new PageInfo<>(counted);
            Page<TkChamberBranch> empty = new Page<>(pageNo, size);
            empty.setTotal(pageInfo.getTotal());
            return empty;
        }
        PageHelper.offsetPage(branchOffset, branchLimit);
        return chamberBranchService.getChamberBranches(shId, branchType, keyword);
    }

    private Set<Integer> getBranchIdsWithCurrentSessionMembers(Integer shId, Map<Integer, XhyOrgSession> sessionMap) {
        List<Long> sessionIds = sessionMap.values().stream()
                .filter(Objects::nonNull)
                .map(XhyOrgSession::getId)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(sessionIds)) {
            return Collections.emptySet();
        }
        ZPExample example = new ZPExample(XhyOrgSessionMember.class);
        example.or().andEqualTo("shId", shId)
                .andIn("sessionId", sessionIds)
                .andEqualTo("deleted", false)
                .andIsNotNull("offerId");
        return sessionMemberMapper.selectByExample(example).stream()
                .map(XhyOrgSessionMember::getBranchId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeSession(Integer shId, Long sessionId) {
        // 发起换届是总会动作，分会管理员走分支的「准备换届 / 一键换届」
        branchScopeGuard.assertHeadquarters();
        XhyOrgSession session = orgSessionMapper.selectByPrimaryKeyWithTenant(sessionId, shId);
        AssertUtils.error(session == null || Boolean.TRUE.equals(session.getDeleted()), "届次不存在");
        if (session.getBranchId() != null && session.getBranchId() > 0) {
            throw new ValidateException("分支机构请到分支主页使用准备换届与一键换届");
        }
        AssertUtils.error(isHeadquartersChanging(shId), "换届中请到任职管理使用一键换届");
        assertChangeoverNotBackward(shId, session.getBranchId(), session);
        // 归档目标＝切换前的当前届（被结束的那一届）；存量租户尚未设置当前届时沿用“目标届号-1”兜底
        XhyOrgSession closedSession = getCurrentOrgSession(shId, session.getBranchId());
        if (closedSession == null) {
            closedSession = getSessionByNum(session.getShId(), session.getBranchId(), session.getSessionNum() - 1);
        }
        // 上一届也不存在时，仍按原口径归档到目标届自身
        if (closedSession == null) {
            closedSession = session;
        }
        Integer branchId = closedSession.getBranchId();
        List<XhyOrgSessionMember> existSessionMembers = getSessionMembers(shId, closedSession.getId(), null, branchId);

        List<Long> existOfferIds = existSessionMembers.stream().map(XhyOrgSessionMember::getOfferId).collect(Collectors.toList());
        Map<Integer, List<Integer>> jobOrgMap = getOrgJobsByShId(shId, branchId);

        List<XhyMemberOffer> currentMembers = memberOfferQueryService.getByBranchId(shId, branchId);
        currentMembers.removeIf(e -> existOfferIds.contains(e.getId()));

        List<Long> userIds = currentMembers.stream().map(XhyMemberOffer::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userQueryService.getByIds(userIds);

        XhyOrgSession finalClosedSession = closedSession;
        List<XhyOrgSessionMember> sessionMemberList = currentMembers.stream().flatMap(e -> {
            List<Integer> orgIds = jobOrgMap.getOrDefault(e.getJobId(), Collections.singletonList(0));
            return orgIds.stream().map(o -> {
                XhyOrgSessionMember sessionMember = new XhyOrgSessionMember();
                sessionMember.setId(SequenceUtils.getLongSequence());
                sessionMember.setOfferId(e.getId());
                sessionMember.setShId(shId);
                sessionMember.setBranchId(branchId);
                sessionMember.setUserId(e.getUserId());
                sessionMember.setSortOrder(e.getSortOrder());
                sessionMember.setStartTime(e.getJoinTime() == null || e.getJoinTime().before(finalClosedSession.getStartTime())
                        ? finalClosedSession.getStartTime() : e.getJoinTime());
                sessionMember.setEndTime(finalClosedSession.getEndTime());
                sessionMember.setShId(shId);
                sessionMember.setSessionId(finalClosedSession.getId());
                sessionMember.setOrgId(o);
                XhyUser user = userMap.getOrDefault(e.getUserId(), new XhyUser());
                sessionMember.setUsername(user.getUsername());
                sessionMember.setMobile(user.getMobile());
                sessionMember.setCompanyName(user.getCompanyName());
                sessionMember.setCompanyJob(user.getCompanyJob());
                sessionMember.setJobName(e.getJobName());
                return sessionMember;
            });
        }).collect(Collectors.toList());

        if (!sessionMemberList.isEmpty()) {
            sessionMemberMapper.batchInsertSelectiveWithoutGeneratedKeys(sessionMemberList);
        }
        memberOfferWriteService.deleteByBranchId(shId, session.getBranchId());
        // 换届完成后，将总会（理事会）当前届切换到目标届
        updateCurrentSessionId(session.getShId(), session.getBranchId(), session.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setCurrentSession(Integer shId, Long sessionId) {
        XhyOrgSession session = sessionId == null ? null : orgSessionMapper.selectByPrimaryKeyWithTenant(sessionId, shId);
        // 已删除的届次统一按不存在处理，避免把当前届指针指向无效数据
        AssertUtils.error(session == null || Boolean.TRUE.equals(session.getDeleted()), "届次不存在");
        Integer branchId = session.getBranchId() == null ? 0 : session.getBranchId();
        // 设置当前届同样按机构收口
        branchScopeGuard.assertBranch(branchId);
        if (branchId > 0) {
            TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
            AssertUtils.error(branch == null, "分支机构不存在");
            // 换届中当前届就是一键换届的归档起点，此时改指针会让归档归属错乱，要求先取消换届
            AssertUtils.error(Objects.equals(branch.getChangeoverStatus(),
                    BranchChangeoverStatusEnum.CHANGING.getStatus()), "换届中不可设置当前届，请先取消换届");
        } else {
            AssertUtils.error(isHeadquartersChanging(shId), "换届中不可设置当前届，请先取消换届");
        }
        // 只切换当前届指针，不搬动在任任职与历届名单；后续换届时在任名单会自然归档到该届
        updateCurrentSessionId(shId, branchId, sessionId);
    }

    @Override
    public Map<String, Object> branchProgress(Integer shId, Integer branchId, Integer page, Integer size) {
        ZPExample example = new ZPExample(XhyBranchProgress.class);
        example.or()
                .andEqualTo("shId", shId).andEqualTo("branchId", branchId)
                .andEqualTo("deleted", false);
        example.setOrderByClause("occur_time desc, create_time desc");
        PageHelper.startPage(page, size);
        List<XhyBranchProgress> list = branchProgressMapper.selectByExample(example);

        Map<String, Object> map = new HashMap<>(2);
        map.put("total", (int) PageInfo.of(list).getTotal());
        map.put("list", list);
        return map;
    }

    @Override
    public void addBranchProgress(XhyBranchProgress branchProgress) {
        branchScopeGuard.assertBranch(branchProgress.getBranchId());
        branchProgress.setId(SequenceUtils.getLongSequence());
        branchProgressMapper.insertSelective(branchProgress);
    }

    @Override
    public void addBranchProgress(XhyBranchProgress branchProgress, Integer shId) {
        // 新增历程的租户只认登录态
        branchProgress.setShId(shId);
        addBranchProgress(branchProgress);
    }

    @Override
    public void updateBranchProgress(XhyBranchProgress branchProgress) {
        branchProgressMapper.updateByPrimaryKeySelective(branchProgress);
    }

    @Override
    public void updateBranchProgress(XhyBranchProgress branchProgress, Integer shId) {
        // 编辑前先按 id + shId 校验历程归属
        XhyBranchProgress exist = branchProgressMapper.selectByPrimaryKeyWithTenant(branchProgress.getId(), shId);
        AssertUtils.error(exist == null, "历程不存在！");
        branchScopeGuard.assertBranch(exist.getBranchId());
        branchProgress.setShId(shId);
        updateBranchProgress(branchProgress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBranchProgress(Long progressId) {
        branchProgressMapper.logicDeleteById(progressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBranchProgress(Long progressId, Integer shId) {
        // 删除前先按 id + shId 校验历程归属
        XhyBranchProgress exist = branchProgressMapper.selectByPrimaryKeyWithTenant(progressId, shId);
        AssertUtils.error(exist == null, "历程不存在！");
        branchScopeGuard.assertBranch(exist.getBranchId());
        deleteBranchProgress(progressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importSessionMembers(Integer shId, Long sessionId, MultipartFile file) {
        XhyOrgSession session = orgSessionMapper.selectByPrimaryKeyWithTenant(sessionId, shId);
        AssertUtils.error(session == null, "届数不存在");
        Integer branchId = session.getBranchId();
        AssertUtils.error(branchId == null, "届数未关联分支机构");
        branchScopeGuard.assertBranch(branchId);

        List<SessionMemberImportDto> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(SessionMemberImportDto.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            throw new ValidateException("Excel解析失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }

        if (CollUtil.isEmpty(rows)) {
            throw new ValidateException("导入数据为空");
        }

        Map<String, Integer> jobNameToOrgId = buildJobNameToOrgIdMap(shId, branchId);

        List<XhyOrgSessionMember> members = new ArrayList<>();
        int sortOrder = 0;
        for (SessionMemberImportDto dto : rows) {
            if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
                continue;
            }
            XhyOrgSessionMember member = new XhyOrgSessionMember();
            member.setId(SequenceUtils.getLongSequence());
            member.setShId(shId);
            member.setSessionId(sessionId);
            member.setBranchId(branchId);
            member.setUsername(dto.getUsername().trim());
            member.setMobile(dto.getMobile() != null ? dto.getMobile().trim() : null);
            member.setCompanyName(dto.getCompanyName() != null ? dto.getCompanyName().trim() : null);
            member.setCompanyJob(dto.getCompanyJob() != null ? dto.getCompanyJob().trim() : null);
            member.setJobName(dto.getJobName() != null ? dto.getJobName().trim() : null);
            member.setStartTime(dto.getStartTime());
            member.setEndTime(dto.getEndTime());
            member.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : sortOrder);
            if (member.getJobName() != null && jobNameToOrgId.containsKey(member.getJobName())) {
                member.setOrgId(jobNameToOrgId.get(member.getJobName()));
            }
            members.add(member);
            sortOrder++;
        }

        if (members.isEmpty()) {
            throw new ValidateException("无有效数据可导入，请检查姓名不能为空");
        }

        sessionMemberMapper.batchInsertSelectiveWithoutGeneratedKeys(members);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void prepareChangeover(Integer shId, Integer branchId) {
        branchScopeGuard.assertBranch(branchId);
        AssertUtils.error(getCurrentOrgSession(shId, branchId) == null, "请先设置当前届次");
        if (isHeadquarters(branchId)) {
            AssertUtils.error(isHeadquartersChanging(shId), "已处于换届中");
            updateHeadquartersChangeoverStatus(shId, BranchChangeoverStatusEnum.CHANGING.getStatus());
            return;
        }
        TkChamberBranch branch = requireBranch(shId, branchId);
        AssertUtils.error(Objects.equals(branch.getChangeoverStatus(),
                BranchChangeoverStatusEnum.CHANGING.getStatus()), "已处于换届中");
        chamberBranchService.updateChangeoverStatus(shId, branchId, BranchChangeoverStatusEnum.CHANGING.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelChangeover(Integer shId, Integer branchId) {
        branchScopeGuard.assertBranch(branchId);
        if (isHeadquarters(branchId)) {
            AssertUtils.error(!isHeadquartersChanging(shId), "当前不是换届中");
            updateHeadquartersChangeoverStatus(shId, BranchChangeoverStatusEnum.NORMAL.getStatus());
            return;
        }
        TkChamberBranch branch = requireBranch(shId, branchId);
        AssertUtils.error(!Objects.equals(branch.getChangeoverStatus(),
                BranchChangeoverStatusEnum.CHANGING.getStatus()), "当前不是换届中");
        chamberBranchService.updateChangeoverStatus(shId, branchId, BranchChangeoverStatusEnum.NORMAL.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeChangeover(Integer shId, Integer branchId, Long nextSessionId) {
        branchScopeGuard.assertBranch(branchId);
        if (isHeadquarters(branchId)) {
            AssertUtils.error(!isHeadquartersChanging(shId), "请先准备换届");
        } else {
            TkChamberBranch branch = requireBranch(shId, branchId);
            AssertUtils.error(!Objects.equals(branch.getChangeoverStatus(),
                    BranchChangeoverStatusEnum.CHANGING.getStatus()), "请先准备换届");
        }
        AssertUtils.error(nextSessionId == null, "请选择换届进入的届次");

        XhyOrgSession nextSession = orgSessionMapper.selectByPrimaryKeyWithTenant(nextSessionId, shId);
        AssertUtils.error(nextSession == null || Boolean.TRUE.equals(nextSession.getDeleted()), "届次不存在");
        AssertUtils.error(!Objects.equals(nextSession.getBranchId(), branchId), "届次与分支机构不匹配");
        assertChangeoverNotBackward(shId, branchId, nextSession);

        // 归档目标＝切换前的当前届（被结束的那一届），跳号换届时不会误写到其它届
        XhyOrgSession closedSession = getCurrentOrgSession(shId, branchId);
        if (closedSession == null) {
            // 准备换届时已要求设置当前届，此处兜底旧口径，避免历史数据缺当前届导致换届无法完成
            closedSession = getSessionByNum(shId, branchId, nextSession.getSessionNum() - 1);
        }
        if (closedSession == null) {
            closedSession = nextSession;
        }
        archiveBranchOffers(shId, branchId, closedSession);
        memberOfferWriteService.deleteByBranchId(shId, branchId);
        memberOfferCandidateService.promoteAllPending(shId, branchId);
        if (isHeadquarters(branchId)) {
            updateHeadquartersChangeoverStatus(shId, BranchChangeoverStatusEnum.NORMAL.getStatus());
            updateCurrentSessionId(shId, 0, nextSession.getId());
            return;
        }
        chamberBranchService.updateChangeoverStatus(shId, branchId, BranchChangeoverStatusEnum.NORMAL.getStatus());
        // 换届完成后，将分支当前届切换到新一届
        chamberBranchService.updateCurrentSessionId(shId, branchId, nextSession.getId());
    }

    @Override
    public TkChamberBranch getBranch(Integer shId, Integer branchId) {
        if (isHeadquarters(branchId)) {
            TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
            AssertUtils.error(chamber == null, "协会不存在");
            TkChamberBranch headquarters = buildHeadquartersBranch(chamber);
            headquarters.setSession(getCurrentOrgSession(shId, 0));
            return headquarters;
        }
        return requireBranch(shId, branchId);
    }

    private boolean isHeadquarters(Integer branchId) {
        return branchId != null && branchId == 0;
    }

    private boolean isHeadquartersChanging(Integer shId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        return chamber != null && Objects.equals(chamber.getChangeoverStatus(),
                BranchChangeoverStatusEnum.CHANGING.getStatus());
    }

    private void updateHeadquartersChangeoverStatus(Integer shId, int changeoverStatus) {
        TkChamber update = new TkChamber();
        update.setId(shId);
        update.setChangeoverStatus(changeoverStatus);
        update.setUpdateTime(new Date());
        chamberMapper.updateByPrimaryKeySelective(update);
    }

    private TkChamberBranch requireBranch(Integer shId, Integer branchId) {
        AssertUtils.error(branchId == null || branchId <= 0, "仅支持分支机构换届");
        TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
        AssertUtils.error(branch == null, "分支机构不存在");
        return branch;
    }

    private void archiveBranchOffers(Integer shId, Integer branchId, XhyOrgSession session) {
        List<XhyOrgSessionMember> existSessionMembers = getSessionMembers(shId, session.getId(), null, branchId);
        List<Long> existOfferIds = existSessionMembers.stream()
                .map(XhyOrgSessionMember::getOfferId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Integer, List<Integer>> jobOrgMap = getOrgJobsByShId(shId, branchId);
        List<XhyMemberOffer> currentMembers = memberOfferQueryService.getByBranchId(shId, branchId);
        currentMembers.removeIf(e -> existOfferIds.contains(e.getId()));
        if (currentMembers.isEmpty()) {
            return;
        }
        Map<Long, XhyUser> userMap = userQueryService.getByIds(
                currentMembers.stream().map(XhyMemberOffer::getUserId).collect(Collectors.toList()));
        List<XhyOrgSessionMember> sessionMemberList = currentMembers.stream().flatMap(e -> {
            List<Integer> orgIds = jobOrgMap.getOrDefault(e.getJobId(), Collections.singletonList(0));
            return orgIds.stream().map(o -> toSessionMember(shId, branchId, session, e, o, userMap));
        }).collect(Collectors.toList());
        sessionMemberMapper.batchInsertSelectiveWithoutGeneratedKeys(sessionMemberList);
    }

    private XhyOrgSessionMember toSessionMember(Integer shId, Integer branchId, XhyOrgSession session,
                                                XhyMemberOffer offer, Integer orgId, Map<Long, XhyUser> userMap) {
        XhyOrgSessionMember sessionMember = new XhyOrgSessionMember();
        sessionMember.setId(SequenceUtils.getLongSequence());
        sessionMember.setOfferId(offer.getId());
        sessionMember.setShId(shId);
        sessionMember.setBranchId(branchId);
        sessionMember.setUserId(offer.getUserId());
        sessionMember.setSortOrder(offer.getSortOrder());
        sessionMember.setStartTime(offer.getJoinTime() == null || offer.getJoinTime().before(session.getStartTime())
                ? session.getStartTime() : offer.getJoinTime());
        sessionMember.setEndTime(session.getEndTime());
        sessionMember.setSessionId(session.getId());
        sessionMember.setOrgId(orgId);
        XhyUser user = userMap.getOrDefault(offer.getUserId(), new XhyUser());
        sessionMember.setUsername(user.getUsername());
        sessionMember.setMobile(user.getMobile());
        sessionMember.setCompanyName(user.getCompanyName());
        sessionMember.setCompanyJob(user.getCompanyJob());
        sessionMember.setJobName(offer.getJobName());
        return sessionMember;
    }

    private Map<String, Integer> buildJobNameToOrgIdMap(Integer shId, Integer branchId) {
        Map<String, Integer> map = new HashMap<>();
        List<TkOrganization> orgs = getList(shId, branchId, 2, false);
        if (CollUtil.isEmpty(orgs)) {
            return map;
        }
        List<Integer> orgIds = orgs.stream().map(TkOrganization::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(TkOrganizationJob.class);
        example.or().andIn("orgId", orgIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<TkOrganizationJob> orgJobs = organizationJobMapper.selectByExample(example);
        List<Integer> jobIds = orgJobs.stream().map(TkOrganizationJob::getJobId).distinct().collect(Collectors.toList());
        if (jobIds.isEmpty()) {
            return map;
        }
        Map<Integer, String> jobIdToName = jobService.findByIds(jobIds).stream()
                .collect(Collectors.toMap(TKJob::getId, j -> j.getJobName() != null ? j.getJobName() : "", (a, b) -> a));
        for (TkOrganizationJob oj : orgJobs) {
            String jobName = jobIdToName.get(oj.getJobId());
            if (jobName != null && !jobName.isEmpty() && !map.containsKey(jobName)) {
                map.put(jobName, oj.getOrgId());
            }
        }
        return map;
    }

    private XhyOrgSession getSessionByNum(Integer shId, Integer branchId, int sessionNum) {
        ZPExample example = new ZPExample(XhyOrgSession.class);
        example.or().andEqualTo("shId", shId).andEqualTo("sessionNum", sessionNum)
                .andEqualTo("branchId", branchId)
                .andEqualTo("deleted", false);
        return orgSessionMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyOrgSession getCurrentOrgSession(Integer shId, Integer branchId) {
        if (branchId == null) {
            branchId = 0;
        }
        Long currentSessionId = getCurrentSessionId(shId, branchId);
        if (currentSessionId == null) {
            return null;
        }
        return getSessionById(currentSessionId);
    }

    @Override
    public XhyOrgSession getActiveOrgSession(Integer shId, Integer branchId) {
        XhyOrgSession session = getCurrentOrgSession(shId, branchId);
        if (session == null || session.getStartTime() == null || session.getEndTime() == null) {
            return null;
        }
        Date now = new Date();
        if (now.before(session.getStartTime()) || now.after(session.getEndTime())) {
            return null;
        }
        return session;
    }

    /**
     * 读取主体（分支/总会）显式记录的当前届 id；未设置时返回 null，不再按时间范围推算。
     */
    private Long getCurrentSessionId(Integer shId, Integer branchId) {
        if (branchId != null && branchId > 0) {
            TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
            return branch == null ? null : branch.getCurrentSessionId();
        }
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        return chamber == null ? null : chamber.getCurrentSessionId();
    }

    private XhyOrgSession getSessionById(Long sessionId) {
        XhyOrgSession session = orgSessionMapper.selectByPrimaryKey(sessionId);
        return session != null && !Boolean.TRUE.equals(session.getDeleted()) ? session : null;
    }

    /**
     * 批量读取分支当前届：直接使用分支列表上已带出的 currentSessionId，避免逐条查库。
     */
    private Map<Integer, XhyOrgSession> getCurrentSessionsByBranches(Integer shId, List<TkChamberBranch> branches) {
        List<Long> sessionIds = branches.stream()
                .map(TkChamberBranch::getCurrentSessionId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(sessionIds)) {
            return new HashMap<>();
        }
        ZPExample example = buildOrgSessionByIdsExample(shId, sessionIds);
        Map<Long, XhyOrgSession> sessionById = orgSessionMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(XhyOrgSession::getId, s -> s, (a, b) -> a));
        Map<Integer, XhyOrgSession> result = new HashMap<>();
        for (TkChamberBranch branch : branches) {
            XhyOrgSession session = branch.getCurrentSessionId() == null ? null : sessionById.get(branch.getCurrentSessionId());
            if (session != null) {
                result.put(branch.getId(), session);
            }
        }
        return result;
    }

    /**
     * 写入主体（分支/总会）当前届 id。分支走 zp_chamber_branch，总会（branchId 为 0 或 null）走 zp_chamber。
     */
    private void updateCurrentSessionId(Integer shId, Integer branchId, Long sessionId) {
        if (branchId != null && branchId > 0) {
            chamberBranchService.updateCurrentSessionId(shId, branchId, sessionId);
            return;
        }
        TkChamber update = new TkChamber();
        update.setId(shId);
        update.setCurrentSessionId(sessionId);
        update.setUpdateTime(new Date());
        chamberMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 不允许换到当前届之前的届次；尚未设置当前届时不拦截，便于首次写入 current_session_id。
     */
    private void assertChangeoverNotBackward(Integer shId, Integer branchId, XhyOrgSession targetSession) {
        XhyOrgSession current = getCurrentOrgSession(shId, branchId);
        if (current == null || current.getSessionNum() == null) {
            return;
        }
        AssertUtils.error(targetSession.getSessionNum() == null
                || targetSession.getSessionNum() < current.getSessionNum(), "不支持往前换届");
    }

    private void fillCurrentFlag(List<XhyOrgSession> sessions, XhyOrgSession current) {
        Long currentId = current == null ? null : current.getId();
        for (XhyOrgSession session : sessions) {
            session.setCurrent(Objects.equals(session.getId(), currentId));
        }
    }

    private ZPExample buildOrgSessionExample(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyOrgSession.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("branchId", branchId)
                .andEqualTo("deleted", false);
        return example;
    }

    private ZPExample buildOrgSessionByIdsExample(Integer shId, List<Long> sessionIds) {
        ZPExample example = new ZPExample(XhyOrgSession.class);
        example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", false)
                .andIn("id", sessionIds);
        return example;
    }

}
