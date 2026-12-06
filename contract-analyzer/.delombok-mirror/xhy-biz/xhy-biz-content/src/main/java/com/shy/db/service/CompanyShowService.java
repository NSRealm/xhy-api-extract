package com.shy.db.service;

import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpCompanyShow;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/19
 */
public interface CompanyShowService {

    Map<String, Object> getList(Integer shId, String keyword, Integer status, Integer page, Integer size, Integer type, Integer serviceTypeId, Integer classificationId);

    void insert(ZpCompanyShow companyShow);

    void update(ZpCompanyShow companyShow);

    void audit(Integer id, Integer auditStatus, Integer shId);

    void online(Integer id, Boolean publishStatus, Integer shId);

    void delete(Integer id, Integer shId);

    void move(Integer id, Integer sortOrder, Integer shId);

    ZpCompanyShow getById(Integer id);

    ZpCompanyShow getDetail(Integer id);

    ZpCompanyShow getDetail(Integer id, Integer shId);

    Map<Integer, ZpCompanyShow> findByIds(List<Integer> companyShowIds);

    int getAuditCount(Integer shId);

    List<XhyClassification> getTypeListWithUsed(Integer shId);
}
