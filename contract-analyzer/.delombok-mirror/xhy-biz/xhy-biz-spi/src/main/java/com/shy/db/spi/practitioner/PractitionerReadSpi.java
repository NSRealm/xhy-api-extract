package com.shy.db.spi.practitioner;

import java.util.List;
import java.util.Map;

/**
 * 从业机构只读 SPI：供 cert 域反向读取单位(companyId)关联的已审核从业机构类型，
 * 避免 cert 依赖 xhy-biz-practitioner（practitioner 已依赖 cert，会成环）。
 */
public interface PractitionerReadSpi {

    /**
     * 按单位 companyIds 批量返回「已审核(audit_status=1)从业机构类型名」。
     * 类型名去重后用换行符拼接（证书该字段为多行文本）；无关联从业机构记录的单位值为空串。
     */
    Map<Long, String> getCompanyApprovedPractitionerTypeNames(Integer shId, List<Long> companyIds);
}
