package com.shy.db.service;

import com.shy.db.entity.XhyForumCategory;

import java.util.List;

/**
 * 板块分类服务接口
 * 提供板块分类的业务操作
 *
 * @author shy
 * @since 2024-04-29
 */
public interface ForumCategoryService {
    /**
     * 获取所有板块分类
     *
     * @param shId 协会ID
     * @return 板块分类列表
     */
    List<XhyForumCategory> getAllCategories(Integer shId);

    /**
     * 根据ID获取板块分类
     *
     * @param id 板块ID
     * @param shId 协会ID
     * @return 板块分类信息
     */
    XhyForumCategory getCategoryById(Long id, Integer shId);

    /**
     * 创建板块分类
     *
     * @param xhyForumCategory 板块分类信息
     */
    void createCategory(XhyForumCategory xhyForumCategory);

    /**
     * 更新板块分类
     *
     * @param xhyForumCategory 板块分类信息
     */
    void updateCategory(XhyForumCategory xhyForumCategory);

    /**
     * 删除板块分类
     *
     * @param id 板块ID
     * @param shId 登录协会ID
     */
    void deleteCategory(Long id, Integer shId);
}
