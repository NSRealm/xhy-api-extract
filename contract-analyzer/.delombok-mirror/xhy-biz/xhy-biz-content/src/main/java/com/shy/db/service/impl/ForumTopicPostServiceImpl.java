package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.exception.BizException;
import com.shy.db.dao.XhyForumTopicPostMapper;
import com.shy.db.dto.XhyForumTopicPostDto;
import com.shy.db.entity.XhyForumTopicPost;
import com.shy.db.service.ForumLikeService;
import com.shy.db.service.ForumTopicPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 主题帖服务实现类
 *
 * @author shy
 * @since 2024-04-29
 */
@Service
public class ForumTopicPostServiceImpl implements ForumTopicPostService {

    @Autowired
    private XhyForumTopicPostMapper xhyForumTopicPostMapper;

    @Autowired
    private ForumLikeService forumLikeService;

    @Override
    public PageInfo<XhyForumTopicPostDto> getTopicPostsByCategory(Long categoryId, Integer shId, int pageNum, int pageSize, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<XhyForumTopicPostDto> forumTopicPosts = xhyForumTopicPostMapper.selectTopicPostsWithLike(shId, categoryId, userId);
        return new PageInfo<>(forumTopicPosts);
    }

    @Override
    public XhyForumTopicPostDto getTopicPostById(Long id) {
        return getTopicPostById(id, null);
    }

    @Override
    public XhyForumTopicPostDto getTopicPostById(Long id, Integer shId) {
        if (shId == null) {
            return xhyForumTopicPostMapper.selectTopicPostById(id);
        }
        return xhyForumTopicPostMapper.selectTopicPostByIdWithShId(id, shId);
    }

    /**
     * 管理端按 id + 登录租户校验主题帖，返回实体供后续逻辑复用
     */
    private XhyForumTopicPost requireTopic(Long id, Integer shId) {
        XhyForumTopicPost topicPost = shId == null
                ? xhyForumTopicPostMapper.selectByPrimaryKey(id)
                : xhyForumTopicPostMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (topicPost == null || Boolean.TRUE.equals(topicPost.getDeleted())) {
            throw new BizException("主题帖不存在");
        }
        return topicPost;
    }

    @Override
    public void createTopicPost(XhyForumTopicPost xhyForumTopicPost) {
        xhyForumTopicPost.setDeleted(false);
        Date now = new Date();
        xhyForumTopicPost.setCreateTime(now);
        xhyForumTopicPost.setUpdateTime(now);
        xhyForumTopicPost.setViewCount(0);
        xhyForumTopicPost.setLikeCount(0);
        xhyForumTopicPost.setCommentCount(0);
        xhyForumTopicPostMapper.insertSelective(xhyForumTopicPost);
    }

    @Override
    public void updateTopicPost(XhyForumTopicPost xhyForumTopicPost) {
        Example example = new Example(XhyForumTopicPost.class);
        example.createCriteria()
                .andEqualTo("id", xhyForumTopicPost.getId())
                .andEqualTo("shId", xhyForumTopicPost.getShId())
                .andEqualTo("deleted", false);
        xhyForumTopicPostMapper.updateByExampleSelective(xhyForumTopicPost, example);
    }

    @Override
    public void deleteTopicPost(Long id) {
        // 小程序端旧入口保持“不存在则静默返回”，避免历史调用方因删除空记录报错
        if (getTopicPostById(id) == null) {
            return;
        }
        deleteTopicPost(id, null);
    }

    @Override
    public void deleteTopicPost(Long id, Integer shId) {
        XhyForumTopicPost topicPost = requireTopic(id, shId);
        XhyForumTopicPost updatePost = new XhyForumTopicPost();
        updatePost.setId(id);
        updatePost.setDeleted(true);
        updatePost.setUpdateTime(new Date());
        Example example = new Example(XhyForumTopicPost.class);
        example.createCriteria()
                .andEqualTo("id", id)
                .andEqualTo("shId", topicPost.getShId())
                .andEqualTo("deleted", false);
        xhyForumTopicPostMapper.updateByExampleSelective(updatePost, example);
    }

    @Override
    @Transactional
    public boolean likeTopic(Long userId, Long topicId, Integer shId) {
        // 检查主题帖是否存在且属于当前租户
        requireTopic(topicId, shId);

        //执行点赞
        Boolean isSuc = forumLikeService.like(userId, topicId, 2);

        if(isSuc){
            // 更新主题帖点赞数
            xhyForumTopicPostMapper.incrementLikeCount(topicId);
        }


        return isSuc;
    }

    @Override
    @Transactional
    public boolean unlikeTopic(Long userId, Long topicId, Integer shId) {
        // 检查主题帖是否存在且属于当前租户
        requireTopic(topicId, shId);

        //执行取消点赞
        Boolean isSuc = forumLikeService.unlike(userId, topicId, 1);

        if(isSuc){
            // 更新主题帖点赞数
            xhyForumTopicPostMapper.decrementLikeCount(topicId);
        }

        return isSuc;
    }

    @Override
    public XhyForumTopicPost topTopic(Long id, Integer shId) {
        // 检查主题帖是否存在且属于当前租户
        XhyForumTopicPost topicPost = requireTopic(id, shId);

        // 更新置顶状态
        topicPost.setIsTop(true);
        topicPost.setUpdateTime(new Date());
        xhyForumTopicPostMapper.updateByPrimaryKeySelective(topicPost);

        return topicPost;
    }

    @Override
    public XhyForumTopicPost untopTopic(Long id, Integer shId) {
        // 检查主题帖是否存在且属于当前租户
        XhyForumTopicPost topicPost = requireTopic(id, shId);

        // 更新置顶状态
        topicPost.setIsTop(false);
        topicPost.setUpdateTime(new Date());
        xhyForumTopicPostMapper.updateByPrimaryKeySelective(topicPost);

        return topicPost;
    }

    @Override
    public void checkDataAuth(XhyPrincipal principal, XhyForumTopicPost topicPost) {
        if (topicPost == null) {
            throw new BizException("主题帖不存在");
        }

        // 检查权限：只有主题帖创建者或管理员可以操作
        if (!Objects.equals(topicPost.getUserId(), principal.getUserId()) && principal.getIsAdmin() == 0) {
            throw new BizException("无权限操作此主题帖");
        }
    }
}
