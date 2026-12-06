package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyProjectProcessForm;
import com.declare.entity.bo.XhyProjectProcessFormBo;
import com.declare.mapper.XhyProjectProcessFormMapper;
import com.declare.dao.XhyProjectProcessFormDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.Collections;
import java.util.List;


/**
 * @author
 * @since 2025-09-22
 */
@Service
public class XhyProjectProcessFormDaoImpl extends XhyBaseDaoImpl<XhyProjectProcessFormMapper, XhyProjectProcessForm, XhyProjectProcessFormBo> implements XhyProjectProcessFormDao {

    @Override
    public XhyProjectProcessFormBo getExist(Long declareId, Long processNode, Long projectType) {
        LambdaQueryWrapper<XhyProjectProcessForm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectProcessForm::getDeclareId, declareId)
                .eq(XhyProjectProcessForm::getProcessNode, processNode)
                .eq(XhyProjectProcessForm::getProjectType, projectType);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public List<XhyProjectProcessFormBo> getProcessFormByDeclareIdAndNode(Integer shId, Long declareId, Long processNode) {
        LambdaQueryWrapper<XhyProjectProcessForm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(XhyProjectProcessForm::getShId, shId)
                .eq(XhyProjectProcessForm::getDeclareId, declareId)
                .eq(XhyProjectProcessForm::getProcessNode, processNode)
                .eq(XhyProjectProcessForm::getEnable, 1);
        return selectList(queryWrapper);
    }
}
