package com.shy.db.service;

import com.shy.db.dto.ActivityExpertInvoiceCreateDto;
import com.shy.db.vo.ActivityExpertInvoiceContextVo;

public interface ActivityExpertInvoiceService {

    ActivityExpertInvoiceContextVo getContext(Integer shId, Long userId, Long signUpExpertId);

    ActivityExpertInvoiceContextVo create(Integer shId, Long userId, ActivityExpertInvoiceCreateDto createDto);
}
