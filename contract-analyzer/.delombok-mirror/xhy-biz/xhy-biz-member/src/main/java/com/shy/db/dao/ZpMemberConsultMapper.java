package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberConsult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpMemberConsultMapper extends CustomerMapper<ZpMemberConsult> {
    List<ZpMemberConsult> selectForStatusChange(@Param("shId") Integer shId, @Param("ids") List<Long> ids);
}
