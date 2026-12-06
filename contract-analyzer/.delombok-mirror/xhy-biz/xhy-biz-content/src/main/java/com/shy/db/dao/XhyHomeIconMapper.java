package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyHomeIcon;
import org.apache.ibatis.annotations.Param;

public interface XhyHomeIconMapper extends CustomerMapper<XhyHomeIcon> {

    Integer getMaxSort(@Param("shId") Integer shId, @Param("location") Integer location, @Param("subjectId") Long subjectId);

    void updateSortByAdd(@Param("shId") Integer shId,
                         @Param("sortOrder") Integer sortOrder,
                         @Param("location") Integer location,
                         @Param("subjectId") Long subjectId);

    void updateSortByDelete(@Param("shId") Integer shId,
                            @Param("sortOrder") Integer sortOrder,
                            @Param("location") Integer location,
                            @Param("subjectId") Long subjectId);

}