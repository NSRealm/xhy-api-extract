package com.shy.db.service;

import java.util.List;

/**
 * 专家编号生成
 */
public interface ExpertNoService {

    String genExpertNo(Integer shId, Long expertInfoId);

    void batchGenExpertNo(Integer shId, List<Long> expertInfoIds, String lockKey);
}
