package com.shy.db.dao;

import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPractitionerRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyPractitionerRegistrationMapper extends CustomerMapper<XhyPractitionerRegistration> {
    XhyPractitionerRegistration getExistRegistration(@Param("practitionerId") Long practitionerId, @Param("userId") Long userId);

    List<PractitionerRegistrationVo> getRegistrationsByCompanyId(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("keyword") String keyword);

    List<PractitionerRegistrationVo> getRegistrations(@Param("shId") Integer shId, @Param("practitionerType") Long practitionerType,
                                                      @Param("registrationType") Integer registrationType, @Param("keyword") String keyword,
                                                      @Param("auditStatus") Integer auditStatus);

    List<PractitionerRegistrationVo> getRegistrationByPractitionerId(@Param("shId") Integer shId, @Param("practitionerId") Long practitionerId, @Param("auditStatus") Integer auditStatus );

    List<PractitionerRegistrationVo> getCompanyRegistrationsByPractitionerId(@Param("shId") Integer shId, @Param("practitionerId") Long practitionerId);

    Integer countPractitionerRegistration(@Param("shId") Integer shId, @Param("auditStatus") Integer auditStatus,  @Param("practitionerType") Integer practitionerType);
}
