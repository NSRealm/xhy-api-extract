package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberFollowUp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface ZpMemberFollowUpMapper extends CustomerMapper<ZpMemberFollowUp> {

    /**
     * 根据用户/单位ids查询跟进记录
     * @param shId 协会id
     * @param type 跟进记录类型  0:个人 1:单位
     * @param subjectIds 用户/单位ids
     * @return
     */
    List<ZpMemberFollowUp> getBySubjectIds(@Param("shId") Integer shId,
                                           @Param("type") Integer type,
                                           @Param("subjectIds") List<Long> subjectIds);

    /**
     * 多条件查询跟进记录
     * @return
     */
    List<ZpMemberFollowUp> getList(@Param("shId") Integer shId, @Param("subjectId") Long subjectId, @Param("type") Integer type,
                                   @Param("searchType") Integer searchType, @Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                   @Param("adminId") Long adminId, @Param("keyword") String keyword, @Param("typeId") Long typeId,
                                   @Param("isMember") Boolean isMember);
}
