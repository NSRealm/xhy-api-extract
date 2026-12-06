package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.db.dao.ZpSupplyDemandMapper;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.spi.attend.UserAttendTitleSpi;
import com.shy.db.util.ZPExample;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 供求标题 Provider（content 域）——「我的参与」读侧（kernel）按 code 自动分派，无需反向依赖内容域 Service。
 */
@Component
public class SupplyDemandAttendTitleProvider implements UserAttendTitleSpi {

    @Resource
    private ZpSupplyDemandMapper supplyDemandMapper;

    @Override
    public Map<Long, String> getTitleMapByIds(String code, List<Long> subjectIds, Integer shId) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        // 与迁移前装配层查询语义一致：shId + deleted=0 + id in
        example.and().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andIn("id", subjectIds);
        return supplyDemandMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(ZpSupplyDemand::getId, ZpSupplyDemand::getTitle));
    }

    @Override
    public List<Long> getSubjectIdsByTitle(String code, Integer shId, String titleKeyword) {
        if (shId == null || StrUtil.isBlank(titleKeyword)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpSupplyDemand.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andLike("title", "%" + titleKeyword + "%");
        return supplyDemandMapper.selectByExample(example).stream()
                .map(ZpSupplyDemand::getId)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getSupportedCodes() {
        return Collections.singletonList("supplyDemand");
    }
}
