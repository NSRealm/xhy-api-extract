package com.shy.db.dao;

import com.shy.common.dto.SmsRechargeInfo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.SmsStatisticsDto;
import com.shy.db.entity.TkSmsRecharge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface TkSmsRechargeMapper extends CustomerMapper<TkSmsRecharge> {

    Integer selectAllMoneyByShId(@Param("shId") int shId);

    SmsStatisticsDto statisticsSms(@Param("saleId") Long saleId, @Param("month") String month);

    List<SmsRechargeInfo> selectRechargeInfoList(@Param("saleId") Long saleId, @Param("month") String month);

}
