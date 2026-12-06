package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author tanglc
 */
@Mapper
public interface ZpChamberVersionMapper extends CustomerMapper<ZpChamberVersion> {

    /**
     * @param saleId
     * @param version
     * @return 所有商会的小程序版本信息
     */
    List<ZpChamberVersion> getAllVersionList(@Param("saleId") Long saleId, @Param("name") String name,
                                             @Param("version") String version, @Param("supportId") Long supportId,
                                             @Param("auditStatus") Integer auditStatus, @Param("shIdOrder") String shIdOrder);

    List<String> getExistVersions();
}
