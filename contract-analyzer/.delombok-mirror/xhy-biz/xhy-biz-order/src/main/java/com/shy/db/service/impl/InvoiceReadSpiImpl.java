package com.shy.db.service.impl;

import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.service.InvoiceService;
import com.shy.db.spi.order.InvoiceReadSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * InvoiceReadSpi 实现 — 包裹 InvoiceService，供会员域通过 SPI 查询发票信息。
 * 临时放在 xhy-db，xhy-db 消除后移入 xhy-biz-order。
 */
@Service
public class InvoiceReadSpiImpl implements InvoiceReadSpi {

    @Autowired
    private InvoiceService invoiceService;

    @Override
    public Map<Long, InvoiceExportDto> getByIds(List<Long> invoiceIds) {
        if (invoiceIds == null || invoiceIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ZpInvoiceRecord> recordMap = invoiceService.getByIds(invoiceIds);
        return recordMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> toDto(e.getValue())
        ));
    }

    private InvoiceExportDto toDto(ZpInvoiceRecord r) {
        InvoiceExportDto dto = new InvoiceExportDto();
        dto.setSpecialTicket(r.getSpecialTicket());
        dto.setStatus(r.getStatus());
        dto.setInvoiceHeader(r.getInvoiceHeader());
        dto.setTaxNumber(r.getTaxNumber());
        dto.setEmail(r.getEmail());
        dto.setRegisterPlace(r.getRegisterPlace());
        dto.setCompanyPhone(r.getCompanyPhone());
        dto.setBank(r.getBank());
        dto.setBankAccount(r.getBankAccount());
        return dto;
    }
}
