package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.event.CommentAdviseEvent;
import com.shy.common.event.CommentAdviseEvent.Operate;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpCommentMapper;
import com.shy.db.dto.CommentCountDto;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.AlbumPhotoService;
import com.shy.db.service.CommentService;
import com.shy.db.service.UserPointAutoGrantService;
import com.shy.db.service.strategy.CommentTitleStrategy;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.PhotoWithComment;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/22
 */
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private ZpCommentMapper commentMapper;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;
    @Resource
    private ApplicationContext applicationContext;
    @Autowired
    private AlbumPhotoService photoService;
    @Autowired
    private List<CommentTitleStrategy> titleStrategies;

    private Map<Integer, CommentTitleStrategy> strategyMap;

    @PostConstruct
    public void initTitleStrategies() {
        strategyMap = titleStrategies.stream()
                .collect(Collectors.toMap(CommentTitleStrategy::getType, Function.identity()));
    }

    @Override
    public Map<String, Object> getList(Long subjectId, Integer type, Integer onShow, Integer page, Integer size) {
        return getList(subjectId, type, onShow, page, size, null);
    }

    @Override
    public Map<String, Object> getList(Long subjectId, Integer type, Integer onShow, Integer page, Integer size, Integer shId) {
        PageHelper.startPage(page, size);
        List<ZpComment> commentList = getComments(subjectId, type, onShow, shId);
        setUserInfo(commentList);

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(commentList).getTotal()));
        map.put("list", commentList);
        return map;
    }

    private List<ZpComment> getComments(Long subjectId, Integer type, Integer onShow, Integer shId) {
        ZPExample example = new ZPExample(ZpComment.class);
        Example.Criteria criteria = example.or().andEqualTo("subjectId", subjectId)
                .andEqualTo("type", type).andEqualTo("deleted", false);
        if (onShow != null) {
            criteria.andEqualTo("onShow", onShow);
        }
        // 管理端按登录租户过滤；公开端不传 shId，保留原查询行为
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        example.setOrderByClause("publish_time desc");
        return commentMapper.selectByExample(example);
    }

    private void setUserInfo(List<ZpComment> commentList) {
        if (commentList.isEmpty()) {
            return;
        }
        List<Long> userIds = commentList.stream().map(ZpComment::getUserId).collect(Collectors.toList());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        commentList.forEach(e -> {
            setUserInfo(e, userMap);
        });
    }

    @Override
    public void update(ZpComment comment) {
        commentMapper.updateByPrimaryKeySelective(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ZpComment comment, XhyPrincipal requestUser) {
        comment.setId(SequenceUtils.getLongSequence());
        comment.setPublishTime(new Date());
        comment.setUpdateTime(new Date());
        comment.setUserId(requestUser.getUserId());
        comment.setOnShow(0);

        if (requestUser.getMemberId() > 0) {
            comment.setOnShow(1);
            if (comment.getType() == 1) {
                // 评论转弹幕
                comment.setAdviseTime(new Date());
                applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
                        comment.getSubjectId().intValue(), comment.getId(), requestUser.getUserId(), Operate.REPLY));
            }
            // 添加会员的活跃度积分值
            userPointAutoGrantService.addUserPoint(comment.getShId(), requestUser.getMemberId(), requestUser.getUserId(),
                    comment.getSubjectId(), UserPointEnum.REPLY);
        }
        setCommentTitle(comment);

        commentMapper.insertSelective(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long requestUser) {
        delete(id, requestUser, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long requestUser, Integer shId) {
        ZpComment comment = commentMapper.selectByPrimaryKey(id);
        if (comment == null || (shId != null && !Objects.equals(comment.getShId(), shId))) {
            throw new ValidateException("评论不存在！");
        }
        if (requestUser != null && !requestUser.equals(comment.getUserId())) {
            throw new ValidateException("无操作权限！");
        }
        commentMapper.logicDeleteById(id);

        if (comment.getType() == 1) {
            applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
                    comment.getSubjectId().intValue(), comment.getId(), comment.getUserId(), Operate.DELETE));
        }
    }

    @Override
    public Map<String, Object> getAlbumComments(Integer shId, Integer albumId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<PhotoWithComment> photos = photoService.getPhotosWithComment(albumId, shId);
        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(photos).getTotal()));
        result.put("list", photos);
        return result;
    }

    @Override
    public int getCountBySubjectId(Long articleId, Integer type) {
        ZPExample example = new ZPExample(ZpComment.class);
        example.or().andEqualTo("subjectId", articleId).andEqualTo("type", type)
                .andEqualTo("deleted", 0).andEqualTo("onShow", 1);
        return commentMapper.selectCountByExample(example);
    }

    @Override
    public int getWaitAuditCountByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpComment.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("onShow", 0);
        return commentMapper.selectCountByExample(example);
    }

    @Override
    public Map<String, Object> getAuditList(Integer shId, String keyword, Boolean onShow, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(ZpComment.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (onShow != null) {
            criteria.andEqualTo("onShow", onShow);
        }
        if (StringUtils.isNotBlank(keyword)) {
            example.and().orLike("title", "%" + keyword + "%").orLike("content", "%" + keyword + "%");
        }
        example.setOrderByClause("publish_time desc");
        List<ZpComment> comments = commentMapper.selectByExample(example);

        setUserInfo(comments);

        Map<String, Object> map = new HashMap<>(2);
        map.put("total", PageInfo.of(comments).getTotal());
        map.put("list", comments);
        return map;
    }

    @Override
    public void deleteBySubjectIdAndType(Integer id, int type) {
        ZPExample example = new ZPExample(ZpComment.class);
        example.or().andEqualTo("subjectId", id).andEqualTo("type", type);
        ZpComment comment = new ZpComment();
        comment.setDeleted(true);
        commentMapper.updateByExampleSelective(comment, example);
    }

    @Override
    public void onShow(Long id, Integer onShow) {
        onShow(id, onShow, null);
    }

    @Override
    public void onShow(Long id, Integer onShow, Integer shId) {
        ZpComment comment = commentMapper.selectByPrimaryKey(id);
        if (comment == null || (shId != null && !Objects.equals(comment.getShId(), shId))) {
            throw new ValidateException("未找到评论信息！");
        }
        comment.setOnShow(onShow);
        comment.setUpdateTime(new Date());
        commentMapper.updateByPrimaryKeySelective(comment);
        if (comment.getType() == 1) {
            if (onShow == 1) {
                // 评论转弹幕
                comment.setAdviseTime(new Date());
                applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
                        comment.getSubjectId().intValue(), comment.getId(), comment.getUserId(), Operate.REPLY));
            } else {
                // 删除弹幕
                applicationContext.publishEvent(new CommentAdviseEvent(comment.getShId(),
                        comment.getSubjectId().intValue(), comment.getId(), comment.getUserId(), Operate.DELETE));
            }
        }
    }

    @Override
    public ZpComment getById(Long commentId) {
        return commentMapper.selectByPrimaryKey(commentId);
    }

    @Override
    public void initAdvise(Integer shId, Integer activityId) {
        applicationContext.publishEvent(new CommentAdviseEvent(shId, activityId, Operate.INIT));
    }

    @Override
    public Map<Long, Integer> getCountBySubjectIds(List<Long> ids, int type) {
        List<CommentCountDto> countDtoList = commentMapper.getCountBySubjectIds(ids, type);
        return countDtoList.stream().collect(Collectors.toMap(CommentCountDto::getSubjectId, CommentCountDto::getCommentCount));
    }

    @Override
    public ZpComment getCommentDetail(Long id) {
        ZpComment comment = getById(id);
        if (comment == null || comment.getDeleted()) {
            return null;
        }

        // 收集userId
        List<Long> userIds = Collections.singletonList(comment.getUserId());
        Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
        // 设置用户信息
        setUserInfo(comment, userMap);

        return comment;
    }

    private void setUserInfo(ZpComment comment, Map<Long, UserBo> userMap) {
        UserBo user = userMap.getOrDefault(comment.getUserId(), new UserBo());
        comment.setUsername(StringUtils.isBlank(user.getUsername()) ? "匿名" : user.getUsername());
        comment.setJobName(user.getJobName());
        comment.setOwnAvatar(user.getOwnAvatar());
        comment.setCompanyJob(user.getCompanyJob());
        comment.setCompanyName(user.getCompanyName());
    }

    /**
     * 设置评论标题
     *
     * @param comment 评论实体
     */
    private void setCommentTitle(ZpComment comment) {
        if (comment == null || StringUtils.isNotBlank(comment.getTitle())) {
            return;
        }
        String title = null;
        try {
            CommentTitleStrategy strategy = strategyMap.getOrDefault(comment.getType(), strategyMap.get(1));
            if (strategy != null) {
                title = strategy.getTitle(comment);
            }
        } catch (Exception ignored) {
        }
        comment.setTitle(title);
    }
}
