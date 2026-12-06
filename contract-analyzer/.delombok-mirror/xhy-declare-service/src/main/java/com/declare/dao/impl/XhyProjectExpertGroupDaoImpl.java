package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyProjectExpertGroup;
import com.declare.entity.bo.XhyProjectExpertGroupBo;
import com.declare.mapper.XhyProjectExpertGroupMapper;
import com.declare.dao.XhyProjectExpertGroupDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;


/**
 * @author
 * @since 2025-09-22
 */
@Service
public class XhyProjectExpertGroupDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertGroupMapper, XhyProjectExpertGroup, XhyProjectExpertGroupBo> implements XhyProjectExpertGroupDao {

    @Override
    public List<XhyProjectExpertGroupBo> getByDeclareId(Integer shId, Long declareId, Long groupId) {
        LambdaQueryWrapper<XhyProjectExpertGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(XhyProjectExpertGroup::getDeclareId, declareId)
                .eq(XhyProjectExpertGroup::getShId, shId)
                .eq(XhyProjectExpertGroup::getDeleted, 0);
        if (groupId != null) {
            queryWrapper.eq(XhyProjectExpertGroup::getId, groupId);
        }
        return selectList(queryWrapper);
    }

}
