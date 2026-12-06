package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpRoleMapper extends CustomerMapper<ZpRole> {

    ZpRole getUpDown(@Param("shId") Integer shId, @Param("sort") Integer sortOrder, @Param("upDown") Integer upDown);

    Integer getMaxSort(@Param("shId") Integer shId);

    List<Integer> selectRoleIdByRoleCode(@Param("shId") Integer shId, @Param("list") List<Integer> list);
}
