package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyProductMapper extends CustomerMapper<XhyProduct> {

    List<XhyProduct> getList(@Param("shId") Integer shId, @Param("companyName") String companyName, @Param("productName") String productName,@Param("productIds") List<Long> productIds, @Param("audit") Integer audit, @Param("online") Boolean online);

    List<XhyProduct> showList(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("productIds") List<Long> productIds);
}