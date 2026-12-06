package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.itfc.SortDragEnable;
import com.shy.db.dao.ZpModuleBannerMapper;
import com.shy.db.entity.ZpModuleBanner;
import com.shy.db.service.ModuleBannerService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/23
 */
@Service
public class ModuleBannerServiceImpl implements ModuleBannerService, SortDragEnable {

    @Autowired
    private ZpModuleBannerMapper moduleBannerMapper;

    @Override
    public void insertBanner(ZpModuleBanner banner) {
        int maxSort = getMaxSort(banner.getShId(), banner.getModuleType());
        banner.setSortOrder((maxSort + 1));
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        moduleBannerMapper.insertSelective(banner);
    }

    @Override
    public Map<String, Object> getBannerList(Integer shId, Short moduleType, Boolean online, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpModuleBanner> banners = getModuleBanners(shId, moduleType, online);

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(banners).getTotal()));
        map.put("list", banners);
        return map;
    }

    private List<ZpModuleBanner> getModuleBanners(Integer shId, Short moduleType, Boolean online) {
        ZPExample example = new ZPExample(ZpModuleBanner.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("moduleType", moduleType)
                .andEqualTo("deleted", 0);
        if (online != null) {
            criteria.andEqualTo("online", online);
        }
        example.setOrderByClause("sort_order");
        return moduleBannerMapper.selectByExample(example);
    }

    @Override
    public void updateBanner(ZpModuleBanner banner) {
        // 管理端编辑先按 id + 登录租户校验归属，排序只在 move 中调整
        ZpModuleBanner exist = requireBanner(banner.getId(), banner.getShId());
        banner.setShId(exist.getShId());
        banner.setUpdateTime(new Date());
        banner.setSortOrder(null);
        moduleBannerMapper.updateByPrimaryKeySelective(banner);
    }

    @Override
    public void online(Integer id, Boolean online, Integer shId) {
        ZpModuleBanner exist = requireBanner(id, shId);
        ZpModuleBanner banner = new ZpModuleBanner();
        banner.setId(exist.getId());
        banner.setOnline(online);
        moduleBannerMapper.updateByPrimaryKeySelective(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId) {
        ZpModuleBanner exist = requireBanner(id, shId);
        ZpModuleBanner banner = new ZpModuleBanner();
        banner.setId(exist.getId());
        banner.setDeleted(true);
        moduleBannerMapper.updateByPrimaryKeySelective(banner);
        updateSortByDelete(exist.getShId(), exist.getModuleType(), exist.getSortOrder());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        ZpModuleBanner banner = requireBanner(id, shId);
        List<ZpModuleBanner> moduleBanners = getModuleBanners(banner.getShId(), banner.getModuleType(), null);
        arrangeSort(moduleBanners, sortOrder, id);
        moduleBannerMapper.batchUpdateSelective(moduleBanners);
    }

    private ZpModuleBanner requireBanner(Integer id, Integer shId) {
        ZpModuleBanner banner = moduleBannerMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (banner == null || Boolean.TRUE.equals(banner.getDeleted())) {
            throw new ValidateException("未找到轮播信息！");
        }
        return banner;
    }

    private void updateSortByDelete(Integer shId, Short moduleType, Integer sortOrder) {
        moduleBannerMapper.updateSortByDelete(shId, moduleType, sortOrder);
    }

    private int getMaxSort(Integer shId, Short moduleType) {
        return moduleBannerMapper.getMaxSort(shId, moduleType);
    }
}
