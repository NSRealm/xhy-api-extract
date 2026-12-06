package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyMeetingSeatLayout;
import org.apache.ibatis.annotations.Param;

/**
 * 会议排座布局配置Mapper
 *
 * @author lxl
 */
public interface XhyMeetingSeatLayoutMapper extends CustomerMapper<XhyMeetingSeatLayout> {

    XhyMeetingSeatLayout selectByActivity(@Param("shId") Integer shId, @Param("activityId") Integer activityId);

    XhyMeetingSeatLayout selectByActivityForUpdate(@Param("shId") Integer shId, @Param("activityId") Integer activityId);

    int clearCheckInAnchorById(@Param("id") Long id);

    int updateCheckInAnchorById(@Param("id") Long id, @Param("anchorRowNum") Integer anchorRowNum,
                                @Param("anchorColNum") Integer anchorColNum);
}
