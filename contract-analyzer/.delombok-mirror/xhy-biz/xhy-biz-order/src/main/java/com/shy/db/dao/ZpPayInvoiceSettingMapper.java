package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpPayInvoiceSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpPayInvoiceSettingMapper extends CustomerMapper<ZpPayInvoiceSetting> {

    /**
     * updateByPrimaryKeySelective 会跳过 null，关闭单位优惠时需单独置空
     */
    void clearCompanyDiscount(@Param("id") Integer id);
}
