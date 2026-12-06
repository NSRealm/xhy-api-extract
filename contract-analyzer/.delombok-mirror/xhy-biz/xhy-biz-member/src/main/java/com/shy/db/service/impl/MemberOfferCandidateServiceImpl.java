package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.dao.XhyMemberOfferCandidateMapper;
import com.shy.db.dto.BranchCountDto;
import com.shy.db.dto.OfferCandidateAddDto;
import com.shy.db.dto.OfferCandidateBatchDto;
import com.shy.db.dto.OfferCandidateImportDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyMemberOfferCandidate;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.BranchChangeoverStatusEnum;
import com.shy.db.enums.OfferCandidateSourceTypeEnum;
import com.shy.db.enums.OfferCandidateStatusEnum;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberOfferCandidateService;
import com.shy.db.service.MemberOfferService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.UserQueryService;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.OfferCandidateListVo;
import tk.mybatis.mapper.entity.Example;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberOfferCandidateServiceImpl implements MemberOfferCandidateService {

    @Autowired
    private XhyMemberOfferCandidateMapper candidateMapper;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;

    @Override
    @DesensitizationData
    public Map<String, Object> pageList(Integer shId, Integer branchId, Integer candidateStatus,
                                        String keyword, Integer page, Integer size) {
        // 分会管理员只能看本机构候选：未传按本机构，传了别的机构直接无访问权限
        branchId = branchScopeGuard.scopeBranch(branchId);
        ZPExample example = new ZPExample(XhyMemberOfferCandidate.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("branchId", branchId)
                .andEqualTo("deleted", false);
        if (candidateStatus != null) {
            criteria.andEqualTo("candidateStatus", candidateStatus);
        }
        if (StringUtils.isNotBlank(keyword)) {
            List<Long> userIds = userQueryService.searchUser(shId, 0, keyword.trim(), 200).stream()
                    .map(XhyUser::getId)
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(userIds)) {
                Map<String, Object> empty = new HashMap<>(2);
                empty.put("list", new ArrayList<>());
                empty.put("count", 0);
                return empty;
            }
            criteria.andIn("userId", userIds);
        }
        example.setOrderByClause("sort_order, id");
        PageHelper.startPage(page, size);
        List<XhyMemberOfferCandidate> list = candidateMapper.selectByExample(example);
        fillDisplay(list);
        Map<Long, Integer> memberTypeMap = buildMemberTypeMap(list);

        List<OfferCandidateListVo> voList = list.stream()
                .map(item -> toVo(item, memberTypeMap))
                .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", voList);
        result.put("count", (int) PageInfo.of(list).getTotal());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addManual(OfferCandidateAddDto dto) {
        branchScopeGuard.assertBranch(dto.getBranchId());
        assertBranch(dto.getShId(), dto.getBranchId());
        assertJob(dto.getShId(), dto.getJobId());
        XhyUser user = userQueryService.getById(dto.getUserId());
        AssertUtils.error(user == null || !Objects.equals(user.getShId(), dto.getShId()), "人员不存在");
        assertMember(dto.getShId(), dto.getUserId(), dto.getMemberId());
        assertNoPending(dto.getShId(), dto.getBranchId(), dto.getUserId(), null);
        return insertCandidate(dto.getShId(), dto.getBranchId(), dto.getUserId(), dto.getJobId(),
                dto.getMemberId(), OfferCandidateSourceTypeEnum.MANUAL.getType(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addFromApply(XhyMemberApply apply) {
        Integer shId = apply.getShId();
        Integer branchId = apply.getOfferBranch() != null ? apply.getOfferBranch() : apply.getBranchId();
        Integer jobId = apply.getOfferJob() != null ? apply.getOfferJob() : apply.getApplyJob();
        Long memberId = apply.getLinkId() != null && apply.getLinkId() > 0
                ? apply.getLinkId() : apply.getMemberId();
        Long userId = resolveApplyUserId(apply, memberId);
        AssertUtils.error(branchId == null || jobId == null || userId == null, "任职申请缺少机构或职务");

        ZPExample applyExample = new ZPExample(XhyMemberOfferCandidate.class);
        applyExample.or().andEqualTo("shId", shId).andEqualTo("applyId", apply.getId())
                .andEqualTo("deleted", 0);
        XhyMemberOfferCandidate existApply = candidateMapper.selectByExampleLimitOne(applyExample);
        TKJob job = jobService.findById(jobId);
        boolean skipElection = job != null && Boolean.TRUE.equals(job.getSkipElection());
        if (existApply != null) {
            if (skipElection && isPending(existApply)) {
                return doPromote(existApply);
            }
            return existApply.getId();
        }
        XhyMemberOfferCandidate pending = findPending(shId, branchId, userId);
        if (skipElection) {
            if (pending != null) {
                return doPromote(pending);
            }
            return memberOfferService.addOfferSimple(shId, userId, branchId, jobId, memberId);
        }
        if (pending != null) {
            return pending.getId();
        }
        return insertCandidate(shId, branchId, userId, jobId, memberId,
                OfferCandidateSourceTypeEnum.APPLY.getType(), apply.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer shId, Long id) {
        XhyMemberOfferCandidate candidate = getOwnedPending(shId, id);
        XhyMemberOfferCandidate update = new XhyMemberOfferCandidate();
        update.setId(candidate.getId());
        update.setCandidateStatus(OfferCandidateStatusEnum.CANCELLED.getStatus());
        update.setUpdateTime(new Date());
        candidateMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(OfferCandidateBatchDto dto) {
        branchScopeGuard.assertBranch(dto.getBranchId());
        List<XhyMemberOfferCandidate> list = getPendingByIds(dto.getShId(), dto.getBranchId(), dto.getIds());
        AssertUtils.error(list.size() != dto.getIds().size(), "存在非候选中记录，无法淘汰");
        Date now = new Date();
        List<XhyMemberOfferCandidate> updates = new ArrayList<>();
        for (XhyMemberOfferCandidate item : list) {
            XhyMemberOfferCandidate update = new XhyMemberOfferCandidate();
            update.setId(item.getId());
            update.setCandidateStatus(OfferCandidateStatusEnum.CANCELLED.getStatus());
            update.setUpdateTime(now);
            updates.add(update);
        }
        candidateMapper.batchUpdateSelective(updates);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long promote(Integer shId, Long id) {
        XhyMemberOfferCandidate candidate = getOwnedPending(shId, id);
        assertNotChanging(shId, candidate.getBranchId());
        return doPromote(candidate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchPromote(OfferCandidateBatchDto dto) {
        branchScopeGuard.assertBranch(dto.getBranchId());
        assertNotChanging(dto.getShId(), dto.getBranchId());
        List<XhyMemberOfferCandidate> list = getPendingByIds(dto.getShId(), dto.getBranchId(), dto.getIds());
        AssertUtils.error(list.size() != dto.getIds().size(), "存在非候选中记录，无法转正");
        for (XhyMemberOfferCandidate candidate : list) {
            doPromote(candidate);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importCandidates(Integer shId, Integer branchId, MultipartFile file) {
        branchScopeGuard.assertBranch(branchId);
        assertBranch(shId, branchId);
        List<OfferCandidateImportDto> rows;
        try {
            rows = EasyExcel.read(file.getInputStream())
                    .head(OfferCandidateImportDto.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            throw new ValidateException("Excel解析失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
        AssertUtils.error(CollUtil.isEmpty(rows), "导入数据为空");
        Map<String, Integer> jobNameMap = buildJobNameMap(shId, branchId);
        int rowIndex = 1;
        for (OfferCandidateImportDto row : rows) {
            rowIndex++;
            importOneRow(shId, branchId, row, jobNameMap, rowIndex);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> importFromCurrentOffers(Integer shId, Integer branchId) {
        branchScopeGuard.assertBranch(branchId);
        assertBranch(shId, branchId);
        List<XhyMemberOffer> offers = memberOfferService.getByBranchId(shId, branchId);
        int imported = 0;
        int skipped = 0;
        for (XhyMemberOffer offer : offers) {
            if (!Objects.equals(offer.getOfferStatus(), 1) || offer.getUserId() == null || offer.getJobId() == null) {
                continue;
            }
            if (findPending(shId, branchId, offer.getUserId()) != null) {
                skipped++;
                continue;
            }
            insertCandidate(shId, branchId, offer.getUserId(), offer.getJobId(), offer.getMemberId(),
                    OfferCandidateSourceTypeEnum.IMPORT.getType(), null);
            imported++;
        }
        AssertUtils.error(imported == 0 && skipped == 0, "当前没有可带入的在任任职");
        Map<String, Integer> result = new HashMap<>(2);
        result.put("imported", imported);
        result.put("skipped", skipped);
        return result;
    }

    @Override
    public List<Long> listPendingIds(Integer shId, Integer branchId) {
        return candidateMapper.selectByExample(pendingExample(shId, branchId)).stream()
                .map(XhyMemberOfferCandidate::getId)
                .collect(Collectors.toList());
    }

    @Override
    public List<XhyMemberOfferCandidate> listPending(Integer shId, Integer branchId) {
        ZPExample example = pendingExample(shId, branchId);
        // 与候选列表同口径：按排序号展示，投票事项顺序与候选人列表一致
        example.setOrderByClause("sort_order, id");
        return candidateMapper.selectByExample(example);
    }

    @Override
    public Map<Integer, Integer> countPendingByBranchIds(Integer shId, List<Integer> branchIds) {
        if (shId == null || CollUtil.isEmpty(branchIds)) {
            return Collections.emptyMap();
        }
        List<BranchCountDto> list = candidateMapper.countPendingByBranchIds(shId, branchIds);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }
        return list.stream()
                .filter(item -> item.getBranchId() != null)
                .collect(Collectors.toMap(BranchCountDto::getBranchId,
                        item -> item.getCount() == null ? 0 : item.getCount(), (a, b) -> a));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void promoteAllPending(Integer shId, Integer branchId) {
        List<XhyMemberOfferCandidate> pending = candidateMapper.selectByExample(pendingExample(shId, branchId));
        for (XhyMemberOfferCandidate candidate : pending) {
            doPromote(candidate);
        }
    }

    private void importOneRow(Integer shId, Integer branchId, OfferCandidateImportDto row,
                              Map<String, Integer> jobNameMap, int rowIndex) {
        if (row == null || StringUtils.isBlank(row.getMobile())) {
            throw new ValidateException("第{}行手机号不能为空", rowIndex);
        }
        String mobile = row.getMobile().trim();
        XhyUser user = userQueryService.getOneByMobileWithoutMemberInfo(shId, mobile);
        AssertUtils.error(user == null, "第{}行未找到手机号对应人员", rowIndex);
        String jobName = row.getJobName() == null ? "" : row.getJobName().trim();
        Integer jobId = jobNameMap.get(jobName);
        AssertUtils.error(jobId == null, "第{}行职务不存在：{}", rowIndex, jobName);
        if (findPending(shId, branchId, user.getId()) != null) {
            return;
        }
        insertCandidate(shId, branchId, user.getId(), jobId, null,
                OfferCandidateSourceTypeEnum.IMPORT.getType(), null);
    }

    private Long doPromote(XhyMemberOfferCandidate candidate) {
        Long offerId = memberOfferService.addOfferSimple(candidate.getShId(), candidate.getUserId(),
                candidate.getBranchId(), candidate.getJobId(), candidate.getMemberId());
        XhyMemberOfferCandidate update = new XhyMemberOfferCandidate();
        update.setId(candidate.getId());
        update.setCandidateStatus(OfferCandidateStatusEnum.PROMOTED.getStatus());
        update.setOfferId(offerId);
        update.setUpdateTime(new Date());
        candidateMapper.updateByPrimaryKeySelective(update);
        return offerId;
    }

    private Long insertCandidate(Integer shId, Integer branchId, Long userId, Integer jobId,
                                 Long memberId, int sourceType, Long applyId) {
        Date now = new Date();
        XhyMemberOfferCandidate candidate = new XhyMemberOfferCandidate();
        candidate.setId(SequenceUtils.getLongSequence());
        candidate.setShId(shId);
        candidate.setBranchId(branchId);
        candidate.setUserId(userId);
        candidate.setJobId(jobId);
        candidate.setMemberId(memberId);
        candidate.setSourceType(sourceType);
        candidate.setApplyId(applyId);
        candidate.setCandidateStatus(OfferCandidateStatusEnum.PENDING.getStatus());
        candidate.setSortOrder(nextSort(shId, branchId));
        candidate.setCreateTime(now);
        candidate.setUpdateTime(now);
        candidate.setDeleted(false);
        candidateMapper.insertSelective(candidate);
        return candidate.getId();
    }

    private int nextSort(Integer shId, Integer branchId) {
        ZPExample example = pendingExample(shId, branchId);
        return candidateMapper.selectCountByExample(example) + 1;
    }

    private ZPExample pendingExample(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberOfferCandidate.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId)
                .andEqualTo("candidateStatus", OfferCandidateStatusEnum.PENDING.getStatus())
                .andEqualTo("deleted", false);
        return example;
    }

    /**
     * 候选人的 userId：优先取**申请表单里填写的人**（`member_apply.subject_id`，提交申请时按个人字段页回填）。
     * <p>代表单位申请时，`apply.link_id` 指向的是单位会籍，其 `member.user_id` 是单位代表人——
     * 拿它当候选人会显示成"单位的代表人"，而不是表单里填的被任命人。</p>
     * <p>历史数据没有 subject_id 时才回退到会籍负责人。</p>
     */
    private Long resolveApplyUserId(XhyMemberApply apply, Long memberId) {
        if (apply.getSubjectId() != null && apply.getSubjectId() > 0) {
            return apply.getSubjectId();
        }
        if (memberId != null && memberId > 0) {
            XhyMember member = memberQueryService.getMemberById(memberId);
            if (member != null && member.getUserId() != null && member.getUserId() > 0) {
                return member.getUserId();
            }
        }
        return apply.getSubjectId();
    }

    private boolean isPending(XhyMemberOfferCandidate candidate) {
        return candidate != null && Objects.equals(candidate.getCandidateStatus(),
                OfferCandidateStatusEnum.PENDING.getStatus());
    }

    private XhyMemberOfferCandidate findPending(Integer shId, Integer branchId, Long userId) {
        ZPExample example = pendingExample(shId, branchId);
        example.and().andEqualTo("userId", userId);
        return candidateMapper.selectByExampleLimitOne(example);
    }

    private void assertNoPending(Integer shId, Integer branchId, Long userId, Long excludeId) {
        XhyMemberOfferCandidate exist = findPending(shId, branchId, userId);
        if (exist != null && !Objects.equals(exist.getId(), excludeId)) {
            throw new ValidateException("该人员在当前分支已有候选任职");
        }
    }

    private XhyMemberOfferCandidate getOwnedPending(Integer shId, Long id) {
        XhyMemberOfferCandidate candidate = candidateMapper.selectByPrimaryKey(id);
        AssertUtils.error(candidate == null || Boolean.TRUE.equals(candidate.getDeleted()), "候选记录不存在");
        AssertUtils.error(!Objects.equals(candidate.getShId(), shId), "候选记录不属于当前协会");
        // 单条操作按记录归属机构校验，分会管理员不能动别的机构候选
        branchScopeGuard.assertBranch(candidate.getBranchId());
        AssertUtils.error(!Objects.equals(candidate.getCandidateStatus(),
                OfferCandidateStatusEnum.PENDING.getStatus()), "仅候选中记录可操作");
        return candidate;
    }

    private List<XhyMemberOfferCandidate> getPendingByIds(Integer shId, Integer branchId, List<Long> ids) {
        ZPExample example = pendingExample(shId, branchId);
        example.and().andIn("id", ids);
        return candidateMapper.selectByExample(example);
    }

    private void assertBranch(Integer shId, Integer branchId) {
        if (branchId != null && branchId == 0) {
            return;
        }
        AssertUtils.error(branchId == null || branchId < 0, "请选择分支机构");
        TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
        AssertUtils.error(branch == null, "分支机构不存在");
    }

    private void assertJob(Integer shId, Integer jobId) {
        TKJob job = jobService.findById(jobId);
        AssertUtils.error(job == null || !Objects.equals(job.getShId(), shId)
                || Objects.equals(job.getDeleted(), 1), "任职职务不存在");
        AssertUtils.error(!Objects.equals(job.getType(), 2), "请选择任职职务");
    }

    /**
     * 校验关联会籍：会籍属于当前协会且未删除；个人会员会籍必须关联本人（与"修改会籍"规则一致）。
     * 会籍非必填，为空时不校验，任职不关联会籍。
     */
    private void assertMember(Integer shId, Long userId, Long memberId) {
        if (memberId == null || memberId <= 0) {
            return;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "会籍不存在");
        AssertUtils.error(!Objects.equals(member.getShId(), shId), "会籍不属于当前协会");
        if (Objects.equals(member.getMemberType(), 1)) {
            AssertUtils.error(!Objects.equals(member.getUserId(), userId),
                    "当前会籍类型为个人会员，任职关联的会籍必须为本人！");
        }
    }

    private void assertNotChanging(Integer shId, Integer branchId) {
        if (branchId != null && branchId == 0) {
            TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
            AssertUtils.error(chamber != null && Objects.equals(chamber.getChangeoverStatus(),
                    BranchChangeoverStatusEnum.CHANGING.getStatus()), "换届中不可转正，请使用一键换届");
            return;
        }
        TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
        AssertUtils.error(branch != null && Objects.equals(branch.getChangeoverStatus(),
                BranchChangeoverStatusEnum.CHANGING.getStatus()), "换届中不可转正，请使用一键换届");
    }

    private Map<String, Integer> buildJobNameMap(Integer shId, Integer branchId) {
        Integer branchType = branchId != null && branchId == 0
                ? chamberBranchService.getBranchType(branchId)
                : null;
        if (branchType == null) {
            TkChamberBranch branch = chamberBranchService.findByBranchIdAndShId(shId, branchId);
            branchType = branch == null ? null : branch.getBranchType();
        }
        List<TKJob> jobs = jobService.findByShId(shId, null, 2);
        Map<String, Integer> map = new HashMap<>();
        for (TKJob job : jobs) {
            if (job.getJobName() == null) {
                continue;
            }
            if (job.getBranchType() != null && job.getBranchType() > 0
                    && branchType != null && !Objects.equals(job.getBranchType(), branchType)) {
                continue;
            }
            map.put(job.getJobName().trim(), job.getId());
        }
        return map;
    }

    private void fillDisplay(List<XhyMemberOfferCandidate> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> userIds = list.stream().map(XhyMemberOfferCandidate::getUserId).distinct().collect(Collectors.toList());
        List<Integer> jobIds = list.stream().map(XhyMemberOfferCandidate::getJobId).distinct().collect(Collectors.toList());
        Map<Long, XhyUser> userMap = userQueryService.getByIds(userIds);
        Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
        for (XhyMemberOfferCandidate item : list) {
            XhyUser user = userMap.getOrDefault(item.getUserId(), new XhyUser());
            item.setUsername(user.getUsername());
            item.setMobile(user.getMobile());
            item.setCompanyName(user.getCompanyName());
            item.setCompanyJob(user.getCompanyJob());
            TKJob job = jobMap.get(item.getJobId());
            item.setJobName(job == null ? null : job.getJobName());
        }
    }

    private OfferCandidateListVo toVo(XhyMemberOfferCandidate item, Map<Long, Integer> memberTypeMap) {
        OfferCandidateListVo vo = new OfferCandidateListVo();
        vo.setId(item.getId());
        vo.setShId(item.getShId());
        vo.setBranchId(item.getBranchId());
        vo.setUserId(item.getUserId());
        vo.setJobId(item.getJobId());
        vo.setMemberId(item.getMemberId());
        vo.setSourceType(item.getSourceType());
        vo.setApplyId(item.getApplyId());
        vo.setCandidateStatus(item.getCandidateStatus());
        vo.setSortOrder(item.getSortOrder());
        vo.setCreateTime(item.getCreateTime());
        vo.setUsername(item.getUsername());
        vo.setMobile(item.getMobile());
        vo.setCompanyName(item.getCompanyName());
        vo.setCompanyJob(item.getCompanyJob());
        vo.setJobName(item.getJobName());
        vo.setMemberType(item.getMemberId() == null ? null : memberTypeMap.get(item.getMemberId()));
        return vo;
    }

    private Map<Long, Integer> buildMemberTypeMap(List<XhyMemberOfferCandidate> list) {
        List<Long> memberIds = list.stream()
                .map(XhyMemberOfferCandidate::getMemberId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(memberIds)) {
            return Collections.emptyMap();
        }
        return memberQueryService.getByIds(memberIds).stream()
                .collect(Collectors.toMap(XhyMember::getId, XhyMember::getMemberType, (a, b) -> a));
    }
}
