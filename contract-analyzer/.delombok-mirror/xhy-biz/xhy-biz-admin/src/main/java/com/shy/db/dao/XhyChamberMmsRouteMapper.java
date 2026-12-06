package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyChamberMmsRoute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyChamberMmsRouteMapper extends CustomerMapper<XhyChamberMmsRoute> {

    void updateArticleIdAndCategoryIdNullByIds(@Param("shId") Integer shId,
                                               @Param("ids") List<Long> ids);

}
