package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.dto.OrderFeeNameDto;
import com.shy.db.dto.RequestFeeTotalDto;
import com.shy.db.entity.XhySignRequestFee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface XhySignRequestFeeMapper extends CustomerMapper<XhySignRequestFee> {
    List<OrderFeeNameDto> getFeeNamesByRequestIds(@Param("requestIds") List<Long> requestIds);

    List<MultiFeeDto> getFeeListByRequestId(@Param("requestId") Long requestId);

    List<MultiFeeDto> getFeeListByRequestIds(@Param("requestIds") List<Long> requestIds);

    void updateRequestFee(@Param("shId") Integer shId, @Param("requestId") Long requestId, @Param("feeId") Long feeId, @Param("buyNum") Integer buyNum, @Param("totalFee") BigDecimal totalFee);

    List<RequestFeeTotalDto> getTotalFeeByRequestId(@Param("requestIds") List<Long> requestIds);
}
