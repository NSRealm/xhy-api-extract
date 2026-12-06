package com.shy.db.service;

import com.shy.db.entity.XhyCompanyParty;
import com.shy.db.entity.XhyUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
public interface CompanyPartyService {

    Map<String, Object> getList(Integer shId, String companyName, Integer page, Integer size);

    Long add(XhyCompanyParty companyParty);

    void update(XhyCompanyParty companyParty);

    int delete(Long id, Integer shId);

    List<XhyUser> findPartyUsers(Integer shId, Long companyId);
}
