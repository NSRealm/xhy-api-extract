package com.shy.db.service;

import com.shy.db.vo.setupAcceptance.ChamberSetupAcceptanceResultVo;

public interface ChamberSetupAcceptanceService {

    ChamberSetupAcceptanceResultVo getAcceptanceCheckResult(Integer shId);
}
