package com.shy.db.cert.spi;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.service.CertTemplateService;
import com.shy.db.spi.cert.CertTemplateTitleSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CertTemplateTitleSpiImpl implements CertTemplateTitleSpi {

    @Resource
    private CertTemplateService certTemplateService;

    @Override
    public Map<Long, String> getCertNameMapByIds(Integer shId, List<? extends Number> certIds) {
        if (CollUtil.isEmpty(certIds)) {
            return Collections.emptyMap();
        }
        Map<String, String> titleMap = certTemplateService.getTitleMapByIds(certIds, shId);
        if (CollUtil.isEmpty(titleMap)) {
            return Collections.emptyMap();
        }
        Map<Long, String> result = new HashMap<>(titleMap.size());
        titleMap.forEach((id, name) -> {
            if (id != null) {
                result.put(Long.valueOf(id), name);
            }
        });
        return result;
    }
}
