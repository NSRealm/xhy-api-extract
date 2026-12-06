package com.info.controller.superAdmin;

import cn.hutool.extra.spring.SpringUtil;
import com.info.entity.bo.XhyWebDomainSiteBo;
import com.info.service.WbDomainSiteService;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/10/24
 */
@RestController
@RequestMapping("superAdmin/${application.prefix}/webSetting")
@Tag(name= "商会官网配置api")
public class SuperAdminWebSettingController {

    @Autowired
    private WbDomainSiteService wbDomainSiteService;

    @GetMapping("sites")
    @Operation(summary="获取单个客户域名站点列表")
    public Object getSettings(@RequestParam Integer shId) {
        return ResponseUtil.ok(wbDomainSiteService.getSitesByShId(shId));
    }

    @PostMapping("saveOrUpdate")
    @Operation(summary="保存或更新官网配置")
    public Object saveOrUpdate(@RequestBody @Validated XhyWebDomainSiteBo domainSite) {
        wbDomainSiteService.saveOrUpdate(domainSite);
        return ResponseUtil.ok();
    }

    @PostMapping("copySite")
    @Operation(summary="复制站点")
    public Object copySite(@RequestParam Integer shId,@RequestParam Integer copySiteId) {
        wbDomainSiteService.copySite(shId, copySiteId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteSite")
    @Operation(summary = "删除站点")
    public Object deleteSite(@RequestParam Integer siteId) {
        wbDomainSiteService.deleteSite(siteId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateMainSite")
    @Operation(summary = "选定主站点")
    public Object updateMainSite(@RequestParam Integer shId, @RequestParam Integer id) {
        wbDomainSiteService.updateMainSite(shId, id);
        return ResponseUtil.ok();
    }

    @GetMapping("/list4SEO")
    @Operation(summary = "所有客户站点管理列表")
    public Object getList4Seo(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer limit,
                              @RequestParam(required = false) String chamberName,
                              @RequestParam(required = false) String domainName,
                              @RequestParam(required = false) Byte openHttps,
                              @RequestParam(required = false) Byte passedBd,
                              @RequestParam(required = false) Integer sslTime,
                              @RequestUser @Parameter(hidden = true) Long loginUserId) {
        return ResponseUtil.ok(wbDomainSiteService.getChamberList4Seo(page, limit, chamberName, domainName, openHttps, passedBd, sslTime, loginUserId));
    }

    @PostMapping("/updateOpenHttps")
    @Operation(summary = "修改站点https开启状态")
    public Object updateOpenHttps(@RequestParam Integer siteId, @RequestParam Byte openHttps) {
        if (openHttps > (byte) 1 || openHttps < (byte) 0) {
            return ResponseUtil.fail(-1, "参数错误!");
        }
        int result = wbDomainSiteService.updateOpenHttps(siteId, openHttps);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updatePassedBd")
    @Operation(summary = "修改站点https状态")
    public Object updatePassedBd(@RequestParam Integer siteId, @RequestParam Byte passedBd) {
        if (passedBd > (byte) 1 || passedBd < (byte) 0) {
            return ResponseUtil.fail(-1, "参数错误!");
        }
        int result = wbDomainSiteService.updatePassedBd(siteId, passedBd);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateBdCode")
    @Operation(summary = "修改站点百度标签码")
    public Object updateBdCode(@RequestParam Integer siteId, @RequestParam String bdCode) {
        int result = wbDomainSiteService.updateBdCode(siteId, bdCode);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateBingCode")
    @Operation(summary = "修改站点Bing标签码")
    public Object updateBingCode(@RequestParam Integer siteId, String bingCode) {
        int result = wbDomainSiteService.updateBingCode(siteId, bingCode);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateBdStatCode")
    @Operation(summary = "修改站点百度统计码")
    public Object updateBdStatCode(@RequestParam Integer siteId, @RequestParam String bdStatCode) {
        int result = wbDomainSiteService.updateBdStatCode(siteId, bdStatCode);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/queryBdCode")
    @Operation(summary = "获取站点百度标签码")
    public Object queryBdCode(@RequestParam Integer siteId) {
        String result = wbDomainSiteService.queryBdCode(siteId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateDomain")
    @Operation(summary = "修改站点来源和域名信息")
    public Object updateDomain(@RequestParam Integer siteId, String domain, String source) {
        int result = wbDomainSiteService.updateDomain(siteId, domain, source);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/pushUrlToBd")
    @Operation(summary = "百度推送")
    public Object pushUrlToBd(@RequestParam Integer siteId) {
        if (!Constants.isProd()) {
            return ResponseUtil.fail(456, "非生产环境，不支持百度推送！");
        }
        wbDomainSiteService.asyncPushUrlToBd(siteId);
        return ResponseUtil.ok();
    }
}
