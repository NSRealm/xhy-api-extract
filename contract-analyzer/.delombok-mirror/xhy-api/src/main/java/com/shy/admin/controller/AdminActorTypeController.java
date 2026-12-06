package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.dto.ActorTypeBasicDto;
import com.shy.db.service.ActorTypeService;
import com.shy.db.vo.ActorTypeBasicVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 类型维护（秘书处）—— **只管类型自身**。
 * <p>
 * 本控制器只依赖主体域的 {@code ActorTypeService}：建类型（含属人/属单位表单）、改名、软删、类型列表，
 * 全部只碰 {@code xhy_actor_type}（删除前的占用校验查 {@code xhy_actor_type_ref}）。
 * <p>
 * 从业的事在 {@code AdminPractitionerTypeController}（{@code admin/practitionerType/*}）：
 * 开关登记 / 年审、证书、管理机构、评价，以及「类型 + 从业配置」的组装列表与从业子集过滤。
 * 拆开的原因：类型与从业已经解耦（不开启从业也能有类型），两个域各自只碰自己的表，
 * 一个"类型"接口不必压在从业服务上。
 */
@RestController
@RequestMapping("admin/actorType")
@Tag(name = "类型维护api-类型本身")
public class AdminActorTypeController {

    @Autowired
    private ActorTypeService actorTypeService;

    @GetMapping("typeList")
    @Operation(summary = "类型列表（只含类型自身，全部类型）, subjectType 1人员 2单位")
    public Object typeList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer subjectType) {
        // 只返回类型自己的列，**不含从业配置**：有没有开登记、证书、管理机构只有从业域能判断，
        // 要看那些走 admin/practitionerType/typeList（组装视图）。
        List<ActorTypeBasicVo> typeList = actorTypeService.listTypes(shId, subjectType);
        return ResponseUtil.ok(typeList);
    }

    @PostMapping("createType")
    @Operation(summary = "创建类型（不含从业配置，新类型默认不开登记）")
    public Object createType(@RequestBody @Validated(Valid.Create.class) ActorTypeBasicDto type) {
        // 请求体由 TenantShIdBody 的 advice 统一补齐登录协会
        return ResponseUtil.ok(actorTypeService.createType(type));
    }

    @PostMapping("updateType")
    @Operation(summary = "类型改名（只改名称）")
    public Object updateType(@RequestBody @Validated(Valid.Update.class) ActorTypeBasicDto type) {
        actorTypeService.updateType(type);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteType")
    @Operation(summary = "删除类型（软删；该类型下还有人员/单位时不允许删）")
    public Object deleteType(@RequestParam Long typeId, @RequestShId Integer shId) {
        actorTypeService.deleteType(typeId, shId);
        return ResponseUtil.ok();
    }
}
