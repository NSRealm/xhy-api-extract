package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkActivityAgenda;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface TkActivityAgendaMapper extends CustomerMapper<TkActivityAgenda> {

    //    void batchInsert(@Param("list") List<TkActivityAgenda> list);

    void updateSort(@Param("shId") Integer shId, @Param("activityId") Integer activityId, @Param("sortOrder") Integer sortOrder, @Param("upDown") Integer upDown);

    /**
     * 获取上一条或者下一条排序的记录
     *
     * @param shId
     * @param activityId
     * @param sortOrder
     * @param upDown     1上一条 0下一条
     * @return
     */
    TkActivityAgenda getUpDownLine(@Param("shId") Integer shId, @Param("activityId") Integer activityId, @Param("sortOrder") Integer sortOrder, @Param("upDown") Integer upDown);

    void updateAgendaTime(@Param("id") Long id,@Param("startTime")  Date startTime,@Param("endTime")  Date endTime);
}