package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.ZpMinaBoxCategoryMapper;
import com.shy.db.dao.ZpMinaBoxMapper;
import com.shy.db.entity.ZpMinaBox;
import com.shy.db.entity.ZpMinaBoxCategory;
import com.shy.db.service.MinaBoxService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/16
 */
@Service
public class MinaBoxServiceImpl implements MinaBoxService {

    @Autowired
    private ZpMinaBoxMapper boxMapper;
    @Autowired
    private ZpMinaBoxCategoryMapper categoryMapper;

    @Override
    public void createBox(ZpMinaBox box) {
        box.setCreateTime(new Date());
        box.setUpdateTime(new Date());
        box.setSortOrder((short) (getMaxSort(box.getIconId()) + 1));
        boxMapper.insertSelective(box);
    }

    @Override
    public void updateBox(ZpMinaBox box, Integer shId) {
        requireBox(box.getId(), shId);
        box.setShId(shId);
        updateBox(box);
    }

    @Override
    public void updateBox(ZpMinaBox box) {
        box.setUpdateTime(new Date());
        boxMapper.updateByPrimaryKeySelective(box);
    }

    @Override
    public List<ZpMinaBox> getList(Integer shId, Integer iconId, Boolean online, Integer categoryId) {
        ZPExample example = new ZPExample(ZpMinaBox.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("iconId", iconId)
                .andEqualTo("deleted", 0);
        if (online != null) {
            criteria.andEqualTo("online", online);
        }
        if (categoryId != null) {
            criteria.andEqualTo("categoryId", categoryId);
        }
        example.setOrderByClause("sort_order");
        List<ZpMinaBox> boxes = boxMapper.selectByExample(example);
        if (boxes.isEmpty()) {
            return boxes;
        }
        List<ZpMinaBoxCategory> categoryList = getCategoryList(shId);
        Map<Integer, String> categoryMap = categoryList.stream().collect(Collectors.toMap(ZpMinaBoxCategory::getId, ZpMinaBoxCategory::getCategoryName));
        boxes.forEach(e -> e.setCategoryName(categoryMap.get(e.getCategoryId())));

        return boxes;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer boxId) {
        ZpMinaBox minaBox = boxMapper.selectByPrimaryKey(boxId);
        boxMapper.logicDeleteById(boxId);
        boxMapper.updateSortByDelete(minaBox.getIconId(), minaBox.getSortOrder());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer boxId, Integer shId) {
        ZpMinaBox minaBox = requireBox(boxId, shId);
        boxMapper.logicDeleteById(boxId);
        boxMapper.updateSortByDelete(minaBox.getIconId(), minaBox.getSortOrder());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer boxId, Integer upDown, Integer shId) {
        requireBox(boxId, shId);
        move(boxId, upDown);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer boxId, Integer upDown) {
        ZpMinaBox minaBox = boxMapper.selectByPrimaryKey(boxId);
        ZpMinaBox upOrDown = boxMapper.getUpOrDown("category_id = " + minaBox.getCategoryId() + " and icon_id",
                minaBox.getIconId(), minaBox.getSortOrder().intValue(), upDown);
        if (upOrDown == null) {
            throw new ValidateException("未找到相邻数据，无法移动！");
        }
        Short tmp = minaBox.getSortOrder();
        minaBox.setSortOrder(upOrDown.getSortOrder());
        upOrDown.setSortOrder(tmp);
        boxMapper.updateByPrimaryKeySelective(upOrDown);
        boxMapper.updateByPrimaryKeySelective(minaBox);
    }

    @Override
    public void createBoxCategory(ZpMinaBoxCategory category) {
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        categoryMapper.insertSelective(category);
    }

    @Override
    public void updateBoxCategory(ZpMinaBoxCategory category, Integer shId) {
        requireCategory(category.getId(), shId);
        category.setShId(shId);
        updateBoxCategory(category);
    }

    @Override
    public void updateBoxCategory(ZpMinaBoxCategory category) {
        category.setUpdateTime(new Date());
        categoryMapper.updateByPrimaryKeySelective(category);
    }

    @Override
    public List<ZpMinaBoxCategory> getCategoryList(Integer shId) {
        ZPExample example = new ZPExample(ZpMinaBoxCategory.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return categoryMapper.selectByExample(example);
    }

    @Override
    public List<ZpMinaBoxCategory> getAllList(Integer shId, Integer iconId) {
        List<ZpMinaBoxCategory> categoryList = getCategoryList(shId);
        List<ZpMinaBox> boxList = getList(shId, iconId, true, null);
        Map<Integer, List<ZpMinaBox>> map = boxList.stream().collect(Collectors.groupingBy(ZpMinaBox::getCategoryId));
        categoryList.forEach(e -> e.setBoxes(map.get(e.getId())));
        categoryList.removeIf(e -> e.getBoxes() == null || e.getBoxes().isEmpty());
        return categoryList;
    }

    private ZpMinaBox requireBox(Integer boxId, Integer shId) {
        ZpMinaBox box = boxId == null ? null : boxMapper.selectByPrimaryKeyWithTenant(boxId, shId);
        if (box == null || Boolean.TRUE.equals(box.getDeleted())) {
            throw new ValidateException("未找到收纳盒！");
        }
        return box;
    }

    private ZpMinaBoxCategory requireCategory(Integer categoryId, Integer shId) {
        ZpMinaBoxCategory category = categoryId == null ? null
                : categoryMapper.selectByPrimaryKeyWithTenant(categoryId, shId);
        if (category == null || Boolean.TRUE.equals(category.getDeleted())) {
            throw new ValidateException("未找到收纳盒分类！");
        }
        return category;
    }

    private Short getMaxSort(Integer iconId) {
        return boxMapper.getMaxSort(iconId);
    }

}
