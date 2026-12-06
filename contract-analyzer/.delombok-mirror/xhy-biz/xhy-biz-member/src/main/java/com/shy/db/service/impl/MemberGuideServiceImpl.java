package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.GuideBo;
import com.shy.common.enums.Constants;
import com.shy.common.event.MemberBatchDeleteEvent;
import com.shy.common.event.MemberDeleteEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.vo.HomeModuleItem;
import com.shy.common.vo.SearchResultVO;
import com.shy.common.client.InfoClient;
import com.shy.db.dao.TkMemberGuideMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.HomeModuleItemSupport;
import com.shy.db.vo.WxMemberGuideListItem;
import com.shy.db.vo.WxMemberGuide;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
@Service
public class MemberGuideServiceImpl implements MemberGuideService {

    @Autowired
    private TkMemberGuideMapper memberGuideMapper;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private InfoClient infoClient;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    @Override
    public List<WxMemberGuide> getMemberGuides(Integer shId, Integer type, Integer branchId, Integer page, Integer limit,
                                               Integer online, String username) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        List<Integer> jobIds = null;
        if (type != null) {
            if (type == 1) {
                jobIds = jobService.getJobIdsByLessRoleCode(type, shId, branchId);
            } else {
                jobIds = jobService.getJobIdsByRoleCode(shId, type, branchId);
            }
        }
        PageHelper.startPage(page, limit);
        List<WxMemberGuide> memberGuideList = memberGuideMapper.getWithBranchV2(shId, jobIds, branchId, online, username);
        //会员风采对外展示：已设对外显示名称的会员等级，用其对外名称替换 jobName
        jobService.dealExternalJobName(memberGuideList);
        return memberGuideList;
    }


    @Override
    public TkMemberGuide getDetail(Integer shId, Integer id) {
        // 详情必须按 id + 租户查询，避免跨租户读取会员风采
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (memberGuide == null) {
            throw new ValidateException("会员风采不存在！");
        }
        XhyMember member = memberQueryService.getMemberById(memberGuide.getMemberId());
        if (member == null) {
            throw new ValidateException("未找到会员信息！");
        }
        XhyUser user = userService.getById(member.getUserId());

        memberGuide.setUserName(user.getUsername());
        memberGuide.setMemberType(member.getMemberType());
        memberGuide.setShowType(member.getShowType());
        //会员风采详情对外展示：已设对外显示名称的会员等级，用其对外名称；职务缺失时回退会员原职务名
        String externalJobName = jobService.dealExternalJobName(member.getId());
        memberGuide.setJobName(externalJobName == null ? member.getJobName() : externalJobName);
        memberGuide.setCompanyJob(user.getCompanyJob());
        memberGuide.setCompanyName(user.getCompanyName());
        memberGuide.setSocialDuty(user.getSocialDuty());
        memberGuide.setUserId(user.getId());
        if (memberGuide.getContentStyle() == 3 || member.getMemberType() == 2) {
            XhyCompany company = companyService.findById(member.getCompanyId(), true);
            memberGuide.setMemberIntroduction(member.getMemberIntroduction());
            memberGuide.setCompanyProduct(company == null ? null : company.getCompanyProduct());
            memberGuide.setCompanyBrief(company == null ? null : company.getCompanyBrief());
            if (member.getMemberType() == 2) {
                AssertUtils.error(company == null, "会员单位不存在！");
                memberGuide.setCompanyName(company.getCompanyName());
            }
        }

        return memberGuide;
    }

    @Override
    public TkMemberGuide getByMemberId(Long memberId, Integer shId, Integer publishStatus) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        if (publishStatus != null) {
            criteria.andEqualTo("publishStatus", publishStatus);
        }
        TkMemberGuide memberGuide = memberGuideMapper.selectByExampleLimitOne(example);
        if (memberGuide == null) {
            return null;
        }
        XhyMember member = memberQueryService.getMemberById(memberId);

        memberGuide.setMemberType(member.getMemberType());
        memberGuide.setJobName(member.getJobName());

        XhyUser user = userService.getById(member.getUserId());
        if (user != null) {
            memberGuide.setCompanyName(user.getCompanyName());
            memberGuide.setCompanyJob(user.getCompanyJob());
            memberGuide.setUserName(user.getUsername());
        }

        return memberGuide;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer id) {
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKey(id);
        if (null == memberGuide) {
            throw new ValidateException("未找到风采信息！");
        }

        Integer orderSort = memberGuide.getSortOrder();
        memberGuide.setDeleted(1);
        memberGuideMapper.updateByPrimaryKeySelective(memberGuide);

        memberGuideMapper.updateDeleteSort(memberGuide.getShId(), orderSort, memberGuide.getBranchId());
        infoClient.deleteByArticleId(id, 12);

        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + memberGuide.getShId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer id, Integer shId) {
        // 删除前按 id + 租户确认归属
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (memberGuide == null) {
            throw new ValidateException("会员风采不存在！");
        }
        delete(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long insert(TkMemberGuide guide) {
        if (null == guide.getPublishTime()) {
            guide.setPublishTime(new Date());
        }
        XhyMember member = memberQueryService.getMemberById(guide.getMemberId());
        guide.setBranchId(member.getBranchId());
        //维护总排序号
        int sort = getMaxSortByJobId(guide.getShId(), guide.getJobId(), guide.getBranchId());
        guide.setSortOrder(sort + 1);

        memberGuideMapper.updateSortForAdd(guide.getShId(), guide.getSortOrder(), member.getBranchId());

        memberGuideMapper.insertSelective(guide);
        //官网导航缓存实际 key 带 siteId(PC_WEB_NAVIGATION:{shId}:{siteId})，必须按前缀批量删除
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + guide.getShId() + ":");
        if (guide.getPublishStatus() == 1) {
            redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId());
        }

        return guide.getMemberId();
    }

    private int getMaxSortByJobId(Integer shId, Integer jobId, Integer branchId) {
        TKJob job = jobService.findById(jobId);
        return memberGuideMapper.getMaxSortByJob(shId, job.getSortOrder(), branchId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TkMemberGuide guide) {
        memberGuideMapper.updateByPrimaryKeySelective(guide);
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TkMemberGuide guide, Integer shId) {
        // 修改前按 id + 租户确认归属
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(guide.getId(), shId);
        if (memberGuide == null) {
            throw new ValidateException("会员风采不存在！");
        }
        guide.setShId(shId);
        update(guide);
    }

    @Override
    public List<GuideBo> selectListByJobId(Integer shId, Integer jobId) {
        return memberGuideMapper.selectListByJobId(shId, jobId);
    }

    @EventListener({MemberDeleteEvent.class})
    public void deleteByMemberId(MemberDeleteEvent event) {
        Integer id = memberGuideMapper.getIdByMemberId(event.getMemberId());
        if (id != null) {
            delete(id);
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + event.getShId());
    }

    @EventListener(MemberBatchDeleteEvent.class)
    public void deleteByMemberIds(MemberBatchDeleteEvent event) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        example.or().andEqualTo("shId", event.getShId()).andIn("memberId", event.getMemberIds()).andEqualTo("deleted", 0);
        example.selectProperties("id");
        List<TkMemberGuide> guides = memberGuideMapper.selectByExample(example);
        for (TkMemberGuide guide : guides) {
            delete(guide.getId());
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + event.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(Integer id, Integer sortOrder, Integer branchId) {
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKey(id);
        if (memberGuide == null) {
            throw new ValidateException("未找到风采信息！");
        }

        Integer oldSortOrder = memberGuide.getSortOrder();
        //维护总排序号
        if (!sortOrder.equals(oldSortOrder)) {
            //校验排序号合法性
            checkSort(memberGuide.getShId(), branchId, sortOrder);

            memberGuideMapper.updateDeleteSort(memberGuide.getShId(), oldSortOrder, memberGuide.getBranchId());
            memberGuideMapper.updateSortForAdd(memberGuide.getShId(), sortOrder, memberGuide.getBranchId());
            memberGuide.setSortOrder(sortOrder);
            memberGuideMapper.updateByPrimaryKeySelective(memberGuide);
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + memberGuide.getShId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(Integer id, Integer sortOrder, Integer branchId, Integer shId) {
        // 排序前按 id + 租户确认归属
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (memberGuide == null) {
            throw new ValidateException("会员风采不存在！");
        }
        updateSort(id, sortOrder, branchId);
    }

    private void checkSort(Integer shId, Integer branchId, Integer sortOrder) {
        int mgCount = getMgCount(shId, branchId);
        if (mgCount < sortOrder) {
            throw new ValidateException("输入的排序号不能大于风采总数:" + mgCount);
        }
    }

    private int getMgCount(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        example.or().andEqualTo("shId", shId).andEqualTo("branchId", branchId)
                .andEqualTo("deleted", 0);
        return memberGuideMapper.selectCountByExample(example);
    }

    @Override
    public List<Integer> getMemberTabs(Integer shId) {
        List<Integer> result = new ArrayList<>();

        List<Integer> jobIds = jobService.getJobIdsByLessRoleCode(1, shId, 0);
        PageHelper.startPage(1, 1, false);
        List<WxMemberGuide> list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
        if (!list.isEmpty()) {
            result.add(1);
        }
        PageHelper.clearPage();

        jobIds = jobService.getJobIdsByRoleCode(shId, 2, 0);
        PageHelper.startPage(1, 1, false);
        list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
        if (!list.isEmpty()) {
            result.add(2);
        }
        PageHelper.clearPage();

        jobIds = jobService.getJobIdsByRoleCode(shId, 3, 0);
        PageHelper.startPage(1, 1, false);
        list = jobIds.isEmpty() ? new ArrayList<>() : memberGuideMapper.getListByJobIds(shId, jobIds);
        if (!list.isEmpty()) {
            result.add(3);
        }
        return result;
    }

    @Override
    public void recoverByMemberId(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId);
        example.setOrderByClause("id desc");
        TkMemberGuide memberGuide = memberGuideMapper.selectByExampleLimitOne(example);
        if (memberGuide != null) {
            memberGuide.setDeleted(0);
            memberGuideMapper.updateSortForAdd(shId, memberGuide.getSortOrder(), memberGuide.getBranchId());
            memberGuideMapper.updateByPrimaryKeySelective(memberGuide);
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int online(Integer id, Integer online) {
        infoClient.updatePublishStatusByArticleId(id, 12, online);

        TkMemberGuide guide = memberGuideMapper.selectByPrimaryKey(id);
        guide.setPublishStatus(online);
        memberGuideMapper.updateByPrimaryKeySelective(guide);
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + guide.getShId());

        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int online(Integer id, Integer online, Integer shId) {
        // 上下线前按 id + 租户确认归属，避免跨租户发布/下线
        TkMemberGuide memberGuide = memberGuideMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (memberGuide == null) {
            throw new ValidateException("会员风采不存在！");
        }
        return online(id, online);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateMemberGuide(Integer shId, Integer branchId, Integer jobId) {
        List<XhyMember> xhyMembers = memberQueryService.getByShIdAndBranchId(shId, branchId, jobId);
        List<WxMemberGuide> exists = memberGuideMapper.getWithBranchV2(shId, null, branchId, null, null);

        //校验是否都有风采
        List<Long> existMemberIds = exists.stream().filter(Objects::nonNull).map(WxMemberGuide::getMemberId)
                .filter(e -> e != null && e > 0).collect(Collectors.toList());
        xhyMembers.removeIf(e -> existMemberIds.contains(e.getId()));

        if (xhyMembers.isEmpty()) {
            return;
        }
        List<Long> companyIds = xhyMembers.stream().map(XhyMember::getCompanyId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> userIds = xhyMembers.stream().map(XhyMember::getUserId).filter(Objects::nonNull).collect(Collectors.toList());

        List<XhyUser> xhyUsers = userService.getListByIds(userIds);
        Map<Long, XhyUser> userMap = xhyUsers.stream().filter(Objects::nonNull).collect(Collectors.toMap(XhyUser::getId, e -> e));
        List<XhyCompany> companyList = companyService.findByIds(companyIds);
        Map<Long, XhyCompany> companyMap = companyList.stream().filter(Objects::nonNull).collect(Collectors.toMap(XhyCompany::getId, e -> e));

        Map<Integer, List<XhyMember>> memberMapByJobId = xhyMembers.stream().filter(e -> e != null && e.getJobId() != null)
                .collect(Collectors.groupingBy(XhyMember::getJobId));

        if (jobId != null) {
            List<XhyMember> memberList = memberMapByJobId.get(jobId);
            if (memberList != null && !memberList.isEmpty()) {
                insertMemberGuide(shId, branchId, userMap, companyMap, jobId, memberList);
            }
        } else {
            memberMapByJobId.forEach((job, members) -> {
                if (members != null && !members.isEmpty()) {
                    insertMemberGuide(shId, branchId, userMap, companyMap, job, members);
                }
            });
        }
    }

    private void insertMemberGuide(Integer shId, Integer branchId, Map<Long, XhyUser> userMap, Map<Long, XhyCompany> companyMap,
                                   Integer jobId, List<XhyMember> members) {
        List<TkMemberGuide> list = new ArrayList<>();
        int maxSortByJobId = getMaxSortByJobId(shId, jobId, branchId);
        AtomicInteger sort = new AtomicInteger(maxSortByJobId);
        for (XhyMember xhyMember : members) {
            Long memberId = xhyMember.getId();
            Long userId = xhyMember.getUserId();
            XhyUser user = userMap.get(userId);
            TkMemberGuide memberGuide = new TkMemberGuide();
            Long companyId = xhyMember.getCompanyId();

            XhyCompany company = companyMap.get(companyId);

            if (xhyMember.getMemberType() == 1 && user == null) {
                throw new ValidateException("个人会员信息有误，请检查是否每个会员都有人员信息");
            }
            if (xhyMember.getMemberType() == 2 && company == null) {
                throw new ValidateException("单位会员信息有误，请检查是否每个会员都有单位信息");
            }

            if (company != null) {
                BeanUtils.copyProperties(company, memberGuide);
            }
            if (user != null) {
                BeanUtils.copyProperties(user, memberGuide);
            }
            BeanUtils.copyProperties(xhyMember, memberGuide);

            int showType = xhyMember.getShowType() == null ? 1 : xhyMember.getShowType();
            memberGuide.setThumbImg(xhyMember.getMemberType() == 1 ? (user == null ? "" : user.getIdPhoto()) :
                    showType == 1 ? (user == null ? "" : user.getIdPhoto()) :
                            (company == null ? "" : company.getLogoPic()));
            memberGuide.setSortOrder(sort.incrementAndGet());
            memberGuide.setId(null);
            memberGuide.setMemberId(memberId);
            //自动生成的会员风采属于标准模板
            memberGuide.setContentStyle(3);
            memberGuide.setPublishStatus(0);
            Date now = new Date();
            memberGuide.setCreateTime(now);
            memberGuide.setUpdateTime(now);
            memberGuide.setPublishTime(now);
            memberGuide.setBranchId(branchId);
            memberGuide.setDeleted(0);
            list.add(memberGuide);
        }
        if (!list.isEmpty()) {
            //维护排序号
            memberGuideMapper.updateSort(shId, maxSortByJobId, list.size(), branchId);
            memberGuideMapper.batchInsertSelective(list);
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
    }

    @Override
    public void sortOrderSorts(Integer shId) {
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, false);
        for (Map.Entry<Integer, String> entry : branchMap.entrySet()) {
            List<WxMemberGuide> list = memberGuideMapper.getWithBranchV2(shId, null, entry.getKey(), null, null);
            if (!list.isEmpty()) {
                AtomicInteger sort = new AtomicInteger(1);
                List<TkMemberGuide> guideList = list.stream().map(e -> {
                    TkMemberGuide memberGuide = new TkMemberGuide();
                    memberGuide.setId(e.getId());
                    memberGuide.setSortOrder(sort.getAndIncrement());
                    return memberGuide;
                }).collect(Collectors.toList());
                memberGuideMapper.batchUpdateSelective(guideList);
            }
        }
        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
    }

    @Override
    public Map<String, Object> getMemberGuidesByJobId(Integer shId, Integer jobId, Integer branchId, Integer page, Integer size, Integer memberType) {
        String cacheKey = Constants.PC_MEMBER_GUIDE + shId  + ":" + memberType + ":" + jobId + ":" + branchId + ":" + page + ":" + size;
        Map<String, Object> map = new HashMap<>();

        if (redisUtil.hHasKey(cacheKey, "list")) {
            map.put("list", redisUtil.hget(cacheKey, "list"));
            map.put("total", redisUtil.hget(cacheKey, "total"));
            redisUtil.expire(cacheKey, 300);

            return map;
        }

        PageHelper.startPage(page, size);
        List<WxMemberGuide> guideList = memberGuideMapper.getMemberGuidesByJobId(shId, jobId, branchId, memberType);
        int total = (int) PageInfo.of(guideList).getTotal();
        //会员风采对外展示：已设对外显示名称的会员等级，用其对外名称替换 jobName
        jobService.dealExternalJobName(guideList);
        List<HomeModuleItem> itemList = HomeModuleItemSupport.fromMemberGuides(guideList);
        map.put("total", total);
        map.put("list", itemList);

        redisUtil.hset(cacheKey, "list", itemList);
        redisUtil.hset(cacheKey, "total", total);
        redisUtil.expire(cacheKey, 300);

        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchPublish(Integer shId, List<Integer> ids, Boolean publishStatus) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        example.and().andIn("id", ids).andEqualTo("shId", shId);
        TkMemberGuide memberGuide = new TkMemberGuide();
        memberGuide.setPublishStatus(publishStatus ? 1 : 0);
        memberGuide.setUpdateTime(new Date());
        memberGuideMapper.updateByExampleSelective(memberGuide, example);

        infoClient.batchUpdatePublishStatusByArticleIds(ids, 12, publishStatus ? 1 : 0);

        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(Integer shId, List<Integer> ids) {
        ZPExample example = new ZPExample(TkMemberGuide.class);
        example.and().andIn("id", ids).andEqualTo("shId", shId);
        TkMemberGuide memberGuide = new TkMemberGuide();
        memberGuide.setDeleted(1);
        memberGuide.setUpdateTime(new Date());
        memberGuideMapper.updateByExampleSelective(memberGuide, example);

        infoClient.batchDeleteByArticleId(ids, 12);

        redisUtil.batchDel(Constants.PC_MEMBER_GUIDE + shId);
    }

    @Override
    public List<SearchResultVO> searchTitle(Integer shId, String keyword) {
        return memberGuideMapper.searchTitle(shId, keyword);
    }

    @Override
    public List<ZpRole> getDataRoles(Integer shId, Integer branchId) {
        return memberGuideMapper.getDataRoles(shId, branchId);
    }

    @Override
    public Map<String, Object> getMemberGuidesByRoleCode(Integer shId, Integer roleCode, Integer branchId, Integer page, Integer limit, String keyword, Integer jobId, Boolean pcWeb) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        List<Integer> jobIds = null;
        if (jobId != null && jobId != 0) {
            jobIds = Collections.singletonList(jobId);
        } else if (roleCode != null && roleCode != 0) {
            jobIds = jobService.getJobIdsByRoleCode(shId, roleCode, branchId);
            if (CollUtil.isEmpty(jobIds)) {
                Map<String, Object> empty = new HashMap<>(2);
                empty.put("list", Collections.emptyList());
                empty.put("total", 0);
                return empty;
            }
        }
        // jobIds == null：未传参、或「全部」(roleCode/jobId 为 0)，不按职务过滤
        PageHelper.startPage(page, limit);
        List<WxMemberGuide> memberGuideList = memberGuideMapper.getWithBranchV2(shId, jobIds, branchId, 1, keyword);
        //会员风采对外展示：已设对外显示名称的会员等级，用其对外名称替换 jobName
        jobService.dealExternalJobName(memberGuideList);
        Map<String, Object> map = new HashMap<>();
        map.put("list", Boolean.TRUE.equals(pcWeb) ? HomeModuleItemSupport.fromMemberGuides(memberGuideList) : toWxMemberGuideListItems(memberGuideList));
        map.put("total", ((int) PageInfo.of(memberGuideList).getTotal()));
        return map;
    }

    private List<WxMemberGuideListItem> toWxMemberGuideListItems(List<WxMemberGuide> memberGuideList) {
        return memberGuideList.stream().map(this::toWxMemberGuideListItem).collect(Collectors.toList());
    }

    private WxMemberGuideListItem toWxMemberGuideListItem(WxMemberGuide memberGuide) {
        WxMemberGuideListItem item = new WxMemberGuideListItem();
        item.setId(memberGuide.getId().longValue());
        item.setCategorySn(memberGuide.getJobId());
        item.setParentSn(memberGuide.getCategorySn());
        item.setTitle(memberGuide.getShowType() == 1 ? memberGuide.getUserName() : memberGuide.getCompanyName());
        item.setSubTitle(reviseJobName(memberGuide));
        item.setForeword(memberGuide.getShowType() == 1 ? memberGuide.getCompanyName() + " " + memberGuide.getCompanyJob() : "");
        item.setThumbImg(memberGuide.getThumbImg());
        item.setUserName(memberGuide.getUserName());
        item.setCompanyName(memberGuide.getCompanyName());
        item.setCompanyJob(memberGuide.getCompanyJob());
        item.setJobName(memberGuide.getJobName());
        item.setOwnAvatar(memberGuide.getOwnAvatar());
        item.setShowType(memberGuide.getShowType());
        item.setMemberId(memberGuide.getMemberId());
        item.setUserId(memberGuide.getUserId());
        item.setContentStyle(memberGuide.getContentStyle());
        item.setSnapshot(memberGuide.getSnapshot());
        item.setMemberType(memberGuide.getMemberType());
        return item;
    }

    private String reviseJobName(WxMemberGuide memberGuide) {
        return com.shy.db.bo.JobNameFormatUtil.reviseJobName(memberGuide.getJobName(), memberGuide.getShowType());
    }

    @Override
    public List<TKJob> getDataJobs(Integer shId, Integer branchId) {
        //会员风采 tab 对外展示：已设对外显示名称的职务用其对外名展示
        return jobService.fillExternalDisplayJobName(memberGuideMapper.getDataJobs(shId, branchId));
    }

}
