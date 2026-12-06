package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.info.dao.*;
import com.info.entity.bo.*;
import com.info.entity.dto.NavigationItem;
import com.info.entity.po.XhyWebGlobal;
import com.info.entity.vo.ViewCarouselSyncEligibleVo;
import com.info.enums.CategoryEnum;
import com.info.service.XhyWebSettingService;
import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.bo.ClassificationBo;
import com.shy.common.bo.MinaStyleConfigBo;
import com.shy.common.bo.JobBo;
import com.shy.common.bo.RoleBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.MemberClient;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 官网配置服务类
 * @createTime 2023年08月16日 10:45:00
 */
@Service
public class XhyWebSettingServiceImpl implements XhyWebSettingService, SortDragEnable {

    @Resource
    private XhyWebGlobalDao globalDao;
    @Resource
    private XhyWebHeadDao headDao;
    @Resource
    private XhyWebFootDao footDao;
    @Resource
    private XhyWebModuleDao moduleDao;
    @Resource
    private XhyCategoryDao categoryDao;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private MemberClient memberClient;
    @Resource
    private ApiClient apiClient;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private XhyWebDomainSiteDao domainSiteDao;
    @Resource
    private XhyArticleDao articleDao;

    /** 官网首页视图轮播模块 */
    private static final int SHOW_TYPE_VIEW_CAROUSEL = 10;
    /** 容器模块，子模块才是真正的视图轮播 */
    private static final int SHOW_TYPE_CONTAINER = 0;
    /** 单篇文章选择类型 */
    private static final int SELECT_TYPE_SINGLE_ARTICLE = 1;
    /** 视图轮播文章上限，与装修页 multiple-limit 一致 */
    private static final int VIEW_CAROUSEL_ARTICLE_LIMIT = 10;

    @Override
    public XhyWebGlobalBo getGlobalSetting(Integer shId, Integer siteId) {
        return globalDao.getGlobalSetting(shId, siteId);
    }

    @Override
    public XhyWebHeadBo getHeadSetting(Integer shId, Integer siteId) {
        return headDao.getHeadSetting(shId, siteId);
    }

    @Override
    public XhyWebFootBo getFootSetting(Integer shId, Integer siteId) {
        return footDao.getFootSetting(shId, siteId);
    }

    @Override
    public void updateGlobalSetting(XhyWebGlobalBo global) {
        global.setUpdateTime(new Date());
        XhyWebGlobal exist = getGlobalSetting(global.getShId(), global.getSiteId());
        if (exist == null) {
            global.setCreateTime(new Date());
            globalDao.save(global);
        } else {
            global.setId(exist.getId());
            globalDao.updateByIdWithNull(global);
        }
    }

    @Override
    public void updateHeadSetting(XhyWebHeadBo head) {
        head.setUpdateTime(new Date());
        // 顶部 logo 尺寸/位置只接受设计口径内的值：height 24~140、align 0~2、offset ±120。
        // 控制台输入已经限死，这里再兜一次（offset 官网侧没有夹，脏数据会把 logo 平移出屏）；
        // null 原样保留（= 未配置，官网走旧版式 / 默认值）
        Integer logoAlign = head.getLogoAlign();
        head.setLogoHeight(clampLogoValue(head.getLogoHeight(), 24, 140));
        head.setLogoAlign(logoAlign != null && logoAlign >= 0 && logoAlign <= 2 ? logoAlign : null);
        head.setLogoOffsetX(clampLogoValue(head.getLogoOffsetX(), -120, 120));
        XhyWebHeadBo exist = getHeadSetting(head.getShId(), head.getSiteId());
        if (exist == null) {
            head.setCreateTime(new Date());
            headDao.save(head);
        } else {
            head.setId(exist.getId());
            head.setNavBars(exist.getNavBars());
            headDao.updateByIdWithNull(head);
        }
    }

