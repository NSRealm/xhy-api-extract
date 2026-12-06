package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExhibitionCompanyShow;
import com.shy.db.vo.ExhibitionStatVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpExhibitionCompanyShowMapper extends CustomerMapper<ZpExhibitionCompanyShow> {

    List<ExhibitionStatVo> countByExhibitionId(@Param("shId") Integer shId, @Param("exhibitionIds") List<Long> exhibitionIds);
}