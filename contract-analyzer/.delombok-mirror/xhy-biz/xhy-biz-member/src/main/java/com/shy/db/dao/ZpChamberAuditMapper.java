package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberAudit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ZpChamberAuditMapper extends CustomerMapper<ZpChamberAudit> {

    /**
     * 审核前锁定入驻申请行，避免多请求同时通过“未审核”检查。
     */
    @Select("select * from zp_chamber_audit where id = #{id} and sh_id = #{shId} and deleted = 0 for update")
    ZpChamberAudit selectByIdAndShIdForUpdate(@Param("id") Long id, @Param("shId") Integer shId);
}
