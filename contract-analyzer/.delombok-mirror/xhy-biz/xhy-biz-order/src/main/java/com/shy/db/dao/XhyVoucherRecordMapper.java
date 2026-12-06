package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.spi.order.VoucherRecordInfo;
import com.shy.db.entity.XhyVoucherRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 代金券使用记录Mapper接口
 * @author: system
 */
@Mapper
public interface XhyVoucherRecordMapper extends CustomerMapper<XhyVoucherRecord> {

    /**
     * 根据requestId查询代金券记录 携带优惠券信息
     * @param requestId
     * @return
     */
    List<VoucherRecordInfo> queryRecordWithVoucherInfo(Long requestId);

}
