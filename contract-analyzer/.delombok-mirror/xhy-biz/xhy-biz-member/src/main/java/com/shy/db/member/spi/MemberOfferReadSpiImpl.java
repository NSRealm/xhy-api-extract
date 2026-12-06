package com.shy.db.member.spi;

import com.shy.common.bo.MemberOfferBo;
import com.shy.db.dao.TKJobMapper;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.JobService;
import com.shy.db.spi.offer.MemberOfferReadSpi;
import com.shy.db.spi.offer.OfferBranchJobBo;
import com.shy.db.spi.offer.OfferJobBo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberOfferReadSpiImpl implements MemberOfferReadSpi {

    @Autowired
    private XhyMemberOfferMapper xhyMemberOfferMapper;
    @Autowired
    private JobService jobService;
    @Autowired
    private TKJobMapper jobMapper;

    @Override
    public List<MemberOfferBo> getByIds(Integer shId, List<Long> offerIds) {
        if (shId == null || offerIds == null || offerIds.isEmpty()) {
            return Collections.emptyList();
        }
        Example example = new Example(XhyMemberOffer.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andIn("id", offerIds)
                .andEqualTo("deleted", false);
        List<XhyMemberOffer> offers = xhyMemberOfferMapper.selectByExample(example);
        if (offers == null || offers.isEmpty()) {
            return Collections.emptyList();
        }
        return offers.stream().map(this::toBo).collect(Collectors.toList());
    }

    @Override
    public Map<Long, String> getHighestOfferJobNameByUserIds(Integer shId, List<Long> userIds) {
        if (shId == null || userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Example example = new Example(XhyMemberOffer.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andIn("userId", userIds)
                .andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", false);
        List<XhyMemberOffer> offers = xhyMemberOfferMapper.selectByExample(example);
        if (offers == null || offers.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Integer> jobIds = offers.stream().map(XhyMemberOffer::getJobId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, TKJob> jobMap = jobService.getByIds(jobIds);
        Map<Long, XhyMemberOffer> highest = new HashMap<>();
        for (XhyMemberOffer offer : offers) {
            if (offer.getUserId() == null || offer.getJobId() == null) {
                continue;
            }
            highest.merge(offer.getUserId(), offer, (a, b) -> compareOfferRank(a, b, jobMap) <= 0 ? a : b);
        }
        Map<Long, String> result = new HashMap<>(highest.size());
        highest.forEach((userId, offer) -> {
            String name = displayJobName(jobMap.get(offer.getJobId()));
            if (StringUtils.isNotBlank(name)) {
                result.put(userId, name);
            }
        });
        return result;
    }

    private static int compareOfferRank(XhyMemberOffer left, XhyMemberOffer right, Map<Integer, TKJob> jobMap) {
        int role = Integer.compare(jobRole(jobMap.get(left.getJobId())), jobRole(jobMap.get(right.getJobId())));
        if (role != 0) {
            return role;
        }
        int sort = Integer.compare(jobSort(jobMap.get(left.getJobId())), jobSort(jobMap.get(right.getJobId())));
        if (sort != 0) {
            return sort;
        }
        return Integer.compare(left.getJobId(), right.getJobId());
    }

    private static int jobRole(TKJob job) {
        return job == null || job.getRoleCode() == null ? Integer.MAX_VALUE : job.getRoleCode();
    }

    private static int jobSort(TKJob job) {
        return job == null || job.getSortOrder() == null ? Integer.MAX_VALUE : job.getSortOrder();
    }

    private static String displayJobName(TKJob job) {
        if (job == null) {
            return "";
        }
        return StringUtils.isNotBlank(job.getExternalDisplayName()) ? job.getExternalDisplayName() : job.getJobName();
    }

    private MemberOfferBo toBo(XhyMemberOffer offer) {
        MemberOfferBo bo = new MemberOfferBo();
        BeanUtils.copyProperties(offer, bo);
        return bo;
    }

    @Override
    public List<OfferJobBo> listOfferJobs(Integer shId, Integer branchType) {
        if (shId == null) {
            return Collections.emptyList();
        }
        // type=2 是任职职务；禁用(1)的不给选，避免配出永远无人可审的节点（禁用判断放 Java，避免拼原生 SQL）
        Example example = new Example(TKJob.class);
        Example.Criteria criteria = example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("type", 2)
                .andEqualTo("deleted", 0);
        // 任职职务全库只有一套（branch_id 恒为 0），靠 branch_type 分档：1=总会/理事会、2=专委会
        if (branchType != null) {
            criteria.andEqualTo("branchType", branchType);
        }
        example.orderBy("sortOrder").asc();
        List<TKJob> jobs = jobMapper.selectByExample(example);
        if (jobs == null || jobs.isEmpty()) {
            return Collections.emptyList();
        }
        List<OfferJobBo> result = new ArrayList<>(jobs.size());
        for (TKJob job : jobs) {
            if (job.getForbidden() != null && job.getForbidden() == 1) {
                continue;
            }
            OfferJobBo bo = new OfferJobBo();
            bo.setJobId(job.getId());
            bo.setJobName(StringUtils.isNotBlank(job.getExternalDisplayName())
                    ? job.getExternalDisplayName() : job.getJobName());
            bo.setBranchType(job.getBranchType());
            result.add(bo);
        }
        return result;
    }

    @Override
    public List<Long> getOfferUserIdsByBranchAndJob(Integer shId, Integer branchId, Long jobId) {
        // branchId=0 是有效值：表示总会/理事会档的职务（见任职记录的 branch_id 口径），只有负数才是脏数据
        if (shId == null || branchId == null || branchId < 0 || jobId == null || jobId <= 0) {
            return Collections.emptyList();
        }
        List<XhyMemberOffer> offers = selectActiveOffers(shId, null, branchId, jobId.intValue());
        if (offers.isEmpty()) {
            return Collections.emptyList();
        }
        return offers.stream()
                .map(XhyMemberOffer::getUserId)
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<OfferBranchJobBo> listActiveOfferBranchJobsByUserId(Integer shId, Long userId) {
        if (shId == null || userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        List<XhyMemberOffer> offers = selectActiveOffers(shId, userId, null, null);
        if (offers.isEmpty()) {
            return Collections.emptyList();
        }
        // 同一(机构,职务)可能有多条历史任职，待办匹配只关心组合本身，去重后再传给 SQL。
        // 机构 id 收 0（总会/理事会档）：待办 SQL 用 (operate_user, operate_user_id) 元组匹配，0 也是合法那一档。
        Map<String, OfferBranchJobBo> distinct = new LinkedHashMap<>();
        for (XhyMemberOffer offer : offers) {
            if (offer.getBranchId() == null || offer.getBranchId() < 0
                    || offer.getJobId() == null || offer.getJobId() <= 0) {
                continue;
            }
            String key = offer.getBranchId() + ":" + offer.getJobId();
            if (distinct.containsKey(key)) {
                continue;
            }
            OfferBranchJobBo pair = new OfferBranchJobBo();
            pair.setBranchId(offer.getBranchId().longValue());
            pair.setJobId(offer.getJobId().longValue());
            distinct.put(key, pair);
        }
        return new ArrayList<>(distinct.values());
    }

    /**
     * 查在任任职。到期过滤放在 Java 侧：Oracle/MySQL 的 NULL 比较语义不同，
     * 用 andCondition 拼时间判断容易在 `expire_time is null` 这条上踩坑。
     */
    private List<XhyMemberOffer> selectActiveOffers(Integer shId, Long userId, Integer branchId, Integer jobId) {
        Example example = new Example(XhyMemberOffer.class);
        Example.Criteria criteria = example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("offerStatus", 1)
                .andEqualTo("deleted", false);
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        if (branchId != null) {
            criteria.andEqualTo("branchId", branchId);
        }
        if (jobId != null) {
            criteria.andEqualTo("jobId", jobId);
        }
        List<XhyMemberOffer> offers = xhyMemberOfferMapper.selectByExample(example);
        if (offers == null || offers.isEmpty()) {
            return Collections.emptyList();
        }
        Date now = new Date();
        return offers.stream()
                .filter(offer -> offer.getExpireTime() == null || !offer.getExpireTime().before(now))
                .collect(Collectors.toList());
    }
}
