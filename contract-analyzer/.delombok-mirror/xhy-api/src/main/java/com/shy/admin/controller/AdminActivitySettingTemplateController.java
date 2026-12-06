package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivitySettingTemplateAddDto;
import com.shy.db.dto.ActivitySettingTemplateSaveDto;
import com.shy.db.dto.ActivitySettingTemplateUpdateDto;
import com.shy.db.service.ActivitySettingTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 活动设置模板：列表/CRUD；创建活动保存时按模板 id 套用设置，copyForm 与复制活动同一路径。
 * 租户身份统一取自登录令牌，请求体中的 shId 会被服务端覆盖。
 */
@RestController
@RequestMapping("/admin/activitySettingTemplate")
@Tag(name = "活动设置模板")
public class AdminActivitySettingTemplateController {

    @Resource
    private ActivitySettingTemplateService activitySettingTemplateService;

    @GetMapping("/defaults")
    @Operation(summary = "平台默认活动设置")
    public Object defaults() {
        return ResponseUtil.ok(activitySettingTemplateService.getDefaults());
    }

    @GetMapping("/list")
    @Operation(summary = "活动设置模板列表")
    public Object list(@RequestShId Integer shId,
                       @RequestParam(required = false) Integer activityType,
                       @RequestParam(required = false) Integer belongType,
                       @RequestParam(required = false) Boolean forAdd,
                       @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(activitySettingTemplateService.getList(shId, activityType, belongType, forAdd, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "活动设置模板详情")
    public Object detail(@PathVariable Integer id, @RequestShId Integer shId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(activitySettingTemplateService.getDetail(id, shId, principal));
    }

    @PostMapping("/add")
    @Operation(summary = "新增活动设置模板")
    public Object add(@RequestBody @Validated ActivitySettingTemplateAddDto dto,
                      @RequestShId Integer shId,
                      @RequestUser Long userId,
                      @LoginInfo XhyPrincipal principal) {
        dto.setShId(shId);
        return ResponseUtil.ok(activitySettingTemplateService.add(dto, userId, principal));
    }

    @PostMapping("/{id}/update")
    @Operation(summary = "更新模板名称/所属")
    public Object update(@PathVariable Integer id,
                         @RequestBody @Validated ActivitySettingTemplateUpdateDto dto,
                         @RequestShId Integer shId,
                         @RequestUser Long userId,
                         @LoginInfo XhyPrincipal principal) {
        dto.setShId(shId);
        activitySettingTemplateService.update(id, shId, dto, userId, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("/{id}/saveSettings")
    @Operation(summary = "保存模板设置快照")
    public Object saveSettings(@PathVariable Integer id,
                               @RequestBody @Validated ActivitySettingTemplateSaveDto dto,
                               @RequestShId Integer shId,
                               @RequestUser Long userId,
                               @LoginInfo XhyPrincipal principal) {
        dto.setShId(shId);
        activitySettingTemplateService.saveSettings(id, shId, dto, userId, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("/{id}/delete")
    @Operation(summary = "删除活动设置模板")
    public Object delete(@PathVariable Integer id, @RequestShId Integer shId, @RequestUser Long userId,
                         @LoginInfo XhyPrincipal principal) {
        activitySettingTemplateService.delete(id, shId, userId, principal);
        return ResponseUtil.ok();
    }
}
