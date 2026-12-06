package com.info.dao;

import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.dto.NavigationItem;
import com.info.entity.po.XhyCategory;

import java.util.List;
import java.util.Map;

/**
 * @author
 * @since 2025-04-23
 */
public interface XhyCategoryDao extends XhyBaseDao<XhyCategory, XhyCategoryBo> {

    void deleteByArticleId(Integer shId, Integer articleId, Integer parentSn);

    void updateOnLineByArticleId(Integer shId, Integer articleId, Integer parentSn, Integer online);

    void checkCategory(List<Integer> categoryIds);

    List<XhyCategoryBo> getCategoryList(Integer shId, Integer parentSn, Integer online, Integer branchId,
                                        Integer type, Integer isList, Integer publishTerm);

    List<XhyCategoryBo> getCategoryList(Integer shId, Integer parentSn, Integer online, Integer branchId,
                                        Integer type);

    List<XhyCategoryBo> getByArticleId(Integer shId, Integer articleId);

    XhyCategoryBo getCategoryByCategorySn(Integer shId, Integer categorySn, Integer branchId, int type);

    /**
     * 获取所有叶子结点的categorySn
     */
    List<Integer> getLeaveList(Integer shId, Integer publishTermAll, Integer parentSn, int type);

    List<Integer> getLeaveList(Integer shId, List<Integer> publishTerm, List<Integer> parentSn);

    XhyPage<XhyCategoryBo> getCategoryPage(Integer shId, Integer parentSn, Integer online, Integer branchId, Integer type,
                                                 Integer isList, Integer publishTerm, Integer page, Integer size);

    List<XhyCategoryBo> getBranchCategoryByCategorySns(Integer shId, List<Integer> categorySns);

    long getPublishCount(Integer shId, Integer parentSn, Integer branchId, Integer type);

    XhyCategoryBo getExistChildCategory(Integer shId, Integer categorySn, Integer branchId, Integer type);

    void updateDeleteSort(Integer shId, Integer parentSn, Integer sort, Integer branchId, Integer type);

    XhyCategoryBo findByCategoryName(Integer shId, String categoryName, Integer parentSn, Integer type);

    void updateBranchCategoryOnline(XhyCategoryBo category);

    long getChildrenCount(Integer categorySn, Integer shId, Integer branchId);

    XhyCategoryBo getUpOrDown_self(Integer shId, Integer parentSn, Integer orderSort, Integer upDown, Integer branchId, Integer type);

    Integer selectPublishTermByCategorySn(Integer categorySn, Integer shId);

    Integer selectMaxOrderSort(Integer shId, Integer parentSn, Integer branchId, Integer type);

    Integer selectMaxCategory(Integer shId, Integer parentSn, Integer type);

    List<XhyCategoryBo> getAllChildren(Integer shId, Integer parentSn, Boolean noSingleArticle, Boolean onlyExpand, Integer branchId, Integer publishTerm, Integer type, Boolean online);

    void deleteCategoryByBranch(Integer shId, Integer branchId);

    Map<Integer, XhyCategoryBo> getByCategorySns(Integer shId, List<Integer> categorySns, Integer branchId, int type);

    Map<Integer, XhyCategoryBo> getByShId(Integer shId);

    List<XhyCategoryBo> getAllOnlineClassroomCategoryList(Integer shId, Integer online, Integer branchId, Integer publishTerm);

    List<XhyCategoryBo> getByParentSn(Integer shId, Integer parentSn, Integer branchId, Integer type);

    List<XhyCategoryBo> getModuleList(Integer shId);

    List<XhyCategoryBo> getArticleCategories(Integer shId, Integer branchId);

    List<XhyCategoryBo> getBranchCategory(Integer shId, Integer branchId, Boolean branchShow);

    List<NavigationItem> getNavTreeByParentSn(Integer shId, Integer parentSn);

    Integer getDeletedCategory(Integer shId, Integer parentSn);

    void deleteById(Integer shId, Integer categoryId);

    List<Integer> getOnlineCategory(Integer shId, Integer type);
}
