package com.shy.db.member.spi;

import com.shy.common.bo.ChamberBranchBo;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.spi.member.ChamberBranchReadSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChamberBranchReadSpiImpl implements ChamberBranchReadSpi {

    @Autowired
    private ChamberBranchService chamberBranchService;

    @Override
    public ChamberBranchBo getById(Integer branchId) {
        if (branchId == null || branchId <= 0) {
            return null;
        }
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        if (branch == null) {
            return null;
        }
        ChamberBranchBo bo = new ChamberBranchBo();
        BeanUtils.copyProperties(branch, bo);
        return bo;
    }

    @Override
    public String getServiceRegionCodeIfServiceCentre(Integer branchId) {
        return chamberBranchService.getServiceRegionCodeIfServiceCentre(branchId);
    }

    @Override
    public Map<Integer, String> getBranchNameMap(Integer shId) {
        // 与老装配层 getBranchMap(shId, true) 语义一致（含总会兜底）
        return chamberBranchService.getBranchMap(shId, true);
    }
}
