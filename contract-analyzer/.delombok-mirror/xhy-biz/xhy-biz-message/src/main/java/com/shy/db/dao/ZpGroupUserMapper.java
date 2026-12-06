package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpGroupUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ZpGroupUserMapper extends CustomerMapper<ZpGroupUser> {

    List<ZpGroupUser> getGroupUsers(Long groupId);
}
