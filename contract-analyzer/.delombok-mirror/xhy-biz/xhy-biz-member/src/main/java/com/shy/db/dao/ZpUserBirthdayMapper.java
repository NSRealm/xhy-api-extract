package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpUserBirthday;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpUserBirthdayMapper extends CustomerMapper<ZpUserBirthday> {

    int getCountByDate(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds, @Param("yearStart") Date yearStart,
                       @Param("yearEnd") Date yearEnd);
}