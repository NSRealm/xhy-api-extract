package com.info.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyHomeSlideDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyHomeSlideBo;
import com.info.entity.common.XhyPage;
import com.info.service.HomeSlideService;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/19
 */
@Service
public class HomeSlideServiceImpl implements HomeSlideService, SortDragEnable {

    @Resource
    private XhyHomeSlideDao homeSlideDao;
    @Resource
    private XhyArticleDao articleDao;

    @Override
    public Map<String, Object> getList(Integer shId, Integer slideType) {
        long onlineCount = homeSlideDao.selectNewOnlineCountByIsPC(shId, slideType);
        List<XhyHomeSlideBo> list = homeSlideDao.selectNewListByIsPC(shId, slideType);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", list.size());
        map.put("onlineCount", onlineCount);

        return map;
    }

    @Override
    public XhyHomeSlideBo getDetailById(Integer shId, Integer id) {
        XhyHomeSlideBo slide = homeSlideDao.findById(id);
        if (null == slide) {
            throw new ValidateException("未找到轮播详情！");
        }
        AssertUtils.error(!java.util.Objects.equals(slide.getShId(), shId), "无权查看其他协会的轮播图");

        slide.setCategorySn(slide.getInfoType());
        return slide;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int delete(Integer shId, Integer id) {
        XhyHomeSlideBo slide = homeSlideDao.findById(id);
        if (null == slide) {
            return 0;
        }
        AssertUtils.error(!java.util.Objects.equals(slide.getShId(), shId), "无权删除其他协会的轮播图");

        Integer slideType = slide.getSlideType();
        Integer orderSort = slide.getSortOrder();

        homeSlideDao.removeById(id);

        homeSlideDao.updateDeleteSort(shId, slideType, orderSort);

        return 1;
    }

    @Override
    public int update(XhyHomeSlideBo homeSlide) {
        homeSlide.setSortOrder(null);
        homeSlide.setUpdateTime(new Date());
        homeSlideDao.updateById(homeSlide);
        return 1;
    }

    @Override
    public int update(Integer shId, XhyHomeSlideBo homeSlide) {
        XhyHomeSlideBo existing = homeSlideDao.findById(homeSlide.getId());
        // 只允许修改本协会轮播图
        AssertUtils.error(existing == null || !java.util.Objects.equals(existing.getShId(), shId),
                "轮播图不存在或无操作权限");
        return update(homeSlide);
    }

    @Transactional
    @Override
    public Integer insertNew(XhyHomeSlideBo homeSlide) {
        //新闻活动等列表可重复上轮播，此时需判断是否已经上过轮播
        if (homeSlide.getArticleId() != null) {
            XhyHomeSlideBo exist = homeSlideDao.getExistByTypeAndArticleId(homeSlide.getInfoType(),
                    homeSlide.getArticleId(), homeSlide.getShId(), homeSlide.getSlideType());
            if (exist != null) {
                exist.setPublishStatus(homeSlide.getPublishStatus());
                exist.setSlideImg(homeSlide.getSlideImg());
                exist.setSlideTitle(homeSlide.getSlideTitle());
                exist.setWxPath(homeSlide.getWxPath());
                exist.setParentSn(homeSlide.getParentSn());
                exist.setLink(homeSlide.getLink());
                update(exist);
                return exist.getId();
            }
        }

        Date date = new Date();
        if (homeSlide.getPublishStatus() == 1) {
            if (homeSlide.getPublishTime() == null) {
                homeSlide.setPublishTime(date);
            }
        } else {
            homeSlide.setPublishTime(null);
        }

        // 其他同类型的排序号 +1
        homeSlideDao.updateSortForAdd(homeSlide.getShId(), homeSlide.getSlideType(), 1);
        // 新添加的 轮播排序号 为 1
        homeSlide.setSortOrder(1);
        homeSlideDao.save(homeSlide);

        return homeSlide.getId();
    }


    @Override
    public List<XhyHomeSlideBo> getWebBanner(Integer shId, Integer slideType) {
        return homeSlideDao.getWebBanner(shId, slideType);
    }

    @Override
    public Map<String, Object> getMinaAdminList(Integer shId, Integer slideType, Integer page, Integer size) {
        long onlineCount = homeSlideDao.selectNewOnlineCountByIsPC(shId, slideType);
        XhyPage<XhyHomeSlideBo> rsPage = homeSlideDao.selectNewPageByIsPC(shId, slideType, page, size);

        Map<String, Object> map = new HashMap<>();
        map.put("list", rsPage.getRecords());
        map.put("count", rsPage.getCount());
        map.put("uplineCount", onlineCount);
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onlineBySupplyDemand(Long articleId, Integer online) {
        homeSlideDao.onlineBySupplyDemand(articleId, online);
    }

    @Async
    @Override
    public void deleteBySupplyDemand(Long articleId) {
        List<XhyHomeSlideBo> list = homeSlideDao.findByArticleIdAndWxPath(articleId, 5);
        if (null == list || list.isEmpty()) {
            return;
        }
        for (XhyHomeSlideBo item : list) {
            delete(item.getShId(), item.getId());
        }
    }

    @Override
    public void deleteByArticleId(Integer id, Integer parentSn) {
        homeSlideDao.deleteByArticleIdAndParentSn(id, parentSn);
    }

    @Override
    public void batchDeleteByArticleId(List<Integer> ids, Integer parentSn) {
        List<XhyHomeSlideBo> homeSlideList = homeSlideDao.findByIdsAndParentSn(ids, parentSn);
        if (homeSlideList.isEmpty()) {
            return;
        }
        homeSlideList.forEach(e -> e.setDeleted(1));
        homeSlideDao.batchDelete(homeSlideList);
    }

    @Override
    public void updatePublishStatusByArticleId(Integer id, int parentSn, Integer publishStatus) {
        homeSlideDao.updatePublishStatusByArticleId(id, parentSn, publishStatus);
    }

    @Override
    public void batchUpdatePublishStatusByArticleIds(List<Integer> ids, int parentSn, Integer publishStatus) {
        List<XhyHomeSlideBo> homeSlideList = homeSlideDao.findByIdsAndParentSn(ids, parentSn);
        if (homeSlideList.isEmpty()) {
            return;
        }
        homeSlideList.forEach(e -> e.setPublishStatus(publishStatus));
        homeSlideDao.batchUpdate(homeSlideList);
    }

    @Override
    public void updatePublishStatusByInfoType(Integer articleId, int infoType, int publishStatus) {
        homeSlideDao.updatePublishStatusByInfoType(articleId, infoType, publishStatus);
    }

    @Override
    public void deleteByInfoType(Integer articleId, int infoType) {
        homeSlideDao.deleteByInfoType(articleId, infoType);
    }

    @Override
    public void batchInsert(List<XhyHomeSlideBo> webBanner) {
        homeSlideDao.batchInsert(webBanner);
    }

    @Override
    public void updateSlideImg(Integer articleId, Integer shId, String snapshot, int parentSn) {
        homeSlideDao.updateSlideImg(articleId, shId, snapshot, parentSn);
    }

    @Override
    public List<XhyHomeSlideBo> getWxList(Integer shId, Integer homeSlideNum) {
        List<XhyHomeSlideBo> homeSlideList = homeSlideDao.getWxList(shId);
        //过滤不可见的新闻和活动
        List<XhyHomeSlideBo> newsList = homeSlideList.stream().filter(e -> e.getArticleId() != null).collect(Collectors.toList());
        if (!newsList.isEmpty()) {
            List<Integer> newsIds = newsList.stream().map(XhyHomeSlideBo::getArticleId).map(Long::intValue).collect(Collectors.toList());
            List<XhyArticleBo> articleBos = articleDao.findByIds(newsIds);
            Map<Integer, XhyArticleBo> articleMap = articleBos.stream().collect(Collectors.toMap(XhyArticleBo::getId, e -> e, (a,b) -> a));
            homeSlideList.forEach(e -> e.setRemoteUrl(articleMap.getOrDefault(e.getArticleId().intValue(),new XhyArticleBo()).getRemoteUrl()));
        }

        return homeSlideList.subList(0, Math.min(homeSlideList.size(), homeSlideNum));

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Integer id, Integer publishStatus) {
        XhyHomeSlideBo slide = homeSlideDao.findById(id);
        slide.setPublishStatus(publishStatus);
        if (publishStatus == 1 && slide.getPublishTime() == null) {
            slide.setPublishTime(new Date());
        }
        homeSlideDao.updateById(slide);
    }

    @Override
    public void online(Integer shId, Integer id, Integer publishStatus) {
        XhyHomeSlideBo slide = homeSlideDao.findById(id);
        // 先校验归属，再操作上下线
        AssertUtils.error(slide == null || !java.util.Objects.equals(slide.getShId(), shId),
                "轮播图不存在或无操作权限");
        online(id, publishStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer shId, Integer id, Integer sortOrder) {
        XhyHomeSlideBo homeSlide = homeSlideDao.findById(id);
        if (null == homeSlide) {
            throw new ValidateException("参数错误，未找到轮播数据！");
        }
        AssertUtils.error(!java.util.Objects.equals(homeSlide.getShId(), shId), "无权操作其他协会的轮播图");
        List<XhyHomeSlideBo> slides = homeSlideDao.selectNewListByIsPC(homeSlide.getShId(), homeSlide.getSlideType());
        arrangeSort(slides, sortOrder, id);
        homeSlideDao.batchUpdate(slides);
    }

    @Override
    public void updateWxPathAndSlideImg(Integer shId, long articleId, String appId, String thumbImg, int infoType, int slideType) {
        XhyHomeSlideBo exist = homeSlideDao.getExistByTypeAndArticleId(infoType, articleId, shId, 0);
        if (exist != null) {
            exist.setWxPath(appId);
            exist.setSlideImg(thumbImg);
            homeSlideDao.updateById(exist);
        }
    }

}
