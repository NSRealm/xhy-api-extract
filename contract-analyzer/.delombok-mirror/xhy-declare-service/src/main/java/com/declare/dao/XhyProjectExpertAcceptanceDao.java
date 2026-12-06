package com.declare.dao;

import com.declare.entity.po.XhyProjectExpertAcceptance;
import com.declare.entity.bo.XhyProjectExpertAcceptanceBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author
 * @since 2025-09-11
 */
public interface XhyProjectExpertAcceptanceDao extends XhyBaseDao<XhyProjectExpertAcceptance, XhyProjectExpertAcceptanceBo> {

    XhyProjectExpertAcceptance getByDeclareIdAndUserId(Long declareId, Long userId);

    List<XhyProjectExpertAcceptanceBo> getByDeclareId(Long declarationId, Long groupId);
}
