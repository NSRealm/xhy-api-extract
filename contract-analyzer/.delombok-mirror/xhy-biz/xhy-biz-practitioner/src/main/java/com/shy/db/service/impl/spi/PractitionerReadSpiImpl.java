package com.shy.db.service.impl.spi;

import com.shy.common.dto.PractitionerInfo;
import com.shy.db.service.PractitionerQueryService;
import com.shy.db.spi.practitioner.PractitionerReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 从业机构类型名只读 SPI 实现：委托 PractitionerQueryService 查询已审核从业机构类型并拼接。
 */
@Service
public class PractitionerReadSpiImpl implements PractitionerReadSpi {

    @Autowired
    private PractitionerQueryService practitionerQueryService;

    @Override
    public Map<Long, String> getCompanyApprovedPractitionerTypeNames(Integer shId, List<Long> companyIds) {
        if (shId == null || companyIds == null || companyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        // getCompanyPractitionerType 已按 audit_status=1、subject_type=2、未删除过滤
        Map<Long, List<PractitionerInfo>> companyTypes = practitionerQueryService
                .getCompanyPractitionerType(shId, companyIds);
        if (companyTypes.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, String> result = new HashMap<>();
        companyTypes.forEach((companyId, types) -> result.put(companyId, types.stream()
                // 按从业机构记录创建时间倒序（最新在前，空值排最后），去重后换行拼接（证书字段为多行文本）
                .sorted(Comparator.comparing(PractitionerInfo::getCreateTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(PractitionerInfo::getTypeName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.joining("\n"))));
        return result;
    }
}
