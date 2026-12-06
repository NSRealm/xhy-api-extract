package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyArticlePublishRecordDao;
import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticlePublishRecord;
import com.info.mapper.XhyArticlePublishRecordMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * @author 
 * @since 2025-04-23
 */
@Service
public class XhyArticlePublishRecordDaoImpl extends XhyBaseDaoImpl<XhyArticlePublishRecordMapper, XhyArticlePublishRecord, XhyArticlePublishRecordBo> implements XhyArticlePublishRecordDao {

    @Resource
    private XhyArticlePublishRecordMapper articleRecordMapper;

    @Override
    public List<XhyArticlePublishRecordBo> getByArticleIds(Integer shId, List<Integer> articleIds) {
        if (articleIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        LambdaQueryWrapper<XhyArticlePublishRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticlePublishRecord::getShId, shId).in(XhyArticlePublishRecord::getArticleId, articleIds);
        return this.selectList(wrapper);
    }

    @Override
    public void clearTagIdByArticleId(Integer articleId) {
        articleRecordMapper.clearTagIdByArticleId(articleId);
    }

    @Override
    public XhyArticlePublishRecordBo getByArticleId(Integer articleId) {
        LambdaQueryWrapper<XhyArticlePublishRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticlePublishRecord::getArticleId, articleId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public XhyPage<XhyArticlePublishRecordBo> getList(Integer shId, List<Integer> searchArticleIds, Date startTime, Date endTime, Integer page, Integer size) {
        LambdaQueryWrapper<XhyArticlePublishRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticlePublishRecord::getShId, shId);
        if (startTime != null) {
            wrapper.ge(XhyArticlePublishRecord::getPublishTime, startTime);
        }
        if (endTime != null) {
            wrapper.lt(XhyArticlePublishRecord::getPublishTime, endTime);
        }
        if (searchArticleIds != null) {
            wrapper.in(XhyArticlePublishRecord::getArticleId, searchArticleIds);
        }
        wrapper.orderByDesc(XhyArticlePublishRecord::getCreateTime);
        return this.selectPage(page, size, wrapper);
    }
}
