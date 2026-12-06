package com.declare.service.impl;

import com.declare.dao.XhyProjectNodeVoteDao;
import com.declare.entity.bo.XhyProjectNodeVoteBo;
import com.declare.service.VoteRosterService;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.client.VoteRosterClient;
import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.TokenUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Locale;
import java.util.Objects;

@Service
public class VoteRosterServiceImpl implements VoteRosterService {

    private static final String VOTE_TYPE_EQUAL = "EQUAL";
    private static final String VOTE_TYPE_DIFFERENCE = "DIFFERENCE";
    private static final int VOTE_TYPE_EQUAL_CODE = 1;
    private static final int VOTE_TYPE_DIFFERENCE_CODE = 2;

    @Resource
    private VoteRosterClient voteRosterClient;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;
    @Resource
    private TokenUtils tokenUtils;

    @Override
    public VoteRosterInfoDto getVoteRosterInfo(Integer shId, Long declareId, Long nodeId, String voteType, Long voteId) {
        String normalized = normalizeVoteType(voteType);
        XhyProjectNodeVoteBo nodeVote = findVoteOwnership(shId, declareId, nodeId, normalized, voteId);
        VoteRosterInfoDto info = voteRosterClient.info(shId, normalized, voteId);
        AssertUtils.error(info == null, "投票名单不存在");
        if (!Boolean.TRUE.equals(nodeVote.getActive())) {
            info.setCanAdjust(false);
            info.setMessage("历史投票只读");
        }
        return info;
    }

    @Override
    public void updateVoteRoster(VoteRosterAdjustReq req) {
        AssertUtils.error(req == null || req.getShId() == null || req.getDeclareId() == null
                || req.getNodeId() == null || req.getVoteId() == null, "参数不完整");
        String normalized = normalizeVoteType(req.getVoteType());
        XhyProjectNodeVoteBo nodeVote = findVoteOwnership(req.getShId(), req.getDeclareId(), req.getNodeId(),
                normalized, req.getVoteId());
        AssertUtils.error(!Boolean.TRUE.equals(nodeVote.getActive()), "投票不存在或不是当前有效投票");
        VoteRosterInfoDto info = voteRosterClient.info(req.getShId(), normalized, req.getVoteId());
        AssertUtils.error(info == null, "投票名单不存在");
        AssertUtils.error(Boolean.FALSE.equals(info.getCanAdjust()),
                info.getMessage() == null ? "当前投票不可调整" : info.getMessage());
        req.setVoteType(normalized);
        voteRosterClient.adjust(req);
    }

    private String normalizeVoteType(String voteType) {
        if (voteType == null) {
            return VOTE_TYPE_EQUAL;
        }
        String normalized = voteType.trim().toUpperCase(Locale.ROOT);
        AssertUtils.error(!VOTE_TYPE_EQUAL.equals(normalized) && !VOTE_TYPE_DIFFERENCE.equals(normalized),
                "投票类型不支持");
        return normalized;
    }

    private XhyProjectNodeVoteBo findVoteOwnership(Integer shId, Long declareId, Long nodeId, String voteType, Long voteId) {
        AssertUtils.error(shId == null || declareId == null || nodeId == null || voteId == null, "参数不完整");
        XhyProjectNodeVoteBo nodeVote = VOTE_TYPE_DIFFERENCE.equals(voteType)
                ? nodeVoteDao.getByElectionId(shId, voteId)
                : nodeVoteDao.getByVoteGroupId(shId, voteId);
        AssertUtils.error(nodeVote == null, "投票不存在");
        AssertUtils.error(!Objects.equals(nodeVote.getDeclareId(), declareId)
                || !Objects.equals(nodeVote.getNodeId(), nodeId), "投票不存在或不属于当前申报");
        int expectedType = VOTE_TYPE_DIFFERENCE.equals(voteType) ? VOTE_TYPE_DIFFERENCE_CODE : VOTE_TYPE_EQUAL_CODE;
        AssertUtils.error(!Objects.equals(nodeVote.getVoteType(), expectedType), "投票类型不匹配");
        XhyPrincipal principal = tokenUtils.getPrincipal();
        AssertUtils.error(principal == null || principal.getShId() == null || principal.getShId() <= 0,
                "登录信息异常，请重新登录！");
        AssertUtils.error(!Objects.equals(principal.getShId(), shId), "无权操作其他协会的投票");
        return nodeVote;
    }
}
