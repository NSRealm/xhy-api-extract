package com.shy.db.service.impl;

import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.MemberBranchQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MemberBranchQueryServiceImpl implements MemberBranchQueryService {

    @Autowired
    private ChamberBranchService chamberBranchService;

    @Override
    public Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName) {
        return chamberBranchService.getBranchMap(shId, needChamberName);
    }

    @Override
    public Integer getBranchType(Integer branchId) {
        return chamberBranchService.getBranchType(branchId);
    }
}
