package com.info.controller.admin;

import com.info.entity.bo.XhyWebFootBo;
import com.info.entity.bo.XhyWebGlobalBo;
import com.info.entity.bo.XhyWebHeadBo;
import com.info.entity.bo.XhyWebModuleBo;
import com.info.entity.dto.AddArticleToViewCarouselDto;
import com.info.service.WbDomainSiteService;
import com.info.service.XhyWebSettingService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author lxl
 * @Description 官网配置api
 * @createTime 2023年08月15日 11:27:00
 */
@RestController
@RequestMapping("/admin/${application.prefix}/web")
@Tag(name= "官网配置api")
public class AdminWebSiteController {

    @Autowired
    private XhyWebSettingService webSettingService;
    @Autowired
    private WbDomainSiteService wbDomainSiteService;

    @GetMapping("domainSites")
    @Operation(summary="获取官网站点列表")
    public Object getSettings(@RequestShId Integer shId) {
        return ResponseUtil.ok(wbDomainSiteService.getSitesByShId(shId));
    }

    @GetMapping("globalSetting")
    @Operation(summary = "获取全局配置")
    public Object globalSetting(@RequestShId Integer shId, @RequestParam Integer siteId){
        return ResponseUtil.ok(webSettingService.getGlobalSetting(shId, siteId));
    }

    @PostMapping("updateGlobalSetting")
    @Operation(summary = "编辑全局配置")
    public Object updateGlobalSetting(@RequestShId Integer shId, @RequestBody @Validated XhyWebGlobalBo global){
        // 租户取登录态，覆盖请求体里的 shId
        global.setShId(shId);
        webSettingService.updateGlobalSetting(global);
        return ResponseUtil.ok();
    }

    @GetMapping("headSetting")
    @Operation(summary = "获取顶部配置")
    public Object headSetting(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer siteId){
        return ResponseUtil.ok(webSettingService.getHeadSetting(shId, siteId));
    }

    @PostMapping("updateHeadSetting")
    @Operation(summary = "编辑顶部配置")
    public Object updateHeadSetting(@RequestShId Integer shId, @RequestBody @Validated XhyWebHeadBo head){
        // 租户取登录态，覆盖请求体里的 shId
        head.setShId(shId);
        webSettingService.updateHeadSetting(head);
        return ResponseUtil.ok();
    }


    @GetMapping("footSetting")
    @Operation(summary = "获取底部配置")
    public Object footSetting(@RequestShId Integer shId, @RequestParam Integer siteId){
        return ResponseUtil.ok(webSettingService.getFootSetting(shId, siteId));
    }

    @PostMapping("updateFootSetting")
    @Operation(summary = "编辑底部配置")
    public Object updateFootSetting(@RequestShId Integer shId, @RequestBody @Validated XhyWebFootBo foot){
        // 租户取登录态，覆盖请求体里的 shId
        foot.setShId(shId);
        webSettingService.updateFootSetting(foot);
        return ResponseUtil.ok();
    }

    @GetMapping("getModules")
    @Operation(summary = "获取首页模块列表")
    public Object getModules(@RequestShId Integer shId,@RequestParam(defaultValue = "0") Integer parentId, Integer siteId){
        return ResponseUtil.ok(webSettingService.getModules(shId, siteId, null, parentId));
    }

    @PostMapping("addModule")
    @Operation(summary = "添加首页模块")
    public Object addModule(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyWebModuleBo webModule){
        // 租户取登录态，覆盖请求体里的 shId
        webModule.setShId(shId);
        webSettingService.addModules(webModule);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteModule")
    @Operation(summary = "删除首页模块")
    public Object deleteModule(@RequestShId Integer shId, @RequestParam Integer id){
        webSettingService.deleteModule(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("updateModuleStatus")
    @Operation(summary = "修改首页模块上下线状态")
    public Object updateModuleStatus(@RequestShId Integer shId, @RequestParam Integer id){
        webSettingService.updateModuleStatus(shId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("updateModule")
    @Operation(summary = "编辑首页模块")
    public Object updateModule(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) XhyWebModuleBo webModule){
        // 租户取登录态，覆盖请求体里的 shId
        webModule.setShId(shId);
        webSettingService.updateModule(shId, webModule);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "调整模块排序")
    public Object updateModuleSort(@RequestShId Integer shId, @RequestParam Integer id ,@RequestParam Integer sortOrder){
        webSettingService.updateModuleSort(shId, id, sortOrder);
        return ResponseUtil.ok();
    }

    @GetMapping("navBars")
    @Operation(summary = "导航栏")
    public Object navBars(@RequestShId Integer shId, @RequestParam Integer siteId){
        return ResponseUtil.ok(webSettingService.getNavBars(shId,false, siteId));
    }

    @PostMapping("saveNavBars")
    @Operation(summary = "保存导航栏")
    public Object methodName(@RequestShId Integer shId,@RequestParam String navBars, @RequestParam Integer siteId){
        webSettingService.saveNavBars(shId, navBars, siteId);
        return ResponseUtil.ok();
    }

    @GetMapping("viewCarouselSyncEligible")
    @Operation(summary = "是否可同步官网视图轮播", description = "新闻上轮播勾选项：主站点存在已上线单篇文章视图轮播时 eligible=true")
    public Object viewCarouselSyncEligible(@RequestShId Integer shId) {
        return ResponseUtil.ok(webSettingService.getViewCarouselSyncEligible(shId));
    }

    @PostMapping("addArticleToViewCarousel")
    @Operation(summary = "文章加入官网视图轮播", description = "写入主站点第一个已上线单篇文章视图轮播；已在列表则幂等成功")
    public Object addArticleToViewCarousel(@RequestShId Integer shId, @RequestBody @Validated AddArticleToViewCarouselDto dto) {
        dto.setShId(shId);
        webSettingService.addArticleToViewCarousel(dto.getShId(), dto.getArticleId());
        return ResponseUtil.ok();
    }

}
