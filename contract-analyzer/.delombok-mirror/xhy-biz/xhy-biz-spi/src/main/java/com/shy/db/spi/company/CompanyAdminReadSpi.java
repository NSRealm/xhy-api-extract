package com.shy.db.spi.company;

import java.util.List;

/**
 * 单位管理员/可操作人（会籍语义），供流程等单位审核节点权限校验。
 */
public interface CompanyAdminReadSpi {

    List<Long> getAdminIds(Integer shId, Long companyId);
}
