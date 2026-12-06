package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpUserModifyLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpUserModifyLogMapper extends CustomerMapper<ZpUserModifyLog> {

    int getUserModifyUnReadNum(@Param("shId") Integer shId);

    List<ZpUserModifyLog> getUnReadUserModifyLogs(@Param("shId") Integer shId, @Param("keyword") String keyword);

    List<ZpUserModifyLog> getPractitionerModifyRecords(@Param("shId") Integer shId, @Param("practitionerId") Long practitionerId);
}