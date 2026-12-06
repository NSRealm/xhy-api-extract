package com.shy.db.member.spi;

import com.shy.db.service.MemberClassHourService;
import com.shy.db.spi.cert.CertClassHourApplyBo;
import com.shy.db.spi.cert.CertClassHourBindSpi;
import com.shy.db.spi.cert.CertClassHourRecordBo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Service
public class CertClassHourBindSpiImpl implements CertClassHourBindSpi {

    @Resource
    private MemberClassHourService memberClassHourService;

    @Override
    public void bindClassHours(Integer shId, Long userId, Long mcId, List<Long> classHourIds,
                               Integer classHourType, Integer classHourYear) {
        memberClassHourService.bindClassHoursForCert(shId, userId, mcId, classHourIds,
                classHourType, classHourYear);
    }

    @Override
    public void releaseClassHours(Integer shId, Long mcId) {
        // 单条释放复用批量实现，条件统一带 shId
        memberClassHourService.releaseClassHoursForCert(shId, Collections.singletonList(mcId));
    }

    @Override
    public void confirmClassHours(Long mcId) {
        memberClassHourService.confirmClassHoursForCert(mcId);
    }

    @Override
    public List<CertClassHourRecordBo> getClassHourRecordsByMcId(Integer shId, Long mcId) {
        return memberClassHourService.getClassHourRecordsByMcId(shId, mcId);
    }

    @Override
    public CertClassHourApplyBo resolveApplyClassHours(Integer shId, Long userId, List<Long> classHourIds,
                                                       Long allowOccupiedMcId) {
        return memberClassHourService.resolveApplyClassHours(shId, userId, classHourIds, allowOccupiedMcId);
    }
}
