package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.vo.ChamberOrderRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface XhyChamberOrderMapper extends CustomerMapper<XhyChamberOrder> {

    List<XhyChamberOrder> getList(@Param("shId") Integer shId, @Param("orderType") Integer orderType);

    List<ChamberOrderRespVo> getOrderListWithInvoice(@Param("goodsIds") List<Integer> goodsIds, @Param("payStatus") Integer payStatus,
                                                     @Param("purchaseType") Integer purchaseType, @Param("chamberName") String chamberName,
                                                     @Param("startTime") String startTime, @Param("endTime") String endTime,
                                                     @Param("payStartTime") String payStartTime, @Param("payEndTime") String payEndTime,
                                                     @Param("adminId") Long adminId, @Param("salesOwnerUserId") Long salesOwnerUserId,
                                                     @Param("onlyInvalid") Boolean onlyInvalid, @Param("sortByPayTime") Boolean sortByPayTime,
                                                     @Param("sslConfigStatus") Integer sslConfigStatus);

    java.math.BigDecimal sumOrderTotalFee(@Param("goodsIds") List<Integer> goodsIds, @Param("payStatus") Integer payStatus,
                                          @Param("purchaseType") Integer purchaseType, @Param("chamberName") String chamberName,
                                          @Param("startTime") String startTime, @Param("endTime") String endTime,
                                          @Param("payStartTime") String payStartTime, @Param("payEndTime") String payEndTime,
                                          @Param("adminId") Long adminId, @Param("salesOwnerUserId") Long salesOwnerUserId,
                                          @Param("onlyInvalid") Boolean onlyInvalid,
                                          @Param("sslConfigStatus") Integer sslConfigStatus);

    /**
     * 财务填报支付时间/收款方：两列整行覆盖（允许置空），不触发任何业务逻辑
     */
    int updateFinanceInfo(@Param("orderId") Integer orderId,
                          @Param("payTimeManual") Date payTimeManual,
                          @Param("payee") Integer payee);

    ZpInvoiceRecord getLastInvoiceInfo(@Param("shId") Integer shId);
}
