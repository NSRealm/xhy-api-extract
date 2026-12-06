package com.info.service.impl;

import com.info.dao.XhyArticleDao;
import com.info.dao.XhyHomeHeadlineDao;
import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyHomeHeadline;
import com.info.service.HomeHeadlineService;
import com.shy.common.bo.GlobalConfigBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.ChamberClient;
import com.shy.common.event.MemberBatchDeleteEvent;
import com.shy.common.event.MemberDeleteEvent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.DateUtils;
import com.shy.common.util.SequenceUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HomeHeadlineServiceImpl implements HomeHeadlineService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HomeHeadlineServiceImpl.class);
    @Resource
    private XhyHomeHeadlineDao homeHeadlineDao;
    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private ApiClient apiClient;

    @Override
    public Map<String, Object> getHomeHeadlineListByShId(Integer online, Integer shId, int page, int size) {
        XhyPage<XhyHomeHeadlineBo> rsPage = homeHeadlineDao.getPage(shId, online, page, size);
        Map<String, Object> map = new HashMap<>();
        long onlineCount = homeHeadlineDao.getOnlineCount(shId);
        long total = homeHeadlineDao.getTotal(shId);
        map.put("onlineCount", onlineCount);
        map.put("total", total);
        map.put("list", rsPage.getRecords());
        map.put("count", rsPage.getCount());
        return map;
    }

    @Override
    public int addRecord(XhyHomeHeadlineBo record) {
        record.setId(SequenceUtils.getLongSequence());
        if (null == record.getExpiredTime()) {
            record.setExpiredTime(DateUtils.addDay(new Date(), 90));
        }
        if (null == record.getUpline()) {
            record.setUpline(1);
        }
        record.setDeleted(0);
        homeHeadlineDao.save(record);
        return 1;
    }

    @Override
    public int onlineRecord(List<Long> ids, Integer shId, Integer online) {
        return homeHeadlineDao.onlineRecord(ids, shId, online);
    }

    @Override
    public int deleteRecord(List<Long> ids, Integer shId) {
        // 逐个校验归属，避免仅凭 id 删除其他协会头条
        List<XhyHomeHeadline> records = homeHeadlineDao.listByIds(ids);
        AssertUtils.error(records.size() != ids.size() || records.stream().anyMatch(e -> !Objects.equals(e.getShId(), shId)), "头条不存在或无操作权限");
        homeHeadlineDao.removeBatchByIds(ids);
        return 1;
    }

    @Override
    public int updateRecord(XhyHomeHeadlineBo record) {
        XhyHomeHeadlineBo existing = homeHeadlineDao.findById(record.getId());
        // 只允许修改本协会头条
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), record.getShId()), "头条不存在或无操作权限");
        homeHeadlineDao.updateById(record);
        return 1;
    }

    // 过期时间内的所有信息
    @Override
    public List<XhyHomeHeadlineBo> getListForWxHome(Integer shId) {
        return homeHeadlineDao.getListForWxHome(shId);
    }

    @Override
    public void addDonateToHeadline(Integer shId, Integer activityId, String username, String jobName, String money, String note) {
        XhyHomeHeadlineBo head = new XhyHomeHeadlineBo();
        head.addDonateToHeadline(shId, activityId, username, jobName, money, note);
        homeHeadlineDao.save(head);
    }

    @Override
    public int addHeadline(Integer shId, String linkId, String title, int type) {
        XhyHomeHeadlineBo oldRecord = homeHeadlineDao.findByLinkId(shId, linkId, type);
        if (null != oldRecord) {
            return -1;
        }
        XhyHomeHeadlineBo record = new XhyHomeHeadlineBo();
        record.addHeadline(shId, linkId, title, type, 90);
        homeHeadlineDao.save(record);
        return 1;
    }

    @Override
    public void addMemberFee(Integer shId, Long memberId, String money, String username, String jobName, Date joinTime) {
        XhyHomeHeadlineBo record = new XhyHomeHeadlineBo();
        record.addMemberFeeToHeadline(shId, memberId, username, jobName, money, joinTime);
        homeHeadlineDao.save(record);
    }

    @Override
    public XhyHomeHeadlineBo getDetailById(Long id) {
        return homeHeadlineDao.findById(id);
    }

    @Override
    public XhyHomeHeadlineBo getDetailById(Integer shId, Long id) {
        XhyHomeHeadlineBo record = homeHeadlineDao.findById(id);
        // 管理端只允许查看本协会头条
        AssertUtils.error(record == null || !Objects.equals(record.getShId(), shId), "头条不存在或无操作权限");
        return record;
    }

    @Override
    public void deleteByLinkId(String linkId, int type, Integer shId) {
        homeHeadlineDao.deleteByLinkId(linkId, type, shId);
    }

    @Override
    public void updatePublishStatusByLinkId(Integer shId, Integer linkId, int type, Integer publishStatus) {
        homeHeadlineDao.updatePublishStatusByLinkId(shId, linkId, type, publishStatus);
    }

    @Override
    public List<XhyHomeHeadlineBo> getHomeHeadlineByShId(Integer shId) {
        List<XhyHomeHeadlineBo> headlineList = homeHeadlineDao.getListForWxHome(shId);
        GlobalConfigBo chamber = chamberClient.getGlobalConfig(shId);
        String headlineShow = chamber.getHeadlineShow();
        List<Integer> showTypes = Arrays.stream(headlineShow.split(",")).filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
        if (showTypes.contains(4)) {
            showTypes.add(6);
        }
        headlineList.removeIf(e -> !showTypes.contains(e.getType()));
        List<XhyHomeHeadlineBo> newsList = headlineList.stream().filter(e -> e.getType() == 2 && e.getLinkId() != null).collect(Collectors.toList());
        List<XhyHomeHeadlineBo> donateList = headlineList.stream().filter(e -> e.getType() == 3 && e.getLinkId() != null).collect(Collectors.toList());
        if (!newsList.isEmpty()) {
            List<Integer> newsIds = newsList.stream().map(XhyHomeHeadlineBo::getLinkId).map(Integer::parseInt).collect(Collectors.toList());
            List<Integer> noAccessNews = articleDao.getNoAccessNews(newsIds);
            headlineList.removeIf(e -> e.getType() == 2 && noAccessNews.contains(Integer.parseInt(e.getLinkId())));
        }
        if (!donateList.isEmpty()) {
            List<Integer> activityIds = donateList.stream().map(XhyHomeHeadlineBo::getLinkId).map(Integer::parseInt).collect(Collectors.toList());
            List<Integer> noAccessActivity = apiClient.getNoAccessActivity(activityIds);
            headlineList.removeIf(e -> e.getType() == 3 && noAccessActivity.contains(Integer.parseInt(e.getLinkId())));
        }
        return headlineList;
    }

    @EventListener(MemberDeleteEvent.class)
    public void memberDeleted(MemberDeleteEvent event) {
        homeHeadlineDao.deleteByLinkId(event.getMemberId().toString(), 6, event.getShId());
        homeHeadlineDao.deleteByLinkId(event.getMemberId().toString(), 1, event.getShId());
        if (event.getUserId() != null) {
            homeHeadlineDao.deleteByLinkId(event.getUserId().toString(), 4, event.getShId());
        }
    }

    @EventListener(MemberBatchDeleteEvent.class)
    public void memberBatchDeleted(MemberBatchDeleteEvent event) {
        homeHeadlineDao.batchDeleteByLinkId(event.getMemberIds().stream().map(Object::toString).collect(Collectors.toList()), 6, event.getShId());
        homeHeadlineDao.batchDeleteByLinkId(event.getMemberIds().stream().map(Object::toString).collect(Collectors.toList()), 1, event.getShId());
    }
}
