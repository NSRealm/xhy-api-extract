package com.shy.db.service;

import com.shy.db.dto.PractitionerEquipmentDto;
import com.shy.db.vo.PractitionerEquipmentVo;

import java.util.List;

public interface PractitionerEquipmentService {

    List<PractitionerEquipmentVo> list(Integer shId, Long practitionerId);

    void upsert(PractitionerEquipmentDto dto);

    void remove(Integer shId, List<Long> ids);

    void removeByPractitionerIds(List<Long> practitionerIds);

    /**
     * 按从业机构全量替换仪器设备（先软删再新增）；list 为空则清空。
     */
    void replaceAll(Integer shId, Long practitionerId, List<com.shy.common.dto.bizForm.PractitionerEquipmentItem> list);
}
