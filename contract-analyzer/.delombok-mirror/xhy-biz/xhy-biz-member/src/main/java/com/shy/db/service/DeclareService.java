package com.shy.db.service;

import com.shy.db.dto.CertWithFields;
import com.shy.db.spi.order.OrderTitleService;

/**
 * @author zhaoli
 * @desc
 */
public interface DeclareService extends OrderTitleService {

    /**
     * 项目申报发证：组装证书字段（会员答案 + 申报特殊字段 + 所属）
     */
    CertWithFields permitListWithDeclareInfo(Integer shId, Integer certId, Long declareRecordId);
}
