package com.shy.wx.controller;

import com.google.common.collect.Maps;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.vo.ChamberDetail;
import com.shy.db.entity.TkPayMch;
import com.shy.db.entity.XhyCache;
import com.shy.db.entity.ZpChamberContact;
import com.shy.db.entity.ZpCorporateAccount;
import com.shy.db.service.ActivityService;
import com.shy.db.service.CacheService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.PayMchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx/chamber")
public class WxChamberController {
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private PayMchService payMchService;
    @Resource
    private CacheService cacheService;

    /**
     * 后端缓存
     */
    @PostMapping("saveCache")
    public Object saveCache(@Validated(Valid.Create.class) @RequestBody XhyCache cache) {
        cacheService.saveCache(cache);
        return ResponseUtil.ok();
    }

    @GetMapping("searchCache")
    public Object searchCache(@RequestParam Integer shId, @RequestParam String key) {
        return ResponseUtil.ok(cacheService.searchCache(shId, key));
    }

    @PostMapping("removeCache")
    public Object removeCache(@RequestParam Integer shId, @RequestParam String key) {
        cacheService.removeCache(shId, key);
        return ResponseUtil.ok();
    }

    /**
     * @param
     * @param id
     * @return
     * @desc 查看详情
     */
    @GetMapping("/detail")
    @DesensitizationData
    public Object getDetail(@RequestParam Integer id) {
        ChamberDetail chamber = chamberService.chamberDetail(id);
        if (null == chamber) {
            return ResponseUtil.fail();
        }
        int notOverActivityCount = activityService.getNotOverActivityCount(id, null);
        TkPayMch payMch = payMchService.getByShId(id, 1);
        if (payMch == null) {
            // 默认账户为空 查询分账收款账户是否存在
            payMch = payMchService.getByShId(id, 3);
        }

        HashMap<Object, Object> vo = Maps.newHashMap();
        vo.put("chamber", chamber);
        vo.put("notOverActivityCount", notOverActivityCount);
        vo.put("allowPay", payMch != null);

        return ResponseUtil.ok(vo);
    }

    @GetMapping("allianceMembers")
    public Object allianceMembers() {
        return ResponseUtil.unSupport();
    }

    @GetMapping("chamberSetting")
    @ApiDeprecated(version = "3.0.4")
    public Object chamberSetting(@RequestParam Integer shId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("contact/detail")
    public Object contactDetail(@RequestParam Integer shId) {
        ZpChamberContact chamberContact = chamberService.getContactDetail(shId);
        return ResponseUtil.ok(chamberContact);
    }

    @GetMapping("getCorporateAccount")
    public Object getCorporateAccount(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer offlineAccountId) {
        List<ZpCorporateAccount> corporateAccount = payMchService.getCorporateAccountById(shId, offlineAccountId);
        return ResponseUtil.ok(corporateAccount);
    }
}
