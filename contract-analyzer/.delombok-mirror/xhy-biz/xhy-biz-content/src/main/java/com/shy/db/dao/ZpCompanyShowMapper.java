package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCompanyShow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpCompanyShowMapper extends CustomerMapper<ZpCompanyShow> {

    void updateSortByAdd(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder,
                         @Param("type") Integer type);

    int getMaxSort(@Param("shId") Integer shId, @Param("type") Integer type);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder,
                            @Param("type") Integer type);

    /**
     * 获取已使用的分类ID列表
     * @param shId 商会ID
     * @return 已使用的分类ID列表
     */
    List<Integer> getUsedClassificationId(@Param("shId") Integer shId);
}