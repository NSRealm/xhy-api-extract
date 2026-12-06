package com.info.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyCategoryDao;
import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.dto.NavigationItem;
import com.info.entity.po.XhyCategory;
import com.info.enums.CategoryEnum;
import com.info.mapper.XhyCategoryMapper;
import com.shy.common.enums.Constants;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author
 * @since 2025-04-23
 */
@Service
public class XhyCategoryDaoImpl extends XhyBaseDaoImpl<XhyCategoryMapper, XhyCategory, XhyCategoryBo> implements XhyCategoryDao {

    @Resource
    private XhyCategoryMapper categoryMapper;

    /**
     * 根据文章id删除栏目 目前只适用于社团介绍
     */
    @Override
    public void deleteByArticleId(Integer shId, Integer articleId, Integer parentSn) {
        categoryMapper.deleteByArticleId(shId, articleId, parentSn);
    }

    /**
     * 根据文章id下线栏目 目前只适用于社团介绍
     */
    @Override
    public void updateOnLineByArticleId(Integer shId, Integer articleId, Integer parentSn, Integer online) {
        categoryMapper.updateOnLineByArticleId(shId, articleId, parentSn, online);
    }

    @Override
    public void checkCategory(List<Integer> categoryIds) {
        if (CollUtil.isNotEmpty(categoryIds)) {
            List<XhyCategoryBo> categoryList = findByIds(categoryIds);
            categoryList.stream().filter(e -> e.getIsList() == 2).findAny().ifPresent(e -> {
                throw new ValidateException("文章栏目不合法！");
            });
        }
    }

    @Override
    public List<XhyCategoryBo> getCategoryList(Integer shId, Integer parentSn, Integer online, Integer branchId,
                                               Integer type) {
        return getCategoryList(shId, parentSn, online, branchId, type, null, null);
    }

    /**
     * 获取文章所有栏目
     */
    @Override
    public List<XhyCategoryBo> getByArticleId(Integer shId, Integer articleId) {
        return categoryMapper.getByArticleId(shId, articleId);
    }

