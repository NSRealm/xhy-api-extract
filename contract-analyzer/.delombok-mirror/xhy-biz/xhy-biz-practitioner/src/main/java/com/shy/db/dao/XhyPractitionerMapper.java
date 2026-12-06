package com.shy.db.dao;

import com.shy.common.dto.PractitionerInfo;
import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.vo.PractitionerItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyPractitionerMapper extends CustomerMapper<XhyPractitioner> {

    List<PractitionerItem> getPractitionerList(@Param("dto") PractitionerSearchDto dto);

    List<PractitionerItem> getPractitionerCompanyList(@Param("dto") PractitionerSearchDto dto);

    void resetAuditStatus(@Param("id") Long id);

    List<PractitionerItem> exportEvaluationList(@Param("shId") Integer shId, @Param("typeId") Long typeId,
                                                @Param("auditStatus") Integer auditStatus, @Param("keyword") String keyword);

    List<PractitionerRegistrationVo> searchPractitioner(@Param("shId") Integer shId, @Param("userIds") List<Long> userIds, @Param("companyId") Long companyId, @Param("practitionerIds") List<Long> practitionerIds);

    List<PractitionerInfo> getPractitionerInfoBySubjectId(@Param("shId") Integer shId, @Param("subjectId") Long subjectId, @Param("subjectType") Integer subjectType);

    List<PractitionerInfo> getCompanyPractitionerType(@Param("shId") Integer shId, @Param("companyIds") List<Long> companyIds);

    List<Long> getApprovedSubjectIds(@Param("shId") Integer shId, @Param("typeId") Long typeId,
                                     @Param("subjectType") Integer subjectType);

    List<PractitionerInfo> searchPractitionerByCompany(@Param("shId") Integer shId, @Param("startLng") Double startLng, @Param("endLng") Double endLng,
                                                       @Param("startLat") Double startLat, @Param("endLat") Double endLat,
                                                       @Param("typeId") Long typeId, @Param("companyName") String companyName);

    List<XhyPractitioner> selectPractitionerWithRegistration(@Param("typeId") Long typeId,
                                                             @Param("practitionerIds") List<Long> practitionerIds,
                                                             @Param("auditStatus") Integer auditStatus);

}