    @Override
    public void updateFootSetting(XhyWebFootBo foot) {
        foot.setUpdateTime(new Date());
        XhyWebFootBo exist = footDao.getFootSetting(foot.getShId(), foot.getSiteId());
        if (exist == null) {
            foot.setCreateTime(new Date());
            footDao.save(foot);
        } else {
            foot.setId(exist.getId());
            footDao.updateByIdWithNull(foot);
        }
    }

    @Override
    public List<XhyWebModuleBo> getModules(Integer shId, Integer siteId, Boolean online, Integer parentId) {
        return moduleDao.getModules(shId, siteId, online, parentId);
    }

    @Override
    public void addModules(XhyWebModuleBo webModule) {
        long moduleCount = moduleDao.getModuleCount(webModule.getShId(), webModule.getParentId(), webModule.getSiteId());
        webModule.setSortOrder((int) (moduleCount + 1));
        webModule.setCreateTime(new Date());
        webModule.setUpdateTime(new Date());
        moduleDao.save(webModule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModule(Integer shId, Integer id) {
        XhyWebModuleBo module = moduleDao.findById(id);
        if (module == null) {
            throw new ValidateException("未找到记录！");
        }
        AssertUtils.error(!Objects.equals(module.getShId(), shId), "无权删除其他协会的官网模块");
        moduleDao.removeById(id);
        moduleDao.updateSortByDelete(module.getShId(), module.getSortOrder(), module.getParentId(), module.getSiteId());
    }

    @Override
    public void updateModule(Integer shId, XhyWebModuleBo webModule) {
        XhyWebModuleBo existing = moduleDao.findById(webModule.getId());
        // 只允许修改本协会的官网模块
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), shId),
                "官网模块不存在或无操作权限");
        webModule.setSortOrder(null);
        webModule.setUpdateTime(new Date());
        moduleDao.updateById(webModule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateModuleSort(Integer shId, Integer id, Integer sortOrder) {
        XhyWebModuleBo module = moduleDao.findById(id);
        if (module == null) {
            throw new ValidateException("未找到记录！");
        }
        AssertUtils.error(!Objects.equals(module.getShId(), shId), "无权操作其他协会的官网模块");
        List<XhyWebModuleBo> moduleList = getModules(module.getShId(), module.getSiteId(), null, module.getParentId());
        arrangeSort(moduleList, sortOrder, id);
        moduleDao.batchUpdate(moduleList);
    }

    @Override
    public void updateModuleStatus(Integer shId, Integer id) {
        XhyWebModuleBo module = moduleDao.findById(id);
        if (module == null) {
            throw new ValidateException("未找到记录！");
        }
        AssertUtils.error(!Objects.equals(module.getShId(), shId), "无权操作其他协会的官网模块");
        module.setOnline(!module.getOnline());
        module.setUpdateTime(new Date());
        moduleDao.updateById(module);
    }

    @Override
    public List<NavigationItem> getNavBars(Integer shId, boolean needSpecialChildren, Integer siteId) {
        XhyWebHeadBo headSetting = headDao.getHeadSetting(shId, siteId);
        if (headSetting == null || StringUtils.isBlank(headSetting.getNavBars())) {
            List<NavigationItem> navigationItems = categoryDao.getNavTreeByParentSn(shId, 0);
            setSpecialColumn(navigationItems, shId);
            return navigationItems;
        }

        List<NavigationItem> navigationItems = JsonUtils.jsonToList(headSetting.getNavBars(), NavigationItem.class);
        Map<Integer, XhyCategoryBo> categoryMap = categoryDao.getByShId(shId);
        //移除删除的栏目
        navigationItems.removeIf(e -> e.getCategorySn() != null && !categoryMap.containsKey(e.getCategorySn()));

        AtomicInteger vId = new AtomicInteger(0);
        navigationItems.forEach(e -> {
            XhyCategoryBo category = categoryMap.getOrDefault(e.getCategorySn(), new XhyCategoryBo());
            if (category.getId() == null) {
                e.setId(vId.decrementAndGet());
            } else {
                BeanUtils.copyProperties(category, e);
                e.setIsList(category.getIsList());
            }
            if (e.getChildren() != null) {
                e.getChildren().removeIf(c -> c.getCategorySn() != null && !categoryMap.containsKey(c.getCategorySn()));

                e.getChildren().forEach(c -> {
                    XhyCategoryBo child = categoryMap.getOrDefault(c.getCategorySn(), new XhyCategoryBo());
                    if (child.getId() == null) {
                        c.setId(vId.decrementAndGet());
                    } else {
                        BeanUtils.copyProperties(child, c);
                    }

                    if (c.getChildren() != null) {
                        c.getChildren().removeIf(d -> d.getCategorySn() != null && !categoryMap.containsKey(d.getCategorySn()));

                        c.getChildren().forEach(d -> {
                            XhyCategoryBo child2 = categoryMap.getOrDefault(d.getCategorySn(), new XhyCategoryBo());
                            if (child.getId() == null) {
                                d.setId(vId.decrementAndGet());
                            } else {
                                BeanUtils.copyProperties(child2, d);
                            }
                        });
                    }
                });
            }
        });
        if (needSpecialChildren) {
            setSpecialColumn(navigationItems, shId);
        }
        return navigationItems;
    }

    @Override
    public void setSpecialColumn(List<NavigationItem> parent, Integer shId) {
        if(CollUtil.isNotEmpty(parent)){
            setMemberGuideColumn(parent, shId);
            setExpertGuideColumn(parent, shId);
            setActivityClassification(parent, shId);
//        categoryService.setSupplyDemandColumn(parent, shId);
            setBranchColumn(parent, shId);
            setTagColumn(parent, shId);
        }
    }

    private void setActivityClassification(List<NavigationItem> parent, Integer shId) {
        parent.stream().filter(e -> Objects.equals(e.getCategorySn(), CategoryEnum.ACTIVITY.getCategorySn())).findAny()
                .ifPresent(e -> {
                    List<ClassificationBo> tagList = apiClient.getListByType(shId,ClassificationTypeEnum.ACTIVITY.getType(), true);
                    List<NavigationItem> children = tagList.stream().map(t -> {
                        NavigationItem category = new NavigationItem();
                        category.buildCustomItem(t.getTagName(), t.getId());
                        return category;
                    }).collect(Collectors.toList());
                    e.setChildren(children);
                });
    }

    public void setTagColumn(List<NavigationItem> navBars, Integer shId) {
        navBars.stream().filter(e -> Objects.equals(e.getCategorySn(), CategoryEnum.ONLINE_TRAINING.getCategorySn())).findAny()
                .ifPresent(e -> {
                    List<ClassificationBo> tagList = apiClient.getTagListWithUsed(shId);
                    List<NavigationItem> children = tagList.stream().map(t -> {
                        NavigationItem category = new NavigationItem();
                        category.buildCustomItem(t.getTagName(), t.getId());
                        return category;
                    }).collect(Collectors.toList());
                    //添加未选择分类的供求
                    e.setAll(children);
                });
    }

    public void setMemberGuideColumn(List<NavigationItem> list, Integer shId) {
        list.stream().filter(e -> e.getCategorySn() != null && e.getCategorySn().equals(CategoryEnum.MEMBER_GUIDE.getCategorySn()))
                .findFirst().ifPresent(e -> {
                    MinaStyleConfigBo minaStyleConfig = chamberClient.getMinaStyleConfig(shId);
                    int memberTitle = minaStyleConfig != null && minaStyleConfig.getMemberTitle() != null ? minaStyleConfig.getMemberTitle() : 3;
                    if (memberTitle == 1) {
                        NavigationItem category = new NavigationItem();
                        category.setCategoryName("全部");
                        category.setCategorySn(0);
                        category.setOnline(1);
                        category.setIsList(2);
                        e.setChildren(new ArrayList<>(Collections.singletonList(category)));
                        return;
                    }
                    if (memberTitle == 2) {
                        List<RoleBo> roleList = memberClient.getMemberGuideRoleList(shId, 0);
                        if (roleList == null) {
                            roleList = new ArrayList<>();
                        }
                        List<NavigationItem> children = roleList.stream().map(role -> {
                            NavigationItem category = new NavigationItem();
                            category.setCategoryName(role.getRoleName());
                            category.setCategorySn(role.getRoleCode());
                            category.setOnline(1);
                            category.setIsList(2);
                            return category;
                        }).collect(Collectors.toList());
                        NavigationItem category = new NavigationItem();
                        category.setCategoryName("全部");
                        category.setCategorySn(0);
                        category.setOnline(1);
                        category.setIsList(2);
                        children.add(0, category);
                        e.setChildren(children);
                        return;
                    }

                    // 默认按会员等级展示
                    List<JobBo> jobNameList = memberClient.getMemberGuideJobList(shId, 0);

                    List<NavigationItem> children = jobNameList.stream().map(j -> {
                        NavigationItem category = new NavigationItem();
                        category.setCategoryName(j.getJobName());
                        category.setCategorySn(j.getId());
                        category.setOnline(1);
                        category.setIsList(2);
                        return category;
                    }).collect(Collectors.toList());
                    e.setChildren(children);
                });
    }

    public void setExpertGuideColumn(List<NavigationItem> list, Integer shId) {
        list.stream().filter(e -> e.getCategorySn() != null && e.getCategorySn().equals(CategoryEnum.EXPERT_GUIDE.getCategorySn()))
                .findFirst().ifPresent(navigationItem -> {
                    List<ClassificationBo> tagList = apiClient.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), true);
                    List<NavigationItem> children = tagList.stream().map(e -> {
                        NavigationItem category = new NavigationItem();
                        category.buildCustomItem(e.getTagName(), e.getId());
                        return category;
                    }).collect(Collectors.toList());
                    //添加未选择分类的专家
                    navigationItem.setAll(children);
                });
    }

    public void setBranchColumn(List<NavigationItem> list, Integer shId) {
        NavigationItem navigationItem = list.stream().filter(e -> e.getCategorySn() != null && e.getCategorySn()
                .equals(CategoryEnum.BRANCH.getCategorySn())).findAny().orElse(null);
        if (navigationItem == null) {
            return;
        }

        List<NavigationItem> subCat;
        if (navigationItem.getBranchShowType() == null || navigationItem.getBranchShowType() == 1) {
            List<ClassificationBo> tagList = apiClient.getListByType(shId, ClassificationTypeEnum.BRANCH.getType(), true);
            subCat = tagList.stream().map(e -> {
                //2级栏目，即分会
                NavigationItem s1 = new NavigationItem();
                s1.setCategoryName(e.getTagName());
                s1.setCategorySn(e.getId());
                s1.setIsList(2);
                s1.setOnline(1);
                s1.setId(e.getId());
                return s1;
            }).collect(Collectors.toList());

            // 根据需求修改逻辑：
            // 如果一级分类中只有"全部"这一项（即没有其他分类），将所有分支机构直接放在"全部"下
            // 如果一级分类中除了"全部"还有其他分类，"全部"下不放任何分支机构，将每个分支机构放到其所属的具体分类下
            if (subCat.isEmpty()) {
                // 没有分类，获取所有分支机构并放在"全部"下
                List<ChamberBranchBo> chamberBranches = chamberClient.getChamberBranchesWithoutSettle(shId);
                List<NavigationItem> branchItems = chamberBranches.stream().map(e -> {
                    NavigationItem s1 = new NavigationItem();
                    s1.setCategoryName(e.getBranchName());
                    s1.setCategorySn(e.getId());
                    s1.setIsList(2);
                    s1.setOnline(1);
                    s1.setId(e.getId());
                    return s1;
                }).collect(Collectors.toList());
                
                // 创建"全部"分类并将所有分支机构放在其下
                NavigationItem allCategory = new NavigationItem();
                allCategory.setCategoryName("全部");
                allCategory.setCategorySn(-1);
                allCategory.setOnline(1);
                allCategory.setIsList(2);
                allCategory.setChildren(branchItems);
                
                navigationItem.setChildren(Collections.singletonList(allCategory));
            } else {
                // 有其他分类，创建"全部"但不放任何分支机构，分支机构放到具体分类下
                NavigationItem allCategory = new NavigationItem();
                allCategory.setCategoryName("全部");
                allCategory.setCategorySn(-1);
                allCategory.setOnline(1);
                allCategory.setIsList(2);
                // "全部"下不放任何分支机构
                allCategory.setChildren(new ArrayList<>());
                
                // 获取所有分支机构并根据分类ID分配到对应分类下
                List<ChamberBranchBo> chamberBranches = chamberClient.getChamberBranchesWithoutSettle(shId);
                Map<Integer, List<NavigationItem>> branchByCategory = new HashMap<>();
                
                for (ChamberBranchBo branch : chamberBranches) {
                    NavigationItem branchItem = new NavigationItem();
                    branchItem.setCategoryName(branch.getBranchName());
                    branchItem.setCategorySn(branch.getId());
                    branchItem.setIsList(2);
                    branchItem.setOnline(1);
                    branchItem.setId(branch.getId());
                    
                    // 根据分支机构的标签ID分配到对应分类下
                    Integer tagId = branch.getTagId();
                    if (tagId != null) {
                        branchByCategory.computeIfAbsent(tagId, k -> new ArrayList<>()).add(branchItem);
                    }
                }
                
                // 为每个分类设置对应的分支机构
                for (NavigationItem category : subCat) {
                    List<NavigationItem> branches = branchByCategory.getOrDefault(category.getCategorySn(), new ArrayList<>());
                    category.setChildren(branches);
                }
                
                // 将"全部"添加到第一位，其他分类跟在后面
                subCat.add(0, allCategory);
                navigationItem.setChildren(subCat);
            }
        } else {
            List<ChamberBranchBo> chamberBranches = chamberClient.getChamberBranchesWithoutSettle(shId);
            subCat = chamberBranches.stream().map(e -> {
                NavigationItem s1 = new NavigationItem();
                s1.setCategoryName(e.getBranchName());
                s1.setCategorySn(e.getId());
                s1.setIsList(2);
                s1.setOnline(1);
                s1.setId(e.getId());
                return s1;
            }).collect(Collectors.toList());
            navigationItem.setChildren(subCat);
        }
    }

    /**
     * 在官网导航栏设置供求栏目
     */
