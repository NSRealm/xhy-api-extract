package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.shy.db.dao.XhyForumCategoryMapper;
import com.shy.db.entity.XhyForumCategory;
import com.shy.db.service.ForumCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;

/**
 * 板块分类服务实现类
 *
 * @author shy
 * @since 2024-04-29
 */
@Service("forumCategoryService")
public class ForumCategoryServiceImpl implements ForumCategoryService {

    @Autowired
    private XhyForumCategoryMapper categoryDao;

    @Override
    public List<XhyForumCategory> getAllCategories(Integer shId) {
        Example example = new Example(XhyForumCategory.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        example.orderBy("createTime").desc();
        return categoryDao.selectByExample(example);
    }

    @Override
    public XhyForumCategory getCategoryById(Long id, Integer shId) {
        Example example = new Example(XhyForumCategory.class);
        example.createCriteria()
                .andEqualTo("id", id)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        List<XhyForumCategory> categories = categoryDao.selectByExample(example);
        return categories.isEmpty() ? null : categories.get(0);
    }

    @Override
    public void createCategory(XhyForumCategory xhyForumCategory) {
        xhyForumCategory.setDeleted(false);
        xhyForumCategory.setCreateTime(new Date());
        xhyForumCategory.setUpdateTime(new Date());
        //获取最大排序值
        if(xhyForumCategory.getSortOrder() != null){
            xhyForumCategory.setSortOrder(getLastSortOrder(xhyForumCategory.getShId())+1);
        }
        categoryDao.insertSelective(xhyForumCategory);
    }

    /**
     * 根据shid获取板块排序最大值
     * @param shId
     * @return
     */
    private Integer getLastSortOrder(Integer shId) {
        PageHelper.startPage(1, 1);
        Example example = new Example(XhyForumCategory.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        example.orderBy("sortOrder").desc();
        List<XhyForumCategory> categories = categoryDao.selectByExample(example);
        if(!CollectionUtils.isEmpty(categories)){
            return categories.get(0).getSortOrder();
        }
        return 0;
    }

    @Override
    public void updateCategory(XhyForumCategory xhyForumCategory) {
        xhyForumCategory.setUpdateTime(new Date());
        Example example = new Example(XhyForumCategory.class);
        example.createCriteria()
                .andEqualTo("id", xhyForumCategory.getId())
                .andEqualTo("shId", xhyForumCategory.getShId())
                .andEqualTo("deleted", false);
        categoryDao.updateByExampleSelective(xhyForumCategory, example);
    }

    @Override
    public void deleteCategory(Long id, Integer shId) {
        XhyForumCategory category = new XhyForumCategory();
        category.setId(id);
        category.setDeleted(true);
        category.setUpdateTime(new Date());
        Example example = new Example(XhyForumCategory.class);
        example.createCriteria()
                .andEqualTo("id", id)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", false);
        categoryDao.updateByExampleSelective(category, example);
    }
}
