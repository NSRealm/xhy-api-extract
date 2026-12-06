package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpPartyMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author jwb
 */
@Mapper
public interface ZpPartyMemberMapper extends CustomerMapper<ZpPartyMember> {

    int getMaxSort(@Param("shId") Integer shId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);
}