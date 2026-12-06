package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.vo.AdminMessageSummaryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyUserMessageMapper extends CustomerMapper<XhyUserMessage> {
    List<XhyUserMessage> listAdminMessages(@Param("shId") Integer shId, @Param("userId") Long userId,
                                           @Param("unread") boolean unread);

    XhyUserMessage getAdminMessage(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("id") Long id);

    int readAdminMessage(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("id") Long id);

    AdminMessageSummaryVo getAdminSummary(@Param("shId") Integer shId, @Param("userId") Long userId);
}
