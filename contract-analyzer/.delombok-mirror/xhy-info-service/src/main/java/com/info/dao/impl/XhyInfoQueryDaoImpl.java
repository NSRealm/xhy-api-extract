package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyInfoQueryDao;
import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyInfoQuery;
import com.info.mapper.XhyInfoQueryMapper;
import org.springframework.stereotype.Service;


/**
 * @author 
 * @since 2025-04-09
 */
@Service
public class XhyInfoQueryDaoImpl extends XhyBaseDaoImpl<XhyInfoQueryMapper, XhyInfoQuery, XhyInfoQueryBo> implements XhyInfoQueryDao {

    @Override
    public XhyPage<XhyInfoQueryBo> getListByShId(Integer shId, Integer page, Integer size) {
        LambdaQueryWrapper<XhyInfoQuery> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyInfoQuery::getShId, shId);
        wrapper.orderByDesc(XhyInfoQuery::getId);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public XhyInfoQueryBo getExistTitle(Integer shId, String title, Integer id) {
        LambdaQueryWrapper<XhyInfoQuery> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyInfoQuery::getShId, shId).eq(XhyInfoQuery::getTitle, title);
        if(id != null){
            wrapper.ne(XhyInfoQuery::getId, id);
        }
        return this.selectLimitOne(wrapper);
    }
}
