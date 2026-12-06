package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.dao.XhyForumReplyPostMapper;
import com.shy.db.dao.XhyForumTopicPostMapper;
import com.shy.db.dto.XhyForumReplyPostDto;
import com.shy.db.dto.XhyForumTopicPostDto;
import com.shy.db.entity.XhyForumReplyPost;
import com.shy.db.entity.XhyForumTopicPost;
import com.shy.db.service.*;
import com.shy.db.spi.ForumReplyNoticeSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 回帖服务实现类
 * 提供回帖相关的业务逻辑实现
 *
 * @author shy
 * @since 2024-04-29
 */
@Service
public class ForumReplyPostServiceImpl implements ForumReplyPostService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ForumReplyPostServiceImpl.class);
    @Autowired
    private XhyForumReplyPostMapper xhyForumReplyPostMapper;
    @Autowired
    private XhyForumTopicPostMapper xhyForumTopicPostMapper;
    @Autowired
    private ForumLikeService forumLikeService;
    @Autowired
    private ForumReplyNoticeSpi forumReplyNoticeSpi;

    @DataSource(DataSourceType.WRITE)
    @Override
    public PageInfo<XhyForumReplyPostDto> getRepliesByTopicId(Long topicId, Integer shId, Long userId, Integer pageNum, Integer pageSize) {
        // 先确认主题帖属于当前租户，避免仅凭 topicId 触发别家主题帖的浏览量自增
        requireTopic(topicId, shId);
        //获取回帖列表
        PageHelper.startPage(pageNum, pageSize);
        List<XhyForumReplyPostDto> forumReplyPostDtos = xhyForumReplyPostMapper.selectReplyPostsWithLike(shId, topicId, userId);
        //增加浏览量计数
        xhyForumTopicPostMapper.incrementViewCount(topicId);
        return new PageInfo<>(forumReplyPostDtos);
    }

    /**
     * 获取点赞最多的热门回复
     *
     * @param topicId 主题ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    @Override
    public List<XhyForumReplyPostDto> getHotReplies(Long topicId, Integer shId, Long userId, Integer limit) {
        return xhyForumReplyPostMapper.getHotReplies(topicId, shId, userId, limit);
    }

    @Override
    public XhyForumReplyPostDto getReplyById(Long id) {
        return getReplyById(id, null);
    }

    @Override
    public XhyForumReplyPostDto getReplyById(Long id, Integer shId) {
        if (shId == null) {
            return xhyForumReplyPostMapper.selectReplyById(id);
        }
        return xhyForumReplyPostMapper.selectReplyByIdWithShId(id, shId);
    }

    /**
     * 管理端按 id + 登录租户校验主题帖，返回实体供后续逻辑复用
     */
    private XhyForumTopicPost requireTopic(Long topicId, Integer shId) {
        XhyForumTopicPost topicPost = shId == null ? xhyForumTopicPostMapper.selectByPrimaryKey(topicId) : xhyForumTopicPostMapper.selectByPrimaryKeyWithTenant(topicId, shId);
        if (topicPost == null || Boolean.TRUE.equals(topicPost.getDeleted())) {
            throw new BizException("主题帖不存在");
        }
        return topicPost;
    }

    /**
     * 管理端按 id + 登录租户校验回帖，返回实体供后续逻辑复用
     */
    private XhyForumReplyPost requireReply(Long id, Integer shId) {
        XhyForumReplyPost replyPost = shId == null ? xhyForumReplyPostMapper.selectByPrimaryKey(id) : xhyForumReplyPostMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (replyPost == null || Boolean.TRUE.equals(replyPost.getDeleted())) {
            throw new BizException("回帖不存在");
        }
        return replyPost;
    }

    @Override
    @Transactional
    public XhyForumReplyPost createReply(XhyForumReplyPost reply) {
        // 回帖必须挂在当前租户的主题帖下，父回帖也必须同租户、同主题
        XhyForumTopicPost topicPost = requireTopic(reply.getTopicId(), reply.getShId());
        if (reply.getParentId() != null && reply.getParentId() > 0) {
            XhyForumReplyPost parentReply = requireReply(reply.getParentId(), reply.getShId());
            if (!Objects.equals(parentReply.getTopicId(), reply.getTopicId())) {
                throw new BizException("父回帖不属于当前主题帖");
            }
        }
        // 设置回帖初始状态
        reply.setLikeCount(0);
        reply.setDeleted(false);
        Date now = new Date();
        reply.setCreateTime(now);
        reply.setUpdateTime(now);
        // 保存回帖
        xhyForumReplyPostMapper.insertSelective(reply);
        // 更新主题帖评论数
        xhyForumTopicPostMapper.incrementCommentCount(reply.getTopicId());
        // 消息通知
        try {
            ReplyInfo replyInfo = getReplyInfo(reply);
            //给被回复人发通知
            if (!replyInfo.replyUserId.equals(reply.getUserId())) {
                forumReplyNoticeSpi.pushForumReplyWxNotice(reply.getShId(), replyInfo.replyUserId, replyInfo.topicId, SystemMessageTypeEnum.FORUM_REPLY_NOTICE, "《" + replyInfo.msgTitle + "》");
            }
            //给主题帖所有者发通知
            if (!topicPost.getUserId().equals(reply.getUserId()) && !topicPost.getUserId().equals(replyInfo.replyUserId)) {
                forumReplyNoticeSpi.pushForumReplyWxNotice(reply.getShId(), topicPost.getUserId(), replyInfo.topicId, SystemMessageTypeEnum.FORUM_REPLY_NOTICE, "《" + replyInfo.topicTitle + "》");
            }
        } catch (Exception e) {
            log.error("【论坛回帖】发送消息通知失败！{}", JSONUtil.toJsonStr(reply), e);
        }
        return reply;
    }

    /**
     * 获取被回复人的userId、消息通知上的内容
     * @param reply
     * @return
     */
    private ReplyInfo getReplyInfo(XhyForumReplyPost reply) {
        ReplyInfo replyInfo = new ReplyInfo();
        //获取主题帖id
        XhyForumTopicPostDto topic = xhyForumTopicPostMapper.selectTopicPostById(reply.getTopicId());
        replyInfo.topicId = topic.getId();
        //ParentId为空 回复对象为主题帖
        if (reply.getParentId() == null || reply.getParentId() == 0) {
            replyInfo.replyUserId = topic.getUserId();
            //取主题帖的标题
            replyInfo.msgTitle = topic.getTitle();
        } else {
            //ParentId不为空 回复对象为回复帖
            XhyForumReplyPostDto parentReply = xhyForumReplyPostMapper.selectReplyById(reply.getParentId());
            replyInfo.replyUserId = parentReply.getUserId();
            //取回复帖内容
            replyInfo.msgTitle = parentReply.getContent();
        }
        //消息通知的内容限制为10个字符
        if (StrUtil.isNotBlank(replyInfo.msgTitle) && replyInfo.msgTitle.length() > 10) {
            replyInfo.msgTitle = StrUtil.sub(replyInfo.msgTitle, 0, 10) + "...";
        }
        replyInfo.topicTitle = topic.getTitle();
        if (StrUtil.isNotBlank(replyInfo.topicTitle) && replyInfo.topicTitle.length() > 10) {
            replyInfo.topicTitle = StrUtil.sub(replyInfo.topicTitle, 0, 10) + "...";
        }
        return replyInfo;
    }


    private class ReplyInfo {
        //被回复人的userId
        Long replyUserId;
        //显示在消息通知上的内容
        String msgTitle;
        //主题帖名称
        String topicTitle;
        //回复所在主题帖的id 用于页面跳转
        Long topicId;
    }

    @Override
    @Transactional
    public XhyForumReplyPost updateReply(XhyForumReplyPost reply) {
        reply.setUpdateTime(new Date());
        Example example = new Example(XhyForumReplyPost.class);
        example.createCriteria().andEqualTo("id", reply.getId()).andEqualTo("shId", reply.getShId()).andEqualTo("deleted", false);
        xhyForumReplyPostMapper.updateByExampleSelective(reply, example);
        return getReplyById(reply.getId());
    }

    @Override
    @Transactional
    public void deleteReply(Long id) {
        // 小程序端旧入口保持“不存在则静默返回”，避免历史调用方因删除空记录报错
        if (getReplyById(id) == null) {
            return;
        }
        deleteReply(id, null);
    }

    @Override
    @Transactional
    public void deleteReply(Long id, Integer shId) {
        XhyForumReplyPost replyPost = requireReply(id, shId);
        // 软删除回帖
        XhyForumReplyPost updatePost = new XhyForumReplyPost();
        updatePost.setId(id);
        updatePost.setDeleted(true);
        updatePost.setUpdateTime(new Date());
        Example example = new Example(XhyForumReplyPost.class);
        example.createCriteria().andEqualTo("id", id).andEqualTo("shId", replyPost.getShId()).andEqualTo("deleted", false);
        xhyForumReplyPostMapper.updateByExampleSelective(updatePost, example);
        // 更新主题帖评论数
        xhyForumTopicPostMapper.decrementCommentCount(replyPost.getTopicId());
    }

    @Override
    @Transactional
    public Boolean likeReply(Long id, Long userId, Integer shId) {
        // 检查回帖是否存在且属于当前租户
        requireReply(id, shId);
        //执行点赞
        Boolean isSuc = forumLikeService.like(userId, id, 2);
        if (isSuc) {
            // 更新回帖点赞数
            xhyForumReplyPostMapper.incrementLikeCount(id);
        }
        return isSuc;
    }

    @Override
    @Transactional
    public Boolean unlikeReply(Long id, Long userId, Integer shId) {
        // 检查回帖是否存在且属于当前租户
        requireReply(id, shId);
        //执行取消点赞
        Boolean isSuc = forumLikeService.unlike(userId, id, 2);
        if (isSuc) {
            // 更新回帖点赞数
            xhyForumReplyPostMapper.decrementLikeCount(id);
        }
        return isSuc;
    }

    @Override
    public XhyForumReplyPost topReply(Long id, Integer shId) {
        // 检查回帖是否存在且属于当前租户
        XhyForumReplyPost replyPost = requireReply(id, shId);
        // 更新置顶状态
        replyPost.setIsTop(true);
        replyPost.setUpdateTime(new Date());
        xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost);
        return replyPost;
    }

    @Override
    public XhyForumReplyPost untopReply(Long id, Integer shId) {
        // 检查回帖是否存在且属于当前租户
        XhyForumReplyPost replyPost = requireReply(id, shId);
        // 更新置顶状态
        replyPost.setIsTop(false);
        replyPost.setUpdateTime(new Date());
        xhyForumReplyPostMapper.updateByPrimaryKeySelective(replyPost);
        return replyPost;
    }

    @Override
    public void checkDataAuth(XhyPrincipal principal, XhyForumReplyPost existingReply) {
        if (existingReply == null) {
            throw new BizException("回帖不存在");
        }
        // 检查权限：只有创建者或管理员可以修改/删除
        if (!Objects.equals(existingReply.getUserId(), principal.getUserId()) && principal.getIsAdmin() == 0) {
            throw new BizException("无权限操作此回帖");
        }
    }
}
