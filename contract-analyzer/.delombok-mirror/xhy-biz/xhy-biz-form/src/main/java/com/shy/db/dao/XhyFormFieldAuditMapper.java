package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyFormFieldAudit;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyFormFieldAuditMapper extends CustomerMapper<XhyFormFieldAudit> {

    List<Long> searchProcessIdsByApplySubject(@Param("shId") Integer shId,
                                              @Param("processType") Integer processType,
                                              @Param("applySubject") String applySubject);
}
