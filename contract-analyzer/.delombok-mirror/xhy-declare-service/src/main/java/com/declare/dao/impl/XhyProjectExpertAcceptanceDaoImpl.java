package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyProjectExpertAcceptance;
import com.declare.entity.bo.XhyProjectExpertAcceptanceBo;
import com.declare.mapper.XhyProjectExpertAcceptanceMapper;
import com.declare.dao.XhyProjectExpertAcceptanceDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;


/**
 * @author
 * @since 2025-09-11
 */
@Service
public class XhyProjectExpertAcceptanceDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertAcceptanceMapper, XhyProjectExpertAcceptance, XhyProjectExpertAcceptanceBo> implements XhyProjectExpertAcceptanceDao {

    @Override
    public XhyProjectExpertAcceptance getByDeclareIdAndUserId(Long declareId, Long userId) {
        LambdaQueryWrapper<XhyProjectExpertAcceptance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertAcceptance::getDeclareId, declareId).eq(XhyProjectExpertAcceptance::getUserId, userId);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public List<XhyProjectExpertAcceptanceBo> getByDeclareId(Long declarationId, Long groupId) {
        return baseMapper.getByDeclareId(declarationId, groupId);
    }
}
