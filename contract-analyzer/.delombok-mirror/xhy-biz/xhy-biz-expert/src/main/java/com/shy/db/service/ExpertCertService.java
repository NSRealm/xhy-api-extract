package com.shy.db.service;

import com.shy.db.bo.BatchCreateCertResultBo;

/**
 * 专家证书
 */
public interface ExpertCertService {

    /**
     * 批量生成专家证书（单批，按专家 id 游标推进）：返回本批统计与游标状态，
     * 调用方按 hasMore 连续调用直到 false（bug 7459）
     */
    BatchCreateCertResultBo batchCreateCert(Integer shId);

    void genExpertCert(Integer shId, Long expertId);
}