//    @Override
//    public void setSupplyDemandColumn(List<NavigationItem> list, Integer shId) {
//        list.stream().filter(e -> e.getCategorySn() != null && e.getCategorySn().equals(CategoryEnum.SUPPLY_DEMAND_INFO.getCategorySn()))
//                .findFirst().ifPresent(navigationItem -> {
//                    List<ZpSupplyTag> tagList = supplyTagService.getListByShId(shId, 0, 0);
//                    List<NavigationItem> children = tagList.stream().map(e -> {
//                        NavigationItem category = new NavigationItem();
//                        category.buildCustomItem(e.getTagName(), e.getId());
//                        return category;
//                    }).collect(Collectors.toList());
//                    //添加未选择分类的供求
//                    navigationItem.setAll(children);
//                });
//    }

    @Override
    public void saveNavBars(Integer shId, String navBars, Integer siteId) {
        headDao.saveNavBars(shId, navBars, siteId);

        redisUtil.del(Constants.PC_WEB_NAVIGATION + shId + ":" + siteId);
    }

    @Override
    public void copySiteSetting(Integer shId, Integer siteId, Integer copySiteId, Integer copySiteShId) {
        XhyWebGlobalBo globalSetting = getGlobalSetting(copySiteShId, copySiteId);
        XhyWebFootBo footSetting = getFootSetting(copySiteShId, copySiteId);
        XhyWebHeadBo headSetting = getHeadSetting(copySiteShId, copySiteId);
        List<XhyWebModuleBo> modules = getModules(copySiteShId, copySiteId, null, 0);
        globalSetting.setId(null);
        footSetting.setId(null);
        headSetting.setId(null);
        globalSetting.setCreateTime(new Date());
        footSetting.setCreateTime(new Date());
        headSetting.setCreateTime(new Date());
        globalSetting.setShId(shId);
        footSetting.setShId(shId);
        headSetting.setShId(shId);
        globalSetting.setSiteId(siteId);
        footSetting.setSiteId(siteId);
        headSetting.setSiteId(siteId);

        modules.forEach(e -> {
            Integer originId = e.getId();
            e.setId(null);
            e.setCreateTime(new Date());
            e.setShId(shId);
            e.setSiteId(siteId);
            moduleDao.save(e);
            if (e.getShowType() == 0) {
                List<XhyWebModuleBo> subModules = getModules(copySiteShId, copySiteId, null, originId);
                subModules.forEach(s -> {
                    s.setId(null);
                    s.setCreateTime(new Date());
                    s.setShId(shId);
                    s.setSiteId(siteId);
                    s.setParentId(e.getId());
                });
                moduleDao.batchInsert(subModules);
            }
        });

        footDao.save(footSetting);
        headDao.save(headSetting);
        globalDao.save(globalSetting);

    }

    @Override
    public ViewCarouselSyncEligibleVo getViewCarouselSyncEligible(Integer shId) {
        return new ViewCarouselSyncEligibleVo(findFirstEligibleViewCarousel(shId) != null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addArticleToViewCarousel(Integer shId, Integer articleId) {
        if (shId == null || articleId == null) {
            throw new ValidateException("参数错误");
        }
        XhyArticleBo article = articleDao.findById(articleId);
        // 必须是本会已发布且未删除的文章；deleted 未开 TableLogic，findById 不会自动过滤
        if (article == null || !shId.equals(article.getShId())
                || !Integer.valueOf(1).equals(article.getPublishStatus())
                || Boolean.TRUE.equals(article.getDeleted())) {
            throw new ValidateException("文章不存在");
        }
        XhyWebModuleBo target = findFirstEligibleViewCarousel(shId);
        if (target == null) {
            throw new ValidateException("当前官网未开启单篇文章视图轮播");
        }
        // 写入前再读一次，减少和网页配置同时保存时整包覆盖的窗口
        XhyWebModuleBo fresh = moduleDao.findById(target.getId());
        // 再读后必须仍是已上线单篇视图轮播，避免改成栏目/下线后把 articleIds 写进错误模块
        if (fresh == null || !shId.equals(fresh.getShId()) || !isEligibleSingleArticleViewCarousel(fresh)) {
            throw new ValidateException("当前官网未开启单篇文章视图轮播");
        }
        JSONObject settings = fresh.getSettings();
        prependArticleId(settings, articleId);
        XhyWebModuleBo patch = new XhyWebModuleBo();
        patch.setId(fresh.getId());
        patch.setSettings(settings);
        patch.setUpdateTime(new Date());
        moduleDao.updateById(patch);
    }

    /**
     * 主站点（没有则取站点列表第一个）上，按首页模块顺序找第一个已上线单篇视图轮播。
     */
    private XhyWebModuleBo findFirstEligibleViewCarousel(Integer shId) {
        XhyWebDomainSiteBo site = resolveTargetSite(shId);
        if (site == null || site.getId() == null) {
            return null;
        }
        List<XhyWebModuleBo> roots = getModules(shId, site.getId(), null, 0);
        if (CollUtil.isEmpty(roots)) {
            return null;
        }
        List<Integer> containerIds = roots.stream()
                .filter(module -> Objects.equals(module.getShowType(), SHOW_TYPE_CONTAINER) && module.getId() != null)
                .map(XhyWebModuleBo::getId)
                .collect(Collectors.toList());
        Map<Integer, List<XhyWebModuleBo>> childrenByParent = groupModulesByParent(
                moduleDao.getModulesByParentIds(shId, site.getId(), containerIds));
        for (XhyWebModuleBo root : roots) {
            if (isEligibleSingleArticleViewCarousel(root)) {
                return root;
            }
            if (!Objects.equals(root.getShowType(), SHOW_TYPE_CONTAINER) || root.getId() == null) {
                continue;
            }
            List<XhyWebModuleBo> children = childrenByParent.getOrDefault(root.getId(), Collections.emptyList());
            for (XhyWebModuleBo child : children) {
                if (isEligibleSingleArticleViewCarousel(child)) {
                    return child;
                }
            }
        }
        return null;
    }

    private XhyWebDomainSiteBo resolveTargetSite(Integer shId) {
        XhyWebDomainSiteBo mainSite = domainSiteDao.getMainSiteByShId(shId);
        if (mainSite != null) {
            return mainSite;
        }
        List<XhyWebDomainSiteBo> sites = domainSiteDao.getSitesByShId(shId);
        if (CollUtil.isEmpty(sites)) {
            return null;
        }
        // 无主站点时按 id 取第一个，避免两次请求拿到不同的「列表第一个」
        List<XhyWebDomainSiteBo> ordered = new ArrayList<>(sites);
        ordered.sort(Comparator.comparing(XhyWebDomainSiteBo::getId, Comparator.nullsLast(Integer::compareTo)));
        return ordered.get(0);
    }

    private boolean isEligibleSingleArticleViewCarousel(XhyWebModuleBo module) {
        if (module == null || !Objects.equals(module.getShowType(), SHOW_TYPE_VIEW_CAROUSEL)) {
            return false;
        }
        if (!Boolean.TRUE.equals(module.getOnline())) {
            return false;
        }
        JSONObject settings = module.getSettings();
        if (settings == null) {
            return false;
        }
        // 官网展示把空 selectType 当成单篇；栏目型是 2，必须排除
        Integer selectType = settings.getInteger("selectType");
        return selectType == null || selectType == SELECT_TYPE_SINGLE_ARTICLE;
    }

    private Map<Integer, List<XhyWebModuleBo>> groupModulesByParent(List<XhyWebModuleBo> modules) {
        if (CollUtil.isEmpty(modules)) {
            return Collections.emptyMap();
        }
        Map<Integer, List<XhyWebModuleBo>> grouped = new LinkedHashMap<>();
        for (XhyWebModuleBo module : modules) {
            if (module.getParentId() == null) {
                continue;
            }
            grouped.computeIfAbsent(module.getParentId(), key -> new ArrayList<>()).add(module);
        }
        return grouped;
    }

    /**
     * 新文章插到队头；已存在则不动顺序；超过上限丢掉最后面。
     */
    private void prependArticleId(JSONObject settings, Integer articleId) {
        String idText = String.valueOf(articleId);
        List<String> ids = parseArticleIds(settings.getString("articleIds"));
        if (ids.contains(idText)) {
            return;
        }
        ids.add(0, idText);
        while (ids.size() > VIEW_CAROUSEL_ARTICLE_LIMIT) {
            ids.remove(ids.size() - 1);
        }
        settings.put("articleIds", String.join(",", ids));
    }

    private List<String> parseArticleIds(String articleIds) {
        if (StringUtils.isBlank(articleIds)) {
            return new ArrayList<>();
        }
        List<String> ids = new ArrayList<>();
        for (String token : articleIds.split(",")) {
            String id = token == null ? "" : token.trim();
            if (!id.isEmpty()) {
                ids.add(id);
            }
        }
        return ids;
    }

    /**
     * 把 logo 尺寸 / 位置的越界值收进边界；null 原样返回（= 未配置，官网走默认版式）
     */
    private static Integer clampLogoValue(Integer value, int min, int max) {
        if (value == null) {
            return null;
        }
        return Math.max(min, Math.min(max, value));
    }

}
