package com.shy.db.abstracts.search.handler;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.vo.AbstractSubject;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.service.SupplyDemandService;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SupplyDemandSearchHandler implements SubjectSearchHandler {

    private final SupplyDemandService supplyDemandService;

    public SupplyDemandSearchHandler(SupplyDemandService supplyDemandService) {
        this.supplyDemandService = supplyDemandService;
    }

    @Override
    public Map<Long, AbstractSubject> getSubjectMap(Integer shId, List<Long> subjectIds) {
        List<ZpSupplyDemand> supplyDemandsList = supplyDemandService.getByIds(shId, subjectIds);
        if (supplyDemandsList == null || supplyDemandsList.isEmpty()) {
            return new HashMap<>(0);
        }

        return supplyDemandsList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getTitle());
            return subject;
        }).collect(Collectors.toMap(AbstractSubject::getSubjectId, e -> e));
    }

    @Override
    public List<AbstractSubject> getSubjectList(Integer shId, String keyword) {
        List<ZpSupplyDemand> supplyDemandsList = supplyDemandService.getSupplyOrDemandList(shId, keyword);
        if (supplyDemandsList == null || supplyDemandsList.isEmpty()) {
            return new ArrayList<>();
        }

        return supplyDemandsList.stream().map(e -> {
            AbstractSubject subject = new AbstractSubject();
            subject.setSubjectId(e.getId());
            subject.setSubjectName(e.getTitle());
            return subject;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDataById(Integer shId, Long dataSourceId) {
        ZpSupplyDemand supplyDemand = supplyDemandService.findById(dataSourceId);
        return supplyDemand == null ? null : supplyDemand.getTitle();
    }

    @Override
    public SubjectSearchEnum searchSubject() {
        return SubjectSearchEnum.SUPPLY_DEMAND_SEARCH;
    }
}
