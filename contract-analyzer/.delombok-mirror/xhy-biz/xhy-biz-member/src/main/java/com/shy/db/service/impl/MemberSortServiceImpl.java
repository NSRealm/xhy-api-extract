package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CallerStackUtil;
import com.shy.db.bo.UserBranchJobSortRange;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberUserMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberBranchQueryService;
import com.shy.db.service.MemberJobQueryService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MemberSortService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class MemberSortServiceImpl implements MemberSortService {

    /** 与 RoleLevelEnum.MEMBER 的 roleCode 一致 */
    private static final int ROLE_CODE_MEMBER = 3;

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private XhyMemberUserMapper memberUserMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberJobQueryService memberJobQueryService;
    @Autowired
    private MemberBranchQueryService memberBranchQueryService;

    @Override
    public void setMemberSort(XhyMember member, List<Integer> jobIds, Integer oldJob) {
        fillMemberJobFields(member, jobIds);

        if (oldJob == null || !oldJob.equals(member.getJobId())) {
            member.setSortOrder(calcSortOrder(member));
        }
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
    }

    @Override
    public void fillMemberJobFields(XhyMember member, List<Integer> jobIds) {
        if (jobIds.isEmpty()) {
            throw new ValidateException("未设置会员等级！");
        }
        Map<Integer, String> branchMap = memberBranchQueryService.getBranchMap(member.getShId(), false);
        List<TKJob> jobList = memberJobQueryService.findByIds(jobIds);
        setMemberJob(member, jobList, branchMap);
    }

    /**
     * 会员创建提交后回写排序号：只更新 sort_order / update_time（不改职务字段），可重复执行。
     */
    @Override
    public void initMemberSortOrderAfterCreate(XhyMember member) {
        if (member == null || member.getId() == null || member.getJobId() == null) {
            return;
        }
        XhyMember update = new XhyMember();
        update.setId(member.getId());
        update.setSortOrder(calcSortOrder(member));
        update.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(update);
    }

    /**
     * 按首个职务的职级计算排序号：职务在"会员"角色之下 → 追加到该职务当前最大排序号之后；否则用默认排序值。
     * 职务查不到时退化为默认值（原实现此处会抛下标越界）。
     */
    private Integer calcSortOrder(XhyMember member) {
        TKJob job = member.getJobId() == null ? null : memberJobQueryService.findById(member.getJobId());
        if (job == null || job.getRoleCode() == null || job.getRoleCode() >= ROLE_CODE_MEMBER) {
            return Constants.MEMBER_DEFAULT_SORT_VAL;
        }
        Integer jobMaxSortOrder = memberMapper.getJobMaxSortOrder(member.getShId(), member.getBranchId(), member.getJobId());
        return jobMaxSortOrder + 1;
    }

    @Override
    public void setMemberJob(XhyMember member, List<TKJob> jobList, Map<Integer, String> branchMap) {
        assertJobMemberTypeMatch(member, jobList);
        if (!jobList.isEmpty()) {
            List<Integer> branchIds = jobList.stream().map(TKJob::getBranchId).distinct().collect(Collectors.toList());
            AssertUtils.error(branchIds.size() != 1, "职务信息有误！");
            Integer branchId = branchIds.get(0);

            member.setJobId(jobList.get(0).getId());
            member.setJob2(jobList.size() > 1 ? jobList.get(1).getId() : 0);
            member.setJob3(jobList.size() > 2 ? jobList.get(2).getId() : 0);
            String pref = branchId == 0 ? "" : branchMap.get(branchId);
            String jobName = jobList.stream().map(e -> pref + e.getJobName()).collect(Collectors.joining(","));
            member.setJobName(jobName);
        }
    }

    /**
     * 校验本次新选/变更的会员等级是否匹配会员类型。
     * 存量已选但类型不一致的等级不拦截（只校验变化项），否则这类会员连其它字段都改不了。
     */
    private void assertJobMemberTypeMatch(XhyMember member, List<TKJob> jobList) {
        if (CollUtil.isEmpty(jobList) || member == null || member.getMemberType() == null) {
            return;
        }
        Set<Integer> oldJobIds = new HashSet<>();
        XhyMember old = null;
        if (member.getId() != null) {
            old = memberMapper.selectByPrimaryKey(member.getId());
            if (old != null) {
                if (old.getJobId() != null && old.getJobId() > 0) {
                    oldJobIds.add(old.getJobId());
                }
                if (old.getJob2() != null && old.getJob2() > 0) {
                    oldJobIds.add(old.getJob2());
                }
                if (old.getJob3() != null && old.getJob3() > 0) {
                    oldJobIds.add(old.getJob3());
                }
            }
        }
        // 会员类型被改动时，原等级可能已经不再适用，需要重新校验全部等级
        boolean memberTypeChanged = old != null && !Objects.equals(old.getMemberType(), member.getMemberType());
        for (TKJob job : jobList) {
            // 存量未变等级直接放行，避免历史数据不一致时阻断其它字段编辑
            if (!memberTypeChanged && job.getId() != null && oldJobIds.contains(job.getId())) {
                continue;
            }
            Integer levelMemberType = job.getMemberType();
            if (levelMemberType == null || levelMemberType == 3) {
                continue;
            }
            boolean matched = levelMemberType.equals(member.getMemberType());
            AssertUtils.error(!matched, "会员等级与会员类型不匹配，请重新选择");
        }
    }

    @Override
    public void sortByName(Integer shId, Integer jobId, Integer branchId) {
        TKJob job = memberJobQueryService.findById(jobId);
        if (job.getRoleCode().equals(ROLE_CODE_MEMBER)) {
            throw new ValidateException("该职务不支持排序！");
        }

        List<XhyMember> members = memberQueryService.getByJobIds(shId, Collections.singletonList(jobId));
        if (members.isEmpty()) {
            return;
        }
        int forwardCount = getForwardCountByJobId(shId, jobId, branchId, false);

        List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
        Map<Long, String> usernameMap = memberUserMapper.getDelegateUserByMemberIds(memberIds, null, 1, null, null, null).stream()
                .collect(Collectors.toMap(XhyUser::getMemberId, XhyUser::getUsername, (a, b) -> a));

        List<XhyMember> sortUsers = members.stream()
                .sorted((a, b) -> compareByUsername(a, b, usernameMap))
                .collect(Collectors.toList());
        for (int i = 0; i < sortUsers.size(); i++) {
            sortUsers.get(i).setSortOrder(forwardCount + i + 1);
        }
        memberMapper.batchUpdateSelective(sortUsers);
    }

    @Override
    public void reSort(Integer shId, Integer jobId, Integer branchId) {
        List<XhyMember> members = memberQueryService.getByJobIds(shId, Collections.singletonList(jobId));
        if (members.isEmpty()) {
            return;
        }
        TKJob job = memberJobQueryService.findById(jobId);
        if (job.getRoleCode().equals(ROLE_CODE_MEMBER)) {
            members.forEach(e -> e.setSortOrder(Constants.MEMBER_DEFAULT_SORT_VAL));
            memberMapper.batchUpdateSelective(members);
            return;
        }

        int upJobCount = getForwardCountByJobId(shId, jobId, branchId, false);
        AtomicInteger sort = new AtomicInteger(upJobCount);
        List<XhyMember> updates = members.stream().map(e -> {
            XhyMember member = new XhyMember();
            member.setId(e.getId());
            member.setSortOrder(sort.incrementAndGet());
            return member;
        }).collect(Collectors.toList());
        memberMapper.batchUpdateSelective(updates);
    }

    @Override
    public void updateSort(Integer shId, Long memberId, Integer sortOrder) {
        XhyMember member = memberQueryService.getByIdAndShId(memberId, shId);
        if (member == null) {
            throw new ValidateException("会员不存在！");
        }
        if (member.getSortOrder().equals(Constants.MEMBER_DEFAULT_SORT_VAL)) {
            throw new ValidateException("该会员的排序号无法修改！");
        }
        UserBranchJobSortRange sortRange = memberMapper.getSortRangeByShIdAndJobId(member.getShId(), member.getBranchId(), member.getJobId());
        if (sortOrder > sortRange.getMax() || sortOrder < sortRange.getMin()) {
            throw new ValidateException("修改的排序号不能超过当前职务的区间！");
        }

        memberMapper.updateSortByDelete(member.getShId(), member.getBranchId(), member.getSortOrder());
        memberMapper.updateSortByAdd(member.getShId(), member.getBranchId(), sortOrder, 1);

        member.setSortOrder(sortOrder);
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);
    }

    @Override
    public void updateSortByAdd(Integer shId, int sort, Integer branchId, int count) {
        memberMapper.updateSortByAdd(shId, branchId, sort, count);
    }

    @Override
    public void dealMemberSort(List<XhyMember> addMembers, Integer shId, Integer branchId, int jobType) {
        List<Integer> jobIds = addMembers.stream().map(XhyMember::getJobId).filter(Objects::nonNull)
                .distinct().sorted().collect(Collectors.toList());
        if (jobIds.isEmpty()) {
            return;
        }

        Map<Integer, TKJob> jobMap = memberJobQueryService.getByIds(jobIds);
        Map<Integer, List<XhyMember>> mjMap = addMembers.stream().filter(e -> e.getJobId() != null)
                .collect(Collectors.groupingBy(XhyMember::getJobId));

        for (Integer jobId : jobIds) {
            List<XhyMember> members = mjMap.get(jobId);
            if (members == null || members.isEmpty()) {
                continue;
            }
            TKJob job = jobMap.get(jobId);
            if (job == null) {
                throw new ValidateException("职务信息有误！");
            }
            if (job.getRoleCode().equals(ROLE_CODE_MEMBER)) {
                members.forEach(e -> e.setSortOrder(Constants.MEMBER_DEFAULT_SORT_VAL));
                continue;
            }

            int maxSort = memberMapper.getJobMaxSortOrder(shId, branchId, jobId);
            for (int i = 0; i < members.size(); i++) {
                members.get(i).setSortOrder(i + maxSort + 1);
            }
        }
        Date date = new Date();
        List<XhyMember> toUpdate = addMembers.stream().map(e -> {
            XhyMember member = new XhyMember();
            member.setId(e.getId());
            member.setUpdateTime(date);
            member.setSortOrder(e.getSortOrder());
            return member;
        }).collect(Collectors.toList());
        if (!toUpdate.isEmpty()) {
            // 导入/批量入会可能一次带上千条会员，排序值更新按批提交，避免单条多语句 UPDATE 过大
            for (int from = 0; from < toUpdate.size(); from += CallerStackUtil.DEFAULT_WRITE_BATCH_SIZE) {
                int to = Math.min(from + CallerStackUtil.DEFAULT_WRITE_BATCH_SIZE, toUpdate.size());
                memberMapper.batchUpdateSelective(toUpdate.subList(from, to));
            }
        }
    }

    private int compareByUsername(XhyMember m1, XhyMember m2, Map<Long, String> usernameMap) {
        if (m1 == null && m2 == null) {
            return 0;
        }
        if (m1 == null) {
            return -1;
        }
        if (m2 == null) {
            return 1;
        }
        String name1 = usernameMap.get(m1.getId());
        String name2 = usernameMap.get(m2.getId());
        if (name1 == null) {
            return -1;
        }
        if (name2 == null) {
            return 1;
        }
        return Collator.getInstance(Locale.CHINA).compare(name1, name2);
    }

    private int getForwardCountByJobId(Integer shId, Integer jobId, Integer branchId, boolean containSelf) {
        TKJob job = memberJobQueryService.findById(jobId);
        List<Integer> lessList = memberJobQueryService.getJobIdsByLessOrEqSort(shId, branchId, job.getSortOrder(), job.getType(), job.getBranchType());
        if (!containSelf) {
            lessList.removeIf(e -> e.equals(jobId));
        }
        return countByJobIds(shId, lessList);
    }

    private int countByJobIds(Integer shId, List<Integer> jobIds) {
        if (CollUtil.isEmpty(jobIds)) {
            return 0;
        }
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("deleted", 0);
        return memberMapper.selectCountByExample(example);
    }
}
