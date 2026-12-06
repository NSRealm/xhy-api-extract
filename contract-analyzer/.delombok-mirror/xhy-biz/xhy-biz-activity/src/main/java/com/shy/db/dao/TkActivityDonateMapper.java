package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkActivityDonate;
import com.shy.db.vo.ZpActivityDonateUserNameList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TkActivityDonateMapper extends CustomerMapper<TkActivityDonate> {

    List<ZpActivityDonateUserNameList> getDonateListByActivityId(@Param("shId") Integer shId,
                                                                 @Param("activityId") Integer activityId,
                                                                 @Param("confirmStatus") Integer confirmStatus);
}