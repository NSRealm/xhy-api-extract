package com.shy.db.service.impl;

import com.shy.db.dao.XhyForumLikeMapper;
import com.shy.db.entity.XhyForumLike;
import com.shy.db.service.ForumLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;

/**
 * 点赞服务实现类
 */
@Service
public class ForumLikeServiceImpl implements ForumLikeService {

    @Autowired
    private XhyForumLikeMapper xhyForumLikeMapper;

    @Override
    @Transactional
    public Boolean like(Long userId, Long targetId, Integer targetType) {
        // 获取点赞记录 包括已删除的记录
        List<XhyForumLike> existingLikes = selectByIdAndTypeWithDeleted(userId, targetId, targetType);
        // 检查是否存在有效的点赞记录
        XhyForumLike updateForumLike = null;
        for (XhyForumLike like : existingLikes) {
            //存在有效记录直接返回
            if(Boolean.FALSE.equals(like.getDeleted())){
                return false;
            }else{
                //获取已存在但被删除的记录
                updateForumLike = like;
            }
        }
        //更新已存在但被删除的记录 为有效
        int res = 0;
        if(updateForumLike != null){
            updateForumLike.setDeleted(Boolean.FALSE);
            res = xhyForumLikeMapper.updateByPrimaryKeySelective(updateForumLike);
        }else{
            // 创建新的点赞记录
            XhyForumLike xhyForumLike = new XhyForumLike();
            xhyForumLike.setUserId(userId);
            xhyForumLike.setTargetId(targetId);
            xhyForumLike.setTargetType(targetType);
            xhyForumLike.setDeleted(false);
            Date now = new Date();
            xhyForumLike.setCreateTime(now);
            xhyForumLike.setUpdateTime(now);
            res = xhyForumLikeMapper.insertSelective(xhyForumLike);
        }

        return res > 0;
    }

    @Override
    @Transactional
    public Boolean unlike(Long userId, Long targetId, Integer targetType) {
        // 查找点赞记录
        List<XhyForumLike> existingLikes = selectByIdAndType(userId, targetId, targetType);

        if (!existingLikes.isEmpty()) {
            // 软删除点赞记录
            XhyForumLike xhyForumLike = new XhyForumLike();
            xhyForumLike.setId(existingLikes.get(0).getId());
            xhyForumLike.setDeleted(true);
            xhyForumLike.setUpdateTime(new Date());

            return xhyForumLikeMapper.updateByPrimaryKeySelective(xhyForumLike) > 0;
        }
        return false;
    }

    /**
     * 根据id和类型查询点赞记录
     * @param userId 用户id
     * @param targetId 业务id
     * @param targetType 1:主题帖 2:回复
     * @return
     */
    @Override
    public List<XhyForumLike> selectByIdAndType(Long userId, Long targetId, Integer targetType) {
        Example example = new Example(XhyForumLike.class);
        example.createCriteria()
                .andEqualTo("userId", userId)
                .andEqualTo("targetId", targetId)
                .andEqualTo("targetType", targetType)
                .andEqualTo("deleted", false);
        return xhyForumLikeMapper.selectByExample(example);
    }

    /**
     * 根据id和类型查询点赞记录 包括已删除的记录
     * @param userId 用户id
     * @param targetId 业务id
     * @param targetType 1:主题帖 2:回复
     * @return
     */
    @Override
    public List<XhyForumLike> selectByIdAndTypeWithDeleted(Long userId, Long targetId, Integer targetType) {
        Example example = new Example(XhyForumLike.class);
        example.createCriteria()
                .andEqualTo("userId", userId)
                .andEqualTo("targetId", targetId)
                .andEqualTo("targetType", targetType);
        return xhyForumLikeMapper.selectByExample(example);
    }

    /**
     * 插入点赞记录
     * @param xhyForumLike
     * @return
     */
    @Override
    public int insertSelective(XhyForumLike xhyForumLike){
        return xhyForumLikeMapper.insertSelective(xhyForumLike);
    }

    /**
     * 根据id更新点赞记录
     * @param xhyForumLike
     * @return
     */
    @Override
    public int updateSelectiveById(XhyForumLike xhyForumLike){
        return xhyForumLikeMapper.updateByPrimaryKeySelective(xhyForumLike);
    }

}
