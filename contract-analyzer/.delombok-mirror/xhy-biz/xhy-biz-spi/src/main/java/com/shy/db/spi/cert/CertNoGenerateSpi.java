package com.shy.db.spi.cert;

import com.shy.common.bo.FormFieldBo;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 证书编号生成 SPI，由 xhy-db 提供实现，避免 cert 模块依赖编号服务所在聚合层。
 */
public interface CertNoGenerateSpi {

    CertNoBatchHandle openBatch(Integer shId, Integer certId);

    String genCertNo(Integer shId, List<FormFieldBo> results, Integer certId);

    interface CertNoBatchHandle {

        String nextNo(List<FormFieldBo> formAnswers);

        void commit();
    }
}
