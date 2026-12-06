package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RoleLimit;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.PcExpertSearchBo;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.ExpertService;
import com.shy.db.vo.ExpertGuideInfo;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author lxl
 * @date 2022/2/25
 * @desc
 */
@RestController
@RequestMapping("${minaCp.name}/wx/expert")
public class WxExpertController {

    @Autowired
    private ExpertService expertService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;

    @GetMapping("list")
    @RoleLimit(resourceType = ResourceEnum.ADMIN, operation = ResourceOperationEnum.ACCESS)
    public Object list(@RequestParam Integer shId, String keyword, Integer tagId, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = expertService.getList(shId, keyword, tagId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("expertPageFields")
    @Operation(summary = "获取专家字段及其值")
    public Object expertPageFields(@RequestParam Integer shId, @RequestParam Long expertId) {
        ExpertFormInfo expertFormInfo = expertService.expertDetail(shId, expertId);
        return ResponseUtil.ok(expertFormInfo);
    }

    @GetMapping("detail")
    public Object detail(@RequestParam Long id) {
        ZpExpertInfo expertInfo = expertService.getExpertById(id);
        return ResponseUtil.ok(expertInfo);
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="修改单个表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer, @RequestUser Long userId) {
        return ResponseUtil.ok(expertService.updateSingleFieldAns(fieldAnswer, true, userId));
    }

    @GetMapping("guideList")
    public Object guideList(@RequestParam Integer shId, String keyword, Integer tagId,
                            @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> guideList = expertService.getGuideList(shId, keyword, tagId, true, page, size, 1);
        return ResponseUtil.ok(guideList);
    }

    @GetMapping("guideDetail")
    public Object guideDetail(@RequestParam Integer id) {
        ExpertGuideInfo guideDetail = expertService.getGuideDetail(id);
        return ResponseUtil.ok(guideDetail);
    }

    @GetMapping("showDirectoryFields")
    @Operation(summary="获取名录表头/详情字段")
    public Object showDirectoryFields(@RequestParam Integer shId, @RequestParam Integer location) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFieldsByType(shId, 3, location));
    }

    @GetMapping("searchDirectoryFields")
    @Operation(summary="获取名录搜索条件")
    public Object searchDirectoryFields(@RequestParam Integer shId) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFields2SearchByType(shId, 3, 2));
    }

    @PostMapping("getExpertDirectory")
    @Operation(summary="获取专家名录")
    public Object getExpertDirectory(@RequestParam Integer shId, @RequestBody PcExpertSearchBo expertSearchBo) {
        return ResponseUtil.ok(expertService.getExpertListForPc(shId, expertSearchBo));
    }

    @GetMapping("expertDirectoryDetail")
    @Operation(summary="专家名录详情")
    public Object expertDirectoryDetail(@RequestParam Integer shId, @RequestParam Long expertId) {
        return ResponseUtil.ok(expertService.expertDetailForPc(shId, expertId));
    }


    /**
     * 专家字段重构后的 查看专家详情
     *
     */
    @GetMapping("getExpertDetail")
    @Operation(summary="获取专家默认字段及其值 小程序专家详情用")
    @ApiDeprecated(version = "3.1.1")
    public Object getExpertDetail() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("expertFields")
    @Operation(summary="获取专家字段及其值")
    @ApiDeprecated(version = "3.2.3")
    public Object expertFields() {
        return ResponseUtil.levelUp();
    }
}
