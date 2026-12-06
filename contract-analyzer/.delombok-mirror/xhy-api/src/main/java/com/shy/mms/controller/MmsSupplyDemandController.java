package com.shy.mms.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.NeedSecCheck;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SupplyTypeMapper;
import com.shy.db.dto.AddSupplyDemandDTO;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.ZpRoleResource;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.RoleResourceService;
import com.shy.db.service.SupplyDemandService;
import com.shy.db.spi.member.ResourcePermissionSpi;
import com.shy.mms.dto.MmsSupplyDemandDto;
import com.shy.wx.service.WxSupplyDemandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mms/supplyDemand")
@Tag(name = "MMS供求信息api")
@Validated
public class MmsSupplyDemandController {

    @Autowired
    private SupplyDemandService supplyDemandService;
    @Autowired
    private WxSupplyDemandService wxSupplyDemandService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ResourcePermissionSpi resourcePermissionSpi;
    @Autowired
    private RoleResourceService roleResourceService;

    @GetMapping("/list")
    @Operation(summary = "当前用户发布的供求列表")
    public Object list(@RequestParam Integer shId, @RequestUser Long userId,
                       @Size(max = 50, message = "搜索关键词不能超过50个字符！") String keyword, Integer type,
                       @RequestParam(defaultValue = "1") @Min(1) Integer page,
                       @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        validateType(type, true);
        return ResponseUtil.ok(supplyDemandService.getMySupplyDemandList(shId, userId, keyword, type, page, size));
    }

    @GetMapping("/detail")
    @Operation(summary = "当前用户发布的供求详情")
    public Object detail(@RequestParam Integer shId, @RequestParam Long id, @RequestUser Long userId) {
        return ResponseUtil.ok(supplyDemandService.getMySupplyDemandDetail(shId, userId, id));
    }

    @GetMapping("/tagTree")
    @Operation(summary = "供求分类树")
    public Object tagTree(@RequestParam Integer shId) {
        Integer storeType = SupplyTypeMapper.toClassificationType(0);
        List<XhyClassification> tree = classificationService.getTagTree(shId, storeType);
        toClientView(tree);
        return ResponseUtil.ok(tree);
    }

    @GetMapping("/writePermissions")
    @Operation(summary = "当前用户供求发布权限")
    public Object writePermissions(@RequestParam Integer shId, @RequestUser Long userId) {
        Map<String, Boolean> permissions = new LinkedHashMap<>(2);
        permissions.put("supply", canWrite(shId, userId, 1));
        permissions.put("demand", canWrite(shId, userId, 0));
        return ResponseUtil.ok(permissions);
    }

    @PostMapping("/release")
    @Operation(summary = "发布供求")
    @Idempotent
    @NeedSecCheck
    public Object release(@RequestBody @Valid MmsSupplyDemandDto dto, @RequestUser Long userId) {
        assertWritePermission(dto.getShId(), userId, dto.getType());
        String limitMessage = getLimitMessage(dto.getShId(), userId, dto.getType());
        if (limitMessage != null) {
            return ResponseUtil.fail(456, limitMessage);
        }
        AddSupplyDemandDTO demandDto = toServiceDto(dto);
        supplyDemandService.releaseMySupplyDemand(demandDto, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("/update")
    @Operation(summary = "编辑供求")
    @NeedSecCheck
    public Object update(@RequestBody @Valid MmsSupplyDemandDto dto, @RequestUser Long userId) {
        if (dto.getId() == null) {
            throw new ValidateException("供求id不能为空！");
        }
        supplyDemandService.updateMySupplyDemand(toServiceDto(dto), userId);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除供求")
    public Object delete(@RequestParam Integer shId, @RequestParam Long id, @RequestUser Long userId) {
        supplyDemandService.deleteMySupplyDemand(shId, userId, id);
        return ResponseUtil.ok();
    }

    private AddSupplyDemandDTO toServiceDto(MmsSupplyDemandDto dto) {
        AddSupplyDemandDTO demandDto = new AddSupplyDemandDTO();
        BeanUtils.copyProperties(dto, demandDto);
        return demandDto;
    }

    private String getLimitMessage(Integer shId, Long userId, Integer type) {
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        Byte limit = type == 1 ? config.getSupplyLimit() : config.getDemandLimit();
        if (limit == null || limit == -1) {
            return null;
        }
        int count = wxSupplyDemandService.getCountByUserIdToday(userId, type);
        return limit <= count ? "今日可发布次数已达上限！" : null;
    }

    private void assertWritePermission(Integer shId, Long userId, Integer type) {
        validateType(type, false);
        if (!canWrite(shId, userId, type)) {
            throw new NoAuthorityException();
        }
    }

    private boolean canWrite(Integer shId, Long userId, Integer type) {
        Integer resourceId = type == 1
                ? EmployeeResourceEnum.SUPPLY_ACCESS.getResourceId()
                : EmployeeResourceEnum.DEMAND_ACCESS.getResourceId();
        Integer roleCode = resourcePermissionSpi.getUserRoleCode(shId, userId, resourceId);
        ZpRoleResource resource = roleResourceService.getByRoleCodeAndResourceId(shId, roleCode, resourceId);
        return resource != null && Boolean.TRUE.equals(resource.getCanWrite());
    }

    private void validateType(Integer type, boolean nullable) {
        if (type == null && nullable) {
            return;
        }
        if (type == null || (type != 0 && type != 1)) {
            throw new ValidateException("供需类型不正确！");
        }
    }

    private void toClientView(List<XhyClassification> list) {
        if (list == null) {
            return;
        }
        for (XhyClassification classification : list) {
            classification.setType(SupplyTypeMapper.toClientType(classification.getType()));
            if (classification.getChildTags() != null && !classification.getChildTags().isEmpty()) {
                toClientView(classification.getChildTags());
            }
        }
    }
}
