package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.client.InfoClient;
import com.shy.common.itfc.SortDragEnable;
import com.shy.db.dao.ZpCompanyShowMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.ZpCompanyShow;
import com.shy.db.service.ArticleInteractiveService;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.CompanyShowService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/19
 */
@Service
public class CompanyShowServiceImpl implements CompanyShowService, SortDragEnable {

    @Resource
    private ZpCompanyShowMapper companyShowMapper;
    @Resource
    private InfoClient infoClient;
    @Resource
    private ArticleInteractiveService articleInteractiveService;
    @Resource
    private ClassificationService classificationService;

    @Override
    public Map<String, Object> getList(Integer shId, String keyword, Integer status, Integer page, Integer size, Integer type, Integer serviceTypeId, Integer classificationId) {
        PageHelper.startPage(page, size);

        List<ZpCompanyShow> companyShows = getCompanyShows(shId, status, type, serviceTypeId, keyword, classificationId);
        if (companyShows.isEmpty()) {
            return null;
        }
        List<Long> ids = companyShows.stream().map(e -> e.getId().longValue()).collect(Collectors.toList());
        Map<Long, ArticleInteractiveData> interactiveMap = articleInteractiveService.getDataByTypeAndArticleIds(shId, 4, ids);
        companyShows.forEach(e -> {
            ArticleInteractiveData data = interactiveMap.getOrDefault(e.getId().longValue(), new ArticleInteractiveData());
            e.setViews(data.getViews());
            e.setLikes(data.getLikes());
            if (StringUtils.isBlank(e.getTitle())) {
                e.setTitle(e.getCompanyName());
            }
        });

        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(companyShows).getTotal()));
        result.put("list", companyShows);

        return result;
    }

    private List<ZpCompanyShow> getCompanyShows(Integer shId, Integer status, Integer type, Integer serviceTypeId, String keyword, Integer classificationId) {
        ZPExample example = new ZPExample(ZpCompanyShow.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0)
                .andEqualTo("type", type);
        if (StringUtils.isNotBlank(keyword)) {
            criteria.andLike("companyName", "%" + keyword + "%");
        }
        if (serviceTypeId != null) {
            criteria.andEqualTo("serviceTypeId", serviceTypeId);
        }
        if (status != null) {
            if (status == -1 || status == 0) {
                criteria.andEqualTo("auditStatus", status);
            } else {
                criteria.andEqualTo("auditStatus", 1).andEqualTo("publishStatus", status - 1);
            }
        }
        if(classificationId != null){
            criteria.andEqualTo("classificationId", classificationId);
        }
        example.setOrderByClause("sort_order");
        return companyShowMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(ZpCompanyShow companyShow) {
        if (companyShow.getType() == null) {
            companyShow.setType(1);
        }
        ZpCompanyShow exist = getByShIdAndCompanyName(companyShow);
        if (exist != null) {
            throw new ValidateException("该企业已存在！");
        }
        //根据单位名称查询对应职务
        int maxSort = getMaxSort(companyShow.getShId(), companyShow.getType());
        if (companyShow.getSortOrder() == null) {
            companyShow.setSortOrder(maxSort + 1);
        }
        int sortOrder = Math.min(maxSort + 1, companyShow.getSortOrder());
        companyShow.setSortOrder(sortOrder);
        companyShow.setCreateTime(new Date());
        companyShow.setUpdateTime(new Date());
        companyShowMapper.insertSelective(companyShow);

        if (sortOrder != maxSort + 1) {
            companyShowMapper.updateSortByAdd(companyShow.getShId(), companyShow.getSortOrder(), companyShow.getType());
        }
    }

    private ZpCompanyShow getByShIdAndCompanyName(ZpCompanyShow companyShow) {
        ZPExample example = new ZPExample(ZpCompanyShow.class);
        example.or().andEqualTo("shId", companyShow.getShId()).andEqualTo("companyName", companyShow.getCompanyName())
                .andEqualTo("deleted", 0).andEqualTo("type", companyShow.getType());
        return companyShowMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpCompanyShow companyShow) {
        // 编辑前按 id + sh_id 校验归属，避免仅凭主键覆盖其他协会的企业展示
        requireShow(companyShow.getId(), companyShow.getShId());
        companyShow.setUpdateTime(new Date());
        companyShowMapper.updateByPrimaryKeySelective(companyShow);
        if (StringUtils.isNotBlank(companyShow.getAppId()) || StringUtils.isNotBlank(companyShow.getThumbImg())) {
            infoClient.updateWxPathAndSlideImg(companyShow.getShId(), companyShow.getId().longValue(), companyShow.getAppId(), companyShow.getThumbImg(), 2, 0);
        }
    }

    @Override
    public void audit(Integer id, Integer auditStatus, Integer shId) {
        // 审核前先按租户校验，避免按 id 审核其他协会的企业展示
        requireShow(id, shId);
        ZpCompanyShow companyShow = new ZpCompanyShow();
        companyShow.setId(id);
        companyShow.setAuditStatus(auditStatus.byteValue());
        companyShow.setUpdateTime(new Date());
        companyShow.setPublishStatus(auditStatus == 1);
        companyShowMapper.updateByPrimaryKeySelective(companyShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void online(Integer id, Boolean publishStatus, Integer shId) {
        // 上下线前先校验归属，再调用内容侧同步，避免产生跨租户副作用
        requireShow(id, shId);
        infoClient.updatePublishStatusByInfoType(id, 2, publishStatus ? 1 : 0);

        ZpCompanyShow companyShow = new ZpCompanyShow();
        companyShow.setId(id);
        companyShow.setPublishStatus(publishStatus);
        companyShow.setUpdateTime(new Date());
        companyShowMapper.updateByPrimaryKeySelective(companyShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId) {
        // 删除前先校验归属，内容和排序副作用只对本租户记录执行
        ZpCompanyShow companyShow = requireShow(id, shId);
        infoClient.deleteByInfoType(id, 2);

        companyShow.setDeleted(true);
        companyShowMapper.updateByPrimaryKeySelective(companyShow);

        companyShowMapper.updateSortByDelete(companyShow.getShId(), companyShow.getSortOrder(), companyShow.getType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        ZpCompanyShow companyShow = requireShow(id, shId);
        List<ZpCompanyShow> companyShows = getCompanyShows(companyShow.getShId(), null, companyShow.getType(), null, null, null);

        arrangeSort(companyShows, sortOrder, companyShow.getId());
        companyShowMapper.batchUpdateSelective(companyShows);
    }

    @Override
    public ZpCompanyShow getById(Integer id) {
        return companyShowMapper.selectByPrimaryKey(id);
    }

    @Override
    public ZpCompanyShow getDetail(Integer id) {
        ZpCompanyShow companyShow = companyShowMapper.selectByPrimaryKey(id);
        if (companyShow == null || Objects.equals(companyShow.getDeleted(), true)) {
            throw new ValidateException("记录已删除！");
        }
        return fillDetailTitle(companyShow);
    }

    @Override
    public ZpCompanyShow getDetail(Integer id, Integer shId) {
        ZpCompanyShow companyShow = requireShow(id, shId);
        return fillDetailTitle(companyShow);
    }

    private ZpCompanyShow fillDetailTitle(ZpCompanyShow companyShow) {
        if (StringUtils.isBlank(companyShow.getTitle())) {
            companyShow.setTitle(companyShow.getCompanyName());
        }
        return companyShow;
    }

    /**
     * 按 id + sh_id 查询企业展示，不存在或已删除时统一抛错。
     */
    private ZpCompanyShow requireShow(Integer id, Integer shId) {
        ZpCompanyShow companyShow = companyShowMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (companyShow == null || Boolean.TRUE.equals(companyShow.getDeleted())) {
            throw new ValidateException("企业展示不存在！");
        }
        return companyShow;
    }

    @Override
    public Map<Integer, ZpCompanyShow> findByIds(List<Integer> companyShowIds) {
        ZPExample example = new ZPExample(ZpCompanyShow.class);
        example.and().andIn("id", companyShowIds);
        List<ZpCompanyShow> list = companyShowMapper.selectByExample(example);

        Map<Integer, ZpCompanyShow> result = null;
        if (list != null && !list.isEmpty()) {
            result = list.stream().collect(Collectors.toMap(ZpCompanyShow::getId, e -> e));
        }
        return result;
    }

    @Override
    public int getAuditCount(Integer shId) {
        ZPExample example = new ZPExample(ZpCompanyShow.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("auditStatus", 0);
        return companyShowMapper.selectCountByExample(example);
    }

    private int getMaxSort(Integer shId, Integer type) {
        return companyShowMapper.getMaxSort(shId, type);
    }

    /**
     * 获取有数据的分类列表
     */
    @Override
    public List<XhyClassification> getTypeListWithUsed(Integer shId) {
        List<Integer> usedClassificationId = companyShowMapper.getUsedClassificationId(shId);
        return classificationService.getTagByIds(usedClassificationId);
    }

}
