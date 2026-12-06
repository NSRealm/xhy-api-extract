package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpGroupMapper extends CustomerMapper<ZpGroup> {

    Integer getMaxSort(Integer shId);

    void updateSortByDelete(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);

    /**
     * 交换两条记录的sortOrder
     *
     * @param id    带交换的记录id
     * @param theId 带交换的记录id
     */
    void updateGroupSortByIds(@Param("id") Long id, @Param("theId") Long theId);
}
