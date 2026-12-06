package com.shy.db.spi.cert;

import java.util.List;
import java.util.Map;

/**
 * 证书模板名称只读 SPI，供流程域批量回填关联业务名称，避免 process 模块依赖 cert 实现。
 */
public interface CertTemplateTitleSpi {

    /**
     * 批量查询证书模板名称，key 为 certId
     */
    Map<Long, String> getCertNameMapByIds(Integer shId, List<? extends Number> certIds);
}
