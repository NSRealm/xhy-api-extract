package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMeetingSeat;
import com.shy.db.vo.ActivityBanquetCustomer;
import com.shy.db.vo.ActivityResourceMsgVo;
import com.shy.db.vo.ReceiptSendUserVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会议排座Mapper
 *
 * @author lxl
 */
public interface XhyMeetingSeatMapper extends CustomerMapper<XhyMeetingSeat> {

    List<XhyMeetingSeat> getSeatList(@Param("shId") Integer shId, @Param("activityId") Integer activityId,
                                     @Param("rowNum") Integer rowNum, @Param("colNum") Integer colNum);

    List<XhyMeetingSeat> getSeatExportList(@Param("shId") Integer shId, @Param("activityId") Integer activityId,
                                           @Param("rowNum") Integer rowNum, @Param("colNum") Integer colNum);

    void cleanOutRangeSeat(@Param("shId") Integer shId, @Param("activityId") Integer activityId, @Param("rowNum") Integer rowNum, @Param("colNum") Integer colNum);

    /**
     * 宾客列表（未排座）
     *
     * @param jobId 会员等级 id，为空表示不按等级筛选
     */
    List<ActivityBanquetCustomer> getUserListForSeat(@Param("suId") Long suId, @Param("shId") Integer shId, @Param("username") String username,
                                                     @Param("sortType") Integer sortType, @Param("sortFiled") Integer sortFiled,
                                                     @Param("activityId") Integer activityId, @Param("jobId") Integer jobId);

    List<ReceiptSendUserVO> getUsersToNotice(@Param("shId") Integer shId, @Param("activityId") Integer activityId);

    List<Long> getUserIdsToNotice(@Param("shId") Integer shId, @Param("activityId") Integer activityId);

    List<ActivityResourceMsgVo> getMsgVarInfo(@Param("shId") Integer shId, @Param("activityId") Integer activityId);

    /**
     * 根据报名用户id批量清空座位（取消报名/删除报名时调用）
     */
    void clearSeatByActUserIds(@Param("actUserIds") List<Long> actUserIds);
}
