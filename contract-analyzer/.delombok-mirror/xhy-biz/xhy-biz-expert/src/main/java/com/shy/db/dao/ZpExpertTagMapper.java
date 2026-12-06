package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExpertTag;
import com.shy.db.vo.ExpertDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpExpertTagMapper extends CustomerMapper<ZpExpertTag> {

    ExpertDetail getTagByExpertId(@Param("expertId") Long expertId, @Param("showCloseTag") boolean showCloseTag);

    List<Long> getNotShowExpertIds(@Param("shId") Integer shId);

    List<Long> getExpertIdsByTagId(@Param("shId") Integer shId, @Param("tagId") Integer tagId);
}
