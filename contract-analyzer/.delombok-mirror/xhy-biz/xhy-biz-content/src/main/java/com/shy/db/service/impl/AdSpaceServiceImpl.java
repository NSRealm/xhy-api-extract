package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpAdSpaceMapper;
import com.shy.db.entity.ZpAdSpace;
import com.shy.db.service.AdSpaceService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/17
 */
@Service
public class AdSpaceServiceImpl implements AdSpaceService, SortDragEnable {

    @Autowired
    private ZpAdSpaceMapper adSpaceMapper;

    @Override
    public List<ZpAdSpace> getList(Integer shId, Boolean online) {
        ZPExample example = new ZPExample(ZpAdSpace.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (online != null) {
            criteria.andEqualTo("online", online);
        }
        example.setOrderByClause("sort_order");
        return adSpaceMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ZpAdSpace adSpace) {
        int maxSort = getMaxSort(adSpace.getShId());
        adSpace.setSortOrder(maxSort + 1);
        adSpace.setCreateTime(new Date());
        adSpace.setUpdateTime(new Date());
        adSpaceMapper.insertSelective(adSpace);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpAdSpace adSpace) {
        // 管理端更新前按 id + 登录租户校验归属，避免仅凭 id 改到别的协会
        ZpAdSpace exist = requireAdSpace(adSpace.getId(), adSpace.getShId());
        adSpace.setShId(exist.getShId());
        adSpace.setUpdateTime(new Date());
        adSpaceMapper.updateByPrimaryKeySelective(adSpace);
        if (adSpace.getDeleted() != null && adSpace.getDeleted()) {
            // 删除后把本协会后续排序前移，shId/sortOrder 必须取库里记录，不能用请求体
            adSpaceMapper.updateSortByAdd(exist.getShId(), exist.getSortOrder());
        }
    }

    /**
     * 清空记录的contentId
     * @param id
     */
    private void delContentById(Integer id) {
        if(id == null){
            return;
        }
        adSpaceMapper.updateById(id, "content_id", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        ZpAdSpace adSpace = requireAdSpace(id, shId);
        List<ZpAdSpace> list = getList(adSpace.getShId(), null);
        arrangeSort(list, sortOrder, id);
        adSpaceMapper.batchUpdateSelective(list);
    }

    @Override
    public ZpAdSpace getDetail(Integer id) {
        // Wx 公开入口没有登录租户，只能按主键读取；后台入口走下面的 tenant 重载
        ZpAdSpace adSpace = adSpaceMapper.selectByPrimaryKey(id);
        if (adSpace == null) {
            return null;
        }
        adSpace.setArticle(adSpace.articleContent());
        return adSpace;
    }

    @Override
    public ZpAdSpace getDetail(Integer id, Integer shId) {
        ZpAdSpace adSpace = adSpaceMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (adSpace == null) {
            return null;
        }
        adSpace.setArticle(adSpace.articleContent());
        return adSpace;
    }

    @Override
    public void batchInsert(List<ZpAdSpace> adSpaces) {
        adSpaceMapper.batchInsertSelective(adSpaces);
    }

    /**
     * 管理端按 id + 登录租户查回广告位，不存在或已删除均视为不可操作。
     */
    private ZpAdSpace requireAdSpace(Integer id, Integer shId) {
        ZpAdSpace adSpace = adSpaceMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (adSpace == null || Boolean.TRUE.equals(adSpace.getDeleted())) {
            throw new ValidateException("参数错误，未找到记录！");
        }
        return adSpace;
    }

    private int getMaxSort(Integer shId) {
        return adSpaceMapper.getMaxSort(shId);
    }


}
