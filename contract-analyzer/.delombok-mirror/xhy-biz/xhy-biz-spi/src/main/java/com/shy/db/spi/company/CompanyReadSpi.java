package com.shy.db.spi.company;

import com.shy.common.bo.CompanyBo;

import java.util.List;
import java.util.Map;

/**
 * 单位只读 SPI。
 */
public interface CompanyReadSpi {


    Map<Long, CompanyBo> getByIds(List<Long> companyIds);

}
