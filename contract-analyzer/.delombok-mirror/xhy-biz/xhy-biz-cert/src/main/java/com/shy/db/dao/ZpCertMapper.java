package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCert;
import com.shy.db.vo.CertAuditVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpCertMapper extends CustomerMapper<ZpCert> {


    List<CertAuditVo> getApplySubject(@Param("shId") Integer shId, @Param("subjectIds") List<Long> subjectIds);

    int updateWithNull(@Param("cert") ZpCert cert);
}
