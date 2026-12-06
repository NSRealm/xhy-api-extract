package com.shy.mms.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.CosInfoDto;
import com.shy.db.dto.MmsRouteDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyCache;
import com.shy.db.entity.XhyGlobalProcessConfig;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms")
public class MmsChamberController {

    @Autowired
    private CosInfoService cosInfoService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private ChamberMmsRouteService mmsRouteService;
    @Autowired
    private ChamberService chamberService;
    @Resource
    private CacheService cacheService;
    @Autowired
    private HomeIconService homeIconService;
    @Autowired
    private CdnDomainService cdnDomainService;
    @Autowired
    private FormService formService;
    @Resource
    private ExportTaskService exportTaskService;

    @GetMapping("homeIcons")
    public Object homeIcons(@RequestParam Integer shId) {
        return ResponseUtil.ok(homeIconService.getList(shId, 6, null));
    }

    /**
     * 可用 CDN 域名列表（由 /admin/cdnDomain/getAvailableDomain 迁移：mms 端统一走 /mms 前缀，不再调 admin 接口）
     */
    @GetMapping("cdnDomain/getAvailableDomain")
    public Object getAvailableDomain() {
        return ResponseUtil.ok(cdnDomainService.getAvailableDomains(0));
    }

    /**
     * 工具栏列表（由 /admin/homeIcon/list 迁移：mms 端统一走 /mms 前缀，参数与 admin 接口一致）
     */
    @GetMapping("homeIcon/list")
    public Object homeIconList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer location,
                               @RequestParam(required = false) Long subjectId) {
        return ResponseUtil.ok(homeIconService.getList(shId, location, subjectId));
    }

    @PostMapping("CosInfo/insertCosInfo")
    public Object insertCosInfo(@RequestBody @Valid CosInfoDto dto) {
        cosInfoService.insertCosInfo(dto);
        return ResponseUtil.ok();
    }

    @GetMapping("/getFileName")
    public Object getFileName(@RequestParam @Valid String url) {
        String fileName = cosInfoService.getFileName(url);
        return ResponseUtil.ok(fileName);
    }

    @PostMapping("/getFileNames")
    public Object getFileNames(@RequestBody @Valid List<String> urls) {
        Map<String, String> fileNameMap = cosInfoService.getFileNames(urls);
        return ResponseUtil.ok(fileNameMap);
    }

    /**
     * 后端缓存
     */
    @PostMapping("/chamber/saveCache")
    public Object saveCache(@Validated(com.shy.common.util.Valid.Create.class) @RequestBody XhyCache cache) {
        cacheService.saveCache(cache);
        return ResponseUtil.ok();
    }

    @GetMapping("/chamber/searchCache")
    public Object searchCache(@RequestParam Integer shId, @RequestParam String key) {
        return ResponseUtil.ok(cacheService.searchCache(shId, key));
    }

    @PostMapping("removeCache")
    public Object removeCache(@RequestParam Integer shId, @RequestParam String key) {
        cacheService.removeCache(shId, key);
        return ResponseUtil.ok();
    }

    @GetMapping("/chamber/chamberSetting")
    public Object chamberSetting(@RequestParam Integer shId) {
        return ResponseUtil.ok(chamberConfigService.getGlobalConfig(shId));
    }

    @GetMapping("chamberConfig/formConfig")
    public Object formConfig(@RequestParam Integer shId) {
        return ResponseUtil.ok(formService.getGlobalFormConfig(shId));
    }

    @GetMapping("getMmsRoute")
    public Object getMmsRoute(@RequestParam Integer shId, @RequestParam Integer memberType) {
        List<MmsRouteDto> mmsRoute = mmsRouteService.getMmsRouteByMemberType(shId, memberType);
        return ResponseUtil.ok(mmsRoute);
    }

    /**
     * 根据商会id 获取mms登录配置
     *
     * @param shId 商会id
     * @return mms 登录配置
     */
    @GetMapping("/getLoginConfig")
    @Operation(summary="获取mms登录配置")
    public Object getLoginConfig( @RequestParam Integer shId) {
        Map<String, Object> map = chamberConfigService.getMmsLoginConfig(shId);
        TkChamber chamber = chamberService.findById(shId);
        map.put("chamberName", chamber == null ? null : chamber.getName());

        return ResponseUtil.ok(map);
    }

    @GetMapping("applyCode")
    @Operation(summary = "获取入会小程序码，如果没有则生成")
    public Object applyCode( @RequestParam Integer shId){
        String applyCode = chamberService.getApplyCode(shId);
        return ResponseUtil.ok(applyCode);
    }

    @GetMapping("processConfig")
    @Operation(summary = "获取流程配置")
    public Object processConfig(@RequestParam Integer shId) {
        XhyGlobalProcessConfig processConfig = processTemplateService.getProcessConfig(shId);
        return ResponseUtil.ok(processConfig);
    }

    @GetMapping("exportTaskList")
    @Operation(summary = "导出任务列表")
    public Object exportTaskList(@RequestParam Integer shId,
                                 @RequestParam Integer page,
                                 @RequestParam Integer size,
                                 @RequestUser Long userId) {
        Map<String, Object> list = exportTaskService.exportTaskList(shId, page, size, userId);
        return ResponseUtil.ok(list);
    }

}
