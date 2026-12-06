package com.shy.admin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.PractitionerTypeConfigDto;
import com.shy.db.service.PractitionerTypeService;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 从业类型（秘书处）—— **只管从业**。
 * <p>
 * 三件事：
 * <ol>
 *   <li>{@code typeList}：**「基础类型 + 从业配置」的组装视图**（证书名、管理机构、各表单 id、
 *       开没开登记）。只有从业域拼得出来 —— 配置行在它手上。**只返回已开启登记的类型**；
 *       全量类型（含"不用从业"的类型）走 {@code admin/actorType/typeList}。</li>
 *   <li>{@code getTypeInfo}：按 id 读同一条组装视图，给"上一级"（个人/单位字段）的编辑弹窗
 *       回填"开没开登记"用 —— 这样类型列表接口就不必塞进从业字段。</li>
 *   <li>{@code saveConfig}：开关登记 / 年审 + 证书 + 管理机构 + 评价 + 基础分。
 *       **只写调用方给的列**，所以只改开关的提交不会把证书 / 管理机构清掉。</li>
 * </ol>
 * 类型自身（建类型、改名、软删）在 {@code AdminActorTypeController}（{@code admin/actorType/*}）。
 * <p>
 * 租户 id 统一取自登录令牌，不再接收前端传入的 shId。
 */
@RestController
@RequestMapping("admin/practitionerType")
@Tag(name = "从业类型api-从业配置")
public class AdminPractitionerTypeController {

    @Autowired
    private PractitionerTypeService practitionerTypeService;

    @GetMapping("typeList")
    @Operation(summary = "类型+从业配置列表（只含已开启登记的类型）, subjectType 1人员 2单位")
    public Object typeList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer subjectType,
                           @LoginInfo XhyPrincipal principal) {
        // 分支机构管理员（adminBranch > 0）只看「管理机构 = 本机构」的类型；空/0 = 总会，不过滤。
        // 过滤条件打在从业配置表上，所以"没有配置行（不用从业）"的类型天然不落进分支管理员的列表（= 总会直管）
        Integer manageBranchId = principal != null && principal.getAdminBranch() > 0 ? principal.getAdminBranch() : null;
        // 从业域只认「已开启登记」的类型：未开启登记的类型不算从业，全量类型（含不用从业的）
        // 请走 admin/actorType/typeList —— 类型维护页看的是那一份，避免关掉登记后从维护入口消失。
        List<ActorTypeResp> typeList = practitionerTypeService.getTypeList(shId, subjectType, manageBranchId);
        return ResponseUtil.ok(typeList);
    }

    @GetMapping("getTypeInfo")
    @Operation(summary = "按 id 读类型+从业配置（含是否已开登记）")
    public Object getTypeInfo(@RequestParam Long typeId, @RequestShId Integer shId) {
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(typeId, shId);
        return ResponseUtil.ok(typeInfo);
    }

    @PostMapping("saveConfig")
    @Operation(summary = "保存从业配置（开关登记/年审、证书、管理机构、评价、基础分）")
    public Object saveConfig(@RequestBody @Validated(Valid.Update.class) PractitionerTypeConfigDto config,
                             @LoginInfo XhyPrincipal principal,
                             @RequestShId Integer shId) {
        config.setShId(shId);
        practitionerTypeService.saveConfig(config, principal != null ? principal.getAdminBranch() : null);
        return ResponseUtil.ok();
    }
}
