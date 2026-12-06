package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.util.MobileCoverUtil;
import com.shy.db.bo.ZpSmsNoticeTimes;
import com.shy.db.dao.XhyUserMapper;
import com.shy.db.dao.ZpUserBirthdayMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.util.LunarUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.UserBirthday;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class UserBirthDayServiceImpl implements UserBirthDayService {
    @Autowired
    private SmsRecordService smsRecordService;
    @Autowired
    private ZpUserBirthdayMapper userBirthdayMapper;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberOfferReadSpi memberOfferReadSpi;
    /**
     * 生日提醒视图：会员
     */
    private static final int VIEW_TYPE_MEMBER = 1;
    /**
     * 生日提醒视图：任职
     */
    private static final int VIEW_TYPE_OFFER = 2;

    @Override
    public Integer getBirthdayUserCount(Integer shId, Integer before, Integer after) {
        DateTime startTime = DateUtil.beginOfWeek(new Date());
        DateTime endTime = DateUtil.endOfWeek(new Date());
        String start = DateUtil.format(startTime, "MM-dd");
        String end = DateUtil.format(endTime, "MM-dd");
        String lunarStart = LunarUtils.solar2lunarStr(startTime);
        String lunarEnd = LunarUtils.solar2lunarStr(endTime);
        // 单次 SQL 统计：会员∪任职 + 本周生日 + 排除本年已处理
        Integer count = userMapper.countBirthdayReminderUsers(shId, start, end, lunarStart, lunarEnd, DateUtil.beginOfYear(new Date()), DateUtil.endOfYear(new Date()));
        return count == null ? 0 : count;
    }

    @Override
    public Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size) {
        return getList(shId, month, page, size, VIEW_TYPE_MEMBER);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size, Integer viewType) {
        return getList(shId, month, page, size, viewType, null);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Date month, Integer page, Integer size, Integer viewType, List<Integer> jobIds) {
        int view = (viewType != null && viewType == VIEW_TYPE_OFFER) ? VIEW_TYPE_OFFER : VIEW_TYPE_MEMBER;
        Date startTime = month == null ? DateUtil.beginOfWeek(new Date()) : month;
        Date endTime = month == null ? DateUtil.endOfWeek(new Date()) : DateUtil.endOfMonth(month);
        String start = DateUtil.format(startTime, "MM-dd");
        String end = DateUtil.format(endTime, "MM-dd");
        String lunarStartTime = LunarUtils.solar2lunarStr(startTime);
        String lunarEndTime = LunarUtils.solar2lunarStr(endTime);
        // 一次性拿到该时段内所有（会员/任职）生日用户及对应的会籍 id/任职 id，后续分页、统计都基于内存数据完成
        List<BirthdayListUserItem> filteredUsers = getBirthdayByShIdAndDate(shId, start, end, lunarStartTime, lunarEndTime, view, jobIds);
        Map<String, Object> result = new HashMap<>(4);
        result.put("total", filteredUsers.size());
        result.put("list", Collections.emptyList());
        result.put("processedCount", 0);
        if (filteredUsers.isEmpty()) {
            return result;
        }
        //本年已处理备注：同时用于 processedCount 与条目上的 processed/note 展示，避免再次查 zp_user_birthday
        Map<Long, String> birthdayMap = getBirthdayDealRecordByShIdThisYear(shId);
        int processedCount = 0;
        for (BirthdayListUserItem item : filteredUsers) {
            if (birthdayMap.containsKey(item.getUser().getId())) {
                processedCount++;
            }
        }
        result.put("processedCount", processedCount);
        //内存分页（SQL 层无法与后置的会员/任职过滤协同，必须过滤后再分页保证 total 与每页数量准确）
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int fromIndex = Math.min((pageNo - 1) * pageSize, filteredUsers.size());
        int toIndex = Math.min(fromIndex + pageSize, filteredUsers.size());
        List<BirthdayListUserItem> pageUsers = filteredUsers.subList(fromIndex, toIndex);
        if (pageUsers.isEmpty()) {
            return result;
        }
        //生日短信本年已发送用户，用 Set 保证 contains 为 O(1)
        Set<Long> sendUserIds = smsRecordService.selectNoticeNumberByThisYear(shId, SmsTemplateEnum.BIRTHDAY_WISH.getType()).stream().map(ZpSmsNoticeTimes::getUserId).collect(Collectors.toSet());
        //任职视图下按当前页用户拉取任职明细，用于在列表展示「分支-职务」
        List<XhyUser> pageUserEntities = new ArrayList<>(pageUsers.size());
        for (BirthdayListUserItem item : pageUsers) {
            pageUserEntities.add(item.getUser());
        }
        Map<Long, String> offerInfoMap = view == VIEW_TYPE_OFFER ? getOfferInfoMap(shId, pageUserEntities) : Collections.emptyMap();
        Map<Long, String> memberJobNameMap = getMemberJobNameMap(pageUsers);
        Map<Long, String> highestOfferJobNameMap = getHighestOfferJobNameMap(shId, pageUserEntities);
        List<UserBirthday> birthdays = new ArrayList<>(pageUsers.size());
        for (BirthdayListUserItem item : pageUsers) {
            XhyUser user = item.getUser();
            UserBirthday vo = convertToBirthday(user, sendUserIds, birthdayMap);
            vo.setOfferInfo(offerInfoMap.get(user.getId()));
            vo.setMemberId(item.getMemberId());
            vo.setOfferId(item.getOfferId());
            String memberJobName = memberJobNameMap.get(user.getId());
            if (StringUtils.isNotBlank(memberJobName)) {
                vo.setJobName(memberJobName);
            }
            vo.setOfferJobName(highestOfferJobNameMap.getOrDefault(user.getId(), ""));
            birthdays.add(vo);
        }
        result.put("list", birthdays);
        return result;
    }

    /**
     * 批量组装当前页任职用户的「分支-职务」展示文本：一个用户若有多条任职，按「；」分隔拼接。
     */
    private Map<Long, String> getOfferInfoMap(Integer shId, List<XhyUser> pageUsers) {
        List<Long> pageUserIds = pageUsers.stream().map(XhyUser::getId).collect(Collectors.toList());
        if (pageUserIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyMemberOffer> offers = memberOfferService.getByUserIds(pageUserIds);
        if (offers == null || offers.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, String> branchNameMap = chamberBranchService.getBranchMap(shId, true);
        Map<Long, StringJoiner> joinerMap = new HashMap<>(pageUserIds.size());
        for (XhyMemberOffer offer : offers) {
            String branchName = branchNameMap.getOrDefault(offer.getBranchId(), "");
            String jobName = StringUtils.isBlank(offer.getJobName()) ? "" : offer.getJobName();
            String segment = StringUtils.isBlank(branchName) ? jobName : branchName + "-" + jobName;
            if (StringUtils.isBlank(segment)) {
                continue;
            }
            joinerMap.computeIfAbsent(offer.getUserId(), k -> new StringJoiner("；")).add(segment);
        }
        Map<Long, String> result = new HashMap<>(joinerMap.size());
        joinerMap.forEach((userId, joiner) -> result.put(userId, joiner.toString()));
        return result;
    }

    /**
     * 按视图类型过滤生日用户，并挂上会籍 id / 任职 id。欠费会员及其对应任职不进入列表。
     */
    private List<BirthdayListUserItem> getBirthdayByShIdAndDate(Integer shId, String start, String end, String lunarStartTime, String lunarEndTime, int viewType, List<Integer> jobIds) {
        Map<Long, Long> memberIdByUser = memberUserService.getMemberRepresentativeMemberIdMap(shId);
        Set<Long> oweFeeUserIds = getOweFeeUserIds(memberIdByUser);
        Set<Integer> jobIdSet = CollUtil.isEmpty(jobIds) ? Collections.emptySet() : jobIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> filterUserIds;
        Map<Long, Long> offerIdByUser = Collections.emptyMap();
        if (viewType == VIEW_TYPE_OFFER) {
            List<XhyMemberOffer> offers = memberOfferService.listActiveOffersByShId(shId);
            if (CollUtil.isEmpty(offers)) {
                return Collections.emptyList();
            }
            List<XhyMemberOffer> visibleOffers = new ArrayList<>();
            for (XhyMemberOffer offer : offers) {
                if (offer.getUserId() == null || oweFeeUserIds.contains(offer.getUserId())) {
                    continue;
                }
                visibleOffers.add(offer);
            }
            Set<Long> hitUserIds;
            if (jobIdSet.isEmpty()) {
                hitUserIds = visibleOffers.stream().map(XhyMemberOffer::getUserId).collect(Collectors.toSet());
            } else {
                hitUserIds = visibleOffers.stream().filter(offer -> jobIdSet.contains(offer.getJobId())).map(XhyMemberOffer::getUserId).collect(Collectors.toSet());
            }
            if (hitUserIds.isEmpty()) {
                return Collections.emptyList();
            }
            filterUserIds = hitUserIds;
            offerIdByUser = visibleOffers.stream().filter(offer -> hitUserIds.contains(offer.getUserId())).collect(Collectors.toMap(XhyMemberOffer::getUserId, XhyMemberOffer::getId, (a, b) -> a));
        } else {
            if (CollUtil.isEmpty(memberIdByUser)) {
                return Collections.emptyList();
            }
            filterUserIds = new HashSet<>();
            Map<Long, XhyMember> memberMap = getMemberMap(new ArrayList<>(memberIdByUser.values()));
            for (Map.Entry<Long, Long> entry : memberIdByUser.entrySet()) {
                Long userId = entry.getKey();
                if (oweFeeUserIds.contains(userId)) {
                    continue;
                }
                if (!jobIdSet.isEmpty() && !memberHitsJobIds(memberMap.get(entry.getValue()), jobIdSet)) {
                    continue;
                }
                filterUserIds.add(userId);
            }
            if (filterUserIds.isEmpty()) {
                return Collections.emptyList();
            }
        }
        List<XhyUser> userList = userMapper.getBirthdayByShIdAndDate(shId, start, end, lunarStartTime, lunarEndTime);
        if (userList == null || userList.isEmpty()) {
            return Collections.emptyList();
        }
        List<BirthdayListUserItem> out = new ArrayList<>();
        for (XhyUser u : userList) {
            if (!filterUserIds.contains(u.getId())) {
                continue;
            }
            if (viewType == VIEW_TYPE_OFFER) {
                out.add(new BirthdayListUserItem(u, memberIdByUser.get(u.getId()), offerIdByUser.get(u.getId())));
            } else {
                out.add(new BirthdayListUserItem(u, memberIdByUser.get(u.getId()), null));
            }
        }
        return out;
    }

    private Set<Long> getOweFeeUserIds(Map<Long, Long> memberIdByUser) {
        if (CollUtil.isEmpty(memberIdByUser)) {
            return Collections.emptySet();
        }
        Map<Long, XhyMember> memberMap = getMemberMap(new ArrayList<>(memberIdByUser.values()));
        List<Integer> jobIds = memberMap.values().stream().map(XhyMember::getJobId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = jobIds.isEmpty() ? Collections.emptyMap() : jobService.getByIds(jobIds);
        Set<Long> oweFeeUserIds = new HashSet<>();
        Date today = DateUtil.beginOfDay(new Date());
        for (Map.Entry<Long, Long> entry : memberIdByUser.entrySet()) {
            XhyMember member = memberMap.get(entry.getValue());
            if (isOweFee(member, member == null ? null : jobMap.get(member.getJobId()), today)) {
                oweFeeUserIds.add(entry.getKey());
            }
        }
        return oweFeeUserIds;
    }

    private Map<Long, XhyMember> getMemberMap(List<Long> memberIds) {
        if (CollUtil.isEmpty(memberIds)) {
            return Collections.emptyMap();
        }
        return memberQueryService.getByIds(memberIds).stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
    }

    private static boolean isOweFee(XhyMember member, TKJob job, Date todayBegin) {
        if (member == null || member.getPayedTo() == null || job == null) {
            return false;
        }
        if (!hasMembershipFee(job)) {
            return false;
        }
        return DateUtil.beginOfDay(member.getPayedTo()).before(todayBegin);
    }

    private static boolean hasMembershipFee(TKJob job) {
        return (job.getMembershipFees() != null && job.getMembershipFees().compareTo(BigDecimal.ZERO) > 0) || (job.getMemberFeeAnnualStandardPrice() != null && job.getMemberFeeAnnualStandardPrice().compareTo(BigDecimal.ZERO) > 0);
    }

    private static boolean memberHitsJobIds(XhyMember member, Set<Integer> jobIds) {
        if (member == null) {
            return false;
        }
        return jobIds.contains(member.getJobId()) || (member.getJob2() != null && jobIds.contains(member.getJob2())) || (member.getJob3() != null && jobIds.contains(member.getJob3()));
    }

    private Map<Long, String> getMemberJobNameMap(List<BirthdayListUserItem> pageUsers) {
        List<Long> memberIds = pageUsers.stream().map(BirthdayListUserItem::getMemberId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhyMember> memberMap = getMemberMap(memberIds);
        List<Integer> jobIds = memberMap.values().stream().map(XhyMember::getJobId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = jobIds.isEmpty() ? Collections.emptyMap() : jobService.getByIds(jobIds);
        Map<Long, String> result = new HashMap<>();
        for (BirthdayListUserItem item : pageUsers) {
            if (item.getMemberId() == null) {
                continue;
            }
            XhyMember member = memberMap.get(item.getMemberId());
            if (member == null) {
                continue;
            }
            String name = displayJobName(jobMap.get(member.getJobId()));
            if (StringUtils.isBlank(name)) {
                name = member.getJobName();
            }
            if (StringUtils.isNotBlank(name)) {
                result.put(item.getUser().getId(), name);
            }
        }
        return result;
    }

    private Map<Long, String> getHighestOfferJobNameMap(Integer shId, List<XhyUser> pageUsers) {
        List<Long> userIds = pageUsers.stream().map(XhyUser::getId).collect(Collectors.toList());
        return memberOfferReadSpi.getHighestOfferJobNameByUserIds(shId, userIds);
    }

    private static String displayJobName(TKJob job) {
        if (job == null) {
            return "";
        }
        return StringUtils.isNotBlank(job.getExternalDisplayName()) ? job.getExternalDisplayName() : job.getJobName();
    }

    /**
     * 把 XhyUser 组装成列表展示的 UserBirthday，包含阴阳历生日格式化、已发短信、已处理备注等信息。
     */
    private UserBirthday convertToBirthday(XhyUser user, Set<Long> sendUserIds, Map<Long, String> birthdayMap) {
        UserBirthday birthday = new UserBirthday();
        BeanUtils.copyProperties(user, birthday);
        birthday.setId(user.getId());
        birthday.setUserId(user.getId());
        birthday.setJobName(user.getJobName());
        birthday.setMobile(MobileCoverUtil.cover(user.getMobile()));
        Integer isLunar = user.getIsLunarCalendar();
        birthday.setIsLunar(isLunar);
        birthday.setBirthday(isLunar != null && isLunar == 1 ? LunarUtils.getLunarDay(user.getBirthday()) : LocalDateTimeUtil.formatNormal(user.getBirthday()));
        birthday.setBirthdaySmsSend(sendUserIds.contains(user.getId()) ? 1 : 0);
        birthday.setBirthdayProcessed(birthdayMap.containsKey(user.getId()) ? 1 : 0);
        birthday.setNote(birthdayMap.get(user.getId()));
        return birthday;
    }

    @Override
    public void processBirthday(Integer shId, Long userId, String note) {
        ZpUserBirthday birthday = getProcessByUserId(userId);
        if (birthday == null) {
            birthday = new ZpUserBirthday();
            birthday.setShId(shId);
            birthday.setCreateTime(new Date());
            birthday.setNote(note);
            birthday.setUserId(userId);
            birthday.setUpdateTime(new Date());
            birthday.setProcessed(1);
            userBirthdayMapper.insertSelective(birthday);
        } else {
            birthday.setNote(note);
            birthday.setUpdateTime(new Date());
            userBirthdayMapper.updateByPrimaryKeySelective(birthday);
        }
    }

    private ZpUserBirthday getProcessByUserId(Long userId) {
        ZPExample example = new ZPExample(ZpUserBirthday.class);
        example.or().andEqualTo("userId", userId).andBetween("createTime", DateUtil.beginOfYear(new Date()), DateUtil.endOfYear(new Date()));
        return userBirthdayMapper.selectByExampleLimitOne(example);
    }

    private Map<Long, String> getBirthdayDealRecordByShIdThisYear(Integer shId) {
        ZPExample example = new ZPExample(ZpUserBirthday.class);
        example.or().andEqualTo("shId", shId).andIsNotNull("userId").andBetween("createTime", DateUtil.beginOfYear(new Date()), DateUtil.endOfYear(new Date()));
        return userBirthdayMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpUserBirthday::getUserId, e -> StringUtils.isBlank(e.getNote()) ? "" : e.getNote(), (a, b) -> a));
    }


    /**
     * 生日候选行：用户信息与当前视图下的会籍 id / 任职 id（另一边为 null）。
     */
    private static final class BirthdayListUserItem {
        private final XhyUser user;
        private final Long memberId;
        private final Long offerId;

        public XhyUser getUser() {
            return this.user;
        }

        public Long getMemberId() {
            return this.memberId;
        }

        public Long getOfferId() {
            return this.offerId;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof UserBirthDayServiceImpl.BirthdayListUserItem)) return false;
            final UserBirthDayServiceImpl.BirthdayListUserItem other = (UserBirthDayServiceImpl.BirthdayListUserItem) o;
            final Object this$memberId = this.getMemberId();
            final Object other$memberId = other.getMemberId();
            if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
            final Object this$offerId = this.getOfferId();
            final Object other$offerId = other.getOfferId();
            if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
            final Object this$user = this.getUser();
            final Object other$user = other.getUser();
            if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
            return true;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $memberId = this.getMemberId();
            result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
            final Object $offerId = this.getOfferId();
            result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
            final Object $user = this.getUser();
            result = result * PRIME + ($user == null ? 43 : $user.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "UserBirthDayServiceImpl.BirthdayListUserItem(user=" + this.getUser() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ")";
        }

        public BirthdayListUserItem(final XhyUser user, final Long memberId, final Long offerId) {
            this.user = user;
            this.memberId = memberId;
            this.offerId = offerId;
        }
    }
}
