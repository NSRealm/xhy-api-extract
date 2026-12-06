package com.shy.db.service;

import com.shy.db.entity.XhyFddPrinter;

public interface XhyFddPrinterService {

    XhyFddPrinter getByShId(Integer shId, Boolean check);

    void addOrUpdatePrinter(XhyFddPrinter printer);
}
