package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProduct;
import com.shy.db.entity.ZpExhibitionProduct;
import com.shy.db.vo.ExhibitionStatVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpExhibitionProductMapper extends CustomerMapper<ZpExhibitionProduct> {

    List<Long> getSelectedProductIds(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("exhibitionId") Long exhibitionId);

    List<ExhibitionStatVo> countByExhibitionId(@Param("shId") Integer shId, @Param("exhibitionIds") List<Long> exhibitionIds);

    List<XhyProduct> getShowProducts(@Param("shId") Integer shId, @Param("exhibitionId") Long exhibitionId);

    List<XhyProduct> exhibitionProducts(@Param("shId") Integer shId, @Param("exhibitionId") Long exhibitionId, @Param("companyName") String companyName, @Param("productName") String productName);
}