    /**
     * 根据categorySn查找文章栏目
     */
    @Override
    public XhyCategoryBo getCategoryByCategorySn(Integer shId, Integer categorySn, Integer branchId, int type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getCategorySn, categorySn).eq(XhyCategory::getType, type)
                .eq(XhyCategory::getBranchId, branchId == null ? 0 : branchId);
        return this.selectLimitOne(wrapper);
    }

    /**
     * 获取所有叶子结点的categorySn
     */
    @Override
    public List<Integer> getLeaveList(Integer shId, Integer publishTerm, Integer parentSn, int type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getType, type)
                .notIn(XhyCategory::getCategorySn, CategoryEnum.specialColumnSet())
                .eq(XhyCategory::getIsList, 1).eq(XhyCategory::getOnline, 1);
        if (parentSn != null && parentSn != 0) {
            wrapper.likeRight(XhyCategory::getCategorySn, parentSn);
        }
        setPublishTerm4Criteria(wrapper, publishTerm);
        wrapper.select(XhyCategory::getCategorySn);
        return this.selectList(wrapper).stream().map(XhyCategory::getCategorySn).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getLeaveList(Integer shId, List<Integer> publishTerm, List<Integer> parentSn) {
        return categoryMapper.getLeaveList(shId, publishTerm, parentSn, CategoryEnum.specialColumnSet());
    }

    @Override
    public XhyPage<XhyCategoryBo> getCategoryPage(Integer shId, Integer parentSn, Integer online, Integer branchId, Integer type, Integer isList, Integer publishTerm, Integer page, Integer size) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, parentSn).eq(XhyCategory::getType, type);
        if (online != null) {
            wrapper.eq(XhyCategory::getOnline, online);
        }
        if (branchId != null) {
            wrapper.eq(XhyCategory::getBranchId, branchId);
        }
        if (isList != null) {
            wrapper.eq(XhyCategory::getIsList, isList);
            if (parentSn == 0) {
                wrapper.notIn(XhyCategory::getCategorySn, Arrays.asList(12, 14));
            }
        }
        setPublishTerm4Criteria(wrapper, publishTerm);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);

        return this.selectPage(page, size, wrapper);
    }

    @Override
    public List<XhyCategoryBo> getBranchCategoryByCategorySns(Integer shId, List<Integer> categorySns) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).gt(XhyCategory::getBranchId, 0)
                .in(XhyCategory::getCategorySn, categorySns);
        return this.selectList(wrapper);
    }

    @Override
    public long getPublishCount(Integer shId, Integer parentSn, Integer branchId, Integer type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, parentSn).eq(XhyCategory::getType, type)
                .eq(XhyCategory::getBranchId, branchId).eq(XhyCategory::getOnline, 1);
        return this.count(wrapper);
    }

    @Override
    public XhyCategoryBo getExistChildCategory(Integer shId, Integer categorySn, Integer branchId, Integer type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, categorySn)
                .eq(XhyCategory::getType, type)
                .eq(XhyCategory::getBranchId, branchId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public void updateDeleteSort(Integer shId, Integer parentSn, Integer sort, Integer branchId, Integer type) {
        categoryMapper.updateDeleteSort(shId, parentSn, sort, branchId, type);
    }

    @Override
    public XhyCategoryBo findByCategoryName(Integer shId, String categoryName, Integer parentSn, Integer type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getCategoryName, categoryName)
                .eq(XhyCategory::getParentSn, parentSn).eq(XhyCategory::getBranchId, 0);
        // 如果携带了栏目类别就校验该栏目类别下是否存在同名栏目
        if (type != null) {
            wrapper.eq(XhyCategory::getType, type);
        }
        return this.selectLimitOne(wrapper);
    }

    @Override
    public void updateBranchCategoryOnline(XhyCategoryBo category) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, category.getShId()).eq(XhyCategory::getCategorySn, category.getCategorySn());

        XhyCategory record = new XhyCategory();
        record.setOnline(category.getOnline());
        record.setUpdateTime(new Date());
        this.update(record, wrapper);
    }

    @Override
    public long getChildrenCount(Integer categorySn, Integer shId, Integer branchId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, categorySn)
                .eq(XhyCategory::getBranchId, branchId).eq(XhyCategory::getOnline, 1);
        return this.count(wrapper);
    }

    @Override
    public XhyCategoryBo getUpOrDown_self(Integer shId, Integer parentSn, Integer orderSort, Integer upDown, Integer branchId, Integer type) {
        return categoryMapper.getUpOrDown_self(shId, parentSn, orderSort, upDown, branchId, type);
    }

    @Override
    public Integer selectPublishTermByCategorySn(Integer categorySn, Integer shId) {
        return categoryMapper.selectPublishTermByCategorySn(categorySn, shId);
    }

    @Override
    public Integer selectMaxOrderSort(Integer shId, Integer parentSn, Integer branchId, Integer type) {
        return categoryMapper.selectMaxOrderSort(shId, parentSn, branchId, type);
    }

    @Override
    public Integer selectMaxCategory(Integer shId, Integer parentSn, Integer type) {
        return categoryMapper.selectMaxCategory(shId, parentSn, type);
    }

    @Override
    public List<XhyCategoryBo> getAllChildren(Integer shId, Integer parentSn, Boolean noSingleArticle, Boolean onlyExpand, Integer branchId, Integer publishTerm, Integer type, Boolean online) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).ne(XhyCategory::getCategorySn, parentSn).eq(XhyCategory::getType, type)
                .eq(XhyCategory::getBranchId, branchId);
        if (online) {
            wrapper.eq(XhyCategory::getOnline, 1);
        }
        if (onlyExpand) {
            wrapper.eq(XhyCategory::getIsExtend, true);
        }
        if (noSingleArticle) {
            wrapper.ne(XhyCategory::getIsList, 0);
        }
        if (parentSn != 0) {
            wrapper.likeRight(XhyCategory::getCategorySn, parentSn);
        }
        setPublishTerm4Criteria(wrapper, publishTerm);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);
        List<XhyCategoryBo> list = this.selectList(wrapper);
        return transferToTree(list, parentSn);
    }

    private List<XhyCategoryBo> transferToTree(List<XhyCategoryBo> categoryList, Integer parentSn) {
        List<XhyCategoryBo> childList = categoryList.stream().filter(e -> parentSn.equals(e.getParentSn()))
                .sorted(Comparator.comparingInt(XhyCategoryBo::getSortOrder)).collect(Collectors.toList());
        if (childList.isEmpty()) {
            return childList;
        }
        for (XhyCategoryBo category : childList) {
            List<XhyCategoryBo> children = transferToTree(categoryList, category.getCategorySn());
            category.setList(children.isEmpty() ? null : children);
        }
        return childList;
    }

    @Override
    public void deleteCategoryByBranch(Integer shId, Integer branchId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getBranchId, branchId);
        this.remove(wrapper);
    }

    @Override
    public Map<Integer, XhyCategoryBo> getByCategorySns(Integer shId, List<Integer> categorySns, Integer branchId, int type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).in(XhyCategory::getCategorySn, categorySns)
                .eq(XhyCategory::getType, type).eq(XhyCategory::getBranchId, branchId);
        return this.selectList(wrapper).stream().collect(Collectors.toMap(XhyCategory::getCategorySn, e -> e, (a, b) -> a));
    }

    @Override
    public Map<Integer, XhyCategoryBo> getByShId(Integer shId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId);
        return this.selectList(wrapper).stream().collect(Collectors.toMap(XhyCategory::getCategorySn, e -> e, (a, b) -> a));
    }

    @Override
    public List<XhyCategoryBo> getAllOnlineClassroomCategoryList(Integer shId, Integer online, Integer branchId, Integer publishTerm) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getIsList, 1).eq(XhyCategory::getType, 2);
        if (online != null) {
            wrapper.eq(XhyCategory::getOnline, online);
        }
        if (branchId != null) {
            wrapper.eq(XhyCategory::getBranchId, branchId);
        }
        setPublishTerm4Criteria(wrapper, publishTerm);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyCategoryBo> getByParentSn(Integer shId, Integer parentSn, Integer branchId, Integer type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, parentSn).eq(XhyCategory::getType, type)
                .eq(XhyCategory::getBranchId, branchId).ne(XhyCategory::getCategorySn, parentSn);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyCategoryBo> getModuleList(Integer shId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getIsExtend, 0)
                .eq(XhyCategory::getBranchId, 0).eq(XhyCategory::getType, 1)
                .eq(XhyCategory::getParentSn, 0).ne(XhyCategory::getCategorySn, 13);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyCategoryBo> getArticleCategories(Integer shId, Integer branchId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(wrapper1 -> wrapper1.eq(XhyCategory::getShId, shId).eq(XhyCategory::getBranchId, branchId)
                .eq(XhyCategory::getType, 1).eq(XhyCategory::getCategorySn, 13));
            wrapper.or().eq(XhyCategory::getShId, shId).eq(XhyCategory::getType, 1)
                    .eq(XhyCategory::getIsExtend, 1).eq(XhyCategory::getParentSn, 0);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyCategoryBo> getBranchCategory(Integer shId, Integer branchId, Boolean branchShow) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getBranchId, branchId)
                .eq(XhyCategory::getIsList, 1).eq(XhyCategory::getOnline, 1)
                .and(wrapper1 -> wrapper1.likeRight(XhyCategory::getCategorySn, CategoryEnum.NEWS_EVENT.getCategorySn())
                        .or().eq(XhyCategory::getIsExtend, 1));
        if(branchShow != null) {
            wrapper.eq(XhyCategory::getBranchShow, branchShow);
        }
        return this.selectList(wrapper);
    }

    @Override
    public List<NavigationItem> getNavTreeByParentSn(Integer shId, Integer parentSn) {
        List<XhyCategoryBo> categoryList = getAllChildren(shId, parentSn, false,
                false, 0, Constants.PUBLISH_TERM_WEB, 1, true);
        return categoryList.stream().map(e -> {
            NavigationItem item = e.genNavigationItem();
            if (e.getList() != null) {
                List<NavigationItem> children = e.getList().stream().map(s -> {
                    NavigationItem sub = s.genNavigationItem();
                    if (s.getList() != null) {
                        List<NavigationItem> children2 = s.getList().stream().map(XhyCategoryBo::genNavigationItem).collect(Collectors.toList());
                        sub.setChildren(children2);
                    }
                    return sub;
                }).collect(Collectors.toList());
                item.setChildren(children);
            }
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public Integer getDeletedCategory(Integer shId, Integer parentSn) {
        return categoryMapper.getDeletedCategory(shId, parentSn);
    }

    @Override
    public void deleteById(Integer shId, Integer categoryId) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId)
                .eq(XhyCategory::getId, categoryId);
        this.remove(wrapper);
    }

    @Override
    public List<Integer> getOnlineCategory(Integer shId, Integer type) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getType, type)
                .eq(XhyCategory::getOnline, 1);

        return this.selectList(wrapper).stream().map(XhyCategory::getCategorySn).distinct().collect(Collectors.toList());
    }

    /**
     * 查找parentSn下的所有栏目
     */
    @Override
    public List<XhyCategoryBo> getCategoryList(Integer shId, Integer parentSn, Integer online, Integer branchId,
                                               Integer type, Integer isList, Integer publishTerm) {
        LambdaQueryWrapper<XhyCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCategory::getShId, shId).eq(XhyCategory::getParentSn, parentSn).eq(XhyCategory::getType, type);
        if (online != null) {
            wrapper.eq(XhyCategory::getOnline, online);
        }
        if (branchId != null) {
            wrapper.eq(XhyCategory::getBranchId, branchId);
        }
        if (isList != null) {
            wrapper.eq(XhyCategory::getIsList, isList);
            if (parentSn == 0) {
                wrapper.notIn(XhyCategory::getCategorySn, Arrays.asList(12, 14));
            }
        }
        setPublishTerm4Criteria(wrapper, publishTerm);
        wrapper.orderByAsc(XhyCategory::getOrderSort).orderByAsc(XhyCategory::getId);

        return this.selectList(wrapper);
    }

    private void setPublishTerm4Criteria(LambdaQueryWrapper<XhyCategory> wrapper, Integer publishTerm) {
        if (publishTerm != null) {
            if (Constants.PUBLISH_TERM_WEB.equals(publishTerm)) {
                wrapper.in(XhyCategory::getPublishTerm, Constants.WEB_VISIBLE_LIST);
            } else if (Constants.PUBLISH_TERM_MNP.equals(publishTerm)) {
                wrapper.in(XhyCategory::getPublishTerm, Constants.MNP_VISIBLE_LIST);
            }
        }
    }
}
