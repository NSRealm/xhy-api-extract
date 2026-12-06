package com.shy.db.service;

import com.shy.db.dto.ActivityExpertContractSignDto;
import com.shy.db.vo.ActivityExpertContractContextVo;

public interface ActivityExpertContractService {

    ActivityExpertContractContextVo getContext(Integer shId, Long userId, Long signUpExpertId);

    ActivityExpertContractContextVo sign(Integer shId, Long userId, ActivityExpertContractSignDto signDto);
}
