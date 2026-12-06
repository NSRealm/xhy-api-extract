package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.dto.SignUserFeeNameDto;
import com.shy.db.entity.XhySignUserFee;
import com.shy.db.vo.StatUserFeeVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhySignUserFeeMapper extends CustomerMapper<XhySignUserFee> {
    List<SignUserFeeNameDto> getSignUserFeeNameBySignUserIds(@Param("signUserIds") List<Long> signUserIds);

    List<SignUserFeeDto> getFeeListBySignUserId(@Param("shId") Integer shId, @Param("signUserId") Long signUserId);
    List<SignUserFeeDto> getFeeListBySignUserIds(@Param("shId") Integer shId, @Param("signUserIds") List<Long> signUserIds);

    List<StatUserFeeVo> statUserFee(@Param("shId") Integer shId, @Param("signUserIds") List<Long> signUserIds);

    /**
     * 按支付单查报名费用明细（changeFee/feeName/buyNum），用于电子发票货物行。
     * 自 TkPayNotifyMapper 上提。
     */
    List<XhySignUserFee> getSignUserFees(@Param("shId") Integer shId, @Param("notifyId") Integer notifyId, @Param("goodsName") String goodsName);
}
