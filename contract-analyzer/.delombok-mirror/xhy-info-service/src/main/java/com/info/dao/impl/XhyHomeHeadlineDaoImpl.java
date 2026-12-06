package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyHomeHeadlineDao;
import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyHomeHeadline;
import com.info.mapper.XhyHomeHeadlineMapper;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * @author 
 * @since 2025-04-23
 */
@Service
public class XhyHomeHeadlineDaoImpl extends XhyBaseDaoImpl<XhyHomeHeadlineMapper, XhyHomeHeadline, XhyHomeHeadlineBo> implements XhyHomeHeadlineDao {

    @Override
    public void deleteByLinkId(String linkId, int type, Integer shId) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getLinkId, linkId).eq(XhyHomeHeadline::getType, type).eq(XhyHomeHeadline::getShId, shId);
        this.remove(wrapper);
    }

    @Override
    public void batchDeleteByLinkId(List<String> linkIds, int type, Integer shId) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyHomeHeadline::getLinkId, linkIds).eq(XhyHomeHeadline::getType, type).eq(XhyHomeHeadline::getShId, shId);
        this.remove(wrapper);
    }

    @Override
    public void updatePublishStatusByLinkId(Integer shId, Integer articleId, int type, Integer publishStatus) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getLinkId, articleId).eq(XhyHomeHeadline::getType, type).eq(XhyHomeHeadline::getShId, shId);

        XhyHomeHeadline record = new XhyHomeHeadline();
        record.setUpline(publishStatus);
        this.update(record, wrapper);
    }

    @Override
    public void batchUpdatePublishStatusByLinkId(List<Integer> articleIds, int type, Integer publishStatus) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyHomeHeadline::getLinkId, articleIds).eq(XhyHomeHeadline::getType, type);

        XhyHomeHeadline record = new XhyHomeHeadline();
        record.setUpline(publishStatus);
        this.update(record, wrapper);
    }

    @Override
    public XhyPage<XhyHomeHeadlineBo> getPage(Integer shId, Integer online, int page, int size) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId);
        if (online != null) {
            if (1 == online) {
                wrapper.eq(XhyHomeHeadline::getUpline, 1).ge(XhyHomeHeadline::getExpiredTime, new Date());
            } else if (0 == online) {
                wrapper.eq(XhyHomeHeadline::getUpline, 0).lt(XhyHomeHeadline::getExpiredTime, new Date());
            }
        }
        wrapper.orderByDesc(XhyHomeHeadline::getCreateTime);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public long getOnlineCount(Integer shId) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId).eq(XhyHomeHeadline::getUpline, 1).ge(XhyHomeHeadline::getExpiredTime, new Date());
        return this.count(wrapper);
    }

    @Override
    public long getTotal(Integer shId) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId);
        return this.count(wrapper);
    }

    @Override
    public List<XhyHomeHeadlineBo> getListForWxHome(Integer shId) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId).eq(XhyHomeHeadline::getUpline, 1).gt(XhyHomeHeadline::getExpiredTime, new Date());
        wrapper.select(XhyHomeHeadline::getId, XhyHomeHeadline::getType, XhyHomeHeadline::getContent, XhyHomeHeadline::getLinkId);
        wrapper.orderByDesc(XhyHomeHeadline::getCreateTime);
        return this.selectList(wrapper);
    }

    @Override
    public XhyHomeHeadlineBo findByLinkId(Integer shId, String linkId, int type) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId).eq(XhyHomeHeadline::getLinkId, linkId).eq(XhyHomeHeadline::getType, type);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public int onlineRecord(List<Long> ids, Integer shId, Integer online) {
        LambdaQueryWrapper<XhyHomeHeadline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeHeadline::getShId, shId).in(XhyHomeHeadline::getId, ids);

        XhyHomeHeadline homeHeadline = new XhyHomeHeadline();
        homeHeadline.setUpline(online);
        this.update(homeHeadline, wrapper);
        return 1;
    }
}
