package com.info.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.info.dao.XhyArticleCategoryDao;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyCategoryDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyArticleCategoryBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.common.XhyPage;
import com.info.entity.dto.NavigationItem;
import com.info.entity.po.XhyCategory;
import com.info.enums.CategoryEnum;
import com.info.service.CategoryService;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.ClassificationBo;
import com.shy.common.bo.JobBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.MemberClient;
import com.shy.common.enums.BranchTypeEnum;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/7
 */
@Service
public class CategoryServiceImpl implements CategoryService, SortDragEnable {

    @Resource
    private XhyCategoryDao categoryDao;
    @Resource
    private XhyArticleCategoryDao articleCategoryDao;
    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private MemberClient memberClient;
    @Autowired
    private ApiClient apiClient;
    @Autowired
    private ChamberClient chamberClient;

    @Override
    public List<XhyCategoryBo> getCategoryByParentSn(Integer shId, Integer parentSn, Integer online, Integer branchId,
                                                     Integer type, Integer isList, Integer publishTerm) {
        return categoryDao.getCategoryList(shId, parentSn, online, branchId, type, isList, publishTerm);
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer parentSn, Integer page, Integer size, Integer branchId,
                                       Integer type, Integer isList, Integer publishTerm) {
        long onlineCount = categoryDao.getPublishCount(shId, parentSn, branchId, type);

        XhyPage<XhyCategoryBo> rsPage = categoryDao.getCategoryPage(shId, parentSn, null, branchId, type, isList, publishTerm, page, size);

        if (!rsPage.getRecords().isEmpty()) {
            List<Integer> categorySns = rsPage.getRecords().stream().map(XhyCategoryBo::getCategorySn).collect(Collectors.toList());
            List<XhyCategoryBo> branchCategory = categoryDao.getBranchCategoryByCategorySns(shId, categorySns);
            setUsableBranchNames(rsPage.getRecords(), branchCategory);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("list", rsPage.getRecords());
        map.put("count", rsPage.getCount());
        map.put("uplineCount", onlineCount);

        return map;
    }

    public void setUsableBranchNames(List<XhyCategoryBo> result, List<XhyCategoryBo> branchCategory) {
        Map<Integer, List<XhyCategoryBo>> map = branchCategory.stream().collect(Collectors.groupingBy(XhyCategoryBo::getCategorySn));
        result.forEach(e -> {
            List<XhyCategoryBo> categoryList = map.getOrDefault(e.getCategorySn(), new ArrayList<>());
            List<Integer> branchIds = categoryList.stream().map(XhyCategoryBo::getBranchId)
                    .collect(Collectors.toList());
            e.setBranchUsable(branchIds);
        });
    }

    @Override
    public Map<String, Object> getListForWx(Integer shId, Integer parentSn, Integer page, Integer size, Integer branchId, Integer type, Integer isList, Integer publishTerm) {

        XhyPage<XhyCategoryBo> rsPage = categoryDao.getCategoryPage(shId, parentSn, 1, branchId, type, isList, publishTerm, page, size);

        if (!rsPage.getRecords().isEmpty()) {
            List<Integer> categorySns = rsPage.getRecords().stream().map(XhyCategoryBo::getCategorySn).collect(Collectors.toList());
            List<XhyCategoryBo> branchCategory = categoryDao.getBranchCategoryByCategorySns(shId, categorySns);
            setUsableBranchNames(rsPage.getRecords(), branchCategory);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("list", rsPage.getRecords());
        map.put("count", rsPage.getCount());
        if (rsPage.getRecords().size() == 1) {
            Integer listType = rsPage.getRecords().get(0).getIsList();
            map.put("type", listType);
        }
        return map;
    }

    @Override
    public XhyCategoryBo getDetail(Integer shId, Integer id) {
        XhyCategoryBo category = categoryDao.findById(id);
        // 只允许查看本协会栏目
        AssertUtils.error(category == null || !Objects.equals(category.getShId(), shId), "未找到栏目！");
        return category;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer shId, Integer id) {
        XhyCategoryBo category = categoryDao.findById(id);
        if (null == category) {
            throw new ValidateException("未找到栏目！");
        }
        // 只允许删除本协会栏目
        AssertUtils.error(!Objects.equals(category.getShId(), shId), "无权删除其他协会的栏目！");
        if (category.getIsExtend() == 0 && category.getBranchId() == 0) {
            throw new ValidateException("默认栏目无法删除！");
        }
        if (category.getIsList() == 2) {
            XhyCategoryBo childCategory = categoryDao.getExistChildCategory(category.getShId(), category.getCategorySn(), category.getBranchId(), category.getType());
            if (childCategory != null) {
                throw new ValidateException("栏目下存在子栏目，请先删除子栏目！");
            }
        }
        if (category.getIsList() != 2 && category.getType() == 1) {
            //删除文章栏目引用
            articleCategoryDao.deleteArticleCategory(category.getShId(), category.getId());
        }

        Integer parentSn = category.getParentSn();
        Integer orderSort = category.getOrderSort();

        categoryDao.removeById(id);
        //删除分配给分会的栏目
        if (category.getBranchId() == 0 && category.getType() == 1) {
            deleteBranchCategoryByCategorySn(category.getShId(), category.getCategorySn());
        }

        categoryDao.updateDeleteSort(shId, parentSn, orderSort, category.getBranchId(), category.getType());
        if (category.getType() == 1) {
            //官网导航缓存实际 key 带 siteId(PC_WEB_NAVIGATION:{shId}:{siteId})，必须按前缀批量删除
            redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
            redisUtil.batchDel(Constants.PC_WEB_EN_NAVIGATION + shId + ":");
        }
    }

    @Override
    public List<Integer> getLeaveList(Integer shId, Integer publishTerm, Integer parentSn, Integer type) {
        return categoryDao.getLeaveList(shId, publishTerm, parentSn, type);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(XhyCategoryBo category) {
        validCategoryName(category);

        XhyCategoryBo dbCategory = categoryDao.findById(category.getId());
        // 只允许修改本协会栏目，避免仅凭 id 越权
        AssertUtils.error(dbCategory == null || !Objects.equals(dbCategory.getShId(), category.getShId()),
                "无权修改其他协会的栏目！");
        if (category.getIsList() != null && dbCategory.getIsList().intValue() != category.getIsList()) {
            throw new ValidateException("栏目类型不允许修改！");
        }

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + category.getShId() + ":");
        redisUtil.del(Constants.PC_WEB_SETTINGS + category.getShId());
        redisUtil.batchDel(Constants.PC_WEB_EN_NAVIGATION + category.getShId() + ":");
        redisUtil.del(Constants.PC_WEB_EN_SETTINGS + category.getShId());

        categoryDao.updateById(category);

        //更新分会栏目
        category.setCategorySn(dbCategory.getCategorySn());

        updateBranchCategory(category);

        List<XhyCategoryBo> list = categoryDao.getBranchCategoryByCategorySns(category.getShId(), Collections.singletonList(category.getCategorySn()));
        setUsableBranchNames(Collections.singletonList(category), list);
    }


    private void updateBranchCategory(XhyCategoryBo category) {
        //分会只有文章列表栏目，其他直接返回
        if (category.getIsList() == null || category.getIsList() != 1) {
            return;
        }
        if (category.getBranchShow() != null) {
            //关闭分会栏目
            if (!category.getBranchShow()) {
                deleteBranchCategoryByCategorySn(category.getShId(), category.getCategorySn());
            } else {
                List<Integer> branchUsable = category.getBranchUsable();
                if (branchUsable == null || branchUsable.isEmpty()) {
                    //没有分会可用此栏目
                    deleteBranchCategoryByCategorySn(category.getShId(), category.getCategorySn());
                } else {
                    Date now = new Date();
                    List<XhyCategoryBo> branchCategory = categoryDao.getBranchCategoryByCategorySns(category.getShId(), Collections.singletonList(category.getCategorySn()));
                    //需要更新的栏目
                    List<XhyCategoryBo> updateList = branchCategory.stream().filter(e -> branchUsable.contains(e.getBranchId()))
                            .peek(e -> {
                                e.setCategoryName(category.getCategoryName());
                                e.setUpdateTime(now);
                                e.setShowType(category.getShowType());
                            }).collect(Collectors.toList());
                    //需要删除的栏目
                    List<Integer> deleteIds = branchCategory.stream().filter(e -> !branchUsable.contains(e.getBranchId()))
                            .map(XhyCategoryBo::getId)
                            .collect(Collectors.toList());
                    //需要添加的栏目
                    List<Integer> existBranchIds = branchCategory.stream().map(XhyCategoryBo::getBranchId).collect(Collectors.toList());
                    List<XhyCategoryBo> addList = branchUsable.stream().filter(e -> !existBranchIds.contains(e)).map(e -> {
                        XhyCategoryBo cb = new XhyCategoryBo();
                        BeanUtils.copyProperties(category, cb);
                        cb.setBranchId(e);
                        cb.setIsExtend(category.getIsExtend());
                        cb.setOrderSort(category.getOrderSort());
                        cb.setCreateTime(now);
                        cb.setUpdateTime(now);
                        cb.setId(null);
                        return cb;
                    }).collect(Collectors.toList());
                    if (!deleteIds.isEmpty()) {
                        categoryDao.removeByIds(deleteIds);
                    }
                    if (!updateList.isEmpty()) {
                        categoryDao.batchUpdate(updateList);
                    }
                    if (!addList.isEmpty()) {
                        categoryDao.batchInsert(addList);
                    }
                }
            }
        }
    }

    private void deleteBranchCategoryByCategorySn(Integer shId, Integer categorySn) {
        List<XhyCategoryBo> categories = categoryDao.getBranchCategoryByCategorySns(shId, Collections.singletonList(categorySn));

        categories.forEach(e -> delete(shId, e.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int online(Integer id, Integer shId) {
        XhyCategoryBo category = categoryDao.findById(id);
        if (null == category) {
            throw new ValidateException("未找到栏目！");
        }
        // 上线只允许操作本协会栏目
        AssertUtils.error(!Objects.equals(category.getShId(), shId), "无权操作其他协会的栏目！");
        if (category.getIsList() == 2 && !CategoryEnum.moduleCategorySet().contains(category.getCategorySn())) {
            long childrenCount = categoryDao.getChildrenCount(category.getCategorySn(), shId, category.getBranchId());
            if (childrenCount == 0) {
                throw new ValidateException("栏目下暂无子栏目，无法上线！");
            }
        }
        category.setOnline(1);

        categoryDao.updateBranchCategoryOnline(category);

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
        redisUtil.batchDel(Constants.PC_WEB_EN_NAVIGATION + shId + ":");
        return 1;
    }

    @Override
    public void downLine(Integer id, Integer shId) {
        XhyCategoryBo category = categoryDao.findById(id);
        if (null == category) {
            return;
        }
        // 下线只允许操作本协会栏目
        AssertUtils.error(!Objects.equals(category.getShId(), shId), "无权操作其他协会的栏目！");

        category.setOnline(0);

        categoryDao.updateBranchCategoryOnline(category);

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
        redisUtil.batchDel(Constants.PC_WEB_EN_NAVIGATION + shId + ":");

    }

    private void validCategoryName(XhyCategoryBo category) {
        XhyCategoryBo dbCategory = categoryDao.findByCategoryName(category.getShId(), category.getCategoryName(), category.getParentSn(), category.getType());
        AssertUtils.error(dbCategory != null && !dbCategory.getId().equals(category.getId()), "栏目名称重复！");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public XhyCategoryBo add(XhyCategoryBo category) {
        validCategoryName(category);

        Integer shId = category.getShId();
        Integer parentSn = category.getParentSn();
        int type = category.getType() == null ? 1 : category.getType();

        Integer maxCategorySn = selectMaxCategory(shId, parentSn, type);
        Integer categorySn = getCategorySn(parentSn, maxCategorySn);
        //如果返回的栏目是空的说明已达到上限
        if (categorySn == null) {
            //查找被删除的栏目重新使用
            categorySn = categoryDao.getDeletedCategory(shId, parentSn);
            if (categorySn == null) {
                throw new ValidateException("栏目数量已达系统最大限制，无法继续添加！");
            }
        }

        Integer maxOrderSort = selectMaxOrderSort(shId, parentSn, 0, type);

        category.setCategorySn(categorySn);
        category.setOrderSort(maxOrderSort + 1);
        //类型为栏目列表 添加时强制下线
        if (category.getIsList() == 2) {
            category.setOnline(0);
        }
        //设置发布终端
        if (category.getPublishTerm() == null) {
            //二级以上目录
            if (!parentSn.equals(0)) {
                Integer parentPublishTerm = categoryDao.selectPublishTermByCategorySn(category.getParentSn(), category.getShId());
                //继承父级目录
                category.setPublishTerm(parentPublishTerm != null ? parentPublishTerm : Constants.PUBLISH_TERM_ALL);
            }
            //一级目录
            else {
                category.setPublishTerm(Constants.PUBLISH_TERM_ALL);
            }
        }
        //添加栏目到分支机构
        addCategoryToBranch(category);

        categoryDao.save(category);

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
        redisUtil.batchDel(Constants.PC_WEB_EN_NAVIGATION + shId + ":");

        return category;
    }

    private void addCategoryToBranch(XhyCategoryBo category) {
        if (category.getBranchUsable() == null || category.getBranchUsable().isEmpty()) {
            return;
        }
        if (!category.getBranchShow()) {
            return;
        }
        if (category.getIsList() != 1) {
            throw new ValidateException("仅文章列表类型的栏目可分配给分支机构使用！");
        }
        List<XhyCategoryBo> categoryList = category.getBranchUsable().stream().map(e -> {
            XhyCategoryBo cb = new XhyCategoryBo();
            BeanUtils.copyProperties(category, cb);
            cb.setBranchId(e);
            return cb;
        }).collect(Collectors.toList());

        categoryDao.batchInsert(categoryList);
    }

    private Integer getCategorySn(Integer parentSn, Integer maxCategorySn) {
        int categorySn;
        if (null == maxCategorySn) {
            categorySn = parentSn * 100 + 50;
        } else {
            if (parentSn == 0) {
                maxCategorySn = Math.max(maxCategorySn, 50);
                if (maxCategorySn > 98) {
                    return null;
                }
            } else {
                maxCategorySn = Math.max(parentSn * 100 + 50, maxCategorySn);
                if (maxCategorySn % (parentSn * 100) > 98) {
                    return null;
                }
            }
            categorySn = maxCategorySn + 1;
        }
        return categorySn;
    }

    @Override
    public Integer selectMaxOrderSort(Integer shId, Integer parentSn, Integer branchId, Integer type) {
        return categoryDao.selectMaxOrderSort(shId, parentSn, branchId, type);
    }

    private Integer selectMaxCategory(Integer shId, Integer parentSn, Integer type) {
        return categoryDao.selectMaxCategory(shId, parentSn, type);
    }

    @Override
    public List<XhyCategoryBo> getPcNavigationList(Integer shId, Integer branchId, Boolean noSingleArticle, Boolean onlyExpand, Integer publishTerm) {
        return getCategoryTreeByParentSn(shId, 0, branchId, noSingleArticle, onlyExpand, publishTerm, 1, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initCategory(Integer shId, Integer branchId, Integer chamberType) {
        List<XhyCategory> categories = CategoryEnum.toBranchCategory(shId, branchId);
        if (branchId == 0) {
            categories.forEach(e -> e.setCategoryName(e.getCategoryName()
                    .replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberType))));
        } else {
            categories.forEach(e -> e.setCategoryName(e.getCategoryName()
                    .replace(ChamberTypeEnum.COMMERCE.getName(), BranchTypeEnum.getNameByType(chamberType))));
        }
        categories.forEach(e -> {
            categoryDao.save(e);
        });

        List<Integer> chamberGuide = CategoryEnum.getChamberGuide(branchId);
        List<XhyArticleBo> articles = categories.stream().filter(e -> chamberGuide.contains(e.getCategorySn()))
                .map(e -> {
                    XhyArticleBo article = new XhyArticleBo();
                    article.setShId(e.getShId());
                    article.setBranchId(e.getBranchId());
                    article.setCategoryIds(Collections.singletonList(e.getId()));
                    article.setCreateTime(e.getCreateTime());
                    article.setUpdateTime(e.getUpdateTime());
                    return article;
                }).collect(Collectors.toList());
        articles.forEach(e ->{
            articleDao.save(e);
        });
        List<XhyArticleCategoryBo> articleCategories = articles.stream().map(e -> {
            XhyArticleCategoryBo item = new XhyArticleCategoryBo();
            item.setShId(e.getShId());
            item.setCategoryId(e.getCategoryIds().get(0));
            item.setArticleId(e.getId());
            item.setId(SequenceUtils.getLongSequence());
            item.setCreateTime(e.getCreateTime());
            item.setUpdateTime(e.getUpdateTime());
            return item;
        }).collect(Collectors.toList());
        if (!articleCategories.isEmpty()) {
            articleCategoryDao.batchInsert(articleCategories);
        }
    }

    @Override
    public void deleteCategoryByBranch(Integer shId, Integer branchId) {
        categoryDao.deleteCategoryByBranch(shId, branchId);
    }

    @Override
    public XhyCategoryBo getCategoryByCategorySn(Integer shId, Integer categorySn, Integer branchId, Integer type) {
        return categoryDao.getCategoryByCategorySn(shId, categorySn, branchId, type);
    }

    @Override
    public Map<Integer, XhyCategoryBo> getByCategorySns(Integer shId, List<Integer> categorySns, Integer branchId, int type) {
        if (categorySns.isEmpty()) {
            return new HashMap<>(0);
        }
        return categoryDao.getByCategorySns(shId, categorySns, branchId, type);
    }

    @Override
    public List<NavigationItem> getParentNavItems(Integer shId, Integer parentSn) {
        XhyCategoryBo categoryBo = getCategoryByCategorySn(shId, parentSn, 0, 1);
        if (categoryBo == null) {
            return null;
        }
        NavigationItem nav = categoryBo.genNavigationItem();

        List<NavigationItem> child = categoryDao.getNavTreeByParentSn(shId, parentSn);
        nav.setChildren(child);

        return Collections.singletonList(nav);
    }

    @Override
    public List<XhyCategoryBo> getAllOnlineClassroomCategoryList(Integer shId, Integer online, Integer branchId,
                                                              Integer publishTerm) {
        return categoryDao.getAllOnlineClassroomCategoryList(shId, online, branchId, publishTerm);
    }

    @Override
    public void setMemberGuideColumn(List<XhyCategoryBo> list, Integer shId, int branchId) {
        List<JobBo> jobNameList = memberClient.getMemberGuideJobList(shId, branchId);

        List<XhyCategoryBo> categoryList = jobNameList.stream().map(e -> {
            XhyCategoryBo category = new XhyCategoryBo();
            category.setCategoryName(e.getJobName());
            category.setCategorySn(e.getId());
            category.setOnline(1);
            category.setIsList(2);
            return category;
        }).collect(Collectors.toList());

        for (XhyCategoryBo category : list) {
            if (category.getCategorySn().equals(CategoryEnum.MEMBER_GUIDE.getCategorySn())) {
                category.setList(categoryList);
            }
        }
    }

    @Override
    public List<Integer> getOnlineCategory(Integer shId, Integer type) {
        return categoryDao.getOnlineCategory(shId, type);
    }

    @Override
    public List<XhyCategoryBo> getCategoryTreeByParentSn(Integer shId, Integer parentSn, Integer branchId,
                                                      Boolean noSingleArticle, Boolean onlyExpand,
                                                      Integer publishTerm, Integer type, Boolean online) {
        return categoryDao.getAllChildren(shId, parentSn, noSingleArticle, onlyExpand, branchId, publishTerm, type, online);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer shId, Integer id, Integer sortOrder) {
        if (sortOrder < 1) {
            throw new ValidateException("排序号需要为正数！");
        }
        XhyCategoryBo category = categoryDao.findById(id);
        if (category == null) {
            throw new ValidateException("未找到栏目！");
        }
        // 排序只允许操作本协会栏目
        AssertUtils.error(!Objects.equals(category.getShId(), shId), "无权操作其他协会的栏目！");
        List<XhyCategoryBo> categoryList = categoryDao.getByParentSn(category.getShId(), category.getParentSn(), category.getBranchId(), category.getType());
        //移除新闻栏目以外的默认栏目
        categoryList.removeIf(e -> e.getParentSn() == 0 && e.getIsExtend() == 0 && !e.getCategorySn().equals(CategoryEnum.NEWS_EVENT.getCategorySn()));
        arrangeSort(categoryList, sortOrder, id);
        categoryDao.batchUpdate(categoryList);
    }

    @Override
    public List<XhyCategoryBo> getModuleList(Integer shId) {
        ChamberBo chamberBo = chamberClient.getById(shId);
        List<XhyCategoryBo> moduleList = categoryDao.getModuleList(shId);
        if (chamberBo.getProductId() == 0) {
            moduleList.removeIf(e-> e.getCategorySn().equals(CategoryEnum.ONLINE_TRAINING.getCategorySn()));
        }
        return moduleList;
    }

    @Override
    public List<XhyCategoryBo> getArticleCategories(Integer shId, Integer branchId) {
        List<XhyCategoryBo> categories = categoryDao.getArticleCategories(shId, branchId);
        List<XhyCategoryBo> result = categories.stream().filter(e -> e.getBranchId() == 0).collect(Collectors.toList());
        List<XhyCategoryBo> branchCategory = categories.stream().filter(e -> e.getBranchId() > 0).collect(Collectors.toList());

        setUsableBranchNames(result, branchCategory);

        return result;
    }

    @Override
    public List<XhyCategoryBo> getBranchCategory(Integer shId, Integer branchId, Boolean branchShow) {
        return categoryDao.getBranchCategory(shId, branchId, branchShow);
    }

}
