package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyForumLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 点赞DAO接口
 */
@Mapper
public interface XhyForumLikeMapper extends CustomerMapper<XhyForumLike> {

}
