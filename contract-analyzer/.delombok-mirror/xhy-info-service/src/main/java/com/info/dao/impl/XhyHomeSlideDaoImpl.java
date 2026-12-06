package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyHomeSlideDao;
import com.info.entity.bo.XhyHomeSlideBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyHomeSlide;
import com.info.mapper.XhyHomeSlideMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author 
 * @since 2025-04-23
 */
@Service
public class XhyHomeSlideDaoImpl extends XhyBaseDaoImpl<XhyHomeSlideMapper, XhyHomeSlide, XhyHomeSlideBo> implements XhyHomeSlideDao {

    @Resource
    private XhyHomeSlideMapper homeSlideMapper;

    @Override
    public void deleteByArticleId(Integer articleId) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getArticleId, articleId).eq(XhyHomeSlide::getDeleted, 0);
        this.remove(wrapper);
    }

    @Override
    public void updatePublishStatusByArticleId(Integer articleId, Integer publishStatus) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getArticleId, articleId);

        XhyHomeSlide homeSlide = new XhyHomeSlide();
        homeSlide.setPublishStatus(publishStatus);

        this.update(homeSlide, wrapper);
    }

    @Override
    public void batchDeleteByArticleId(List<Integer> articleIds) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyHomeSlide::getArticleId, articleIds).eq(XhyHomeSlide::getDeleted, 0);
        this.remove(wrapper);
    }

    @Override
    public void batchUpdatePublishStatusByArticleIds(List<Integer> articleIds, Integer publishStatus) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyHomeSlide::getArticleId, articleIds);

        XhyHomeSlide homeSlide = new XhyHomeSlide();
        homeSlide.setPublishStatus(publishStatus);

        this.update(homeSlide, wrapper);
    }

    @Override
    public List<XhyHomeSlideBo> selectNewListByIsPC(Integer shId, Integer slideType) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getSlideType, slideType);
        wrapper.orderByAsc(XhyHomeSlide::getSortOrder);
        return this.selectList(wrapper);
    }

    @Override
    public long selectNewOnlineCountByIsPC(Integer shId, Integer slideType) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getSlideType, slideType).eq(XhyHomeSlide::getPublishStatus, 1);
        return this.count(wrapper);
    }

    @Override
    public void updateDeleteSort(Integer shId, Integer slideType, Integer orderSort) {
        homeSlideMapper.updateDeleteSort(shId, slideType, orderSort);
    }

    @Override
    public XhyHomeSlideBo getExistByTypeAndArticleId(Integer infoType, Long articleId, Integer shId, Integer slideType) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getInfoType, infoType)
                .eq(XhyHomeSlide::getArticleId, articleId)
                .eq(XhyHomeSlide::getShId, shId)
                .eq(XhyHomeSlide::getSlideType, slideType);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public void updateSortForAdd(Integer shId, Integer slideType, int orderSort) {
        homeSlideMapper.updateSortForAdd(shId, slideType, orderSort);
    }

    @Override
    public List<XhyHomeSlideBo> getWebBanner(Integer shId, Integer slideType) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getPublishStatus, 1);
        if (slideType != null) {
            wrapper.eq(XhyHomeSlide::getSlideType, slideType);
        }
        wrapper.orderByAsc(XhyHomeSlide::getSortOrder);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyHomeSlideBo> selectNewPageByIsPC(Integer shId, Integer slideType, Integer page, Integer size) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getSlideType, slideType);
        wrapper.orderByAsc(XhyHomeSlide::getSortOrder);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public void onlineBySupplyDemand(Long articleId, Integer online) {
        XhyHomeSlideBo slide = new XhyHomeSlideBo();
        slide.setPublishStatus(online == 1 ? 1 : 0);

        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getArticleId, articleId).eq(XhyHomeSlide::getWxPath, 5);
        this.update(slide, wrapper);
    }

    @Override
    public List<XhyHomeSlideBo> findByArticleIdAndWxPath(Long articleId, int wxPath) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getArticleId, articleId).eq(XhyHomeSlide::getWxPath, wxPath);
        return this.selectList(wrapper);
    }

    @Override
    public void deleteByArticleIdAndParentSn(Integer id, Integer parentSn) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getParentSn, parentSn).eq(XhyHomeSlide::getArticleId, id);
        this.remove(wrapper);
    }

    @Override
    public List<XhyHomeSlideBo> findByIdsAndParentSn(List<Integer> articleIds, Integer parentSn) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getParentSn, parentSn).in(XhyHomeSlide::getArticleId, articleIds);
        return this.selectList(wrapper);
    }

    @Override
    public void updatePublishStatusByArticleId(Integer id, int parentSn, Integer publishStatus) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getParentSn, parentSn).eq(XhyHomeSlide::getArticleId, id);

        XhyHomeSlide record = new XhyHomeSlide();
        record.setPublishStatus(publishStatus);
        this.update(record, wrapper);
    }

    @Override
    public void updatePublishStatusByInfoType(Integer articleId, int infoType, int publishStatus) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getInfoType, infoType).eq(XhyHomeSlide::getArticleId, articleId);

        XhyHomeSlide record = new XhyHomeSlide();
        record.setPublishStatus(publishStatus);
        this.update(record, wrapper);
    }

    @Override
    public void deleteByInfoType(Integer articleId, int infoType) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getInfoType, infoType).eq(XhyHomeSlide::getArticleId, articleId);
        this.remove(wrapper);
    }

    @Override
    public void updateSlideImg(Integer articleId, Integer shId, String snapshot, int parentSn) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getArticleId, articleId).eq(XhyHomeSlide::getParentSn, parentSn);
        XhyHomeSlide record = new XhyHomeSlide();
        record.setSlideImg(snapshot);
        this.update(record, wrapper);
    }

    @Override
    public List<XhyHomeSlideBo> getWxList(Integer shId) {
        LambdaQueryWrapper<XhyHomeSlide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyHomeSlide::getShId, shId).eq(XhyHomeSlide::getPublishStatus, 1).eq(XhyHomeSlide::getSlideType, 0);
        wrapper.orderByAsc(XhyHomeSlide::getSortOrder);
        return this.selectList(wrapper);
    }
}
