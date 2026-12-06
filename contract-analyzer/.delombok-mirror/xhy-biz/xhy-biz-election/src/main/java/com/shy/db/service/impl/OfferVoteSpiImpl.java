package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyVoteGroupMapper;
import com.shy.db.dao.ZpVoteMapper;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.enums.VoteStatusEnum;
import com.shy.db.service.VoteService;
import com.shy.db.spi.vote.OfferVoteSpi;
import com.shy.db.spi.vote.VoteGroupBriefBo;
import com.shy.db.spi.vote.VoteGroupCreateBo;
import com.shy.db.spi.vote.VoteItemCreateBo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.VoteGroupItemCountVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 业务侧发起通用表决的 SPI 实现（表决域能力，不含任何任职字段）。
 */
@Service
public class OfferVoteSpiImpl implements OfferVoteSpi {

    @Resource
    private VoteService voteService;
    @Resource
    private XhyVoteGroupMapper groupMapper;
    @Resource
    private ZpVoteMapper voteMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createVoteGroup(VoteGroupCreateBo bo) {
        AssertUtils.error(bo == null || bo.getShId() == null, "投票参数不能为空");
        AssertUtils.error(CollUtil.isEmpty(bo.getItems()), "表决事项不能为空");
        Date now = new Date();
        // 分组走通用 addGroup：默认 id/创建时间由它生成，orgId 为空时不会创建任务
        XhyVoteGroup group = new XhyVoteGroup();
        group.setShId(bo.getShId());
        group.setGroupName(bo.getGroupName());
        group.setVoteStyle(bo.getVoteStyle() == null ? 2 : bo.getVoteStyle());
        // 业务侧发起：不限制投票人数，也不进「议事表决」分组列表
        group.setVoteLimit(-1);
        group.setHandSigned(Boolean.TRUE.equals(bo.getHandSigned()));
        group.setNoAbstain(Boolean.TRUE.equals(bo.getNoAbstain()));
        group.setNeedVoteNote(Boolean.TRUE.equals(bo.getNeedVoteNote()));
        // 赞成数区间由业务侧透传（null=不限制），合法性交给 addGroup → validatePassLimit 统一校验
        group.setPassLimitMin(bo.getPassLimitMin());
        group.setPassLimitMax(bo.getPassLimitMax());
        group.setOutside(Boolean.TRUE.equals(bo.getOutside()));
        group.setStartTime(bo.getStartTime() == null ? now : bo.getStartTime());
        group.setEndTime(bo.getEndTime());
        group.setDeleted(false);
        voteService.addGroup(group);

        // 事项一次组装后批量插入，不逐条 addVote（避免循环里查重排序）
        List<ZpVote> votes = new ArrayList<>(bo.getItems().size());
        int sortOrder = 0;
        for (VoteItemCreateBo item : bo.getItems()) {
            ZpVote vote = new ZpVote();
            vote.setId(SequenceUtils.getLongSequence());
            vote.setShId(bo.getShId());
            vote.setGroupId(group.getId());
            vote.setTitle(item.getTitle());
            vote.setContent(item.getContent());
            vote.setSortOrder(++sortOrder);
            // 发起即表决中，扫码后可直接投票
            vote.setStatus(VoteStatusEnum.PROCESSING.getKey());
            vote.setCreateTime(now);
            vote.setUpdateTime(now);
            vote.setDeleted(false);
            votes.add(vote);
        }
        voteService.batchAdd(votes);
        return group.getId();
    }

    @Override
    public List<VoteGroupBriefBo> getGroupBriefs(Integer shId, List<Long> groupIds) {
        if (shId == null || CollUtil.isEmpty(groupIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyVoteGroup.class);
        example.and().andEqualTo("shId", shId).andIn("id", groupIds).andEqualTo("deleted", 0);
        List<XhyVoteGroup> groups = groupMapper.selectByExample(example);
        if (CollUtil.isEmpty(groups)) {
            return Collections.emptyList();
        }
        // 事项数一次 SQL 按分组统计，禁止循环查库
        Map<Long, Integer> countMap = voteMapper.countByGroupIds(shId, groupIds).stream()
                .collect(Collectors.toMap(VoteGroupItemCountVo::getGroupId,
                        VoteGroupItemCountVo::getItemCount, (a, b) -> a));
        List<VoteGroupBriefBo> result = new ArrayList<>(groups.size());
        for (XhyVoteGroup group : groups) {
            VoteGroupBriefBo brief = new VoteGroupBriefBo();
            brief.setGroupId(group.getId());
            brief.setGroupName(group.getGroupName());
            brief.setStartTime(group.getStartTime());
            brief.setEndTime(group.getEndTime());
            brief.setItemCount(countMap.getOrDefault(group.getId(), 0));
            result.add(brief);
        }
        return result;
    }

    @Override
    public String getGroupQrCode(Integer shId, Long groupId) {
        XhyVoteGroup group = groupId == null ? null : groupMapper.selectByPrimaryKey(groupId);
        AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()), "表决分组不存在");
        AssertUtils.error(!Objects.equals(group.getShId(), shId), "表决分组不存在");
        return voteService.freshVoteCode(shId, groupId);
    }

    @Override
    public void endVoteGroup(Integer shId, Long groupId) {
        XhyVoteGroup group = groupId == null ? null : groupMapper.selectByPrimaryKey(groupId);
        // 分组已被清理时不做任何事：调用方（删除投票组）仍应能清掉关联记录
        if (group == null || Boolean.TRUE.equals(group.getDeleted())) {
            return;
        }
        AssertUtils.error(!Objects.equals(group.getShId(), shId), "表决分组不存在");
        // 只改结束时间，仍采用分组时间校验拦截后续投票；不清表决事项、不删已投记录
        XhyVoteGroup update = new XhyVoteGroup();
        update.setId(groupId);
        update.setEndTime(new Date());
        update.setUpdateTime(new Date());
        groupMapper.updateByPrimaryKeySelective(update);
    }
}
