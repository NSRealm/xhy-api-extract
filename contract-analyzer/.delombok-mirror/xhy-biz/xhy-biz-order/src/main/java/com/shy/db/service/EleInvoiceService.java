package com.shy.db.service;

import com.shy.db.entity.XhyEleInvoiceInfo;

public interface EleInvoiceService {

    Integer insertOrUpdate(XhyEleInvoiceInfo eleInvoice);

    void delete(Integer id);

    XhyEleInvoiceInfo getByShId(Integer shId);

    void updateById(XhyEleInvoiceInfo eleInvoice);
}
