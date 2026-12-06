package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpHonestyAssessIndicatorMapper;
import com.shy.db.dao.ZpHonestyAssessRecordMapper;
import com.shy.db.dao.ZpHonestyAssessResultMapper;
import com.shy.db.dao.ZpHonestyIndicatorScoreMapper;
import com.shy.db.dto.HonestyUserScoreDto;
import com.shy.db.entity.*;
import com.shy.db.service.HonestyAssessService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/17
 */
@Service
public class HonestyAssessServiceImpl implements HonestyAssessService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ZpHonestyAssessRecordMapper assessRecordMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private ZpHonestyAssessIndicatorMapper indicatorMapper;
    @Autowired
    private ZpHonestyAssessResultMapper resultMapper;
    @Autowired
    private ZpHonestyIndicatorScoreMapper scoreMapper;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;

    @Override
    public Map<String, Object> getAssessRecords(Integer shId, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpHonestyAssessRecord.class);
        example.or().andEqualTo("shId", shId);
        example.setOrderByClause("create_time desc");
        PageHelper.startPage(page, size);
        List<ZpHonestyAssessRecord> list = assessRecordMapper.selectByExample(example);

        List<ZpHonestyAssessRecordVo> voList = new ArrayList<>(list.size());
        for (ZpHonestyAssessRecord assessRecord : list) {
            ZpHonestyAssessRecordVo recordVo = new ZpHonestyAssessRecordVo();
            BeanUtils.copyProperties(assessRecord, recordVo);
            voList.add(recordVo);
        }

        List<HonestyScore> scores = resultMapper.getScoreByShId(shId);
        if (scores != null) {
            Map<Integer, HonestyScore> scoreMap = scores.stream().collect(Collectors.toMap(HonestyScore::getRecordId, e -> e));
            for (ZpHonestyAssessRecordVo assessRecord : voList) {
                HonestyScore score = scoreMap.getOrDefault(assessRecord.getId(), new HonestyScore());
                assessRecord.setAvgScore(score.getAvgScore() == null ? BigDecimal.ZERO : score.getAvgScore().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
                assessRecord.setMaxScore(score.getMaxScore() == null ? BigDecimal.ZERO : score.getMaxScore().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
                assessRecord.setMinScore(score.getMinScore() == null ? BigDecimal.ZERO : score.getMinScore().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
            }
        }
        HashMap<String, Object> vo = Maps.newHashMap();
        vo.put("total", ((int) PageInfo.of(list).getTotal()));
        vo.put("list", voList);
        return vo;
    }

    @Override
    public Map<String, Object> getAssessResults(Integer recordId, Integer page, Integer size, Integer shId) {
        ZpHonestyAssessRecord record = requireRecord(recordId, shId);
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("assess", record);

        PageHelper.startPage(page, size);
        List<ZpHonestyAssessResult> resultList = getResultsByRecordId(recordId, record.getShId());

        if (resultList == null || resultList.isEmpty()) {
            return map;
        }

        List<ZpHonestyAssessResultVo> voList = resultList.stream().map(e -> {
            ZpHonestyAssessResultVo resultVo = new ZpHonestyAssessResultVo();
            BeanUtils.copyProperties(e, resultVo);
            resultVo.setScore(e.getScore() == null ? BigDecimal.ZERO : e.getScore().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN));
            return resultVo;
        }).collect(Collectors.toList());

        List<Long> memberIds = voList.stream().map(ZpHonestyAssessResultVo::getUserId).collect(Collectors.toList());
        List<XhyMember> memberList = memberService.getByMemberIds(memberIds);
        Map<Long, XhyMember> memberMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, e ->e));
        List<Long> userIds = memberList.stream().map(XhyMember::getUserId).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);

        for (ZpHonestyAssessResultVo assessResultVo : voList) {
            XhyMember member = memberMap.get(assessResultVo.getUserId());
            XhyUser user = userMap.getOrDefault(member.getUserId(),new XhyUser());
            assessResultVo.setCompany(user.getCompanyName());
            assessResultVo.setUsername(user.getUsername());
            assessResultVo.setJobName(member.getJobName());
        }
        map.put("total", ((int) PageInfo.of(resultList).getTotal()));
        map.put("list", voList);

        return map;
    }

    private List<ZpHonestyAssessResult> getResultsByRecordId(Integer recordId, Integer shId) {
        ZpHonestyAssessResult result = new ZpHonestyAssessResult();
        result.setShId(shId);
        result.setDeleted(false);
        result.setRecordId(recordId);
        return resultMapper.select(result);
    }

    @Override
    public Map<String, Object> getPartakeMembers(Integer shId, Boolean partake, String key, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        long start = System.currentTimeMillis();
        List<HonestyMember> userList = memberService.getListByShIdAndPartake(shId, partake, key);
        logger.info("联表查询会员信息耗时：{}ms", System.currentTimeMillis() - start);
        int num = (int) PageInfo.of(userList).getTotal();

        int total = memberService.getMemberCount(shId, null);

        HashMap<String, Object> map = Maps.newHashMap();
        map.put("num", num);
        map.put("list", userList);
        map.put("total", total);
        return map;
    }

    @Override
    public Map<String, Object> getIndicators(Integer shId, Integer level, Integer parentId, Boolean enabled) {
        HashMap<String, Object> map = Maps.newHashMap();

        List<ZpHonestyAssessIndicator> indicatorList = getIndByShIdAndLevel(shId, level, enabled);

        if (level == 1) {
            map.put("list", indicatorList);
            return map;
        }
        if (level == 2) {
            List<ZpHonestyAssessIndicator> listV2 = indicatorList.stream().filter(e -> e.getParentId().equals(parentId)).collect(Collectors.toList());
            map.put("list", listV2);
            return map;
        }

        if (indicatorList != null && !indicatorList.isEmpty()) {
            List<ZpHonestyAssessIndicator> indicatorList2 = getIndByShIdAndLevel(shId, 2, enabled);
            Map<Integer, ZpHonestyAssessIndicator> level2Map = indicatorList2.stream().collect(Collectors.toMap(ZpHonestyAssessIndicator::getId, e -> e));

            List<ZpHonestyAssessIndicator> indicatorList1 = getIndByShIdAndLevel(shId, 1, enabled);
            Map<Integer, ZpHonestyAssessIndicator> level1Map = indicatorList1.stream().collect(Collectors.toMap(ZpHonestyAssessIndicator::getId, e -> e));

            ArrayList<HonestyIndicatorVo> list = Lists.newArrayList();
            for (ZpHonestyAssessIndicator indicator : indicatorList) {
                HonestyIndicatorVo vo = new HonestyIndicatorVo();
                ZpHonestyAssessIndicator level2 = level2Map.get(indicator.getParentId());
                ZpHonestyAssessIndicator level1 = level1Map.get(level2.getParentId());
                BeanUtils.copyProperties(indicator, vo);
                vo.setLevel2Id(level2.getId());
                vo.setLevel2(level2.getIndicator());
                vo.setLevel1(level1.getIndicator());
                list.add(vo);
            }
            List<HonestyIndicatorVo> voList = list.stream().sorted(Comparator.comparingInt(HonestyIndicatorVo::getLevel2Id)).collect(Collectors.toList());
            map.put("list", voList);
            map.put("total", voList.size());
            map.put("enableCount", voList.stream().filter(HonestyIndicatorVo::getEnabled).count());
        }

        return map;
    }

    private List<ZpHonestyAssessIndicator> getIndByShIdAndLevel(Integer shId, Integer level, Boolean enabled) {
        ZpHonestyAssessIndicator record = new ZpHonestyAssessIndicator();
        record.setDeleted(false);
        record.setShId(shId);
        record.setLevel(level);
        if (enabled) {
            record.setEnabled(enabled);
        }
        return indicatorMapper.select(record);
    }

    @Override
    public void addIndicator(ZpHonestyAssessIndicator indicator, Integer shId) {
        // 上级指标必须属于当前租户，避免把别家指标挂到本租户下
        if (indicator.getParentId() != null && indicator.getParentId() > 0
                && indicatorMapper.selectByPrimaryKeyWithTenant(indicator.getParentId(), shId) == null) {
            throw new ValidateException("上级指标不存在！");
        }
        indicator.setShId(shId);
        indicator.setCreateTime(new Date());
        indicator.setUpdateTime(new Date());
        indicatorMapper.insertSelective(indicator);
    }

    @Override
    public Map<String, Object> assessUsers(Integer shId, Integer recordId) {
        // 带 recordId 时先确认评审记录属于当前租户
        if (recordId != null) {
            requireRecord(recordId, shId);
        }
        HashMap<String, Object> map = Maps.newHashMap();
        List<HonestyMember> memberList = memberService.getListByShIdAndPartake(shId, true, null);
        if (recordId == null) {
            ZpHonestyAssessRecord record = new ZpHonestyAssessRecord();
            record.setShId(shId);
            record.setPartakeNum(memberService.getMemberCount(shId, true));
            record.setNoAssessNum(record.getPartakeNum());
            record.setFinished(false);
            record.setCreateTime(new Date());
            record.setUpdateTime(new Date());

            assessRecordMapper.insertSelective(record);

            map.put("recordId", record.getId());
            map.put("index", 0);
        } else {
            List<ZpHonestyAssessResult> resultList = getResultsByRecordId(recordId, shId);
            Set<Long> userIds = resultList.stream().map(ZpHonestyAssessResult::getUserId).collect(Collectors.toSet());

            int index = 0;
            boolean first = true;
            for (int i = 0; i < memberList.size(); i++) {
                HonestyMember member = memberList.get(i);
                if (userIds.contains(member.getId())) {
                    member.setAssessed(true);
                } else if (first) {
                    index = i;
                    first = false;
                }
            }
            map.put("index", index);
        }
        map.put("total", memberList.size());
        map.put("memberList", memberList);

        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userPartake(Integer shId, List<Long> userIds, Boolean partake) {
        List<ZpHonestyAssessRecord> unfinishedRecord = getUnfinishedRecord(shId);
        if (!unfinishedRecord.isEmpty()) {
            if (partake) {
                //有会员加入公约，改变评审中的参与人数和未评审人数
                for (ZpHonestyAssessRecord record : unfinishedRecord) {
                    record.setPartakeNum(userIds.size() + record.getPartakeNum());
                    record.setNoAssessNum(record.getNoAssessNum() + userIds.size());
                }
            } else {
                //有会员退出公约，查看会员是否有进行中的评审，有的话逻辑删除
                List<Integer> recordIds = unfinishedRecord.stream().map(ZpHonestyAssessRecord::getId).collect(Collectors.toList());
                List<ZpHonestyAssessResult> resultList = getResultByRecordIdsAndUserIds(userIds, recordIds);
                if (!resultList.isEmpty()) {
                    for (ZpHonestyAssessResult result : resultList) {
                        result.setDeleted(true);
                    }
                    resultMapper.batchUpdateSelective(resultList);
                }
                for (ZpHonestyAssessRecord record : unfinishedRecord) {
                    record.setPartakeNum(record.getPartakeNum() - userIds.size());
                    record.setNoAssessNum(record.getNoAssessNum() - (userIds.size() - resultList.size()));
                }
            }
            assessRecordMapper.batchUpdateSelective(unfinishedRecord);
        }
    }

    @Override
    public void updateIndicator(ZpHonestyAssessIndicator indicator, Integer shId) {
        // 更新前先按 id + sh_id 查回，避免跨租户改指标
        if (indicatorMapper.selectByPrimaryKeyWithTenant(indicator.getId(), shId) == null) {
            throw new ValidateException("评审指标不存在！");
        }
        indicator.setShId(shId);
        indicatorMapper.updateByPrimaryKeySelective(indicator);
    }

    @Override
    public BigDecimal getTotalWeight(Integer shId) {
        return indicatorMapper.getTotalWeight(shId);
    }

    @Override
    public HonestyUserScoreDto getUserScore(Long userId, Integer recordId, Integer shId) {
        requireRecord(recordId, shId);
        List<ZpHonestyIndicatorScore> scoreList = getScoreByUserIdAndRecordId(userId, recordId);
        List<HonestyIndicatorScoreVo> scoreVos = new ArrayList<>(scoreList.size());
        for (ZpHonestyIndicatorScore score : scoreList) {
            HonestyIndicatorScoreVo vo = new HonestyIndicatorScoreVo();
            vo.setIndicatorId(score.getIndicatorId());
            vo.setScore(score.getScore());
            vo.setIndScoreId(score.getId());
            vo.setRemark(score.getRemark());
            scoreVos.add(vo);
        }
        HonestyUserScoreDto dto = new HonestyUserScoreDto();
        dto.setRecordId(recordId);
        dto.setUserId(userId);
        ZpHonestyAssessResult assessResult = getResultByRecordIdAndUserId(recordId, userId);
        dto.setVetoIndicator(assessResult == null ? null : assessResult.getVetoIndicator());
        dto.setIndicatorIds(scoreVos);

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishAssess(Integer recordId, Integer shId) {
        // 只有本租户的评审记录才能结束，防止按 id 跨租户改状态
        requireRecord(recordId, shId);
        ZpHonestyAssessRecord record = new ZpHonestyAssessRecord();
        record.setId(recordId);
        record.setFinished(true);
        assessRecordMapper.updateByPrimaryKeySelective(record);
        //将未评审的会员添加到result表
        List<HonestyMember> members = memberService.getListByShIdAndPartake(shId, true, null);
        List<ZpHonestyAssessResult> resultList = getResultsByRecordId(recordId, shId);
        Set<Long> userIds = resultList.stream().map(ZpHonestyAssessResult::getUserId).collect(Collectors.toSet());

        List<ZpHonestyAssessResult> noAssess = new ArrayList<>();
        for (HonestyMember member : members) {
            if (!userIds.contains(member.getId())) {
                ZpHonestyAssessResult result = new ZpHonestyAssessResult();
                result.setAssessed(false);
                result.setShId(shId);
                result.setRecordId(recordId);
                result.setCreateTime(new Date());
                result.setUpdateTime(new Date());
                result.setId(SequenceUtils.getLongSequence());
                result.setUserId(member.getId());
                result.setScore(BigDecimal.ZERO);
                noAssess.add(result);
            }
        }
        if (!noAssess.isEmpty()) {
            resultMapper.batchInsertSelectiveWithoutGeneratedKeys(noAssess);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAssess(HonestyUserScoreDto userScore, Integer shId) {
        requireRecord(userScore.getRecordId(), shId);
        userScore.setShId(shId);
        ZpHonestyAssessResult result = getResultByRecordIdAndUserId(userScore.getRecordId(), userScore.getUserId());

        List<HonestyIndicatorScoreVo> vetoList = userScore.getIndicatorIds().stream().filter(e -> e.getVetoPower() && e.getScore().doubleValue() == 0).collect(Collectors.toList());

        BigDecimal score = vetoList.isEmpty() ? userScore.getIndicatorIds().stream().map(e -> e.getScore().multiply(e.getWeight())).reduce(BigDecimal::add).get() : BigDecimal.ZERO;

        if (result == null) {
            result = new ZpHonestyAssessResult();
            result.setUserId(userScore.getUserId());
            result.setId(SequenceUtils.getLongSequence());
            result.setUpdateTime(new Date());
            result.setCreateTime(new Date());
            result.setRecordId(userScore.getRecordId());
            result.setShId(userScore.getShId());
            result.setVetoIndicator(userScore.getVetoIndicator());
            result.setAssessed(true);
            genResultRemark(userScore, result);
            result.setScore(score);

            resultMapper.insertSelective(result);

            List<ZpHonestyIndicatorScore> scores = new ArrayList<>();
            for (HonestyIndicatorScoreVo scoreVo : userScore.getIndicatorIds()) {
                ZpHonestyIndicatorScore indScore = new ZpHonestyIndicatorScore();
                indScore.setUserId(userScore.getUserId());
                indScore.setRecordId(userScore.getRecordId());
                indScore.setCreateTime(new Date());
                indScore.setUpdateTime(new Date());
                indScore.setId(SequenceUtils.getLongSequence());
                indScore.setIndicatorId(scoreVo.getIndicatorId());
                indScore.setScore(scoreVo.getScore());
                indScore.setRemark(scoreVo.getRemark());
                indScore.setShId(userScore.getShId());

                scores.add(indScore);
            }

            scoreMapper.batchInsertSelectiveWithoutGeneratedKeys(scores);

            ZpHonestyAssessRecord record = assessRecordMapper.selectByPrimaryKey(userScore.getRecordId());
            record.setNoAssessNum(record.getNoAssessNum() - 1);
            assessRecordMapper.updateByPrimaryKeySelective(record);

        } else {
            result.setScore(score);
            result.setUpdateTime(new Date());
            result.setVetoIndicator(userScore.getVetoIndicator());
            genResultRemark(userScore, result);
            resultMapper.updateByPrimaryKeySelective(result);

            List<ZpHonestyIndicatorScore> scores = new ArrayList<>();
            for (HonestyIndicatorScoreVo scoreVo : userScore.getIndicatorIds()) {
                ZpHonestyIndicatorScore indScore = new ZpHonestyIndicatorScore();
                indScore.setUpdateTime(new Date());
                indScore.setId(scoreVo.getIndScoreId());
                indScore.setScore(scoreVo.getScore());
                if (StringUtils.isNotBlank(scoreVo.getRemark())) {
                    indScore.setRemark(scoreVo.getRemark());
                }

                scores.add(indScore);
            }

            scoreMapper.batchUpdateSelective(scores);
        }
    }

    private void genResultRemark(HonestyUserScoreDto userScore, ZpHonestyAssessResult result) {
        if (StringUtils.isNotBlank(userScore.getVetoIndicator())) {
            List<ZpHonestyAssessIndicator> indicators = getIndicatorByIds(Arrays.asList(userScore.getVetoIndicator().split(",")));
            String remark = indicators.stream().map(ZpHonestyAssessIndicator::getIndicator).collect(Collectors.joining("； "));
            result.setRemark("违规项： " + remark);
        }
    }

    private List<ZpHonestyAssessIndicator> getIndicatorByIds(List<String> indicatorIds) {
        ZPExample example = new ZPExample(ZpHonestyAssessIndicator.class);
        example.or().andIn("id", indicatorIds);
        return indicatorMapper.selectByExample(example);
    }

    @Override
    public void initIndicators(Integer shId) {
        List<ZpHonestyAssessIndicator> list = getIndByShIdAndLevel(shId, 1, false);
        if (!list.isEmpty()) {
            return;
        }

        List<ZpHonestyAssessIndicator> temp1 = getIndByShIdAndLevel(0, 1, false);
        for (ZpHonestyAssessIndicator indicator : temp1) {
            indicator.setShId(shId);
            indicator.setTemplateId(indicator.getId());
            indicator.setId(null);
            indicator.setCreateTime(new Date());
            indicator.setUpdateTime(new Date());
        }
        indicatorMapper.batchInsertSelective(temp1);

        List<ZpHonestyAssessIndicator> level1 = getIndByShIdAndLevel(shId, 1, false);
        Map<Integer, Integer> level1Map = level1.stream().collect(Collectors.toMap(ZpHonestyAssessIndicator::getTemplateId, ZpHonestyAssessIndicator::getId));

        List<ZpHonestyAssessIndicator> temp2 = getIndByShIdAndLevel(0, 2, false);
        exchangeTempInd(shId, level1Map, temp2);

        List<ZpHonestyAssessIndicator> level2 = getIndByShIdAndLevel(shId, 2, false);
        Map<Integer, Integer> level2Map = level2.stream().collect(Collectors.toMap(ZpHonestyAssessIndicator::getTemplateId, ZpHonestyAssessIndicator::getId));

        List<ZpHonestyAssessIndicator> temp3 = getIndByShIdAndLevel(0, 3, false);
        exchangeTempInd(shId, level2Map, temp3);
    }

    private void exchangeTempInd(Integer shId, Map<Integer, Integer> level1Map, List<ZpHonestyAssessIndicator> temp2) {
        for (ZpHonestyAssessIndicator indicator : temp2) {
            indicator.setShId(shId);
            indicator.setTemplateId(indicator.getId());
            indicator.setId(null);
            indicator.setCreateTime(new Date());
            indicator.setUpdateTime(new Date());
            indicator.setParentId(level1Map.get(indicator.getParentId()));
        }
        indicatorMapper.batchInsertSelective(temp2);
    }

    /**
     * 按 id + sh_id 取评审记录，统一拒绝跨租户访问。
     */
    private ZpHonestyAssessRecord requireRecord(Integer recordId, Integer shId) {
        ZpHonestyAssessRecord record = recordId == null ? null
                : assessRecordMapper.selectByPrimaryKeyWithTenant(recordId, shId);
        if (record == null) {
            throw new ValidateException("评审记录不存在！");
        }
        return record;
    }

    private ZpHonestyAssessResult getResultByRecordIdAndUserId(Integer recordId, Long userId) {
        ZpHonestyAssessResult result = new ZpHonestyAssessResult();
        result.setRecordId(recordId);
        result.setUserId(userId);
        result.setDeleted(false);
        return resultMapper.selectOne(result);
    }

    private List<ZpHonestyIndicatorScore> getScoreByUserIdAndRecordId(Long userId, Integer recordId) {
        ZpHonestyIndicatorScore record = new ZpHonestyIndicatorScore();
        record.setRecordId(recordId);
        record.setUserId(userId);
        record.setDeleted(false);
        return scoreMapper.select(record);
    }

    private List<ZpHonestyAssessResult> getResultByRecordIdsAndUserIds(List<Long> userIds, List<Integer> recordIds) {
        ZPExample example = new ZPExample(ZpHonestyAssessResult.class);
        example.or().andIn("userId", userIds).andIn("recordId", recordIds).andEqualTo("deleted", 0);
        return resultMapper.selectByExample(example);
    }

    private List<ZpHonestyAssessRecord> getUnfinishedRecord(Integer shId) {
        ZpHonestyAssessRecord record = new ZpHonestyAssessRecord();
        record.setShId(shId);
        record.setFinished(false);
        return assessRecordMapper.select(record);
    }


}
