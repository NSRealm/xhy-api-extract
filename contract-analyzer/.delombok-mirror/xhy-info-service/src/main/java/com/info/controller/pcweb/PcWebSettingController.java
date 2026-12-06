package com.info.controller.pcweb;

import com.info.config.anno.DomainMapping;
import com.info.entity.bo.*;
import com.info.entity.dto.NavigationItem;
import com.info.service.CategoryService;
import com.info.service.XhyWebSettingService;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 获取官网配置api
 * @createTime 2023年08月16日 17:15:00
 */
@RestController
@RequestMapping("pcWeb/${application.prefix}/setting")
@Tag(name= "官网配置api")
public class PcWebSettingController {

    @Autowired
    private XhyWebSettingService webService;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private CategoryService categoryService;

    @GetMapping("modules")
    @Operation(summary = "模块列表")
    public Object modules(@DomainMapping XhyWebDomainSiteBo site, @RequestParam(defaultValue = "0")Integer parentId){
        List<XhyWebModuleBo> modules = webService.getModules(site.getShId(), site.getId(), true, parentId);
        return ResponseUtil.ok(modules);
    }

    @GetMapping("headSetting")
    @Operation(summary = "获取顶部配置")
    public Object headSetting(@DomainMapping XhyWebDomainSiteBo site){
        XhyWebHeadBo headSetting = webService.getHeadSetting(site.getShId(), site.getId());
        return ResponseUtil.ok(headSetting);
    }

    @GetMapping("globalSetting")
    @Operation(summary = "获取全局配置")
    public Object globalSetting(@DomainMapping XhyWebDomainSiteBo site){
        XhyWebGlobalBo globalSetting = webService.getGlobalSetting(site.getShId(), site.getId());
        return ResponseUtil.ok(globalSetting);
    }

    @GetMapping("footSetting")
    @Operation(summary = "获取底部配置")
    public Object footSetting(@DomainMapping XhyWebDomainSiteBo site){
        XhyWebFootBo footSetting = webService.getFootSetting(site.getShId(), site.getId());
        return ResponseUtil.ok(footSetting);
    }

    @GetMapping("/navBars")
    @Operation(summary = "获取导航栏信息")
    public Object navBars(@DomainMapping XhyWebDomainSiteBo site) {
        String key = Constants.PC_WEB_NAVIGATION + site.getShId() + ":" + site.getId();

        //先查缓存，命中直接返回，避免所有请求都去抢分布式锁
        Object cache = redisUtil.get(key);
        if (cache != null) {
            redisUtil.expire(key, 60 * 15);
            return ResponseUtil.ok(cache);
        }

        //缓存未命中才加锁，锁内二次判缓存，防止并发请求同时打到库
        RLock lock = redisUtil.getLock(Constants.CONTRIBUTE_LOCK + "pcNav" + site.getShId() + ":" + site.getId());
        Map<String, Object> map = new HashMap<>();
        boolean locked = false;
        try {
            lock.lock();
            locked = true;

            //可能已被前一个持锁请求写入缓存，直接复用
            cache = redisUtil.get(key);
            if (cache != null) {
                redisUtil.expire(key, 60 * 15);
                return ResponseUtil.ok(cache);
            }

            List<NavigationItem> navBars = webService.getNavBars(site.getShId(), true, site.getId());
            map.put("list", navBars);
            redisUtil.set(key, map, 60 * 15);
        } finally {
            //lock() 抛异常时本线程并未持锁，不能解锁
            if (locked) {
                lock.unlock();
            }
        }

        return ResponseUtil.ok(map);
    }

    @GetMapping("/childList")
    @Operation(summary = "获取子栏目列表")
    public Object getList(@DomainMapping Integer mappingShId, @RequestParam Integer parentSn) {
        if (parentSn == 0) {
            return ResponseUtil.ok();
        }
        List<NavigationItem> parent = categoryService.getParentNavItems(mappingShId, parentSn);
        webService.setSpecialColumn(parent, mappingShId);

        return ResponseUtil.ok(parent);
    }

    @GetMapping("getByDomain")
    public Object getByDomain(@DomainMapping XhyWebDomainSiteBo webSetting) {
        return ResponseUtil.ok(webSetting);
    }
}
