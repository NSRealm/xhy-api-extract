package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySignUpRequestPre;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface XhySignUpRequestPreMapper extends CustomerMapper<XhySignUpRequestPre> {

    XhySignUpRequestPre getLatestPre(@Param("shId") Integer shId,
                                     @Param("suId") Long suId,
                                     @Param("userId") Long userId,
                                     @Param("statusList") List<Integer> statusList);

    List<XhySignUpRequestPre> listActivePreByUser(@Param("shId") Integer shId,
                                                  @Param("suId") Long suId,
                                                  @Param("userId") Long userId,
                                                  @Param("statusList") List<Integer> statusList);

    /**
     * 我的报名：预报名联表 sign_up_user，含已纳入批次记录。
     */
    List<XhySignUpRequestPre> listPreForMyRegistration(@Param("shId") Integer shId,
                                                       @Param("suId") Long suId,
                                                       @Param("userId") Long userId,
                                                       @Param("statusList") List<Integer> statusList);

    List<XhySignUpRequestPre> listPendingPool(@Param("shId") Integer shId,
                                              @Param("suId") Long suId,
                                              @Param("companyId") Long companyId);

    XhySignUpRequestPre selectByIdForUpdate(@Param("id") Long id);

    List<XhySignUpRequestPre> listPendingPoolForUpdate(@Param("shId") Integer shId,
                                                       @Param("suId") Long suId,
                                                       @Param("companyId") Long companyId);

    /**
     * 仅当记录仍处于 oldStatus 时推进状态，返回影响行数供并发抢占判断。
     */
    int updateStatusByIdAndStatus(@Param("id") Long id,
                                  @Param("oldStatus") Integer oldStatus,
                                  @Param("newStatus") Integer newStatus,
                                  @Param("batchRequestId") Long batchRequestId,
                                  @Param("rejectReason") String rejectReason,
                                  @Param("rejectUserId") Long rejectUserId,
                                  @Param("rejectTime") Date rejectTime,
                                  @Param("updateTime") Date updateTime);
}
