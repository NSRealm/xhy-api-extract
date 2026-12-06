package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMinaBox;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpMinaBoxMapper extends CustomerMapper<ZpMinaBox> {

    Short getMaxSort(@Param("iconId") Integer iconId);

    void updateSortByDelete(@Param("iconId") Integer iconId, @Param("sortOrder") Short sortOrder);
}