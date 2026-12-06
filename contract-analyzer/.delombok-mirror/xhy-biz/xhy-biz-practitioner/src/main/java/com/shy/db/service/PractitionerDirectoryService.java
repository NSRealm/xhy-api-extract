package com.shy.db.service;

import com.shy.common.dto.PractitionerInfo;
import com.shy.common.vo.SearchFieldVo;

import java.util.List;
import java.util.Map;

public interface PractitionerDirectoryService {

    List<SearchFieldVo> getSearchField(Long subjectId);

    List<PractitionerInfo> searchPractitionerByCompany(Integer shId, Double lng, Double lat, Long typeId, String companyName);

    String refreshQrCode(Long practitionerId);

    /**
     * 按租户刷新从业二维码，校验从业人员归属。
     */
    String refreshQrCode(Long practitionerId, Integer shId);

    Map<String, Object> searchPractitionerByCondition(Integer shId, Long practitionerType, List<SearchFieldVo> conditions,
                                                      Integer page, Integer size, boolean canAllEmpty);

    Map<String, Object> searchPractitionerDirectory(Integer shId, Long practitionerType, List<SearchFieldVo> conditions,
                                                    Integer page, Integer size);

    List<SearchFieldVo> getPractitionerDirectorySearchFields(Integer shId, Long practitionerType);
}
