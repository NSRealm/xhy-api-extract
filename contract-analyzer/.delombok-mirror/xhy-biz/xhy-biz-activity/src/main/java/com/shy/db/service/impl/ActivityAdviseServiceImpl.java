package com.shy.db.service.impl;

import com.shy.common.event.CommentAdviseEvent;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.ZpCommentMapper;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.ActivityAdviseService;
import com.shy.db.service.ActivityUserService;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/17
 */
@Service
public class ActivityAdviseServiceImpl implements ActivityAdviseService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ActivityUserService signUpUserService;
    @Autowired
    private ZpCommentMapper commentMapper;

    private static final String REDIS_KEY = "ACTIVITY_LIVE_KEY:";

    @EventListener(CommentAdviseEvent.class)
    public void handleCommentAdviseEvent(CommentAdviseEvent event) {
        switch (event.getOperate()) {
            case REPLY:
                activityReplyForAdvise(event.getShId(), event.getActivityId(), event.getCommentId(), event.getUserId());
                break;
            case DELETE:
                deleteAdvise(event.getShId(), event.getActivityId(), event.getCommentId());
                break;
            case INIT:
                initAdvise(event.getShId(), event.getActivityId());
                break;
            default:
                break;
        }
    }

    private void activityReplyForAdvise(Integer shId, Integer activityId, Long commentId, Long userId) {
        XhySignUpUser activityUser = signUpUserService.getActivityUserByUserId(shId, activityId, userId);
        if (activityUser == null || activityUser.getRegistrationStatus() != 1) {
            return;
        }

        String strInsert = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "insert" + activityId;
        String strOutput = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "output" + activityId;

        Boolean result6 = redisUtil.lSet(strInsert, commentId);
        Boolean result7 = redisUtil.lSet(strOutput, commentId, 24 * 3600);

        logger.info("advise-{} to redis :{}", strInsert, result6);
        logger.info("advise-{} to redis :{}", strOutput, result7);
    }

    private void deleteAdvise(Integer shId, Integer activityId, Long commentId) {
        String strInsert = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "insert" + activityId;
        String strOutput = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "output" + activityId;

        redisUtil.lRemove(strInsert, 1, commentId);
        redisUtil.lRemove(strOutput, 1, commentId);
    }

    private void initAdvise(Integer shId, Integer activityId) {
        String strOutput = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "output" + activityId;
        if (redisUtil.hasKey(strOutput)) {
            return;
        }

        ZPExample example = new ZPExample(ZpComment.class);
        example.or().andEqualTo("subjectId", activityId.longValue())
                .andEqualTo("type", 1).andEqualTo("deleted", false).andEqualTo("onShow", 1);
        List<ZpComment> comments = commentMapper.selectByExample(example);

        for (ZpComment comment : comments) {
            XhySignUpUser activityUser = signUpUserService.getActivityUserByUserId(shId, activityId, comment.getUserId());
            if (activityUser == null || activityUser.getRegistrationStatus() != 1) {
                continue;
            }
            redisUtil.lSet(strOutput, comment.getId(), 24 * 3600);
        }
    }

    @Override
    public void activityReplyForAdvise(ZpComment comment) {
        activityReplyForAdvise(comment.getShId(), comment.getSubjectId().intValue(), comment.getId(), comment.getUserId());
    }

    @Override
    public void deleteAdvise(ZpComment comment) {
        deleteAdvise(comment.getShId(), comment.getSubjectId().intValue(), comment.getId());
    }

    @Override
    public void initAdvise(Integer shId, Integer activityId, List<ZpComment> comments) {
        String strOutput = REDIS_KEY + shId + ":ACTIVITY_ADVISE:" + "output" + activityId;
        if (redisUtil.hasKey(strOutput)) {
            return;
        }
        for (ZpComment comment : comments) {
            XhySignUpUser activityUser = signUpUserService.getActivityUserByUserId(shId, activityId, comment.getUserId());
            if (activityUser == null || activityUser.getRegistrationStatus() != 1) {
                continue;
            }
            redisUtil.lSet(strOutput, comment.getId(), 24 * 3600);
        }
    }
}
