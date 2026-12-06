package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.RegistrationStatusEnum;
import com.shy.db.service.*;
import com.shy.db.spi.activity.ActivitySignUpBo;
import com.shy.db.spi.activity.ActivitySignUpReadSpi;
import com.shy.db.spi.signup.ActivityVoteAttendeeBo;
import com.shy.db.spi.signup.ActivityVoteParticipantSpi;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 报名委托表决子服务实现（自 SignUpUserServiceImpl 拆出）。
 * <p>同时实现 {@link ActivityVoteParticipantSpi}：election 域不依赖本模块，只能经 SPI 取活动参会代表；
 * 活动域可直接注入本 Service（同一实现，口径唯一）。</p>
 */
@Service
public class SignUpDelegateServiceImpl implements SignUpDelegateService, ActivityVoteParticipantSpi {

    /** 个人会员：xhy_member.member_type=1；单位会员：member_type=2 */
    private static final int MEMBER_TYPE_PERSONAL = 1;
    private static final int MEMBER_TYPE_COMPANY = 2;

    /** 组织架构类型：1=会员架构（按会员等级职务判），2=任职架构（按任职岗位判） */
    private static final int ORG_JOB_TYPE_MEMBER = 1;
    private static final int ORG_JOB_TYPE_OFFER = 2;

    /** 去重键前缀：M=个人会员，C=单位会员身份，U=兜底按人 */
    private static final String DEDUPE_MEMBER = "M";
    private static final String DEDUPE_COMPANY = "C";
    private static final String DEDUPE_USER = "U";

    @Autowired
    private ActivitySignUpReadSpi activitySignUpReadSpi;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private XhySignUpUserMapper signUpUserMapper;

    @Override
    public void checkIsCompanyDelegate(Integer shId, Long voteGroup, Long userId, Long memberId) {
        ActivitySignUpBo activity = activitySignUpReadSpi.getByVoteGroup(shId, voteGroup);
        //活动没有关联组织架构 无需校验
        if (activity == null || activity.getOrgId() == 0) {
            return;
        }

        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, activity.getId());
        //获取当前人员的报名记录
        XhySignUpUser signUpUser = signUpUserBasicService.getUserLastSignUp(shId, signUpInfo.getId(), userId);
        if (signUpUser == null || signUpUser.getRegistrationStatus() != RegistrationStatusEnum.SUCCESS.getStatus()) {
            throw new ValidateException("您未报名，无法进行表决！");
        }

        //活动关联了组织架构 则仅限组织架构内的会员可以投票
        memberId = signUpUser.getMemberId();
        if ((memberId == null || memberId <= 0)) {
            XhyMember member = memberService.getByCompanyId(signUpUser.getCompanyId());
            if (member == null) {
                throw new ValidateException("会员信息校验失败，请检查提交信息！");
            }
            memberId = member.getId();
        }

        //组织架构内的会员 允许投票
        TkOrganization organization = organizationService.getById(activity.getOrgId());
        AssertUtils.error(organization == null, "组织架构不存在！请检查提交数据");
        Integer jobId;
        List<Integer> jobIds = organizationService.getOrgJobs(shId, activity.getOrgId());

