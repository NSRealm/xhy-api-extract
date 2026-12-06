package com.declare.dao;

import com.declare.entity.po.XhyProjectProcessForm;
import com.declare.entity.bo.XhyProjectProcessFormBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author
 * @since 2025-09-22
 */
public interface XhyProjectProcessFormDao extends XhyBaseDao<XhyProjectProcessForm, XhyProjectProcessFormBo> {

    XhyProjectProcessFormBo getExist(Long declareId, Long processNode, Long projectType);

    List<XhyProjectProcessFormBo> getProcessFormByDeclareIdAndNode(Integer shId, Long declareId, Long processNode);
}
