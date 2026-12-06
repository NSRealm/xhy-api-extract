package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpIntendedUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpIntendedUserMapper extends CustomerMapper<ZpIntendedUser> {
    void updateClickNum(@Param("id") Integer id);
}