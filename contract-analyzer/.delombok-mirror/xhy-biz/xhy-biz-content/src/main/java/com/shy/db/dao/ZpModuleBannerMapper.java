package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpModuleBanner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author jwb
 */
@Mapper
public interface ZpModuleBannerMapper extends CustomerMapper<ZpModuleBanner> {

    int getMaxSort(@Param("shId") Integer shId, @Param("moduleType") Short moduleType);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("moduleType") Short moduleType,
                            @Param("sortOrder") Integer sortOrder);

    //    ZpModuleBanner getUpOrDown(@Param("shId") Integer shId, @Param("sortOrder") Short sortOrder,
    //                               @Param("moduleType") Short moduleType, @Param("upDown") Integer upDown);
}