        if (organization.getJobType() == 1) {//会员
            XhyMember member = memberService.getMemberById(memberId);
            if (member == null) {
                throw new ValidateException("无表决权限！");
            }
            jobId = member.getJobId();
            //单位会员必须有“投票人”标记，个人会员按个人会员身份表决。
            boolean isCompanyDelegate = Boolean.TRUE.equals(signUpUser.getCompanyDelegateSignUp());
            if (member.getMemberType().equals(MemberTypeEnum.COMPANY.getMemberType())
                    && !isCompanyDelegate) {
                throw new ValidateException("提交失败，仅限单位指定的投票人进行表决！");
            }
            if (!jobIds.contains(jobId)) {
                throw new ValidateException("无表决权限！");
            }
        } else if (organization.getJobType() == 2) {//任职
            List<XhyMemberOffer> memberOffers = memberOfferService.getByUserId(shId, userId);
            if (memberOffers.isEmpty()) {
                throw new ValidateException("无表决权限！");
            }
            boolean isValid = true;
            for (XhyMemberOffer memberOffer : memberOffers) {
                if (jobIds.contains(memberOffer.getJobId())) {
                    isValid = false;
                    break;
                }
            }
            if (isValid) {
                throw new ValidateException("无表决权限！");
            }
        }
    }

    @Override
    public Boolean getCompanyDelegated(Integer shId, Long suId, Long companyId) {
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andEqualTo("shId", shId).andEqualTo("suId", suId)
                .andEqualTo("companyId", companyId).andEqualTo("companyDelegateSignUp", true)
                .andEqualTo("deleted", 0).andNotIn("registrationStatus", Arrays.asList(0, -2));
        return signUpUserMapper.selectByExampleLimitOne(example) != null;
    }

    // ===================== 活动表决：已报名参会代表 =====================

    @Override
    public boolean hasSignUpConfig(Integer shId, Long activityId) {
        return signUpInfoService.getActivitySignUpInfo(shId, activityId) != null;
    }

    @Override
    public List<ActivityVoteAttendeeBo> listRegisteredAttendees(Integer shId, Long activityId) {
        Long suId = resolveSuId(shId, activityId);
        if (suId == null) {
            return Collections.emptyList();
        }
        List<XhySignUpUser> rows = signUpUserMapper.selectRegisteredAttendeeRows(shId, suId);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        // SQL 只粗筛，这里按"会员类型 + 组织架构"定身份（会员/任职一次批量查，不联表）
        AttendeeFilter filter = buildAttendeeFilter(shId, activityId, rows);
        return rows.stream()
                .filter(row -> row.getUserId() != null && row.getUserId() > 0)
                .filter(filter::test)
                .map(this::toAttendeeBo)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isRegisteredAttendee(Integer shId, Long activityId, Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        Long suId = resolveSuId(shId, activityId);
        if (suId == null) {
            return false;
        }
        // 复用执行人列表那条查询（单人），身份判定与名单/展示共用同一套代码
        List<XhySignUpUser> rows = signUpUserMapper.selectAttendeeRowsByUserIds(shId, suId,
                Collections.singletonList(userId));
        if (rows.isEmpty()) {
            return false;
        }
        AttendeeFilter filter = buildAttendeeFilter(shId, activityId, rows);
        return rows.stream().anyMatch(filter::test);
    }

    @Override
    public List<ActivityVoteAttendeeBo> listAttendeesByUserIds(Integer shId, Long activityId, List<Long> userIds) {
        Long suId = resolveSuId(shId, activityId);
        if (suId == null || userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        // SQL 已按"代表优先、报名时间倒序"取本活动有效报名行；会员信息按 member_id 批量查（不联表）
        List<XhySignUpUser> rows = signUpUserMapper.selectAttendeeRowsByUserIds(shId, suId, userIds);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        AttendeeFilter filter = buildAttendeeFilter(shId, activityId, rows);
        List<XhySignUpUser> attendeeRows = rows.stream().filter(filter::test).collect(Collectors.toList());
        if (attendeeRows.isEmpty()) {
            return Collections.emptyList();
        }
        // 展示口径：单位代表取单位会籍的等级，个人会员取本人会籍的等级
        return attendeeRows.stream()
                .map(row -> toAttendeeBo(row, filter.getDisplayMember(row)))
                .collect(Collectors.toList());
    }

    /** 组装一次批量上下文：报名行会籍、单位会籍、用户会籍、活动组织架构范围、任职（仅任职架构需要） */
    private AttendeeFilter buildAttendeeFilter(Integer shId, Long activityId, List<XhySignUpUser> rows) {
        OrgScope orgScope = resolveOrgScope(shId, activityId);
        return new AttendeeFilter(loadMemberMap(rows), loadCompanyMemberMap(shId, rows),
                loadUserMemberMap(rows), orgScope, loadOfferMap(rows, orgScope));
    }

    /**
     * 活动的"限定组织架构"：活动设置里的参会会员（`xhy_activity.org_id`）。
     * <p>未设置（空/0）返回 null，表示不限制个人会员；设置后按组织架构的职务范围判定是否在架构内。</p>
     */
    private OrgScope resolveOrgScope(Integer shId, Long activityId) {
        ActivitySignUpBo activity = activitySignUpReadSpi.getSignUpInfo(shId, activityId);
        Integer orgId = activity == null ? null : activity.getOrgId();
        if (orgId == null || orgId <= 0) {
            return null;
        }
        TkOrganization organization = organizationService.getById(orgId);
        if (organization == null || organization.getJobType() == null) {
            return null;
        }
        // 组织架构下的职务范围：会员架构看会员的 job_id，任职架构看任职记录的 job_id
        List<Integer> jobIds = organizationService.getOrgJobs(shId, orgId);
        return new OrgScope(organization.getJobType(),
                jobIds == null ? Collections.emptySet() : new HashSet<>(jobIds));
    }

    /** 任职架构才需要任职记录：按报名行 userId 批量查（一次 IN，不循环查） */
    private Map<Long, List<XhyMemberOffer>> loadOfferMap(List<XhySignUpUser> rows, OrgScope orgScope) {
        if (orgScope == null || orgScope.getJobType() != ORG_JOB_TYPE_OFFER) {
            return Collections.emptyMap();
        }
        List<Long> userIds = rows.stream()
                .map(XhySignUpUser::getUserId)
                .filter(userId -> userId != null && userId > 0)
                .distinct()
                .collect(Collectors.toList());
        List<XhyMemberOffer> offers = memberOfferService.getByUserIds(userIds);
        if (offers == null || offers.isEmpty()) {
            return Collections.emptyMap();
        }
        return offers.stream().collect(Collectors.groupingBy(XhyMemberOffer::getUserId));
    }

    /**
     * 参会代表身份判定（名单 / 执行人展示 / 投票复核共用）。判据不依赖 `member_id` 落在哪条会籍：
     * <ul>
     *   <li>单位代表：报名行带代表标记（`company_delegate_sign_up=1`），须能定位到单位会籍且落在活动限定的组织架构内；</li>
     *   <li>单位报名但没被指定为代表（单位普通参会/联络人）：不算表决人；</li>
     *   <li>无单位的报名行：该用户须有个人会籍（`member_type=1`），且落在活动限定的组织架构内。</li>
     * </ul>
     * <p>活动未限定组织架构时都不做架构校验（报名侧指定代表时已校验过一次，这里只做兜底复核）。</p>
     */
    private class AttendeeFilter {

        /** 报名行上两个会籍字段指向的会员（展示等级用） */
        private final Map<Long, XhyMember> memberMap;
        /** 单位代表报名单位对应的单位会籍列表（一个单位可能在多个分支机构各有一条会籍） */
        private final Map<Long, List<XhyMember>> companyMemberMap;
        /** userId → 该用户名下的会籍（判断"有无个人会籍"，不依赖报名行 member_id 落哪条） */
        private final Map<Long, List<XhyMember>> userMemberMap;
        private final OrgScope orgScope;
        private final Map<Long, List<XhyMemberOffer>> offerMap;

        AttendeeFilter(Map<Long, XhyMember> memberMap, Map<Long, List<XhyMember>> companyMemberMap,
                       Map<Long, List<XhyMember>> userMemberMap, OrgScope orgScope,
                       Map<Long, List<XhyMemberOffer>> offerMap) {
            this.memberMap = memberMap;
            this.companyMemberMap = companyMemberMap;
            this.userMemberMap = userMemberMap;
            this.orgScope = orgScope;
            this.offerMap = offerMap;
        }

        /** 展示用会籍：单位代表优先用单位会籍，个人会员优先用本人会籍里的个人会籍 */
        XhyMember getDisplayMember(XhySignUpUser row) {
            if (Boolean.TRUE.equals(row.getCompanyDelegateSignUp())) {
                XhyMember unitMember = resolveUnitMember(row);
                if (unitMember != null) {
                    return unitMember;
                }
            }
            XhyMember byMemberId = memberMap.get(row.getMemberId());
            if (byMemberId != null && Integer.valueOf(MEMBER_TYPE_PERSONAL).equals(byMemberId.getMemberType())) {
                return byMemberId;
            }
            List<XhyMember> memberships = userMemberMap.get(row.getUserId());
            if (memberships != null) {
                return memberships.stream()
                        .filter(member -> Integer.valueOf(MEMBER_TYPE_PERSONAL).equals(member.getMemberType()))
                        .findFirst().orElse(byMemberId);
            }
            return byMemberId;
        }

        boolean test(XhySignUpUser row) {
            if (Boolean.TRUE.equals(row.getCompanyDelegateSignUp())) {
                // 单位代表：定位不到单位会籍就无法校验架构，按异常数据排除
                return orgScope == null || orgScope.contains(resolveUnitMember(row), offerMap.get(row.getUserId()));
            }
            // 单位报名但未被指定为代表（单位普通参会/联络人）：不算表决人
            if (isCompanyRegisterRow(row)) {
                return false;
            }
            XhyMember personalMember = findPersonalMember(row);
            if (personalMember == null) {
                return false;
            }
            return orgScope == null || orgScope.contains(personalMember, offerMap.get(row.getUserId()));
        }

        /**
         * 单位代表对应的单位会籍：报名单位会籍优先，其次本场单位会籍字段，最后报名行会籍（仅当是单位会籍）。
         * <p>一个单位可能在多个分支机构各有一个会籍；活动限定组织架构时，必须取**落在该架构内**的那条，
         * 否则会出现"单位有会籍、却按别的分支会籍判架构 → 名单为空"。</p>
         */
        private XhyMember resolveUnitMember(XhySignUpUser row) {
            List<XhyMember> candidates = new ArrayList<>();
            List<XhyMember> byCompany = companyMemberMap.get(row.getCompanyId());
            if (byCompany != null) {
                candidates.addAll(byCompany);
            }
            addUnitCandidate(candidates, memberMap.get(row.getCompanyMemberId()));
            addUnitCandidate(candidates, memberMap.get(row.getMemberId()));
            if (candidates.isEmpty()) {
                return null;
            }
            // 同一会籍可能既来自单位列表、又来自报名行字段，按 id 去重并保持来源优先级
            Map<Long, XhyMember> distinct = new LinkedHashMap<>();
            candidates.forEach(member -> distinct.putIfAbsent(member.getId(), member));
            List<XhyMember> unitMemberships = new ArrayList<>(distinct.values());
            if (orgScope == null) {
                return pickCompanyMember(unitMemberships);
            }
            return unitMemberships.stream()
                    .filter(member -> orgScope.contains(member, offerMap.get(row.getUserId())))
                    .findFirst().orElse(null);
        }

        /** 只把"单位会籍"加进候选，个人会籍不能用来证明单位代表的架构归属 */
        private void addUnitCandidate(List<XhyMember> candidates, XhyMember member) {
            if (member != null && Integer.valueOf(MEMBER_TYPE_COMPANY).equals(member.getMemberType())) {
                candidates.add(member);
            }
        }

        /** 是否"单位报名"行：填了报名单位或本场单位会籍 */
        private boolean isCompanyRegisterRow(XhySignUpUser row) {
            return (row.getCompanyId() != null && row.getCompanyId() > 0)
                    || (row.getCompanyMemberId() != null && row.getCompanyMemberId() > 0);
        }

        /** 无单位报名行的个人会员：优先本人会籍里的个人会籍（多条时取落在架构内的），其次报名行会籍 */
        private XhyMember findPersonalMember(XhySignUpUser row) {
            List<XhyMember> memberships = userMemberMap.get(row.getUserId());
            if (memberships != null) {
                XhyMember matched = memberships.stream()
                        .filter(member -> Integer.valueOf(MEMBER_TYPE_PERSONAL).equals(member.getMemberType()))
                        .filter(member -> orgScope == null || orgScope.contains(member, offerMap.get(row.getUserId())))
                        .findFirst().orElse(null);
                if (matched != null) {
                    return matched;
                }
            }
            XhyMember byMemberId = memberMap.get(row.getMemberId());
            return byMemberId != null && Integer.valueOf(MEMBER_TYPE_PERSONAL).equals(byMemberId.getMemberType())
                    ? byMemberId : null;
        }
    }

    /** 活动限定组织架构的职务范围（jobType=1 会员架构 / 2 任职架构，与报名资格校验同一口径） */
    private static class OrgScope {

        private final int jobType;
        private final Set<Integer> jobIds;

        OrgScope(int jobType, Set<Integer> jobIds) {
            this.jobType = jobType;
            this.jobIds = jobIds;
        }

        int getJobType() {
            return jobType;
        }

        boolean contains(XhyMember member, List<XhyMemberOffer> offers) {
            if (jobIds.isEmpty()) {
                return false;
            }
            if (jobType == ORG_JOB_TYPE_MEMBER) {
                // 会员架构：按会员的会员等级职务判断（会员缺失或会籍不全都算不在架构内）
                return member != null && member.getJobId() != null && jobIds.contains(member.getJobId());
            }
            if (jobType == ORG_JOB_TYPE_OFFER) {
                return offers != null && offers.stream()
                        .anyMatch(offer -> offer.getJobId() != null && jobIds.contains(offer.getJobId()));
            }
            return true;
        }
    }

    /** 报名行上的会籍 id（member_id / company_member_id）批量取会籍，展示等级用；超过 BatchExecutor 阈值自动分批 */
    private Map<Long, XhyMember> loadMemberMap(List<XhySignUpUser> rows) {
        List<Long> memberIds = rows.stream()
                .flatMap(row -> Stream.of(row.getMemberId(), row.getCompanyMemberId()))
                .filter(memberId -> memberId != null && memberId > 0)
                .distinct()
                .collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyMember> members = BatchExecutor.batch(memberIds, batch -> memberService.getByIds(batch));
        if (members.isEmpty()) {
            return Collections.emptyMap();
        }
        return members.stream().collect(Collectors.toMap(XhyMember::getId, member -> member, (first, second) -> first));
    }

    /**
     * 单位代表报名单位对应的单位会籍列表（按 company_id 批量取）。
     * <p>一个单位可能在多个分支机构各有一条会籍，这里不提前挑一条——由判定时按活动组织架构去选，
     * 否则可能挑到架构外的分支会籍导致名单为空。</p>
     */
    private Map<Long, List<XhyMember>> loadCompanyMemberMap(Integer shId, List<XhySignUpUser> rows) {
        List<Long> companyIds = rows.stream()
                .filter(row -> Boolean.TRUE.equals(row.getCompanyDelegateSignUp()))
                .map(XhySignUpUser::getCompanyId)
                .filter(companyId -> companyId != null && companyId > 0)
                .distinct()
                .collect(Collectors.toList());
        if (companyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        // 批量查（超过 BatchExecutor 阈值自动分批），保留每个单位的全部会籍
        List<XhyMember> members = BatchExecutor.batch(companyIds, batch -> {
            Map<Long, List<XhyMember>> byCompany = memberService.getByCompanyIds(shId, batch);
            if (byCompany == null || byCompany.isEmpty()) {
                return Collections.emptyList();
            }
            List<XhyMember> flat = new ArrayList<>();
            byCompany.values().forEach(flat::addAll);
            return flat;
        });
        if (members.isEmpty()) {
            return Collections.emptyMap();
        }
        return members.stream().collect(Collectors.groupingBy(XhyMember::getCompanyId));
    }

    /** userId → 该用户名下的会籍（判断"有无个人会籍"，不依赖报名行 member_id 落在哪条） */
    private Map<Long, List<XhyMember>> loadUserMemberMap(List<XhySignUpUser> rows) {
        List<Long> userIds = rows.stream()
                .map(XhySignUpUser::getUserId)
                .filter(userId -> userId != null && userId > 0)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyMember> members = BatchExecutor.batch(userIds, batch -> memberService.getByUserIds(batch));
        if (members.isEmpty()) {
            return Collections.emptyMap();
        }
        return members.stream().collect(Collectors.groupingBy(XhyMember::getUserId));
    }

    /** 同一单位多条会籍：优先未过期，其次有效期最晚、id 最大 */
    private XhyMember pickCompanyMember(List<XhyMember> members) {
        if (members == null || members.isEmpty()) {
            return null;
        }
        XhyMember notExpired = memberService.getNotExpiredMemberId(members);
        if (notExpired != null) {
            return notExpired;
        }
        Comparator<XhyMember> byExpireTime = Comparator.comparing(XhyMember::getExpireTime,
                Comparator.nullsFirst(Comparator.naturalOrder()));
        Comparator<XhyMember> byId = Comparator.comparing(XhyMember::getId,
                Comparator.nullsFirst(Comparator.naturalOrder()));
        return members.stream().max(byExpireTime.thenComparing(byId)).orElse(members.get(0));
    }

    @Override
    public List<Long> listAttendeeUserIdsByKeyword(Integer shId, Long activityId, String keyword) {
        Long suId = resolveSuId(shId, activityId);
        if (suId == null || keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return signUpUserMapper.selectAttendeeUserIdsByKeyword(shId, suId, keyword.trim());
    }

    /** 活动 id → 报名配置 id（只认活动类型，查不到返回 null） */
    private Long resolveSuId(Integer shId, Long activityId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getActivitySignUpInfo(shId, activityId);
        return signUpInfo == null ? null : signUpInfo.getId();
    }

    /** 名单行转 BO（会员等级列不填，名单/同步只用于去重与建执行人） */
    private ActivityVoteAttendeeBo toAttendeeBo(XhySignUpUser row) {
        return toAttendeeBo(row, null);
    }

    /**
     * 名单/展示行转 BO。
     *
     * @param member 展示用的会籍（单位代表=单位会籍、个人会员=本人会籍）；为 null 时不带会员等级
     */
    private ActivityVoteAttendeeBo toAttendeeBo(XhySignUpUser row, XhyMember member) {
        boolean companyDelegate = Boolean.TRUE.equals(row.getCompanyDelegateSignUp());
        return new ActivityVoteAttendeeBo()
                // 报名行主键：排查数据/关联报名其他表时用
                .signUserId(row.getId())
                .userId(row.getUserId())
                .companyDelegate(companyDelegate)
                .dedupeKey(buildDedupeKey(row, companyDelegate))
                .registrationTime(row.getRegistrationTime())
                .userName(row.getUsername())
                .mobile(row.getMobile())
                .companyName(row.getCompanyName())
                .memberLevelName(member != null ? member.getJobName() : null);
    }

    /**
     * 去重键：单位代表按报名单位（company_id，一个单位一张票）；个人会员按会员 id；
     * 都取不到时按人兜底，避免空键把同一人重复计入名单。
     * <p>身份已由 {@link AttendeeFilter} 收口（单位代表=代表标记、个人会员=本人有个人会籍且无单位），这里只按类型取键。</p>
     */
    private String buildDedupeKey(XhySignUpUser row, boolean companyDelegate) {
        if (companyDelegate) {
            if (row.getCompanyId() != null && row.getCompanyId() > 0) {
                return DEDUPE_COMPANY + row.getCompanyId();
            }
            // 单位身份缺失的脏数据退化为按人，避免 company_id=0 把不同单位的人合并成一个键
            return DEDUPE_USER + row.getUserId();
        }
        if (row.getMemberId() != null && row.getMemberId() > 0) {
            return DEDUPE_MEMBER + row.getMemberId();
        }
        return DEDUPE_USER + row.getUserId();
    }
}
