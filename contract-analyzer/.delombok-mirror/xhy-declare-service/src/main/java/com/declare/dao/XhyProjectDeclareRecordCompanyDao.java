package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclareRecordCompanyBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclareRecordCompany;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author
 * @since 2024-02-22
 */
public interface XhyProjectDeclareRecordCompanyDao extends XhyBaseDao<XhyProjectDeclareRecordCompany, XhyProjectDeclareRecordCompanyBo> {

    List<XhyProjectDeclareRecordCompanyBo> findByFormAnswer(Long recordId, int answerType);

    Map<Long, List<XhyProjectDeclareRecordCompanyBo>> findByRecordIds(List<Long> recordIds, int answerType);

    void deleteRecordCompany(Integer shId, Long recordId);

    Map<Long,String> getNameMapByRecordIds(Integer shId, List<Long> recordIds);

    Map<Long, String> getFirstNameMapByRecordIds(Integer shId, List<Long> recordIds);

    void updateCompanyName(Long recordId, Long answerId, String companyName);

    /**
     * 根据单位名称关键字搜索关联的申报记录ID
     */
    List<Long> findRecordIdsByCompanyKeyword(@Param("shId") Integer shId, @Param("keyword") String keyword);
}
