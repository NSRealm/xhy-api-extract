package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSON;
import com.shy.common.bo.ChamberBo;
import com.shy.common.dto.IconOtherSet;
import com.shy.common.enums.ChamberTypeEnum;
import com.shy.common.enums.HomeIconEnum;
import com.shy.common.enums.HomeIconLocationEnum;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.itfc.SortDragEnable;
import com.shy.db.dao.XhyHomeIconMapper;
import com.shy.db.dao.ZpStaticHomeIconMapper;
import com.shy.db.dto.HomeIconDto;
import com.shy.db.entity.XhyHomeIcon;
import com.shy.db.entity.ZpStaticHomeIcon;
import com.shy.db.service.HomeIconService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/19
 */
@Service
public class HomeIconServiceImpl implements HomeIconService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HomeIconServiceImpl.class);
    @Resource
    private XhyHomeIconMapper homeIconMapper;
    @Autowired
    private ZpStaticHomeIconMapper staticHomeIconMapper;

    @Override
    public List<XhyHomeIcon> getList(Integer shId, Integer location, Long subjectId) {
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (location != null) {
            criteria.andEqualTo("location", location);
        } else {
            // location 为空是「非主体工具栏」的通用查询：活动工具栏(3) 与活动模板工具栏(8) 都不能返回，
            // 否则模板工具栏会被当成首页/我的工具栏展示出来
            criteria.andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType()).andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType());
        }
        if (subjectId != null) {
            criteria.andEqualTo("subjectId", subjectId);
        }
        example.setOrderByClause("sort_order");
        return homeIconMapper.selectByExample(example);
    }

    @Override
    public void update(HomeIconDto record) {
        XhyHomeIcon icon = new XhyHomeIcon();
        BeanUtils.copyProperties(record, icon);
        icon.setUpdateTime(new Date());
        homeIconMapper.updateByPrimaryKeySelective(icon);
    }

    @Override
    public void update(HomeIconDto record, Integer shId) {
        // 先按 id + sh_id 查回，避免跨租户改工具栏
        requireIcon(record.getId(), shId);
        record.setShId(shId);
        update(record);
    }

    @Override
    public void submit(List<XhyHomeIcon> record) {
        homeIconMapper.batchUpdateSelective(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(HomeIconDto homeIcon) {
        XhyHomeIcon icon = new XhyHomeIcon();
        BeanUtils.copyProperties(homeIcon, icon);
        icon.setCreateTime(new Date());
        icon.setUpdateTime(new Date());
        checkHomeIcon(icon.getLocation(), icon.getSubjectId(), icon.getTypeName());
        if (homeIcon.getSortOrder() == null) {
            homeIcon.setSortOrder(getMaxSort(homeIcon.getShId(), homeIcon.getLocation(), homeIcon.getSubjectId()));
        } else {
            homeIconMapper.updateSortByAdd(homeIcon.getShId(), homeIcon.getSortOrder(), homeIcon.getLocation(), homeIcon.getSubjectId());
        }
        homeIconMapper.insertSelective(icon);
    }

    /**
     * 简单校验 homeIcon 的属性
     *
     * @param location  1 首页， 2 我的页面， 3 活动的工具栏， 8 活动模板工具栏，其余为收纳盒的id
     * @param subjectId 主体id
     * @param typeName  链接类型，模板工具栏不允许的类型在这里挡掉
     */
    private void checkHomeIcon(Integer location, Long subjectId, String typeName) {
        // 3/8 是「某个主体的工具栏」（活动、活动模板），没有主体 id 就是无主数据，直接拒绝
        boolean subjectToolbar = HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType().equals(location) || HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location);
        if (subjectToolbar && subjectId == null) {
            throw new ValidateException("主体id不能为空！");
        }
        // 模板工具栏不允许容器类项（收纳盒/小程序盒子）：内容不挂在工具栏行上，复制到活动只会剩下空容器
        // （前端已从可选类型里去掉，这里挡住直接调接口的情况）
        if (HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType().equals(location) && isToolbarContainerType(typeName)) {
            throw new ValidateException("活动模板工具栏不支持收纳盒/小程序盒子！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        XhyHomeIcon icon = homeIconMapper.selectByPrimaryKey(id);
        icon.setDeleted(true);
        homeIconMapper.updateByPrimaryKeySelective(icon);
        homeIconMapper.updateSortByDelete(icon.getShId(), icon.getSortOrder(), icon.getLocation(), icon.getSubjectId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer shId) {
        XhyHomeIcon icon = requireIcon(id, shId);
        icon.setDeleted(true);
        homeIconMapper.updateByPrimaryKeySelective(icon);
        homeIconMapper.updateSortByDelete(icon.getShId(), icon.getSortOrder(), icon.getLocation(), icon.getSubjectId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder, Integer shId) {
        requireIcon(id, shId);
        move(id, sortOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(Integer id, Integer sortOrder) {
        XhyHomeIcon icon = homeIconMapper.selectByPrimaryKey(id);
        if (icon == null) {
            throw new ValidateException("未找到工具栏！");
        }
        List<XhyHomeIcon> iconList = getList(icon.getShId(), icon.getLocation(), icon.getSubjectId());
        arrangeSort(iconList, sortOrder, id);
        homeIconMapper.batchUpdateSelective(iconList);
    }

    @Override
    public String resetImg(String typeName, Integer id, Integer shId) {
        requireIcon(id, shId);
        return resetImg(typeName, id);
    }

    @Override
    public String resetImg(String typeName, Integer id) {
        ZpStaticHomeIcon staticHomeIcon = new ZpStaticHomeIcon();
        staticHomeIcon.setTypeName(typeName);
        ZpStaticHomeIcon homeIcon = staticHomeIconMapper.selectLimitOne(staticHomeIcon, null, null);
        if (homeIcon == null) {
            throw new ValidateException("当前工具栏类型暂无默认图标");
        }
        XhyHomeIcon homeIcon1 = new XhyHomeIcon();
        homeIcon1.setId(id);
        homeIcon1.setImageUrl(homeIcon.getImageUrl());
        homeIconMapper.updateByPrimaryKeySelective(homeIcon1);
        return homeIcon.getImageUrl();
    }

    @EventListener(ChamberInitEvent.class)
    public void initHomeIcon(ChamberInitEvent event) {
        ChamberBo chamberBo = event.getChamberBo();
        Integer chamberType = chamberBo.getChamberType();
        List<ZpStaticHomeIcon> staticHomeIcons = staticHomeIconMapper.selectAll();
        List<XhyHomeIcon> homeIcons = staticHomeIcons.stream().map(e -> {
            XhyHomeIcon homeIcon = new XhyHomeIcon();
            BeanUtils.copyProperties(e, homeIcon);
            homeIcon.setShId(chamberBo.getId());
            homeIcon.setId(null);
            homeIcon.setIconType(2);
            if (chamberType != ChamberTypeEnum.COMMERCE.getType()) {
                homeIcon.setIconName(homeIcon.getIconName().replace(ChamberTypeEnum.COMMERCE.getName(), ChamberTypeEnum.getNameByType(chamberType)));
            }
            IconOtherSet otherSet = new IconOtherSet();
            if ("album".equals(homeIcon.getTypeName())) {
                otherSet.setAlbumType(homeIcon.getIconName().contains("相册") ? 1 : 2);
            }
            homeIcon.setOtherSet(otherSet);
            return homeIcon;
        }).collect(Collectors.toList());
        homeIconMapper.batchInsertSelective(homeIcons);
    }

    @Override
    public void batchInsert(List<XhyHomeIcon> iconList) {
        homeIconMapper.batchInsertSelective(iconList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToolbarCopy(Integer shId, Integer fromLocation, Long fromSubjectId, Integer toLocation, Long toSubjectId) {
        // 目标位置/主体为空会插出无人可见的孤儿行，调用方都必有值，这里做防御
        if (toLocation == null || toSubjectId == null) {
            throw new ValidateException("目标工具栏位置或主体id不能为空！");
        }
        // 源没有工具栏项是正常情况（模板/活动都可以不配工具栏），直接返回，不当异常
        List<XhyHomeIcon> sourceList = getList(shId, fromLocation, fromSubjectId);
        if (sourceList == null || sourceList.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<XhyHomeIcon> targetList = new ArrayList<>(sourceList.size());
        int skippedContainerCount = 0;
        for (int i = 0; i < sourceList.size(); i++) {
            XhyHomeIcon source = sourceList.get(i);
            // 容器类项（收纳盒、小程序盒子）不复制：它们的内容挂在别的表/别的 location 上，
            // 只复制容器行会得到一个空容器，比少一项更难解释，所以直接跳过，只记一条日志
            if (isToolbarContainerType(source.getTypeName())) {
                skippedContainerCount++;
                continue;
            }
            XhyHomeIcon target = new XhyHomeIcon();
            // 行身份字段必须重建：id 交给自增，location/subjectId 指向目标主体
            target.setShId(shId);
            target.setLocation(toLocation);
            target.setSubjectId(toSubjectId);
            // 展示字段原样复制：图标、标题、链接类型与跳转路径、上下线状态
            target.setTypeName(source.getTypeName());
            target.setPagePath(source.getPagePath());
            target.setIconName(source.getIconName());
            target.setImageUrl(source.getImageUrl());
            target.setIconClass(source.getIconClass());
            target.setIconType(source.getIconType());
            target.setOnline(source.getOnline());
            target.setDisclaimer(source.getDisclaimer());
            // 排序号沿用源：列有默认 0，脏数据为 null 时交给列默认，不在这里造补号逻辑
            target.setSortOrder(source.getSortOrder());
            // other_set 必须深拷贝：多行共享同一对象引用，后续序列化/修改会互相污染
            target.setOtherSet(copyOtherSet(source.getOtherSet()));
            target.setDeleted(false);
            target.setCreateTime(now);
            target.setUpdateTime(now);
            targetList.add(target);
        }
        if (skippedContainerCount > 0) {
            log.info("工具栏复制跳过容器类项 {} 个（收纳盒/小程序盒子的内容不随复制）：shId={}, from={}/{}, to={}/{}", skippedContainerCount, shId, fromLocation, fromSubjectId, toLocation, toSubjectId);
        }
        // 源全是容器类项时会剩空列表，provider 对空集合直接抛错，这里提前返回
        if (targetList.isEmpty()) {
            return;
        }
        // 整批一次插入：工具栏项复制是批量动作，禁止在循环里逐条 insert
        homeIconMapper.batchInsertSelective(targetList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteToolbarBySubject(Integer shId, Integer location, Long subjectId) {
        // 条件必须带 shId + deleted，软删只命中目标主体这一个工具栏
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        example.and().andEqualTo("shId", shId).andEqualTo("location", location).andEqualTo("subjectId", subjectId).andEqualTo("deleted", 0);
        XhyHomeIcon update = new XhyHomeIcon();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        homeIconMapper.updateByExampleSelective(update, example);
    }

    /**
     * 工具栏里的「容器类」项：内容并不在工具栏行本身上——
     * 收纳盒（utilBox）的内容是 location=盒id 的另一组工具栏行，
     * 小程序盒子（minaBox）的内容在 zp_mina_box 里按 iconId 挂。只复制容器行会得到空容器。
     */
    private boolean isToolbarContainerType(String typeName) {
        return HomeIconEnum.UTIL_BOX.getTypeName().equals(typeName) || HomeIconEnum.MINA_BOX.getTypeName().equals(typeName);
    }

    /**
     * other_set 深拷贝：IconOtherSet 字段多且会继续加，走 JSON 往返最省事且不会漏字段
     */
    private IconOtherSet copyOtherSet(IconOtherSet otherSet) {
        if (otherSet == null) {
            return null;
        }
        return JSON.parseObject(JSON.toJSONString(otherSet), IconOtherSet.class);
    }

    @Override
    public void deleteByShId(Integer destShId) {
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        example.or().andEqualTo("shId", destShId);
        XhyHomeIcon homeIcon = new XhyHomeIcon();
        homeIcon.setDeleted(true);
        homeIconMapper.updateByExampleSelective(homeIcon, example);
    }

    @Override
    public List<XhyHomeIcon> getStorageList(Integer shId, Integer location, Long subjectId) {
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("typeName", HomeIconEnum.UTIL_BOX.getTypeName()).andEqualTo("deleted", 0);
        if (location != null) {
            criteria.andEqualTo("location", location);
        } else {
            // 同 getList：位置为空时不返回活动工具栏(3) 与活动模板工具栏(8)
            criteria.andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TOOLBAR.getType()).andNotEqualTo("location", HomeIconLocationEnum.ACTIVITY_TEMPLATE_TOOLBAR.getType());
        }
        if (subjectId != null) {
            criteria.andEqualTo("subjectId", subjectId);
        }
        return homeIconMapper.selectByExample(example);
    }

    @Override
    public Integer getBindingCategory(Integer boxId) {
        XhyHomeIcon homeIcon = homeIconMapper.selectByPrimaryKey(boxId);
        if (homeIcon == null) {
            throw new ValidateException("未找到首页收纳盒信息！");
        }
        return homeIcon.getCategorySn();
    }

    @Override
    public Integer getBindingCategory(Integer boxId, Integer shId) {
        XhyHomeIcon icon = requireIcon(boxId, shId);
        return icon.getCategorySn();
    }

    @Override
    public void bindingCategorySn(Integer boxId, Integer categorySn, Integer shId) {
        XhyHomeIcon icon = requireIcon(boxId, shId);
        if (icon.getOtherSet() == null) {
            icon.setOtherSet(new IconOtherSet());
        }
        icon.getOtherSet().setCategorySn(categorySn);
        icon.setUpdateTime(new Date());
        homeIconMapper.updateByPrimaryKeySelective(icon);
    }

    @Override
    public void bindingCategorySn(Integer boxId, Integer categorySn) {
        XhyHomeIcon icon = homeIconMapper.selectByPrimaryKey(boxId);
        icon.getOtherSet().setCategorySn(categorySn);
        icon.setUpdateTime(new Date());
        homeIconMapper.updateByPrimaryKeySelective(icon);
    }

    private Integer getMaxSort(Integer shId, Integer location, Long subjectId) {
        return homeIconMapper.getMaxSort(shId, location, subjectId);
    }

    private XhyHomeIcon requireIcon(Integer id, Integer shId) {
        XhyHomeIcon icon = getById(id, shId);
        if (icon == null) {
            throw new ValidateException("未找到工具栏！");
        }
        return icon;
    }

    @Override
    public XhyHomeIcon getById(Integer id, Integer shId) {
        ZPExample example = new ZPExample(XhyHomeIcon.class);
        example.or().andEqualTo("id", id).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return homeIconMapper.selectByExampleLimitOne(example);
    }
}
