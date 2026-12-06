package com.declare.dao;

import com.declare.entity.po.XhyProjectExpertGroup;
import com.declare.entity.bo.XhyProjectExpertGroupBo;
import com.declare.entity.common.XhyBaseDao;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author 
 * @since 2025-09-22
 */
public interface XhyProjectExpertGroupDao extends XhyBaseDao<XhyProjectExpertGroup, XhyProjectExpertGroupBo> {

    List<XhyProjectExpertGroupBo> getByDeclareId(Integer shId, Long declareId, Long groupId);

}
