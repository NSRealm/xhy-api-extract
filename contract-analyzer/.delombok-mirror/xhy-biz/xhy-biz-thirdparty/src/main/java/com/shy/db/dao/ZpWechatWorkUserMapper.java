package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpWechatWorkUser;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ZpWechatWorkUserMapper extends CustomerMapper<ZpWechatWorkUser> {

    List<Integer> findDistinctShId();

    Date findLastAddTime(@Param("shId") Integer shId);
}