package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCertAudit;
import com.shy.db.entity.ZpCert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyCertAuditMapper extends CustomerMapper<XhyCertAudit> {

    List<XhyCertAudit> getList(@Param("shId") Integer shId, @Param("auditType") Integer auditType, @Param("certType") Integer certType);

    List<ZpCert> getCertList(@Param("shId") Integer shId, @Param("auditType") Integer auditType,
                             @Param("certType") Integer certType, @Param("keyword") String keyword);

    /**
     * 按主键更新：其他字段仅在非空时更新；form_id 支持为空也更新
     */
    int updateByIdWithNull(@Param("audit") XhyCertAudit audit);
}