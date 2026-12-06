package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyTagSubject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyTagSubjectMapper extends CustomerMapper<XhyTagSubject> {

    List<XhyTagSubject> getBySubjectIds(@Param("shId") Integer shId, @Param("subjectIds") List<Long> subjectIds,
                                        @Param("subjectType") Integer subjectType);

}
