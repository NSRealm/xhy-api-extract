package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessGroupUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyProcessGroupUserMapper extends CustomerMapper<XhyProcessGroupUser> {

    List<Long> findGroupByUserId(@Param("shId") Integer shId, @Param("userId") Long userId);

    List<Long> findUserByGroupId(@Param("shId") Integer shId, @Param("groupId") Long groupId);

    List<XhyProcessGroupUser> findAllGroupUsers(@Param("shId") Integer shId, @Param("type") Integer type);


    List<Long> getGroupIdsByUsername(@Param("shId") Integer shId, @Param("expertName") String expertName);
}