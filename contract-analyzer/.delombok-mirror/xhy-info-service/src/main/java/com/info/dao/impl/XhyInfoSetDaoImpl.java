package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.info.dao.XhyInfoSetDao;
import com.info.entity.bo.XhyInfoSetBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyInfoSet;
import com.info.mapper.XhyInfoSetMapper;
import org.springframework.stereotype.Service;


/**
 * @author 
 * @since 2025-04-09
 */
@Service
public class XhyInfoSetDaoImpl extends XhyBaseDaoImpl<XhyInfoSetMapper, XhyInfoSet, XhyInfoSetBo> implements XhyInfoSetDao {

    @Override
    public XhyPage<XhyInfoSetBo> findPageByInfoId(Integer shId, Integer infoId, Integer page, Integer size, Long sortFieldId) {
        QueryWrapper<XhyInfoSet> wrapper = new QueryWrapper<>();
        wrapper.eq("info_id", infoId).eq("sh_id", shId);
        if (sortFieldId > 0) {
            wrapper.orderByAsc("JSON_EXTRACT(info_result, '$.\"" + sortFieldId + "\"') + 0");
        }
        return this.selectPage(page, size, wrapper);
    }
}
