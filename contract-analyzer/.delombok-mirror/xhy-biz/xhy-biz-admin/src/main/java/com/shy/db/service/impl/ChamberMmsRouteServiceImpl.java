package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyChamberMmsRouteMapper;
import com.shy.db.dto.MmsRouteDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyChamberMmsRoute;
import com.shy.db.entity.XhyRoute;
import com.shy.db.enums.MmsRoutePathEnum;
import com.shy.db.service.AdminRouteQueryService;
import com.shy.db.service.ChamberMmsRouteService;
import com.shy.db.service.ChamberService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChamberMmsRouteServiceImpl implements ChamberMmsRouteService {

    @Autowired
    private XhyChamberMmsRouteMapper mmsRouteMapper;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private AdminRouteQueryService adminRouteQueryService;

    @Override
    public List<MmsRouteDto> getMmsRouteList(Integer shId) {
        List<XhyChamberMmsRoute> mmsRouteList = getMmsRouteByShId(shId);
        if (mmsRouteList == null || mmsRouteList.isEmpty()) {
            // 该协会没有初始化
            return new ArrayList<>();
        }

        // 将自定义的和默认的分组
        Map<Integer, List<XhyChamberMmsRoute>> isExtendMapMmsRouteList = mmsRouteList.stream()
                .collect(Collectors.groupingBy(XhyChamberMmsRoute::getIsExtend));
        List<XhyChamberMmsRoute> defaultMmsRouteList = isExtendMapMmsRouteList.getOrDefault(0, new ArrayList<>());
        List<XhyChamberMmsRoute> extendMmsRouteList = isExtendMapMmsRouteList.getOrDefault(1, new ArrayList<>());

        // 构建dto
        List<MmsRouteDto> mmsRouteDtoList = new ArrayList<>();

        // 默认路由
        if (defaultMmsRouteList.size() > 0) {
            // 查询出该协会的默认路由
            List<Integer> routeIds = defaultMmsRouteList.stream().map(XhyChamberMmsRoute::getRouteId).collect(Collectors.toList());
            List<XhyRoute> theRouteList = adminRouteQueryService.getRoutesByIds(routeIds);

            // 用父级菜单分组
            Map<Integer, List<XhyRoute>> parentIdMapRouteList = theRouteList.stream()
                    .collect(Collectors.groupingBy(XhyRoute::getParentId));
            // 制作路由id映射路由实体
            Map<Integer, XhyChamberMmsRoute> routeIdMapRoute = defaultMmsRouteList.stream()
                    .collect(Collectors.toMap(XhyChamberMmsRoute::getRouteId, e -> e, (a, b) -> a));
            // 遍历父级菜单构建dto
            List<XhyRoute> parentRouteList = parentIdMapRouteList.getOrDefault(0, new ArrayList<>());
            for (XhyRoute eachParentRoute : parentRouteList) {
                // 取出对应的chamberMmsRoute
                XhyChamberMmsRoute chamberMmsRoute = routeIdMapRoute.getOrDefault(eachParentRoute.getId(), null);
                if (chamberMmsRoute == null) {
                    throw new ValidateException("数据错误！");
                }
                MmsRouteDto mmsRouteDto = new MmsRouteDto();
                // 从route和chamberMmsRoute上设置mmsRouteDto的属性
                setMmsRouteDto(mmsRouteDto, eachParentRoute, chamberMmsRoute);

                // 取出该路由的子路由
                List<MmsRouteDto> sonMmsRouteDtoList = new ArrayList<>();
                // 以该路由的key为键取出parentId是该路由的列表
                List<XhyRoute> sonRouteList = parentIdMapRouteList.getOrDefault(eachParentRoute.getId(), new ArrayList<>());
                for (XhyRoute eachSonRoute : sonRouteList) {
                    MmsRouteDto sonMmsRouteDto = new MmsRouteDto();
                    // 取出子路由的chamberMmsRoute
                    XhyChamberMmsRoute sonChamberMmsRoute = routeIdMapRoute.getOrDefault(eachSonRoute.getId(), null);
                    if (sonChamberMmsRoute == null) {
                        throw new ValidateException("数据错误！");
                    }

                    // 从route和chamberMmsRoute上设置mmsRouteDto的属性
                    setMmsRouteDto(sonMmsRouteDto, eachSonRoute, sonChamberMmsRoute);

                    // 添加子路由
                    sonMmsRouteDtoList.add(sonMmsRouteDto);
                }

                mmsRouteDto.setChildren(sonMmsRouteDtoList);
                mmsRouteDtoList.add(mmsRouteDto);
            }
        }

        // 自定义路由
        if (extendMmsRouteList.size() > 0) {
            // 根据parentId分组
            Map<Long, List<XhyChamberMmsRoute>> parentIdMapChamberMmsRouteList = extendMmsRouteList.stream()
                    .collect(Collectors.groupingBy(XhyChamberMmsRoute::getParentId));

            // 取出拓展路由的父级路由
            List<XhyChamberMmsRoute> parentExtendRouteList = parentIdMapChamberMmsRouteList.getOrDefault(0L, new ArrayList<>());
            for (XhyChamberMmsRoute eachParentExtendRoute : parentExtendRouteList) {
                MmsRouteDto extendMmsRouteDto = new MmsRouteDto();
                // 从chamberMmsRoute上设置extendMmsRouteDto的属性
                setExtendMmsRouteDto(extendMmsRouteDto, eachParentExtendRoute);

                // 取出其子路由
                List<XhyChamberMmsRoute> sonChamberMmsRoute = parentIdMapChamberMmsRouteList
                        .getOrDefault(eachParentExtendRoute.getId(), new ArrayList<>());
                List<MmsRouteDto> sonExtendMmsRouteDtoList = new ArrayList<>();
                for (XhyChamberMmsRoute eachSonChamberMmsRoute : sonChamberMmsRoute) {
                    MmsRouteDto sonExtendMmsRouteDto = new MmsRouteDto();
                    // 从chamberMmsRoute上设置extendMmsRouteDto的属性
                    setExtendMmsRouteDto(sonExtendMmsRouteDto, eachSonChamberMmsRoute);
                    sonExtendMmsRouteDtoList.add(sonExtendMmsRouteDto);
                }

                extendMmsRouteDto.setChildren(sonExtendMmsRouteDtoList);
                mmsRouteDtoList.add(extendMmsRouteDto);
            }
        }

        return mmsRouteDtoList;
    }

    private void setExtendMmsRouteDto(MmsRouteDto extendMmsRouteDto, XhyChamberMmsRoute extendChamberMmsRoute) {
        extendMmsRouteDto.setChamberMmsRouteId(extendChamberMmsRoute.getId());
        extendMmsRouteDto.setRouteName(extendChamberMmsRoute.getRouteName());
        extendMmsRouteDto.setRoutePath(extendChamberMmsRoute.getRoutePath());
        extendMmsRouteDto.setType(3);
        extendMmsRouteDto.setIsExtend(1);
        extendMmsRouteDto.setName(extendChamberMmsRoute.getName());
        extendMmsRouteDto.setOnShow(extendChamberMmsRoute.getOnShow());
        extendMmsRouteDto.setArticleId(extendChamberMmsRoute.getArticleId());
        extendMmsRouteDto.setCategoryId(extendChamberMmsRoute.getCategoryId());
    }

    private void setMmsRouteDto(MmsRouteDto mmsRouteDto, XhyRoute route, XhyChamberMmsRoute chamberMmsRoute) {
        mmsRouteDto.setChamberMmsRouteId(chamberMmsRoute.getId());
        mmsRouteDto.setRouteName(route.getPathName());
        mmsRouteDto.setRoutePath(route.getRouting());
        mmsRouteDto.setType(route.getMmsRouteType());
        mmsRouteDto.setIsExtend(0);
        mmsRouteDto.setName(chamberMmsRoute.getName());
        mmsRouteDto.setOnShow(chamberMmsRoute.getOnShow());
        mmsRouteDto.setArticleId(chamberMmsRoute.getArticleId());
        mmsRouteDto.setCategoryId(chamberMmsRoute.getCategoryId());
    }

    private List<XhyChamberMmsRoute> getMmsRouteByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyChamberMmsRoute.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        return mmsRouteMapper.selectByExample(example);
    }

    @Override
    public List<MmsRouteDto> getMmsRouteByMemberType(Integer shId, Integer memberType) {
        List<MmsRouteDto> mmsRouteList = getMmsRouteList(shId);
        return disposeMmsRoute(mmsRouteList, memberType);
    }

    private List<MmsRouteDto> disposeMmsRoute(List<MmsRouteDto> mmsRouteDtoList, Integer memberType) {
        List<MmsRouteDto> mmsRouteVo = new ArrayList<>();
        for (MmsRouteDto mmsRouteDto : mmsRouteDtoList) {
            MmsRouteDto mmsRoute = new MmsRouteDto();
            Integer type = mmsRouteDto.getType();
            Boolean onShow = mmsRouteDto.getOnShow();
            // 未启用跳过
            if (!onShow) {
                continue;
            }
            if (memberType != null && memberType.equals(3 - type)) {
                continue;
            }
            mmsRoute.setName(mmsRouteDto.getName());
            mmsRoute.setRouteName(mmsRouteDto.getRouteName());
            mmsRoute.setRoutePath(mmsRouteDto.getRoutePath());
            mmsRoute.setIsExtend(mmsRouteDto.getIsExtend());
            mmsRoute.setCategoryId(mmsRouteDto.getCategoryId());
            mmsRoute.setArticleId(mmsRouteDto.getArticleId());
            List<MmsRouteDto> children = mmsRouteDto.getChildren();
            if (children != null && children.size() > 0) {
                List<MmsRouteDto> childrenRoute = disposeMmsRoute(children, memberType);
                mmsRoute.setChildren(childrenRoute);
            }
            mmsRouteVo.add(mmsRoute);
        }
        return mmsRouteVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMmsRouteList(Integer shId, List<MmsRouteDto> mmsRouteList) {
        if (mmsRouteList == null || mmsRouteList.isEmpty()) {
            return;
        }

        // 查询出现有的配置
        List<XhyChamberMmsRoute> existChamberMmsRouteList = getMmsRouteByShId(shId);
        // 过滤出自定义路由
        List<XhyChamberMmsRoute> existExtendChamberMmsRouteList = existChamberMmsRouteList.stream()
                .filter(e -> Objects.equals(e.getIsExtend(), 1)).collect(Collectors.toList());
        // 收集存在的自定义路由的id
        List<Long> existExtendMmsRouteId = existExtendChamberMmsRouteList.stream()
                .map(XhyChamberMmsRoute::getId).collect(Collectors.toList());
        // 将要删除的自定义路由设为存在的自定义路由
        List<XhyChamberMmsRoute> deletedList = new ArrayList<>(existExtendChamberMmsRouteList);

        Date now = new Date();
        // 要插入的记录
        List<XhyChamberMmsRoute> insertList = new ArrayList<>();
        // 要更新的记录
        List<XhyChamberMmsRoute> updateList = new ArrayList<>();
        // 平铺上下级菜单并添加更新结果集
        for (MmsRouteDto eachRouteDto : mmsRouteList) {
            // 根据一级菜单设置插入或者更新的记录
            setModifyList(shId, eachRouteDto, 0L, insertList, updateList, deletedList, existExtendMmsRouteId, now);

            List<MmsRouteDto> sonMmsRouteDtoList = eachRouteDto.getChildren();
            if (sonMmsRouteDtoList == null || sonMmsRouteDtoList.isEmpty()) {
                continue;
            }

            for (MmsRouteDto eachSonMmsRouteDto : sonMmsRouteDtoList) {
                // 取出parentId
                Long parentId = eachRouteDto.getChamberMmsRouteId();
                setModifyList(shId, eachSonMmsRouteDto, parentId, insertList, updateList, deletedList, existExtendMmsRouteId, now);
            }
        }

        if (insertList.size() > 0) {
            mmsRouteMapper.batchInsertSelectiveWithoutGeneratedKeys(insertList);
        }
        if (updateList.size() > 0) {
            mmsRouteMapper.batchUpdateSelective(updateList);
        }
        if (deletedList.size() > 0) {
            deletedList.forEach(e -> {
                e.setUpdateTime(now);
                e.setDeleted(true);
            });
            mmsRouteMapper.batchUpdateSelective(deletedList);
        }

        // 更新关联属性为null
        updateArticleAndCategoryNull(shId, existChamberMmsRouteList, updateList);
    }

    /**
     * 更新路由关联的 文章 和 栏目为空
     *
     * @param shId                     商会id
     * @param existChamberMmsRouteList 该协会存在的 mms 路由
     * @param updateList               更新列表
     */
    private void updateArticleAndCategoryNull(Integer shId, List<XhyChamberMmsRoute> existChamberMmsRouteList,
                                              List<XhyChamberMmsRoute> updateList) {
        if (existChamberMmsRouteList == null || existChamberMmsRouteList.isEmpty()) {
            return;
        }
        if (updateList == null || updateList.isEmpty()) {
            return;
        }

        // 收集这些已存在 mms 路由记录关联的 路由id
        List<Integer> theRouteIds = existChamberMmsRouteList.stream()
                .filter(e -> Objects.equals(e.getIsExtend(), 0) && e.getRouteId() != null)
                .map(XhyChamberMmsRoute::getRouteId)
                .distinct()
                .collect(Collectors.toList());
        // 查询已存在 mms 路由关联的 路由记录
        List<XhyRoute> routeList = adminRouteQueryService.getRoutesByIds(theRouteIds);
        if (routeList == null || routeList.isEmpty()) {
            return;
        }

        // 需要更新 关联的文章id 和 栏目id 的路由path
        List<String> needUpdateRoutePathList = Arrays.asList(MmsRoutePathEnum.HOME.getPath(),
                MmsRoutePathEnum.SUBMISSION.getPath());
        // 从路由中过滤出 要更新的 路由id xhy_route 的id
        List<Integer> needUpdateRouteIds = routeList.stream()
                .filter(e -> needUpdateRoutePathList.contains(e.getRouting()))
                .map(XhyRoute::getId)
                .collect(Collectors.toList());

        // 收集这些 MMS 路由记录 的id
        List<Long> needUpdateMmsRouteIds = existChamberMmsRouteList.stream()
                .filter(e -> needUpdateRouteIds.contains(e.getRouteId()))
                .map(XhyChamberMmsRoute::getId)
                .distinct().collect(Collectors.toList());
        // 更新 articleId 和 categoryId 为 null
        List<Long> updateIds = updateList.stream()
                .filter(e -> needUpdateMmsRouteIds.contains(e.getId()) && e.getArticleId() == null && e.getCategoryId() == null)
                .map(XhyChamberMmsRoute::getId)
                .distinct()
                .collect(Collectors.toList());
        if (updateIds.isEmpty()) {
            return;
        }

        mmsRouteMapper.updateArticleIdAndCategoryIdNullByIds(shId, updateIds);
    }

    /**
     * 设置要更新的列表
     *
     * @param shId                  商会id
     * @param mmsRouteDto           mms路由dto
     * @param parentId              该路由的父级路由id
     * @param insertList            要插入的mms路由列表
     * @param updateList            要更新的mms路由列表
     * @param deletedList           要删除的mms路由列表
     * @param existExtendMmsRouteId 系统中存在的的自定义路由id
     * @param now                   当前时间
     */
    private void setModifyList(Integer shId, MmsRouteDto mmsRouteDto, Long parentId, List<XhyChamberMmsRoute> insertList,
                               List<XhyChamberMmsRoute> updateList, List<XhyChamberMmsRoute> deletedList,
                               List<Long> existExtendMmsRouteId, Date now) {
        if (!Objects.equals(mmsRouteDto.getIsExtend(), 1) && mmsRouteDto.getChamberMmsRouteId() == null) {
            // 不是拓展菜单 且 没有携带id 是在新增默认菜单 报错
            throw new ValidateException("数据错误！");
        }
        XhyChamberMmsRoute modifyOne = new XhyChamberMmsRoute();
        modifyOne.setId(mmsRouteDto.getChamberMmsRouteId());
        modifyOne.setShId(shId);
        // 拓展路由才用当前表的parentId
        modifyOne.setParentId(Objects.equals(mmsRouteDto.getIsExtend(), 1) ? parentId : 0L);
        modifyOne.setName(mmsRouteDto.getName());
        modifyOne.setOnShow(mmsRouteDto.getOnShow());
        // 文章id 首页用
        modifyOne.setArticleId(mmsRouteDto.getArticleId());
        // 栏目id 会员投稿用
        modifyOne.setCategoryId(mmsRouteDto.getCategoryId());
        modifyOne.setUpdateTime(now);
        // 自定义菜单 还需要设置 routeName 和 routePath
        if (Objects.equals(mmsRouteDto.getIsExtend(), 1)) {
            modifyOne.setRouteName(mmsRouteDto.getRouteName());
            modifyOne.setRoutePath(mmsRouteDto.getRoutePath());
            modifyOne.setIsExtend(1);
        }

        // 是自定义路由且id不存在系统中
        if (Objects.equals(mmsRouteDto.getIsExtend(), 1) &&
                !existExtendMmsRouteId.contains(modifyOne.getId())) {
            modifyOne.setId(SequenceUtils.getLongSequence());
            modifyOne.setCreateTime(now);
            // 回传设置的id
            mmsRouteDto.setChamberMmsRouteId(modifyOne.getId());
            insertList.add(modifyOne);
        } else {
            // 移除自定义中要删除的路由id
            deletedList.removeIf(e -> Objects.equals(e.getId(), modifyOne.getId()));
            updateList.add(modifyOne);
        }
    }

    @Override
    public void updateChamberMmsRoutes(XhyRoute routing) {
        // 参数检测
        if (routing == null || routing.getId() == null) {
            return;
        }

        // 现在暂时只有删除时 会移除所有协会的该路由 其他情况先返回
        if (!Objects.equals(routing.getDeleted(), true)) {
            return;
        }

        ZPExample example = new ZPExample(XhyChamberMmsRoute.class);
        example.and()
                .andEqualTo("deleted", 0)
                .andEqualTo("routeId", routing.getId());
        XhyChamberMmsRoute update = new XhyChamberMmsRoute();
        update.setUpdateTime(new Date());
        update.setDeleted(true);

        mmsRouteMapper.updateByExampleSelective(update, example);
    }

    @Override
    public void addChamberMmsRoutes(XhyRoute routing) {
        if (routing == null || routing.getId() == null) {
            return;
        }

        // 查询出所有协会 给每个协会添加mms路由
        List<TkChamber> chamberList = chamberService.findAll();

        Date now = new Date();
        List<XhyChamberMmsRoute> insertMmsRouteList = new ArrayList<>();
        for (TkChamber eachChamber : chamberList) {
            XhyChamberMmsRoute newChamberMmsRoute = new XhyChamberMmsRoute();
            newChamberMmsRoute.setId(SequenceUtils.getLongSequence());
            newChamberMmsRoute.setShId(eachChamber.getId());
            newChamberMmsRoute.setRouteId(routing.getId());
            newChamberMmsRoute.setName("");
            newChamberMmsRoute.setIsExtend(0);
            // super新添加的先不启用
            newChamberMmsRoute.setOnShow(false);
            newChamberMmsRoute.setCreateTime(now);
            newChamberMmsRoute.setUpdateTime(now);
            newChamberMmsRoute.setDeleted(false);

            insertMmsRouteList.add(newChamberMmsRoute);
        }

        mmsRouteMapper.batchInsertSelectiveWithoutGeneratedKeys(insertMmsRouteList);
    }

    /**
     * 初始化mms路由
     */
    @EventListener(ChamberInitEvent.class)
    public void initMmsRoute(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        // 获取所有的mms路由
        List<XhyRoute> defaultMmsRouteList = adminRouteQueryService.getAllRoutersByRouteType(2);
        Date now = new Date();
        List<XhyChamberMmsRoute> insertList = new ArrayList<>();

        // 根据默认的mms路由制作该协会的mms路由配置
        for (XhyRoute eachDefaultRoute : defaultMmsRouteList) {
            XhyChamberMmsRoute newChamberMmsRoute = new XhyChamberMmsRoute();
            newChamberMmsRoute.setId(SequenceUtils.getLongSequence());
            newChamberMmsRoute.setShId(shId);
            newChamberMmsRoute.setRouteId(eachDefaultRoute.getId());
            newChamberMmsRoute.setParentId(0L);
            if ("/home".equals(eachDefaultRoute.getRouting())) {
                newChamberMmsRoute.setName("首页");
            } else {
                newChamberMmsRoute.setName("");
            }
            newChamberMmsRoute.setIsExtend(0);
            newChamberMmsRoute.setOnShow(true);
            newChamberMmsRoute.setCreateTime(now);
            newChamberMmsRoute.setUpdateTime(now);
            newChamberMmsRoute.setDeleted(false);

            insertList.add(newChamberMmsRoute);
        }

        mmsRouteMapper.batchInsertSelectiveWithoutGeneratedKeys(insertList);
    }
}
