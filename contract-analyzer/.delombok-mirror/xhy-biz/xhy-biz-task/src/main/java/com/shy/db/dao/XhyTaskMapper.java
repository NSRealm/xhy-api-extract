package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyTaskMapper extends CustomerMapper<XhyTask> {
    
    /**
     * 更新任务信息，支持空值更新
     * 当startTime、endTime为空时更新空值，其它不为空时更新
     * @param task 任务信息
     * @return 更新的记录数
     */
    int updateByIdWithNull(XhyTask task);

    /**
     * Console 任务列表：与议事表决分组列表一致，不展示「申报终审终评议事表决」绑定的任务
     * （关联 {@code xhy_vote_group.declare_id} 非空的议事表决任务）。
     *
     * @param shId         协会 id
     * @param title        标题模糊条件，可空
     * @param voteLinkType 消息类型中议事表决类型值
     */
    List<XhyTask> selectTaskListExcludeDeclareLinkedVote(@Param("shId") Integer shId,
                                                         @Param("title") String title,
                                                         @Param("voteLinkType") int voteLinkType);
}
