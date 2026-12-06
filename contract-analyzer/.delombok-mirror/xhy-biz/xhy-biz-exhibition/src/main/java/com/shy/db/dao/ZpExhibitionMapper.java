package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpExhibition;
import org.apache.ibatis.annotations.Param;

public interface ZpExhibitionMapper extends CustomerMapper<ZpExhibition> {

    void clearActivityConfig(@Param("exhibitionId") Long exhibitionId);

    void clearInfoQuestionId(@Param("exhibitionId") Long exhibitionId);

}