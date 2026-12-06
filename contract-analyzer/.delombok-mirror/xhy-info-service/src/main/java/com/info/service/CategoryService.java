package com.info.service;

import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.dto.NavigationItem;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
public interface CategoryService {

    List<XhyCategoryBo> getCategoryByParentSn(Integer shId, Integer parentSn, Integer online, Integer branchId, Integer type, Integer isList, Integer publishTerm);

    Map<String, Object> getList(Integer shId, Integer parentSn, Integer page, Integer rows, Integer branchId, Integer type, Integer isList, Integer publishTerm);

    Map<String, Object> getListForWx(Integer shId, Integer parentSn, Integer page, Integer rows, Integer branchId, Integer type, Integer isList, Integer publishTerm);

    XhyCategoryBo getDetail(Integer shId, Integer id);

    void delete(Integer shId, Integer id);

    List<Integer> getLeaveList(Integer shId, Integer publishTerm, Integer parentSn, Integer type);

    void update(XhyCategoryBo guide);

    int online(Integer id, Integer shId);

    void downLine(Integer id, Integer shId);

    XhyCategoryBo add(XhyCategoryBo category);

    Integer selectMaxOrderSort(Integer shId, Integer parentSn, Integer branchId, Integer type);

    List<XhyCategoryBo> getPcNavigationList(Integer shId, Integer branchId, Boolean noSingleArticle, Boolean onlyExpand, Integer publishTerm);

    void initCategory(Integer shId, Integer branchId, Integer chamberType);

    void deleteCategoryByBranch(Integer shId, Integer branchId);

    XhyCategoryBo getCategoryByCategorySn(Integer shId, Integer categorySn, Integer branchId, Integer type);

    Map<Integer, XhyCategoryBo> getByCategorySns(Integer shId, List<Integer> categorySns, Integer branchId, int type);

    List<XhyCategoryBo> getCategoryTreeByParentSn(Integer shId, Integer parentSn, Integer branchId, Boolean noSingleArticle,
                                               Boolean onlyExpand, Integer publishTerm, Integer type, Boolean online);

    void move(Integer shId, Integer id, Integer sortOrder);

    List<XhyCategoryBo> getModuleList(Integer shId);

    List<XhyCategoryBo> getArticleCategories(Integer shId, Integer branchId);

    List<XhyCategoryBo> getBranchCategory(Integer shId, Integer branchId, Boolean branchShow);

    List<NavigationItem> getParentNavItems(Integer shId, Integer parentSn);

    /**
     * 兼容老版本小程序请求首页工具栏和首页模块的在线课堂 栏目层级带来的问题
     *
     * @param shId        商会id
     * @param online      是否上线
     * @param branchId    分会id
     * @param publishTerm 发布终端
     * @return 内容列表的在线课堂栏目
     */
    List<XhyCategoryBo> getAllOnlineClassroomCategoryList(Integer shId, Integer online, Integer branchId,
                                                       Integer publishTerm);

    void setMemberGuideColumn(List<XhyCategoryBo> list, Integer shId, int branchId);

    List<Integer> getOnlineCategory(Integer shId, Integer type);
}
