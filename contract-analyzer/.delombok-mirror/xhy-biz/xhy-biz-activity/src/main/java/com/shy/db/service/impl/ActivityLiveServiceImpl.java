package com.shy.db.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.TypeReference;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.ZpActivityAdvise;
import com.shy.db.vo.ActivityUserVo;
import com.shy.db.dto.VotePushMessage;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.StatVoteVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.util.*;

@Service
public class ActivityLiveServiceImpl implements ActivityLiveService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityLiveServiceImpl.class);
    public static final int ONCE = 3;
    @Resource
    private RedisUtil redis;
    @Autowired
    private CommentService commentService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private UserService userService;
    @Resource
    private ActivityUserService signUpUserService;
    @Autowired
    private VoteService voteService;
    private static final String REDIS_KEY = "ACTIVITY_LIVE_KEY:";

    @Override
    public Map<String, Object> getCheckInList(Integer shId, Integer activityId, Date checkTime) {
        List<ActivityUserVo> checkUserList = signUpUserService.getCheckUserList(shId, activityId, checkTime);
        // 职务计算会同时填充用户当前资料，用副本计算以保留本场报名资料（包括空值）。
        List<ActivityUserVo> jobUserList = new ArrayList<>(checkUserList.size());
        for (ActivityUserVo checkUser : checkUserList) {
            ActivityUserVo jobUser = new ActivityUserVo();
            BeanUtils.copyProperties(checkUser, jobUser);
            jobUserList.add(jobUser);
        }
        MemberUserService.disposeJobName(shId, jobUserList);
        for (int i = 0; i < checkUserList.size(); i++) {
            checkUserList.get(i).setJobName(jobUserList.get(i).getJobName());
            checkUserList.get(i).setMemberName(jobUserList.get(i).getMemberName());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("checkTime", new Date());
        map.put("checkUserList", checkUserList);
        return map;
    }

    @Override
    public List<ZpActivityAdvise> getBulletChatList(Integer shId, Integer activityId) {
        String needInitKey = REDIS_KEY + shId + ":ACTIVITY_ADVISE_NEED_INIT:" + activityId;
        Object needInit = redis.get(needInitKey);
        //初始化弹幕数据
        if (needInit == null) {
            //有效期为一天
            redis.set(needInitKey, "ACTIVITY ADVISE HAS INIT!", 86400);
            commentService.initAdvise(shId, activityId);
        }
        String strInsert = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "insert" + activityId;
        String strOutput = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "output" + activityId;
        List<Object> redisList = new ArrayList<>();
        for (int i = 0; i < ONCE; i++) {
            if (redis.lGetListSize(strInsert) > 0) {
                Object commentId = redis.lGetRightPop(strInsert);
                if (commentId instanceof Long) {
                    ZpComment comment = commentService.getById(((Long) commentId));
                    ZpActivityAdvise advise = transferToAdvise(comment);
                    if (advise != null) {
                        redisList.add(advise);
                    }
                }
            } else if (redis.lGetListSize(strOutput) > 0) {
                Object commentId = redis.lGetPopToPoP(strOutput);
                if (commentId instanceof Long) {
                    ZpComment comment = commentService.getById(((Long) commentId));
                    ZpActivityAdvise advise = transferToAdvise(comment);
                    if (advise != null) {
                        redisList.add(advise);
                    }
                }
            }
        }
        try {
            return Convert.convert(new TypeReference<List<ZpActivityAdvise>>() {
            }, redisList);
        } catch (Exception e) {
            log.error("live现场获取弹幕列表，redis异常，sid:{}", shId + "-" + activityId);
        }
        return null;
    }

    @Override
    public VotePushMessage getVoteResult(Integer shId, Integer activityId, Long voteId) {
        ZpVote vote = voteService.findById(voteId);
        if (vote == null) {
            return null;
        }
        StatVoteVo statVoteVo = voteService.statVote(shId, voteId);
        if (statVoteVo == null) {
            return null;
        }
        return new VotePushMessage(vote.getId(), vote.getStatus(), statVoteVo.getPassCount(), statVoteVo.getRejectCount(), statVoteVo.getDropCount());
    }

    @Override
    public VotePushMessage getVoteStatus(Integer shId, Integer activityId, Long voteId) {
        ZpVote vote = voteService.findById(voteId);
        return new VotePushMessage(voteId, vote);
    }

    @Override
    public Object getDataByType(Integer shId, Integer activityId, Integer type, Long voteId, Date checkTime) {
        if (type == 1) {
            return getCheckInList(shId, activityId, checkTime);
        }
        if (type == 2) {
            return getBulletChatList(shId, activityId);
        }
        if (type == 3) {
            return getVoteResult(shId, activityId, voteId);
        }
        if (type == 4) {
            return getVoteStatus(shId, activityId, voteId);
        }
        return null;
    }

    private ZpActivityAdvise transferToAdvise(ZpComment comment) {
        if (comment == null || comment.getDeleted() || comment.getOnShow() != 1) {
            return null;
        }
        ZpActivityAdvise advise = new ZpActivityAdvise();
        BeanUtils.copyProperties(comment, advise);
        advise.setActivityId(comment.getSubjectId().intValue());
        advise.setMessageImg(comment.getImage());
        advise.setMessage(comment.getContent());
        advise.setCurrentTime(comment.getAdviseTime() == null ? null : comment.getAdviseTime().getTime());
        XhyUser user = userService.getById(comment.getUserId());
        advise.setUserImg(user.getOwnAvatar());
        advise.setUserName(user.getUsername());
        return advise;
    }
}
