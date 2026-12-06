package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyUserAttend;
import com.shy.db.vo.UserAttendTypeCountVo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface XhyUserAttendMapper extends CustomerMapper<XhyUserAttend> {
    void updateTime(@Param("shId") Integer shId, @Param("subjectType") Integer subjectType, @Param("subjectId") Long subjectId,
                            @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<XhyUserAttend> getUserAttendList(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("subjectType") Integer subjectType,
                                            @Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                            @Param("nameUserIds") List<Long> nameUserIds, @Param("titleSubjectIds") List<Long> titleSubjectIds);

    List<XhyUserAttend> getLatestPublishList(@Param("shId") Integer shId, @Param("userId") Long userId);

    List<XhyUserAttend> getCompanyAttendList(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("subjectType") Integer subjectType,
                                             @Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                             @Param("nameUserIds") List<Long> nameUserIds, @Param("titleSubjectIds") List<Long> titleSubjectIds);

    List<XhyUserAttend> listByCompanyIds(@Param("shId") Integer shId, @Param("companyIds") List<Long> companyIds,
                                         @Param("subjectType") Integer subjectType, @Param("startTime") Date startTime,
                                         @Param("endTime") Date endTime);

    List<XhyUserAttend> listByUserIds(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds,
                                      @Param("subjectType") Integer subjectType, @Param("startTime") Date startTime,
                                      @Param("endTime") Date endTime);

    List<UserAttendTypeCountVo> countUserAttendByType(@Param("shId") Integer shId, @Param("userId") Long userId,
                                                      @Param("subjectType") Integer subjectType,
                                                      @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<UserAttendTypeCountVo> countCompanyAttendByType(@Param("shId") Integer shId, @Param("companyId") Long companyId,
                                                         @Param("subjectType") Integer subjectType,
                                                         @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
